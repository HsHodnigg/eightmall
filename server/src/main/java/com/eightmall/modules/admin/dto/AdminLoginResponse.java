package com.eightmall.modules.admin.dto;

/**
 * 管理员登录返回体。
 */
public class AdminLoginResponse {

    private String token;
    private AdminProfileResponse admin;

    public AdminLoginResponse() {
    }

    public AdminLoginResponse(String token, AdminProfileResponse admin) {
        this.token = token;
        this.admin = admin;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public AdminProfileResponse getAdmin() {
        return admin;
    }

    public void setAdmin(AdminProfileResponse admin) {
        this.admin = admin;
    }
}
