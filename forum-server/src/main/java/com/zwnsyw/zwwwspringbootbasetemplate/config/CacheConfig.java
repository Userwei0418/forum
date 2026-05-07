package com.zwnsyw.zwwwspringbootbasetemplate.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.cache.CacheManager;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Spring Cache 缓存配置
 * <p>
 * 配合 @Cacheable、@CacheEvict、@CachePut 等注解使用
 * </p>
 *
 * @author your-name
 */
@Configuration
public class CacheConfig {

    /**
     * 默认缓存过期时间（小时）
     */
    private static final long DEFAULT_TTL_HOURS = 2;

    /**
     * 配置缓存管理器
     * <p>
     * 支持：
     * - 自定义不同缓存名称的过期时间
     * - JSON 序列化存储
     * - 禁止缓存空值（防止缓存穿透可设为 true）
     * </p>
     *
     * @param connectionFactory Redis 连接工厂
     * @return CacheManager 缓存管理器
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // 默认缓存配置
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                // 默认过期时间
                .entryTtl(Duration.ofHours(DEFAULT_TTL_HOURS))
                // 禁止缓存空值（设为 true 可防止缓存穿透）
                .disableCachingNullValues()
                // Key 使用 String 序列化
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(RedisSerializer.string()))
                // Value 使用 JSON 序列化
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()));

        // 特定缓存配置
        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();

        // 用户权限缓存 - 30分钟过期
        cacheConfigs.put("user:permissions", defaultConfig.entryTtl(Duration.ofMinutes(30)));

        // 用户角色缓存 - 30分钟过期
        cacheConfigs.put("user:roles", defaultConfig.entryTtl(Duration.ofMinutes(30)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }

    // ==================== 自定义 KeyGenerator 示例 ====================

    /**
     * 自定义缓存 Key 生成器
     * <p>
     * 使用方式：@Cacheable(cacheNames = "xxx", keyGenerator = "customKeyGenerator")
     * </p>
     *
     * @return KeyGenerator
     */
    // @Bean("customKeyGenerator")
    // public KeyGenerator customKeyGenerator() {
    //     return (target, method, params) -> {
    //         StringBuilder sb = new StringBuilder();
    //         sb.append(target.getClass().getSimpleName());
    //         sb.append(":");
    //         sb.append(method.getName());
    //         for (Object param : params) {
    //             sb.append(":").append(param.toString());
    //         }
    //         return sb.toString();
    //     };
    // }
}