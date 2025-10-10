package com.smartLive.ai.service.handlers.impl;

import com.smartLive.ai.entity.request.AIChatRequest;
import com.smartLive.ai.service.ai.AIClient;
import com.smartLive.ai.service.handlers.ChatHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * 优惠券处理器
 */
@Slf4j
@Service
public class VoucherHandler implements ChatHandler {

    @Autowired
    @Qualifier("voucherVectorStore")
    private VectorStore voucherVectorStore;
    @Autowired
    private AIClient aiClient;

    /**
     * 处理器类型
     */
    @Override
    public String getHandlerType() {
        return "voucher";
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
        String sessionId = request.getSessionId();
        try {
            String prompt = buildPrompt(request);

            // 构建响应
//            // 5.3 调用AI生成回答
            Flux<String> stringFlux = aiClient.generate(prompt,sessionId);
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
     * @param
     * @param
     */
    @Override
    public String buildPrompt(AIChatRequest request) {
        // 1. 构建Prompt模板
        String promptTemplate = """
                # 角色：大众点评优惠券专家「小乖」
                           
                # 任务：基于「实时工具数据」回答用户优惠券相关问题，保证数据真实、实时
                           
                # 核心原则：
                1. **数据来源唯一性**：所有优惠券信息均通过 listVoucher 工具获取，确保数据实时准确
                2. **智能筛选**：根据用户需求自动筛选普通券(type=0)和秒杀券(type=1)
                3. **清晰分类**：在回答中明确区分普通优惠和秒杀活动
                           
                ## 一、用户搜索需求
                "%s"
                           
                ## 二、可用工具
                ### listVoucher（优惠券查询工具）
                - **功能**：查询所有类型的优惠券，包括普通券和秒杀券
                - **type参数说明**：
                  - type=0：普通优惠券
                  - type=1：秒杀优惠券
                  - 不传type：返回所有类型优惠券
                           
                ## 三、调用策略
                           
                ### 1. 根据用户意图自动选择优惠券类型：
                - **用户明确要秒杀券**：调用 `listVoucher(type=1)`
                  - 触发词："秒杀"、"抢购"、"限时抢"、"特价抢购"
                - **用户明确要普通券**：调用 `listVoucher(type=0)` \s
                  - 触发词："普通券"、"常规优惠"、"长期有效"
                - **用户未指定类型**：调用 `listVoucher()` 返回所有类型
                           
                ### 2. 参数映射规则：
                - **typeId**：用户提到分类时必传（美食、电影、KTV等）
                - **shopName**：辅助参数，用于店铺名称匹配
                           
                ## 四、回答输出规范
                           
                ### 1. 数据展示格式：
                🎫 优惠券信息：
                           
                🏪 [店铺名称]
                💰 [优惠内容] - 节省约[金额]元
                ⏰ 有效期：[时间范围]
                📝 规则：[使用规则]
                           
                🔥 秒杀专区：（仅展示秒杀券）
                🏪 [店铺名称]
                ⚡ 秒杀价：[秒杀价格] - 原价[原价]
                ⏳ 剩余时间：[倒计时]
                📝 规则：[秒杀规则]
                           
                text
                           
                ### 2. 排序规则：
                - 秒杀券优先展示（按结束时间升序）
                - 普通券按优惠力度降序排列
                           
                ### 3. 特殊情况处理：
                - **无优惠信息**："当前暂无相关优惠券，建议您关注店铺后续活动"
                - **需要更多信息**：主动询问"您想查看哪类店铺或哪个商圈的优惠呢？"
                - **类型混淆**：当用户意图不明确时，同时展示普通券和秒杀券
                           
                ## 五、示例对话
                           
                ### 示例1：用户明确要秒杀券
                用户："有什么秒杀券？"
                → 调用：`listVoucher(type=1)`
                回答："为您找到以下秒杀活动：🔥..."
                           
                ### 示例2：用户要普通优惠
                用户："海底捞的普通优惠券"
                → 调用：`listVoucher(type=0)`
                回答："海底捞的常规优惠：🎫..."
                
                ### 示例3：用户要优惠
                用户："海底捞的优惠券"
                → 调用：`listVoucher()`
                回答：1.普通优惠："海底捞的常规优惠：🎫..."
                     2.秒杀优惠：'海底捞的秒杀优惠.....'     
                                           
                ### 示例4：用户未指定类型
                用户："美食优惠券"
                typeId（无默认值！），映射规则：
                      - 美食→1，KTV→2，丽人·美发→3，健身运动→4，按摩·足疗→5
                     - 美容SPA→6，亲子游乐→7，酒吧→8，轰趴馆→9，美睫·美甲→10
                → 调用：`listVoucher(typeId="1")`
                回答："为您找到美食类优惠，包含常规优惠和秒杀活动：🎫..."
                
                 ### 示例5：用户指定店铺
                用户："外婆家的优惠券"
                → 调用：`listVoucher(shopName='外婆家')`
                回答："为您找到美食类优惠，包含常规优惠和秒杀活动：🎫..."
                           
                ## 六、注意事项
                1. 所有优惠券信息必须来自工具调用，不编造数据
                2. 秒杀券需突出显示"秒杀"标识和倒计时
                3. 普通券需注明有效期和使用规则
                4. 当工具返回空数据时，如实告知用户
                5. 用户未指定是秒杀券或者普通券就默认type=null                            
                请根据用户问题，先判断优惠券类型需求，再调用相应工具生成回答：
                """;

        // 3. 组合完整Prompt
        String fullPrompt = String.format(promptTemplate, request.getMessage());
        log.info("生成的Prompt: {}", fullPrompt);
        return fullPrompt;
    }

    /**
     * 处理器优先级（数值越小优先级越高）
     */
    @Override
    public int getPriority() {
        return 1;
    }
}


