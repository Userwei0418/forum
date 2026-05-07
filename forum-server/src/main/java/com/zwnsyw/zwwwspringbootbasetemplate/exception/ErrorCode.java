package com.zwnsyw.zwwwspringbootbasetemplate.exception;

/**
 * 错误码枚举
 * 设计规范：
 * - 0: 成功
 * - 4xxxx: 客户端错误（4开头）
 * - 5xxxx: 服务器错误（5开头）
 * - 1xxxx-3xxxx: 业务错误（按模块分类）
 */
public enum ErrorCode {

    // ============ 成功 ============
    SUCCESS(0, "success", "请求成功", ErrorType.SUCCESS),

    // ============ 系统级错误 (4xxxx-5xxxx) ============
    PARAMS_ERROR(40000, "request params error", "请求参数错误", ErrorType.CLIENT),
    NULL_ERROR(40001, "request data is null", "请求数据为空", ErrorType.CLIENT),
    NOT_LOGIN_ERROR(40100, "not login", "未登录", ErrorType.CLIENT),
    NO_AUTH_ERROR(40101, "no auth", "无权限", ErrorType.CLIENT),
    FORBIDDEN(40300, "forbidden", "禁止访问", ErrorType.CLIENT),
    NOT_FOUND_ERROR(40400, "not found", "资源不存在", ErrorType.CLIENT),
    METHOD_NOT_ALLOWED(40500, "method not allowed", "请求方法不允许", ErrorType.CLIENT),
    TOO_MANY_REQUESTS(42900, "too many requests", "请求过于频繁", ErrorType.CLIENT),

    SYSTEM_ERROR(50000, "system error", "系统内部错误", ErrorType.SERVER),
    OPERATION_ERROR(50001, "operation error", "操作失败", ErrorType.SERVER),
    DATABASE_ERROR(50100, "database error", "数据库错误", ErrorType.SERVER),
    EXTERNAL_SERVICE_ERROR(50200, "external service error", "外部服务调用失败", ErrorType.SERVER),
    CACHE_ERROR(50300, "cache error", "缓存操作失败", ErrorType.SERVER),

    // ============ 用户模块 (1xxxx) ============
    USER_NOT_FOUND(10001, "user not found", "用户不存在", ErrorType.CLIENT),
    USER_ACCOUNT_ALREADY_EXISTS(10002, "user account already exists", "账号已存在", ErrorType.CLIENT),
    USER_PASSWORD_ERROR(10003, "password error", "密码错误", ErrorType.CLIENT),
    USER_EMAIL_ALREADY_EXISTS(10004, "email already exists", "邮箱已被使用", ErrorType.CLIENT),
    USER_PHONE_ALREADY_EXISTS(10005, "phone already exists", "手机号已被使用", ErrorType.CLIENT),
    USER_INVALID_TOKEN(10006, "invalid token", "无效的令牌", ErrorType.CLIENT),
    USER_NO_PERMISSION(10008, "no permission", "无权限执行此操作", ErrorType.CLIENT),
    USER_ACCOUNT_DISABLED(10009, "account disabled", "账号已被禁用", ErrorType.CLIENT),
    USER_ACCOUNT_LOCKED(10010, "account locked", "账号已被锁定", ErrorType.CLIENT),
    USER_ACCOUNT_INVALID(10011, "account invalid", "账号格式不正确", ErrorType.CLIENT),
    USER_REGISTER_FAILED(10012, "register failed", "注册失败", ErrorType.SERVER),
    USER_UPDATE_FAILED(10013, "update failed", "更新用户信息失败", ErrorType.SERVER),
    USER_LOGIN_FAILED(10014, "login failed", "登录失败", ErrorType.CLIENT),

    // ============ 作品模块 (2xxxx) ============
    ARTWORK_NOT_FOUND(20001, "artwork not found", "作品不存在", ErrorType.CLIENT),
    ARTWORK_UPLOAD_FAILED(20002, "artwork upload failed", "作品上传失败", ErrorType.SERVER),
    ARTWORK_PERMISSION_DENIED(20003, "artwork permission denied", "无权操作该作品", ErrorType.CLIENT),

    // ============ 拍卖模块 (3xxxx) ============
    AUCTION_NOT_FOUND(30001, "auction not found", "拍卖不存在", ErrorType.CLIENT),
    BID_PRICE_TOO_LOW(30002, "bid price too low", "出价过低", ErrorType.CLIENT),
    AUCTION_CLOSED(30003, "auction closed", "拍卖已结束", ErrorType.CLIENT),

    // ============ 板块模块 (4xxxx) ============
    CATEGORY_NOT_FOUND(40001, "category not found", "板块不存在", ErrorType.CLIENT),
    CATEGORY_DISABLED(40002, "category disabled", "板块已禁用", ErrorType.CLIENT),
    CATEGORY_HAS_CHILDREN(40003, "category has children", "板块存在子板块，无法删除", ErrorType.CLIENT),

    // ============ 帖子模块 (4xxxx) ============
    POST_NOT_FOUND(40010, "post not found", "帖子不存在", ErrorType.CLIENT),
    POST_PERMISSION_DENIED(40011, "post permission denied", "无权操作该帖子", ErrorType.CLIENT),
    POST_STATUS_INVALID(40012, "post status invalid", "帖子状态异常", ErrorType.CLIENT),

    // ============ 评论模块 (4xxxx) ============
    COMMENT_NOT_FOUND(40020, "comment not found", "评论不存在", ErrorType.CLIENT),
    COMMENT_PERMISSION_DENIED(40021, "comment permission denied", "无权操作该评论", ErrorType.CLIENT),

    // ============ 标签模块 (4xxxx) ============
    TAG_NOT_FOUND(40030, "tag not found", "标签不存在", ErrorType.CLIENT),
    TAG_ALREADY_EXISTS(40031, "tag already exists", "标签已存在", ErrorType.CLIENT),
    TAG_CREATE_DENIED(40032, "tag create denied", "无权创建标签", ErrorType.CLIENT);

    private final int code;
    private final String message;
    private final String description;
    private final ErrorType type;

    /**
     * 错误类型枚举
     */
    public enum ErrorType {
        CLIENT, SERVER, SUCCESS
    }

    ErrorCode(int code, String message, String description, ErrorType type) {
        this.code = code;
        this.message = message;
        this.description = description;
        this.type = type;
    }

    public int getCode() { return code; }
    public String getMessage() { return message; }
    public String getDescription() { return description; }
    public ErrorType getType() { return type; }
}