package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.PageResult;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.*;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.InviteStatisticsVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.InviteUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.UserProfileVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.UserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.Anonymous;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresPermission;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresRole;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.CommentService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PostService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PermissionCacheService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.UserService;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zwnsyw.zwwwspringbootbasetemplate.validation.groups.UpdateGroup;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 * <p>
 * 职责：用户业务接口（注册、信息管理、邀请等）
 * 不包含：登录认证接口（在 AuthController）
 * </p>
 *
 * @author Zwww
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "用户模块", description = "用户注册、信息管理、邀请等接口")
public class UserController {

    private final UserService userService;
    private final PostService postService;
    private final CommentService commentService;
    private final PermissionCacheService permissionCacheService;

    // ==================== 公开接口 ====================

    /**
     * 用户注册
     */
    @Anonymous
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "通过账号密码注册新用户")
    public BaseResponse<Long> register(@RequestBody @Validated UserRegisterDTO dto) {
        Long userId = userService.register(dto);
        return ResultUtils.success(userId);
    }

    /**
     * 根据ID获取用户信息（公开接口）
     */
    @Anonymous
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取用户", description = "获取指定用户的公开信息")
    public BaseResponse<UserVO> getUserById(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        UserVO userVO = userService.getUserVOById(id);
        return ResultUtils.success(userVO);
    }

    @Anonymous
    @GetMapping("/{id}/profile")
    @Operation(summary = "获取用户主页", description = "获取用户公开信息+发帖/评论/获赞统计")
    public BaseResponse<UserProfileVO> getUserProfile(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return ResultUtils.error(com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode.USER_NOT_FOUND);
        }
        UserProfileVO vo = new UserProfileVO();
        vo.setId(user.getId());
        vo.setUserName(user.getUserName());
        vo.setUserAvatar(user.getUserAvatar());
        vo.setUserProfile(user.getUserProfile());
        vo.setUserGender(user.getUserGender());
        vo.setCreateTime(user.getCreateTime());

        int postCount = (int) postService.count(
                new LambdaQueryWrapper<com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post>()
                        .eq(com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post::getUserId, id)
                        .eq(com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post::getIsDelete, 0));
        int commentCount = (int) commentService.count(
                new LambdaQueryWrapper<com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Comment>()
                        .eq(com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Comment::getUserId, id)
                        .eq(com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Comment::getIsDelete, 0));
        int likeReceived = postService.list(
                new LambdaQueryWrapper<com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post>()
                        .eq(com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post::getUserId, id)
                        .eq(com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post::getIsDelete, 0))
                .stream().mapToInt(p -> p.getLikeCount() != null ? p.getLikeCount() : 0).sum();

        java.util.Set<String> roles = permissionCacheService.getRoles(id);
        vo.setRoles(roles != null ? new java.util.ArrayList<>(roles) : java.util.Collections.emptyList());
        vo.setPostCount(postCount);
        vo.setCommentCount(commentCount);
        vo.setLikeReceivedCount(likeReceived);
        return ResultUtils.success(vo);
    }

    // ==================== 需登录接口 ====================

    /**
     * 获取当前登录用户（从数据库实时查询）
     * <p>
     * 与 /auth/me 的区别：
     * - /auth/me: 返回会话中缓存的用户信息（含角色权限）
     * - /user/current: 从数据库实时查询最新信息（公开信息）
     * </p>
     */
    @GetMapping("/current")
    @Operation(summary = "获取当前用户信息", description = "从数据库实时查询当前登录用户的最新信息")
    public BaseResponse<UserVO> getCurrentUser() {
        Long userId = SecurityUtils.requireUserId();
        UserVO userVO = userService.getUserVOById(userId);
        return ResultUtils.success(userVO);
    }

    /**
     * 更新用户信息
     */
    @PostMapping("/update")
    @Operation(summary = "更新用户信息", description = "更新当前登录用户或指定用户的信息（管理员）")
    public BaseResponse<Boolean> update(
            @RequestBody @Validated(UpdateGroup.class) UserUpdateDTO dto) {
        Boolean result = userService.updateUser(dto);
        return ResultUtils.success(result);
    }

    /**
     * 获取邀请统计信息
     */
    @GetMapping("/invite/statistics")
    @Operation(summary = "邀请统计", description = "获取邀请统计信息")
    public BaseResponse<InviteStatisticsVO> getInviteStatistics() {
        Long userId = SecurityUtils.requireUserId();
        InviteStatisticsVO vo = userService.getInviteStatistics(userId);
        return ResultUtils.success(vo);
    }

    /**
     * 分页获取邀请用户列表
     */
    @GetMapping("/invite/list")
    @Operation(summary = "邀请用户列表", description = "分页获取邀请用户列表")
    public BaseResponse<PageResult<InviteUserVO>> getInviteUserPage(InviteQueryDTO dto) {
        Long userId = SecurityUtils.requireUserId();
        PageResult<InviteUserVO> pageResult = userService.getInviteUserPage(userId, dto);
        return ResultUtils.success(pageResult);
    }

    /**
     * 获取我的邀请码
     */
    @GetMapping("/invite/my-code")
    @Operation(summary = "获取我的邀请码", description = "获取我的邀请码")
    public BaseResponse<String> getMyInviteCode() {
        Long userId = SecurityUtils.requireUserId();
        User user = userService.getById(userId);
        return ResultUtils.success(user.getShareCode());
    }

    // ==================== 管理员接口 ====================

    /**
     * 分页查询用户列表（管理员）
     */
    @RequiresRole("admin")
    @PostMapping("/admin/page")
    @Operation(summary = "分页查询用户列表", description = "管理员分页查询所有用户，支持模糊搜索")
    public BaseResponse<IPage<UserVO>> pageUsers(@RequestBody @Validated UserPageQueryDTO dto) {
        IPage<UserVO> page = userService.pageUsers(dto);
        return ResultUtils.success(page);
    }

    /**
     * 更新用户状态（管理员）
     */
    @RequiresPermission("user:status:update")
    @PostMapping("/admin/status")
    @Operation(summary = "更新用户状态", description = "管理员启用/禁用用户账号")
    public BaseResponse<Boolean> updateUserStatus(@RequestBody @Validated UserStatusUpdateDTO dto) {
        Boolean result = userService.updateUserStatus(dto);
        return ResultUtils.success(result);
    }

    /**
     * 删除用户（管理员）
     */
    @RequiresPermission("user:delete")
    @DeleteMapping("/admin/{userId}")
    @Operation(summary = "删除用户", description = "管理员逻辑删除用户")
    public BaseResponse<Boolean> deleteUser(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        Boolean result = userService.deleteUser(userId);
        return ResultUtils.success(result);
    }

    /**
     * 重置用户密码（管理员）
     */
    @RequiresPermission("user:password:reset")
    @PostMapping("/admin/reset-password/{userId}")
    @Operation(summary = "重置用户密码", description = "管理员将用户密码重置为默认密码")
    public BaseResponse<Boolean> resetPassword(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        Boolean result = userService.resetPassword(userId);
        return ResultUtils.success(result);
    }

    /**
     * 设置用户角色（管理员）
     */
    @RequiresPermission("user:role:update")
    @PostMapping("/admin/roles")
    @Operation(summary = "设置用户角色", description = "管理员设置用户的角色列表")
    public BaseResponse<Boolean> updateUserRoles(@RequestBody @Validated UserRoleUpdateDTO dto) {
        Boolean result = userService.updateUserRoles(dto);
        return ResultUtils.success(result);
    }

    /**
     * 解锁用户账户（管理员）
     */
    @RequiresPermission("user:unlock")
    @PostMapping("/admin/unlock/{userId}")
    @Operation(summary = "解锁用户账户", description = "管理员解锁因密码错误次数过多而被锁定的用户")
    public BaseResponse<Boolean> unlockUser(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        Boolean result = userService.unlockUser(userId);
        return ResultUtils.success(result);
    }

    /**
     * 核弹封禁用户（管理员）：禁用+清空帖子+清空评论+重置昵称头像
     */
    @RequiresPermission("user:delete")
    @PostMapping("/admin/nuke/{userId}")
    @Operation(summary = "核弹封禁用户", description = "管理员封禁并清空该用户的所有帖子和评论，重置昵称头像")
    public BaseResponse<Boolean> nukeUser(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        Boolean result = userService.nukeUser(userId);
        return ResultUtils.success(result);
    }
}