package com.enums;

/** 异步下单请求状态，不等同于交易订单状态。 */
public enum OrderRequestStatus {
    /** 请求已受理，等待 Kafka 消费者处理。 */
    PENDING,

    /** 请求处理成功，交易订单已成功创建。 */
    SUCCESS,

    /** 请求处理失败，未能成功创建交易订单。 */
    FAILED
}
