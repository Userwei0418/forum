package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import com.zwnsyw.zwwwspringbootbasetemplate.common.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "评论分页查询请求")
public class CommentQueryDTO extends PageRequest {

    @NotNull(message = "帖子ID不能为空")
    @Schema(description = "帖子ID", required = true)
    private Long postId;

    @Schema(description = "父评论ID（用于查询楼中楼回复）")
    private Long parentId;
}
