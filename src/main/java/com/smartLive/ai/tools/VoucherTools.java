package com.smartLive.ai.tools;

import com.smartLive.ai.entity.query.VoucherQuery;
import com.smartLive.ai.entity.vo.VoucherVO;
import com.smartLive.ai.feign.VoucherClient;
import com.smartLive.ai.service.rag.impl.VoucherRagService;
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
    private final VoucherRagService voucherRagService;
    @Tool(description = "列出某类商铺或特定店铺的可用优惠券。示例：'星巴克有什么优惠？'")
    public List<VoucherVO> listVoucher(
            @ToolParam(description = "店铺名称", required = false)
            String shopName,
            @ToolParam(description = "店铺类型", required = false)
            Long typeId,
            @ToolParam(description = "0,普通券；1,秒杀券", required = false)
            Integer type,
            @ToolParam(description = "用户原始消息，用于RAG查询", required = false)
            String userMessage
    ) throws ExecutionException, InterruptedException, TimeoutException {
        log.info("查询的店铺名称为{},券的类型：{}，查询的类别：{}", shopName, type, typeId);
        VoucherVO voucher = new VoucherVO();
        voucher.setShopName(shopName);
        voucher.setType(type);
        voucher.setTypeId(typeId);
        //rag查询
        List<VoucherVO> voucherList = voucherRagService.getVoucherList(voucher, userMessage);
        voucherList.forEach(voucherVO -> log.info("🔍 返回搜索结果：{}", voucherVO));
        return voucherList;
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
