package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class CategoryTreeNodeVO {
    private Long id;
    private String name;
    private String icon;
    private Integer sort;
    private Integer postCount;
    private List<CategoryTreeNodeVO> children;
}
