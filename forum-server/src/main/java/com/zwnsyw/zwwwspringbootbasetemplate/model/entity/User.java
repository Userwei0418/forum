package com.zwnsyw.zwwwspringbootbasetemplate.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体
 *
 * @author Zwww
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 账号
     */
    private String userAccount;

    /**
     * 密码
     */
    private String userPassword;

    /**
     * 动态盐值
     */
    private String salt;

    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 性别
     */
    private String userGender;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 电话
     */
    private String userPhone;

    /**
     * 邮箱
     */
    private String userEmail;

    /**
     * 用户简介
     */
    private String userProfile;

    /**
     * 邀请码
     */
    private String shareCode;

    /**
     * 邀请用户ID
     */
    private Long inviteUserId;

    /**
     * 创建时间：插入时填充
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间：插入和更新时填充
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 编辑时间
     */
    private LocalDateTime editTime;

    /**
     * 用户状态
     */
    private String userStatus;

    /**
     * 封禁截止时间（NULL=非封禁状态）
     */
    private LocalDateTime banUntil;

    /**
     * 封禁范围：ALL-全站禁言, POST-只禁发帖, COMMENT-只禁评论
     */
    private String banScope;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDelete;
}