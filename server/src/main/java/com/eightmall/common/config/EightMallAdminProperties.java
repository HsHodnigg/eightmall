package com.eightmall.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "eightmall.admin")
/**
 * 管理员初始化配置。
 *
 * 当前用于启动时生成默认管理员账号，后续可继续承接登录方式扩展配置。
 */
public class EightMallAdminProperties {

    private String defaultAccount = "admin";
    private String defaultPassword = "admin123456";

    public String getDefaultAccount() {
        return defaultAccount;
    }

    public void setDefaultAccount(String defaultAccount) {
        this.defaultAccount = defaultAccount;
    }

    public String getDefaultPassword() {
        return defaultPassword;
    }

    public void setDefaultPassword(String defaultPassword) {
        this.defaultPassword = defaultPassword;
    }
}
