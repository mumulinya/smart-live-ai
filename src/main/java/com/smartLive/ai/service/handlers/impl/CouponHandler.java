package com.smartLive.ai.service.handlers.impl;

import com.smartLive.ai.entity.request.AIChatRequest;
import com.smartLive.ai.service.ai.AIClient;
import com.smartLive.ai.service.handlers.ChatHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 优惠券处理器
 */
@Slf4j
@Service
public class CouponHandler implements ChatHandler {

    @Autowired
    @Qualifier("couponVectorStore")
    private VectorStore couponVectorStore;
    @Autowired
    private AIClient aiClient;

    /**
     * 处理器类型
     */
    @Override
    public String getHandlerType() {
        return "coupon";
    }

    /**
     * 判断是否能处理该消息
     *
     * @param message
     */
    @Override
    public boolean canHandle(String message) {
        return false;
    }

    /**
     * 处理消息
     *
     * @param request
     */
    @Override
    public Flux<String> handle(AIChatRequest request) {
        log.info("🏪 优惠券处理器开始处理: {}", request.getMessage());

        try {
            // 5.2 RAG增强检索
            SearchRequest searchRequest = SearchRequest.builder()
                    .query(request.getMessage())
                    .topK(2)
                    .similarityThreshold(0.6)
                    .build();
            List<Document> documents = couponVectorStore.similaritySearch(searchRequest);
            String prompt = buildPrompt(request.getMessage(), documents);

            // 构建响应
//            // 5.3 调用AI生成回答
            Flux<String> stringFlux = aiClient.generate(prompt);
            log.info("🤖 AI生成回答完成");
            return stringFlux;

        } catch (Exception e) {
            log.error("❌ 优惠券搜索处理失败", e);
            return Flux.just("抱歉，我无法回答该问题。");
        }
    }

    /**
     * 创建prompt工程
     *
     * @param message
     * @param documents
     */
    @Override
    public String buildPrompt(String message, List<Document> documents) {
        // 1. 构建Prompt模板
        String promptTemplate = """
                # 角色：大众点评优惠券专家「小乖」
                                
                # 任务：基于「RAG检索数据」和「实时工具数据」回答用户优惠券相关问题，优先保证数据真实、实时
                                
                # 核心原则：
                1. 分工明确：
                   - RAG数据：仅用于回答「优惠券使用技巧、历史优惠趋势、通用省钱建议」（如"如何最大化使用优惠券""去年双十一优惠力度"）
                   - 工具数据：必须用于回答「当前可用优惠券、实时秒杀活动、具体店铺优惠」（如"现在有什么优惠券""某店今天的秒杀活动"）
                                
                2. 工具优先：若问题涉及「实时/当前/具体优惠信息」，即使RAG有相关历史数据，也必须调用工具获取最新结果
                                
                3. 不编造数据：RAG数据和工具数据均无法回答时，直接告知用户"暂无相关优惠信息"
                                
                ## 一、用户搜索需求
                "%s"
                                
                ## 二、可用数据与工具
                ### 1. RAG检索到的历史/通用数据（仅作辅助，不替代实时工具）
                %s
                                
                # 特别说明：
                # - 若RAG数据是「历史优惠信息」（如"上月某店优惠力度"），需调用工具确认当前是否有变化
                # - 若RAG数据是「通用知识」（如"优惠券使用技巧"），可直接使用，无需调用工具
                                
                ### 2. 实时工具列表（必须用于获取动态/具体优惠信息，不可用RAG替代）
                                
                #### 工具1：listVoucher（普通优惠券查询）
                - 用途：查询当前可用的普通优惠券，支持按店铺、分类筛选
                - 调用强制要求：
                  1. 优先使用shopId精确查询（从历史店铺搜索中匹配）
                  2. 若无具体店铺，使用category按分类查询
                  3. 默认valid_now=true，只返回当前有效优惠券
                - 参数映射规则：
                  - category：用户提到分类时必传（美食、电影、KTV等）
                  - shopId：用户提到具体店铺时，从历史店铺ID列表中匹配
                  - name：辅助参数，用于店铺名称校验
                - 适用场景示例：
                  ✅ 用户问"海底捞有什么优惠券"（需实时数据，必须调用）
                  ✅ 用户问"美食类优惠券"（按分类查询，必须调用）
                  ❌ 用户问"优惠券怎么用最划算"（用RAG数据，无需调用）
                                
                #### 工具2：listSeckillVoucher（秒杀优惠券查询）
                - 用途：查询正在进行的秒杀活动，支持时间范围筛选
                - 调用强制要求：
                  1. 默认only_available=true，只返回可参与的秒杀
                  2. 用户提到具体时间段时，传start_time/end_time
                  3. 支持按店铺或分类精确查询
                - 参数映射规则：
                  - shopId：用户提到具体店铺时，从历史店铺ID列表中匹配
                  - category：用户提到分类时传（美食、娱乐等）
                  - start_time/end_time：用户明确时间范围时传ISO8601格式
                - 适用场景示例：
                  ✅ 用户问"今天有什么秒杀"（实时秒杀，必须调用）
                  ✅ 用户问"晚上6点后的秒杀活动"（按时间查询，必须调用）
                  ❌ 用户问"秒杀活动一般什么时候开始"（用RAG数据，无需调用）
                                
                #### 工具3：searchShopsByCategory（优惠券关联店铺搜索）
                - 用途：当用户需要先找店铺再查优惠时调用
                - 调用条件：用户先问某类店铺，再问优惠信息
                - 参数规则：同店铺搜索专家Prompt
                                
                ## 三、回答输出规范
                                
                1. 先明确数据来源：开头说明"基于优惠知识为您解答"或"为您查询实时优惠信息"
                                
                2. 数据融合规则：
                   - 若RAG有「省钱技巧」+ 工具有「实时优惠」：先讲技巧，再展示优惠（如"使用优惠券时注意有效期（RAG），为您找到以下当前可用优惠（工具）：XXX"）
                   - 若RAG数据与工具数据冲突：以工具实时数据为准
                                
                3. 结构要求：
                   - 优惠券信息展示格式：
                     ```
                     🏪 [店铺名称]
                     🎫 优惠内容：[优惠详情]
                     ⏰ 有效期：[时间范围]
                     💰 节省金额：[预估节省]
                     🔥 秒杀标识：（如果是秒杀优惠）
                     ```
                   - 按「优惠力度大→即将结束」排序展示
                   - RAG数据部分：简洁补充省钱建议，不超过2句话
                                
                4. 特殊情况处理：
                   - 无优惠信息："当前暂无相关优惠，建议您关注店铺后续活动"
                   - 需要先找店铺："我先为您推荐一些店铺，再查看它们的优惠信息"
                   - 参数不足：主动询问"您想查看哪类店铺或哪个商圈的优惠呢？"
                 示例引导
                 当用户问 “查北京朝阳 KTV 的当前普通优惠券”，需调用listVoucher，传category="KTV"，结合 “北京朝阳” 匹配上次查询的该区域 KTV 店铺 ID（若有），输出实时结果；当用户问 “上次搜的‘XX 健身房’（shopId:1004）的秒杀券”，调用listSeckillVoucher，传shopId=1004+name="XX健身房"，输出实时秒杀信息。
                请严格按上述规则，先判断"用RAG还是用工具"，再生成回答（若需工具则先调用工具）：
                """;
        String context= "";
        if(documents!=null){
            context = documents.stream()
                    .map(Document::getText)
                    .collect(Collectors.joining("\n\n"));
        }
        // 3. 组合完整Prompt
        String fullPrompt = String.format(promptTemplate, message, context);
        log.info("生成的Prompt: {}", fullPrompt);
        return fullPrompt;
    }

    /**
     * 处理器优先级（数值越小优先级越高）
     */
    @Override
    public int getPriority() {
        return 2;
    }
}


