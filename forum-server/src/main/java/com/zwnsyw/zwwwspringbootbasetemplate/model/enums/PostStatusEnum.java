package com.zwnsyw.zwwwspringbootbasetemplate.model.enums;

import lombok.Getter;

@Getter
public enum PostStatusEnum {
    DRAFT("DRAFT", "草稿"),
    PENDING("PENDING", "待审核"),
    PUBLISHED("PUBLISHED", "已发布"),
    REJECTED("REJECTED", "已拒绝"),
    HIDDEN("HIDDEN", "已隐藏");

    private final String code;
    private final String desc;

    PostStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
