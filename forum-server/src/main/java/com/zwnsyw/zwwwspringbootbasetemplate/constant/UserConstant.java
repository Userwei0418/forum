package com.zwnsyw.zwwwspringbootbasetemplate.constant;

/**
 * 用户常量
 */
public interface UserConstant {

    /**
     * 用户登录态键
     */
    String USER_LOGIN_STATE = "user_login";

    // ==================== 角色编码 ====================

    /**
     * 普通用户角色
     */
    String USER_ROLE = "user";

    /**
     * VIP 用户角色
     */
    String VIP_ROLE = "vip";

    /**
     * 管理员角色
     */
    String ADMIN_ROLE = "admin";

    /**
     * 认证用户角色
     */
    String VERIFIED_ROLE = "verified";

    /**
     * 校友/教师角色
     */
    String ALUMNI_ROLE = "alumni";

    /**
     * 版主角色
     */
    String MODERATOR_ROLE = "moderator";

    // ==================== 特殊权限 ====================

    /**
     * 超级权限（拥有此权限即拥有所有权限）
     */
    String SUPER_PERMISSION = "*:*:*";
}