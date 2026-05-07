package com.zwnsyw.zwwwspringbootbasetemplate.common.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分页请求
 *
 * @author Zwww
 */
@Data
@Schema(description = "分页请求")
public class PageRequest {

    @Schema(description = "当前页码", example = "1")
    private Integer current = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "排序方式（asc/desc）", example = "desc")
    private String sortOrder = "desc";

    /**
     * 获取偏移量
     */
    public long getOffset() {
        return (long) (current - 1) * pageSize;
    }
}