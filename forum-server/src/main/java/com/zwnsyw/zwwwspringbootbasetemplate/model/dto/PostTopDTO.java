package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@Schema(description = "帖子置顶请求")
public class PostTopDTO {

    @NotNull(message = "帖子ID不能为空")
    @Schema(description = "帖子ID", required = true)
    private Long id;

    @Schema(description = "是否置顶（0取消 1置顶）")
    private Integer isTop = 1;
}
