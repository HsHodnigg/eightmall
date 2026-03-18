package com.eightmall.common.security;

import com.eightmall.common.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 鉴权辅助方法。
 */
public final class AuthHelper {

    private AuthHelper() {
    }

    public static String extractBearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new UnauthorizedException("未登录或 token 缺失");
        }
        return header.substring(7);
    }
}
