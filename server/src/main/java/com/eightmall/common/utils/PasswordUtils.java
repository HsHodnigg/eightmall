package com.eightmall.common.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 密码处理工具类。
 *
 * 当前仅提供基础哈希能力，满足管理员账号密码登录的最小闭环。
 */
public final class PasswordUtils {

    private PasswordUtils() {
    }

    /**
     * 计算字符串的 SHA-256 哈希值。
     */
    public static String sha256(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte aByte : bytes) {
                builder.append(String.format("%02x", aByte));
            }
            return builder.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("密码处理失败", exception);
        }
    }

    /**
     * 校验原始密码与哈希值是否匹配。
     */
    public static boolean matches(String raw, String hash) {
        return sha256(raw).equals(hash);
    }
}
