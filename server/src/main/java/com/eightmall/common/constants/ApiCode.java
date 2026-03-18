package com.eightmall.common.constants;

/**
 * 统一业务状态码常量。
 */
public final class ApiCode {

    public static final int SUCCESS = 0;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int INTERNAL_ERROR = 500;

    private ApiCode() {
    }
}
