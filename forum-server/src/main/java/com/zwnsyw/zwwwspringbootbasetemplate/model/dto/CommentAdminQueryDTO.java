package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import com.zwnsyw.zwwwspringbootbasetemplate.common.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "管理员评论查询请求")
public class CommentAdminQueryDTO extends PageRequest {

    @Schema(description = "评论状态")
    private String status;

    @Schema(description = "搜索关键词（匹配内容）")
    private String keyword;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "帖子ID")
    private Long postId;
}
