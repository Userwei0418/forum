package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 被邀请用户信息 VO
 */
@Data
public class InviteUserVO {
    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户账号（脱敏）
     */
    private String userAccount;

    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 注册时间
     */
    private LocalDateTime createTime;
}