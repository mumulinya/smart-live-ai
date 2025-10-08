package com.smartLive.ai.feign;
import com.smartLive.ai.entity.query.ShopQuery;
import com.smartLive.ai.entity.vo.ShopVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@FeignClient(name = "smartLive-shop")
public interface ShopClient {
    @PostMapping("/shop/list")
    List<ShopVO> searchShopsByCategory(@RequestBody ShopQuery shopQuery);
    @PostMapping("/shop/detail")
    ShopVO getShopDetails(@RequestBody ShopVO shopVO);
}
