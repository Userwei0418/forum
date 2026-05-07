package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 用户状态更新 DTO（管理员）
 *
 * @author Zwww
 */
@Data
@Schema(description = "用户状态更新请求")
public class UserStatusUpdateDTO {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", required = true)
    private Long userId;

    @NotNull(message = "状态不能为空")
    @Schema(description = "用户状态：active-正常, disabled-禁用", required = true)
    private String status;
}