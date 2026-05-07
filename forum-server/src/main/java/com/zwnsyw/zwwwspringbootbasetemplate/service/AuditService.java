package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.AuditRecord;

public interface AuditService extends IService<AuditRecord> {

    AuditRecord record(Long targetId, String targetType, String targetTitle,
                       String action, Long auditorId, String reason);

    IPage<AuditRecord> pageQuery(int page, int pageSize, String targetType);
}
