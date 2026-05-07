package com.zwnsyw.zwwwspringbootbasetemplate.security.session;

import com.zwnsyw.zwwwspringbootbasetemplate.config.AppProperties;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Session Cookie 管理器
 * <p>
 * 统一管理 Cookie 的创建、读取、删除，以及与 SessionStore 的交互
 * </p>
 *
 * ==================== 职责 ====================
 *
 * 1. 创建 Session 并设置 Cookie
 * 2. 从请求中读取 Session ID
 * 3. 从请求中获取登录用户信息
 * 4. 清除 Session 和 Cookie
 * 5. 刷新 Session
 *
 * ==================== 安全特性 ====================
 *
 * 1. HttpOnly: 防止 XSS 攻击，JS 无法访问 Cookie
 * 2. SameSite: 防止 CSRF 攻击
 *    - Strict: 完全禁止跨站请求携带 Cookie
 *    - Lax: 允许部分跨站请求（如链接跳转）
 *    - None: 允许跨站请求（需要 Secure=true）
 * 3. Secure: 仅 HTTPS 传输（生产环境必须开启）
 *
 * ==================== 使用示例 ====================
 *
 * // 登录时创建 Session
 * sessionCookieManager.createSessionAndSetCookie(loginUserVO, response);
 *
 * // 获取当前登录用户
 * LoginUserVO user = sessionCookieManager.getLoginUserFromRequest(request);
 *
 * // 登出时清除 Session
 * sessionCookieManager.clearSessionAndCookie(request, response);
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SessionCookieManager {

    private final SessionStore sessionStore;
    private final AppProperties appProperties;

    /**
     * 获取 Session 配置（便捷方法）
     */
    private AppProperties.SessionConfig getSessionConfig() {
        return appProperties.getSession();
    }

    /**
     * 创建 Session 并设置 Cookie
     *
     * @param user     登录用户信息
     * @param response HTTP 响应
     * @return 生成的 Session ID
     */
    public String createSessionAndSetCookie(LoginUserVO user, HttpServletResponse response) {
        // 创建 Session
        String sessionId = sessionStore.createSession(user);

        // 设置 Cookie
        addCookieToResponse(response, sessionId);

        log.debug("Session created and cookie set: sessionId={}, userId={}",
                sessionId, user.getId());

        return sessionId;
    }

    /**
     * 从请求中获取 Session ID
     *
     * @param request HTTP 请求
     * @return Session ID，不存在返回 null
     */
    public String getSessionIdFromRequest(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null || cookies.length == 0) {
            return null;
        }

        String cookieName = getSessionConfig().getCookieName();
        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName())) {
                // 添加 sessionId 格式校验
                String value = cookie.getValue();
                if (isValidSessionId(value)) {
                    return value;
                }
            }
        }
        return null;
    }

    private boolean isValidSessionId(String sessionId) {
        // 验证 sessionId 格式（应该是 UUID 去掉横线）
        return sessionId != null && sessionId.matches("^[a-f0-9]{32}$");
    }

    /**
     * 从请求中获取登录用户信息
     *
     * @param request HTTP 请求
     * @return 登录用户信息，未登录或 Session 过期返回 null
     */
    public LoginUserVO getLoginUserFromRequest(HttpServletRequest request) {
        String sessionId = getSessionIdFromRequest(request);
        if (sessionId == null) {
            return null;
        }
        return sessionStore.getSession(sessionId);
    }

    /**
     * 清除 Session 和 Cookie
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     */
    public void clearSessionAndCookie(HttpServletRequest request, HttpServletResponse response) {
        String sessionId = getSessionIdFromRequest(request);

        // 清除 Session
        if (sessionId != null) {
            sessionStore.removeSession(sessionId);
        }

        // 清除 Cookie
        removeCookieFromResponse(response);

        log.debug("Session and cookie cleared: sessionId={}", sessionId);
    }

    /**
     * 刷新 Session 过期时间
     *
     * @param request HTTP 请求
     * @return true 刷新成功，false Session 不存在
     */
    public boolean refreshSession(HttpServletRequest request) {
        String sessionId = getSessionIdFromRequest(request);
        if (sessionId == null) {
            return false;
        }
        return sessionStore.refreshSession(sessionId);
    }

    /**
     * 更新 Session 中的用户信息
     *
     * @param request HTTP 请求
     * @param user    新的用户信息
     * @return true 更新成功，false Session 不存在
     */
    public boolean updateSession(HttpServletRequest request, LoginUserVO user) {
        String sessionId = getSessionIdFromRequest(request);
        if (sessionId == null) {
            return false;
        }
        return sessionStore.updateSession(sessionId, user);
    }

    /**
     * 检查 Session 是否有效
     *
     * @param request HTTP 请求
     * @return true 有效，false 无效或不存在
     */
    public boolean isSessionValid(HttpServletRequest request) {
        String sessionId = getSessionIdFromRequest(request);
        return sessionId != null && sessionStore.existsSession(sessionId);
    }

    /**
     * 获取 Session 剩余时间（秒）
     *
     * @param request HTTP 请求
     * @return 剩余秒数，-1 表示不存在
     */
    public long getSessionRemainingTime(HttpServletRequest request) {
        String sessionId = getSessionIdFromRequest(request);
        if (sessionId == null) {
            return -1;
        }
        return sessionStore.getSessionTTL(sessionId);
    }

    /**
     * 强制用户下线（删除所有 Session）
     *
     * @param userId 用户 ID
     * @return 删除的 Session 数量
     */
    public int forceLogout(Long userId) {
        return sessionStore.removeAllSessionsByUserId(userId);
    }

    /**
     * 添加 Cookie 到响应
     * <p>
     * 设置安全相关的 Cookie 属性
     * </p>
     */
    private void addCookieToResponse(HttpServletResponse response, String sessionId) {
        AppProperties.SessionConfig config = getSessionConfig();

        String cookieName = config.getCookieName();
        String cookiePath = config.getCookiePath();
        String cookieDomain = config.getCookieDomain();
        String sameSite = config.getSameSite();
        boolean httpOnly = config.isHttpOnly();
        boolean secure = config.isSecure();

        // 构建 Set-Cookie 头（支持 SameSite 属性）
        StringBuilder cookieBuilder = new StringBuilder();
        cookieBuilder.append(cookieName).append("=").append(sessionId);
        cookieBuilder.append("; Path=").append(cookiePath);

        if (cookieDomain != null && !cookieDomain.isEmpty()) {
            cookieBuilder.append("; Domain=").append(cookieDomain);
        }

        if (httpOnly) {
            cookieBuilder.append("; HttpOnly");
        }

        if (secure) {
            cookieBuilder.append("; Secure");
        }

        if (sameSite != null && !sameSite.isEmpty()) {
            cookieBuilder.append("; SameSite=").append(sameSite);
        }

        // 使用 Set-Cookie 头，支持现代浏览器的 SameSite 属性
        response.addHeader("Set-Cookie", cookieBuilder.toString());

        log.debug("Cookie set: {}", cookieBuilder);
    }

    /**
     * 从响应中移除 Cookie
     */
    private void removeCookieFromResponse(HttpServletResponse response) {
        AppProperties.SessionConfig config = getSessionConfig();

        String cookieName = config.getCookieName();
        String cookiePath = config.getCookiePath();

        // 设置 Cookie 过期
        Cookie cookie = new Cookie(cookieName, "");
        cookie.setPath(cookiePath);
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);

        log.debug("Cookie removed: {}", cookieName);
    }
}