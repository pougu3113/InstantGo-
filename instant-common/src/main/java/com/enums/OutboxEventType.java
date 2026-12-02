package com.enums;

import com.event.DeliveryCompletedEventMy;
import com.event.DeliveryCreateEventMy;
import com.event.MerchantAddProductEventMy;
import com.event.UserOrderCreateEventMy;

/**
 * Outbox 事件类型。
 * 根据 code 初始化对应的 Kafka Topic、事件描述和事件类型。
 */
public enum OutboxEventType {

    USER_ORDER_CREATE("USER_ORDER_CREATE"),
    MERCHANT_ADD_PRODUCT("MERCHANT_ADD_PRODUCT"),
    DELIVERY_CREATE("DELIVERY_CREATE"),
    DELIVERY_COMPLETED("DELIVERY_COMPLETED");

    private final String code;
    private final String topic;
    private final String description;
    private final Class<?> event;

    /**
     * 根据事件 code 初始化其他属性。
     */
    OutboxEventType(String code) {
        this.code = code;

        switch (code) {
            case "USER_ORDER_CREATE" -> {
                this.topic = "order.create";
                this.description = "用户异步下单";
                this.event = UserOrderCreateEventMy.class;
            }
            case "MERCHANT_ADD_PRODUCT" -> {
                this.topic = "merchant.add";
                this.description = "商家新增商品";
                this.event = MerchantAddProductEventMy.class;
            }
            case "DELIVERY_CREATE" -> {
                this.topic = "delivery.create";
                this.description = "创建配送任务";
                this.event = DeliveryCreateEventMy.class;
            }
            case "DELIVERY_COMPLETED" -> {
                this.topic = "delivery.completed";
                this.description = "配送完成";
                this.event = DeliveryCompletedEventMy.class;
            }
            default -> throw new IllegalArgumentException(
                    "未知的Outbox事件类型：" + code
            );
        }
    }

    public String getCode() {
        return code;
    }

    public String getTopic() {
        return topic;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 获取该事件对应的 Java 类型，可用于 JSON 反序列化。
     */
    public Class<?> getEvent() {
        return event;
    }

    /**
     * 根据 code 获取事件类型。
     */
    public static OutboxEventType fromCode(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Outbox事件类型 code 不能为空");
        }

        for (OutboxEventType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }

        throw new IllegalArgumentException("未知的Outbox事件类型：" + code);
    }
}
