package com.zwnsyw.zwwwspringbootbasetemplate.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 应用配置属性 - 统一配置入口
 *
 * ==================== 使用说明 ====================
 *
 * 本类采用三层配置管理机制：
 * 1. application.yml - 主配置文件（所有环境通用的默认值）
 * 2. application-{profile}.yml - 环境特定配置（dev/test/prod）
 * 3. .env.{profile} - 环境变量文件（敏感信息，不提交 Git）
 *
 * ==================== 加载顺序 ====================
 *
 * 1. application.yml 中的默认值被加载
 * 2. application-{spring.profiles.active}.yml 覆盖默认值
 * 3. 系统环境变量或 .env 文件中的值最终覆盖以上配置
 *
 * 示例：
 * - 在 application.yml 中定义: app.name: default-name
 * - 在 application-dev.yml 中覆盖: app.name: dev-name
 * - 在 .env.dev 中注入: APP_NAME=local-dev-name
 *
 * ==================== 注入方式 ====================
 *
 * 1. 字段注入（简单场景）:
 *    @Autowired
 *    private AppProperties appProperties;
 *
 * 2. 构造器注入（推荐，便于测试）:
 *    public MyService(AppProperties appProperties) {
 *        this.appProperties = appProperties;
 *    }
 *
 * 3. 方法参数注入:
 *    public void myMethod(@Qualifier("appProperties") AppProperties config) { }
 *
 * ==================== 环境变量映射 ====================
 *
 * YAML 配置 -> 环境变量（Spring 会自动转换）:
 * - app.name -> APP_NAME
 * - app.jwt.secret -> APP_JWT_SECRET
 * - app.jwt.expiration -> APP_JWT_EXPIRATION
 * - app.file.max-size -> APP_FILE_MAX_SIZE
 * - app.session.store-type -> APP_SESSION_STORE_TYPE
 * - app.session.timeout-minutes -> APP_SESSION_TIMEOUT_MINUTES
 *
 * 注：在 .env 文件中使用大写 + 下划线格式
 *
 * ==================== 配置文件检查列表 ====================
 *
 * ✓ application.yml - 主配置，包含所有默认值
 * ✓ application-dev.yml - 开发环境覆盖
 * ✓ application-test.yml - 测试环境覆盖
 * ✓ application-prod.yml - 生产环境覆盖（关键值从环境变量读取）
 * ✓ .env.dev - 开发本地环境变量（.gitignore）
 * ✓ .env.test - 测试环境变量（.gitignore）
 * ✓ .env.prod - 生产环境变量（不提交，服务器手动创建）
 */
@Data
@Component
@Validated
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    @NotBlank(message = "应用名称不能为空")
    private String name;

    private String version = "1.0.0";

    private boolean debug = false;

    @Valid
    private SecurityConfig security = new SecurityConfig();

    @Valid
    private JwtConfig jwt = new JwtConfig();

    @Valid
    private SessionConfig session = new SessionConfig();

    @Valid
    @NotNull
    private AuthConfig auth = new AuthConfig();

    @Valid
    private FileConfig file = new FileConfig();

    @Valid
    private UserConfig user = new UserConfig();

    @Valid
    private CorsConfig cors = new CorsConfig();

    // ==================== 安全配置 ====================

    @Data
    public static class SecurityConfig {
        @NotBlank(message = "密码盐值不能为空")
        private String passwordSalt;

        @Min(value = 4, message = "BCrypt强度最小为4")
        @Max(value = 31, message = "BCrypt强度最大为31")
        private int bcryptStrength = 10;
    }

    // ==================== JWT 配置 ====================

    @Data
    public static class JwtConfig {
        @NotBlank(message = "JWT密钥不能为空")
        private String secret;

        @Min(value = 60, message = "JWT过期时间不能少于60秒")
        private long expiration = 604800;

        private String tokenPrefix = "Bearer ";

        private String headerName = "Authorization";

        /** Refresh Token 过期时间（秒），默认30天 */
        @Min(value = 3600, message = "Refresh Token 过期时间不能少于1小时")
        private long refreshExpiration = 2592000;

        /** 是否启用 Refresh Token */
        private boolean enableRefreshToken = true;

        /** Token 黑名单过期时间（秒），应大于等于 accessToken 过期时间 */
        private long blacklistExpiration = 604800;

        public long getExpirationMs() {
            return expiration * 1000;
        }

        public long getRefreshExpirationMs() {
            return refreshExpiration * 1000;
        }
    }

    // ==================== Session 配置 ====================

    @Data
    public static class SessionConfig {

        public enum StoreType {
            MEMORY, REDIS
        }

        private StoreType storeType = StoreType.MEMORY;

        @Min(value = 1, message = "Session 过期时间最小为 1 分钟")
        private int timeoutMinutes = 30;

        @NotBlank(message = "Cookie 名称不能为空")
        private String cookieName = "ZSESSION";

        private String cookiePath = "/";

        private String cookieDomain = "";

        private String sameSite = "Lax";

        private boolean httpOnly = true;

        private boolean secure = false;

        private boolean slidingWindow = true;

        private String redisKeyPrefix = "session:";

        private long cleanupIntervalMs = 300000;

        public boolean isRedisStore() {
            return storeType == StoreType.REDIS;
        }

        public boolean isMemoryStore() {
            return storeType == StoreType.MEMORY;
        }

        public long getTimeoutSeconds() {
            return timeoutMinutes * 60L;
        }

        public long getTimeoutMs() {
            return timeoutMinutes * 60L * 1000L;
        }
    }

    // ==================== 认证配置（核心） ====================

    @Data
    public static class AuthConfig {

        /**
         * 认证模式枚举
         */
        public enum AuthMode {
            /** Session + Cookie 模式（传统 Web） */
            SESSION,
            /** JWT Token 模式（前后端分离、移动端） */
            JWT,
            /** 混合模式（同时支持，优先 JWT） */
            HYBRID
        }

        /**
         * 认证模式
         */
        @NotNull(message = "认证模式不能为空")
        private AuthMode mode = AuthMode.SESSION;

        /**
         * 混合模式下的优先级
         * - jwt-first: 优先检查 JWT Token
         * - session-first: 优先检查 Session
         */
        private String hybridPriority = "jwt-first";

        /**
         * 登录成功后是否同时返回 Session 和 Token（仅 HYBRID 模式）
         */
        private boolean hybridDualResponse = true;

        /**
         * Token 刷新阈值（秒）
         * 当 Token 剩余有效期小于此值时，可以刷新
         */
        @Min(value = 60)
        private long tokenRefreshThreshold = 3600;

        /**
         * 是否启用并发登录控制
         */
        private boolean enableConcurrentControl = false;

        /**
         * 最大并发登录数（enableConcurrentControl=true 时生效）
         */
        @Min(value = 1)
        private int maxConcurrentSessions = 1;

        /**
         * 并发登录策略
         * - kick-out-first: 踢出最早登录的
         * - kick-out-last: 拒绝新登录
         */
        private String concurrentStrategy = "kick-out-first";

        /**
         * 是否记住登录状态（延长过期时间）
         */
        private boolean enableRememberMe = true;

        /**
         * 记住我过期时间（天）
         */
        @Min(value = 1)
        private int rememberMeDays = 7;

        // ==================== 便捷方法 ====================

        public boolean isSessionMode() {
            return mode == AuthMode.SESSION;
        }

        public boolean isJwtMode() {
            return mode == AuthMode.JWT;
        }

        public boolean isHybridMode() {
            return mode == AuthMode.HYBRID;
        }

        public boolean supportsSession() {
            return mode == AuthMode.SESSION || mode == AuthMode.HYBRID;
        }

        public boolean supportsJwt() {
            return mode == AuthMode.JWT || mode == AuthMode.HYBRID;
        }

        public boolean isJwtFirst() {
            return "jwt-first".equalsIgnoreCase(hybridPriority);
        }

        public boolean isSessionFirst() {
            return "session-first".equalsIgnoreCase(hybridPriority);
        }

        /**
         * 获取记住我过期时间（秒）
         */
        public long getRememberMeSeconds() {
            return rememberMeDays * 24L * 60L * 60L;
        }
    }

    /**
     * 文件上传配置
     * 来源: application.yml + application-{profile}.yml
     */
    @Data
    public static class FileConfig {
        /** 最大文件大小（字节），默认10MB */
        private long maxSize = 10485760;

        /** 允许的文件格式（逗号分隔） */
        private String allowedFormats = "jpg,jpeg,png,gif,webp,pdf";

        /** 上传路径 */
        private String uploadPath = "/uploads";

        /** 获取允许的格式列表（数组形式，便于校验） */
        public String[] getAllowedFormatArray() {
            return allowedFormats.split(",");
        }

        /** 获取最大文件大小（MB）- 方便在错误提示中使用 */
        public long getMaxSizeMB() {
            return maxSize / (1024 * 1024);
        }
    }

    /**
     * 用户相关配置
     * 来源: application.yml + application-{profile}.yml
     */
    @Data
    public static class UserConfig {
        /** 密码最大重试次数，超过后锁定账户 */
        private int maxPasswordRetry = 5;

        /** 最大同时登录设备数 */
        private int maxLoginDevice = 3;

        /** 账户锁定时间（分钟） */
        private int lockMinutes = 30;
    }

    /**
     * CORS 跨域配置
     * 来源: cors.allowed-origins（在 application.yml 中定义）
     * 注：虽然放在 app 下，但实际配置在 cors 节点，需要手动读取
     */
    @Data
    public static class CorsConfig {
        /** 允许的源（逗号分隔） */
        private String allowedOrigins = "http://localhost:5173,http://localhost:3000";

        /** 获取允许的源列表（数组形式） */
        public String[] getAllowedOriginsArray() {
            if (allowedOrigins == null || allowedOrigins.isEmpty()) {
                return new String[]{"*"};
            }
            return allowedOrigins.split(",");
        }
    }

    // ==================== 便捷方法 ====================

    /** 是否为生产环境 */
    public boolean isProduction() {
        return !debug;
    }

    /** 是否为开发环境 */
    public boolean isDevelopment() {
        return debug;
    }
}