package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.BusinessException;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserRoleMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.VerificationRequestMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.VerificationApplyDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.VerificationReviewDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Role;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserRole;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.VerificationRequest;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.VerificationRequestVO;
import com.zwnsyw.zwwwspringbootbasetemplate.service.NotificationService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PermissionCacheService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.RoleService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.VerificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class VerificationServiceImpl implements VerificationService {

    private final VerificationRequestMapper requestMapper;
    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleService roleService;
    private final PermissionCacheService permissionCacheService;
    private final NotificationService notificationService;

    public VerificationServiceImpl(VerificationRequestMapper requestMapper,
                                    UserMapper userMapper,
                                    UserRoleMapper userRoleMapper,
                                    RoleService roleService,
                                    PermissionCacheService permissionCacheService,
                                    NotificationService notificationService) {
        this.requestMapper = requestMapper;
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleService = roleService;
        this.permissionCacheService = permissionCacheService;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public void apply(Long userId, VerificationApplyDTO dto) {
        long count = requestMapper.selectCount(new LambdaQueryWrapper<VerificationRequest>()
                .eq(VerificationRequest::getUserId, userId)
                .eq(VerificationRequest::getStatus, "PENDING"));
        if (count > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "你已有一个待审核的申请，请等待审核结果");
        }

        VerificationRequest req = new VerificationRequest();
        req.setUserId(userId);
        req.setRequestType(dto.getRequestType());
        req.setRealName(dto.getRealName());
        req.setCampusEmail(dto.getCampusEmail());
        req.setStudentId(dto.getStudentId());
        req.setReason(dto.getReason());
        req.setStatus("PENDING");
        requestMapper.insert(req);
    }

    @Override
    public VerificationRequestVO getMyRequest(Long userId) {
        VerificationRequest req = requestMapper.selectOne(new LambdaQueryWrapper<VerificationRequest>()
                .eq(VerificationRequest::getUserId, userId)
                .orderByDesc(VerificationRequest::getCreateTime)
                .last("LIMIT 1"));
        if (req == null) return null;

        User user = userMapper.selectById(userId);
        VerificationRequestVO vo = toVO(req, user);
        return vo;
    }

    @Override
    public IPage<VerificationRequestVO> pageQuery(int page, int pageSize, String status) {
        Page<VerificationRequest> pg = new Page<>(page, pageSize);
        LambdaQueryWrapper<VerificationRequest> qw = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            qw.eq(VerificationRequest::getStatus, status);
        }
        qw.orderByDesc(VerificationRequest::getCreateTime);
        IPage<VerificationRequest> result = requestMapper.selectPage(pg, qw);

        return result.convert(r -> {
            User user = userMapper.selectById(r.getUserId());
            return toVO(r, user);
        });
    }

    @Override
    @Transactional
    public void review(VerificationReviewDTO dto, Long reviewerId) {
        VerificationRequest req = requestMapper.selectById(dto.getRequestId());
        if (req == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "申请不存在");
        }
        if (!"PENDING".equals(req.getStatus())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "该申请已处理");
        }

        req.setStatus(dto.getStatus());
        req.setReviewerId(reviewerId);
        req.setReviewNote(dto.getReviewNote());
        requestMapper.updateById(req);

        if ("APPROVED".equals(dto.getStatus())) {
            grantRole(req.getUserId(), req.getRequestType());
            notificationService.create(req.getUserId(), reviewerId, "SYSTEM",
                    req.getId(), "VERIFICATION",
                    req.getRequestType().equals("VERIFIED")
                            ? "恭喜！你的校园认证已通过，你现在是认证用户了"
                            : "恭喜！你的校友/教师认证已通过");
        } else {
            notificationService.create(req.getUserId(), reviewerId, "SYSTEM",
                    req.getId(), "VERIFICATION",
                    "你的身份认证申请未通过" +
                            (dto.getReviewNote() != null ? "，原因：" + dto.getReviewNote() : ""));
        }
    }

    private void grantRole(Long userId, String requestType) {
        String roleCode = "VERIFIED".equals(requestType) ? "verified" : "alumni";
        Role role = roleService.listByRoleCodes(Arrays.asList(roleCode))
                .stream().findFirst().orElse(null);
        if (role == null) return;

        Long count = userRoleMapper.selectCount(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, userId)
                .eq(UserRole::getRoleId, role.getId()));
        if (count == 0) {
            UserRole ur = new UserRole();
            ur.setUserId(userId);
            ur.setRoleId(role.getId());
            userRoleMapper.insert(ur);
            permissionCacheService.clearUserCache(userId);
        }
    }

    private VerificationRequestVO toVO(VerificationRequest r, User user) {
        VerificationRequestVO vo = new VerificationRequestVO();
        vo.setId(r.getId());
        vo.setUserId(r.getUserId());
        vo.setRequestType(r.getRequestType());
        vo.setRealName(r.getRealName());
        vo.setCampusEmail(r.getCampusEmail());
        vo.setStudentId(r.getStudentId());
        vo.setReason(r.getReason());
        vo.setStatus(r.getStatus());
        vo.setReviewerId(r.getReviewerId());
        vo.setReviewNote(r.getReviewNote());
        vo.setCreateTime(r.getCreateTime());
        vo.setUpdateTime(r.getUpdateTime());
        if (user != null) {
            vo.setUserName(user.getUserName());
            vo.setUserAccount(user.getUserAccount());
        }
        return vo;
    }
}
