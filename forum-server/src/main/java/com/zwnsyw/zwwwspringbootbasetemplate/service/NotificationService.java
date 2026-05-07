package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Notification;

public interface NotificationService extends IService<Notification> {

    void create(Long userId, Long senderId, String type, Long targetId, String targetType, String content);

    IPage<Notification> pageByUser(Long userId, int page, int pageSize);

    void markRead(Long notificationId, Long userId);

    void markAllRead(Long userId);

    long unreadCount(Long userId);
}
