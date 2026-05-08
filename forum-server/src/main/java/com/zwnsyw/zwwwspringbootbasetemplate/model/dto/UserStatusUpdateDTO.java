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
    @Schema(description = "用户状态：ACTIVE-正常, DISABLED-永久禁用, BANNED-临时封禁, MUTED_POST-禁止发帖, MUTED_COMMENT-禁止评论", required = true)
    private String status;

    @Schema(description = "封禁时长（天），仅 BANNED 状态有效：1/7/30")
    private Integer banDurationDays;

    @Schema(description = "封禁范围：ALL-全站, POST-只禁发帖, COMMENT-只禁评论")
    private String banScope;
}