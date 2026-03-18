package com.eightmall.modules.user.dto;

/**
 * 小程序端登录返回体。
 */
public class AppLoginResponse {

    private String token;
    private AppUserProfileResponse user;

    public AppLoginResponse() {
    }

    public AppLoginResponse(String token, AppUserProfileResponse user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public AppUserProfileResponse getUser() {
        return user;
    }

    public void setUser(AppUserProfileResponse user) {
        this.user = user;
    }
}
