package com.zwnsyw.zwwwspringbootbasetemplate.model.dto;

import lombok.Data;

/**
 * 邀请记录查询 DTO
 */
@Data
public class InviteQueryDTO {
    /**
     * 当前页码
     */
    private Integer pageNum = 1;

    /**
     * 每页条数
     */
    private Integer pageSize = 10;
}