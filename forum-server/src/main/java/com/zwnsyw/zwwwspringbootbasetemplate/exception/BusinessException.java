package com.zwnsyw.zwwwspringbootbasetemplate.exception;

/**
 * 业务异常
 * 用于表示业务逻辑中的各种异常情况
 * 异常被全局处理器捕获后，会转换成统一的响应格式
 */
public class BusinessException extends RuntimeException {

    private final int code;
    private final String description;
    private final ErrorCode.ErrorType errorType;

    /**
     * 使用错误码构造
     */
    public BusinessException(ErrorCode errorCode) {
        this(errorCode.getMessage(), errorCode.getCode(), errorCode.getDescription(), errorCode.getType());
    }

    /**
     * 使用错误码和自定义描述构造
     */
    public BusinessException(ErrorCode errorCode, String description) {
        this(errorCode.getMessage(), errorCode.getCode(), description, errorCode.getType());
    }

    /**
     * 完整构造（一般不直接使用）
     */
    public BusinessException(String message, int code, String description, ErrorCode.ErrorType errorType) {
        super(message);
        this.code = code;
        this.description = description;
        this.errorType = errorType;
    }

    public int getCode() { return code; }
    public String getDescription() { return description; }
    public ErrorCode.ErrorType getErrorType() { return errorType; }

    @Override
    public String toString() {
        return String.format("BusinessException [code=%d, message=%s, description=%s, type=%s]",
                code, getMessage(), description, errorType);
    }
}