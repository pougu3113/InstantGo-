package com.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderCreateVO {
    private String orderNo;
    private Long userId;
    private Long productId;
    private Integer quantity;
    private BigDecimal totalAmount;
}
