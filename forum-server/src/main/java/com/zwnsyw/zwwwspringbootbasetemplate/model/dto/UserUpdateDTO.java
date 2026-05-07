package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import com.zwnsyw.zwwwspringbootbasetemplate.validation.groups.UpdateGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 用户更新请求
 *
 * @author Zwww
 */
@Data
@Schema(description = "用户更新请求")
public class UserUpdateDTO {

    @NotNull(message = "用户ID不能为空", groups = UpdateGroup.class)
    @Schema(description = "用户ID")
    private Long id;

    @Size(min = 2, max = 20, message = "用户名长度2-20字符")
    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "用户头像URL")
    private String userAvatar;

    @Schema(description = "性别", example = "male/female/unknown")
    private String userGender;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "手机号")
    private String userPhone;

    @Email(message = "邮箱格式不正确")
    @Schema(description = "邮箱")
    private String userEmail;

    @Size(max = 200, message = "个人简介最多200字符")
    @Schema(description = "用户简介")
    private String userProfile;
}