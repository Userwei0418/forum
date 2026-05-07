package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 刷新 Token 请求 DTO
 */
@Data
@Schema(description = "刷新 Token 请求")
public class RefreshTokenDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Refresh Token 不能为空")
    @Schema(description = "Refresh Token", required = true)
    private String refreshToken;
}