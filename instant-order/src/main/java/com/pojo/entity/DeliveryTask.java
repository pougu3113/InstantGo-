package com.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("delivery_task")
public class DeliveryTask {

    @TableId(value = "order_no", type = IdType.INPUT)
    private String orderNo;
    private Long userId;
    private Long riderId;
    private String status;
}
