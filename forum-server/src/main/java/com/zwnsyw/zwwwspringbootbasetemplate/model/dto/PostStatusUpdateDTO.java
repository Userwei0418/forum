package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Schema(description = "更新帖子状态请求")
public class PostStatusUpdateDTO {

    @NotNull(message = "帖子ID不能为空")
    @Schema(description = "帖子ID", required = true)
    private Long id;

    @NotBlank(message = "状态不能为空")
    @Schema(description = "状态", required = true)
    private String status;
}
