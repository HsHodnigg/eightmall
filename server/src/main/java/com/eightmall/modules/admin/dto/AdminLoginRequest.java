package com.eightmall.modules.admin.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 管理员登录请求体。
 *
 * loginType 当前默认 password，并为后续短信验证码登录预留字段。
 */
public class AdminLoginRequest {

    @NotBlank(message = "account 不能为空")
    private String account;

    @NotBlank(message = "password 不能为空")
    private String password;

    private String loginType = "password";

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getLoginType() {
        return loginType;
    }

    public void setLoginType(String loginType) {
        this.loginType = loginType;
    }
}
