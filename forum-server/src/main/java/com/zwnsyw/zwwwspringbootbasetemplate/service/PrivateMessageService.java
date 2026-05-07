package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.PrivateMessage;

import java.util.List;

public interface PrivateMessageService extends IService<PrivateMessage> {

    PrivateMessage send(Long senderId, Long receiverId, String content);

    IPage<PrivateMessage> getMessages(Long userId, Long otherUserId, int page, int pageSize);

    List<Long> getConversationUsers(Long userId);

    void markConversationRead(Long userId, Long otherUserId);

    long getUnreadCount(Long userId);
}
