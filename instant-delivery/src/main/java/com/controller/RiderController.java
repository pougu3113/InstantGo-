package com.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.result.Result;
import com.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/v1/rider")
@PreAuthorize("hasRole('RIDER')")
public class RiderController {
    private final DeliveryService deliveryService;

    @GetMapping("/order/{order_no}")
    public Result getOrder(@PathVariable String order_no) throws JsonProcessingException {
        return deliveryService.getOrder(order_no);
    }

    @GetMapping("/order/confirm/{order_no}")
    public Result confirmOrder(@PathVariable String order_no) {
        return deliveryService.confirmOrder(order_no);
    }
}
