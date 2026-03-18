package com.eightmall.modules.admin.service;

import com.eightmall.common.config.EightMallAdminProperties;
import com.eightmall.common.config.EightMallAuthProperties;
import com.eightmall.common.exception.UnauthorizedException;
import com.eightmall.common.security.AuthRole;
import com.eightmall.common.security.AuthUser;
import com.eightmall.common.security.TokenService;
import com.eightmall.common.utils.PasswordUtils;
import com.eightmall.modules.admin.dto.AdminLoginRequest;
import com.eightmall.modules.admin.dto.AdminLoginResponse;
import com.eightmall.modules.admin.dto.AdminProfileResponse;
import com.eightmall.modules.admin.entity.AdminUserEntity;
import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
/**
 * 管理员账号服务。
 *
 * 当前负责默认管理员初始化、账号密码登录和当前管理员信息查询。
 */
public class AdminAccountService {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountService.class);

    private final Map<String, AdminUserEntity> adminsByAccount = new ConcurrentHashMap<>();
    private final Map<Long, AdminUserEntity> adminsById = new ConcurrentHashMap<>();
    private final EightMallAdminProperties adminProperties;
    private final EightMallAuthProperties authProperties;
    private final TokenService tokenService;

    public AdminAccountService(
            EightMallAdminProperties adminProperties,
            EightMallAuthProperties authProperties,
            TokenService tokenService
    ) {
        this.adminProperties = adminProperties;
        this.authProperties = authProperties;
        this.tokenService = tokenService;
    }

    /**
     * 启动时初始化默认管理员账号。
     */
    @PostConstruct
    public void init() {
        LocalDateTime now = LocalDateTime.now();
        AdminUserEntity admin = new AdminUserEntity();
        admin.setId(1L);
        admin.setName("系统管理员");
        admin.setAccount(adminProperties.getDefaultAccount());
        admin.setPasswordHash(PasswordUtils.sha256(adminProperties.getDefaultPassword()));
        admin.setLoginType("password");
        admin.setStatus("active");
        admin.setCreatedAt(now);
        admin.setUpdatedAt(now);
        adminsByAccount.put(admin.getAccount(), admin);
        adminsById.put(admin.getId(), admin);
        log.info("initialized default admin account, account={}", admin.getAccount());
    }

    /**
     * 执行管理员登录。
     */
    public AdminLoginResponse login(AdminLoginRequest request) {
        if (!"password".equals(request.getLoginType())) {
            log.warn("unsupported admin login type, account={}, loginType={}",
                    request.getAccount(), request.getLoginType());
            throw new UnauthorizedException("当前仅支持账号密码登录");
        }
        AdminUserEntity admin = adminsByAccount.get(request.getAccount());
        if (admin == null || !PasswordUtils.matches(request.getPassword(), admin.getPasswordHash())) {
            log.warn("admin login failed, account={}", request.getAccount());
            throw new UnauthorizedException("账号或密码错误");
        }
        admin.setLastLoginAt(LocalDateTime.now());
        String token = tokenService.generateToken(
                admin.getId(),
                AuthRole.ADMIN,
                authProperties.getAdminSecret(),
                authProperties.getTokenExpireSeconds()
        );
        log.info("admin login success, adminId={}, account={}", admin.getId(), admin.getAccount());
        return new AdminLoginResponse(token, toProfile(admin));
    }

    /**
     * 查询当前登录管理员信息。
     */
    public AdminProfileResponse getCurrentAdmin(AuthUser authUser) {
        AdminUserEntity admin = adminsById.get(authUser.getId());
        return admin == null ? null : toProfile(admin);
    }

    private AdminProfileResponse toProfile(AdminUserEntity admin) {
        AdminProfileResponse profile = new AdminProfileResponse();
        profile.setId(admin.getId());
        profile.setName(admin.getName());
        profile.setAccount(admin.getAccount());
        return profile;
    }
}
