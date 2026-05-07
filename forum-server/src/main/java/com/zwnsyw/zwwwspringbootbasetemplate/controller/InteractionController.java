package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.Anonymous;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.InteractionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/interaction")
@RequiredArgsConstructor
@Tag(name = "互动模块", description = "点赞、收藏接口")
public class InteractionController {

    private final InteractionService interactionService;

    @PostMapping("/like")
    @Operation(summary = "点赞/取消点赞", description = "切换点赞状态：点赞则计数+1，取消则-1")
    public BaseResponse<Map<String, Object>> toggleLike(
            @RequestParam Long targetId,
            @RequestParam String targetType) {
        Long userId = SecurityUtils.requireUserId();
        boolean liked = interactionService.toggleLike(userId, targetId, targetType);
        Map<String, Object> result = new HashMap<>();
        result.put("liked", liked);
        return ResultUtils.success(result);
    }

    @Anonymous
    @GetMapping("/like/status")
    @Operation(summary = "查询点赞状态", description = "查询当前用户是否已点赞")
    public BaseResponse<Map<String, Object>> isLiked(
            @RequestParam Long targetId,
            @RequestParam String targetType) {
        Long userId = SecurityUtils.getUserId();
        boolean liked = interactionService.isLiked(userId, targetId, targetType);
        Map<String, Object> result = new HashMap<>();
        result.put("liked", liked);
        return ResultUtils.success(result);
    }

    @PostMapping("/favorite")
    @Operation(summary = "收藏/取消收藏", description = "切换收藏状态")
    public BaseResponse<Map<String, Object>> toggleFavorite(@RequestParam Long postId) {
        Long userId = SecurityUtils.requireUserId();
        boolean favorited = interactionService.toggleFavorite(userId, postId);
        Map<String, Object> result = new HashMap<>();
        result.put("favorited", favorited);
        return ResultUtils.success(result);
    }

    @Anonymous
    @GetMapping("/favorite/status")
    @Operation(summary = "查询收藏状态", description = "查询当前用户是否已收藏")
    public BaseResponse<Map<String, Object>> isFavorited(@RequestParam Long postId) {
        Long userId = SecurityUtils.getUserId();
        boolean favorited = interactionService.isFavorited(userId, postId);
        Map<String, Object> result = new HashMap<>();
        result.put("favorited", favorited);
        return ResultUtils.success(result);
    }

    @GetMapping("/favorites")
    @Operation(summary = "收藏列表", description = "获取当前用户收藏的帖子列表")
    public BaseResponse<?> getFavorites(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = SecurityUtils.requireUserId();
        return ResultUtils.success(interactionService.getFavoritePosts(userId, page, pageSize));
    }
}
