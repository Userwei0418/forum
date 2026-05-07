package com.zwnsyw.zwwwspringbootbasetemplate.common.response;

import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;

/**
 * 响应工具类
 * 提供简洁的API用于构造各种响应对象
 */
public class ResultUtils {

    /**
     * 成功响应（返回数据）
     */
    public static <T> BaseResponse<T> success(T data) {
        return BaseResponse.<T>builder()
                .code(ErrorCode.SUCCESS.getCode())
                .message(ErrorCode.SUCCESS.getMessage())
                .description(null)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 成功响应（无数据）
     */
    public static <T> BaseResponse<T> success() {
        return success(null);
    }

    /**
     * 失败响应（使用错误码）
     */
    public static <T> BaseResponse<T> error(ErrorCode errorCode) {
        return BaseResponse.<T>builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .description(errorCode.getDescription())
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 失败响应（使用错误码和自定义描述）
     */
    public static <T> BaseResponse<T> error(ErrorCode errorCode, String description) {
        return BaseResponse.<T>builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .description(description)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 失败响应（自定义code和message）
     */
    public static <T> BaseResponse<T> error(int code, String message, String description) {
        return BaseResponse.<T>builder()
                .code(code)
                .message(message)
                .description(description)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 服务器错误响应（包含Trace ID）
     */
    public static <T> BaseResponse<T> serverError(String traceId, String description) {
        return BaseResponse.<T>builder()
                .code(ErrorCode.SYSTEM_ERROR.getCode())
                .message("System error, please contact support")
                .description("系统错误，请联系管理员")
                .timestamp(System.currentTimeMillis())
                .traceId(traceId)
                .build();
    }
}