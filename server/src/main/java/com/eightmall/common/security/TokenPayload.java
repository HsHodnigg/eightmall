package com.eightmall.common.security;

/**
 * 自定义 token 的载荷结构。
 */
public class TokenPayload {

    private Long userId;
    private AuthRole role;
    private long expireAt;

    public TokenPayload() {
    }

    public TokenPayload(Long userId, AuthRole role, long expireAt) {
        this.userId = userId;
        this.role = role;
        this.expireAt = expireAt;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public AuthRole getRole() {
        return role;
    }

    public void setRole(AuthRole role) {
        this.role = role;
    }

    public long getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(long expireAt) {
        this.expireAt = expireAt;
    }
}
