package com.zwnsyw.zwwwspringbootbasetemplate.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("audit_record")
public class AuditRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long targetId;
    private String targetType;
    private String targetTitle;
    private String action;
    private Long auditorId;
    private String reason;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime auditTime;
}
