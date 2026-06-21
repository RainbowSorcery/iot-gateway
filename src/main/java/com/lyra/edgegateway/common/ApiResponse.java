package com.lyra.edgegateway.common;

import java.time.Instant;

public record ApiResponse<T>(
        int code,
        String message,
        T data,
        long timestamp
) {

    // 统一成功响应入口，Controller 层只需要包装业务数据。
    public static <T> ApiResponse<T> success(T data) {
        return of(ApiCode.SUCCESS, ApiCode.SUCCESS.getMessage(), data);
    }

    public static <T> ApiResponse<T> success() {
        return success(null);
    }

    public static <T> ApiResponse<T> fail(ApiCode apiCode) {
        return of(apiCode, apiCode.getMessage(), null);
    }

    public static <T> ApiResponse<T> fail(ApiCode apiCode, String message) {
        return of(apiCode, message, null);
    }

    private static <T> ApiResponse<T> of(ApiCode apiCode, String message, T data) {
        // timestamp 使用毫秒时间戳，方便前端日志和接口排查对齐。
        return new ApiResponse<>(apiCode.getCode(), message, data, Instant.now().toEpochMilli());
    }
}
