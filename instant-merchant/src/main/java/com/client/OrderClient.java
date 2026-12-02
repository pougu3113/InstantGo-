package com.client;

import com.pojo.entity.Order;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "instant-order",
        contextId = "productClient",
        path = "/api/v1/inter/order"
)
public interface OrderClient {
    @GetMapping("/{order_no}")
    Order getOrderByNo(
            @PathVariable String order_no
    );

    @GetMapping("/confirm/{order_no}")
    int confirmOrder(
            @PathVariable String order_no
    );
}
