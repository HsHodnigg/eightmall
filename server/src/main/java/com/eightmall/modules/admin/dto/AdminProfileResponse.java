package com.eightmall.modules.admin.dto;

/**
 * 管理员信息返回体。
 */
public class AdminProfileResponse {

    private Long id;
    private String name;
    private String account;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }
}
