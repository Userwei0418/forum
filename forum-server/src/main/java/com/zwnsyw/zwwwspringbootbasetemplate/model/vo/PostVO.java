package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostVO {
    private Long id;
    private String title;
    private String status;
    private String postType;
    private Integer isTop;
    private Integer isFeatured;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer favoriteCount;
    private LocalDateTime createTime;

    private Integer isAnonymous;
    private String anonymousId;

    private Long authorId;
    private String authorName;
    private String authorAvatar;

    private Long categoryId;
    private String categoryName;

    private List<TagVO> tags;
}
