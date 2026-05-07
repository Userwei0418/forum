package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Schema(description = "编辑帖子请求")
public class PostUpdateDTO {

    @NotNull(message = "帖子ID不能为空")
    @Schema(description = "帖子ID", required = true)
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "Markdown原文")
    private String content;

    @Schema(description = "渲染后HTML")
    private String contentHtml;

    @Schema(description = "帖子类型")
    private String postType;

    @Schema(description = "是否匿名")
    private Integer isAnonymous;

    @Schema(description = "标签ID列表")
    private List<Long> tagIds;
}
