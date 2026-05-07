package com.zwnsyw.zwwwspringbootbasetemplate.security.interceptor;

import com.zwnsyw.zwwwspringbootbasetemplate.exception.BusinessException;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresPermission;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresRole;
import com.zwnsyw.zwwwspringbootbasetemplate.security.config.AnonymousUrlConfig;
import com.zwnsyw.zwwwspringbootbasetemplate.security.context.SecurityContext;
import com.zwnsyw.zwwwspringbootbasetemplate.security.handler.PermissionHandler;
import com.zwnsyw.zwwwspringbootbasetemplate.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 鉴权拦截器 - 权限和认证的核心
 * <p>
 * ==================== 执行流程 ====================
 *
 * preHandle (请求处理前):
 * 1. 检查是否是 HandlerMethod（Controller 方法）
 * 2. 放行 OPTIONS 请求（CORS 预检）
 * 3. 检查 URL 是否允许匿名访问
 *   - 是：尝试获取用户信息（可选），继续处理
 *   - 否：必须获取用户信息，否则拒绝
 * 4. 检查 @RequiresPermission 和 @RequiresRole 注解
 *
 * afterCompletion (请求完成后，总是会调用):
 * 5. 清理 ThreadLocal 中的用户信息（防止线程池泄露）
 *
 * ==================== 注意事项 ====================
 *
 * - 即使发生异常，afterCompletion 也会被调用
 * - OPTIONS 请求自动放行（CORS 预检）
 * - 非 Controller 方法（静态资源等）自动放行
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthorizationInterceptor implements HandlerInterceptor {

    private final AuthService authService;
    private final AnonymousUrlConfig anonymousUrlConfig;
    private final PermissionHandler permissionHandler;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        // 1. 非 Controller 方法直接放行（静态资源、异常处理等）
        if (!(handler instanceof HandlerMethod)) {
            log.debug("Not a HandlerMethod, pass through");
            return true;
        }

        String requestUri = request.getRequestURI();
        String method = request.getMethod();

        // 2. OPTIONS 请求放行（CORS 预检）
        if ("OPTIONS".equalsIgnoreCase(method)) {
            log.debug("OPTIONS request, pass through for CORS preflight");
            return true;
        }

        log.debug("Checking authorization for {} {}", method, requestUri);

        // 3. 检查是否匿名访问 URL
        if (anonymousUrlConfig.isAnonymousUrl(requestUri)) {
            log.debug("Anonymous URL, no authentication required");
            // 尝试获取用户信息（用于日志、审计等）
            trySetCurrentUser(request);
            return true;
        }

        // 4. 非匿名 URL 必须获取用户信息
        LoginUserVO loginUser = authService.getLoginUser(request);
        if (loginUser == null) {
            log.warn("Authentication required but user not found for {}", requestUri);
            auditLog(request, null, "ACCESS_DENIED", "NOT_LOGIN");
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }

        // 将用户信息存储到 ThreadLocal
        SecurityContext.setCurrentUser(loginUser);
        log.debug("User authenticated: {}", loginUser.getId());

        // 5. 检查权限和角色注解
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        try {
            checkPermissionAnnotations(handlerMethod, request, loginUser);
            checkRoleAnnotations(handlerMethod, request, loginUser);

            // 权限检查通过，记录审计日志
            auditLog(request, loginUser, "ACCESS_GRANTED", "SUCCESS");
        } catch (BusinessException e) {
            // 权限检查失败，记录审计日志
            auditLog(request, loginUser, "ACCESS_DENIED", e.getMessage());
            throw e;
        }

        return true;
    }

    /**
     * 请求完成后必须清理 ThreadLocal
     * 即使发生异常也会调用此方法
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) throws Exception {
        // 清理 ThreadLocal，防止线程池复用时信息泄露
        if (SecurityContext.isAuthenticated()) {
            Long userId = SecurityContext.getCurrentUserId();
            log.debug("Clearing SecurityContext for user {}", userId);
        }
        SecurityContext.clear();
    }

    /**
     * 尝试获取用户信息（匿名访问时使用）
     * 不抛异常，失败时忽略
     */
    private void trySetCurrentUser(HttpServletRequest request) {
        try {
            LoginUserVO loginUser = authService.getLoginUser(request);
            if (loginUser != null) {
                SecurityContext.setCurrentUser(loginUser);
                log.debug("Set user info for anonymous request: {}", loginUser.getId());
            }
        } catch (Exception e) {
            // 忽略异常，匿名访问不需要用户信息
            log.trace("Failed to get user info for anonymous request", e);
        }
    }

    /**
     * 检查权限注解
     */
    private void checkPermissionAnnotations(HandlerMethod handlerMethod,
                                            HttpServletRequest request,
                                            LoginUserVO user)  {
        Method method = handlerMethod.getMethod();
        Class<?> beanType = handlerMethod.getBeanType();

        // 优先检查方法级别注解
        RequiresPermission methodPermission = method.getAnnotation(RequiresPermission.class);
        if (methodPermission != null) {
            validatePermission(methodPermission, method.getName(), "方法", request, user);
            return;
        }

        // 再检查类级别注解
        RequiresPermission classPermission = beanType.getAnnotation(RequiresPermission.class);
        if (classPermission != null) {
            validatePermission(classPermission, beanType.getName(), "类", request, user);
        }
    }

    /**
     * 检查角色注解
     */
    private void checkRoleAnnotations(HandlerMethod handlerMethod,
                                      HttpServletRequest request,
                                      LoginUserVO user) {
        Method method = handlerMethod.getMethod();
        Class<?> beanType = handlerMethod.getBeanType();

        // 优先检查方法级别注解
        RequiresRole methodRole = method.getAnnotation(RequiresRole.class);
        if (methodRole != null) {
            validateRole(methodRole, method.getName(), "方法", request, user);
            return;
        }

        // 再检查类级别注解
        RequiresRole classRole = beanType.getAnnotation(RequiresRole.class);
        if (classRole != null) {
            validateRole(classRole, beanType.getName(), "类", request, user);
        }
    }

    /**
     * 验证权限，失败抛出异常
     */
    private void validatePermission(RequiresPermission annotation, String target, String type,
                                    HttpServletRequest request, LoginUserVO user) {
        if (!permissionHandler.hasPermission(annotation.value(), annotation.logical())) {
            String permissions = Arrays.toString(annotation.value());
            Long userId = SecurityContext.getCurrentUserId();

            log.warn("{} {} - 权限不足 - userId: {}, required: {}, logical: {}",
                    type, target, userId, permissions, annotation.logical());

            // 审计日志：权限拒绝
            auditLog(request, user, "PERMISSION_CHECK_FAILED",
                    "Required: " + permissions + ", Logical: " + annotation.logical());

            throw new BusinessException(ErrorCode.FORBIDDEN,
                    "权限不足，需要 " + permissions + " 权限");
        }
    }

    /**
     * 验证角色，失败抛出异常
     */
    private void validateRole(RequiresRole annotation, String target, String type,
                              HttpServletRequest request, LoginUserVO user) {
        if (!permissionHandler.hasRole(annotation.value(), annotation.logical())) {
            String roles = Arrays.toString(annotation.value());
            Long userId = SecurityContext.getCurrentUserId();

            log.warn("{} {} - 角色不足 - userId: {}, required: {}, logical: {}",
                    type, target, userId, roles, annotation.logical());

            // 审计日志：角色拒绝
            auditLog(request, user, "ROLE_CHECK_FAILED",
                    "Required: " + roles + ", Logical: " + annotation.logical());

            throw new BusinessException(ErrorCode.NO_AUTH_ERROR,
                    "角色权限不足，需要 " + roles + " 角色");
        }
    }

    /**
     * 审计日志记录
     *
     * @param request HTTP 请求
     * @param user 用户信息（可能为 null）
     * @param action 操作（ACCESS_DENIED, ACCESS_GRANTED, PERMISSION_CHECK_FAILED 等）
     * @param result 结果描述
     *
     * 使用场景：
     * 1. 访问被拒绝：auditLog(request, null, "ACCESS_DENIED", "NOT_LOGIN")
     * 2. 权限检查失败：auditLog(request, user, "PERMISSION_CHECK_FAILED", "Required: user:add")
     * 3. 访问成功：auditLog(request, user, "ACCESS_GRANTED", "SUCCESS")
     */
    private void auditLog(HttpServletRequest request, LoginUserVO user,
                          String action, String result) {
        String userId = user != null ? String.valueOf(user.getId()) : "ANONYMOUS";
        String userAccount = user != null ? user.getUserAccount() : "ANONYMOUS";

        log.info("AUDIT: userId={}, account={}, method={}, uri={}, action={}, result={}",
                userId, userAccount,
                request.getMethod(), request.getRequestURI(),
                action, result);
    }
}