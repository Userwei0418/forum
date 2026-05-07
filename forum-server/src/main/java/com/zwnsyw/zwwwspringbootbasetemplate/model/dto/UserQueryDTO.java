package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import com.zwnsyw.zwwwspringbootbasetemplate.common.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 用户查询请求
 *
 * @author Zwww
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户查询请求")
public class UserQueryDTO extends PageRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户账号")
    private String userAccount;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "性别")
    private String userGender;

    @Schema(description = "电话")
    private String userPhone;

    @Schema(description = "邮箱")
    private String userEmail;

    @Schema(description = "用户状态")
    private String userStatus;

    @Schema(description = "邀请码")
    private String shareCode;

    @Schema(description = "邀请用户ID")
    private Long inviteUserId;
}