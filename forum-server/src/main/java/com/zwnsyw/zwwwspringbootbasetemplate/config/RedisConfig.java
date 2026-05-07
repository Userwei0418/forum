package com.zwnsyw.zwwwspringbootbasetemplate.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;

/**
 * Redis 配置
 * <p>
 * 配置 RedisTemplate 的序列化方式，解决：
 * 1. 默认 JDK 序列化可读性差、占用空间大的问题
 * 2. 类型信息丢失导致反序列化失败的问题
 * </p>
 *
 * @author your-name
 */
@Configuration
@Slf4j
public class RedisConfig {

    /**
     * 配置 RedisTemplate
     * <p>
     * Key 使用 String 序列化
     * Value 使用 JSON 序列化（携带类型信息）
     * </p>
     *
     * @param connectionFactory Redis 连接工厂
     * @return RedisTemplate<String, Object>
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // Key 序列化：使用 String
        template.setKeySerializer(RedisSerializer.string());
        template.setHashKeySerializer(RedisSerializer.string());

        // Value 序列化：使用 JSON
        GenericJackson2JsonRedisSerializer valueSerializer = createJsonSerializer();
        template.setValueSerializer(valueSerializer);
        template.setHashValueSerializer(valueSerializer);
        template.setDefaultSerializer(valueSerializer);

        // 开启事务支持（可选，需要配合 @Transactional 使用）
        // template.setEnableTransactionSupport(true);

        template.afterPropertiesSet();
        log.info("RedisTemplate 配置完成，使用 JSON 序列化");

        return template;
    }

    /**
     * 配置 StringRedisTemplate
     * <p>
     * Key 和 Value 都使用 String 序列化
     * 适用于简单的字符串存储场景
     * </p>
     *
     * @param connectionFactory Redis 连接工厂
     * @return StringRedisTemplate
     */
    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
        StringRedisTemplate template = new StringRedisTemplate();
        template.setConnectionFactory(connectionFactory);
        return template;
    }

    /**
     * 创建 JSON 序列化器
     * <p>
     * 配置类型白名单，只允许序列化/反序列化指定包下的类
     * 防止反序列化漏洞攻击
     * </p>
     *
     * @return GenericJackson2JsonRedisSerializer
     */
    private GenericJackson2JsonRedisSerializer createJsonSerializer() {
        ObjectMapper objectMapper = new ObjectMapper();

        // 设置所有字段可见（包括私有字段）
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);

        // 配置多态类型验证器（安全白名单）
        BasicPolymorphicTypeValidator typeValidator = BasicPolymorphicTypeValidator.builder()
                // ========== 允许的业务包路径（修改为你的包路径） ==========
                .allowIfSubType("com.zwnsyw.zwwwspringbootbasetemplate")

                // ========== 允许的 Java 集合类型 ==========
                .allowIfSubType("java.util.ArrayList")
                .allowIfSubType("java.util.LinkedList")
                .allowIfSubType("java.util.HashMap")
                .allowIfSubType("java.util.LinkedHashMap")
                .allowIfSubType("java.util.TreeMap")
                .allowIfSubType("java.util.HashSet")
                .allowIfSubType("java.util.LinkedHashSet")
                .allowIfSubType("java.util.TreeSet")

                // ========== 允许的基础类型 ==========
                .allowIfSubType("java.lang.String")
                .allowIfSubType("java.lang.Long")
                .allowIfSubType("java.lang.Integer")
                .allowIfSubType("java.lang.Double")
                .allowIfSubType("java.lang.Boolean")
                .allowIfSubType("java.math.BigDecimal")
                .allowIfSubType("java.math.BigInteger")

                // ========== 允许的日期时间类型 ==========
                .allowIfSubType("java.util.Date")
                .allowIfSubType("java.sql.Timestamp")
                .allowIfSubType("java.time.LocalDate")
                .allowIfSubType("java.time.LocalDateTime")
                .allowIfSubType("java.time.LocalTime")

                // ========== 允许的第三方类型 ==========
                .allowIfSubType("com.baomidou.mybatisplus.extension.plugins.pagination.Page")

                .build();

        // 启用默认类型（存储类型信息，支持多态）
        objectMapper.activateDefaultTyping(typeValidator, ObjectMapper.DefaultTyping.NON_FINAL);

        return new GenericJackson2JsonRedisSerializer(objectMapper);
    }
}

