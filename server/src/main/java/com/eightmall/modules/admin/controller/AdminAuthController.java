package com.eightmall.modules.admin.controller;

import com.eightmall.common.annotation.AdminAuthRequired;
import com.eightmall.common.exception.UnauthorizedException;
import com.eightmall.common.security.AuthContext;
import com.eightmall.common.security.AuthUser;
import com.eightmall.modules.admin.dto.AdminLoginRequest;
import com.eightmall.modules.admin.dto.AdminLoginResponse;
import com.eightmall.modules.admin.dto.AdminProfileResponse;
import com.eightmall.modules.admin.service.AdminAccountService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/admin/auth")
/**
 * 管理员认证控制器。
 *
 * 当前提供后台账号密码登录和当前管理员信息查询。
 */
public class AdminAuthController {

    private final AdminAccountService adminAccountService;

    public AdminAuthController(AdminAccountService adminAccountService) {
        this.adminAccountService = adminAccountService;
    }

    /**
     * 管理员登录接口。
     */
    @PostMapping("/login")
    public AdminLoginResponse login(@Valid @RequestBody AdminLoginRequest request) {
        return adminAccountService.login(request);
    }

    /**
     * 获取当前已登录管理员信息。
     */
    @AdminAuthRequired
    @GetMapping("/me")
    public AdminProfileResponse me() {
        AuthUser authUser = AuthContext.get();
        if (authUser == null) {
            throw new UnauthorizedException("未登录");
        }
        return adminAccountService.getCurrentAdmin(authUser);
    }
}
