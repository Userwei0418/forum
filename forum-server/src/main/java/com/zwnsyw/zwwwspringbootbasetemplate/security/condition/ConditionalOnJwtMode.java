package com.zwnsyw.zwwwspringbootbasetemplate.security.condition;

import java.lang.annotation.*;

import org.springframework.context.annotation.Conditional;

/**
 * 条件注解：仅在支持 JWT 模式时加载
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Conditional(JwtModeCondition.class)
public @interface ConditionalOnJwtMode {
}