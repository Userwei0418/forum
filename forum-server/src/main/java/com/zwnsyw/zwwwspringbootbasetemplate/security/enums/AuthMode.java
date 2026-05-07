// src/main/java/com/zwnsyw/zwwwspringbootbasetemplate/security/enums/AuthMode.java
package com.zwnsyw.zwwwspringbootbasetemplate.security.enums;

/**
 * 认证模式枚举
 */
public enum AuthMode {
    /**
     * Session + Cookie 模式
     * 适用：传统 Web 应用、单体应用
     */
    SESSION,

    /**
     * JWT Token 模式
     * 适用：前后端分离、移动端、微服务
     */
    JWT,

    /**
     * 混合模式（同时支持两种）
     * 适用：需要同时支持 Web 和 API 的应用
     */
    HYBRID
}