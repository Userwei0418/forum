package com.zwnsyw.zwwwspringbootbasetemplate.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("report")
public class Report implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long reporterId;
    private Long targetId;
    private String targetType;
    private String reason;
    private String status;
    private Long handlerId;
    private LocalDateTime handleTime;
    private String handleNote;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
