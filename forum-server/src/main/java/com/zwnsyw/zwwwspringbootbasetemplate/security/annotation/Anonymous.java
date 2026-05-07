package com.zwnsyw.zwwwspringbootbasetemplate.security.annotation;

import java.lang.annotation.*;

/**
 * 标记接口允许匿名访问（无需登录）
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Anonymous {
}