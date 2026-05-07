package com.zwnsyw.zwwwspringbootbasetemplate.security.jwt;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * JWT Token 黑名单
 *
 * ==================== 功能说明 ====================
 *
 * 用于实现 JWT Token 登出机制。
 *
 * 由于 JWT Token 是无状态的，无法在服务器端直接"禁用"一个已签发的 Token。
 * 黑名单机制是一种在服务器端记录"已登出的 Token"的方案。
 *
 * ==================== 工作流程 ====================
 *
 * 1. 用户登出时：
 *    ├─ 获取 Token 的剩余有效期
 *    └─ 将 Token 加入黑名单，设置 TTL 为剩余有效期
 *
 * 2. 验证 Token 时（JwtTokenFilter）：
 *    ├─ 先检查 Token 是否在黑名单中
 *    ├─ 如果在黑名单中，拒绝请求
 *    └─ 如果不在黑名单中，继续验证签名
 *
 * 3. 过期清理：
 *    ├─ Redis 会在 Token 过期时自动删除黑名单记录
 *    └─ 无需手动清理
 *
 * ==================== 优缺点 ====================
 *
 * 优点：
 * ✓ 支持强制登出
 * ✓ Token 过期后自动清理
 * ✓ 实现简单
 *
 * 缺点：
 * ✗ 增加了 Redis 查询开销
 * ✗ 与无状态设计不完全一致
 * ✗ 在高并发下可能成为性能瓶颈
 *
 * ==================== 适用场景 ====================
 *
 * - 需要强制登出功能
 * - 需要立即禁用 Token
 * - 用户注销敏感账户时
 *
 * 不适用：
 * - 只需等待 Token 自然过期
 * - 对性能要求极高
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenBlacklist {

    private final StringRedisTemplate redisTemplate;

    private static final String BLACKLIST_KEY_PREFIX = "jwt:blacklist:";

    /**
     * 将 Token 加入黑名单
     *
     * 使用场景：用户登出时调用
     *
     * @param token Token 字符串
     * @param ttlSeconds Token 的剩余有效期（秒）
     *                   建议从 JwtTokenProvider.getTokenRemainingSeconds() 获取
     */
    public void addToBlacklist(String token, long ttlSeconds) {
        if (!StringUtils.hasText(token)) {
            log.warn("Token is empty, skip adding to blacklist");
            return;
        }

        if (ttlSeconds <= 0) {
            log.debug("Token already expired, no need to add to blacklist");
            return;
        }

        String key = BLACKLIST_KEY_PREFIX + token;

        try {
            // 设置过期时间为 Token 的剩余时间
            // Redis 会在时间到时自动删除该 key
            redisTemplate.opsForValue().set(key, "1", ttlSeconds, TimeUnit.SECONDS);

            log.info("Token added to blacklist, TTL: {} seconds", ttlSeconds);
        } catch (Exception e) {
            log.error("Failed to add token to blacklist: {}", e.getMessage());
        }
    }

    /**
     * 检查 Token 是否在黑名单中
     *
     * @param token Token 字符串
     * @return true Token 在黑名单中，false Token 不在黑名单中
     */
    public boolean isBlacklisted(String token) {
        if (!StringUtils.hasText(token)) {
            return false;
        }

        String key = BLACKLIST_KEY_PREFIX + token;

        try {
            Boolean exists = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.error("Failed to check token blacklist status: {}", e.getMessage());
            // 发生错误时，为了安全起见，返回 false（允许请求继续）
            // 或者返回 true（拒绝请求）取决于业务需求
            return false;
        }
    }

    /**
     * 从黑名单中手动移除 Token
     *
     * 使用场景：很少使用，仅在特殊情况下需要
     *
     * @param token Token 字符串
     */
    public void removeFromBlacklist(String token) {
        if (!StringUtils.hasText(token)) {
            return;
        }

        String key = BLACKLIST_KEY_PREFIX + token;

        try {
            redisTemplate.delete(key);
            log.info("Token removed from blacklist");
        } catch (Exception e) {
            log.error("Failed to remove token from blacklist: {}", e.getMessage());
        }
    }

    /**
     * 清空所有黑名单（仅用于测试/调试）
     */
    public void clearBlacklist() {
        try {
            Set<String> keys = redisTemplate.keys(BLACKLIST_KEY_PREFIX + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.warn("Cleared all blacklisted tokens: {}", keys.size());
            }
        } catch (Exception e) {
            log.error("Failed to clear blacklist: {}", e.getMessage());
        }
    }

    /**
     * 获取黑名单中的 Token 数量
     *
     * @return Token 数量
     */
    public long getBlacklistSize() {
        try {
            Set<String> keys = redisTemplate.keys(BLACKLIST_KEY_PREFIX + "*");
            return keys != null ? keys.size() : 0;
        } catch (Exception e) {
            log.error("Failed to get blacklist size: {}", e.getMessage());
            return 0;
        }
    }
}