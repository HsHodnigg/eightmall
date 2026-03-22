package com.eightmall.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 微信小程序配置属性。
 *
 * 包含 AppId、AppSecret 以及 mock 模式开关。
 */
@ConfigurationProperties(prefix = "eightmall.wechat")
public class EightMallWechatProperties {

    private String appId = "";
    private String appSecret = "";
    /**
     * 是否开启 mock 模式。默认 false，避免非本地环境误用 mock 登录。
     */
    private boolean mockEnabled = false;

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAppSecret() {
        return appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }

    public boolean isMockEnabled() {
        return mockEnabled;
    }

    public void setMockEnabled(boolean mockEnabled) {
        this.mockEnabled = mockEnabled;
    }
}
