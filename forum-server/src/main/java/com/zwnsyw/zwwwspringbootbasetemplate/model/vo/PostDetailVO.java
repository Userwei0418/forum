package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class PostDetailVO extends PostVO {
    private String content;
    private String contentHtml;
    private Integer isAnonymous;
    private String anonymousId;
    private String status;
    private Integer isDraft;
    private LocalDateTime updateTime;
    private Boolean isLiked;
    private Boolean isFavorited;
    private List<TagVO> tags;
}
