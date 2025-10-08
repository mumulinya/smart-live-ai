package com.smartLive.ai.tools;

import com.smartLive.ai.entity.query.ShopQuery;
import com.smartLive.ai.entity.vo.ShopVO;
import com.smartLive.ai.feign.ShopClient;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
@Slf4j
public class ShopTools {
    private final ShopClient shopClient;
    @Async
    @Tool(description = "根据商铺类型搜索店铺。支持按位置、价格、排序过滤。示例：'找附近的川菜馆'")
    public List<ShopVO> searchShopsByCategory(
            @Parameter(description = "商铺类型名称，如：美食、美发、健身", required = true)
            String typeId,
            @Parameter(description = "所在区域或商圈，如：陆家嘴、长沙五一广场，北京天安门", required = false)
            String area,
            @Parameter(description = "具体地址，如：上海浦东新区", required = false)
            String address,
            @Parameter(description = "价格区间描述，如：人均50以下、80-120", required = false)
            String avgPrice,
            @Parameter(description = "排序方式：score(评分高优先), distance_asc(距离近优先), sold(销量高优先)", required = false)
            String field
    ) throws ExecutionException, InterruptedException, TimeoutException {
        log.info("🔍 正在调用searchShopsByCategory | category={}, area={}, avgPrice={}, field={}",
                typeId, area, avgPrice, field);

        // TODO: 实际调用 service 层，内部会根据 category 映射 typeId，解析 avgPrice，计算 x/y 距离等
        ShopQuery shopQuery = new ShopQuery();
        shopQuery.setTypeId(typeId);
        shopQuery.setArea(area);
        shopQuery.setAddress(address);
        shopQuery.setAvgPrice(avgPrice);
        ShopQuery.Sort sort = new ShopQuery.Sort();
        sort.setField(field);
        sort.setAsc(true);
        shopQuery.setSorts(List.of(sort));
        CompletableFuture<List<ShopVO>>  future=CompletableFuture.supplyAsync(() -> {
            List<ShopVO> shopVOS = shopClient.searchShopsByCategory(shopQuery);
            shopVOS.forEach(shopVO -> log.info("🔍 搜索结果：{}", shopVO));
            return shopVOS;
        });
        List<ShopVO> shopVOS = future.get(10, TimeUnit.SECONDS);
        return shopVOS;
    }

    @Tool(description = "获取某个店铺的详细信息（含地址、营业时间、评分、评论数量等）。示例：'海底捞几点关门？'")
    public ShopVO getShopDetails(
            @ToolParam(description = "店铺id", required = false)
            Integer id,
            @ToolParam(description = "店铺名称", required = false)
            String name,
            @ToolParam(description = "是否包含用户评论列表，默认false", required = false)
            Boolean includeReviews
    ) throws ExecutionException, InterruptedException, TimeoutException {
        boolean incRev = Boolean.TRUE.equals(includeReviews);
        log.info("📖正在查询： getShopDetails | id={}, name={}, includeReviews={}", id, name, incRev);

        ShopVO shopVO = new ShopVO();
        shopVO.setId(id);
        shopVO.setName(name);
        log.info("📖 发送查询请求的店铺数据：{}", shopVO);
        CompletableFuture<ShopVO>  future=CompletableFuture.supplyAsync(() -> {
           ShopVO shopVOs = shopClient.getShopDetails(shopVO);
            log.info("🔍 搜索结果：{}", shopVOs);
            return shopVOs;
        });
        ShopVO vo = future.get(10, TimeUnit.SECONDS);

        // TODO: 查询详情 + 评论
        return vo;
    }



    @Tool(description = "搜索团购套餐。示例：'推荐一些便宜的自助餐团购'")
    public void searchGroupBuyingDeals(
            @ToolParam(description = "必须填写的类别，如：美食", required = true)
            String category,
            @ToolParam(description = "所在地区或商圈，如：陆家嘴", required = false)
            String location,
            @ToolParam(description = "最大单价，例如：100 表示不超过100元", required = false)
            Double maxPrice,
            @ToolParam(description = "最低折扣率，0.5表示五折及以上", required = false)
            Double minDiscountRate
    ) {
        log.info("🛒 searchGroupBuyingDeals | category={}, location={}, maxPrice={}, minDiscountRate={}",
                category, location, maxPrice, minDiscountRate);
        return ;
    }

    @Tool(description = "搜索用户发布的探店笔记（图文内容）。示例：'最近有人分享过日料探店吗？要环境好的。'")
    public void searchTantanNotes(
            @ToolParam(description = "关键词，如：火锅、拍照好看、适合约会", required = false)
            String keyword,
            @ToolParam(description = "店铺类型，如：美食", required = false)
            String category,
            @ToolParam(description = "作者类型：普通用户、达人、认证博主", required = false)
            String authorType,
            @ToolParam(description = "排序方式：latest(最新)、most_likes(点赞最多)、most_comments(评论最多)", required = false)
            String sortBy
    ) {
        log.info("📝 searchTantanNotes | keyword={}, category={}, authorType={}, sortBy={}",
                keyword, category, authorType, sortBy);
    }

    @Tool(description = "获取当前登录用户的信息（用于个性化推荐），无需传参")
    public void getUserProfile() {
        log.info("👤 getUserProfile | 获取当前用户信息");

    }
}
