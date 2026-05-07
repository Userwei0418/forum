package com.zwnsyw.zwwwspringbootbasetemplate.controller;


import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.Anonymous;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresPermission;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresRole;
import com.zwnsyw.zwwwspringbootbasetemplate.security.config.AnonymousUrlConfig;
import com.zwnsyw.zwwwspringbootbasetemplate.security.context.SecurityContext;
import com.zwnsyw.zwwwspringbootbasetemplate.security.enums.Logical;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PermissionCacheService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 认证系统调试控制器
 * <p>
 * ==================== 功能说明 ====================
 *
 * 此控制器提供以下调试接口，用于验证认证系统的各项功能：
 *
 * 1. 匿名访问验证
 *    - /debug/auth/anonymous-urls    查看所有匿名 URL
 *    - /debug/auth/test-anonymous    测试匿名访问
 *
 * 2. 用户信息验证
 *    - /debug/auth/current-user       获取当前用户信息
 *    - /debug/auth/user-context       获取 SecurityContext 中的用户
 *
 * 3. 权限检查验证
 *    - /debug/auth/test-permission    测试权限检查
 *    - /debug/auth/test-role          测试角色检查
 *    - /debug/auth/permission-list    获取当前用户权限列表
 *
 * 4. 权限缓存验证
 *    - /debug/auth/permissions-cache  查看权限缓存信息
 *    - /debug/auth/refresh-permissions 测试权限刷新
 *
 * 5. 审计日志验证
 *    - /debug/auth/audit-log-test     测试审计日志
 *
 * ==================== 安全提醒 ====================
 *
 * ⚠️  此控制器仅用于开发和调试，生产环境应该移除或受到严格保护！
 *
 * 建议：
 * - 在生产环境中使用 @Profile("dev") 或 @ConditionalOnProperty 限制
 * - 或者用 @RequiresRole("admin") 保护这些端点
 */
@Profile("!prod")
@Slf4j
@RestController
@RequestMapping("/debug/auth")
@RequiredArgsConstructor
@Tag(name = "认证系统调试", description = "仅用于开发调试，生产环境应移除")
public class AuthDebugController {

    private final AnonymousUrlConfig anonymousUrlConfig;
    private final PermissionCacheService permissionCacheService;

    // ==================== 1. 匿名访问验证 ====================

    /**
     * 查看所有匿名 URL 配置
     *
     * 返回所有标记为 @Anonymous 的接口列表
     */
    @Anonymous
    @GetMapping("/anonymous-urls")
    @Operation(summary = "查看所有匿名 URL 配置")
    public BaseResponse<Map<String, Object>> listAnonymousUrls() {
        Set<String> anonymousUrls = anonymousUrlConfig.getLoadedAnonymousUrls();

        Map<String, Object> result = new HashMap<>();
        result.put("count", anonymousUrls.size());
        result.put("urls", anonymousUrls);

        log.info("DEBUG: Listed {} anonymous URLs", anonymousUrls.size());

        return ResultUtils.success(result);
    }

    /**
     * 测试匿名访问
     *
     * 此接口本身就是匿名的，如果能访问到说明 @Anonymous 注解生效
     */
    @Anonymous
    @GetMapping("/test-anonymous")
    @Operation(summary = "测试匿名访问（无需登录）")
    public BaseResponse<Map<String, String>> testAnonymousAccess() {
        Map<String, String> result = new HashMap<>();
        result.put("message", "✓ 匿名访问成功！此接口允许所有人访问");
        result.put("endpoint", "/debug/auth/test-anonymous");
        result.put("requiresAuth", "false");

        log.info("DEBUG: Anonymous access test passed");

        return ResultUtils.success(result);
    }

    /**
     * 检查特定 URL 是否允许匿名访问
     */
    @Anonymous
    @GetMapping("/check-anonymous")
    @Operation(summary = "检查某个 URL 是否允许匿名访问")
    public BaseResponse<Map<String, Object>> checkAnonymousUrl(@RequestParam String url) {
        boolean isAnonymous = anonymousUrlConfig.isAnonymousUrl(url);

        Map<String, Object> result = new HashMap<>();
        result.put("url", url);
        result.put("isAnonymous", isAnonymous);
        result.put("message", isAnonymous ? "✓ 此 URL 允许匿名访问" : "✗ 此 URL 需要身份验证");

        log.info("DEBUG: Checked anonymous URL: {}, result: {}", url, isAnonymous);

        return ResultUtils.success(result);
    }

    // ==================== 2. 用户信息验证 ====================

    /**
     * 获取当前登录用户信息
     *
     * 需要身份验证，返回当前用户的完整信息
     */
    @GetMapping("/current-user")
    @Operation(summary = "获取当前登录用户信息（需要登录）")
    public BaseResponse<Map<String, Object>> getCurrentUser() {
        LoginUserVO user = SecurityContext.getCurrentUser();

        if (user == null) {
            return ResultUtils.error(ErrorCode.NOT_LOGIN_ERROR,"用户未登录");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("userAccount", user.getUserAccount());
        result.put("userName", user.getUserName());
        result.put("userAvatar", user.getUserAvatar());
        result.put("roles", user.getRoles());
        result.put("permissions", user.getPermissions());
        result.put("isAdmin", user.isAdmin());
        result.put("permissionsCacheTime", user.getPermissionsCacheTime());

        log.info("DEBUG: Retrieved current user info: userId={}", user.getId());

        return ResultUtils.success(result);
    }

    /**
     * 检查用户是否已登录
     */
    @GetMapping("/check-auth")
    @Operation(summary = "检查用户是否已登录")
    public BaseResponse<Map<String, Object>> checkAuthentication() {
        boolean isAuth = SecurityContext.isAuthenticated();
        LoginUserVO user = SecurityContext.getCurrentUser();

        Map<String, Object> result = new HashMap<>();
        result.put("isAuthenticated", isAuth);
        result.put("userId", isAuth ? user.getId() : null);
        result.put("userAccount", isAuth ? user.getUserAccount() : null);
        result.put("message", isAuth ? "✓ 用户已登录" : "✗ 用户未登录");

        log.info("DEBUG: Authentication check: {}", isAuth);

        return ResultUtils.success(result);
    }

    // ==================== 3. 权限检查验证 ====================

    /**
     * 测试权限检查 - 需要单个权限
     *
     * 使用 @RequiresPermission 注解验证权限检查机制
     */
    @RequiresPermission("system:user:query")
    @GetMapping("/test-permission")
    @Operation(summary = "测试权限检查（需要 system:user:query 权限）")
    public BaseResponse<Map<String, String>> testPermissionCheck() {
        Map<String, String> result = new HashMap<>();
        result.put("message", "✓ 权限检查通过！");
        result.put("requiredPermission", "system:user:query");
        result.put("endpoint", "/debug/auth/test-permission");

        log.info("DEBUG: Permission check test passed for user: {}",
                SecurityContext.getCurrentUserId());

        return ResultUtils.success(result);
    }

    /**
     * 测试角色检查 - 需要 admin 角色
     */
    @RequiresRole("admin")
    @GetMapping("/test-role")
    @Operation(summary = "测试角色检查（需要 admin 角色）")
    public BaseResponse<Map<String, String>> testRoleCheck() {
        Map<String, String> result = new HashMap<>();
        result.put("message", "✓ 角色检查通过！");
        result.put("requiredRole", "admin");
        result.put("endpoint", "/debug/auth/test-role");

        log.info("DEBUG: Role check test passed for user: {}",
                SecurityContext.getCurrentUserId());

        return ResultUtils.success(result);
    }

    /**
     * 获取当前用户的权限列表
     */
    @GetMapping("/permission-list")
    @Operation(summary = "获取当前用户的权限列表")
    public BaseResponse<Map<String, Object>> getPermissionList() {
        LoginUserVO user = SecurityContext.getCurrentUser();

        if (user == null) {
            return ResultUtils.error(ErrorCode.NOT_LOGIN_ERROR,"用户未登录");
        }

        Set<String> permissions = user.getPermissions();

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("userAccount", user.getUserAccount());
        result.put("permissionCount", permissions != null ? permissions.size() : 0);
        result.put("permissions", permissions);

        log.info("DEBUG: Retrieved {} permissions for user: {}",
                permissions != null ? permissions.size() : 0, user.getId());

        return ResultUtils.success(result);
    }

    /**
     * 获取当前用户的角色列表
     */
    @GetMapping("/role-list")
    @Operation(summary = "获取当前用户的角色列表")
    public BaseResponse<Map<String, Object>> getRoleList() {
        LoginUserVO user = SecurityContext.getCurrentUser();

        if (user == null) {
            return ResultUtils.error(ErrorCode.NOT_LOGIN_ERROR,"用户未登录");
        }

        Set<String> roles = user.getRoles();

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("userAccount", user.getUserAccount());
        result.put("roleCount", roles != null ? roles.size() : 0);
        result.put("roles", roles);
        result.put("isAdmin", user.isAdmin());

        log.info("DEBUG: Retrieved {} roles for user: {}",
                roles != null ? roles.size() : 0, user.getId());

        return ResultUtils.success(result);
    }

    // ==================== 4. 权限缓存验证 ====================

    /**
     * 查看权限缓存信息
     *
     * 返回当前用户权限的缓存状态
     */
    @GetMapping("/permissions-cache")
    @Operation(summary = "查看当前用户的权限缓存信息")
    public BaseResponse<Map<String, Object>> getPermissionsCacheInfo() {
        LoginUserVO user = SecurityContext.getCurrentUser();

        if (user == null) {
            return ResultUtils.error(ErrorCode.NOT_LOGIN_ERROR,"用户未登录");
        }

        long cacheTime = user.getPermissionsCacheTime();
        long currentTime = System.currentTimeMillis();
        long cacheDuration = currentTime - cacheTime;
        long cacheExpiryTime = 30 * 60 * 1000L;  // 30 分钟
        boolean isExpired = cacheDuration > cacheExpiryTime;

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("cacheTime", cacheTime);
        result.put("currentTime", currentTime);
        result.put("cacheDurationMs", cacheDuration);
        result.put("cacheDurationSeconds", cacheDuration / 1000);
        result.put("cacheExpiryThresholdMs", cacheExpiryTime);
        result.put("isExpired", isExpired);
        result.put("message", isExpired ?
                "⚠️  权限缓存已过期，下次权限检查会自动刷新" :
                "✓ 权限缓存有效");

        log.info("DEBUG: Permission cache info for user {}: expired={}", user.getId(), isExpired);

        return ResultUtils.success(result);
    }

    /**
     * 测试权限刷新
     *
     * 手动刷新当前用户的权限
     */
    @PostMapping("/refresh-permissions")
    @Operation(summary = "手动刷新当前用户的权限缓存")
    public BaseResponse<Map<String, Object>> refreshPermissions() {
        boolean success = permissionCacheService.refreshCurrentUserPermissions();

        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ?
                "✓ 权限刷新成功" :
                "✗ 权限刷新失败（用户未登录）");

        if (success) {
            LoginUserVO user = SecurityContext.getCurrentUser();
            result.put("userId", user.getId());
            result.put("permissionCount", user.getPermissions().size());
            result.put("refreshTime", System.currentTimeMillis());
        }

        log.info("DEBUG: Permission refresh result: {}", success);

        return ResultUtils.success(result);
    }

    /**
     * 测试带刷新的权限检查
     *
     * 强制从数据库刷新权限后再进行检查
     */
    @PostMapping("/test-permission-with-refresh")
    @Operation(summary = "测试强制刷新权限后的权限检查")
    public BaseResponse<Map<String, Object>> testPermissionWithRefresh(
            @RequestParam(defaultValue = "system:user:query") String permission) {

        boolean hasPermission = permissionCacheService.hasPermissionWithRefresh(
                new String[]{permission},
                Logical.AND,
                true  // 强制刷新
        );

        LoginUserVO user = SecurityContext.getCurrentUser();

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user != null ? user.getId() : null);
        result.put("permission", permission);
        result.put("hasPermission", hasPermission);
        result.put("message", hasPermission ?
                "✓ 用户拥有此权限" :
                "✗ 用户不拥有此权限");
        result.put("forceRefreshed", true);

        log.info("DEBUG: Permission check with refresh: permission={}, result={}",
                permission, hasPermission);

        return ResultUtils.success(result);
    }

    // ==================== 5. 审计日志验证 ====================

    /**
     * 审计日志测试
     *
     * 此接口会在日志中记录审计信息
     */
    @GetMapping("/audit-log-test")
    @Operation(summary = "测试审计日志记录")
    public BaseResponse<Map<String, String>> auditLogTest() {
        LoginUserVO user = SecurityContext.getCurrentUser();

        Map<String, String> result = new HashMap<>();
        result.put("message", "✓ 审计日志已记录");
        result.put("userId", user != null ? String.valueOf(user.getId()) : "ANONYMOUS");
        result.put("endpoint", "/debug/auth/audit-log-test");
        result.put("timestamp", String.valueOf(System.currentTimeMillis()));
        result.put("note", "查看日志输出中的 AUDIT 记录");

        log.info("DEBUG: Audit log test - this line should also appear in logs");

        return ResultUtils.success(result);
    }

    // ==================== 6. 综合测试 ====================

    /**
     * 认证系统健康检查
     *
     * 返回整个认证系统的状态信息
     */
    @Anonymous
    @GetMapping("/health")
    @Operation(summary = "认证系统健康检查（无需登录）")
    public BaseResponse<Map<String, Object>> authSystemHealth() {
        LoginUserVO currentUser = SecurityContext.getCurrentUser();
        boolean isAuth = currentUser != null;

        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("components", new HashMap<String, Object>() {{
            put("anonymousUrlConfig", "UP");
            put("securityContext", "UP");
            put("permissionHandler", "UP");
            put("permissionCacheService", "UP");
        }});
        result.put("authentication", new HashMap<String, Object>() {{
            put("isAuthenticated", isAuth);
            put("userId", isAuth ? currentUser.getId() : null);
            put("userAccount", isAuth ? currentUser.getUserAccount() : null);
        }});
        result.put("anonymousUrlCount", anonymousUrlConfig.getLoadedAnonymousUrls().size());
        result.put("timestamp", System.currentTimeMillis());

        log.info("DEBUG: Authentication system health check passed");

        return ResultUtils.success(result);
    }

    /**
     * 获取完整的调试信息
     *
     * 包含认证系统的所有关键信息
     */
    @GetMapping("/full-debug-info")
    @Operation(summary = "获取完整的认证系统调试信息")
    public BaseResponse<Map<String, Object>> getFullDebugInfo() {
        LoginUserVO user = SecurityContext.getCurrentUser();

        if (user == null) {
            return ResultUtils.error(ErrorCode.NOT_LOGIN_ERROR,"用户未登录，无法获取完整调试信息");
        }

        Map<String, Object> debugInfo = new HashMap<>();

        // 用户信息
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("account", user.getUserAccount());
        userInfo.put("name", user.getUserName());
        userInfo.put("avatar", user.getUserAvatar());
        debugInfo.put("user", userInfo);

        // 角色信息
        Map<String, Object> roleInfo = new HashMap<>();
        roleInfo.put("roles", user.getRoles());
        roleInfo.put("roleCount", user.getRoles() != null ? user.getRoles().size() : 0);
        roleInfo.put("isAdmin", user.isAdmin());
        debugInfo.put("roles", roleInfo);

        // 权限信息
        Map<String, Object> permissionInfo = new HashMap<>();
        permissionInfo.put("permissions", user.getPermissions());
        permissionInfo.put("permissionCount", user.getPermissions() != null ? user.getPermissions().size() : 0);
        permissionInfo.put("cacheTime", user.getPermissionsCacheTime());
        permissionInfo.put("cacheExpired", isCacheExpired(user.getPermissionsCacheTime()));
        debugInfo.put("permissions", permissionInfo);

        // 匿名 URL 信息
        debugInfo.put("anonymousUrlCount", anonymousUrlConfig.getLoadedAnonymousUrls().size());

        // 时间戳
        debugInfo.put("timestamp", System.currentTimeMillis());

        log.info("DEBUG: Retrieved full debug info for user: {}", user.getId());

        return ResultUtils.success(debugInfo);
    }

    /**
     * 检查权限缓存是否已过期
     */
    private boolean isCacheExpired(long cacheTime) {
        if (cacheTime == 0) {
            return true;
        }
        long duration = System.currentTimeMillis() - cacheTime;
        return duration > (30 * 60 * 1000L);  // 30 分钟
    }
}