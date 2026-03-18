package com.eightmall.common.security;

/**
 * 当前登录用户的轻量身份对象。
 *
 * 当前只保留 id 和角色，便于在框架层传递。
 */
public class AuthUser {

    private Long id;
    private AuthRole role;

    public AuthUser() {
    }

    public AuthUser(Long id, AuthRole role) {
        this.id = id;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AuthRole getRole() {
        return role;
    }

    public void setRole(AuthRole role) {
        this.role = role;
    }
}
