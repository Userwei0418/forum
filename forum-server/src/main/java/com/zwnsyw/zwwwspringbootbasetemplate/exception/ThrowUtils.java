package com.zwnsyw.zwwwspringbootbasetemplate.exception;

/**
 * 异常抛出工具类
 * 简化异常抛出的语法，使代码更简洁
 *
 * 使用示例：
 * ThrowUtils.throwIf(user == null, ErrorCode.USER_NOT_FOUND);
 * ThrowUtils.throwIf(price <= 0, ErrorCode.BID_PRICE_TOO_LOW, "价格必须大于0");
 */
public class ThrowUtils {


    /**
     * 条件成立则抛异常（基础方法）
     */
    public static void throwIf(boolean condition, RuntimeException exception) {
        if (condition) {
            throw exception;
        }
    }

    /**
     * 条件成立则抛业务异常
     */
    public static void throwIf(boolean condition, ErrorCode errorCode) {
        if (condition) {
            throw new BusinessException(errorCode);
        }
    }

    /**
     * 条件成立则抛业务异常（支持自定义描述）
     */
    public static void throwIf(boolean condition, ErrorCode errorCode, String description) {
        if (condition) {
            throw new BusinessException(errorCode, description);
        }
    }

    /**
     * 对象为null时抛异常
     */
    public static <T> T throwIfNull(T obj, ErrorCode errorCode) {
        if (obj == null) {
            throw new BusinessException(errorCode);
        }
        return obj;
    }

    /**
     * 对象为null时抛异常（支持自定义描述）
     */
    public static <T> T throwIfNull(T obj, ErrorCode errorCode, String description) {
        if (obj == null) {
            throw new BusinessException(errorCode, description);
        }
        return obj;
    }

    /**
     * 字符串为空时抛异常
     */
    public static String throwIfBlank(String str, ErrorCode errorCode) {
        if (str == null || str.trim().isEmpty()) {
            throw new BusinessException(errorCode);
        }
        return str;
    }

    /**
     * 字符串为空时抛异常（支持自定义描述）
     */
    public static String throwIfBlank(String str, ErrorCode errorCode, String description) {
        if (str == null || str.trim().isEmpty()) {
            throw new BusinessException(errorCode, description);
        }
        return str;
    }

    /**
     * 集合为空时抛异常
     */
    public static <T> T throwIfEmpty(T collection, ErrorCode errorCode) {
        if (collection == null || (collection instanceof java.util.Collection && ((java.util.Collection<?>) collection).isEmpty())) {
            throw new BusinessException(errorCode);
        }
        return collection;
    }

    /**
     * 集合为空时抛异常（支持自定义描述）
     */
    public static <T> T throwIfEmpty(T collection, ErrorCode errorCode, String description) {
        if (collection == null || (collection instanceof java.util.Collection && ((java.util.Collection<?>) collection).isEmpty())) {
            throw new BusinessException(errorCode, description);
        }
        return collection;
    }
}