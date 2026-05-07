package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;
import java.io.Serializable;

/**
 * 管理员添加用户请求
 *
 * @author Zwww
 */
@Data
@Schema(description = "管理员添加用户请求")
public class UserAddDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "zhangsan123")
    @NotBlank(message = "账号不能为空")
    @Size(min = 4, max = 256, message = "账号长度必须在4-256之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "账号只能包含字母、数字和下划线")
    private String userAccount;

    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 20, message = "密码长度必须在8-20之间")
    private String userPassword;

    @Schema(description = "用户昵称")
    @Size(max = 256, message = "用户昵称长度不能超过256")
    private String userName;

    @Schema(description = "性别", example = "MALE")
    @Size(max = 20, message = "性别长度不能超过20")
    private String userGender;

    @Schema(description = "用户头像")
    @Size(max = 1024, message = "头像URL长度不能超过1024")
    private String userAvatar;

    @Schema(description = "电话", example = "13812345678")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String userPhone;

    @Schema(description = "邮箱", example = "user@example.com")
    @Email(message = "邮箱格式不正确")
    @Size(max = 255, message = "邮箱长度不能超过255")
    private String userEmail;

    @Schema(description = "用户简介")
    @Size(max = 512, message = "用户简介长度不能超过512")
    private String userProfile;

    @Schema(description = "用户状态", example = "ACTIVE")
    @Size(max = 10, message = "用户状态长度不能超过10")
    private String userStatus;
}