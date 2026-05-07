package com.zwnsyw.zwwwspringbootbasetemplate.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户性别枚举
 *
 * @author Zwww
 */
@Getter
@RequiredArgsConstructor
public enum UserGenderEnum {

    MALE("MALE", "男"),
    FEMALE("FEMALE", "女"),
    UNKNOWN("UNKNOWN", "保密");

    private static final Map<String, UserGenderEnum> CODE_MAP = Arrays.stream(values())
            .collect(Collectors.toMap(e -> e.code.toUpperCase(), Function.identity()));

    @EnumValue
    private final String code;

    @JsonValue
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static UserGenderEnum fromCode(String code) {
        if (code == null) {
            return UNKNOWN;
        }
        return CODE_MAP.getOrDefault(code.toUpperCase(), UNKNOWN);
    }

    /**
     * 校验code是否有效
     */
    public static boolean isValid(String code) {
        return code != null && CODE_MAP.containsKey(code.toUpperCase());
    }
}