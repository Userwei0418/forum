package com.zwnsyw.zwwwspringbootbasetemplate.security.condition;

import com.zwnsyw.zwwwspringbootbasetemplate.config.AppProperties.AuthConfig.AuthMode;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * JWT 模式条件
 */
public class JwtModeCondition implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        String mode = context.getEnvironment().getProperty("app.auth.mode", "SESSION");
        AuthMode authMode = AuthMode.valueOf(mode.toUpperCase());
        return authMode == AuthMode.JWT || authMode == AuthMode.HYBRID;
    }
}