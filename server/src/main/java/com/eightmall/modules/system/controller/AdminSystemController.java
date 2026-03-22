package com.eightmall.modules.system.controller;

import com.eightmall.common.annotation.AdminAuthRequired;
import com.eightmall.modules.system.dto.SystemConfigResponse;
import com.eightmall.modules.system.dto.SystemConfigUpdateRequest;
import com.eightmall.modules.system.service.SystemConfigService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 系统配置管理控制器。
 */
@Validated
@RestController
@RequestMapping("/api/admin/system")
public class AdminSystemController {

    private final SystemConfigService systemConfigService;

    public AdminSystemController(SystemConfigService systemConfigService) {
        this.systemConfigService = systemConfigService;
    }

    /**
     * 获取所有系统配置。
     */
    @AdminAuthRequired
    @GetMapping("/configs")
    public List<SystemConfigResponse> getAllConfigs() {
        return systemConfigService.getAllConfigs();
    }

    /**
     * 更新指定配置。
     */
    @AdminAuthRequired
    @PatchMapping("/configs/{key}")
    public Boolean updateConfig(
            @PathVariable String key,
            @Valid @RequestBody SystemConfigUpdateRequest request
    ) {
        systemConfigService.updateByKey(key, request.getConfigValue());
        return true;
    }
}
