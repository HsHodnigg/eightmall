package com.eightmall.common.security;

/**
 * 当前请求的鉴权上下文。
 *
 * 通过 ThreadLocal 在一次请求链路内传递登录用户信息。
 */
public final class AuthContext {

    private static final ThreadLocal<AuthUser> HOLDER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(AuthUser authUser) {
        HOLDER.set(authUser);
    }

    public static AuthUser get() {
        return HOLDER.get();
    }

    public static Long getCurrentUserId() {
        AuthUser authUser = HOLDER.get();
        return authUser == null ? null : authUser.getId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
