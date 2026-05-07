package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.zwnsyw.zwwwspringbootbasetemplate.config.AppProperties;
import com.zwnsyw.zwwwspringbootbasetemplate.service.LoginRetryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 登录重试服务实现
 * <p>
 * 使用 Redis 存储登录失败次数和锁定状态
 * </p>
 *
 * @author Zwww
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginRetryServiceImpl implements LoginRetryService {

    private final StringRedisTemplate redisTemplate;
    private final AppProperties appProperties;

    /**
     * Redis Key 前缀：登录失败次数
     */
    private static final String KEY_PREFIX_RETRY = "login:retry:";

    /**
     * Redis Key 前缀：账户锁定
     */
    private static final String KEY_PREFIX_LOCK = "login:lock:";

    @Override
    public int recordFailure(String userAccount) {
        String retryKey = KEY_PREFIX_RETRY + userAccount;
        int maxRetry = appProperties.getUser().getMaxPasswordRetry();

        // 增加失败次数
        Long currentCount = redisTemplate.opsForValue().increment(retryKey);
        if (currentCount == null) {
            currentCount = 1L;
        }

        // 首次失败，设置过期时间（防止永久存储）
        if (currentCount == 1) {
            redisTemplate.expire(retryKey, 24, TimeUnit.HOURS);
        }

        int remaining = maxRetry - currentCount.intValue();

        log.info("用户 {} 登录失败，当前失败次数: {}, 剩余重试次数: {}",
                userAccount, currentCount, Math.max(0, remaining));

        // 达到上限，锁定账户
        if (remaining <= 0) {
            lockAccount(userAccount);
            return 0;
        }

        return remaining;
    }

    @Override
    public void clearFailure(String userAccount) {
        String retryKey = KEY_PREFIX_RETRY + userAccount;
        redisTemplate.delete(retryKey);
        log.debug("清除用户 {} 的登录失败记录", userAccount);
    }

    @Override
    public boolean isLocked(String userAccount) {
        String lockKey = KEY_PREFIX_LOCK + userAccount;
        return Boolean.TRUE.equals(redisTemplate.hasKey(lockKey));
    }

    @Override
    public long getRemainingLockSeconds(String userAccount) {
        String lockKey = KEY_PREFIX_LOCK + userAccount;
        Long ttl = redisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
        return ttl != null && ttl > 0 ? ttl : 0;
    }

    @Override
    public void unlock(String userAccount) {
        String lockKey = KEY_PREFIX_LOCK + userAccount;
        String retryKey = KEY_PREFIX_RETRY + userAccount;

        redisTemplate.delete(lockKey);
        redisTemplate.delete(retryKey);

        log.info("管理员手动解锁账户: {}", userAccount);
    }

    /**
     * 锁定账户
     */
    private void lockAccount(String userAccount) {
        String lockKey = KEY_PREFIX_LOCK + userAccount;
        int lockMinutes = appProperties.getUser().getLockMinutes();

        redisTemplate.opsForValue().set(lockKey, "1", lockMinutes, TimeUnit.MINUTES);

        log.warn("用户 {} 登录失败次数过多，账户已锁定 {} 分钟", userAccount, lockMinutes);
    }
}