package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Schema(description = "添加板块请求")
public class CategoryAddDTO {

    @Schema(description = "父板块ID（0为顶级板块）")
    private Long parentId = 0L;

    @NotBlank(message = "板块名称不能为空")
    @Schema(description = "板块名称", required = true)
    private String name;

    @Schema(description = "板块图标")
    private String icon;

    @Schema(description = "板块描述")
    private String description;

    @Schema(description = "排序")
    private Integer sort = 0;

    @Schema(description = "是否允许匿名发帖（0否1是）")
    private Integer isAnonymous = 0;
}
