package com.smartLive.ai.entity.model;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Shop {

    private Long id;
    
    private String name;                    // 店铺名称
    
    private String type;                    // 店铺类型：火锅、烧烤、咖啡等
    private String category;                // 分类：餐饮、娱乐、酒店等
    
    private BigDecimal rating;              // 评分：4.5
    
    private Integer reviewCount;            // 评论数量
    private Integer monthlySales;           // 月销量
    
    private String province;                // 省份
    private String city;                    // 城市
    private String district;                // 区域：朝阳区
    private String address;                 // 详细地址
    
    private BigDecimal latitude;            // 纬度
    
    private BigDecimal longitude;           // 经度
    
    private String phone;                   // 联系电话
    private String businessHours;           // 营业时间
    private String features;                // 特色：包间,wifi,停车等
    
    private BigDecimal avgPrice;            // 人均价格
    
    private String images;                  // 图片URL，逗号分隔
    private String tags;                    // 标签：网红店,老字号等
    
    private ShopStatus status;              // 店铺状态
    
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    public enum ShopStatus {
        CLOSED,     // 关闭
        OPEN,       // 营业中
        BUSY,       // 繁忙
        RESTING     // 休息中
    }
    
    // 计算距离（简单实现）
    public Double calculateDistance(BigDecimal userLat, BigDecimal userLng) {
        if (latitude == null || longitude == null || userLat == null || userLng == null) {
            return null;
        }
        // 简化的距离计算，实际应该使用Haversine公式
        double latDiff = latitude.doubleValue() - userLat.doubleValue();
        double lngDiff = longitude.doubleValue() - userLng.doubleValue();
        return Math.sqrt(latDiff * latDiff + lngDiff * lngDiff) * 111; // 粗略估算公里数
    }
}