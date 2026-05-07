package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.RefreshTokenDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.UserLoginDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.AuthResponseVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 认证服务接口
 * <p>
 * 职责：用户认证（登录、登出、Token管理）
 * 编排：调用 UserService 验证凭证，调用 AuthenticationManager 管理会话
 * </p>
 */
public interface AuthService {

    /**
     * 用户登录
     * <p>
     * 流程：
     * 1. 调用 UserService.validateCredentials() 验证账号密码
     * 2. 调用 AuthenticationManager.login() 创建会话/Token
     * 3. 返回认证结果
     * </p>
     *
     * @param dto      登录请求
     * @param request  HTTP 请求
     * @param response HTTP 响应
     * @return 认证响应
     */
    AuthResponseVO login(UserLoginDTO dto, HttpServletRequest request, HttpServletResponse response);

    /**
     * 用户登出
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     * @return 是否成功
     */
    Boolean logout(HttpServletRequest request, HttpServletResponse response);

    /**
     * 刷新 Token（仅 JWT 模式）
     *
     * @param dto 刷新请求
     * @return 新的认证响应
     */
    AuthResponseVO refreshToken(RefreshTokenDTO dto);

    /**
     * 获取当前登录用户
     *
     * @param request HTTP 请求
     * @return 登录用户信息，未登录返回 null
     */
    LoginUserVO getLoginUser(HttpServletRequest request);

    /**
     * 获取当前认证模式
     *
     * @return SESSION / JWT / HYBRID
     */
    String getAuthMode();

    /**
     * 强制用户下线
     *
     * @param userId 用户 ID
     * @return 是否成功
     */
    Boolean forceLogout(Long userId);
}