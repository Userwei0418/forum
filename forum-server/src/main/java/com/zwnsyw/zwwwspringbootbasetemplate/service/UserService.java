package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.PageResult;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.*;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.InviteStatisticsVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.InviteUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.UserVO;

/**
 * 用户服务接口
 * <p>
 * 职责：用户业务逻辑（注册、信息管理、邀请等）
 * 不包含：登录认证逻辑（由 AuthService 负责）
 * </p>
 */
public interface UserService extends IService<User> {

    // ==================== 用户注册 ====================

    /**
     * 用户注册
     *
     * @param dto 注册请求
     * @return 用户ID
     */
    Long register(UserRegisterDTO dto);

    // ==================== 用户查询 ====================

    /**
     * 根据账号查询用户
     *
     * @param userAccount 用户账号
     * @return 用户实体（含密码等敏感信息）
     */
    User getByUserAccount(String userAccount);

    /**
     * 检查账号是否存在
     *
     * @param userAccount 用户账号
     * @return true-存在
     */
    boolean existsByUserAccount(String userAccount);

    /**
     * 根据ID获取用户VO（公开信息）
     *
     * @param id 用户ID
     * @return 用户VO
     */
    UserVO getUserVOById(Long id);

    /**
     * 根据ID获取登录用户VO（含角色权限）
     *
     * @param userId 用户ID
     * @return 登录用户VO
     */
    LoginUserVO getLoginUserVOById(Long userId);

    /**
     * 将用户实体转换为登录用户VO
     *
     * @param user 用户实体
     * @return 登录用户VO
     */
    LoginUserVO toLoginUserVO(User user);

    // ==================== 凭证验证（供 AuthService 调用） ====================

    /**
     * 验证用户凭证（账号密码）
     * <p>
     * 此方法仅验证凭证，不创建会话。认证流程由 AuthService 统一编排。
     * </p>
     *
     * @param userAccount  用户账号
     * @param userPassword 用户密码（明文）
     * @return 验证通过返回用户实体，失败抛出异常
     */
    User validateCredentials(String userAccount, String userPassword);

    // ==================== 用户信息更新 ====================

    /**
     * 更新用户信息
     *
     * @param dto 更新请求
     * @return 是否成功
     */
    Boolean updateUser(UserUpdateDTO dto);

    // ==================== 邀请相关 ====================

    /**
     * 获取邀请统计信息
     *
     * @param userId 用户ID
     * @return 邀请统计
     */
    InviteStatisticsVO getInviteStatistics(Long userId);

    /**
     * 分页获取邀请用户列表
     *
     * @param userId 用户ID
     * @param dto    查询参数
     * @return 分页结果
     */
    PageResult<InviteUserVO> getInviteUserPage(Long userId, InviteQueryDTO dto);

    // ==================== 管理员功能 ====================

    /**
     * 分页查询用户列表
     */
    IPage<UserVO> pageUsers(UserPageQueryDTO dto);

    /**
     * 更新用户状态
     */
    Boolean updateUserStatus(UserStatusUpdateDTO dto);

    /**
     * 删除用户
     */
    Boolean deleteUser(Long userId);

    /**
     * 重置用户密码
     */
    Boolean resetPassword(Long userId);

    /**
     * 更新用户角色
     */
    Boolean updateUserRoles(UserRoleUpdateDTO dto);

    /**
     * 解锁用户账户
     */
    Boolean unlockUser(Long userId);

    /**
     * 核弹封禁：禁用用户 + 清空所有帖子/评论 + 重置昵称头像
     */
    Boolean nukeUser(Long userId);
}