package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.AuditRecordMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.AuditRecord;
import com.zwnsyw.zwwwspringbootbasetemplate.service.AuditService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditServiceImpl extends ServiceImpl<AuditRecordMapper, AuditRecord> implements AuditService {

    @Override
    public AuditRecord record(Long targetId, String targetType, String targetTitle,
                              String action, Long auditorId, String reason) {
        AuditRecord r = new AuditRecord();
        r.setTargetId(targetId);
        r.setTargetType(targetType);
        r.setTargetTitle(targetTitle);
        r.setAction(action);
        r.setAuditorId(auditorId);
        r.setReason(reason);
        r.setAuditTime(LocalDateTime.now());
        this.save(r);
        return r;
    }

    @Override
    public IPage<AuditRecord> pageQuery(int page, int pageSize, String targetType) {
        Page<AuditRecord> pg = new Page<>(page, pageSize);
        LambdaQueryWrapper<AuditRecord> qw = new LambdaQueryWrapper<>();
        if (targetType != null && !targetType.isEmpty()) {
            qw.eq(AuditRecord::getTargetType, targetType);
        }
        qw.orderByDesc(AuditRecord::getAuditTime);
        return this.page(pg, qw);
    }
}
