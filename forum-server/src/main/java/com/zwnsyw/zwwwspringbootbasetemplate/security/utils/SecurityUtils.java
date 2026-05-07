package com.zwnsyw.zwwwspringbootbasetemplate.security.utils;

import com.zwnsyw.zwwwspringbootbasetemplate.exception.BusinessException;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.context.SecurityContext;
import com.zwnsyw.zwwwspringbootbasetemplate.security.enums.Logical;
import com.zwnsyw.zwwwspringbootbasetemplate.security.handler.PermissionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 安全工具类 - 提供权限校验、用户获取等便捷方法
 * <p>
 * ==================== 使用场景 ====================
 *
 * 1. 获取当前用户信息
 *    LoginUserVO user = SecurityUtils.requireLoginUser();
 *    Long userId = SecurityUtils.getUserId();
 *
 * 2. 权限校验（失败抛异常）
 *    SecurityUtils.checkPermission("user:add");
 *    SecurityUtils.checkAnyPermission("user:add", "user:edit");
 *    SecurityUtils.checkRole("admin");
 *
 * 3. 权限判断（返回 boolean）
 *    if (SecurityUtils.hasPermission("user:delete")) { }
 *    if (SecurityUtils.isAdmin()) { }
 *
 * 4. 数据级权限检查
 *    SecurityUtils.checkSelfOrAdmin(userId);  // 只允许本人或管理员
 *    SecurityUtils.checkOwner(ownerId);        // 只允许所有者
 *
 * ==================== 方法分类 ====================
 *
 * 获取用户信息类：
 * - getLoginUser()
 * - requireLoginUser()
 * - getUserId()
 * - getUsername()
 *
 * 权限校验类（失败抛异常）：
 * - checkPermission()
 * - checkAnyPermission()
 * - checkRole()
 * - checkAnyRole()
 * - checkSelfOrAdmin()
 * - checkOwner()
 *
 * 权限判断类（返回 boolean）：
 * - hasPermission()
 * - hasRole()
 * - isAdmin()
 * - isSuperAdmin()
 * - isAuthenticated()
 * - isSelfOrAdmin()
 *
 * ==================== 线程安全 ====================
 *
 * 所有方法都是线程安全的，基于 ThreadLocal 实现
 * 每个请求线程独立存储用户信息
 */
@Slf4j
@Component
public class SecurityUtils {

    private static PermissionHandler permissionHandler;

    /**
     * Spring 注入 PermissionHandler
     * 在构造器中初始化静态变量，避免空指针
     */
    public SecurityUtils(PermissionHandler permissionHandler) {
        SecurityUtils.permissionHandler = permissionHandler;
    }

    // ==================== 用户信息获取 ====================

    /**
     * 获取当前登录用户（可能为 null）
     * <p>
     * 用于可选判断场景，不抛异常
     * </p>
     *
     * @return 当前登录用户，未登录时返回 null
     */
    public static LoginUserVO getLoginUser() {
        return SecurityContext.getCurrentUser();
    }

    /**
     * 获取当前登录用户（必须登录）
     * <p>
     * 推荐使用此方法，确保用户已登录
     * </p>
     *
     * @return 当前登录用户
     * @throws BusinessException NOT_LOGIN_ERROR 用户未登录时抛出
     */
    public static LoginUserVO requireLoginUser() {
        return SecurityContext.requireCurrentUser();
    }

    /**
     * 获取当前用户 ID（可能为 null）
     *
     * @return 当前用户 ID，未登录时返回 null
     */
    public static Long getUserId() {
        return SecurityContext.getCurrentUserId();
    }

    /**
     * 获取当前用户 ID（必须登录）
     * <p>
     * 推荐使用此方法
     * </p>
     *
     * @return 当前用户 ID
     * @throws BusinessException NOT_LOGIN_ERROR 用户未登录时抛出
     */
    public static Long requireUserId() {
        return SecurityContext.requireCurrentUserId();
    }

    /**
     * 获取当前用户名
     *
     * @return 用户名，未登录时返回 null
     */
    public static String getUsername() {
        return SecurityContext.getCurrentUsername();
    }

    // ==================== 权限校验（失败抛异常）====================

    /**
     * 校验用户是否拥有指定权限，无权限则抛异常
     * <p>
     * 用于强制要求权限的场景
     * 失败时抛出 FORBIDDEN 异常
     * </p>
     *
     * @param permissions 需要的权限（支持多个，AND 逻辑）
     * @throws BusinessException FORBIDDEN 无权限时抛出
     *
     * 示例：
     * SecurityUtils.checkPermission("user:add");
     * SecurityUtils.checkPermission("user:edit", "user:delete");
     */
    public static void checkPermission(String... permissions) {
        if (!permissionHandler.hasPermission(permissions, Logical.AND)) {
            Long userId = SecurityContext.getCurrentUserId();
            log.warn("Permission denied for user: {}, required permissions: {}", userId, permissions);
            throw new BusinessException(ErrorCode.FORBIDDEN, "权限不足，无法执行此操作");
        }
    }

    /**
     * 校验用户是否拥有任一权限，无权限则抛异常
     * <p>
     * OR 逻辑：只需拥有任一权限即可
     * </p>
     *
     * @param permissions 需要的权限（支持多个，OR 逻辑）
     * @throws BusinessException FORBIDDEN 无权限时抛出
     *
     * 示例：
     * SecurityUtils.checkAnyPermission("content:publish", "content:review");
     */
    public static void checkAnyPermission(String... permissions) {
        if (!permissionHandler.hasPermission(permissions, Logical.OR)) {
            Long userId = SecurityContext.getCurrentUserId();
            log.warn("Permission denied for user: {}, required any of: {}", userId, permissions);
            throw new BusinessException(ErrorCode.FORBIDDEN, "权限不足，无法执行此操作");
        }
    }

    /**
     * 校验用户是否拥有指定角色，无角色则抛异常
     * <p>
     * AND 逻辑：必须拥有所有指定角色
     * </p>
     *
     * @param roles 需要的角色（支持多个，AND 逻辑）
     * @throws BusinessException NO_AUTH_ERROR 角色不足时抛出
     *
     * 示例：
     * SecurityUtils.checkRole("admin");
     * SecurityUtils.checkRole("editor", "reviewer");  // 需要同时拥有两个角色
     */
    public static void checkRole(String... roles) {
        if (!permissionHandler.hasRole(roles, Logical.AND)) {
            Long userId = SecurityContext.getCurrentUserId();
            log.warn("Role denied for user: {}, required roles: {}", userId, roles);
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "角色权限不足，无法执行此操作");
        }
    }

    /**
     * 校验用户是否拥有任一角色，无角色则抛异常
     * <p>
     * OR 逻辑：只需拥有任一角色即可
     * </p>
     *
     * @param roles 需要的角色（支持多个，OR 逻辑）
     * @throws BusinessException NO_AUTH_ERROR 角色不足时抛出
     *
     * 示例：
     * SecurityUtils.checkAnyRole("admin", "super_admin");  // 拥有其一即可
     */
    public static void checkAnyRole(String... roles) {
        if (!permissionHandler.hasRole(roles, Logical.OR)) {
            Long userId = SecurityContext.getCurrentUserId();
            log.warn("Role denied for user: {}, required any of: {}", userId, roles);
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "角色权限不足，无法执行此操作");
        }
    }

    // ==================== 权限判断（返回 boolean）====================

    /**
     * 判断用户是否拥有指定权限
     * <p>
     * 不抛异常，返回 boolean，用于条件判断
     * </p>
     *
     * @param permission 权限码
     * @return true 拥有权限，false 没有权限
     *
     * 示例：
     * if (SecurityUtils.hasPermission("user:delete")) {
     *     // 显示删除按钮
     * }
     */
    public static boolean hasPermission(String permission) {
        return permissionHandler.hasPermission(new String[]{permission}, Logical.AND);
    }

    /**
     * 判断用户是否拥有任一权限
     *
     * @param permissions 权限码数组
     * @return true 拥有任一权限，false 全部没有
     *
     * 示例：
     * if (SecurityUtils.hasAnyPermission("content:edit", "content:review")) {
     *     // 显示编辑或审核按钮
     * }
     */
    public static boolean hasAnyPermission(String... permissions) {
        return permissionHandler.hasPermission(permissions, Logical.OR);
    }

    /**
     * 判断用户是否拥有指定角色
     *
     * @param role 角色
     * @return true 拥有该角色，false 没有
     *
     * 示例：
     * if (SecurityUtils.hasRole("editor")) {
     *     // 显示编辑功能
     * }
     */
    public static boolean hasRole(String role) {
        return permissionHandler.hasRole(new String[]{role}, Logical.AND);
    }

    /**
     * 判断用户是否拥有任一角色
     *
     * @param roles 角色数组
     * @return true 拥有任一角色，false 全部没有
     */
    public static boolean hasAnyRole(String... roles) {
        return permissionHandler.hasRole(roles, Logical.OR);
    }

    /**
     * 判断用户是否为管理员
     * <p>
     * 检查用户是否拥有 "admin" 角色
     * </p>
     *
     * @return true 是管理员，false 不是
     *
     * 示例：
     * if (SecurityUtils.isAdmin()) {
     *     // 显示管理员菜单
     * }
     */
    public static boolean isAdmin() {
        return hasRole("admin");
    }

    /**
     * 判断用户是否为超级管理员
     *
     * @return true 是超级管理员，false 不是
     */
    public static boolean isSuperAdmin() {
        return hasRole("super_admin");
    }

    /**
     * 判断用户是否已认证（已登录）
     *
     * @return true 已登录，false 未登录
     *
     * 示例：
     * if (SecurityUtils.isAuthenticated()) {
     *     // 用户已登录，显示个人资料
     * } else {
     *     // 用户未登录，显示登录按钮
     * }
     */
    public static boolean isAuthenticated() {
        return SecurityContext.isAuthenticated();
    }

    /**
     * 判断当前用户是否为指定用户或管理员
     * <p>
     * 用于数据级权限判断，常见于个人资料、订单等场景
     * </p>
     *
     * @param userId 要判断的用户 ID
     * @return true 是本人或管理员，false 否
     *
     * 示例：
     * if (SecurityUtils.isSelfOrAdmin(orderId)) {
     *     // 可以查看/修改此订单
     * }
     */
    public static boolean isSelfOrAdmin(Long userId) {
        if (userId == null) {
            return false;
        }
        Long currentUserId = SecurityContext.getCurrentUserId();
        return currentUserId != null && currentUserId.equals(userId) || isAdmin();
    }

    // ==================== 数据级权限校验（失败抛异常）====================

    /**
     * 校验用户是否为指定用户或管理员，否则抛异常
     * <p>
     * 用于保护个人隐私数据，防止用户查看/修改他人信息
     * 常见于：个人资料、账户设置、订单详情等
     * </p>
     *
     * @param userId 要操作的用户 ID
     * @throws BusinessException FORBIDDEN 无权限时抛出
     *
     * 示例（Controller）：
     * @GetMapping("/{userId}/profile")
     * public ResponseEntity<?> getProfile(@PathVariable Long userId) {
     *     SecurityUtils.checkSelfOrAdmin(userId);  // 权限校验
     *     return ResponseEntity.ok(userService.getProfile(userId));
     * }
     *
     * 示例（Service）：
     * public void updateProfile(Long userId, UpdateRequest request) {
     *     SecurityUtils.checkSelfOrAdmin(userId);  // 权限校验
     *     // 执行更新逻辑...
     * }
     */
    public static void checkSelfOrAdmin(Long userId) {
        if (!isSelfOrAdmin(userId)) {
            Long currentUserId = SecurityContext.getCurrentUserId();
            log.warn("User {} trying to access data of user {}", currentUserId, userId);
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问他人数据");
        }
    }

    /**
     * 校验用户是否为数据所有者，否则抛异常
     * <p>
     * 通用的所有权检查方法
     * 用于评论、文章、创建的任何内容等
     * </p>
     *
     * @param ownerId 数据所有者 ID
     * @throws BusinessException FORBIDDEN 无权限时抛出
     *
     * 示例：
     * public void deleteComment(Long commentId) {
     *     Comment comment = commentRepository.findById(commentId);
     *     SecurityUtils.checkOwner(comment.getUserId());  // 只有创建者能删除
     *     commentRepository.delete(comment);
     * }
     */
    public static void checkOwner(Long ownerId) {
        if (ownerId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "所有者ID不能为空");
        }
        Long currentUserId = SecurityContext.getCurrentUserId();
        if (currentUserId == null || !currentUserId.equals(ownerId)) {
            log.warn("User {} trying to access resource owned by {}", currentUserId, ownerId);
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作此资源");
        }
    }

    /**
     * 校验用户是否为指定用户、管理员或超级管理员
     *
     * @param userId 要检查的用户 ID
     * @throws BusinessException FORBIDDEN 无权限时抛出
     *
     * 示例：
     * public void resetPassword(Long userId) {
     *     SecurityUtils.checkSelfOrAnyAdmin(userId);
     * }
     */
    public static void checkSelfOrAnyAdmin(Long userId) {
        Long currentUserId = SecurityContext.getCurrentUserId();
        if (currentUserId == null || (!currentUserId.equals(userId) && !isAdmin() && !isSuperAdmin())) {
            log.warn("User {} trying to perform operation for user {}", currentUserId, userId);
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权执行此操作");
        }
    }

    /**
     * 强制要求用户已登录，否则抛异常
     * <p>
     * 用于需要身份验证的操作
     * </p>
     *
     * @throws BusinessException NOT_LOGIN_ERROR 未登录时抛出
     *
     * 示例：
     * public void likeArticle(Long articleId) {
     *     SecurityUtils.requireAuthenticated();
     *     // 执行点赞逻辑...
     * }
     */
    public static void requireAuthenticated() {
        if (!isAuthenticated()) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR, "请先登录");
        }
    }

    /**
     * 强制要求用户未登录，否则抛异常
     * <p>
     * 用于登录、注册等接口
     * </p>
     *
     * @throws BusinessException 已登录时抛出
     */
    public static void requireNotAuthenticated() {
        if (isAuthenticated()) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "请先退出当前账号");
        }
    }
}