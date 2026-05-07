package com.zwnsyw.zwwwspringbootbasetemplate.security.interceptor;

import com.zwnsyw.zwwwspringbootbasetemplate.security.session.SessionCookieManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Session 刷新拦截器
 * <p>
 * 实现滑动窗口机制：每次有效请求都会刷新 Session 过期时间
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SessionRefreshInterceptor implements HandlerInterceptor {

    private final SessionCookieManager sessionCookieManager;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 尝试刷新 Session
        if (sessionCookieManager.refreshSession(request)) {
            log.trace("Session refreshed for request: {}", request.getRequestURI());
        }
        // 无论刷新成功与否，都继续处理请求
        // 权限检查由 AuthInterceptor 负责
        return true;
    }
}