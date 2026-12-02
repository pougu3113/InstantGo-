package com.client;

import com.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "instant-order",
        contextId = "orderClient",
        path = "/api/v1/product"
)
public interface ProductClient {

    @GetMapping("/info/{id}")
    Result getProductInfo(
            @PathVariable("id") Long id
    );

}