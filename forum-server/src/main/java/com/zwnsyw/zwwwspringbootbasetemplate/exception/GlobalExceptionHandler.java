package com.zwnsyw.zwwwspringbootbasetemplate.exception;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.data.redis.serializer.SerializationException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * <p>
 * 功能：
 * 1. 捕获所有异常，转换为统一响应格式
 * 2. 记录详细的堆栈信息，精确定位代码行号
 * 3. 区分客户端错误和服务端错误，进行不同处理
 * 4. 服务端错误生成 TraceId 用于问题追踪
 * </p>
 * <p>
 * 异常处理优先级（从高到低）：
 * 1. 业务异常 BusinessException
 * 2. 参数校验异常（MethodArgumentNotValidException、BindException、ConstraintViolationException）
 * 3. HTTP 请求异常（HttpMessageNotReadableException、HttpRequestMethodNotSupportedException 等）
 * 4. 运行时异常 RuntimeException
 * 5. 兜底异常 Exception
 * </p>
 *
 * @author your-name
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // ==================== 业务异常处理 ====================

    /**
     * 处理自定义业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public BaseResponse<?> handleBusinessException(BusinessException e, HttpServletRequest request) {
        logBusinessException(e, request);
        return handleByErrorType(e.getErrorType(), e.getCode(), e.getMessage(), e.getDescription());
    }

    // ==================== 参数校验异常处理 ====================

    /**
     * 处理参数验证异常（@RequestBody + @Valid）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public BaseResponse<?> handleValidationException(MethodArgumentNotValidException e, HttpServletRequest request) {
        String fieldErrors = extractFieldErrors(e.getBindingResult());
        logClientError(request, "Parameter validation failed", fieldErrors);
        return ResultUtils.error(ErrorCode.PARAMS_ERROR, fieldErrors);
    }

    /**
     * 处理参数绑定异常（@ModelAttribute / 表单提交）
     */
    @ExceptionHandler(BindException.class)
    public BaseResponse<?> handleBindException(BindException e, HttpServletRequest request) {
        String fieldErrors = extractFieldErrors(e.getBindingResult());
        logClientError(request, "Parameter binding failed", fieldErrors);
        return ResultUtils.error(ErrorCode.PARAMS_ERROR, fieldErrors);
    }

    /**
     * 处理约束校验异常（@Validated + @RequestParam/@PathVariable）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public BaseResponse<?> handleConstraintViolationException(ConstraintViolationException e, HttpServletRequest request) {
        String violations = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(" | "));
        logClientError(request, "Constraint violation", violations);
        return ResultUtils.error(ErrorCode.PARAMS_ERROR, violations);
    }

    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public BaseResponse<?> handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        logClientError(request, "Illegal argument", e.getMessage());
        return ResultUtils.error(ErrorCode.PARAMS_ERROR, e.getMessage());
    }

    /**
     * 处理缺少请求参数异常
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public BaseResponse<?> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException e, HttpServletRequest request) {
        String message = String.format("缺少必要参数: %s (类型: %s)", e.getParameterName(), e.getParameterType());
        logClientError(request, "Missing parameter", message);
        return ResultUtils.error(ErrorCode.PARAMS_ERROR, message);
    }

    /**
     * 处理参数类型不匹配异常
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public BaseResponse<?> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        String message = String.format("参数类型错误: %s 应为 %s 类型",
                e.getName(),
                e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "unknown");
        logClientError(request, "Parameter type mismatch", message);
        return ResultUtils.error(ErrorCode.PARAMS_ERROR, message);
    }

    // ==================== HTTP 请求异常处理 ====================

    /**
     * 处理 JSON 解析异常（请求体格式错误）
     * <p>
     * 常见场景：
     * 1. JSON 语法错误（缺少引号、逗号等）
     * 2. 请求体为空
     * 3. 字段类型不匹配
     * </p>
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public BaseResponse<?> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException e, HttpServletRequest request) {
        String message = parseJsonErrorMessage(e);
        logClientError(request, "JSON parse error", e.getMessage());
        return ResultUtils.error(ErrorCode.PARAMS_ERROR, message);
    }

    /**
     * Redis 序列化异常
     */
    @ExceptionHandler(SerializationException.class)
    public BaseResponse<?> handleSerializationException(SerializationException e) {
        log.error("SerializationException: ", e);
        return ResultUtils.error(ErrorCode.SYSTEM_ERROR, "系统序列化错误，请联系管理员");
    }

    /**
     * 处理请求方法不支持异常
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public BaseResponse<?> handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        String message = String.format("不支持 %s 请求方法，支持的方法: %s",
                e.getMethod(),
                e.getSupportedHttpMethods() != null ? e.getSupportedHttpMethods() : "未知");
        logClientError(request, "Method not supported", message);
        return ResultUtils.error(ErrorCode.PARAMS_ERROR, message);
    }

    /**
     * 处理不支持的媒体类型异常
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public BaseResponse<?> handleHttpMediaTypeNotSupportedException(
            HttpMediaTypeNotSupportedException e, HttpServletRequest request) {
        String message = String.format("不支持的媒体类型: %s，支持的类型: %s",
                e.getContentType(),
                e.getSupportedMediaTypes());
        logClientError(request, "Media type not supported", message);
        return ResultUtils.error(ErrorCode.PARAMS_ERROR, message);
    }

    /**
     * 处理 404 异常（需要配置 spring.mvc.throw-exception-if-no-handler-found=true）
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public BaseResponse<?> handleNoHandlerFoundException(NoHandlerFoundException e, HttpServletRequest request) {
        String message = String.format("接口不存在: [%s] %s", e.getHttpMethod(), e.getRequestURL());
        logClientError(request, "Handler not found", message);
        return ResultUtils.error(ErrorCode.NOT_FOUND_ERROR, message);
    }

    /**
     * 处理文件上传大小超限异常
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public BaseResponse<?> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException e, HttpServletRequest request) {
        String message = "文件大小超过限制";
        logClientError(request, "File size exceeded", e.getMessage());
        return ResultUtils.error(ErrorCode.PARAMS_ERROR, message);
    }

    // ==================== 运行时异常处理 ====================

    /**
     * 处理运行时异常
     * <p>
     * 特殊处理：检查是否是包装的 BusinessException
     * 场景：CompletableFuture 等异步操作会将 BusinessException 包装成 RuntimeException
     * </p>
     */
    @ExceptionHandler(RuntimeException.class)
    public BaseResponse<?> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        // 递归检查是否是包装的 BusinessException
        Throwable rootCause = getRootCause(e);
        if (rootCause instanceof BusinessException) {
            return handleBusinessException((BusinessException) rootCause, request);
        }

        // 普通运行时异常按系统异常处理
        String traceId = generateTraceId();
        logUnexpectedException(e, request, traceId);
        return ResultUtils.serverError(traceId, "系统异常，请稍后重试");
    }

    // ==================== 兜底异常处理 ====================

    /**
     * 处理所有未捕获的异常（兜底）
     */
    @ExceptionHandler(Exception.class)
    public BaseResponse<?> handleException(Exception e, HttpServletRequest request) {
        String traceId = generateTraceId();
        logUnexpectedException(e, request, traceId);
        return ResultUtils.serverError(traceId, "系统异常，请稍后重试");
    }

    // ==================== 响应生成 ====================

    /**
     * 根据错误类型生成不同响应
     * <p>
     * CLIENT 错误：返回详细信息供前端展示
     * SERVER 错误：隐藏敏感信息，返回 TraceId 用于追踪
     * </p>
     */
    private BaseResponse<?> handleByErrorType(ErrorCode.ErrorType errorType, int code, String message, String description) {
        if (errorType == ErrorCode.ErrorType.SERVER) {
            String traceId = generateTraceId();
            log.error("Server error occurred, TraceId: {}, Description: {}", traceId, description);
            return ResultUtils.serverError(traceId, description);
        }
        return ResultUtils.error(code, message, description);
    }

    // ==================== 日志记录 ====================

    /**
     * 记录客户端错误日志（WARN 级别）
     */
    private void logClientError(HttpServletRequest request, String errorType, String details) {
        log.warn("{} at [{}] {} - Details: {}, IP: {}",
                errorType,
                request.getMethod(),
                request.getRequestURI(),
                details,
                getClientIp(request));
    }

    /**
     * 记录业务异常日志
     */
    private void logBusinessException(BusinessException e, HttpServletRequest request) {
        StackTraceElement location = getThrowingLocation(e);
        String locationInfo = formatLocation(location);

        if (e.getErrorType() == ErrorCode.ErrorType.CLIENT) {
            log.warn("Business exception at [{}] {} - Code: {}, Message: {}, Location: {}, IP: {}",
                    request.getMethod(),
                    request.getRequestURI(),
                    e.getCode(),
                    e.getMessage(),
                    locationInfo,
                    getClientIp(request));
        } else {
            log.error("Business exception at [{}] {} - Code: {}, Message: {}, Location: {}, IP: {}",
                    request.getMethod(),
                    request.getRequestURI(),
                    e.getCode(),
                    e.getMessage(),
                    locationInfo,
                    getClientIp(request),
                    e);
        }
    }

    /**
     * 记录未预期异常的详细日志（含完整堆栈）
     */
    private void logUnexpectedException(Exception e, HttpServletRequest request, String traceId) {
        StackTraceElement location = getThrowingLocation(e);

        log.error("Unexpected exception [TraceId: {}] at [{}] {} - Type: {}, Message: {}, Location: {}, IP: {}",
                traceId,
                request.getMethod(),
                request.getRequestURI(),
                e.getClass().getSimpleName(),
                e.getMessage(),
                formatLocation(location),
                getClientIp(request),
                e);
    }

    // ==================== 工具方法 ====================

    /**
     * 生成追踪 ID
     */
    private String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    /**
     * 解析 JSON 错误信息，返回用户友好的提示
     */
    private String parseJsonErrorMessage(HttpMessageNotReadableException e) {
        Throwable cause = e.getCause();

        // 请求体为空
        if (e.getMessage() != null && e.getMessage().contains("Required request body is missing")) {
            return "请求体不能为空";
        }

        // 字段格式错误
        if (cause instanceof InvalidFormatException) {
            InvalidFormatException ife = (InvalidFormatException) cause;
            String fieldName = extractFieldName(ife.getPath());
            return String.format("字段 '%s' 格式错误，期望类型: %s",
                    fieldName,
                    ife.getTargetType().getSimpleName());
        }

        // JSON 映射错误
        if (cause instanceof JsonMappingException) {
            JsonMappingException jme = (JsonMappingException) cause;
            String fieldName = extractFieldName(jme.getPath());
            if (!fieldName.isEmpty()) {
                return String.format("字段 '%s' 解析失败", fieldName);
            }
        }

        // 默认 JSON 格式错误提示
        return "请求数据格式错误，请检查 JSON 格式是否正确";
    }

    /**
     * 从 JsonMappingException 路径中提取字段名
     */
    private String extractFieldName(List<JsonMappingException.Reference> path) {
        if (path == null || path.isEmpty()) {
            return "";
        }
        return path.stream()
                .map(ref -> ref.getFieldName() != null ? ref.getFieldName() : "[" + ref.getIndex() + "]")
                .collect(Collectors.joining("."));
    }

    /**
     * 提取字段验证错误信息
     */
    private String extractFieldErrors(BindingResult bindingResult) {
        return bindingResult.getFieldErrors().stream()
                .map(error -> String.format("%s: %s", error.getField(), error.getDefaultMessage()))
                .collect(Collectors.joining(" | "));
    }

    /**
     * 获取根异常
     */
    private Throwable getRootCause(Throwable e) {
        Throwable cause = e.getCause();
        if (cause == null || cause == e) {
            return e;
        }
        // 防止循环引用，设置最大深度
        int maxDepth = 10;
        while (cause.getCause() != null && cause.getCause() != cause && maxDepth-- > 0) {
            cause = cause.getCause();
        }
        return cause;
    }

    /**
     * 获取异常的最相关堆栈位置
     * <p>
     * 过滤规则：
     * 1. 排除 ThrowUtils 工具类
     * 2. 排除 Spring 框架类
     * 3. 排除 Java 反射和代理类
     * </p>
     */
    private StackTraceElement getThrowingLocation(Throwable e) {
        StackTraceElement[] stackTrace = e.getStackTrace();

        for (StackTraceElement element : stackTrace) {
            if (!shouldSkipClass(element.getClassName())) {
                return element;
            }
        }

        return stackTrace.length > 0 ? stackTrace[0]
                : new StackTraceElement("Unknown", "unknown", "Unknown.java", -1);
    }

    /**
     * 格式化堆栈位置
     */
    private String formatLocation(StackTraceElement element) {
        return String.format("%s:%d#%s()",
                element.getClassName(),
                element.getLineNumber(),
                element.getMethodName());
    }

    /**
     * 判断是否应该跳过该类
     */
    private boolean shouldSkipClass(String className) {
        return className.contains(".ThrowUtils")
                || className.startsWith("org.springframework.")
                || className.startsWith("java.lang.reflect.")
                || className.startsWith("sun.reflect.")
                || className.startsWith("jdk.internal.reflect.")
                || className.contains("$Proxy")
                || className.contains("$$EnhancerBySpringCGLIB$$")
                || className.contains("$$FastClassBySpringCGLIB$$")
                || className.startsWith("com.sun.proxy.");
    }

    /**
     * 获取客户端真实 IP 地址
     */
    private String getClientIp(HttpServletRequest request) {
        String[] headerNames = {
                "X-Forwarded-For",
                "X-Real-IP",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR"
        };

        for (String header : headerNames) {
            String ip = request.getHeader(header);
            if (isValidIp(ip)) {
                // X-Forwarded-For 可能包含多个 IP，取第一个
                return ip.split(",")[0].trim();
            }
        }

        return request.getRemoteAddr();
    }

    /**
     * 判断 IP 是否有效
     */
    private boolean isValidIp(String ip) {
        return ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip);
    }
}