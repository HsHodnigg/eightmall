package com.eightmall.modules.user.controller;

import com.eightmall.common.annotation.AppAuthRequired;
import com.eightmall.common.exception.UnauthorizedException;
import com.eightmall.common.security.AuthContext;
import com.eightmall.common.security.AuthUser;
import com.eightmall.modules.user.dto.AppLoginRequest;
import com.eightmall.modules.user.dto.AppLoginResponse;
import com.eightmall.modules.user.dto.AppUserProfileResponse;
import com.eightmall.modules.user.service.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/app/auth")
/**
 * 小程序端认证控制器。
 *
 * 当前提供微信登录骨架接口和当前用户信息查询。
 */
public class AppAuthController {

    private final UserAccountService userAccountService;

    public AppAuthController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    /**
     * 微信登录骨架接口。
     */
    @PostMapping("/wechat-login")
    public AppLoginResponse wechatLogin(@Valid @RequestBody AppLoginRequest request) {
        return userAccountService.loginByWechat(request);
    }

    /**
     * 获取当前登录用户信息。
     */
    @AppAuthRequired
    @GetMapping("/me")
    public AppUserProfileResponse me() {
        AuthUser authUser = AuthContext.get();
        if (authUser == null) {
            throw new UnauthorizedException("未登录");
        }
        return userAccountService.getCurrentUserProfile(authUser);
    }
}
