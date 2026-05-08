package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@Schema(description = "更新板块请求")
public class CategoryUpdateDTO {

    @NotNull(message = "板块ID不能为空")
    @Schema(description = "板块ID", required = true)
    private Long id;

    @Schema(description = "板块名称")
    private String name;

    @Schema(description = "板块图标")
    private String icon;

    @Schema(description = "板块描述")
    private String description;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否允许匿名发帖")
    private Integer isAnonymous;

    @Schema(description = "父板块ID")
    private Long parentId;

    @Schema(description = "状态（1启用 0禁用）")
    private Integer status;
}
