package com.zwnsyw.zwwwspringbootbasetemplate.security.jwt;

import com.zwnsyw.zwwwspringbootbasetemplate.config.AppProperties;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.context.SecurityContext;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashSet;

/**
 * JWT Token Filter
 *
 * ==================== 执行流程 ====================
 *
 * 1. 从 Authorization Header 提取 Token
 *    格式：Authorization: Bearer {token}
 *
 * 2. 验证 Token 有效性
 *    - 检查签名
 *    - 检查过期时间
 *
 * 3. 从 Token 中解析用户信息
 *    - userId、account、name、roles、permissions
 *
 * 4. 将用户信息存入 SecurityContext（ThreadLocal）
 *    - 后续 AuthorizationInterceptor 会使用此信息进行权限检查
 *
 * 5. 继续处理请求
 *
 * 6. finally 块中清理 SecurityContext
 *    - 防止线程池复用时信息泄露
 *
 * ==================== Filter vs Interceptor ====================
 *
 * Filter（Servlet 过滤器）：
 * ├─ 执行顺序：最先执行
 * ├─ 作用范围：整个 HTTP 请求/响应
 * ├─ 功能：可以修改请求/响应流
 * └─ 用途：Token 解析（本类）
 *
 * Interceptor（Spring MVC 拦截器）：
 * ├─ 执行顺序：Filter 之后
 * ├─ 作用范围：仅 Controller 方法
 * ├─ 功能：无法修改请求/响应流
 * └─ 用途：权限检查（AuthorizationInterceptor）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final AppProperties appProperties;
    private final JwtTokenBlacklist jwtTokenBlacklist;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            // 1. 从 Header 中提取 Token
            String token = extractToken(request);

            // 2. 验证 Token 有效性
            if (StringUtils.hasText(token)) {
                // 检查 Token 是否在黑名单中
                if (jwtTokenBlacklist.isBlacklisted(token)) {
                    log.debug("Token is blacklisted: {}", maskToken(token));
                } else if (jwtTokenProvider.validateToken(token)) {
                    // Token 有效，解析用户信息
                    LoginUserVO user = parseTokenToUser(token);
                    if (user != null) {
                        SecurityContext.setCurrentUser(user);
                        log.debug("JWT token authenticated for user: {}", user.getId());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Failed to process JWT token: {}", e.getMessage());
            // 不抛异常，继续处理请求
            // 权限检查由 AuthorizationInterceptor 负责
        }

        try {
            // 继续处理请求（Chain of Responsibility 模式）
            filterChain.doFilter(request, response);
        } finally {
            // 必须清理 SecurityContext
            // 防止线程池中线程被复用时信息泄露
            SecurityContext.clear();
        }
    }

    /**
     * 从 Authorization Header 中提取 Token
     *
     * 格式示例：
     * Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
     *
     * @param request HTTP 请求
     * @return Token 字符串（去掉 "Bearer " 前缀），不存在返回 null
     */
    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader(appProperties.getJwt().getHeaderName());

        if (!StringUtils.hasText(authHeader)) {
            return null;
        }

        String prefix = appProperties.getJwt().getTokenPrefix();
        if (authHeader.startsWith(prefix)) {
            return authHeader.substring(prefix.length()).trim();
        }

        log.trace("Invalid Authorization header format");
        return null;
    }

    /**
     * 从 Token 中解析用户信息
     *
     * @param token Token 字符串
     * @return LoginUserVO 对象，解析失败返回 null
     */
    private LoginUserVO parseTokenToUser(String token) {
        try {
            Claims claims = jwtTokenProvider.getClaimsFromToken(token);

            LoginUserVO user = new LoginUserVO();
            user.setId(Long.valueOf(claims.getSubject()));
            user.setUserAccount((String) claims.get("account"));
            user.setUserName((String) claims.get("name"));
            user.setUserAvatar((String) claims.get("avatar"));

            // 提取角色列表
            @SuppressWarnings("unchecked")
            java.util.List<String> rolesList = (java.util.List<String>) claims.get("roles");
            if (rolesList != null) {
                user.setRoles(new HashSet<>(rolesList));
            } else {
                user.setRoles(new HashSet<>());
            }

            // 提取权限列表
            @SuppressWarnings("unchecked")
            java.util.List<String> permissionsList = (java.util.List<String>) claims.get("permissions");
            if (permissionsList != null) {
                user.setPermissions(new HashSet<>(permissionsList));
            } else {
                user.setPermissions(new HashSet<>());
            }

            // 设置权限缓存时间（Token 中的权限是最新的）
            user.setPermissionsCacheTime(System.currentTimeMillis());

            log.trace("Token parsed successfully for user: {}", user.getId());

            return user;
        } catch (Exception e) {
            log.warn("Failed to parse JWT token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 是否应该跳过此请求（不处理 Filter）
     *
     * @param request HTTP 请求
     * @return true 跳过，false 处理
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getServletPath();

        // 跳过静态资源和系统接口
        return path.startsWith("/static/") ||
                path.startsWith("/swagger-resources/") ||
                path.startsWith("/v3/api-docs/") ||
                path.startsWith("/webjars/") ||
                path.equals("/favicon.ico") ||
                path.equals("/doc.html") ||
                path.equals("/health") ||
                path.equals("/error");
    }

    /**
     * 掩盖 Token（仅显示前 20 个字符，用于日志）
     *
     * @param token 完整 Token
     * @return 掩盖后的 Token
     */
    private String maskToken(String token) {
        if (token == null || token.length() <= 20) {
            return "***";
        }
        return token.substring(0, 20) + "...";
    }
}
