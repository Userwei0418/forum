package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.PointsRecordMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserPointsMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.PointsRecord;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserPoints;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PointsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PointsServiceImpl extends ServiceImpl<UserPointsMapper, UserPoints> implements PointsService {

    private final PointsRecordMapper recordMapper;

    public PointsServiceImpl(PointsRecordMapper recordMapper) {
        this.recordMapper = recordMapper;
    }

    @Override
    @Transactional
    public void addPoints(Long userId, int points, String type, String description) {
        UserPoints up = getOrCreate(userId);
        up.setPoints(up.getPoints() + points);
        up.setLevel(getLevel(up.getPoints()));
        this.updateById(up);

        PointsRecord pr = new PointsRecord();
        pr.setUserId(userId);
        pr.setPoints(points);
        pr.setType(type);
        pr.setDescription(description);
        recordMapper.insert(pr);
    }

    @Override
    public UserPoints getOrCreate(Long userId) {
        UserPoints up = this.getOne(new LambdaQueryWrapper<UserPoints>().eq(UserPoints::getUserId, userId));
        if (up == null) {
            up = new UserPoints();
            up.setUserId(userId);
            up.setPoints(0);
            up.setLevel(1);
            up.setExp(0);
            this.save(up);
        }
        return up;
    }

    @Override
    public int getLevel(int points) {
        if (points < 100) return 1;
        if (points < 300) return 2;
        if (points < 600) return 3;
        if (points < 1000) return 4;
        if (points < 2000) return 5;
        return 6;
    }
}
