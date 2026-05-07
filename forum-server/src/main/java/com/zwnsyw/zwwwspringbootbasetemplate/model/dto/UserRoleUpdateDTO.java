package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 用户角色设置 DTO（管理员）
 *
 * @author Zwww
 */
@Data
@Schema(description = "用户角色设置请求")
public class UserRoleUpdateDTO {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", required = true)
    private Long userId;

    @NotEmpty(message = "角色列表不能为空")
    @Schema(description = "角色编码列表", required = true, example = "[\"user\", \"admin\"]")
    private List<String> roleCodes;
}