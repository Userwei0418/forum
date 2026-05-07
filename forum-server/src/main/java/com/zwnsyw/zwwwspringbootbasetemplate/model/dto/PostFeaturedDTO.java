package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@Schema(description = "帖子加精请求")
public class PostFeaturedDTO {

    @NotNull(message = "帖子ID不能为空")
    @Schema(description = "帖子ID", required = true)
    private Long id;

    @Schema(description = "是否加精（0取消 1加精）")
    private Integer isFeatured = 1;
}
