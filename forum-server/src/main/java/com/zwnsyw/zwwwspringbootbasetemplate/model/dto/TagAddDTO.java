package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@Schema(description = "创建标签请求")
public class TagAddDTO {

    @NotBlank(message = "标签名称不能为空")
    @Schema(description = "标签名称", required = true)
    private String name;

    @Schema(description = "标签分类", example = "GENERAL")
    private String category = "GENERAL";
}
