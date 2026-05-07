package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Schema(description = "发布帖子请求")
public class PostAddDTO {

    @NotNull(message = "板块ID不能为空")
    @Schema(description = "板块ID", required = true)
    private Long categoryId;

    @NotBlank(message = "标题不能为空")
    @Schema(description = "标题", required = true)
    private String title;

    @NotBlank(message = "内容不能为空")
    @Schema(description = "Markdown原文", required = true)
    private String content;

    @Schema(description = "渲染后HTML")
    private String contentHtml;

    @Schema(description = "帖子类型", example = "NORMAL")
    private String postType = "NORMAL";

    @Schema(description = "是否匿名（0否1是）")
    private Integer isAnonymous = 0;

    @Schema(description = "标签ID列表")
    private List<Long> tagIds;

    @Schema(description = "是否草稿（0发布1草稿）")
    private Integer isDraft = 0;
}
