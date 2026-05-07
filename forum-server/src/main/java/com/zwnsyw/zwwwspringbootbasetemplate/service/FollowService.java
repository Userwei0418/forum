package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserFollow;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.UserVO;

import java.util.List;

public interface FollowService extends IService<UserFollow> {

    boolean toggleFollow(Long followerId, Long followingId, String followType);

    boolean isFollowing(Long followerId, Long followingId, String followType);

    List<UserVO> getFollowing(Long userId, String followType, int page, int pageSize);

    List<UserVO> getFollowers(Long userId, int page, int pageSize);

    long getFollowingCount(Long userId, String followType);

    long getFollowerCount(Long userId);
}
