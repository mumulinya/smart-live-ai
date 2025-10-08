package com.smartLive.ai.tools;

import com.smartLive.ai.entity.query.VoucherQuery;
import com.smartLive.ai.entity.vo.VoucherVO;
import com.smartLive.ai.feign.VoucherClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
@RequiredArgsConstructor
public class VoucherTools {

    private final VoucherClient voucherClient;
    @Tool(description = "列出某类商铺或特定店铺的可用优惠券。示例：'星巴克有什么优惠？'")
    public List<VoucherVO> listVoucher(

            @ToolParam(description = "店铺id，精确查询", required = false)
            Long shopId,
            @ToolParam(description = "店铺名称", required = false)
            String shopName,
            @ToolParam(description = "是否只显示当前有效的优惠券，默认true", required = false)
            Boolean validNow
    ) throws ExecutionException, InterruptedException, TimeoutException {
        boolean isValidNow = validNow == null || validNow;
        log.info("🎟️ listCoupons | shopId={}, validNow={}", shopId, isValidNow);
        log.info("查询的店铺id为{}", shopId);
        VoucherQuery query = new VoucherQuery();
        query.setShopId(shopId);
        query.setShopName(shopName);
        CompletableFuture<List<VoucherVO>> future=CompletableFuture.supplyAsync(() -> {
            List<VoucherVO> VoucherVOS = voucherClient.listVoucher(query);
            VoucherVOS.forEach(voucherVO -> log.info("🔍 搜索结果：{}", voucherVO));
            return VoucherVOS;
        });
        List<VoucherVO> voucherVOS = future.get(10, TimeUnit.SECONDS);
        return voucherVOS;
    }



    @Tool(description = "查询正在进行的秒杀优惠券。示例：'今天有哪些可以抢的秒杀？'")
    public List<VoucherVO> listSeckillVoucher(
            @ToolParam(description = "店铺id，精确查询", required = false)
            Long shopId,
            @ToolParam(description = "店铺名称", required = false)
            String shopName,
            @ToolParam(description = "是否仅显示可参与的活动，默认true", required = false)
            Boolean onlyAvailable
    ) throws ExecutionException, InterruptedException, TimeoutException {
        boolean isOnlyAvailable = onlyAvailable == null || onlyAvailable;
        VoucherQuery query = new VoucherQuery();
        query.setShopId(shopId);
        query.setShopName(shopName);
        CompletableFuture<List<VoucherVO>> future=CompletableFuture.supplyAsync(() -> {
            List<VoucherVO> VoucherVOS = voucherClient.listSeckillVoucher(query);
            VoucherVOS.forEach(voucherVO -> log.info("🔍 搜索结果：{}", voucherVO));
            return VoucherVOS;
        });
        List<VoucherVO> voucherVOS = future.get(10, TimeUnit.SECONDS);
        return voucherVOS;
    }
}
