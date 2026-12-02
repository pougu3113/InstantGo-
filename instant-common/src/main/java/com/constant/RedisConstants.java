package com.constant;

/** Redis Key 约定；实际连接、TTL 与并发逻辑由业务服务实现。 */
public final class RedisConstants {
    private RedisConstants() {}

    public static final String MERCHANT_INFO_PREFIX = "cache:merchant:";
    public static final String PRODUCT_INFO_PREFIX = "cache:product:";
    public static final String PRODUCT_AVAILABLE_PREFIX = "product:available:";
    public static final String DELIVERY_ORDER_PREFIX = "order:delivery:";

    public static final String PRODUCT_LOCK_PREFIX = "lock:product:";
    public static final String STOCK_LOCK_PREFIX = "lock:stock:";
    public static final String MERCHANT_LOCK_PREFIX = "lock:merchant:";
    public static final String DELIVERY_LOCK_PREFIX = "lock:delivery:";
    public static final String DELIVERY_GET_LOCK_PREFIX = "lock:delivery:get:";
}
