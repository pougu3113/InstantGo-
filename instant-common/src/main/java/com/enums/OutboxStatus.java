package com.enums;

/** Outbox 可靠消息的投递状态。 */
public enum OutboxStatus {
    /** 消息已写入 Outbox，等待扫描投递。 */
    PENDING,

    /** 消息已被投递任务取出，正在发送到 Kafka。 */
    SENDING,

    /** 消息已成功发送到 Kafka。 */
    SENT,

    /** 消息多次投递失败，进入终止状态，等待人工排查或补偿。 */
    DEAD
}
