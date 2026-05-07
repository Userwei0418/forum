package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserPoints;

public interface PointsService extends IService<UserPoints> {
    void addPoints(Long userId, int points, String type, String description);
    UserPoints getOrCreate(Long userId);
    int getLevel(int points);
}
