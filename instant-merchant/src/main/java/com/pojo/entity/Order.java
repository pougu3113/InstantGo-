package com.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("orders")
public class Order {

    @TableId(value = "order_no", type = IdType.INPUT)
    private String orderNo;
    private Long userId;
    private Long productId;
    private Integer quantity;
    private String status;
    private BigDecimal totalAmount;
    private LocalDateTime payDeadlineAt;
    private LocalDateTime createdAt;
}
