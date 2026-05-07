package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * 登录用户视图对象（包含权限信息，用于 Session 存储）
 *
 * @author Zwww
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)  // 忽略未知字段
@Schema(description = "登录用户信息")
public class LoginUserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "账号")
    private String userAccount;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "头像")
    private String userAvatar;

    @Schema(description = "用户角色集合")
    private Set<String> roles;

    @Schema(description = "用户权限集合")
    private Set<String> permissions;

    @Schema(description = "Token 过期时间（毫秒）")
    private long expirationMs;

    /**
     * 权限缓存时间戳（内部使用，不返回给客户端）
     * 用于判断权限缓存是否已过期（30 分钟）
     */
    @JsonIgnore
    @Schema(hidden = true)
    private long permissionsCacheTime;

    /**
     * 从 User 实体构建 LoginUserVO
     *
     * @param user        用户实体
     * @param roles       角色集合
     * @param permissions 权限集合
     * @return LoginUserVO
     */
    public static LoginUserVO fromEntity(User user, Set<String> roles, Set<String> permissions) {
        if (user == null) {
            return null;
        }
        return LoginUserVO.builder()
                .id(user.getId())
                .userAccount(user.getUserAccount())
                .userName(user.getUserName())
                .userAvatar(user.getUserAvatar())
                .roles(roles != null ? roles : new HashSet<>())
                .permissions(permissions != null ? permissions : new HashSet<>())
                .build();
    }

    /**
     * 判断是否拥有指定角色
     *
     * @param role 角色标识
     * @return 是否拥有
     */
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    /**
     * 判断是否拥有指定权限
     *
     * @param permission 权限标识
     * @return 是否拥有
     */
    public boolean hasPermission(String permission) {
        return permissions != null && permissions.contains(permission);
    }

    /**
     * 判断是否为管理员
     *
     * @return 是否为管理员
     */
    public boolean isAdmin() {
        return hasRole("admin");
    }

    public boolean isVerified() {
        return hasRole("verified");
    }

    public boolean isAlumni() {
        return hasRole("alumni");
    }

    public boolean isModerator() {
        return hasRole("moderator");
    }

    /**
     * 判断用户是否为超级管理员
     */
    public boolean isSuperAdmin() {
        return roles != null && roles.contains("super_admin");
    }

    /**
     * 获取 Token 过期时间（秒）
     */
    public long getExpirationSeconds() {
        return expirationMs / 1000;
    }
}

