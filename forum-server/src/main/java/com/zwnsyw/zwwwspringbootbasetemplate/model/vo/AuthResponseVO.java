package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import lombok.Data;

@Data
public class AuthResponseVO {

    /**
     * 登录用户信息
     */
    private LoginUserVO loginUser;

    /**
     * Access Token（JWT 模式）
     */
    private String accessToken;

    /**
     * Refresh Token（JWT 模式）
     */
    private String refreshToken;

    /**
     * Token 过期时间（秒）
     */
    private Long expiresIn;

    /**
     * 认证模式
     */
    private String authMode;
}