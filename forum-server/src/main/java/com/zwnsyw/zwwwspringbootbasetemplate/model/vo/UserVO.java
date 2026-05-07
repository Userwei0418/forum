package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户视图对象（脱敏后返回给前端）
 *
 * @author Zwww
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户视图对象")
public class UserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户账号")
    private String userAccount;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "性别")
    private String userGender;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "电话（脱敏）", example = "138****8888")
    private String userPhone;

    @Schema(description = "邮箱（脱敏）", example = "u***@example.com")
    private String userEmail;

    @Schema(description = "用户简介")
    private String userProfile;

    @Schema(description = "邀请码")
    private String shareCode;

    @Schema(description = "用户状态")
    private String userStatus;

    @Schema(description = "角色标识")
    private List<String> roles;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 从实体转换（带脱敏）
     */
    public static UserVO fromEntity(User user) {
        if (user == null) {
            return null;
        }
        return UserVO.builder()
                .id(user.getId())
                .userAccount(user.getUserAccount())
                .userName(user.getUserName())
                .userGender(user.getUserGender())
                .userAvatar(user.getUserAvatar())
                .userPhone(maskPhone(user.getUserPhone()))
                .userEmail(maskEmail(user.getUserEmail()))
                .userProfile(user.getUserProfile())
                .shareCode(user.getShareCode())
                .userStatus(user.getUserStatus())
                .createTime(user.getCreateTime())
                .build();
    }

    /**
     * 手机号脱敏
     */
    private static String maskPhone(String phone) {
        if (phone == null || phone.length() < 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 邮箱脱敏
     */
    private static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        int atIndex = email.indexOf('@');
        if (atIndex <= 1) {
            return email;
        }
        return email.charAt(0) + "***" + email.substring(atIndex);
    }
}