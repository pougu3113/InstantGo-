package com.constant;

/** Kafka 契约常量；不创建 Topic 或启动消费者。 */
public final class KafkaConstants {
    private KafkaConstants() {}
    //topic常量
    public static final String MERCHANT_ADD_PRODUCT_TOPIC = "merchant.add";
    public static final String USER_ORDER_CREATE_TOPIC = "order.create";
    public static final String DELIVERY_CREATE_TOPIC = "delivery.create";
    public static final String DELIVERY_COMPLETED_TOPIC = "delivery.completed";
    public static final String OUTBOX_EVENT_ID_HEADER = "instantgo-event-id";

    //consumer常量
    public static final String MERCHANT_ADD_PRODUCT_GROUP = "merchant-add-group";
    public static final String USER_ORDER_CREATE_GROUP = "user-create-group";
    public static final String DELIVERY_CREATE_GROUP = "delivery-create-group";
    public static final String DELIVERY_COMPLETED_GROUP = "delivery-completed-group";
}
