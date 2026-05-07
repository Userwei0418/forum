package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.RefreshTokenDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.UserLoginDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.AuthResponseVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.Anonymous;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresPermission;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 认证控制器
 * <p>
 * 职责：用户认证相关接口（登录、登出、Token刷新、获取当前用户）
 * </p>
 *
 * @author Zwww
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "认证模块", description = "用户登录、登出、Token 刷新等认证相关接口")
public class AuthController {

    private final AuthService authService;

    // ==================== 公开接口 ====================

    /**
     * 用户登录
     */
    @Anonymous
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "通过账号密码登录，根据认证模式返回 Session 或 Token")
    public BaseResponse<AuthResponseVO> login(
            @RequestBody @Validated UserLoginDTO dto,
            HttpServletRequest request,
            HttpServletResponse response) {
        AuthResponseVO authResponse = authService.login(dto, request, response);
        return ResultUtils.success(authResponse);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "清除登录状态（Session 或 Token）")
    public BaseResponse<Boolean> logout(
            HttpServletRequest request,
            HttpServletResponse response) {
        Boolean result = authService.logout(request, response);
        return ResultUtils.success(result);
    }

    /**
     * 刷新 Token（仅 JWT 模式）
     */
    @Anonymous
    @PostMapping("/refresh")
    @Operation(summary = "刷新 Token", description = "使用 Refresh Token 获取新的 Access Token（仅 JWT 模式）")
    public BaseResponse<AuthResponseVO> refreshToken(
            @RequestBody @Validated RefreshTokenDTO dto) {
        AuthResponseVO authResponse = authService.refreshToken(dto);
        return ResultUtils.success(authResponse);
    }

    // ==================== 需登录接口 ====================

    /**
     * 获取当前登录用户信息（含角色权限）
     * <p>
     * 这是认证相关的接口，返回当前会话中的用户信息
     * 如需获取数据库最新信息，请使用 /user/current
     * </p>
     */
    @GetMapping("/me")
    @Operation(summary = "获取当前登录用户", description = "获取当前登录用户的详细信息（包含角色和权限）")
    public BaseResponse<LoginUserVO> getCurrentUser() {
        LoginUserVO loginUser = SecurityUtils.requireLoginUser();
        return ResultUtils.success(loginUser);
    }

    /**
     * 获取当前认证模式
     */
    @Anonymous
    @GetMapping("/mode")
    @Operation(summary = "获取认证模式", description = "获取当前系统配置的认证模式：SESSION / JWT / HYBRID")
    public BaseResponse<String> getAuthMode() {
        String mode = authService.getAuthMode();
        return ResultUtils.success(mode);
    }

    // ==================== 管理员接口 ====================

    /**
     * 强制用户下线（管理员）
     */
    @RequiresPermission("user:force:logout")
    @PostMapping("/force-logout/{userId}")
    @Operation(summary = "强制用户下线", description = "管理员强制指定用户下线")
    public BaseResponse<Boolean> forceLogout(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        Boolean result = authService.forceLogout(userId);
        return ResultUtils.success(result);
    }
}