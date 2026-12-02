package com.controller;

import com.Service.OrderService;
import com.mapper.OrderMapper;
import com.pojo.entity.Order;
import com.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping ("/api/v1/inter/order")
@RestController
@RequiredArgsConstructor
@PreAuthorize("hasRole('MERCHANT')")
public class InterController {
    private final OrderMapper orderMapper;
    private final OrderService orderService;

    @GetMapping("/{order_no}")
    public Order getOrderByNo(@PathVariable String order_no){
        return orderMapper.selectOwnedByMerchant(order_no, JwtUtil.getCurrentUserId());
    }

    @GetMapping("/confirm/{order_no}")
    public int ConfirmOrder(@PathVariable String order_no){
        return orderService.Confirm(order_no);
    }
}
