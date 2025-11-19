package com.smartLive.ai.feign;

import com.smartLive.ai.entity.query.VoucherQuery;
import com.smartLive.ai.entity.vo.Result;
import com.smartLive.ai.entity.vo.VoucherVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "smartLive-marketing")
public interface VoucherClient {
    @PostMapping("/voucher/listVoucherByVoucher")
    List<VoucherVO> listVoucher(@RequestBody VoucherQuery query);
    @PostMapping("/voucher/listSeckillVoucherByVoucher")
    List<VoucherVO> listSeckillVoucher(@RequestBody VoucherQuery query);

    @GetMapping("/voucher/listVoucher")
    List<VoucherVO> listVoucher();

    /**
     * 秒杀优惠券
     */
    @PostMapping("/voucher/orderSeckillVoucher")
    Result seckillVoucher(@RequestParam("id") Long voucherId, @RequestParam("userId") Long userId);

    /**
     * 购买优惠券
     */
    @PostMapping("/voucher/orderVoucher")
    Result buyVoucher(@RequestParam("id") Long voucherId, @RequestParam("userId") Long userId);
}
