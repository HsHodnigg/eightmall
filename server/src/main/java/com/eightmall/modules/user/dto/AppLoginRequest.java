package com.eightmall.modules.user.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 小程序端登录请求体。
 */
public class AppLoginRequest {

    @NotBlank(message = "code 不能为空")
    private String code;
    private String nickname;
    private String avatar;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}
