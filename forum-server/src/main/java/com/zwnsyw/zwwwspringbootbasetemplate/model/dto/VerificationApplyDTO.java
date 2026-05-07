package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class VerificationApplyDTO {

    @NotBlank(message = "申请类型不能为空")
    private String requestType;

    @NotBlank(message = "真实姓名不能为空")
    @Size(max = 64)
    private String realName;

    @NotBlank(message = "校园邮箱不能为空")
    @Size(max = 128)
    private String campusEmail;

    @NotBlank(message = "学号/工号不能为空")
    @Size(max = 64)
    private String studentId;

    @Size(max = 512)
    private String reason;
}
