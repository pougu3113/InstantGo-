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
@TableName("outbox_event")
public class OutboxEvent {

    @TableId(value = "event_id", type = IdType.INPUT)
    private String eventId;
    private String orderNo;
    private Long userId;
    private Long productId;
    private Integer quantity;
    private BigDecimal totalAmount;
    private String eventType;
    private String status;
    private Long version;
    private Integer retryCount;
    private LocalDateTime nextRetryAt;
    private LocalDateTime leaseUntil;
}
