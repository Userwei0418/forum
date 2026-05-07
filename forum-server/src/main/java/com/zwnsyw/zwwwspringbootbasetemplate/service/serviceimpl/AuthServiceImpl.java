package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.zwnsyw.zwwwspringbootbasetemplate.config.AppProperties;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.BusinessException;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.RefreshTokenDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.UserLoginDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.AuthResponseVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.AuthenticationManager;
import com.zwnsyw.zwwwspringbootbasetemplate.security.context.SecurityContext;
import com.zwnsyw.zwwwspringbootbasetemplate.service.AuthService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 认证服务实现
 * <p>
 * 职责：编排认证流程
 * - 调用 UserService 进行凭证验证
 * - 调用 AuthenticationManager 管理会话/Token
 * </p>
 *
 * @author Zwww
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final AppProperties appProperties;

    @Override
    public AuthResponseVO login(UserLoginDTO dto,
                                HttpServletRequest request,
                                HttpServletResponse response) {
        // 1. 验证凭证（委托给 UserService）
        User user = userService.validateCredentials(dto.getUserAccount(), dto.getUserPassword());

        // 2. 构建登录用户信息
        LoginUserVO loginUserVO = userService.toLoginUserVO(user);

        // 3. 创建会话/Token（委托给 AuthenticationManager）
        AuthenticationManager.AuthResult authResult =
                authenticationManager.login(user, loginUserVO, request, response, false);

        log.info("用户登录成功: {}, 模式: {}", user.getUserAccount(), getAuthMode());

        // 4. 构建响应
        return buildAuthResponse(loginUserVO, authResult);
    }

    @Override
    public Boolean logout(HttpServletRequest request, HttpServletResponse response) {
        LoginUserVO currentUser = SecurityContext.getCurrentUser();
        if (currentUser != null) {
            log.info("用户登出: {}", currentUser.getUserAccount());
        }

        authenticationManager.logout(request, response);
        SecurityContext.clear();
        return true;
    }

    @Override
    public AuthResponseVO refreshToken(RefreshTokenDTO dto) {
        // 检查是否支持 JWT 模式
        if (!appProperties.getAuth().supportsJwt()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "当前认证模式不支持刷新 Token");
        }

        // 委托给 AuthenticationManager 处理
        AuthenticationManager.AuthResult authResult =
                authenticationManager.refreshToken(dto.getRefreshToken());

        if (authResult == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR, "Refresh Token 无效或已过期");
        }

        return buildAuthResponse(authResult.getLoginUser(), authResult);
    }

    @Override
    public LoginUserVO getLoginUser(HttpServletRequest request) {
        return authenticationManager.getLoginUser(request);
    }

    @Override
    public String getAuthMode() {
        return authenticationManager.getCurrentMode().name();
    }

    @Override
    public Boolean forceLogout(Long userId) {
        int count = authenticationManager.forceLogout(userId);
        if (count > 0) {
            log.info("强制用户 {} 下线成功，清除 {} 个会话", userId, count);
        }
        return count > 0;
    }

    // ==================== 私有方法 ====================

    private AuthResponseVO buildAuthResponse(LoginUserVO loginUserVO,
                                             AuthenticationManager.AuthResult authResult) {
        AuthResponseVO responseVO = new AuthResponseVO();
        responseVO.setLoginUser(loginUserVO);
        responseVO.setAuthMode(getAuthMode());

        // JWT 模式设置 Token 信息
        if (authResult.getAccessToken() != null) {
            responseVO.setAccessToken(authResult.getAccessToken());
            responseVO.setRefreshToken(authResult.getRefreshToken());
            responseVO.setExpiresIn(authResult.getExpiresIn());
        }

        return responseVO;
    }
}