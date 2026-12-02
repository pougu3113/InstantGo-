package com.controller;

import com.Service.OrderService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.result.Result;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/order")
@PreAuthorize("hasRole('CUSTOMER')")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @GetMapping
    public Result GetOrder(@RequestParam("product_id")int product_id,
                           @RequestParam("quantity") int quantity) throws JsonProcessingException {
        return orderService.GetOrder(product_id, quantity);
    }

    @GetMapping("/paid/{order_no}")
    public Result PaidOrder(@PathVariable String order_no){
        return orderService.Paid(order_no);
    }

}
