package com.neuedu.hospital.common;

import java.io.Serializable;

/**
 * 统一响应结果
 *
 * @param code      业务状态码
 * @param message   提示信息
 * @param data      业务数据
 * @param timestamp 服务端时间戳（毫秒）
 */
public record Result<T>(int code, String message, T data, long timestamp) implements Serializable {

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        return of(ResultCode.SUCCESS, data);
    }

    public static <T> Result<T> error(ResultCode resultCode) {
        return of(resultCode, null);
    }

    public static <T> Result<T> error(ResultCode resultCode, String message) {
        return of(resultCode.getCode(), message, null);
    }

    public static <T> Result<T> error(int code, String message) {
        return of(code, message, null);
    }

    private static <T> Result<T> of(ResultCode resultCode, T data) {
        return of(resultCode.getCode(), resultCode.getMessage(), data);
    }

    private static <T> Result<T> of(int code, String message, T data) {
        return new Result<>(code, message, data, System.currentTimeMillis());
    }

}
