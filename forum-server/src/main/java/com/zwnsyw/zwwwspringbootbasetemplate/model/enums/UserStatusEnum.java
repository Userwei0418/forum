package com.zwnsyw.zwwwspringbootbasetemplate.model.enums;

import lombok.Getter;

/**
 * 用户状态枚举
 *
 * @author Zwww
 */
@Getter
public enum UserStatusEnum {

    ACTIVE("ACTIVE", "正常"),
    DISABLED("DISABLED", "永久禁用"),
    LOCKED("LOCKED", "锁定"),
    BANNED("BANNED", "临时封禁"),
    MUTED_POST("MUTED_POST", "禁止发帖"),
    MUTED_COMMENT("MUTED_COMMENT", "禁止评论");

    private final String code;
    private final String desc;

    UserStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 校验状态值是否有效
     */
    public static boolean isValid(String code) {
        for (UserStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 根据 code 获取枚举
     */
    public static UserStatusEnum fromCode(String code) {
        for (UserStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}