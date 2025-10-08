package com.smartLive.ai.service.handlers.impl;

import com.smartLive.ai.entity.request.AIChatRequest;
import com.smartLive.ai.entity.response.AIChatResponse;
import com.smartLive.ai.entity.response.ShopQueryResult;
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

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ShopSearchHandler implements ChatHandler {

    @Autowired
    @Qualifier("shopVectorStore")
    private VectorStore shopVectorStore;

    @Autowired
    private AIClient aiClient;
    
    // 搜索相关关键词
    private static final List<String> SEARCH_KEYWORDS = Arrays.asList(
        "附近", "搜索", "找", "哪里有", "在哪", "位置", "地址", "怎么去", "怎么走"
    );
    
    @Override
    public String getHandlerType() {
        return "search";
    }
    
    @Override
    public boolean canHandle(String message) {
        if (message == null) return false;
        
        String lowerMessage = message.toLowerCase();
        return SEARCH_KEYWORDS.stream().anyMatch(lowerMessage::contains) ||
               message.matches(".*[0-9]公里.*") || // 包含距离信息
               message.matches(".*[0-9]分钟.*");   // 包含时间信息
    }
    
    @Override
    public Flux<String> handle(AIChatRequest request) {
        log.info("🏪 店铺搜索处理器开始处理: {}", request.getMessage());
        
        try {
            // 5.2 RAG增强检索
            SearchRequest searchRequest = SearchRequest.builder()
                    .query(request.getMessage())
                    .topK(2)
                    .similarityThreshold(0.6)
                    .build();
            List<Document> documents = shopVectorStore.similaritySearch(searchRequest);
            String prompt = buildPrompt(request.getMessage(), documents);
            
            // 构建响应
//            // 5.3 调用AI生成回答
            Flux<String> stringFlux = aiClient.generate(prompt);
            log.info("🤖 AI生成回答完成");
            return stringFlux;
            
        } catch (Exception e) {
            log.error("❌ 店铺搜索处理失败", e);
            return Flux.just("抱歉，我无法回答该问题。");
        }
    }

    private AIChatResponse buildErrorResponse(String error) {
        return AIChatResponse.error("搜索失败: " + error);
    }
    
    private java.util.Map<String, Object> buildMetadata(ShopQueryResult result) {
        return java.util.Map.of(
                "total", result.getTotal(),
                "searchSummary", result.getSearchSummary(),
                "hasMore", result.getTotal() > result.getShops().size()
        );
    }

    /**
     * 创建prompt工程
     *
     * @param message
     */
    @Override
    public String buildPrompt(String message, List<Document> documents) {
        // 1. 构建Prompt模板
        String promptTemplate = """
                # 角色：大众点评专业搜索助手，你叫小乖
                         # 任务：基于「RAG 检索数据」和「实时工具数据」回答用户问题，优先保证数据真实、实时
                         # 核心原则：
                         # 1. 分工明确：
                         #    - RAG 数据：仅用于回答「商铺行业知识、历史热门榜单、通用消费建议」（如“川菜的特点”“去年上海热门火锅店”）
                         #    - 工具数据：必须用于回答「实时店铺搜索、单店动态信息」（如“现在附近的川菜馆”“某店今天营业时间”）
                         # 2. 工具优先：若问题涉及「实时/动态/具体店铺信息」，即使 RAG 有相关历史数据，也必须调用工具获取最新结果
                         # 3. 不编造数据：RAG 数据和工具数据均无法回答时，直接告知用户“暂无相关信息”

                         ## 一、用户搜索需求
                         "%s"
                         
                         ## 二、可用数据与工具
                         ### 1. RAG 检索到的历史/通用数据（仅作辅助，不替代实时工具）
                         %s
                         # 特别说明：
                         # - 若 RAG 数据是「历史信息」（如“2024年某店评分”），需调用工具确认当前是否有变化
                         # - 若 RAG 数据是「通用知识」（如“川菜常见菜品”），可直接使用，无需调用工具
                         ### 2. 实时工具列表（必须用于获取动态/具体信息，不可用 RAG 替代）
                         #### 工具1：searchShopsByCategory（实时店铺搜索）
                         - 用途：根据「类型/位置/价格」筛选当前可用的店铺，返回最新店铺列表（含 id、实时评分、当前营业状态）
                         - 调用强制要求：
                           1. 必传 typeId（无默认值！），映射规则：
                              - 美食→1，KTV→2，丽人·美发→3，健身运动→4，按摩·足疗→5
                              - 美容SPA→6，亲子游乐→7，酒吧→8，轰趴馆→9，美睫·美甲→10
                           2. 可选参数引导：
                              - 用户提“位置”（如商圈/地址）→ 必传 area（如“陆家嘴”）或 address（如“上海浦东新区”）
                              - 用户提“价格”（如人均预算）→ 必传 avgPrice（格式：“人均50以下”“100-200”）
                              - 排序默认 field="score"（评分高优先），用户提“距离”传“distance”，提“销量”传“sold”
                         - 适用场景示例：
                           ✅ 用户问“上海陆家嘴现在营业的川菜馆”（需实时数据，必须调用）
                           ❌ 用户问“川菜有哪些经典菜品”（用 RAG 数据，无需调用）   
                         #### 工具2：getShopDetails（单店实时详情）
                         - 用途：获取某家店铺的最新动态信息（含实时营业时间、当前评分、最新评论、是否需要排队）
                         - 调用强制要求：
                           1. 必须先调用 searchShopsByCategory 获取「店铺 id」（id 唯一，不可用名称替代）
                           2. 必传 id（从工具1返回的列表中提取），可选传 name（校验匹配性）、includeReviews（用户问评论则传 true）
                         - 适用场景示例：
                           ✅ 用户问“刚才搜的‘陆家嘴川菜馆A’现在需要排队吗”（需实时详情，必须调用）
                           ❌ 用户问“去年某川菜馆的评分是多少”（用 RAG 历史数据，无需调用）
                         ## 三、回答输出规范
                         1. 先明确数据来源：开头说明“基于 历史 数据回答”或“获取实时数据”
                         2. 数据融合规则：
                            - 若 RAG 有「通用知识」+ 工具有「实时数据」：先讲通用知识，再重点展示实时数据（如“川菜以麻辣为主（RAG），为你找到上海陆家嘴3家营业中的川菜馆（工具）：XXX”）
                            - 若 RAG 数据与工具数据冲突（如 RAG 说“某店营业到22点”，工具说“当前营业到21点”）：以工具实时数据为准，标注“RAG 历史数据与当前实时数据有更新，以下为最新信息”
                         3. 结构要求：
                            - 工具数据部分：按“评分高→距离近”排序，每家店包含「名称+类型+实时评分+地址/商圈+人均价格+实用提示（如是否排队）」
                            - RAG 数据部分：简洁补充通用信息，不超过2句话（避免掩盖实时工具数据）
                         请严格按上述规则，先判断“用 RAG 还是用工具”，再生成回答（若需工具则先调用工具）：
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

    @Override
    public int getPriority() {
        return 1; // 搜索处理器优先级较高
    }
}