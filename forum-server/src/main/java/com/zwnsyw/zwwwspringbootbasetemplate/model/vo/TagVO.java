package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import lombok.Data;

@Data
public class TagVO {
    private Long id;
    private String name;
    private String category;
    private Integer useCount;
    private Integer isOfficial;
}
