package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.zwnsyw.zwwwspringbootbasetemplate.mapper.PermissionMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.RoleMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserRoleMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserRole;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.context.SecurityContext;
import com.zwnsyw.zwwwspringbootbasetemplate.security.enums.Logical;
import com.zwnsyw.zwwwspringbootbasetemplate.security.handler.PermissionHandler;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PermissionCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;


import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.zwnsyw.zwwwspringbootbasetemplate.constant.UserConstant.SUPER_PERMISSION;

/**
 * 权限缓存服务实现
 * <p>
 * 缓存策略：
 * - 用户权限缓存 Key: user:permissions:{userId}
 * - 用户角色缓存 Key: user:roles:{userId}
 * - 缓存时间：默认 30 分钟（可在配置中调整）
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionCacheServiceImpl implements PermissionCacheService {

    private final PermissionMapper permissionMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final ObjectProvider<PermissionHandler> permissionHandlerProvider;

    @Override
    @Cacheable(value = "user:permissions", key = "#userId",
            unless = "#result == null || #result.isEmpty()")
    public Set<String> getPermissions(Long userId) {
        log.debug("Loading permissions from database for user: {}", userId);

        Set<String> permissions = permissionMapper.selectPermissionCodesByUserId(userId);

        // 如果是管理员，添加超级权限
        Set<String> roles = getRoles(userId);
        if (roles.contains("admin")) {
            permissions = new HashSet<>(permissions);
            permissions.add(SUPER_PERMISSION);
        }

        log.debug("Loaded {} permissions for user: {}", permissions.size(), userId);
        return permissions;
    }

    @Override
    @Cacheable(value = "user:roles", key = "#userId",
            unless = "#result == null || #result.isEmpty()")
    public Set<String> getRoles(Long userId) {
        log.debug("Loading roles from database for user: {}", userId);
        Set<String> roles = roleMapper.selectRoleCodesByUserId(userId);
        log.debug("Loaded {} roles for user: {}", roles.size(), userId);
        return roles;
    }

    @Override
    @CacheEvict(value = {"user:permissions", "user:roles"}, key = "#userId")
    public void clearUserCache(Long userId) {
        log.info("Cleared permission cache for user: {}", userId);
    }

    @Override
    public void clearRoleCache(Long roleId) {
        // 查询该角色关联的所有用户
        List<UserRole> userRoles = userRoleMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserRole>()
                        .eq(UserRole::getRoleId, roleId)
        );

        // 清除这些用户的缓存
        Set<Long> userIds = userRoles.stream()
                .map(UserRole::getUserId)
                .collect(Collectors.toSet());

        for (Long userId : userIds) {
            clearUserCache(userId);
        }

        log.info("Cleared permission cache for {} users related to role: {}", userIds.size(), roleId);
    }

    @Override
    @CacheEvict(value = {"user:permissions", "user:roles"}, allEntries = true)
    public void clearAllCache() {
        log.info("Cleared all permission caches");
    }


    /**
     * 带权限刷新的权限检查
     *
     * 使用场景：
     * 1. 权限变更后需要立即生效
     * 2. 用户在 Session 中权限已过期（超过 30 分钟未更新）
     * 3. 需要检查最新的权限配置
     *
     * @param permissions 需要的权限码数组
     * @param logical AND/OR 逻辑
     * @param forceRefresh 是否强制从数据库刷新权限
     * @return true 用户拥有权限，false 没有权限
     *
     * 使用示例：
     * // 强制刷新权限并检查
     * hasPermissionWithRefresh(new String[]{"user:add"}, Logical.AND, true);
     *
     * // 正常检查，如果权限超过 30 分钟未更新则自动刷新
     * hasPermissionWithRefresh(new String[]{"user:add"}, Logical.AND, false);
     */
    public boolean hasPermissionWithRefresh(String[] permissions, Logical logical,
                                            boolean forceRefresh) {
        LoginUserVO user = SecurityContext.getCurrentUser();
        if (user == null) {
            log.debug("User not authenticated");
            return false;
        }

        Set<String> userPermissions = user.getPermissions();

        // 强制刷新或权限缓存已过期
        if (forceRefresh || isPermissionCacheExpired(user)) {
            log.debug("Refreshing permissions for user: {}, forceRefresh: {}",
                    user.getId(), forceRefresh);

            // 从数据库重新加载权限
            userPermissions = getPermissions(user.getId());
            user.setPermissions(userPermissions);
            user.setPermissionsCacheTime(System.currentTimeMillis());

            log.debug("Permissions refreshed for user: {}, count: {}",
                    user.getId(), userPermissions.size());
        }

        // ✅ 获取 PermissionHandler 实例并进行权限检查
        // 通过 ObjectProvider 的 getIfAvailable() 延迟获取，避免循环依赖
        PermissionHandler handler = permissionHandlerProvider.getIfAvailable();
        if (handler == null) {
            log.warn("PermissionHandler not available");
            return false;
        }

        return handler.hasPermission(permissions, logical);
    }


    /**
     * 检查权限缓存是否已过期
     *
     * 权限缓存过期时间：30 分钟
     * 如果用户在 Session 中的权限超过 30 分钟未更新，认为缓存过期
     *
     * @param user 当前用户信息
     * @return true 缓存已过期，需要刷新；false 缓存仍然有效
     */
    private boolean isPermissionCacheExpired(LoginUserVO user) {
        if (user == null) {
            return true;
        }

        long cacheTime = user.getPermissionsCacheTime();
        if (cacheTime == 0) {
            // 首次检查，缓存时间为 0，认为已过期
            return true;
        }

        long currentTime = System.currentTimeMillis();
        long cacheDuration = currentTime - cacheTime;

        // 30 分钟 = 30 * 60 * 1000 毫秒
        long expireThreshold = 30 * 60 * 1000L;

        boolean expired = cacheDuration > expireThreshold;
        if (expired) {
            log.debug("Permission cache expired for user: {}, duration: {} ms",
                    user.getId(), cacheDuration);
        }

        return expired;
    }

    /**
     * 刷新当前登录用户的权限
     *
     * 使用场景：
     * 1. 用户权限变更后，刷新当前用户的权限缓存
     * 2. 需要立即生效新权限
     *
     * @return true 刷新成功，false 当前没有登录用户
     *
     * 使用示例：
     * permissionCacheService.refreshCurrentUserPermissions();
     */
    public boolean refreshCurrentUserPermissions() {
        LoginUserVO user = SecurityContext.getCurrentUser();
        if (user == null) {
            log.debug("No current user to refresh permissions");
            return false;
        }

        return refreshUserPermissions(user.getId());
    }

    /**
     * 刷新指定用户的权限
     *
     * @param userId 用户 ID
     * @return true 刷新成功
     */
    public boolean refreshUserPermissions(Long userId) {
        if (userId == null) {
            return false;
        }

        log.info("Refreshing permissions for user: {}", userId);

        // 清除缓存，强制从数据库重新加载
        clearUserCache(userId);

        // 如果用户在线，更新其 SecurityContext 中的权限
        LoginUserVO currentUser = SecurityContext.getCurrentUser();
        if (currentUser != null && currentUser.getId().equals(userId)) {
            Set<String> newPermissions = getPermissions(userId);
            currentUser.setPermissions(newPermissions);
            currentUser.setPermissionsCacheTime(System.currentTimeMillis());
            log.info("Updated SecurityContext permissions for user: {}", userId);
        }

        return true;
    }

    /**
     * 批量刷新用户权限
     *
     * 使用场景：
     * 1. 权限配置全局变更
     * 2. 某个角色的权限变更
     *
     * @param userIds 用户 ID 列表
     */
    public void batchRefreshUserPermissions(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }

        log.info("Batch refreshing permissions for {} users", userIds.size());

        for (Long userId : userIds) {
            refreshUserPermissions(userId);
        }
    }

    /**
     * 📋 使用说明
     * 1. 审计日志（auditLog）- 4 个使用场景
     * 场景调用方式说明访问被拒绝auditLog(request, null, "ACCESS_DENIED", "NOT_LOGIN")未登录权限检查失败auditLog(request, user, "PERMISSION_CHECK_FAILED", "Required: user:add")权限不足角色检查失败auditLog(request, user, "ROLE_CHECK_FAILED", "Required: admin")角色不足访问成功auditLog(request, user, "ACCESS_GRANTED", "SUCCESS")通过验证
     * 输出日志示例：
     * AUDIT: userId=1001, account=admin, method=POST, uri=/api/user/add, action=ACCESS_GRANTED, result=SUCCESS
     * AUDIT: userId=1002, account=user, method=DELETE, uri=/api/user/delete, action=PERMISSION_CHECK_FAILED, result=Required: user:delete
     * AUDIT: userId=ANONYMOUS, account=ANONYMOUS, method=GET, uri=/api/login, action=ACCESS_DENIED, result=NOT_LOGIN
     *
     * 2. 权限强制刷新（hasPermissionWithRefresh）- 4 个方法
     * 方法 1：权限检查 + 自动刷新
     * // 正常权限检查，30 分钟自动刷新一次
     * boolean hasPermission = permissionCacheService.hasPermissionWithRefresh(
     *     new String[]{"user:add"},
     *     Logical.AND,
     *     false  // 不强制刷新
     * );
     * 方法 2：权限检查 + 强制刷新
     * // 权限变更后立即生效
     * boolean hasPermission = permissionCacheService.hasPermissionWithRefresh(
     *     new String[]{"user:add"},
     *     Logical.AND,
     *     true  // 强制从数据库重新加载
     * );
     * 方法 3：刷新当前用户权限
     * // 在权限变更后调用，自动更新当前用户的 SecurityContext
     * permissionCacheService.refreshCurrentUserPermissions();
     * 方法 4：刷新指定用户权限
     * // 刷新某个用户的权限（如果该用户在线会立即生效）
     * permissionCacheService.refreshUserPermissions(userId);
     *
     * // 批量刷新多个用户的权限
     * permissionCacheService.batchRefreshUserPermissions(Arrays.asList(userId1, userId2));
     * ```
     *
     * ---
     *
     * ## 🔄 **权限缓存刷新流程**
     * ```
     * 权限变更
     *     ↓
     * 调用 refreshUserPermissions(userId) 或 clearUserCache(userId)
     *     ↓
     * 清除 Redis 缓存
     *     ↓
     * 如果用户在线：
     *   ├─ 更新 SecurityContext 中的权限
     *   └─ 更新 permissionsCacheTime 时间戳
     *     ↓
     * 下次权限检查立即生效
     * ```
     *
     * ---
     *
     * ## ⏱️ **权限缓存策略**
     * ```
     * 缓存有效期：30 分钟
     *
     * 场景 1：频繁访问
     * ├─ 0-30 分钟：使用缓存中的权限
     * └─ 30+ 分钟：自动从数据库刷新权限
     *
     * 场景 2：权限变更后需要立即生效
     * ├─ 调用 refreshUserPermissions(userId)
     * ├─ 清除 Redis 缓存
     * └─ 更新 SecurityContext 权限
     *
     * 场景 3：角色变更影响多个用户
     * ├─ clearRoleCache(roleId)
     * ├─ 自动清除所有相关用户的权限缓存
     * └─ 下次访问时从数据库重新加载
     *
     *
     *案例 1：用户权限变更（如添加新权限）
     * // 1. 在管理员操作中更新权限后调用
     * permissionCacheService.refreshUserPermissions(targetUserId);
     *
     * // 2. 日志输出
     * // Refreshing permissions for user: 1001
     * // Updated SecurityContext permissions for user: 1001
     *
     *
     * 案例 2：角色权限变更（如修改 admin 角色权限）
     * // 1. 修改角色权限后调用
     * permissionCacheService.clearRoleCache(roleId);
     * // 2. 所有拥有 admin 角色的用户在下次请求时自动刷新权限
     *
     *
     * 案例 3：敏感操作需要最新权限
     * // 在删除操作前，强制刷新权限检查
     * @RequiresPermission("user:delete")
     * @DeleteMapping("/{id}")
     * public void deleteUser(@PathVariable Long id) {
     *     // 强制从数据库检查权限（防止权限过期）
     *     boolean hasPermission = permissionCacheService.hasPermissionWithRefresh(
     *         new String[]{"user:delete"},
     *         Logical.AND,
     *         true  // 强制刷新
     *     );
     *
     *     if (!hasPermission) {
     *         throw new BusinessException(ErrorCode.FORBIDDEN);
     *     }
     *
     *     // 执行删除...
     * }
     */

}