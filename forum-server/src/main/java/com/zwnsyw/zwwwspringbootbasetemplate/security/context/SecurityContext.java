package com.zwnsyw.zwwwspringbootbasetemplate.security.context;

import com.zwnsyw.zwwwspringbootbasetemplate.exception.BusinessException;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import lombok.extern.slf4j.Slf4j;

/**
 * 安全上下文 - 使用 ThreadLocal 存储当前请求的用户信息
 * <p>
 * ==================== 工作原理 ====================
 *
 * 每个 HTTP 请求线程独立存储一份用户信息，不同线程互不影响：
 *
 * Thread-1 (请求A): SecurityContext -> User A
 * Thread-2 (请求B): SecurityContext -> User B
 * Thread-3 (请求C): SecurityContext -> User C
 *
 * ==================== 关键特性 ====================
 *
 * 1. ThreadLocal 隔离：每个请求线程独立存储
 * 2. 自动清理：拦截器 afterCompletion 中调用 clear()
 * 3. 防止泄露：线程池复用线程时防止数据混乱
 * 4. 获取用户：getCurrentUser()、requireCurrentUser()、getCurrentUserId()
 *
 * ==================== 使用方式 ====================
 *
 * // 在 Controller 中使用
 * @GetMapping("/profile")
 * public ResponseEntity<?> getProfile() {
 *     LoginUserVO user = SecurityContext.requireCurrentUser();
 *     return ResponseEntity.ok(user);
 * }
 *
 * // 在 Service 中使用
 * public void updateOrder(Order order) {
 *     Long userId = SecurityContext.requireCurrentUserId();
 *     // 验证用户是否为订单所有者
 *     if (!order.getUserId().equals(userId)) {
 *         throw new BusinessException("无权操作他人订单");
 *     }
 * }
 *
 * // 判断是否登录
 * if (SecurityContext.isAuthenticated()) {
 *     // 用户已登录
 * }
 */
@Slf4j
public class SecurityContext {

    // ThreadLocal 容器，每个线程存储一份用户信息
    private static final ThreadLocal<LoginUserVO> USER_HOLDER = new ThreadLocal<>();

    private SecurityContext() {
        // 私有构造函数，防止误操作实例化
    }

    /**
     * 设置当前请求的用户信息
     * <p>
     * 由 AuthorizationInterceptor 在请求处理前调用
     * </p>
     *
     * @param user 登录用户信息，null 时清除之前的信息
     */
    public static void setCurrentUser(LoginUserVO user) {
        if (user == null) {
            clear();
        } else {
            USER_HOLDER.set(user);
            log.debug("Set current user: {}", user.getId());
        }
    }

    /**
     * 获取当前请求的用户信息
     * <p>
     * 如果用户未登录返回 null
     * </p>
     *
     * @return 当前登录用户，未登录时返回 null
     */
    public static LoginUserVO getCurrentUser() {
        return USER_HOLDER.get();
    }

    /**
     * 获取当前用户信息，如果未登录抛出异常
     * <p>
     * 推荐在需要用户信息的地方使用此方法
     * </p>
     *
     * @return 当前登录用户
     * @throws BusinessException 用户未登录时抛出 NOT_LOGIN_ERROR
     */
    public static LoginUserVO requireCurrentUser() {
        LoginUserVO user = getCurrentUser();
        if (user == null) {
            log.warn("User not authenticated when calling requireCurrentUser()");
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR, "用户未登录");
        }
        return user;
    }

    /**
     * 获取当前用户的 ID
     * <p>
     * 如果用户未登录返回 null
     * </p>
     *
     * @return 当前用户 ID，未登录时返回 null
     */
    public static Long getCurrentUserId() {
        LoginUserVO user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    /**
     * 获取当前用户的 ID，如果未登录抛出异常
     * <p>
     * 推荐在需要用户 ID 的地方使用此方法
     * </p>
     *
     * @return 当前用户 ID
     * @throws BusinessException 用户未登录时抛出 NOT_LOGIN_ERROR
     */
    public static Long requireCurrentUserId() {
        return requireCurrentUser().getId();
    }

    /**
     * 获取当前用户名
     *
     * @return 当前用户名
     */
    public static String getCurrentUsername() {
        LoginUserVO user = getCurrentUser();
        return user != null ? user.getUserName() : null;
    }

    /**
     * 清除当前线程的用户信息
     * <p>
     * 由 AuthorizationInterceptor.afterCompletion() 自动调用
     * 防止线程池中线程复用时信息泄露
     * </p>
     */
    public static void clear() {
        USER_HOLDER.remove();
        log.debug("SecurityContext cleared");
    }

    /**
     * 判断用户是否已认证（已登录）
     * <p>
     * 用于条件判断，不抛异常
     * </p>
     *
     * @return true 用户已登录，false 用户未登录
     */
    public static boolean isAuthenticated() {
        return getCurrentUser() != null;
    }

    /**
     * 判断当前用户 ID 是否与指定 ID 相同
     * <p>
     * 用于数据级权限检查
     * </p>
     *
     * @param userId 要比较的用户 ID
     * @return true 相同，false 不相同或未登录
     */
    public static boolean isCurrentUser(Long userId) {
        if (userId == null) {
            return false;
        }
        Long currentUserId = getCurrentUserId();
        return currentUserId != null && currentUserId.equals(userId);
    }

    /**
     * 判断当前用户是否具有指定角色
     * <p>
     * 这里仅做简单演示，实际应该通过 PermissionHandler 检查
     * </p>
     *
     * @param role 角色名
     * @return true 拥有指定角色，false 没有或未登录
     */
    public static boolean hasRole(String role) {
        LoginUserVO user = getCurrentUser();
        if (user == null) {
            return false;
        }

//        // 检查单角色
//        if (role.equals(user.getUserRole())) {
//            return true;
//        }

        // 检查多角色集合
        if (user.getRoles() != null) {
            return user.getRoles().contains(role);
        }

        return false;
    }
}