package com.exception;

/** Demo V1.0 统一业务错误码；HTTP 状态由接口层设置。 */
public enum ErrorCode {
    SUCCESS(0, 200, "success"),
    PARAM_INVALID(1001, 400, "参数非法"),
    UNAUTHORIZED(1002, 401, "登录失败或令牌失效"),
    FORBIDDEN(1003, 403, "权限不足"),
    NOT_FOUND(1004, 404, "资源不存在"),
    TOO_MANY_REQUESTS(1005, 429, "请求过于频繁"),
    IDEMPOTENCY_CONFLICT(1006, 409, "幂等请求内容冲突"),
    VERSION_CONFLICT(1007, 409, "数据版本冲突"),
    STOCK_NOT_ENOUGH(3001, 409, "商品库存不足"),
    ORDER_STATUS_ERROR(4001, 409, "订单状态冲突"),
    PAYMENT_TIMEOUT(4002, 409, "支付超时"),
    RIDER_NOT_ACCEPTING(6001, 409, "骑手不允许接单"),
    RIDER_CAPACITY_FULL(6002, 409, "骑手容量已满"),
    TASK_ALREADY_ACCEPTED(6003, 409, "配送任务已被领取"),
    LOCATION_SESSION_EXPIRED(6004, 409, "定位会话失效"),
    SYSTEM_ERROR(9001, 500, "系统异常"),
    SERVICE_UNAVAILABLE(9002, 503, "服务暂时不可用");

    private final int code;
    private final int httpStatus;
    private final String message;

    ErrorCode(int code, int httpStatus, String message) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.message = message;
    }

    public int getCode() { return code; }
    public int getHttpStatus() { return httpStatus; }
    public String getMessage() { return message; }
}
