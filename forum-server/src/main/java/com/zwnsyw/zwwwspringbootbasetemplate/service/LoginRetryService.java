package com.zwnsyw.zwwwspringbootbasetemplate.service;

/**
 * 登录重试服务接口
 * <p>
 * 用于处理登录失败重试次数限制和账户锁定
 * </p>
 *
 * @author Zwww
 */
public interface LoginRetryService {

    /**
     * 记录登录失败
     *
     * @param userAccount 用户账号
     * @return 剩余重试次数，返回 0 表示已达上限需锁定
     */
    int recordFailure(String userAccount);

    /**
     * 清除登录失败记录（登录成功时调用）
     *
     * @param userAccount 用户账号
     */
    void clearFailure(String userAccount);

    /**
     * 检查账户是否被锁定
     *
     * @param userAccount 用户账号
     * @return 是否锁定
     */
    boolean isLocked(String userAccount);

    /**
     * 获取剩余锁定时间（秒）
     *
     * @param userAccount 用户账号
     * @return 剩余锁定秒数，未锁定返回 0
     */
    long getRemainingLockSeconds(String userAccount);

    /**
     * 手动解锁账户（管理员操作）
     *
     * @param userAccount 用户账号
     */
    void unlock(String userAccount);
}