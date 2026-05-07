package com.zwnsyw.zwwwspringbootbasetemplate.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一响应格式
 * @param <T> 数据泛型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseResponse<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码（必填）
     */
    private int code;

    /**
     * 消息（必填，简短提示）
     */
    private String message;

    /**
     * 描述（可选，详细说明）
     */
    private String description;

    /**
     * 响应数据（可选，成功时返回）
     */
    private T data;

    /**
     * 响应时间戳（必填，单位毫秒）
     */
    private long timestamp;

    /**
     * Trace ID（可选，服务器错误时返回，用于问题追踪）
     */
    private String traceId;
}