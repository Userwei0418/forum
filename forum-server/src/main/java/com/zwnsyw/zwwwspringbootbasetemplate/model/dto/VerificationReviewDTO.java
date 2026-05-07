package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class VerificationReviewDTO {

    @NotNull(message = "申请ID不能为空")
    private Long requestId;

    @NotBlank(message = "审核结果不能为空")
    private String status;

    @Size(max = 512)
    private String reviewNote;
}
