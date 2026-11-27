package com.neuedu.hospital.common.exception;

import com.neuedu.hospital.common.ResultCode;

/**
 * 业务异常：由业务代码主动抛出，由全局异常处理器统一转换为 Result
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(ResultCode.BUSINESS_ERROR.getCode(), message);
    }

    public BusinessException(ResultCode resultCode) {
        this(resultCode.getCode(), resultCode.getMessage());
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }

}
