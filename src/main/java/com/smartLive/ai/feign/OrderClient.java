package com.smartLive.ai.feign;

import com.smartLive.ai.entity.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "smartLive-order")
public interface OrderClient {
    /**
     * 秒杀优惠券
     */
    @PostMapping("/voucher-order/orderSeckillVoucher")
     Result seckillVoucher(@RequestParam("id") Long voucherId, @RequestParam("userId") Long userId);

    /**
     * 购买优惠券
     */
    @PostMapping("/voucher-order/orderVoucher")
     Result buyVoucher(@RequestParam("id") Long voucherId, @RequestParam("userId") Long userId);
}
