package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import java.io.Serializable;

/**
 * 用户注册请求
 *
 * @author Zwww
 */
@Data
@Schema(description = "用户注册请求")
public class UserRegisterDTO implements Serializable {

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

    @Schema(description = "确认密码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "确认密码不能为空")
    private String checkPassword;

    @Schema(description = "用户昵称")
    @Size(max = 32, message = "昵称长度不能超过32")
    private String userName;

    @Schema(description = "邀请码")
    @Size(max = 20, message = "邀请码长度不能超过20")
    private String shareCode;

    /**
     * 校验密码是否一致
     */
    @AssertTrue(message = "两次输入的密码不一致")
    @Schema(hidden = true)
    public boolean isPasswordMatch() {
        if (userPassword == null || checkPassword == null) {
            return true;
        }
        return userPassword.equals(checkPassword);
    }
}