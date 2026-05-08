package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class PostFeaturedDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "帖子ID不能为空")
    private Long id;

    @NotNull(message = "状态必须指定")
    private Integer isFeatured;
}
