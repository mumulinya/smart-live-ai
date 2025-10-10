package com.smartLive.ai.service.rag.impl;

import com.smartLive.ai.entity.vo.ShopVO;
import com.smartLive.ai.service.rag.IShopRagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShopRagService implements IShopRagService {
    @Qualifier("shopVectorStore")
    private final VectorStore shopVectorStore;

    /**
     * 获取店铺列表
     *
     * @param shopVo
     * @param userMessage
     * @return
     */
    @Override
    public List<ShopVO> getShopList(ShopVO shopVo, String userMessage) {
        // 使用用户原始消息作为RAG查询
        String ragQuery = userMessage != null ? userMessage : "餐饮 美食";

        // 调用RAG - 使用用户原始消息
        List<Document> results = this.shopVectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(ragQuery)  // 使用用户消息
                        .topK(5)
                        .filterExpression(buildFilterExpression(shopVo.getTypeId(), shopVo.getAvgPrice(),null))
                        .build());
        log.info("🔍 RAG搜索结果：{}", results);
        if (results.isEmpty()){
            return null;
        }
        // 2. 将Document列表转为ShopVO列表
        List<ShopVO> shopVOS = convertDocumentsToShopVO(results);
        log.info("🔍 RAG搜索到 {} 个店铺", shopVOS);
        return shopVOS;
    }

    /**
     * 获取店铺详情
     *
     * @param shopVo
     * @param userMessage
     * @return
     */
    @Override
    public ShopVO getShopDetails(ShopVO shopVo, String userMessage) {


        List<Document> results = shopVectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(userMessage)  // 使用用户消息
                        .topK(1)
                        .filterExpression(buildFilterExpression(null, null,shopVo.getName()))
                        .build());
        log.info("🔍 RAG搜索结果：{}", results);
        if (results.isEmpty()){
            return null;
        }
        // 2. 将Document列表转为ShopVO列表
        List<ShopVO> vo = convertDocumentsToShopVO(results);
        log.info("🔍 RAG搜索到 {} 个店铺", vo);
        return vo.get(0);
    }

    /**
     * 构建过滤条件
     */
    private String buildFilterExpression(Long typeId, Integer avgPrice,String name) {
        List<String> filters = new ArrayList<>();

        if (typeId != null) {
            filters.add("typeId == " + typeId);
        }
        if (name != null) {
            //中文要这样写
            filters.add(String.format("name == '%s'", name));
        }
        if (avgPrice != null&& avgPrice > 0) {
            // 根据价格区间构建过滤条件
            filters.add("avgPrice >= " + (avgPrice - 20) + " && avgPrice <= " + (avgPrice + 20));
        }
        return filters.isEmpty() ? "" : String.join(" && ", filters);
    }

    /**
     * 将Document列表转为ShopVO列表
     */
    private List<ShopVO> convertDocumentsToShopVO(List<Document> documents) {
        return documents.stream()
                .map(this::convertDocumentToShopVO)
                .filter(Objects::nonNull)  // 过滤掉转换失败的
                .toList();
    }

    /**
     * 将单个Document转为ShopVO
     */
    private ShopVO convertDocumentToShopVO(Document document) {
        try {
            Map<String, Object> metadata = document.getMetadata();

            ShopVO shop = new ShopVO();
            // 从元数据中提取字段
            if (metadata.containsKey("id")) {
                shop.setId(Long.valueOf(metadata.get("id").toString()));
            }
            if (metadata.containsKey("name")) {
                shop.setName(metadata.get("name").toString());
            }
            if (metadata.containsKey("typeId")) {
                shop.setTypeId(Long.valueOf((metadata.get("typeId").toString())));
            }
            if (metadata.containsKey("area")) {
                shop.setArea(metadata.get("area").toString());
            }
            if (metadata.containsKey("address")) {
                shop.setAddress(metadata.get("address").toString());
            }
            if (metadata.containsKey("avgPrice")) {
                shop.setAvgPrice(Integer.valueOf(metadata.get("avgPrice").toString()));
            }
            if (metadata.containsKey("score")) {
                shop.setScore(Integer.valueOf(metadata.get("score").toString()));
            }
            if (metadata.containsKey("sold")) {
                shop.setSold(Integer.valueOf(metadata.get("sold").toString()));
            }


            return shop;
        } catch (Exception e) {
            log.warn("转换Document到ShopVO失败: {}", e.getMessage());
            return null;
        }
    }
}
