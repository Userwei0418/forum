package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Comment;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.PageResult;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.BusinessException;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ThrowUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserRoleMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.*;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Role;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserRole;
import com.zwnsyw.zwwwspringbootbasetemplate.model.enums.UserGenderEnum;
import com.zwnsyw.zwwwspringbootbasetemplate.model.enums.UserStatusEnum;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.InviteStatisticsVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.InviteUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.UserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.CommentService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.LoginRetryService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.NotificationService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PermissionCacheService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PostService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.RoleService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.UserService;
import com.zwnsyw.zwwwspringbootbasetemplate.utils.InviteCodeUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.utils.PasswordUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 * <p>
 * 职责：用户业务逻辑
 * 不包含：登录认证逻辑（由 AuthService 负责）
 * </p>
 *
 * @author Zwww
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final String DEFAULT_PASSWORD = "zwwwspringbootbasetemplate";

    private final PasswordUtils passwordUtils;
    private final PermissionCacheService permissionCacheService;
    private final LoginRetryService loginRetryService;
    private final RoleService roleService;
    private final UserRoleMapper userRoleMapper;
    private final PostService postService;
    private final CommentService commentService;
    private final NotificationService notificationService;

    // ==================== 用户注册 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long register(UserRegisterDTO dto) {
        String userAccount = dto.getUserAccount();
        String userPassword = dto.getUserPassword();
        String inviteCode = dto.getShareCode();

        // 账号重复检查
        ThrowUtils.throwIf(
                existsByUserAccount(userAccount),
                ErrorCode.PARAMS_ERROR,
                String.format("账号 '%s' 已被注册", userAccount)
        );

        // 处理邀请码
        Long inviteUserId = resolveInviteUserId(inviteCode);

        // 昵称：用户输入或默认
        String nickname = (dto.getUserName() != null && !dto.getUserName().trim().isEmpty())
                ? dto.getUserName().trim() : ("用户" + System.currentTimeMillis());

        // 生成动态盐并加密密码
        String dynamicSalt = passwordUtils.generateSalt();
        String encryptedPassword = passwordUtils.encrypt(userPassword, dynamicSalt);

        // 生成唯一邀请码
        String shareCode = InviteCodeUtils.generateUnique(this::isShareCodeExist);

        // 创建用户
        User user = User.builder()
                .userAccount(userAccount)
                .userPassword(encryptedPassword)
                .salt(dynamicSalt)
                .userName(nickname)
                .userGender(UserGenderEnum.UNKNOWN.getCode())
                .userStatus(UserStatusEnum.ACTIVE.getCode())
                .shareCode(shareCode)
                .inviteUserId(inviteUserId)
                .build();

        boolean saved = this.save(user);
        ThrowUtils.throwIf(!saved, ErrorCode.DATABASE_ERROR, "注册失败，请稍后重试");

        log.info("用户注册成功，userId: {}, account: {}", user.getId(), userAccount);
        return user.getId();
    }

    // ==================== 用户查询 ====================

    @Override
    public User getByUserAccount(String userAccount) {
        return this.lambdaQuery()
                .eq(User::getUserAccount, userAccount)
                .eq(User::getIsDelete, 0)
                .one();
    }

    @Override
    public boolean existsByUserAccount(String userAccount) {
        return this.lambdaQuery()
                .eq(User::getUserAccount, userAccount)
                .exists();
    }

    @Override
    public UserVO getUserVOById(Long id) {
        ThrowUtils.throwIfNull(id, ErrorCode.PARAMS_ERROR, "用户ID不能为空");

        User user = ThrowUtils.throwIfNull(
                this.getById(id),
                ErrorCode.PARAMS_ERROR,
                String.format("用户 ID=%d 不存在", id)
        );

        return UserVO.fromEntity(user);
    }

    @Override
    public LoginUserVO getLoginUserVOById(Long userId) {
        User user = this.getById(userId);
        if (user == null || user.getIsDelete() == 1) {
            return null;
        }
        return toLoginUserVO(user);
    }

    @Override
    public LoginUserVO toLoginUserVO(User user) {
        if (user == null) {
            return null;
        }

        // 从权限缓存服务加载用户角色和权限
        Long userId = user.getId();
        Set<String> roles = permissionCacheService.getRoles(userId);
        Set<String> permissions = permissionCacheService.getPermissions(userId);

        return LoginUserVO.fromEntity(user, roles, permissions);
    }

    // ==================== 凭证验证 ====================

    @Override
    public User validateCredentials(String userAccount, String userPassword) {
        // 查找用户
        User user = getByUserAccount(userAccount);
        if (user == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户名或密码错误");
        }

        // 验证密码
        if (!passwordUtils.verify(userPassword, user.getSalt(), user.getUserPassword())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户名或密码错误");
        }

        // 检查账户状态
        if (UserStatusEnum.DISABLED.getCode().equals(user.getUserStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "账户已被禁用");
        }

        if (UserStatusEnum.LOCKED.getCode().equals(user.getUserStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "账户已被锁定");
        }

        return user;
    }

    // ==================== 用户信息更新 ====================

    @Override
    public Boolean updateUser(UserUpdateDTO dto) {
        Long targetUserId = dto.getId();
        Long operatorId = SecurityUtils.requireUserId();

        SecurityUtils.checkSelfOrAdmin(targetUserId);

        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(User::getId, targetUserId)
                .eq(User::getIsDelete, 0);

        // 只更新非空字段
        if (dto.getUserName() != null) wrapper.set(User::getUserName, dto.getUserName());
        if (dto.getUserGender() != null) wrapper.set(User::getUserGender, dto.getUserGender());
        if (dto.getUserAvatar() != null) wrapper.set(User::getUserAvatar, dto.getUserAvatar());
        if (dto.getUserPhone() != null) wrapper.set(User::getUserPhone, dto.getUserPhone());
        if (dto.getUserEmail() != null) wrapper.set(User::getUserEmail, dto.getUserEmail());
        if (dto.getUserProfile() != null) wrapper.set(User::getUserProfile, dto.getUserProfile());

        boolean updated = this.update(new User(), wrapper);
        ThrowUtils.throwIf(!updated, ErrorCode.DATABASE_ERROR, "更新用户信息失败");

        log.info("用户信息更新成功，targetUserId: {}, operatorId: {}", targetUserId, operatorId);
        return true;
    }

    // ==================== 邀请相关 ====================

    @Override
    public InviteStatisticsVO getInviteStatistics(Long userId) {
        Long totalCount = this.lambdaQuery()
                .eq(User::getInviteUserId, userId)
                .count();

        List<User> inviteUsers = this.lambdaQuery()
                .eq(User::getInviteUserId, userId)
                .orderByDesc(User::getCreateTime)
                .last("LIMIT 10")
                .list();

        List<InviteUserVO> inviteUserVOList = inviteUsers.stream()
                .map(this::convertToInviteUserVO)
                .collect(Collectors.toList());

        InviteStatisticsVO vo = new InviteStatisticsVO();
        vo.setTotalCount(totalCount);
        vo.setInviteUsers(inviteUserVOList);
        return vo;
    }

    @Override
    public PageResult<InviteUserVO> getInviteUserPage(Long userId, InviteQueryDTO dto) {
        Page<User> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        Page<User> userPage = this.lambdaQuery()
                .eq(User::getInviteUserId, userId)
                .orderByDesc(User::getCreateTime)
                .page(page);

        List<InviteUserVO> voList = userPage.getRecords().stream()
                .map(this::convertToInviteUserVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, userPage.getTotal(), dto.getPageNum(), dto.getPageSize());
    }

    // ==================== 管理员功能 ====================

    @Override
    public IPage<UserVO> pageUsers(UserPageQueryDTO dto) {
        Page<User> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .like(StringUtils.isNotBlank(dto.getUserAccount()), User::getUserAccount, dto.getUserAccount())
                .like(StringUtils.isNotBlank(dto.getUserName()), User::getUserName, dto.getUserName())
                .like(StringUtils.isNotBlank(dto.getUserPhone()), User::getUserPhone, dto.getUserPhone())
                .like(StringUtils.isNotBlank(dto.getUserEmail()), User::getUserEmail, dto.getUserEmail())
                .eq(StringUtils.isNotBlank(dto.getUserStatus()), User::getUserStatus, dto.getUserStatus())
                .orderByDesc(User::getCreateTime);

        IPage<User> userPage = this.page(page, queryWrapper);
        return userPage.convert(UserVO::fromEntity);
    }

    @Override
    public Boolean updateUserStatus(UserStatusUpdateDTO dto) {
        Long userId = dto.getUserId();
        String newStatus = dto.getStatus();
        Long operatorId = SecurityUtils.requireUserId();

        ThrowUtils.throwIf(
                !UserStatusEnum.isValid(newStatus),
                ErrorCode.PARAMS_ERROR,
                "无效的状态值"
        );

        ThrowUtils.throwIf(
                userId.equals(operatorId),
                ErrorCode.FORBIDDEN,
                "不能修改自己的状态"
        );

        User user = ThrowUtils.throwIfNull(
                this.getById(userId),
                ErrorCode.PARAMS_ERROR,
                String.format("用户 ID=%d 不存在", userId)
        );

        user.setUserStatus(newStatus);

        // 封禁时长与范围处理
        if (UserStatusEnum.BANNED.getCode().equals(newStatus) && dto.getBanDurationDays() != null && dto.getBanDurationDays() > 0) {
            user.setBanUntil(LocalDateTime.now().plusDays(dto.getBanDurationDays()));
            user.setBanScope(dto.getBanScope() != null ? dto.getBanScope() : "ALL");
        } else if (UserStatusEnum.MUTED_POST.getCode().equals(newStatus) || UserStatusEnum.MUTED_COMMENT.getCode().equals(newStatus)) {
            user.setBanScope(UserStatusEnum.MUTED_POST.getCode().equals(newStatus) ? "POST" : "COMMENT");
            if (dto.getBanDurationDays() != null && dto.getBanDurationDays() > 0) {
                user.setBanUntil(LocalDateTime.now().plusDays(dto.getBanDurationDays()));
            } else {
                user.setBanUntil(null);
            }
        } else {
            user.setBanUntil(null);
            user.setBanScope(null);
        }

        boolean updated = this.updateById(user);
        ThrowUtils.throwIf(!updated, ErrorCode.DATABASE_ERROR, "更新用户状态失败");

        if (UserStatusEnum.ACTIVE.getCode().equals(newStatus)) {
            loginRetryService.unlock(user.getUserAccount());
        }

        // 发送通知给用户
        String notifyMsg = buildBanNotifyMessage(newStatus, dto.getBanDurationDays());
        if (notifyMsg != null) {
            notificationService.create(userId, operatorId, "SYSTEM", userId, "USER_BAN", notifyMsg);
        }

        log.info("管理员 {} 将用户 {} 状态更新为 {}", operatorId, userId, newStatus);
        return true;
    }

    @Override
    public Boolean deleteUser(Long userId) {
        Long operatorId = SecurityUtils.requireUserId();

        ThrowUtils.throwIf(
                userId.equals(operatorId),
                ErrorCode.FORBIDDEN,
                "不能删除自己的账号"
        );

        User user = ThrowUtils.throwIfNull(
                this.getById(userId),
                ErrorCode.PARAMS_ERROR,
                String.format("用户 ID=%d 不存在", userId)
        );

        boolean deleted = this.removeById(userId);
        ThrowUtils.throwIf(!deleted, ErrorCode.DATABASE_ERROR, "删除用户失败");

        permissionCacheService.clearUserCache(userId);

        log.info("管理员 {} 删除用户 {}（{}）", operatorId, userId, user.getUserAccount());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean nukeUser(Long userId) {
        Long operatorId = SecurityUtils.requireUserId();

        ThrowUtils.throwIf(
                userId.equals(operatorId),
                ErrorCode.FORBIDDEN,
                "不能封禁自己的账号"
        );

        User user = ThrowUtils.throwIfNull(
                this.getById(userId),
                ErrorCode.PARAMS_ERROR,
                String.format("用户 ID=%d 不存在", userId)
        );

        // 禁用用户
        user.setUserStatus(UserStatusEnum.DISABLED.getCode());
        user.setUserName("违规用户_" + userId);
        user.setUserAvatar("https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png");
        this.updateById(user);

        // 清空所有帖子
        postService.update(new LambdaUpdateWrapper<Post>()
                .eq(Post::getUserId, userId)
                .eq(Post::getIsDelete, 0)
                .set(Post::getIsDelete, 1));

        // 清空所有评论
        commentService.update(new LambdaUpdateWrapper<Comment>()
                .eq(Comment::getUserId, userId)
                .eq(Comment::getIsDelete, 0)
                .set(Comment::getIsDelete, 1));

        permissionCacheService.clearUserCache(userId);

        log.info("管理员 {} 核弹封禁用户 {}（{}），已清空所有帖子与评论", operatorId, userId, user.getUserAccount());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean resetPassword(Long userId) {
        Long operatorId = SecurityUtils.requireUserId();

        User user = ThrowUtils.throwIfNull(
                this.getById(userId),
                ErrorCode.PARAMS_ERROR,
                String.format("用户 ID=%d 不存在", userId)
        );

        String newSalt = passwordUtils.generateSalt();
        String encryptedPassword = passwordUtils.encrypt(DEFAULT_PASSWORD, newSalt);

        user.setUserPassword(encryptedPassword);
        user.setSalt(newSalt);

        boolean updated = this.updateById(user);
        ThrowUtils.throwIf(!updated, ErrorCode.DATABASE_ERROR, "重置密码失败");

        log.info("管理员 {} 重置用户 {} 的密码", operatorId, userId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUserRoles(UserRoleUpdateDTO dto) {
        Long userId = dto.getUserId();
        List<String> roleCodes = dto.getRoleCodes();
        Long operatorId = SecurityUtils.requireUserId();

        User user = ThrowUtils.throwIfNull(
                this.getById(userId),
                ErrorCode.PARAMS_ERROR,
                String.format("用户 ID=%d 不存在", userId)
        );

        List<Role> roles = roleService.listByRoleCodes(roleCodes);
        ThrowUtils.throwIf(
                roles.size() != roleCodes.size(),
                ErrorCode.PARAMS_ERROR,
                "部分角色编码无效"
        );

        LambdaQueryWrapper<UserRole> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(UserRole::getUserId, userId);
        userRoleMapper.delete(deleteWrapper);

        for (Role role : roles) {
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(role.getId());
            userRoleMapper.insert(userRole);
        }

        permissionCacheService.clearUserCache(userId);

        log.info("管理员 {} 将用户 {} 的角色设置为 {}", operatorId, userId, roleCodes);
        return true;
    }

    @Override
    public Boolean unlockUser(Long userId) {
        Long operatorId = SecurityUtils.requireUserId();

        User user = ThrowUtils.throwIfNull(
                this.getById(userId),
                ErrorCode.PARAMS_ERROR,
                String.format("用户 ID=%d 不存在", userId)
        );

        loginRetryService.unlock(user.getUserAccount());

        if (UserStatusEnum.LOCKED.getCode().equals(user.getUserStatus())) {
            user.setUserStatus(UserStatusEnum.ACTIVE.getCode());
            this.updateById(user);
        }

        log.info("管理员 {} 解锁用户 {}（{}）", operatorId, userId, user.getUserAccount());
        return true;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 解析邀请人ID
     */
    private Long resolveInviteUserId(String inviteCode) {
        if (StrUtil.isBlank(inviteCode)) {
            return null;
        }
        User inviteUser = this.lambdaQuery()
                .eq(User::getShareCode, inviteCode)
                .one();
        return inviteUser != null ? inviteUser.getId() : null;
    }

    /**
     * 检查邀请码是否存在
     */
    private boolean isShareCodeExist(String shareCode) {
        return this.lambdaQuery()
                .eq(User::getShareCode, shareCode)
                .exists();
    }

    /**
     * 转换为邀请用户VO
     */
    private InviteUserVO convertToInviteUserVO(User user) {
        InviteUserVO vo = new InviteUserVO();
        vo.setUserId(user.getId());
        vo.setUserAccount(desensitizeAccount(user.getUserAccount()));
        vo.setUserName(user.getUserName());
        vo.setUserAvatar(user.getUserAvatar());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    /**
     * 账号脱敏
     */
    private String desensitizeAccount(String account) {
        if (StrUtil.isBlank(account) || account.length() < 4) {
            return account;
        }
        int len = account.length();
        if (len <= 6) {
            return account.substring(0, 1) + "***" + account.substring(len - 1);
        }
        return account.substring(0, 3) + "****" + account.substring(len - 4);
    }

    private String buildBanNotifyMessage(String status, Integer durationDays) {
        if (UserStatusEnum.ACTIVE.getCode().equals(status)) {
            return "您的账号已被解除限制，恢复正常使用。请注意遵守社区规范。";
        }
        if (UserStatusEnum.DISABLED.getCode().equals(status)) {
            return "您的账号已被管理员永久封禁。如有疑问，请通过其他渠道联系管理员申诉。";
        }
        if (UserStatusEnum.BANNED.getCode().equals(status)) {
            String duration = durationDays != null ? durationDays + "天" : "一段时间";
            return "您的账号已被管理员封禁" + duration + "，期间无法发帖和评论。请遵守社区规范，到期后将自动解封。";
        }
        if (UserStatusEnum.MUTED_POST.getCode().equals(status)) {
            String duration = durationDays != null ? durationDays + "天" : "永久";
            return "您的发帖权限已被管理员限制（" + duration + "）。期间仍可浏览和评论，到期后将自动恢复。";
        }
        if (UserStatusEnum.MUTED_COMMENT.getCode().equals(status)) {
            String duration = durationDays != null ? durationDays + "天" : "永久";
            return "您的评论权限已被管理员限制（" + duration + "）。期间仍可浏览和发帖，到期后将自动恢复。";
        }
        return null;
    }
}