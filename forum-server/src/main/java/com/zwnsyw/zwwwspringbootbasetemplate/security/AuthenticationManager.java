// AuthenticationManager.java - 修复版本
package com.zwnsyw.zwwwspringbootbasetemplate.security;

import com.zwnsyw.zwwwspringbootbasetemplate.config.AppProperties;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.jwt.JwtTokenBlacklist;
import com.zwnsyw.zwwwspringbootbasetemplate.security.jwt.JwtTokenProvider;
import com.zwnsyw.zwwwspringbootbasetemplate.security.session.SessionCookieManager;
import com.zwnsyw.zwwwspringbootbasetemplate.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class AuthenticationManager {

    private final AppProperties appProperties;
    private final AppProperties.AuthConfig authConfig;

    // 可选依赖
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtTokenBlacklist jwtTokenBlacklist;
    private final SessionCookieManager sessionCookieManager;
    private final UserService userService;

    @Autowired
    public AuthenticationManager(
            AppProperties appProperties,
            @Autowired(required = false) JwtTokenProvider jwtTokenProvider,
            @Autowired(required = false) JwtTokenBlacklist jwtTokenBlacklist,
            @Autowired(required = false) SessionCookieManager sessionCookieManager,
            @Lazy UserService userService) {
        this.appProperties = appProperties;
        this.authConfig = appProperties.getAuth();
        this.jwtTokenProvider = jwtTokenProvider;
        this.jwtTokenBlacklist = jwtTokenBlacklist;
        this.sessionCookieManager = sessionCookieManager;
        this.userService = userService;

        validateConfiguration();
    }

    private void validateConfiguration() {
        if (authConfig.supportsJwt() && jwtTokenProvider == null) {
            throw new IllegalStateException("JWT 模式已启用，但 JwtTokenProvider 未注入");
        }
        if (authConfig.supportsSession() && sessionCookieManager == null) {
            throw new IllegalStateException("Session 模式已启用，但 SessionCookieManager 未注入");
        }
        log.info("认证管理器初始化完成，模式: {}", authConfig.getMode());
    }

    /**
     * 执行登录
     */
    public AuthResult login(User user, LoginUserVO loginUserVO,
                            HttpServletRequest request, HttpServletResponse response,
                            boolean rememberMe) {
        AuthResult result = new AuthResult();
        result.setLoginUser(loginUserVO);

        // Session 模式
        if (authConfig.supportsSession()) {
            sessionCookieManager.createSessionAndSetCookie(loginUserVO, response);
            log.debug("Session 已创建: userId={}", user.getId());
            result.setSessionCreated(true);
        }

        // JWT 模式
        if (authConfig.supportsJwt()) {
            // 使用 LoginUserVO 生成 Token
            String accessToken = jwtTokenProvider.generateAccessToken(loginUserVO);
            result.setAccessToken(accessToken);
            result.setExpiresIn(appProperties.getJwt().getExpiration());

            // Refresh Token
            if (appProperties.getJwt().isEnableRefreshToken()) {
                String refreshToken = jwtTokenProvider.generateRefreshToken(loginUserVO);
                result.setRefreshToken(refreshToken);
            }

            log.debug("JWT 已生成: userId={}", user.getId());
        }

        return result;
    }

    /**
     * 从请求中获取当前登录用户
     */
    public LoginUserVO getLoginUser(HttpServletRequest request) {
        if (authConfig.isHybridMode()) {
            return authConfig.isJwtFirst()
                    ? getLoginUserJwtFirst(request)
                    : getLoginUserSessionFirst(request);
        }

        if (authConfig.isJwtMode()) {
            return getLoginUserFromJwt(request);
        }

        return getLoginUserFromSession(request);
    }

    private LoginUserVO getLoginUserJwtFirst(HttpServletRequest request) {
        LoginUserVO user = getLoginUserFromJwt(request);
        if (user != null) {
            return user;
        }
        return getLoginUserFromSession(request);
    }

    private LoginUserVO getLoginUserSessionFirst(HttpServletRequest request) {
        LoginUserVO user = getLoginUserFromSession(request);
        if (user != null) {
            return user;
        }
        return getLoginUserFromJwt(request);
    }

    private LoginUserVO getLoginUserFromJwt(HttpServletRequest request) {
        if (!authConfig.supportsJwt() || jwtTokenProvider == null) {
            return null;
        }

        String token = extractToken(request);
        if (!StringUtils.hasText(token)) {
            return null;
        }

        if (!jwtTokenProvider.validateToken(token)) {
            log.debug("JWT 验证失败");
            return null;
        }

        if (jwtTokenBlacklist != null && jwtTokenBlacklist.isBlacklisted(token)) {
            log.debug("JWT 已被列入黑名单");
            return null;
        }

        // 从 Token 中获取 userId，然后查询最新用户信息
        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        if (userId == null) {
            return null;
        }

        // 查询数据库获取最新用户信息
        return userService.getLoginUserVOById(userId);
    }

    private LoginUserVO getLoginUserFromSession(HttpServletRequest request) {
        if (!authConfig.supportsSession() || sessionCookieManager == null) {
            return null;
        }
        return sessionCookieManager.getLoginUserFromRequest(request);
    }

    /**
     * 执行登出
     */
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        // 清除 Session
        if (authConfig.supportsSession() && sessionCookieManager != null) {
            sessionCookieManager.clearSessionAndCookie(request, response);
            log.debug("Session 已清除");
        }

        // JWT 加入黑名单
        if (authConfig.supportsJwt() && jwtTokenBlacklist != null) {
            String token = extractToken(request);
            if (StringUtils.hasText(token)) {
                long remainingSeconds = jwtTokenProvider.getTokenRemainingSeconds(token);
                if (remainingSeconds > 0) {
                    jwtTokenBlacklist.addToBlacklist(token, remainingSeconds);
                    log.debug("JWT 已加入黑名单");
                }
            }
        }
    }

    /**
     * 刷新 Token
     */
    public AuthResult refreshToken(String refreshToken) {
        if (!authConfig.supportsJwt() || jwtTokenProvider == null) {
            return null;
        }

        if (!jwtTokenProvider.validateToken(refreshToken)) {
            return null;
        }

        if (jwtTokenBlacklist != null && jwtTokenBlacklist.isBlacklisted(refreshToken)) {
            return null;
        }

        // 从 refresh token 获取用户ID
        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        if (userId == null) {
            return null;
        }

        // 获取最新用户信息
        LoginUserVO loginUserVO = userService.getLoginUserVOById(userId);
        if (loginUserVO == null) {
            return null;
        }

        // 生成新的 Access Token
        AuthResult result = new AuthResult();
        result.setLoginUser(loginUserVO);
        result.setAccessToken(jwtTokenProvider.generateAccessToken(loginUserVO));
        result.setExpiresIn(appProperties.getJwt().getExpiration());

        // 刷新旋转：旧Refresh加入黑名单，生成新Refresh（启用时）
        if (appProperties.getJwt().isEnableRefreshToken()) {
            long remainingSeconds = jwtTokenProvider.getTokenRemainingSeconds(refreshToken);
            if (jwtTokenBlacklist != null && remainingSeconds > 0) {
                jwtTokenBlacklist.addToBlacklist(refreshToken, remainingSeconds);
            }
            result.setRefreshToken(jwtTokenProvider.generateRefreshToken(loginUserVO));
        }

        return result;
    }

    /**
     * 强制用户下线
     */
    public int forceLogout(Long userId) {
        int count = 0;

        // Session 模式：清除用户的所有 Session
        if (authConfig.supportsSession() && sessionCookieManager != null) {
            count += sessionCookieManager.forceLogout(userId);
        }

        // JWT 模式：暂时无法主动让所有 Token 失效
        // 可以考虑维护一个用户级别的黑名单或版本号机制
        if (authConfig.supportsJwt()) {
            log.warn("JWT 模式下无法主动使所有 Token 失效，Token 将在过期后失效");
        }

        return count;
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(appProperties.getJwt().getHeaderName());
        String prefix = appProperties.getJwt().getTokenPrefix();

        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(prefix)) {
            return bearerToken.substring(prefix.length());
        }

        return request.getParameter("token");
    }

    public AppProperties.AuthConfig.AuthMode getCurrentMode() {
        return authConfig.getMode();
    }

    /**
     * 认证结果
     */
    @lombok.Data
    public static class AuthResult {
        private LoginUserVO loginUser;
        private boolean sessionCreated;
        private String accessToken;
        private String refreshToken;
        private long expiresIn;

        public Map<String, Object> toResponseMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("user", loginUser);
            if (accessToken != null) {
                map.put("accessToken", accessToken);
                map.put("tokenType", "Bearer");
                map.put("expiresIn", expiresIn);
            }
            if (refreshToken != null) {
                map.put("refreshToken", refreshToken);
            }
            return map;
        }
    }
}
