package com.zwnsyw.zwwwspringbootbasetemplate.security.annotation;

import com.zwnsyw.zwwwspringbootbasetemplate.security.enums.Logical;

import java.lang.annotation.*;

/**
 * 角色校验注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresRole {

    /**
     * 需要的角色
     */
    String[] value();

    /**
     * 多个角色之间的逻辑关系
     */
    Logical logical() default Logical.AND;
}