package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserFollowMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserFollow;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.UserVO;
import com.zwnsyw.zwwwspringbootbasetemplate.service.FollowService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.NotificationService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FollowServiceImpl extends ServiceImpl<UserFollowMapper, UserFollow> implements FollowService {

    private final UserMapper userMapper;
    private final NotificationService notificationService;

    public FollowServiceImpl(UserMapper userMapper, NotificationService notificationService) {
        this.userMapper = userMapper;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public boolean toggleFollow(Long followerId, Long followingId, String followType) {
        LambdaQueryWrapper<UserFollow> qw = new LambdaQueryWrapper<>();
        qw.eq(UserFollow::getFollowerId, followerId)
          .eq(UserFollow::getFollowingId, followingId)
          .eq(UserFollow::getFollowType, followType);
        UserFollow existing = this.getOne(qw);
        if (existing != null) {
            this.removeById(existing.getId());
            return false;
        }
        UserFollow f = new UserFollow();
        f.setFollowerId(followerId);
        f.setFollowingId(followingId);
        f.setFollowType(followType);
        this.save(f);
        if ("USER".equals(followType)) {
            notificationService.create(followingId, followerId, "FOLLOW",
                    followerId, "USER", "关注了你");
        }
        return true;
    }

    @Override
    public boolean isFollowing(Long followerId, Long followingId, String followType) {
        if (followerId == null) return false;
        return this.count(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followerId)
                .eq(UserFollow::getFollowingId, followingId)
                .eq(UserFollow::getFollowType, followType)) > 0;
    }

    @Override
    public List<UserVO> getFollowing(Long userId, String followType, int page, int pageSize) {
        Page<UserFollow> pg = new Page<>(page, pageSize);
        List<Long> ids = this.page(pg, new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFollowerId, userId)
                        .eq(followType != null, UserFollow::getFollowType, followType)
                        .orderByDesc(UserFollow::getCreateTime))
                .getRecords().stream().map(UserFollow::getFollowingId).collect(Collectors.toList());
        if (ids.isEmpty()) return Collections.emptyList();
        return userMapper.selectBatchIds(ids).stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<UserVO> getFollowers(Long userId, int page, int pageSize) {
        Page<UserFollow> pg = new Page<>(page, pageSize);
        List<Long> ids = this.page(pg, new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFollowingId, userId)
                        .eq(UserFollow::getFollowType, "USER")
                        .orderByDesc(UserFollow::getCreateTime))
                .getRecords().stream().map(UserFollow::getFollowerId).collect(Collectors.toList());
        if (ids.isEmpty()) return Collections.emptyList();
        return userMapper.selectBatchIds(ids).stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public long getFollowingCount(Long userId, String followType) {
        return this.count(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, userId)
                .eq(followType != null, UserFollow::getFollowType, followType));
    }

    @Override
    public long getFollowerCount(Long userId) {
        return this.count(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowingId, userId)
                .eq(UserFollow::getFollowType, "USER"));
    }

    private UserVO toVO(User u) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(u, vo);
        return vo;
    }
}
