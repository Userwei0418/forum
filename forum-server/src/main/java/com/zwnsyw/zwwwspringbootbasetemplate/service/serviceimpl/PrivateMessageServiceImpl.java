package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.PrivateMessageMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.PrivateMessage;
import com.zwnsyw.zwwwspringbootbasetemplate.service.NotificationService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PrivateMessageService;
import com.zwnsyw.zwwwspringbootbasetemplate.utils.SensitiveWordFilter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PrivateMessageServiceImpl extends ServiceImpl<PrivateMessageMapper, PrivateMessage> implements PrivateMessageService {

    private final SensitiveWordFilter sensitiveWordFilter;
    private final NotificationService notificationService;

    public PrivateMessageServiceImpl(SensitiveWordFilter sensitiveWordFilter,
                                      NotificationService notificationService) {
        this.sensitiveWordFilter = sensitiveWordFilter;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public PrivateMessage send(Long senderId, Long receiverId, String content) {
        PrivateMessage msg = new PrivateMessage();
        msg.setSenderId(senderId);
        msg.setReceiverId(receiverId);
        msg.setContent(sensitiveWordFilter.filter(content));
        msg.setIsConfirmed(senderId.equals(receiverId) ? 1 : 0);
        msg.setIsRead(0);
        msg.setStatus("NORMAL");
        this.save(msg);

        notificationService.create(receiverId, senderId, "MESSAGE",
                msg.getId(), "MESSAGE", "给你发了一条私信");

        return msg;
    }

    @Override
    public IPage<PrivateMessage> getMessages(Long userId, Long otherUserId, int page, int pageSize) {
        Page<PrivateMessage> pg = new Page<>(page, pageSize);
        return this.page(pg, new LambdaQueryWrapper<PrivateMessage>()
                .and(w -> w.eq(PrivateMessage::getSenderId, userId).eq(PrivateMessage::getReceiverId, otherUserId))
                .or(w -> w.eq(PrivateMessage::getSenderId, otherUserId).eq(PrivateMessage::getReceiverId, userId))
                .orderByDesc(PrivateMessage::getCreateTime));
    }

    @Override
    public List<Long> getConversationUsers(Long userId) {
        return baseMapper.selectConversationUserIds(userId);
    }

    @Override
    @Transactional
    public void markConversationRead(Long userId, Long otherUserId) {
        this.update(new LambdaUpdateWrapper<PrivateMessage>()
                .eq(PrivateMessage::getReceiverId, userId)
                .eq(PrivateMessage::getSenderId, otherUserId)
                .eq(PrivateMessage::getIsRead, 0)
                .set(PrivateMessage::getIsRead, 1));
    }

    @Override
    public long getUnreadCount(Long userId) {
        return this.count(new LambdaQueryWrapper<PrivateMessage>()
                .eq(PrivateMessage::getReceiverId, userId)
                .eq(PrivateMessage::getIsRead, 0));
    }
}
