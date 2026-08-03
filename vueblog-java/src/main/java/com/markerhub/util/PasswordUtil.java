package com.markerhub.util;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.BCrypt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 密码加密与校验工具类
 * <p>
 * 新密码统一使用 bcrypt 加盐存储，历史的裸 md5 密码在登录成功后自动升级。
 */
public class PasswordUtil {

    private static final String BCRYPT_PREFIX = "$2";

    private PasswordUtil() {
    }

    public static String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null || storedPassword.isEmpty()) {
            return false;
        }
        if (isBcrypt(storedPassword)) {
            try {
                return BCrypt.checkpw(rawPassword, storedPassword);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        // 兼容历史的md5密码
        return MessageDigest.isEqual(SecureUtil.md5(rawPassword).getBytes(StandardCharsets.UTF_8),
                storedPassword.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 存储的密码是否为需要升级的旧格式
     */
    public static boolean needsUpgrade(String storedPassword) {
        return !isBcrypt(storedPassword);
    }

    private static boolean isBcrypt(String storedPassword) {
        return storedPassword != null && storedPassword.startsWith(BCRYPT_PREFIX);
    }
}
