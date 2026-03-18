package com.eightmall.common.exception;

/**
 * 业务异常基类。
 *
 * 用于在服务层和控制层之间传递可预期的业务错误码与错误信息。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
