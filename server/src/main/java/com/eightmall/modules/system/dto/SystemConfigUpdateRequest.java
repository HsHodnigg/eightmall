package com.eightmall.modules.system.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 系统配置更新请求 DTO。
 */
public class SystemConfigUpdateRequest {

    @NotNull(message = "配置值不能为空")
    private String configValue;

    public String getConfigValue() {
        return configValue;
    }

    public void setConfigValue(String configValue) {
        this.configValue = configValue;
    }
}
