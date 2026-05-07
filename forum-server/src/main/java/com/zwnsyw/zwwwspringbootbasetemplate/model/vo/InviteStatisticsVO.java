package com.zwnsyw.zwwwspringbootbasetemplate.model.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 邀请统计 VO
 */
@Data
public class InviteStatisticsVO {
    /**
     * 邀请总人数
     */
    private Long totalCount;

    /**
     * 邀请用户列表
     */
    private List<InviteUserVO> inviteUsers;
}