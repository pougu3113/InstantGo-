package com.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductInfoVO {
    private Long id;
    private String name;
    private String description;
    private Long merchantId;
    private BigDecimal price;
}
