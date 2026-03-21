package com.eightmall.modules.user.service;

import com.eightmall.common.config.EightMallAuthProperties;
import com.eightmall.common.security.AuthRole;
import com.eightmall.common.security.AuthUser;
import com.eightmall.common.security.TokenService;
import com.eightmall.modules.user.dto.AppLoginRequest;
import com.eightmall.modules.user.dto.AppLoginResponse;
import com.eightmall.modules.user.dto.AppUserProfileResponse;
import com.eightmall.modules.user.entity.UserEntity;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
/**
 * 用户账号服务。
 *
 * 当前负责微信登录骨架、用户自动创建和当前用户信息查询。
 */
public class UserAccountService {

    private static final Logger log = LoggerFactory.getLogger(UserAccountService.class);

    private final Map<String, UserEntity> usersByOpenId = new ConcurrentHashMap<>();
    private final Map<Long, UserEntity> usersById = new ConcurrentHashMap<>();
    private final AtomicLong userIdGenerator = new AtomicLong(1);
    private final TokenService tokenService;
    private final EightMallAuthProperties authProperties;

    public UserAccountService(TokenService tokenService, EightMallAuthProperties authProperties) {
        this.tokenService = tokenService;
        this.authProperties = authProperties;
    }

    /**
     * 执行微信登录骨架流程。
     */
    public AppLoginResponse loginByWechat(AppLoginRequest request) {
        String openId = "mock_" + request.getCode().trim();
        UserEntity user = usersByOpenId.computeIfAbsent(openId, key -> createUser(key, request));
        user.setLastLoginAt(LocalDateTime.now());
        if (request.getNickname() != null && !request.getNickname().isBlank()) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null && !request.getAvatar().isBlank()) {
            user.setAvatar(request.getAvatar());
        }
        usersById.put(user.getId(), user);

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
        UserEntity user = usersById.get(authUser.getId());
        return user == null ? null : toProfile(user);
    }

    private UserEntity createUser(String openId, AppLoginRequest request) {
        LocalDateTime now = LocalDateTime.now();
        UserEntity user = new UserEntity();
        user.setId(userIdGenerator.getAndIncrement());
        user.setOpenId(openId);
        user.setNickname(request.getNickname());
        user.setAvatar(request.getAvatar());
        user.setStatus("active");
        user.setLastLoginAt(now);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        usersById.put(user.getId(), user);
        log.info("created mock app user, userId={}, openId={}", user.getId(), user.getOpenId());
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
