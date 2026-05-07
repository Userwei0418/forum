package com.zwnsyw.zwwwspringbootbasetemplate.security.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {
    /** max requests in window */
    int max() default 10;
    /** window in seconds */
    int seconds() default 60;
    /** key prefix */
    String key() default "";
}
