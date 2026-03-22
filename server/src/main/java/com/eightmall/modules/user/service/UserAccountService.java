package com.eightmall.modules.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eightmall.common.config.EightMallAuthProperties;
import com.eightmall.common.security.AuthRole;
import com.eightmall.common.security.AuthUser;
import com.eightmall.common.security.TokenService;
import com.eightmall.modules.user.dto.AppLoginRequest;
import com.eightmall.modules.user.dto.AppLoginResponse;
import com.eightmall.modules.user.dto.AppUserProfileResponse;
import com.eightmall.modules.user.entity.UserEntity;
import com.eightmall.modules.user.mapper.UserMapper;
import com.eightmall.modules.user.service.WechatAuthClient.WechatSessionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
/**
 * 用户账号服务。
 *
 * 当前负责微信登录骨架、用户自动创建和当前用户信息查询。
 */
public class UserAccountService {

    private static final Logger log = LoggerFactory.getLogger(UserAccountService.class);

    private final UserMapper userMapper;
    private final TokenService tokenService;
    private final EightMallAuthProperties authProperties;
    private final WechatAuthClient wechatAuthClient;

    public UserAccountService(UserMapper userMapper, TokenService tokenService, 
            EightMallAuthProperties authProperties, WechatAuthClient wechatAuthClient) {
        this.userMapper = userMapper;
        this.tokenService = tokenService;
        this.authProperties = authProperties;
        this.wechatAuthClient = wechatAuthClient;
    }

    /**
     * 执行微信登录骨架流程。
     */
    public AppLoginResponse loginByWechat(AppLoginRequest request) {
        // 调用微信 code2session 获取 openId（mock 模式下返回 mock_{code}）
        WechatSessionResponse sessionResponse = wechatAuthClient.code2session(request.getCode());
        String openId = sessionResponse.getOpenid();
        String unionId = sessionResponse.getUnionid();
        
        // 查找或创建用户
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserEntity::getOpenId, openId);
        UserEntity user = userMapper.selectOne(wrapper);
        
        LocalDateTime now = LocalDateTime.now();
        if (user == null) {
            user = createUser(openId, unionId, request, now);
        } else {
            // 更新用户信息
            user.setLastLoginAt(now);
            if (request.getNickname() != null && !request.getNickname().isBlank()) {
                user.setNickname(request.getNickname());
            }
            if (request.getAvatar() != null && !request.getAvatar().isBlank()) {
                user.setAvatar(request.getAvatar());
            }
            if (unionId != null && !unionId.isBlank()) {
                user.setUnionId(unionId);
            }
            user.setUpdatedAt(now);
            userMapper.updateById(user);
        }

        String token = tokenService.generateToken(
                user.getId(),
                AuthRole.APP_USER,
                authProperties.getAppSecret(),
                authProperties.getTokenExpireSeconds()
        );
        log.info("app user login success, userId={}, openId={}", user.getId(), user.getOpenId());
        return new AppLoginResponse(token, toProfile(user));
    }

    /**
     * 查询当前登录用户信息。
     */
    public AppUserProfileResponse getCurrentUserProfile(AuthUser authUser) {
        UserEntity user = userMapper.selectById(authUser.getId());
        return user == null ? null : toProfile(user);
    }

    private UserEntity createUser(String openId, String unionId, AppLoginRequest request, LocalDateTime now) {
        UserEntity user = new UserEntity();
        user.setOpenId(openId);
        user.setUnionId(unionId);
        user.setNickname(request.getNickname());
        user.setAvatar(request.getAvatar());
        user.setStatus("active");
        user.setLastLoginAt(now);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userMapper.insert(user);
        log.info("created app user, userId={}, openId={}", user.getId(), user.getOpenId());
        return user;
    }

    private AppUserProfileResponse toProfile(UserEntity user) {
        AppUserProfileResponse profile = new AppUserProfileResponse();
        profile.setId(user.getId());
        profile.setOpenId(user.getOpenId());
        profile.setNickname(user.getNickname());
        profile.setAvatar(user.getAvatar());
        profile.setPhone(user.getPhone());
        return profile;
    }
}
