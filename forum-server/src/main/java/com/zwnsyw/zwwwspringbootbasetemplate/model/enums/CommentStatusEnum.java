package com.zwnsyw.zwwwspringbootbasetemplate.model.enums;

import lombok.Getter;

@Getter
public enum CommentStatusEnum {
    VISIBLE("VISIBLE", "可见"),
    HIDDEN("HIDDEN", "已隐藏"),
    PENDING("PENDING", "待审核");

    private final String code;
    private final String desc;

    CommentStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
