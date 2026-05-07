package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.zwnsyw.zwwwspringbootbasetemplate.config.AppProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 配置信息展示控制器
 * 访问：http://localhost:8080/api/config/dashboard
 * <p>
 * 用于查看当前运行环境和配置信息
 * 注意:生产环境通过 @Profile("!prod") 自动禁用
 * </p>
 *
 * ==================== 接口列表 ====================
 *
 * GET /config/dashboard - 可视化配置仪表板(HTML页面)
 * GET /config/show      - 完整配置信息(JSON,开发调试用)
 * GET /config/info      - 简要信息(JSON,健康检查用)
 * GET /config/env       - 环境判断接口(JSON)
 */
@Profile("!prod")
@Controller
@RequestMapping("/config")
@Slf4j
public class ConfigController {

    @Autowired
    private AppProperties appProperties;

    @Autowired
    private Environment environment;

    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${spring.datasource.url:未配置}")
    private String datasourceUrl;

    /**
     * 可视化配置仪表板
     * GET /config/dashboard
     */
    @GetMapping(value = "/dashboard", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> dashboard() {
        String html = generateDashboardHtml();
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html);
    }

    /**
     * 显示完整配置信息
     * GET /config/show
     */
    @GetMapping("/show")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getConfig() {
        Map<String, Object> result = new LinkedHashMap<>();

        // ==================== 环境信息 ====================
        result.put("environment", buildEnvironmentInfo());

        // ==================== 应用基本信息 ====================
        result.put("application", buildApplicationInfo());

        // ==================== 认证配置 ====================
        result.put("auth", buildAuthInfo());

        // ==================== 安全配置 ====================
        result.put("security", buildSecurityInfo());

        // ==================== JWT 配置 ====================
        result.put("jwt", buildJwtInfo());

        // ==================== Session 配置 ====================
        result.put("session", buildSessionInfo());

        // ==================== 文件上传配置 ====================
        result.put("file", buildFileInfo());

        // ==================== 用户配置 ====================
        result.put("user", buildUserInfo());

        // ==================== CORS 配置 ====================
        result.put("cors", buildCorsInfo());

        // ==================== 数据源信息(脱敏) ====================
        result.put("datasource", buildDatasourceInfo());

        return ResponseEntity.ok(result);
    }

    /**
     * 简要信息(适合健康检查)
     * GET /config/info
     */
    @GetMapping("/info")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getBasicInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("app", appProperties.getName());
        info.put("version", appProperties.getVersion());
        info.put("profile", activeProfile);
        info.put("debug", appProperties.isDebug());
        info.put("authMode", appProperties.getAuth().getMode().name());
        info.put("sessionStore", appProperties.getSession().getStoreType());
        info.put("time", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return ResponseEntity.ok(info);
    }

    /**
     * 环境判断接口
     * GET /config/env
     */
    @GetMapping("/env")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getEnvironment() {
        Map<String, Object> env = new LinkedHashMap<>();
        env.put("profile", activeProfile);
        env.put("isDev", "dev".equalsIgnoreCase(activeProfile));
        env.put("isTest", "test".equalsIgnoreCase(activeProfile));
        env.put("isProd", "prod".equalsIgnoreCase(activeProfile));
        env.put("isDebugMode", appProperties.isDebug());
        return ResponseEntity.ok(env);
    }

    // ==================== 构建配置信息方法 ====================

    private Map<String, Object> buildEnvironmentInfo() {
        Map<String, Object> envInfo = new LinkedHashMap<>();
        envInfo.put("activeProfile", activeProfile);
        envInfo.put("activeProfiles", Arrays.asList(environment.getActiveProfiles()));
        envInfo.put("isDebugMode", appProperties.isDebug());
        envInfo.put("isProduction", appProperties.isProduction());
        envInfo.put("isDevelopment", appProperties.isDevelopment());
        envInfo.put("serverPort", serverPort);
        envInfo.put("javaVersion", System.getProperty("java.version"));
        envInfo.put("osName", System.getProperty("os.name"));
        envInfo.put("queryTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return envInfo;
    }

    private Map<String, Object> buildApplicationInfo() {
        Map<String, Object> appInfo = new LinkedHashMap<>();
        appInfo.put("name", appProperties.getName());
        appInfo.put("version", appProperties.getVersion());
        return appInfo;
    }

    private Map<String, Object> buildAuthInfo() {
        AppProperties.AuthConfig auth = appProperties.getAuth();
        Map<String, Object> authConfig = new LinkedHashMap<>();

        // 认证模式
        authConfig.put("mode", auth.getMode().name());
        authConfig.put("isSessionMode", auth.isSessionMode());
        authConfig.put("isJwtMode", auth.isJwtMode());
        authConfig.put("isHybridMode", auth.isHybridMode());

        // 混合模式配置
        if (auth.isHybridMode()) {
            Map<String, Object> hybridConfig = new LinkedHashMap<>();
            hybridConfig.put("priority", auth.getHybridPriority());
            hybridConfig.put("isJwtFirst", auth.isJwtFirst());
            hybridConfig.put("dualResponse", auth.isHybridDualResponse());
            authConfig.put("hybrid", hybridConfig);
        }

        // Token 刷新
        authConfig.put("tokenRefreshThreshold", auth.getTokenRefreshThreshold());
        authConfig.put("tokenRefreshThresholdHuman", formatDuration(auth.getTokenRefreshThreshold()));

        // 并发控制
        Map<String, Object> concurrentConfig = new LinkedHashMap<>();
        concurrentConfig.put("enabled", auth.isEnableConcurrentControl());
        concurrentConfig.put("maxSessions", auth.getMaxConcurrentSessions());
        concurrentConfig.put("strategy", auth.getConcurrentStrategy());
        authConfig.put("concurrent", concurrentConfig);

        // 记住我
        Map<String, Object> rememberMeConfig = new LinkedHashMap<>();
        rememberMeConfig.put("enabled", auth.isEnableRememberMe());
        rememberMeConfig.put("days", auth.getRememberMeDays());
        rememberMeConfig.put("seconds", auth.getRememberMeSeconds());
        rememberMeConfig.put("duration", formatDuration(auth.getRememberMeSeconds()));
        authConfig.put("rememberMe", rememberMeConfig);

        return authConfig;
    }

    private Map<String, Object> buildSecurityInfo() {
        Map<String, Object> securityConfig = new LinkedHashMap<>();
        securityConfig.put("passwordSalt", maskSecret(appProperties.getSecurity().getPasswordSalt()));
        securityConfig.put("bcryptStrength", appProperties.getSecurity().getBcryptStrength());
        return securityConfig;
    }

    private Map<String, Object> buildJwtInfo() {
        Map<String, Object> jwtConfig = new LinkedHashMap<>();
        jwtConfig.put("secret", maskSecret(appProperties.getJwt().getSecret()));
        jwtConfig.put("expirationSeconds", appProperties.getJwt().getExpiration());
        jwtConfig.put("expirationMs", appProperties.getJwt().getExpirationMs());
        jwtConfig.put("expirationHuman", formatDuration(appProperties.getJwt().getExpiration()));
        jwtConfig.put("tokenPrefix", appProperties.getJwt().getTokenPrefix());
        jwtConfig.put("headerName", appProperties.getJwt().getHeaderName());

        // Refresh Token
        Map<String, Object> refreshConfig = new LinkedHashMap<>();
        refreshConfig.put("enabled", appProperties.getJwt().isEnableRefreshToken());
        refreshConfig.put("expirationSeconds", appProperties.getJwt().getRefreshExpiration());
        refreshConfig.put("expirationHuman", formatDuration(appProperties.getJwt().getRefreshExpiration()));
        jwtConfig.put("refresh", refreshConfig);

        // 黑名单
        jwtConfig.put("blacklistExpiration", appProperties.getJwt().getBlacklistExpiration());
        jwtConfig.put("blacklistExpirationHuman", formatDuration(appProperties.getJwt().getBlacklistExpiration()));

        return jwtConfig;
    }

    private Map<String, Object> buildSessionInfo() {
        AppProperties.SessionConfig session = appProperties.getSession();
        Map<String, Object> sessionConfig = new LinkedHashMap<>();

        // 存储配置
        sessionConfig.put("storeType", session.getStoreType());
        sessionConfig.put("isRedisStore", session.isRedisStore());
        sessionConfig.put("isMemoryStore", session.isMemoryStore());

        // 超时配置
        sessionConfig.put("timeoutMinutes", session.getTimeoutMinutes());
        sessionConfig.put("timeoutSeconds", session.getTimeoutSeconds());
        sessionConfig.put("timeoutHuman", formatDuration(session.getTimeoutSeconds()));
        sessionConfig.put("slidingWindow", session.isSlidingWindow());

        // Cookie 配置
        Map<String, Object> cookieConfig = new LinkedHashMap<>();
        cookieConfig.put("name", session.getCookieName());
        cookieConfig.put("path", session.getCookiePath());
        cookieConfig.put("domain", session.getCookieDomain().isEmpty() ? "(当前域名)" : session.getCookieDomain());
        cookieConfig.put("sameSite", session.getSameSite());
        cookieConfig.put("httpOnly", session.isHttpOnly());
        cookieConfig.put("secure", session.isSecure());
        sessionConfig.put("cookie", cookieConfig);

        // Redis 配置(如果使用 Redis)
        if (session.isRedisStore()) {
            Map<String, Object> redisConfig = new LinkedHashMap<>();
            redisConfig.put("keyPrefix", session.getRedisKeyPrefix());
            sessionConfig.put("redis", redisConfig);
        }

        // 内存配置(如果使用内存)
        if (session.isMemoryStore()) {
            Map<String, Object> memoryConfig = new LinkedHashMap<>();
            memoryConfig.put("cleanupIntervalMs", session.getCleanupIntervalMs());
            memoryConfig.put("cleanupIntervalHuman", formatDuration(session.getCleanupIntervalMs() / 1000));
            sessionConfig.put("memory", memoryConfig);
        }

        return sessionConfig;
    }

    private Map<String, Object> buildFileInfo() {
        Map<String, Object> fileConfig = new LinkedHashMap<>();
        fileConfig.put("maxSizeBytes", appProperties.getFile().getMaxSize());
        fileConfig.put("maxSizeMB", appProperties.getFile().getMaxSizeMB() + " MB");
        fileConfig.put("allowedFormats", appProperties.getFile().getAllowedFormats());
        fileConfig.put("allowedFormatList", Arrays.asList(appProperties.getFile().getAllowedFormatArray()));
        fileConfig.put("uploadPath", appProperties.getFile().getUploadPath());
        return fileConfig;
    }

    private Map<String, Object> buildUserInfo() {
        Map<String, Object> userConfig = new LinkedHashMap<>();
        userConfig.put("maxPasswordRetry", appProperties.getUser().getMaxPasswordRetry());
        userConfig.put("maxLoginDevice", appProperties.getUser().getMaxLoginDevice());
        userConfig.put("lockMinutes", appProperties.getUser().getLockMinutes());
        userConfig.put("lockDuration", formatDuration(appProperties.getUser().getLockMinutes() * 60L));
        return userConfig;
    }

    private Map<String, Object> buildCorsInfo() {
        Map<String, Object> corsConfig = new LinkedHashMap<>();
        corsConfig.put("allowedOrigins", appProperties.getCors().getAllowedOrigins());
        corsConfig.put("allowedOriginList", Arrays.asList(appProperties.getCors().getAllowedOriginsArray()));
        return corsConfig;
    }

    private Map<String, Object> buildDatasourceInfo() {
        Map<String, Object> dbInfo = new LinkedHashMap<>();
        dbInfo.put("url", maskDatabaseUrl(datasourceUrl));
        return dbInfo;
    }

    // ==================== 工具方法 ====================

    /**
     * 脱敏密钥(只显示前4位和后4位)
     */
    private String maskSecret(String secret) {
        if (secret == null || secret.length() < 10) {
            return "***";
        }
        return secret.substring(0, 4) + "****" + secret.substring(secret.length() - 4);
    }

    /**
     * 脱敏数据库URL(隐藏密码部分)
     */
    private String maskDatabaseUrl(String url) {
        if (url == null) {
            return "未配置";
        }
        // 移除可能包含的密码参数
        return url.replaceAll("password=[^&]*", "password=***")
                .replaceAll("://[^:]+:[^@]+@", "://***:***@");
    }

    /**
     * 格式化时间为可读格式
     */
    private String formatDuration(long seconds) {
        if (seconds < 60) {
            return seconds + " 秒";
        } else if (seconds < 3600) {
            return (seconds / 60) + " 分钟";
        } else if (seconds < 86400) {
            return (seconds / 3600) + " 小时";
        } else {
            return (seconds / 86400) + " 天";
        }
    }

    /**
     * 获取环境配置徽章
     */
    private String getProfileBadge(String profile) {
        if ("dev".equalsIgnoreCase(profile)) {
            return "<span class=\"badge badge-info\">开发环境</span>";
        } else if ("test".equalsIgnoreCase(profile)) {
            return "<span class=\"badge badge-warning\">测试环境</span>";
        } else if ("prod".equalsIgnoreCase(profile)) {
            return "<span class=\"badge badge-danger\">生产环境</span>";
        } else {
            return "<span class=\"badge badge-primary\">" + profile.toUpperCase() + "</span>";
        }
    }

    /**
     * 获取认证模式徽章
     */
    private String getAuthModeBadge(String mode) {
        switch (mode.toUpperCase()) {
            case "SESSION":
                return "<span class=\"badge badge-primary\">Session 模式</span>";
            case "JWT":
                return "<span class=\"badge badge-success\">JWT 模式</span>";
            case "HYBRID":
                return "<span class=\"badge badge-info\">混合模式</span>";
            default:
                return "<span class=\"badge badge-warning\">" + mode + "</span>";
        }
    }

    /**
     * 获取布尔值徽章
     */
    private String getBooleanBadge(Boolean value) {
        if (value == null) {
            return "<span class=\"badge badge-warning\">未知</span>";
        }
        return value ?
                "<span class=\"badge badge-success\">✓ 启用</span>" :
                "<span class=\"badge badge-danger\">✗ 禁用</span>";
    }

    /**
     * 生成仪表板HTML
     */
    private String generateDashboardHtml() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("environment", buildEnvironmentInfo());
        config.put("application", buildApplicationInfo());
        config.put("auth", buildAuthInfo());
        config.put("security", buildSecurityInfo());
        config.put("jwt", buildJwtInfo());
        config.put("session", buildSessionInfo());
        config.put("file", buildFileInfo());
        config.put("user", buildUserInfo());
        config.put("cors", buildCorsInfo());
        config.put("datasource", buildDatasourceInfo());

        return generateHtmlTemplate(config);
    }

    /**
     * 生成HTML模板
     */
    private String generateHtmlTemplate(Map<String, Object> config) {
        StringBuilder html = new StringBuilder();

        html.append("<!DOCTYPE html>\n");
        html.append("<html lang=\"zh-CN\">\n");
        html.append("<head>\n");
        html.append("    <meta charset=\"UTF-8\">\n");
        html.append("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("    <title>配置仪表板 - ").append(appProperties.getName()).append("</title>\n");
        html.append("    <style>\n");
        html.append(getStyles());
        html.append("    </style>\n");
        html.append("</head>\n");
        html.append("<body>\n");

        // 头部
        html.append(generateHeader());

        // 主容器
        html.append("    <div class=\"container\">\n");

        // 环境卡片
        html.append(generateEnvironmentCard(config));

        // 认证配置卡片
        html.append(generateAuthCard(config));

        // Session/JWT 配置卡片
        if (appProperties.getAuth().supportsSession()) {
            html.append(generateSessionCard(config));
        }
        if (appProperties.getAuth().supportsJwt()) {
            html.append(generateJwtCard(config));
        }

        // 其他配置卡片
        html.append(generateSecurityCard(config));
        html.append(generateFileCard(config));
        html.append(generateUserCard(config));
        html.append(generateCorsCard(config));
        html.append(generateDatasourceCard(config));

        html.append("    </div>\n");

        // 页脚
        html.append(generateFooter());

        html.append("</body>\n");
        html.append("</html>");

        return html.toString();
    }

    private String getStyles() {
        return "* {\n" +
                "    margin: 0;\n" +
                "    padding: 0;\n" +
                "    box-sizing: border-box;\n" +
                "}\n" +
                "\n" +
                "body {\n" +
                "    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;\n" +
                "    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n" +
                "    min-height: 100vh;\n" +
                "    padding: 20px;\n" +
                "    color: #333;\n" +
                "}\n" +
                "\n" +
                ".header {\n" +
                "    text-align: center;\n" +
                "    color: white;\n" +
                "    margin-bottom: 30px;\n" +
                "    animation: fadeInDown 0.8s ease;\n" +
                "}\n" +
                "\n" +
                ".header h1 {\n" +
                "    font-size: 2.5rem;\n" +
                "    margin-bottom: 10px;\n" +
                "    text-shadow: 2px 2px 4px rgba(0,0,0,0.3);\n" +
                "}\n" +
                "\n" +
                ".header .subtitle {\n" +
                "    font-size: 1.1rem;\n" +
                "    opacity: 0.9;\n" +
                "}\n" +
                "\n" +
                ".container {\n" +
                "    max-width: 1400px;\n" +
                "    margin: 0 auto;\n" +
                "    display: grid;\n" +
                "    grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));\n" +
                "    gap: 20px;\n" +
                "}\n" +
                "\n" +
                ".card {\n" +
                "    background: white;\n" +
                "    border-radius: 16px;\n" +
                "    padding: 25px;\n" +
                "    box-shadow: 0 10px 30px rgba(0,0,0,0.2);\n" +
                "    transition: transform 0.3s ease, box-shadow 0.3s ease;\n" +
                "    animation: fadeInUp 0.6s ease;\n" +
                "}\n" +
                "\n" +
                ".card:hover {\n" +
                "    transform: translateY(-5px);\n" +
                "    box-shadow: 0 15px 40px rgba(0,0,0,0.3);\n" +
                "}\n" +
                "\n" +
                ".card-header {\n" +
                "    display: flex;\n" +
                "    align-items: center;\n" +
                "    margin-bottom: 20px;\n" +
                "    padding-bottom: 15px;\n" +
                "    border-bottom: 3px solid #f0f0f0;\n" +
                "}\n" +
                "\n" +
                ".card-icon {\n" +
                "    font-size: 2rem;\n" +
                "    margin-right: 15px;\n" +
                "}\n" +
                "\n" +
                ".card-title {\n" +
                "    font-size: 1.5rem;\n" +
                "    font-weight: 600;\n" +
                "    color: #2c3e50;\n" +
                "}\n" +
                "\n" +
                ".config-item {\n" +
                "    display: flex;\n" +
                "    justify-content: space-between;\n" +
                "    align-items: center;\n" +
                "    padding: 12px 0;\n" +
                "    border-bottom: 1px solid #f5f5f5;\n" +
                "}\n" +
                "\n" +
                ".config-item:last-child {\n" +
                "    border-bottom: none;\n" +
                "}\n" +
                "\n" +
                ".config-label {\n" +
                "    font-weight: 500;\n" +
                "    color: #666;\n" +
                "    flex: 1;\n" +
                "}\n" +
                "\n" +
                ".config-value {\n" +
                "    font-weight: 600;\n" +
                "    color: #2c3e50;\n" +
                "    text-align: right;\n" +
                "    flex: 1;\n" +
                "    word-break: break-all;\n" +
                "}\n" +
                "\n" +
                ".badge {\n" +
                "    display: inline-block;\n" +
                "    padding: 4px 12px;\n" +
                "    border-radius: 12px;\n" +
                "    font-size: 0.85rem;\n" +
                "    font-weight: 600;\n" +
                "}\n" +
                "\n" +
                ".badge-success {\n" +
                "    background: #d4edda;\n" +
                "    color: #155724;\n" +
                "}\n" +
                "\n" +
                ".badge-warning {\n" +
                "    background: #fff3cd;\n" +
                "    color: #856404;\n" +
                "}\n" +
                "\n" +
                ".badge-danger {\n" +
                "    background: #f8d7da;\n" +
                "    color: #721c24;\n" +
                "}\n" +
                "\n" +
                ".badge-info {\n" +
                "    background: #d1ecf1;\n" +
                "    color: #0c5460;\n" +
                "}\n" +
                "\n" +
                ".badge-primary {\n" +
                "    background: #cce5ff;\n" +
                "    color: #004085;\n" +
                "}\n" +
                "\n" +
                ".tag-group {\n" +
                "    display: flex;\n" +
                "    flex-wrap: wrap;\n" +
                "    gap: 8px;\n" +
                "    margin-top: 8px;\n" +
                "}\n" +
                "\n" +
                ".tag {\n" +
                "    padding: 4px 10px;\n" +
                "    background: #e9ecef;\n" +
                "    border-radius: 8px;\n" +
                "    font-size: 0.85rem;\n" +
                "    color: #495057;\n" +
                "}\n" +
                "\n" +
                ".footer {\n" +
                "    text-align: center;\n" +
                "    color: white;\n" +
                "    margin-top: 40px;\n" +
                "    padding: 20px;\n" +
                "    opacity: 0.8;\n" +
                "}\n" +
                "\n" +
                ".env-dev {\n" +
                "    background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);\n" +
                "}\n" +
                "\n" +
                ".env-test {\n" +
                "    background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);\n" +
                "}\n" +
                "\n" +
                ".env-prod {\n" +
                "    background: linear-gradient(135deg, #30cfd0 0%, #330867 100%);\n" +
                "}\n" +
                "\n" +
                "@keyframes fadeInDown {\n" +
                "    from {\n" +
                "        opacity: 0;\n" +
                "        transform: translateY(-30px);\n" +
                "    }\n" +
                "    to {\n" +
                "        opacity: 1;\n" +
                "        transform: translateY(0);\n" +
                "    }\n" +
                "}\n" +
                "\n" +
                "@keyframes fadeInUp {\n" +
                "    from {\n" +
                "        opacity: 0;\n" +
                "        transform: translateY(30px);\n" +
                "    }\n" +
                "    to {\n" +
                "        opacity: 1;\n" +
                "        transform: translateY(0);\n" +
                "    }\n" +
                "}\n" +
                "\n" +
                "@media (max-width: 768px) {\n" +
                "    .container {\n" +
                "        grid-template-columns: 1fr;\n" +
                "    }\n" +
                "\n" +
                "    .header h1 {\n" +
                "        font-size: 1.8rem;\n" +
                "    }\n" +
                "}\n" +
                "\n" +
                ".json-link {\n" +
                "    display: inline-block;\n" +
                "    margin-top: 15px;\n" +
                "    padding: 10px 20px;\n" +
                "    background: #667eea;\n" +
                "    color: white;\n" +
                "    text-decoration: none;\n" +
                "    border-radius: 8px;\n" +
                "    transition: background 0.3s ease;\n" +
                "}\n" +
                "\n" +
                ".json-link:hover {\n" +
                "    background: #5568d3;\n" +
                "}\n";
    }

    private String generateHeader() {
        String envClass = "dev".equalsIgnoreCase(activeProfile) ? "env-dev" :
                "test".equalsIgnoreCase(activeProfile) ? "env-test" :
                        "prod".equalsIgnoreCase(activeProfile) ? "env-prod" : "";

        return String.format(
                "<div class=\"header %s\">\n" +
                        "    <h1>🚀 %s</h1>\n" +
                        "    <p class=\"subtitle\">配置信息仪表板 | 环境: %s | 版本: %s</p>\n" +
                        "    <p class=\"subtitle\">%s</p>\n" +
                        "</div>\n",
                envClass,
                appProperties.getName(),
                activeProfile.toUpperCase(),
                appProperties.getVersion(),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }

    @SuppressWarnings("unchecked")
    private String generateEnvironmentCard(Map<String, Object> config) {
        Map<String, Object> env = (Map<String, Object>) config.get("environment");
        String profileBadge = getProfileBadge(activeProfile);
        String debugBadge = (Boolean) env.get("isDebugMode") ?
                "<span class=\"badge badge-warning\">调试模式</span>" :
                "<span class=\"badge badge-success\">生产模式</span>";

        return String.format(
                "<div class=\"card\">\n" +
                        "    <div class=\"card-header\">\n" +
                        "        <div class=\"card-icon\">🌍</div>\n" +
                        "        <div class=\"card-title\">运行环境</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">激活环境</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">模式</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">服务端口</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">Java版本</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">操作系统</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "</div>\n",
                profileBadge,
                debugBadge,
                env.get("serverPort"),
                env.get("javaVersion"),
                env.get("osName")
        );
    }

    @SuppressWarnings("unchecked")
    private String generateAuthCard(Map<String, Object> config) {
        Map<String, Object> auth = (Map<String, Object>) config.get("auth");
        String mode = (String) auth.get("mode");
        String modeBadge = getAuthModeBadge(mode);

        StringBuilder html = new StringBuilder();
        html.append("<div class=\"card\">\n")
                .append("    <div class=\"card-header\">\n")
                .append("        <div class=\"card-icon\">🔐</div>\n")
                .append("        <div class=\"card-title\">认证配置</div>\n")
                .append("    </div>\n")
                .append("    <div class=\"config-item\">\n")
                .append("        <div class=\"config-label\">认证模式</div>\n")
                .append("        <div class=\"config-value\">").append(modeBadge).append("</div>\n")
                .append("    </div>\n");

        // 混合模式配置
        if (auth.containsKey("hybrid")) {
            Map<String, Object> hybrid = (Map<String, Object>) auth.get("hybrid");
            html.append(String.format(
                    "    <div class=\"config-item\">\n" +
                            "        <div class=\"config-label\">混合模式优先级</div>\n" +
                            "        <div class=\"config-value\">%s</div>\n" +
                            "    </div>\n" +
                            "    <div class=\"config-item\">\n" +
                            "        <div class=\"config-label\">双重响应</div>\n" +
                            "        <div class=\"config-value\">%s</div>\n" +
                            "    </div>\n",
                    hybrid.get("priority"),
                    getBooleanBadge((Boolean) hybrid.get("dualResponse"))
            ));
        }

        // 并发控制
        Map<String, Object> concurrent = (Map<String, Object>) auth.get("concurrent");
        html.append(String.format(
                "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">并发登录控制</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n",
                getBooleanBadge((Boolean) concurrent.get("enabled"))
        ));

        if ((Boolean) concurrent.get("enabled")) {
            html.append(String.format(
                    "    <div class=\"config-item\">\n" +
                            "        <div class=\"config-label\">最大并发数</div>\n" +
                            "        <div class=\"config-value\">%s</div>\n" +
                            "    </div>\n" +
                            "    <div class=\"config-item\">\n" +
                            "        <div class=\"config-label\">并发策略</div>\n" +
                            "        <div class=\"config-value\">%s</div>\n" +
                            "    </div>\n",
                    concurrent.get("maxSessions"),
                    concurrent.get("strategy")
            ));
        }

        // 记住我
        Map<String, Object> rememberMe = (Map<String, Object>) auth.get("rememberMe");
        html.append(String.format(
                "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">记住登录</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n",
                getBooleanBadge((Boolean) rememberMe.get("enabled"))
        ));

        if ((Boolean) rememberMe.get("enabled")) {
            html.append(String.format(
                    "    <div class=\"config-item\">\n" +
                            "        <div class=\"config-label\">记住我时长</div>\n" +
                            "        <div class=\"config-value\">%s</div>\n" +
                            "    </div>\n",
                    rememberMe.get("duration")
            ));
        }

        html.append("</div>");
        return html.toString();
    }

    @SuppressWarnings("unchecked")
    private String generateSessionCard(Map<String, Object> config) {
        Map<String, Object> session = (Map<String, Object>) config.get("session");
        Map<String, Object> cookie = (Map<String, Object>) session.get("cookie");

        String storeTypeBadge = session.get("isRedisStore").equals(true) ?
                "<span class=\"badge badge-primary\">Redis</span>" :
                "<span class=\"badge badge-info\">Memory</span>";

        return String.format(
                "<div class=\"card\">\n" +
                        "    <div class=\"card-header\">\n" +
                        "        <div class=\"card-icon\">🍪</div>\n" +
                        "        <div class=\"card-title\">Session 配置</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">存储方式</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">超时时间</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">滑动窗口</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">Cookie名称</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">HttpOnly</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">Secure</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">SameSite</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "</div>\n",
                storeTypeBadge,
                session.get("timeoutHuman"),
                getBooleanBadge((Boolean) session.get("slidingWindow")),
                cookie.get("name"),
                getBooleanBadge((Boolean) cookie.get("httpOnly")),
                getBooleanBadge((Boolean) cookie.get("secure")),
                cookie.get("sameSite")
        );
    }

    @SuppressWarnings("unchecked")
    private String generateJwtCard(Map<String, Object> config) {
        Map<String, Object> jwt = (Map<String, Object>) config.get("jwt");
        Map<String, Object> refresh = (Map<String, Object>) jwt.get("refresh");

        return String.format(
                "<div class=\"card\">\n" +
                        "    <div class=\"card-header\">\n" +
                        "        <div class=\"card-icon\">🎫</div>\n" +
                        "        <div class=\"card-title\">JWT 配置</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">密钥</div>\n" +
                        "        <div class=\"config-value\"><code>%s</code></div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">Access Token 有效期</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">Token 前缀</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">请求头名称</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">Refresh Token</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">Refresh Token 有效期</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">黑名单过期时间</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "</div>\n",
                jwt.get("secret"),
                jwt.get("expirationHuman"),
                jwt.get("tokenPrefix"),
                jwt.get("headerName"),
                getBooleanBadge((Boolean) refresh.get("enabled")),
                refresh.get("expirationHuman"),
                jwt.get("blacklistExpirationHuman")
        );
    }

    @SuppressWarnings("unchecked")
    private String generateSecurityCard(Map<String, Object> config) {
        Map<String, Object> security = (Map<String, Object>) config.get("security");

        return String.format(
                "<div class=\"card\">\n" +
                        "    <div class=\"card-header\">\n" +
                        "        <div class=\"card-icon\">🛡️</div>\n" +
                        "        <div class=\"card-title\">安全配置</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">密码盐值</div>\n" +
                        "        <div class=\"config-value\"><code>%s</code></div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">BCrypt 强度</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "</div>\n",
                security.get("passwordSalt"),
                security.get("bcryptStrength")
        );
    }

    @SuppressWarnings("unchecked")
    private String generateFileCard(Map<String, Object> config) {
        Map<String, Object> file = (Map<String, Object>) config.get("file");

        StringBuilder tags = new StringBuilder("<div class=\"tag-group\">");
        for (Object format : (java.util.List<?>) file.get("allowedFormatList")) {
            tags.append("<span class=\"tag\">").append(format).append("</span>");
        }
        tags.append("</div>");

        return String.format(
                "<div class=\"card\">\n" +
                        "    <div class=\"card-header\">\n" +
                        "        <div class=\"card-icon\">📁</div>\n" +
                        "        <div class=\"card-title\">文件上传配置</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">最大文件大小</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">上传路径</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">允许的格式</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "</div>\n",
                file.get("maxSizeMB"),
                file.get("uploadPath"),
                tags.toString()
        );
    }

    @SuppressWarnings("unchecked")
    private String generateUserCard(Map<String, Object> config) {
        Map<String, Object> user = (Map<String, Object>) config.get("user");

        return String.format(
                "<div class=\"card\">\n" +
                        "    <div class=\"card-header\">\n" +
                        "        <div class=\"card-icon\">👤</div>\n" +
                        "        <div class=\"card-title\">用户配置</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">密码最大重试次数</div>\n" +
                        "        <div class=\"config-value\">%s 次</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">最大登录设备数</div>\n" +
                        "        <div class=\"config-value\">%s 台</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">账户锁定时长</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "</div>\n",
                user.get("maxPasswordRetry"),
                user.get("maxLoginDevice"),
                user.get("lockDuration")
        );
    }

    @SuppressWarnings("unchecked")
    private String generateCorsCard(Map<String, Object> config) {
        Map<String, Object> cors = (Map<String, Object>) config.get("cors");

        StringBuilder tags = new StringBuilder("<div class=\"tag-group\">");
        for (Object origin : (java.util.List<?>) cors.get("allowedOriginList")) {
            tags.append("<span class=\"tag\">").append(origin).append("</span>");
        }
        tags.append("</div>");

        return String.format(
                "<div class=\"card\">\n" +
                        "    <div class=\"card-header\">\n" +
                        "        <div class=\"card-icon\">🌐</div>\n" +
                        "        <div class=\"card-title\">CORS 配置</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">允许的源</div>\n" +
                        "        <div class=\"config-value\">%s</div>\n" +
                        "    </div>\n" +
                        "</div>\n",
                tags.toString()
        );
    }

    @SuppressWarnings("unchecked")
    private String generateDatasourceCard(Map<String, Object> config) {
        Map<String, Object> datasource = (Map<String, Object>) config.get("datasource");

        return String.format(
                "<div class=\"card\">\n" +
                        "    <div class=\"card-header\">\n" +
                        "        <div class=\"card-icon\">💾</div>\n" +
                        "        <div class=\"card-title\">数据源配置</div>\n" +
                        "    </div>\n" +
                        "    <div class=\"config-item\">\n" +
                        "        <div class=\"config-label\">数据库URL</div>\n" +
                        "        <div class=\"config-value\"><code>%s</code></div>\n" +
                        "    </div>\n" +
                        "</div>\n",
                datasource.get("url")
        );
    }

    private String generateFooter() {
        return String.format(
                "<div class=\"footer\">\n" +
                        "    <p>📊 <a href=\"/config/show\" class=\"json-link\" target=\"_blank\">查看 JSON 格式</a></p>\n" +
                        "    <p>生成时间: %s</p>\n" +
                        "    <p>© 2025 %s - 配置仪表板</p>\n" +
                        "</div>\n",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                appProperties.getName()
        );
    }
}