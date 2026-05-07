package com.zwnsyw.zwwwspringbootbasetemplate.security.config;

import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.Anonymous;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 匿名访问 URL 配置
 * <p>
 * 自动扫描 @Anonymous 注解，收集允许匿名访问的 URL
 * </p>
 *
 * ==================== 工作流程 ====================
 *
 * 1. 在拦截器中调用 isAnonymousUrl() 检查请求
 * 2. 通过 AntPathMatcher 匹配请求路径是否允许匿名访问
 * 3. 首次调用时自动扫描 @Anonymous 注解
 * 4. 后续调用使用缓存的 URL 列表
 *
 * ==================== 使用方式 ====================
 *
 * 在拦截器中使用：
 *
 * @Component
 * public class AuthorizationInterceptor implements HandlerInterceptor {
 *     @Autowired
 *     private AnonymousUrlConfig anonymousUrlConfig;
 *
 *     public boolean preHandle(HttpServletRequest request, ...) {
 *         String requestUri = request.getRequestURI();
 *
 *         if (anonymousUrlConfig.isAnonymousUrl(requestUri)) {
 *             // 允许匿名访问
 *             return true;
 *         }
 *         // 需要验证权限
 *     }
 * }
 *
 * ==================== @Anonymous 注解位置 ====================
 *
 * 1. 方法级别（推荐）：
 *    @GetMapping("/public")
 *    @Anonymous
 *    public ResponseEntity<?> publicApi() {
 *        return ResponseEntity.ok("公开接口");
 *    }
 *
 * 2. 类级别（整个 Controller 允许匿名）：
 *    @RestController
 *    @Anonymous
 *    public class PublicController { }
 *
 * ==================== 关键特性 ====================
 *
 * - 支持路径变量：/user/{id} -> /user/*
 * - 线程安全：使用 volatile + synchronized 保证只扫描一次
 * - 延迟加载：首次调用时才扫描注解
 * - 缓存机制：扫描结果缓存在内存中
 */
@Slf4j
@Configuration
public class AnonymousUrlConfig {

    private static final Pattern PATH_VARIABLE_PATTERN = Pattern.compile("\\{[^}]+}");

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Getter
    private volatile Set<String> anonymousUrls;

    private final ObjectProvider<RequestMappingHandlerMapping> requestMappingHandlerMappingProvider;

    /**
     * 使用 ObjectProvider 延迟加载，避免 Bean 创建顺序问题
     */
    public AnonymousUrlConfig(ObjectProvider<RequestMappingHandlerMapping> requestMappingHandlerMappingProvider) {
        this.requestMappingHandlerMappingProvider = requestMappingHandlerMappingProvider;
    }

    /**
     * 检查请求 URL 是否允许匿名访问
     *
     * ==================== 处理流程 ====================
     *
     * 1. 规范化请求路径
     *    - 原始路径：/api/auth/login
     *    - 处理后：/auth/login（移除 /api 前缀）
     *
     * 2. 首次加载匿名 URL 列表
     *    - 扫描所有 @Anonymous 注解的方法/类
     *    - 缓存到 anonymousUrls
     *
     * 3. 匹配请求路径
     *    - 使用 AntPathMatcher 进行模式匹配
     *    - 支持通配符：/user/* 匹配 /user/123
     *
     * @param requestUrl 请求 URL（完整路径，包含 /api 前缀）
     * @return 是否允许匿名访问
     *
     * 使用示例：
     * boolean isAnonymous = anonymousUrlConfig.isAnonymousUrl("/api/auth/login");
     */
    public boolean isAnonymousUrl(String requestUrl) {
        // 第一步：规范化请求路径
        String normalizedUrl = normalizeRequestPath(requestUrl);

        log.trace("Checking anonymous URL: original={}, normalized={}", requestUrl, normalizedUrl);

        // 第二步：首次调用时才加载匿名 URL 列表
        if (anonymousUrls == null) {
            synchronized (this) {
                if (anonymousUrls == null) {
                    loadAnonymousUrls();
                }
            }
        }

        // 第三步：遍历所有匿名 URL 模式，使用 AntPathMatcher 判断是否匹配
        for (String pattern : anonymousUrls) {
            if (pathMatcher.match(pattern, normalizedUrl)) {
                log.debug("Request matched anonymous URL pattern: url={}, pattern={}", normalizedUrl, pattern);
                return true;
            }
        }

        log.trace("Request does not match any anonymous URL pattern: {}", normalizedUrl);
        return false;
    }

    /**
     * 规范化请求路径
     *
     * 作用：移除服务器上下文路径前缀，只保留业务 URI
     *
     * 处理规则：
     * 1. 如果以 /api 开头，去掉 /api（匹配 server.servlet.context-path=/api）
     * 2. 否则保持原样
     *
     * 示例：
     * /api/auth/login → /auth/login
     * /auth/login → /auth/login
     * /api/user/123 → /user/123
     *
     * @param requestUrl 原始请求 URL
     * @return 规范化后的路径
     */
    private String normalizeRequestPath(String requestUrl) {
        if (requestUrl == null) {
            return "";
        }

        // ✅ 方法一：移除已知的上下文路径前缀
        // 适用于：server.servlet.context-path=/api 的配置
        if (requestUrl.startsWith("/api")) {
            return requestUrl.substring(4);  // 移除 "/api" 前缀
        }

        // ✅ 方法二：如果需要支持动态上下文路径，可以从 HTTP Request 中获取
        // 但由于 isAnonymousUrl 方法没有 request 参数，这里保持简单处理

        return requestUrl;
    }

    /**
     * 扫描 @Anonymous 注解，加载匿名访问 URL
     *
     * 此方法在首次调用 isAnonymousUrl() 时执行
     *
     * ==================== 扫描流程 ====================
     *
     * 1. 获取所有 Spring MVC 映射的处理方法
     * 2. 检查是否有 @Anonymous 注解
     * 3. 提取 URL 路径模式
     * 4. 将路径变量转换为通配符
     * 5. 缓存到 anonymousUrls
     */
    private synchronized void loadAnonymousUrls() {
        // 双重检查：如果已加载，直接返回
        if (anonymousUrls != null) {
            return;
        }

        Set<String> urls = new HashSet<>();
        RequestMappingHandlerMapping mapping = requestMappingHandlerMappingProvider.getIfAvailable();

        if (mapping == null) {
            log.warn("RequestMappingHandlerMapping not available, using empty anonymous URL list");
            anonymousUrls = urls;
            return;
        }

        Map<RequestMappingInfo, HandlerMethod> handlerMethods = mapping.getHandlerMethods();

        handlerMethods.forEach((mappingInfo, handlerMethod) -> {
            // 检查是否有 @Anonymous 注解
            if (hasAnonymousAnnotation(handlerMethod)) {
                // 兼容两种路径匹配策略
                Set<String> patterns = new HashSet<>();

                // Spring Boot 2.6+ 使用 PathPatternsCondition
                if (mappingInfo.getPathPatternsCondition() != null) {
                    mappingInfo.getPathPatternsCondition().getPatterns()
                            .forEach(p -> patterns.add(p.getPatternString()));
                }
                // 旧版本使用 PatternsCondition
                else if (mappingInfo.getPatternsCondition() != null) {
                    patterns.addAll(mappingInfo.getPatternsCondition().getPatterns());
                }

                patterns.forEach(pattern -> {
                    // 将路径变量转换为 AntPattern
                    // 例如：/user/{id} -> /user/*
                    String antPattern = PATH_VARIABLE_PATTERN.matcher(pattern).replaceAll("*");
                    urls.add(antPattern);
                    log.debug("Registered anonymous URL pattern: {} -> {}", pattern, antPattern);
                });
            }
        });

        anonymousUrls = urls;
        log.info("Loaded {} anonymous URL patterns: {}", urls.size(), urls);
    }

    /**
     * 判断 Handler 方法或其所属类是否有 @Anonymous 注解
     *
     * ==================== 检查顺序 ====================
     *
     * 1. 优先检查方法级别的注解
     *    - 如果方法有 @Anonymous，直接返回 true
     *
     * 2. 再检查类级别的注解
     *    - 如果类有 @Anonymous，该类的所有方法都允许匿名访问
     *
     * @param handlerMethod Handler 方法
     * @return 是否有 @Anonymous 注解
     */
    private boolean hasAnonymousAnnotation(HandlerMethod handlerMethod) {
        // 先检查方法级别的注解
        Anonymous methodAnnotation = AnnotationUtils.findAnnotation(
                handlerMethod.getMethod(),
                Anonymous.class
        );
        if (methodAnnotation != null) {
            return true;
        }

        // 再检查类级别的注解
        Anonymous classAnnotation = AnnotationUtils.findAnnotation(
                handlerMethod.getBeanType(),
                Anonymous.class
        );
        return classAnnotation != null;
    }

    /**
     * 获取当前已加载的所有匿名 URL（用于调试）
     *
     * @return 匿名 URL 集合
     */
    public Set<String> getLoadedAnonymousUrls() {
        if (anonymousUrls == null) {
            synchronized (this) {
                if (anonymousUrls == null) {
                    loadAnonymousUrls();
                }
            }
        }
        return new HashSet<>(anonymousUrls);
    }

    /**
     * 打印所有匿名 URL（用于调试和监控）
     *
     * 使用示例：
     * anonymousUrlConfig.printAnonymousUrls();
     */
    public void printAnonymousUrls() {
        Set<String> urls = getLoadedAnonymousUrls();
        log.info("========== Anonymous URLs ==========");
        urls.forEach(url -> log.info("  - {}", url));
        log.info("Total: {}", urls.size());
        log.info("====================================");
    }
}