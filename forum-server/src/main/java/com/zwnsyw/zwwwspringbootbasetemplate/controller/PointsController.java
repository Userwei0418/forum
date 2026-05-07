package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserPoints;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/points")
@RequiredArgsConstructor
@Tag(name = "积分模块", description = "积分与等级接口")
public class PointsController {

    private final PointsService pointsService;
    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/my")
    @Operation(summary = "我的积分", description = "获取当前用户的积分和等级")
    public BaseResponse<UserPoints> myPoints() {
        Long userId = SecurityUtils.requireUserId();
        return ResultUtils.success(pointsService.getOrCreate(userId));
    }

    @PostMapping("/check-in")
    @Operation(summary = "每日签到", description = "签到获得5积分（每天限1次）")
    public BaseResponse<UserPoints> checkIn() {
        Long userId = SecurityUtils.requireUserId();
        Long todayCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM points_record WHERE userId = ? AND type = 'CHECK_IN' AND DATE(createTime) = CURDATE()",
            Long.class, userId);
        if (todayCount != null && todayCount > 0) {
            return ResultUtils.error(ErrorCode.TOO_MANY_REQUESTS.getCode(),
                "今天已签到，请明天再来", null);
        }
        pointsService.addPoints(userId, 5, "CHECK_IN", "每日签到");
        return ResultUtils.success(pointsService.getOrCreate(userId));
    }
}
