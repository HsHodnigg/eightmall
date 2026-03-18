package com.eightmall.common.security;

import com.eightmall.common.exception.UnauthorizedException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
/**
 * 自定义 token 服务。
 *
 * 当前使用 payload + HMAC 签名的轻量实现，为后续切换正式 JWT 留出服务层位置。
 */
public class TokenService {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 生成指定角色的登录 token。
     */
    public String generateToken(Long userId, AuthRole role, String secret, long expireSeconds) {
        long expireAt = Instant.now().getEpochSecond() + expireSeconds;
        TokenPayload payload = new TokenPayload(userId, role, expireAt);
        try {
            String json = objectMapper.writeValueAsString(payload);
            String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(json.getBytes(StandardCharsets.UTF_8));
            String signature = sign(encodedPayload, secret);
            return encodedPayload + "." + signature;
        } catch (JsonProcessingException exception) {
            log.error("failed to generate token, userId={}, role={}", userId, role, exception);
            throw new IllegalStateException("token 生成失败", exception);
        }
    }

    /**
     * 解析并校验 token。
     */
    public TokenPayload parseToken(String token, String secret) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 2) {
                throw new UnauthorizedException("token 格式错误");
            }
            String payload = parts[0];
            String signature = parts[1];
            String expectedSignature = sign(payload, secret);
            if (!expectedSignature.equals(signature)) {
                throw new UnauthorizedException("token 校验失败");
            }
            String json = new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8);
            TokenPayload tokenPayload = objectMapper.readValue(json, TokenPayload.class);
            if (tokenPayload.getExpireAt() < Instant.now().getEpochSecond()) {
                throw new UnauthorizedException("token 已过期");
            }
            return tokenPayload;
        } catch (UnauthorizedException exception) {
            throw exception;
        } catch (Exception exception) {
            log.warn("failed to parse token due to unexpected error");
            throw new UnauthorizedException("token 非法");
        }
    }

    private String sign(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (Exception exception) {
            log.error("failed to sign token payload", exception);
            throw new IllegalStateException("token 签名失败", exception);
        }
    }
}
