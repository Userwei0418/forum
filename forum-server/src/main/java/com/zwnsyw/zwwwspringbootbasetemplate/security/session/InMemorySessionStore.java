package com.zwnsyw.zwwwspringbootbasetemplate.security.session;

import com.zwnsyw.zwwwspringbootbasetemplate.config.AppProperties;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 内存 Session 存储实现
 * <p>
 * 适用场景：
 * - 开发环境
 * - 单机部署
 * - 测试环境
 * </p>
 *
 * ==================== 注意事项 ====================
 *
 * 1. 服务重启后 Session 会丢失
 * 2. 不支持分布式部署（多实例间 Session 不共享）
 * 3. 需要定期清理过期 Session，防止内存泄漏
 *
 * ==================== 启用条件 ====================
 *
 * 配置 app.session.store-type=memory 时自动启用
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.session.store-type", havingValue = "memory", matchIfMissing = true)
public class InMemorySessionStore implements SessionStore {

    private final AppProperties appProperties;

    /**
     * 获取 Session 配置（便捷方法）
     */
    private AppProperties.SessionConfig getSessionConfig() {
        return appProperties.getSession();
    }

    /**
     * Session 数据结构
     */
    @Data
    private static class SessionData {
        private LoginUserVO user;
        private long expiryTime;  // 过期时间戳（毫秒）
        private long createTime;  // 创建时间戳

        public boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }

        public long getRemainingTTL() {
            long remaining = (expiryTime - System.currentTimeMillis()) / 1000;
            return remaining > 0 ? remaining : -1;
        }
    }

    /**
     * Session 存储容器（线程安全）
     */
    private final Map<String, SessionData> sessions = new ConcurrentHashMap<>();

    /**
     * 用户 ID 到 Session ID 的映射（用于强制下线）
     */
    private final Map<Long, String> userSessionMap = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        AppProperties.SessionConfig config = getSessionConfig();
        log.info("InMemorySessionStore initialized, timeout: {} minutes, sliding-window: {}",
                config.getTimeoutMinutes(),
                config.isSlidingWindow());
    }

    /**
     * 定时清理过期 Session
     * <p>
     * 每 5 分钟执行一次，清理过期的 Session，防止内存泄漏
     * </p>
     */
    @Scheduled(fixedDelayString = "${app.session.cleanup-interval-ms:300000}")
    public void cleanupExpiredSessions() {
        if (sessions.isEmpty()) {
            return;
        }

        AtomicInteger count = new AtomicInteger(0);
        long now = System.currentTimeMillis();

        sessions.entrySet().removeIf(entry -> {
            boolean expired = entry.getValue().getExpiryTime() < now;
            if (expired) {
                // 同时清理用户映射
                LoginUserVO user = entry.getValue().getUser();
                if (user != null) {
                    userSessionMap.remove(user.getId());
                }
                count.incrementAndGet();
            }
            return expired;
        });

        if (count.get() > 0) {
            log.debug("Cleaned up {} expired sessions, remaining: {}", count.get(), sessions.size());
        }
    }

    @Override
    public String createSession(LoginUserVO user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("User or userId cannot be null");
        }

        AppProperties.SessionConfig config = getSessionConfig();

        // 生成唯一的 Session ID
        String sessionId = generateSessionId();
        long now = System.currentTimeMillis();
        long expiryTime = now + config.getTimeoutMs();

        // 创建 Session 数据
        SessionData data = new SessionData();
        data.setUser(user);
        data.setExpiryTime(expiryTime);
        data.setCreateTime(now);

        // 存储 Session
        sessions.put(sessionId, data);

        // 存储用户到 Session 的映射（用于强制下线）
        // 注意：这里会覆盖旧的 Session，实现"单点登录"效果
        String oldSessionId = userSessionMap.put(user.getId(), sessionId);
        if (oldSessionId != null && !oldSessionId.equals(sessionId)) {
            // 移除旧 Session
            sessions.remove(oldSessionId);
            log.debug("Removed old session for user {}: {}", user.getId(), oldSessionId);
        }

        log.debug("Session created: sessionId={}, userId={}, expiryTime={}",
                sessionId, user.getId(), expiryTime);

        return sessionId;
    }

    @Override
    public LoginUserVO getSession(String sessionId) {
        if (sessionId == null) {
            return null;
        }

        SessionData data = sessions.get(sessionId);
        if (data == null) {
            return null;
        }

        // 检查是否过期
        if (data.isExpired()) {
            removeSessionInternal(sessionId, data);
            log.debug("Session expired: sessionId={}", sessionId);
            return null;
        }

        AppProperties.SessionConfig config = getSessionConfig();

        // 滑动窗口：每次访问刷新过期时间
        if (config.isSlidingWindow()) {
            data.setExpiryTime(System.currentTimeMillis() + config.getTimeoutMs());
        }

        return data.getUser();
    }

    @Override
    public boolean updateSession(String sessionId, LoginUserVO user) {
        if (sessionId == null || user == null) {
            return false;
        }

        SessionData data = sessions.get(sessionId);
        if (data == null || data.isExpired()) {
            return false;
        }

        AppProperties.SessionConfig config = getSessionConfig();

        data.setUser(user);
        // 更新时也刷新过期时间
        data.setExpiryTime(System.currentTimeMillis() + config.getTimeoutMs());

        log.debug("Session updated: sessionId={}, userId={}", sessionId, user.getId());
        return true;
    }

    @Override
    public void removeSession(String sessionId) {
        if (sessionId == null) {
            return;
        }

        SessionData data = sessions.remove(sessionId);
        if (data != null && data.getUser() != null) {
            userSessionMap.remove(data.getUser().getId());
            log.debug("Session removed: sessionId={}, userId={}", sessionId, data.getUser().getId());
        }
    }

    @Override
    public boolean existsSession(String sessionId) {
        if (sessionId == null) {
            return false;
        }

        SessionData data = sessions.get(sessionId);
        if (data == null) {
            return false;
        }

        if (data.isExpired()) {
            removeSessionInternal(sessionId, data);
            return false;
        }

        return true;
    }

    @Override
    public long getSessionTTL(String sessionId) {
        if (sessionId == null) {
            return -1;
        }

        SessionData data = sessions.get(sessionId);
        if (data == null) {
            return -1;
        }

        return data.getRemainingTTL();
    }

    @Override
    public boolean refreshSession(String sessionId) {
        if (sessionId == null) {
            return false;
        }

        SessionData data = sessions.get(sessionId);
        if (data == null || data.isExpired()) {
            return false;
        }

        AppProperties.SessionConfig config = getSessionConfig();
        data.setExpiryTime(System.currentTimeMillis() + config.getTimeoutMs());
        log.debug("Session refreshed: sessionId={}", sessionId);
        return true;
    }

    @Override
    public int removeAllSessionsByUserId(Long userId) {
        if (userId == null) {
            return 0;
        }

        String sessionId = userSessionMap.remove(userId);
        if (sessionId != null) {
            sessions.remove(sessionId);
            log.debug("Removed session for user {}: {}", userId, sessionId);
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
     * 内部移除 Session 方法
     */
    private void removeSessionInternal(String sessionId, SessionData data) {
        sessions.remove(sessionId);
        if (data != null && data.getUser() != null) {
            userSessionMap.remove(data.getUser().getId());
        }
    }

    /**
     * 获取当前活跃 Session 数量（用于监控）
     */
    public int getActiveSessionCount() {
        return sessions.size();
    }

    /**
     * 获取所有 Session 信息（用于调试）
     */
    public Map<String, SessionData> getAllSessions() {
        return new ConcurrentHashMap<>(sessions);
    }
}