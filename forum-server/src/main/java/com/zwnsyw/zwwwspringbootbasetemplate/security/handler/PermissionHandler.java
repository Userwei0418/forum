package com.zwnsyw.zwwwspringbootbasetemplate.security.handler;

import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.enums.Logical;
import com.zwnsyw.zwwwspringbootbasetemplate.security.context.SecurityContext;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PermissionCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;

import static com.zwnsyw.zwwwspringbootbasetemplate.constant.UserConstant.ADMIN_ROLE;
import static com.zwnsyw.zwwwspringbootbasetemplate.constant.UserConstant.SUPER_PERMISSION;

/**
 * 权限和角色校验处理器
 * <p>
 * ==================== 权限模型 ====================
 * <p>
 * 1. 超级权限：如果用户拥有 SUPER_PERMISSION，则拥有所有权限
 * 2. 管理员角色：如果用户角色包含 ADMIN_ROLE，则拥有所有权限
 * 3. 权限集合：检查用户的 permissions 集合
 * 4. 角色集合：检查用户的 roles 集合
 * <p>
 * ==================== 逻辑关系 ====================
 * <p>
 * AND 逻辑：必须拥有所有权限/角色
 * OR 逻辑：只需拥有任一权限/角色
 * <p>
 * ==================== 使用流程 ====================
 * <p>
 * 1. AuthorizationInterceptor 读取 @RequiresPermission/@RequiresRole 注解
 * 2. 调用 hasPermission/hasRole 方法进行校验
 * 3. 如果校验失败抛出 BusinessException
 */
@Slf4j
@Component
public class PermissionHandler {

    private PermissionCacheService permissionCacheService;

    @Autowired(required = false)
    public void setPermissionCacheService(PermissionCacheService permissionCacheService) {
        this.permissionCacheService = permissionCacheService;
    }

    /**
     * 校验用户是否拥有指定权限
     * <p>
     * 校验优先级（从高到低）：
     * 1. 如果用户拥有超级权限 (SUPER_PERMISSION)，直接返回 true
     * 2. 如果用户是管理员但没有配置权限，返回 true
     * 3. 检查用户的权限集合 (AND/OR 逻辑)
     * </p>
     *
     * @param permissions 需要的权限数组
     * @param logical     多权限之间的逻辑关系 (AND/OR)
     * @return true 拥有权限，false 没有权限
     */
    public boolean hasPermission(String[] permissions, Logical logical) {
        if (permissions == null || permissions.length == 0) {
            log.warn("Permission array is null or empty");
            return false;
        }

        LoginUserVO user = SecurityContext.getCurrentUser();
        if (user == null) {
            log.debug("User not authenticated, permission denied");
            return false;
        }

        // 优先使用 LoginUserVO 中的权限集合
        Set<String> userPermissions = user.getPermissions();

        // 如果 LoginUserVO 中没有权限，从缓存加载
        if ((userPermissions == null || userPermissions.isEmpty()) && permissionCacheService != null) {
            userPermissions = permissionCacheService.getPermissions(user.getId());
        }

        // 如果仍然没有权限配置
        if (userPermissions == null || userPermissions.isEmpty()) {
            // 管理员拥有所有权限
            boolean isAdmin = isAdmin(user);
            log.debug("User {} has no permission config, isAdmin: {}", user.getId(), isAdmin);
            return isAdmin;
        }

        // 超级权限检查
        if (userPermissions.contains(SUPER_PERMISSION)) {
            log.debug("User {} has super permission", user.getId());
            return true;
        }

        // 根据逻辑关系检查权限
        boolean hasPermission;
        if (logical == Logical.AND) {
            hasPermission = Arrays.stream(permissions).allMatch(userPermissions::contains);
        } else {
            hasPermission = Arrays.stream(permissions).anyMatch(userPermissions::contains);
        }

        if (!hasPermission) {
            log.warn("User {} missing permissions: {}, logical: {}",
                    user.getId(), Arrays.toString(permissions), logical);
        }

        return hasPermission;
    }

    /**
     * 校验用户是否拥有指定角色
     * <p>
     * 校验优先级（从高到低）：
     * 1. 如果用户是管理员，拥有所有角色
     * 2. 检查用户的角色集合
     * 3. 根据 AND/OR 逻辑判断是否拥有指定角色
     * </p>
     *
     * @param roles   需要的角色数组
     * @param logical 多角色之间的逻辑关系 (AND/OR)
     * @return true 拥有指定角色，false 没有指定角色
     */
    public boolean hasRole(String[] roles, Logical logical) {
        if (roles == null || roles.length == 0) {
            log.warn("Role array is null or empty");
            return false;
        }

        LoginUserVO user = SecurityContext.getCurrentUser();
        if (user == null) {
            log.debug("User not authenticated, role denied");
            return false;
        }

        // 管理员拥有所有角色权限
        if (isAdmin(user)) {
            log.debug("User {} is admin, has all roles", user.getId());
            return true;
        }

        // 优先使用 LoginUserVO 中的角色集合
        Set<String> userRoles = user.getRoles();

        // 如果 LoginUserVO 中没有角色，从缓存加载
        if ((userRoles == null || userRoles.isEmpty()) && permissionCacheService != null) {
            userRoles = permissionCacheService.getRoles(user.getId());
        }

        // 如果仍然没有角色
        if (userRoles == null || userRoles.isEmpty()) {
            log.debug("User {} has no role config", user.getId());
            return false;
        }

        // 根据逻辑关系检查角色
        boolean hasRole;
        if (logical == Logical.AND) {
            hasRole = Arrays.stream(roles).allMatch(userRoles::contains);
        } else {
            hasRole = Arrays.stream(roles).anyMatch(userRoles::contains);
        }

        if (!hasRole) {
            log.warn("User {} missing roles: {}, logical: {}",
                    user.getId(), Arrays.toString(roles), logical);
        }

        return hasRole;
    }

    /**
     * 判断用户是否为管理员
     * <p>
     * 检查用户角色集合中是否包含 ADMIN_ROLE
     * </p>
     *
     * @param user 登录用户信息
     * @return true 是管理员，false 不是管理员
     */
    private boolean isAdmin(LoginUserVO user) {
        if (user == null) {
            return false;
        }
        // 使用 LoginUserVO 提供的便捷方法
        return user.isAdmin();
    }

    /**
     * 检查单个权限
     *
     * @param permission 权限标识
     * @return true 拥有权限，false 没有权限
     */
    public boolean checkPermission(String permission) {
        return hasPermission(new String[]{permission}, Logical.AND);
    }

    /**
     * 检查单个角色
     *
     * @param role 角色标识
     * @return true 拥有角色，false 没有角色
     */
    public boolean checkRole(String role) {
        return hasRole(new String[]{role}, Logical.AND);
    }
}