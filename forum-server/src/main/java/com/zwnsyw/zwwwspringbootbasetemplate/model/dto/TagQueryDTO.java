package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import com.zwnsyw.zwwwspringbootbasetemplate.common.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "标签分页查询请求")
public class TagQueryDTO extends PageRequest {

    @Schema(description = "搜索关键词")
    private String keyword;

    @Schema(description = "标签分类")
    private String category;
}
