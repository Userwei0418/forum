package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {
    private Long id;
    private Long postId;
    private Long parentId;
    private Long replyToUserId;
    private String replyToUserName;
    private String content;
    private Integer likeCount;
    private Integer isAnonymous;
    private String anonymousId;
    private LocalDateTime createTime;

    private Long authorId;
    private String authorName;
    private String authorAvatar;

    private List<CommentVO> replies;
}
