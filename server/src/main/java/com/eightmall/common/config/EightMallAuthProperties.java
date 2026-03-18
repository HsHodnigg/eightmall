package com.eightmall.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "eightmall.auth")
/**
 * 鉴权相关配置。
 *
 * 包含用户端和管理端各自的 token 密钥与过期时间。
 */
public class EightMallAuthProperties {

    private String appSecret;
    private String adminSecret;
    private long tokenExpireSeconds = 604800L;

    public String getAppSecret() {
        return appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }

    public String getAdminSecret() {
        return adminSecret;
    }

    public void setAdminSecret(String adminSecret) {
        this.adminSecret = adminSecret;
    }

    public long getTokenExpireSeconds() {
        return tokenExpireSeconds;
    }

    public void setTokenExpireSeconds(long tokenExpireSeconds) {
        this.tokenExpireSeconds = tokenExpireSeconds;
    }
}
