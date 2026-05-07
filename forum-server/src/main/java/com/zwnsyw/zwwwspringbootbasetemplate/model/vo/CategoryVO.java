package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CategoryVO {
    private Long id;
    private Long parentId;
    private String name;
    private String icon;
    private String description;
    private Integer sort;
    private Integer postCount;
    private Integer isAnonymous;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
