package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostAttachmentVO {
    private Long id;
    private Long postId;
    private String fileName;
    private String fileUrl;
    private Long fileSize;
    private String fileType;
    private LocalDateTime createTime;
}
