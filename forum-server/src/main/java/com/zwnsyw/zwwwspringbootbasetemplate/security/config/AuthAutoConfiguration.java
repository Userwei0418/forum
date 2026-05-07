package com.zwnsyw.zwwwspringbootbasetemplate.security.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.config.AppProperties;
import com.zwnsyw.zwwwspringbootbasetemplate.security.condition.ConditionalOnJwtMode;
import com.zwnsyw.zwwwspringbootbasetemplate.security.condition.ConditionalOnSessionMode;
import com.zwnsyw.zwwwspringbootbasetemplate.security.jwt.JwtTokenBlacklist;
import com.zwnsyw.zwwwspringbootbasetemplate.security.jwt.JwtTokenProvider;
import com.zwnsyw.zwwwspringbootbasetemplate.security.session.InMemorySessionStore;
import com.zwnsyw.zwwwspringbootbasetemplate.security.session.RedisSessionStore;
import com.zwnsyw.zwwwspringbootbasetemplate.security.session.SessionCookieManager;
import com.zwnsyw.zwwwspringbootbasetemplate.security.session.SessionStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import javax.annotation.PostConstruct;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AuthAutoConfiguration {

    private final AppProperties appProperties;

    @PostConstruct
    public void logAuthMode() {
        AppProperties.AuthConfig authConfig = appProperties.getAuth();
        log.info("========================================");
        log.info("认证模式配置:");
        log.info("  - 模式: {}", authConfig.getMode());
        log.info("  - 支持 Session: {}", authConfig.supportsSession());
        log.info("  - 支持 JWT: {}", authConfig.supportsJwt());
        if (authConfig.isHybridMode()) {
            log.info("  - 混合优先级: {}", authConfig.getHybridPriority());
        }
        log.info("========================================");
    }

    // ==================== JWT 相关 Bean ====================

    @Bean
    @ConditionalOnJwtMode
    @ConditionalOnMissingBean
    public JwtTokenProvider jwtTokenProvider() {
        log.info("初始化 JwtTokenProvider (JWT 模式已启用)");
        return new JwtTokenProvider(appProperties);
    }

    @Bean
    @ConditionalOnJwtMode
    @ConditionalOnMissingBean
    public JwtTokenBlacklist jwtTokenBlacklist(StringRedisTemplate stringRedisTemplate) {
        log.info("初始化 JwtTokenBlacklist (JWT 模式已启用)");
        return new JwtTokenBlacklist(stringRedisTemplate);
    }

    // ==================== Session 相关 Bean ====================

    @Bean
    @ConditionalOnSessionMode
    @ConditionalOnProperty(name = "app.session.store-type", havingValue = "memory", matchIfMissing = true)
    @ConditionalOnMissingBean(SessionStore.class)
    public SessionStore memorySessionStore() {
        log.info("初始化 MemorySessionStore (Session 模式 - 内存存储)");
        return new InMemorySessionStore(appProperties);
    }

    @Bean
    @ConditionalOnSessionMode
    @ConditionalOnProperty(name = "app.session.store-type", havingValue = "redis")
    @ConditionalOnMissingBean(SessionStore.class)
    public SessionStore redisSessionStore(StringRedisTemplate stringRedisTemplate, ObjectMapper objectMapper) {
        log.info("初始化 RedisSessionStore (Session 模式 - Redis 存储)");
        return new RedisSessionStore(stringRedisTemplate, appProperties, objectMapper);
    }

    @Bean
    @ConditionalOnSessionMode
    @ConditionalOnMissingBean
    public SessionCookieManager sessionCookieManager(SessionStore sessionStore) {
        log.info("初始化 SessionCookieManager (Session 模式已启用)");
        return new SessionCookieManager(sessionStore, appProperties);
    }
}