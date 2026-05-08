package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import com.zwnsyw.zwwwspringbootbasetemplate.common.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "帖子分页查询请求")
public class PostQueryDTO extends PageRequest {

    @Schema(description = "板块ID")
    private Long categoryId;

    @Schema(description = "作者ID")
    private Long userId;

    @Schema(description = "帖子类型")
    private String postType;

    @Schema(description = "帖子状态")
    private String status;

    @Schema(description = "搜索关键词")
    private String keyword;

    @Schema(description = "是否置顶")
    private Integer isTop;

    @Schema(description = "是否加精")
    private Integer isFeatured;

    @Schema(description = "标签ID（筛选带有该标签的帖子）")
    private Long tagId;

    @Schema(description = "关注流用户ID（查询该用户关注的作者们的帖子）")
    private Long followingUserId;

    @Schema(description = "创建时间起始范围")
    private String startTime;

    @Schema(description = "创建时间结束范围")
    private String endTime;
}
