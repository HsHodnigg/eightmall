package com.eightmall.common.exception;

import com.eightmall.common.constants.ApiCode;

/**
 * 鉴权失败异常。
 *
 * 用于统一返回 401 语义的业务错误。
 */
public class UnauthorizedException extends BusinessException {

    public UnauthorizedException(String message) {
        super(ApiCode.UNAUTHORIZED, message);
    }
}
