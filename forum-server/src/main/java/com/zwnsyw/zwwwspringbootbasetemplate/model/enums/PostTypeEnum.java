package com.zwnsyw.zwwwspringbootbasetemplate.model.enums;

import lombok.Getter;

@Getter
public enum PostTypeEnum {
    NORMAL("NORMAL", "普通帖"),
    RESOURCE("RESOURCE", "资源帖"),
    JOB("JOB", "求职帖"),
    QUESTION("QUESTION", "问答帖");

    private final String code;
    private final String desc;

    PostTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
