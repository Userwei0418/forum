package com.zwnsyw.zwwwspringbootbasetemplate.security.session;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.config.AppProperties;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Redis Session 存储实现
 * <p>
 * 适用场景：
 * - 生产环境
 * - 分布式部署
 * - 需要 Session 持久化
 * </p>
 *
 * ==================== Redis Key 设计 ====================
 *
 * Session 数据：session:{sessionId} -> JSON(LoginUserVO)
 * 用户映射：session:user:{userId} -> sessionId
 *
 * ==================== 启用条件 ====================
 *
 * 配置 app.session.store-type=redis 时自动启用
 * 需要配置 Redis 连接信息
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.session.store-type", havingValue = "redis")
public class RedisSessionStore implements SessionStore {

    private final StringRedisTemplate redisTemplate;
    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;

    /**
     * Session Key 前缀
     */
    private String sessionKeyPrefix;

    /**
     * 用户到 Session 映射的 Key 前缀
     */
    private String userSessionKeyPrefix;

    /**
     * 获取 Session 配置（便捷方法）
     */
    private AppProperties.SessionConfig getSessionConfig() {
        return appProperties.getSession();
    }

    @PostConstruct
    public void init() {
        AppProperties.SessionConfig config = getSessionConfig();
        sessionKeyPrefix = config.getRedisKeyPrefix();
        userSessionKeyPrefix = config.getRedisKeyPrefix() + "user:";

        log.info("RedisSessionStore initialized, keyPrefix: {}, timeout: {} minutes, sliding-window: {}",
                sessionKeyPrefix,
                config.getTimeoutMinutes(),
                config.isSlidingWindow());
    }

    @Override
    public String createSession(LoginUserVO user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("User or userId cannot be null");
        }

        AppProperties.SessionConfig config = getSessionConfig();

        // 生成唯一的 Session ID
        String sessionId = generateSessionId();
        String sessionKey = sessionKeyPrefix + sessionId;
        String userSessionKey = userSessionKeyPrefix + user.getId();
        int timeoutMinutes = config.getTimeoutMinutes();

        try {
            // 序列化用户信息
            String userJson = objectMapper.writeValueAsString(user);

            // 存储 Session
            redisTemplate.opsForValue().set(sessionKey, userJson, timeoutMinutes, TimeUnit.MINUTES);

            // 检查是否有旧 Session（单点登录）
            String oldSessionId = redisTemplate.opsForValue().get(userSessionKey);
            if (oldSessionId != null && !oldSessionId.equals(sessionId)) {
                // 删除旧 Session
                redisTemplate.delete(sessionKeyPrefix + oldSessionId);
                log.debug("Removed old session for user {}: {}", user.getId(), oldSessionId);
            }

            // 存储用户到 Session 的映射
            redisTemplate.opsForValue().set(userSessionKey, sessionId, timeoutMinutes, TimeUnit.MINUTES);

            log.debug("Session created in Redis: sessionId={}, userId={}, timeout={}min",
                    sessionId, user.getId(), timeoutMinutes);

            return sessionId;

        } catch (JsonProcessingException e) {
            log.error("Failed to serialize user for session: {}", e.getMessage());
            throw new RuntimeException("Session creation failed", e);
        }
    }

    @Override
    public LoginUserVO getSession(String sessionId) {
        if (sessionId == null) {
            return null;
        }

        String sessionKey = sessionKeyPrefix + sessionId;
        AppProperties.SessionConfig config = getSessionConfig();

        try {
            String userJson = redisTemplate.opsForValue().get(sessionKey);
            if (userJson == null) {
                return null;
            }

            // 滑动窗口：每次访问刷新过期时间
            if (config.isSlidingWindow()) {
                redisTemplate.expire(sessionKey, config.getTimeoutMinutes(), TimeUnit.MINUTES);
            }

            return objectMapper.readValue(userJson, LoginUserVO.class);

        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize session data: sessionId={}, error={}",
                    sessionId, e.getMessage());
            return null;
        }
    }

    @Override
    public boolean updateSession(String sessionId, LoginUserVO user) {
        if (sessionId == null || user == null) {
            return false;
        }

        String sessionKey = sessionKeyPrefix + sessionId;
        AppProperties.SessionConfig config = getSessionConfig();

        // 检查 Session 是否存在
        if (Boolean.FALSE.equals(redisTemplate.hasKey(sessionKey))) {
            return false;
        }

        try {
            String userJson = objectMapper.writeValueAsString(user);
            redisTemplate.opsForValue().set(sessionKey, userJson,
                    config.getTimeoutMinutes(), TimeUnit.MINUTES);

            log.debug("Session updated in Redis: sessionId={}, userId={}", sessionId, user.getId());
            return true;

        } catch (JsonProcessingException e) {
            log.error("Failed to update session: sessionId={}, error={}", sessionId, e.getMessage());
            return false;
        }
    }

    @Override
    public void removeSession(String sessionId) {
        if (sessionId == null) {
            return;
        }

        String sessionKey = sessionKeyPrefix + sessionId;

        // 先获取用户信息，用于清理用户映射
        try {
            String userJson = redisTemplate.opsForValue().get(sessionKey);
            if (userJson != null) {
                LoginUserVO user = objectMapper.readValue(userJson, LoginUserVO.class);
                if (user != null && user.getId() != null) {
                    redisTemplate.delete(userSessionKeyPrefix + user.getId());
                }
            }
        } catch (JsonProcessingException e) {
            log.warn("Failed to parse session for cleanup: {}", e.getMessage());
        }

        // 删除 Session
        redisTemplate.delete(sessionKey);
        log.debug("Session removed from Redis: sessionId={}", sessionId);
    }

    @Override
    public boolean existsSession(String sessionId) {
        if (sessionId == null) {
            return false;
        }
        return Boolean.TRUE.equals(redisTemplate.hasKey(sessionKeyPrefix + sessionId));
    }

    @Override
    public long getSessionTTL(String sessionId) {
        if (sessionId == null) {
            return -1;
        }

        Long ttl = redisTemplate.getExpire(sessionKeyPrefix + sessionId, TimeUnit.SECONDS);
        return ttl != null ? ttl : -1;
    }

    @Override
    public boolean refreshSession(String sessionId) {
        if (sessionId == null) {
            return false;
        }

        String sessionKey = sessionKeyPrefix + sessionId;
        AppProperties.SessionConfig config = getSessionConfig();

        if (Boolean.FALSE.equals(redisTemplate.hasKey(sessionKey))) {
            return false;
        }

        redisTemplate.expire(sessionKey, config.getTimeoutMinutes(), TimeUnit.MINUTES);
        log.debug("Session refreshed in Redis: sessionId={}", sessionId);
        return true;
    }

    @Override
    public int removeAllSessionsByUserId(Long userId) {
        if (userId == null) {
            return 0;
        }

        String userSessionKey = userSessionKeyPrefix + userId;
        String sessionId = redisTemplate.opsForValue().get(userSessionKey);

        if (sessionId != null) {
            redisTemplate.delete(sessionKeyPrefix + sessionId);
            redisTemplate.delete(userSessionKey);
            log.debug("Removed all sessions for user {}", userId);
            return 1;
        }

        return 0;
    }

    /**
     * 生成唯一的 Session ID
     */
    private String generateSessionId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 获取当前活跃 Session 数量（用于监控）
     * <p>
     * 注意：这个操作在大量 Session 时可能较慢
     * </p>
     */
    public long getActiveSessionCount() {
        Set<String> keys = redisTemplate.keys(sessionKeyPrefix + "*");
        // 排除用户映射的 key
        if (keys != null) {
            return keys.stream()
                    .filter(key -> !key.contains(":user:"))
                    .count();
        }
        return 0;
    }
}