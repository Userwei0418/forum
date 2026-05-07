package com.zwnsyw.zwwwspringbootbasetemplate.utils;

import com.zwnsyw.zwwwspringbootbasetemplate.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * 密码加密工具类
 * <p>
 * 采用三层加盐策略：
 * 1. 静态盐（配置文件）- 全局固定，防止彩虹表攻击
 * 2. 动态盐（数据库 salt 字段）- 每用户唯一，防止批量破解
 * 3. BCrypt 随机盐 - 算法内置，每次加密不同
 * <p>
 * 最终密码 = BCrypt(静态盐 + 动态盐 + 原始密码)
 * </p>
 *
 * @author zwnsyw
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordUtils {

    private final AppProperties appProperties;

    /**
     * 动态盐长度（字节），Base64 编码后约 22 字符
     */
    private static final int DYNAMIC_SALT_LENGTH = 16;

    /**
     * 安全随机数生成器
     */
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * 生成动态盐
     * <p>
     * 使用 SecureRandom 生成密码学安全的随机字节，
     * 然后进行 Base64 编码便于存储
     * </p>
     *
     * @return Base64 编码的动态盐
     */
    public String generateSalt() {
        byte[] salt = new byte[DYNAMIC_SALT_LENGTH];
        SECURE_RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * 加密密码（使用动态盐）
     *
     * @param rawPassword 明文密码
     * @param dynamicSalt 动态盐（存储在数据库）
     * @return 加密后的密码
     */
    public String encrypt(String rawPassword, String dynamicSalt) {
        validateInputs(rawPassword, dynamicSalt);

        String enhancedPassword = enhance(rawPassword, dynamicSalt);
        String bcryptSalt = BCrypt.gensalt(appProperties.getSecurity().getBcryptStrength());
        return BCrypt.hashpw(enhancedPassword, bcryptSalt);
    }

    /**
     * 验证密码
     *
     * @param rawPassword       用户输入的明文密码
     * @param dynamicSalt       用户的动态盐（从数据库获取）
     * @param encryptedPassword 数据库中存储的加密密码
     * @return 是否匹配
     */
    public boolean verify(String rawPassword, String dynamicSalt, String encryptedPassword) {
        if (rawPassword == null || dynamicSalt == null || encryptedPassword == null) {
            return false;
        }

        try {
            String enhancedPassword = enhance(rawPassword, dynamicSalt);
            return BCrypt.checkpw(enhancedPassword, encryptedPassword);
        } catch (Exception e) {
            log.warn("密码验证异常: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 增强密码（静态盐 + 动态盐 + 原始密码）
     * <p>
     * 组合顺序：静态盐 + 动态盐 + 原始密码
     * 这样即使泄露了数据库（包含动态盐和加密密码），
     * 没有静态盐也无法破解
     * </p>
     */
    private String enhance(String rawPassword, String dynamicSalt) {
        String staticSalt = appProperties.getSecurity().getPasswordSalt();
        return staticSalt + dynamicSalt + rawPassword;
    }

    /**
     * 验证输入参数
     */
    private void validateInputs(String rawPassword, String dynamicSalt) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (dynamicSalt == null || dynamicSalt.isEmpty()) {
            throw new IllegalArgumentException("动态盐不能为空");
        }
    }

    /**
     * 检查密码是否需要重新加密（用于密码策略升级）
     *
     * @param encryptedPassword 加密后的密码
     * @return 是否需要重新加密
     */
    public boolean needsRehash(String encryptedPassword) {
        if (encryptedPassword == null || !encryptedPassword.startsWith("$2")) {
            return true;
        }

        try {
            // BCrypt 哈希格式: $2a$10$... 其中 10 是强度
            String[] parts = encryptedPassword.split("\\$");
            if (parts.length >= 3) {
                int currentStrength = Integer.parseInt(parts[2]);
                return currentStrength < appProperties.getSecurity().getBcryptStrength();
            }
        } catch (Exception e) {
            log.warn("解析密码哈希强度失败: {}", e.getMessage());
        }

        return true;
    }

    // ==================== 兼容旧版本（无动态盐）====================

    /**
     * 加密密码（无动态盐，仅用于兼容或测试）
     *
     * @deprecated 请使用 {@link #encrypt(String, String)}
     */
    @Deprecated
    public String encrypt(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }

        String staticSalt = appProperties.getSecurity().getPasswordSalt();
        String enhancedPassword = staticSalt + rawPassword;
        String bcryptSalt = BCrypt.gensalt(appProperties.getSecurity().getBcryptStrength());
        return BCrypt.hashpw(enhancedPassword, bcryptSalt);
    }

    /**
     * 验证密码（无动态盐，仅用于兼容旧数据）
     *
     * @deprecated 请使用 {@link #verify(String, String, String)}
     */
    @Deprecated
    public boolean verify(String rawPassword, String encryptedPassword) {
        if (rawPassword == null || encryptedPassword == null) {
            return false;
        }

        try {
            String staticSalt = appProperties.getSecurity().getPasswordSalt();
            String enhancedPassword = staticSalt + rawPassword;
            return BCrypt.checkpw(enhancedPassword, encryptedPassword);
        } catch (Exception e) {
            log.warn("密码验证异常（旧版）: {}", e.getMessage());
            return false;
        }
    }
}