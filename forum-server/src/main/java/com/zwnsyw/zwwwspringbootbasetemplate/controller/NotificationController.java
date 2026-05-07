package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Notification;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notification")
@RequiredArgsConstructor
@Tag(name = "通知模块", description = "通知中心接口")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/page")
    @Operation(summary = "通知列表", description = "获取当前用户的通知列表")
    public BaseResponse<IPage<Notification>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = SecurityUtils.requireUserId();
        return ResultUtils.success(notificationService.pageByUser(userId, page, pageSize));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "未读计数", description = "获取当前用户的未读通知数量")
    public BaseResponse<Long> unreadCount() {
        Long userId = SecurityUtils.requireUserId();
        return ResultUtils.success(notificationService.unreadCount(userId));
    }

    @PostMapping("/read/{id}")
    @Operation(summary = "标记已读", description = "标记单条通知为已读")
    public BaseResponse<?> markRead(@PathVariable Long id) {
        Long userId = SecurityUtils.requireUserId();
        notificationService.markRead(id, userId);
        return ResultUtils.success();
    }

    @PostMapping("/read-all")
    @Operation(summary = "全部已读", description = "标记所有通知为已读")
    public BaseResponse<?> markAllRead() {
        Long userId = SecurityUtils.requireUserId();
        notificationService.markAllRead(userId);
        return ResultUtils.success();
    }
}
