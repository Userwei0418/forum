package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Schema(description = "编辑评论请求")
public class CommentUpdateDTO {

    @NotNull(message = "评论ID不能为空")
    @Schema(description = "评论ID", required = true)
    private Long id;

    @NotBlank(message = "评论内容不能为空")
    @Schema(description = "评论内容", required = true)
    private String content;
}
