package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

/**
 * Session 信息 VO
 * <p>
 * 用于返回当前 Session 的状态信息，便于前端判断登录状态和处理过期
 * </p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Session 信息")
public class SessionInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "用户账号")
    private String userAccount;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "用户角色列表")
    private Set<String> roles;

    @Schema(description = "用户权限列表")
    private Set<String> permissions;

    @Schema(description = "Session 剩余时间（秒）")
    private long remainingSeconds;

    @Schema(description = "是否即将过期（剩余时间 < 5 分钟）")
    private boolean aboutToExpire;

    @Schema(description = "是否是管理员")
    private boolean admin;

    /**
     * 从 LoginUserVO 创建 SessionInfoVO
     */
    public static SessionInfoVO fromLoginUser(LoginUserVO loginUser, long remainingSeconds) {
        if (loginUser == null) {
            return null;
        }

        return SessionInfoVO.builder()
                .userId(loginUser.getId())
                .userAccount(loginUser.getUserAccount())
                .userName(loginUser.getUserName())
                .userAvatar(loginUser.getUserAvatar())
                .roles(loginUser.getRoles())
                .permissions(loginUser.getPermissions())
                .remainingSeconds(remainingSeconds)
                .aboutToExpire(remainingSeconds > 0 && remainingSeconds < 300) // 5 分钟
                .admin(loginUser.isAdmin())
                .build();
    }
}