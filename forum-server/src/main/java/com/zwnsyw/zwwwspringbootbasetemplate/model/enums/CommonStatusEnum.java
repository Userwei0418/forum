package com.zwnsyw.zwwwspringbootbasetemplate.model.enums;

import lombok.Getter;

@Getter
public enum CommonStatusEnum {
    ENABLE(1, "启用"),
    DISABLE(0, "禁用");

    private final int code;
    private final String desc;

    CommonStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
