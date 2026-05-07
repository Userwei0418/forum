package com.zwnsyw.zwwwspringbootbasetemplate.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户角色枚举
 *
 * @author Zwww
 */
@Getter
@RequiredArgsConstructor
public enum UserRoleEnum {

    USER("USER", "普通用户"),
    VERIFIED("VERIFIED", "认证用户"),
    ALUMNI("ALUMNI", "校友/教师"),
    MODERATOR("MODERATOR", "版主"),
    ADMIN("ADMIN", "管理员"),
    BAN("BAN", "封禁用户");

    private static final Map<String, UserRoleEnum> CODE_MAP = Arrays.stream(values())
            .collect(Collectors.toMap(e -> e.code.toLowerCase(), Function.identity()));

    private final String code;
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static UserRoleEnum fromCode(String code) {
        if (code == null) {
            return USER;
        }
        return CODE_MAP.getOrDefault(code.toLowerCase(), USER);
    }

    /**
     * 校验code是否有效
     */
    public static boolean isValid(String code) {
        return code != null && CODE_MAP.containsKey(code.toLowerCase());
    }

    public boolean isAdmin() {
        return this == ADMIN;
    }

    public boolean isBanned() {
        return this == BAN;
    }

    public boolean isUser() {
        return this == USER;
    }
}