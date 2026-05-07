package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VerificationRequestVO {
    private Long id;
    private Long userId;
    private String userName;
    private String userAccount;
    private String requestType;
    private String realName;
    private String campusEmail;
    private String studentId;
    private String reason;
    private String status;
    private Long reviewerId;
    private String reviewNote;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
