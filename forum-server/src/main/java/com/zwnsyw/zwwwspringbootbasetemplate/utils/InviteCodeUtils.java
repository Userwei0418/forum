package com.zwnsyw.zwwwspringbootbasetemplate.utils;

import java.security.SecureRandom;

/**
 * 邀请码生成工具类
 * 生成格式形如：hB2zPgfMR4 的随机邀请码
 *
 * @author zheng
 */
public class InviteCodeUtils {

    /**
     * 邀请码字符集（大小写字母 + 数字，排除容易混淆的字符：0, O, l, I, 1）
     */
    private static final String CHAR_SET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";

    /**
     * 默认邀请码长度
     */
    private static final int DEFAULT_LENGTH = 10;

    /**
     * 安全随机数生成器
     */
    private static final SecureRandom RANDOM = new SecureRandom();

    private InviteCodeUtils() {
        // 私有构造函数，防止实例化
    }

    /**
     * 生成默认长度的邀请码
     *
     * @return 邀请码（10位）
     */
    public static String generate() {
        return generate(DEFAULT_LENGTH);
    }

    /**
     * 生成指定长度的邀请码
     *
     * @param length 邀请码长度
     * @return 邀请码
     */
    public static String generate(int length) {
        if (length <= 0) {
            length = DEFAULT_LENGTH;
        }
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(CHAR_SET.length());
            sb.append(CHAR_SET.charAt(index));
        }
        return sb.toString();
    }

    /**
     * 生成唯一邀请码（带重试机制）
     * 需要配合数据库唯一性检查使用
     *
     * @param existChecker 检查邀请码是否已存在的函数
     * @param maxRetry     最大重试次数
     * @return 唯一邀请码
     */
    public static String generateUnique(java.util.function.Predicate<String> existChecker, int maxRetry) {
        for (int i = 0; i < maxRetry; i++) {
            String code = generate();
            if (!existChecker.test(code)) {
                return code;
            }
        }
        // 如果多次重试仍然冲突，生成更长的邀请码降低冲突概率
        return generate(DEFAULT_LENGTH + 2);
    }

    /**
     * 生成唯一邀请码（默认最多重试5次）
     *
     * @param existChecker 检查邀请码是否已存在的函数
     * @return 唯一邀请码
     */
    public static String generateUnique(java.util.function.Predicate<String> existChecker) {
        return generateUnique(existChecker, 5);
    }
}