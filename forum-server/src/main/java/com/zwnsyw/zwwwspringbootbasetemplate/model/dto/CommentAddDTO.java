package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Schema(description = "发布评论请求")
public class CommentAddDTO {

    @NotNull(message = "帖子ID不能为空")
    @Schema(description = "帖子ID", required = true)
    private Long postId;

    @Schema(description = "父评论ID（0为顶级评论）")
    private Long parentId = 0L;

    @Schema(description = "回复目标用户ID")
    private Long replyToUserId;

    @NotBlank(message = "评论内容不能为空")
    @Schema(description = "评论内容", required = true)
    private String content;

    @Schema(description = "是否匿名")
    private Integer isAnonymous = 0;
}
