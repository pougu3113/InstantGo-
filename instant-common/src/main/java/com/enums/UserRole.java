package com.enums;

/** 账号角色，与 sys_user.role 一致。 */
public enum UserRole {
    /** 消费者：浏览商家和商品、提交异步下单、支付并查看个人订单。 */
    CUSTOMER,

    /** 商家：维护商家信息和商品库存、处理已支付订单并创建配送任务。 */
    MERCHANT,

    /** 骑手：上线接单、抢占配送任务、上报位置并确认送达。 */
    RIDER,
}
