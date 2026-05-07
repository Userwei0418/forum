package com.zwnsyw.zwwwspringbootbasetemplate.model.enums;

import lombok.Getter;

@Getter
public enum TagCategoryEnum {
    GENERAL("GENERAL", "通用"),
    COURSE("COURSE", "课程"),
    JOB("JOB", "求职"),
    TECH("TECH", "技术");

    private final String code;
    private final String desc;

    TagCategoryEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
