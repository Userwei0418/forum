package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * JWT Token 响应 VO
 *
 * 登录时返回给客户端的 Token 信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "JWT Token 响应")
public class JwtTokenVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "Access Token（用于访问受保护资源）")
    private String accessToken;

    @Schema(description = "Refresh Token（用于刷新 Access Token）")
    private String refreshToken;

    @Schema(description = "Token 类型，通常是 Bearer")
    private String tokenType = "Bearer";

    @Schema(description = "Access Token 过期时间（秒）")
    private long expiresIn;

    @Schema(description = "当前用户信息")
    private LoginUserVO user;
}