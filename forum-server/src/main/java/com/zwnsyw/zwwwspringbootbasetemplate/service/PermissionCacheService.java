package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.zwnsyw.zwwwspringbootbasetemplate.security.enums.Logical;

import java.util.List;
import java.util.Set;

/**
 * 权限缓存服务接口
 * <p>
 * 负责用户权限和角色的缓存管理，提高权限校验性能
 * </p>
 *
 * ==================== 核心功能 ====================
 *
 * 1. 权限缓存管理
 *    - getPermissions()     获取用户权限（带缓存）
 *    - getRoles()           获取用户角色（带缓存）
 *    - clearUserCache()     清除单个用户缓存
 *    - clearRoleCache()     清除角色相关的所有用户缓存
 *    - clearAllCache()      清除全部缓存
 *
 * 2. 权限缓存刷新（✨ 新增）
 *    - hasPermissionWithRefresh()        权限检查 + 智能刷新
 *    - refreshCurrentUserPermissions()   刷新当前用户权限
 *    - refreshUserPermissions()          刷新指定用户权限
 *    - batchRefreshUserPermissions()     批量刷新用户权限
 *
 * ==================== 缓存策略 ====================
 *
 * 缓存过期时间：30 分钟
 *
 * 缓存命中情况：
 * - 0-30 分钟：使用 Redis 缓存中的权限
 * - 30+ 分钟：自动从数据库刷新权限
 *
 * 缓存清理情况：
 * - 权限变更后：调用 refreshUserPermissions() 立即清理
 * - 角色变更后：调用 clearRoleCache() 清理所有相关用户
 * - 系统初始化：调用 clearAllCache() 全量清理
 *
 * ==================== 实现方案 ====================
 *
 * 使用 Spring Cache 注解：
 * - @Cacheable：首次查询时缓存结果
 * - @CacheEvict：删除缓存
 *
 * 缓存存储：Redis（生产环境）或 ConcurrentHashMap（开发环境）
 */
public interface PermissionCacheService {

    // ==================== 基础权限/角色查询（带缓存） ====================

    /**
     * 获取用户的权限编码集合（带缓存）
     *
     * 缓存策略：
     * - 首次查询：从数据库加载，缓存到 Redis
     * - 后续查询：直接从 Redis 返回
     * - 缓存过期：30 分钟后自动过期
     *
     * @param userId 用户ID
     * @return 权限编码集合（如 {"system:user:add", "system:user:edit"}）
     *
     * 使用示例：
     * Set<String> permissions = permissionCacheService.getPermissions(1001);
     */
    Set<String> getPermissions(Long userId);

    /**
     * 获取用户的角色编码集合（带缓存）
     *
     * 缓存策略同 getPermissions()
     *
     * @param userId 用户ID
     * @return 角色编码集合（如 {"admin", "user"}）
     *
     * 使用示例：
     * Set<String> roles = permissionCacheService.getRoles(1001);
     */
    Set<String> getRoles(Long userId);

    // ==================== 缓存清理 ====================

    /**
     * 清除单个用户的权限缓存
     *
     * 使用场景：
     * - 用户权限变更后
     * - 用户角色变更后
     * - 需要强制刷新权限时
     *
     * @param userId 用户ID
     *
     * 使用示例：
     * permissionCacheService.clearUserCache(1001);
     * // 下次查询该用户权限时会从数据库重新加载
     */
    void clearUserCache(Long userId);

    /**
     * 清除角色相关的所有用户权限缓存
     *
     * 使用场景：
     * - 修改某个角色的权限后
     * - 所有拥有该角色的用户权限缓存需要全部清理
     *
     * 处理流程：
     * 1. 查询该角色关联的所有用户
     * 2. 为每个用户调用 clearUserCache()
     * 3. 下次查询时自动从数据库重新加载
     *
     * @param roleId 角色ID
     *
     * 使用示例：
     * // 修改 admin 角色权限后调用
     * permissionCacheService.clearRoleCache(1);
     * // 所有 admin 用户的权限缓存都被清理
     */
    void clearRoleCache(Long roleId);

    /**
     * 清除所有权限和角色缓存
     *
     * 使用场景：
     * - 系统权限体系大改版
     * - 权限配置全量重加载
     * - 系统初始化
     *
     * ⚠️ 谨慎使用，会影响所有用户的权限查询性能
     *
     * 使用示例：
     * permissionCacheService.clearAllCache();
     */
    void clearAllCache();

    // ==================== 权限缓存刷新（✨ 新增方法） ====================

    /**
     * 带权限刷新的权限检查
     *
     * 核心功能：
     * 1. 检查权限缓存是否过期（30 分钟）
     * 2. 如果过期或强制刷新，从数据库重新加载权限
     * 3. 使用 PermissionHandler 进行权限验证
     * 4. 返回权限检查结果
     *
     * 使用场景：
     * - 权限变更后需要立即生效
     * - 用户在 Session 中权限已过期（超过 30 分钟）
     * - 需要检查最新的权限配置
     * - 敏感操作需要最新权限验证
     *
     * @param permissions 需要的权限码数组（如 {"system:user:add"}）
     * @param logical AND/OR 逻辑关系
     *                AND：必须拥有所有权限
     *                OR：只需拥有任一权限
     * @param forceRefresh 是否强制从数据库刷新权限
     *                     true：忽略缓存，直接从数据库加载
     *                     false：缓存有效时使用缓存，过期才刷新
     * @return true 用户拥有权限，false 没有权限
     *
     * 使用示例：
     *
     * // 示例 1：正常检查，缓存过期时自动刷新
     * boolean hasPermission = permissionCacheService.hasPermissionWithRefresh(
     *     new String[]{"system:user:add"},
     *     Logical.AND,
     *     false
     * );
     *
     * // 示例 2：强制从数据库刷新权限后检查
     * boolean hasPermission = permissionCacheService.hasPermissionWithRefresh(
     *     new String[]{"system:user:add"},
     *     Logical.AND,
     *     true
     * );
     *
     * // 示例 3：检查任一权限
     * boolean hasPermission = permissionCacheService.hasPermissionWithRefresh(
     *     new String[]{"content:publish", "content:review"},
     *     Logical.OR,
     *     false
     * );
     */
    boolean hasPermissionWithRefresh(String[] permissions, Logical logical, boolean forceRefresh);

    /**
     * 刷新当前登录用户的权限
     *
     * 作用：
     * 1. 从 SecurityContext 获取当前用户
     * 2. 清除其权限缓存
     * 3. 从数据库重新加载权限
     * 4. 更新 SecurityContext 中的权限
     *
     * 使用场景：
     * - 用户权限变更后，需要立即生效
     * - Controller 中接收权限变更请求后调用
     * - 需要推送最新权限给当前用户
     *
     * @return true 刷新成功，false 当前没有登录用户
     *
     * 使用示例：
     * // 在权限管理接口中调用
     * @PostMapping("/users/{userId}/permissions")
     * public void updateUserPermissions(@PathVariable Long userId) {
     *     // 更新数据库...
     *
     *     // 如果是当前用户，立即刷新
     *     permissionCacheService.refreshCurrentUserPermissions();
     * }
     */
    boolean refreshCurrentUserPermissions();

    /**
     * 刷新指定用户的权限
     *
     * 作用：
     * 1. 清除用户权限缓存
     * 2. 从数据库重新加载权限
     * 3. 如果用户在线，更新其 SecurityContext 权限
     *
     * 使用场景：
     * - 管理员修改了某个用户的权限
     * - 需要推送最新权限给该用户
     * - 角色变更导致权限变更时调用
     *
     * @param userId 用户ID
     * @return true 刷新成功
     *
     * 使用示例：
     * // 管理员修改用户权限后调用
     * permissionCacheService.refreshUserPermissions(1001);
     * // 如果用户 1001 在线，其权限立即生效
     */
    boolean refreshUserPermissions(Long userId);

    /**
     * 批量刷新多个用户的权限
     *
     * 作用：
     * 为每个用户调用 refreshUserPermissions()
     *
     * 使用场景：
     * - 修改某个角色的权限，影响多个用户
     * - 权限配置变更，需要批量刷新
     * - 系统数据迁移后需要全量刷新
     *
     * @param userIds 用户ID列表
     *
     * 使用示例：
     * // 修改 admin 角色权限后，刷新所有 admin 用户
     * List<Long> adminUserIds = userService.getUserIdsByRole("admin");
     * permissionCacheService.batchRefreshUserPermissions(adminUserIds);
     */
    void batchRefreshUserPermissions(List<Long> userIds);
}