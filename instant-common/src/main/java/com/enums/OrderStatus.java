package com.enums;

/** 交易订单状态，与 orders.status 一致。 */
public enum OrderStatus {
    /** 订单已创建，等待消费者完成支付。 */
    PENDING_PAYMENT,

    /** 消费者已完成支付，等待商家处理。 */
    PAID,

    /** 商家已接单，订单进入履约及配送流程。 */
    FULFILLING,

    /** 配送已完成，订单交易流程结束。 */
    COMPLETED,

    /** 订单已取消，例如支付超时或订单处理失败。 */
    CANCELLED;

    public String getCode() {
        return name();
    }
}
