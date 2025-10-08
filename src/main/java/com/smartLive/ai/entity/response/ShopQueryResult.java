package com.smartLive.ai.entity.response;

import com.smartLive.ai.entity.model.Shop;
import lombok.Data;
import lombok.Builder;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class ShopQueryResult {
    private boolean success;                // 是否成功
    private String searchId;                // 搜索ID
    private String originalQuery;           // 原始查询
    
    // 结果数据
    private List<Shop> shops;               // 店铺列表
    private Integer total;                  // 总数量
    private Integer pageSize;               // 每页大小
    private Integer pageNum;                // 当前页码
    private Integer totalPages;             // 总页数
    
    // AI增强内容
    private String searchSummary;           // 搜索摘要
    private String suggestions;             // 建议内容
    private String aiAnalysis;              // AI分析结果
    
    // 搜索元数据
    private String searchType;              // 搜索类型：keyword, geo, hybrid
    private Double avgRating;               // 平均评分
    private Double avgPrice;                // 平均价格
    private String areaDistribution;        // 区域分布
    
    // 性能数据
    private Long searchTime;                // 搜索耗时(ms)
    private Long processingTime;            // 处理总耗时(ms)
    
    // 错误信息
    private String errorCode;
    private String errorMessage;
    
    // 扩展数据
    private Map<String, Object> extraData;
    
    public static ShopQueryResult success(List<Shop> shops, String query) {
        return ShopQueryResult.builder()
                .success(true)
                .shops(shops)
                .total(shops.size())
                .originalQuery(query)
                .searchTime(System.currentTimeMillis())
                .build();
    }
    
    public static ShopQueryResult error(String errorMessage) {
        return ShopQueryResult.builder()
                .success(false)
                .errorMessage(errorMessage)
                .searchTime(System.currentTimeMillis())
                .build();
    }
    
    public void calculateStats() {
        if (shops != null && !shops.isEmpty()) {
            this.avgRating = shops.stream()
                    .mapToDouble(shop -> shop.getRating().doubleValue())
                    .average()
                    .orElse(0.0);
            
            this.avgPrice = shops.stream()
                    .mapToDouble(shop -> shop.getAvgPrice().doubleValue())
                    .average()
                    .orElse(0.0);
            
            this.totalPages = (int) Math.ceil((double) total / pageSize);
        }
    }
}