package com.zwnsyw.zwwwspringbootbasetemplate.security.annotation;

import com.zwnsyw.zwwwspringbootbasetemplate.security.enums.Logical;

import java.lang.annotation.*;

/**
 * 权限校验注解
 * <p>
 * 使用示例：
 * - @RequiresPermission("system:user:add")         单个权限
 * - @RequiresPermission(value = {"user:add", "user:edit"}, logical = Logical.OR)  任一权限
 * </p>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {

    /**
     * 需要的权限码
     */
    String[] value();

    /**
     * 多个权限之间的逻辑关系
     */
    Logical logical() default Logical.AND;
}