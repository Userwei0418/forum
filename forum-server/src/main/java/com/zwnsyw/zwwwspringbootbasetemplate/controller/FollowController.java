package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.Anonymous;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.FollowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/follow")
@RequiredArgsConstructor
@Tag(name = "关注模块", description = "关注用户/标签/板块接口")
public class FollowController {

    private final FollowService followService;

    @PostMapping("/toggle")
    @Operation(summary = "关注/取消关注", description = "切换关注状态")
    public BaseResponse<Map<String, Object>> toggleFollow(
            @RequestParam Long followingId,
            @RequestParam String followType) {
        Long userId = SecurityUtils.requireUserId();
        boolean following = followService.toggleFollow(userId, followingId, followType);
        Map<String, Object> result = new HashMap<>();
        result.put("following", following);
        return ResultUtils.success(result);
    }

    @Anonymous
    @GetMapping("/status")
    @Operation(summary = "查询关注状态", description = "查询当前用户是否已关注")
    public BaseResponse<Map<String, Object>> isFollowing(
            @RequestParam Long followingId,
            @RequestParam String followType) {
        Long userId = SecurityUtils.getUserId();
        boolean following = followService.isFollowing(userId, followingId, followType);
        Map<String, Object> result = new HashMap<>();
        result.put("following", following);
        return ResultUtils.success(result);
    }

    @Anonymous
    @GetMapping("/following/{userId}")
    @Operation(summary = "关注列表", description = "获取用户的关注列表")
    public BaseResponse<?> getFollowing(
            @PathVariable Long userId,
            @RequestParam(required = false) String followType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ResultUtils.success(followService.getFollowing(userId, followType, page, pageSize));
    }

    @Anonymous
    @GetMapping("/followers/{userId}")
    @Operation(summary = "粉丝列表", description = "获取用户的粉丝列表")
    public BaseResponse<?> getFollowers(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ResultUtils.success(followService.getFollowers(userId, page, pageSize));
    }

    @Anonymous
    @GetMapping("/counts/{userId}")
    @Operation(summary = "关注/粉丝计数", description = "获取用户的关注数和粉丝数")
    public BaseResponse<Map<String, Object>> getCounts(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("followingCount", followService.getFollowingCount(userId, null));
        result.put("followerCount", followService.getFollowerCount(userId));
        return ResultUtils.success(result);
    }
}
