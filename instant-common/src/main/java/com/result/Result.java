package com.result;

import com.exception.ErrorCode;
import java.util.Objects;

/** 统一响应包含业务码、消息和数据。 */
public final class Result<T> {
    private final int code;
    private final String message;
    private final T data;

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = Objects.requireNonNull(message, "message");
        this.data = data;
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), data);
    }

    public static Result<Void> success() {
        return success(null);
    }

    public static <T> Result<T> fail(ErrorCode errorCode) {
        return fail(errorCode, errorCode.getMessage());
    }

    public static <T> Result<T> fail(ErrorCode errorCode, String message) {
        Objects.requireNonNull(errorCode, "errorCode");
        if (errorCode == ErrorCode.SUCCESS) {
            throw new IllegalArgumentException("SUCCESS is not an error");
        }
        return new Result<>(errorCode.getCode(), message, null);
    }

    public int getCode() { return code; }
    public String getMessage() { return message; }
    public T getData() { return data; }
}
