package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.PrivateMessage;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PrivateMessageService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
@Tag(name = "私信模块", description = "私信发送与查询接口")
public class PrivateMessageController {

    private final PrivateMessageService privateMessageService;
    private final UserService userService;

    @PostMapping("/send")
    @Operation(summary = "发送私信", description = "向指定用户发送私信")
    public BaseResponse<Map<String, Object>> send(@RequestParam Long receiverId, @RequestParam String content) {
        Long userId = SecurityUtils.requireUserId();
        PrivateMessage msg = privateMessageService.send(userId, receiverId, content);
        Map<String, Object> data = new HashMap<>();
        data.put("id", msg.getId());
        data.put("receiverId", msg.getReceiverId());
        return ResultUtils.success(data);
    }

    @GetMapping("/conversation/{otherUserId}")
    @Operation(summary = "对话消息", description = "获取与指定用户的对话记录")
    public BaseResponse<IPage<PrivateMessage>> conversation(
            @PathVariable Long otherUserId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = SecurityUtils.requireUserId();
        return ResultUtils.success(privateMessageService.getMessages(userId, otherUserId, page, pageSize));
    }

    @GetMapping("/contacts")
    @Operation(summary = "联系人列表", description = "获取所有对话过的用户信息列表")
    public BaseResponse<List<Map<String, Object>>> contacts() {
        Long userId = SecurityUtils.requireUserId();
        List<Long> ids = privateMessageService.getConversationUsers(userId);
        if (ids == null || ids.isEmpty()) {
            return ResultUtils.success(Collections.emptyList());
        }
        List<User> users = userService.listByIds(ids);
        List<Map<String, Object>> result = users.stream().map(u -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId());
            m.put("userName", u.getUserName());
            m.put("userAvatar", u.getUserAvatar());
            return m;
        }).collect(Collectors.toList());
        return ResultUtils.success(result);
    }

    @PostMapping("/read/{otherUserId}")
    @Operation(summary = "标记对话已读", description = "将某用户发来的所有未读消息标记为已读")
    public BaseResponse<?> markRead(@PathVariable Long otherUserId) {
        Long userId = SecurityUtils.requireUserId();
        privateMessageService.markConversationRead(userId, otherUserId);
        return ResultUtils.success();
    }

    @GetMapping("/unread-count")
    @Operation(summary = "未读私信数", description = "获取当前用户未读私信数量")
    public BaseResponse<Long> unreadCount() {
        Long userId = SecurityUtils.requireUserId();
        return ResultUtils.success(privateMessageService.getUnreadCount(userId));
    }
}
