package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.NotificationMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Notification;
import com.zwnsyw.zwwwspringbootbasetemplate.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    @Override
    @Transactional
    public void create(Long userId, Long senderId, String type, Long targetId, String targetType, String content) {
        if (userId.equals(senderId)) return; // 不通知自己
        Notification n = new Notification();
        n.setUserId(userId);
        n.setSenderId(senderId);
        n.setType(type);
        n.setTargetId(targetId);
        n.setTargetType(targetType);
        n.setContent(content);
        n.setIsRead(0);
        this.save(n);
    }

    @Override
    public IPage<Notification> pageByUser(Long userId, int page, int pageSize) {
        Page<Notification> pg = new Page<>(page, pageSize);
        return this.page(pg, new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreateTime));
    }

    @Override
    public void markRead(Long notificationId, Long userId) {
        Notification n = this.getById(notificationId);
        if (n != null && n.getUserId().equals(userId)) {
            n.setIsRead(1);
            this.updateById(n);
        }
    }

    @Override
    public void markAllRead(Long userId) {
        LambdaUpdateWrapper<Notification> uw = new LambdaUpdateWrapper<>();
        uw.eq(Notification::getUserId, userId).set(Notification::getIsRead, 1);
        this.update(uw);
    }

    @Override
    public long unreadCount(Long userId) {
        return this.count(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0));
    }
}
