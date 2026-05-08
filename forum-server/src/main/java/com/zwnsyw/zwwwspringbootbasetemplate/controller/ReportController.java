package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ThrowUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.ReportMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Comment;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Report;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresPermission;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.CommentService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.NotificationService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PointsService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
@Tag(name = "举报模块", description = "举报提交与处理接口")
public class ReportController {

    private final ReportMapper reportMapper;
    private final PostService postService;
    private final CommentService commentService;
    private final NotificationService notificationService;
    private final PointsService pointsService;

    @PostMapping("/submit")
    @Operation(summary = "提交举报", description = "举报帖子/评论/用户")
    public BaseResponse<Map<String, Object>> submit(
            @RequestParam Long targetId,
            @RequestParam String targetType,
            @RequestParam String reason) {
        Long userId = SecurityUtils.requireUserId();
        Report r = new Report();
        r.setReporterId(userId);
        r.setTargetId(targetId);
        r.setTargetType(targetType);
        r.setReason(reason);
        r.setStatus("PENDING");
        reportMapper.insert(r);
        Map<String, Object> result = new HashMap<>();
        result.put("id", r.getId());
        return ResultUtils.success(result);
    }

    @RequiresPermission("forum:report:handle")
    @GetMapping("/page")
    @Operation(summary = "举报列表", description = "管理员查看举报列表")
    public BaseResponse<IPage<Report>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String status) {
        Page<Report> pg = new Page<>(page, pageSize);
        LambdaQueryWrapper<Report> qw = new LambdaQueryWrapper<>();
        qw.orderByDesc(Report::getCreateTime);
        if (status != null) qw.eq(Report::getStatus, status);
        return ResultUtils.success(reportMapper.selectPage(pg, qw));
    }

    @RequiresPermission("forum:report:handle")
    @PostMapping("/handle/{id}")
    @Operation(summary = "处理举报", description = "管理员处理举报")
    public BaseResponse<?> handle(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String note) {
        Long adminId = SecurityUtils.requireUserId();
        Report r = reportMapper.selectById(id);
        ThrowUtils.throwIfNull(r, ErrorCode.NOT_FOUND_ERROR);
        r.setStatus(status);
        r.setHandlerId(adminId);
        r.setHandleTime(LocalDateTime.now());
        if (note != null) r.setHandleNote(note);
        reportMapper.updateById(r);

        if ("ACCEPTED".equals(status)) {
            // 奖励热心举报人 5 积分
            pointsService.addPoints(r.getReporterId(), 5, "REPORT_REWARD", "有效举报奖励");
            notificationService.create(r.getReporterId(), 0L, "SYSTEM", r.getId(), "REPORT", "您的举报已核实有效，为感谢您对社区的支持，特奖励5积分！");

            if ("POST".equals(r.getTargetType())) {
                Post post = postService.getById(r.getTargetId());
                if (post != null && !"HIDDEN".equals(post.getStatus())) {
                    post.setStatus("HIDDEN");
                    postService.updateById(post);
                    // 对发帖者扣除 20 分惩罚
                    pointsService.addPoints(post.getUserId(), -20, "PENALTY", "发布违规不良帖子");
                    notificationService.create(post.getUserId(), 0L, "SYSTEM",
                            post.getId(), "POST", "经多次举报核实，您的帖子因违规已被管理员下架，并扣除20积分作为警告！");
                }
            } else if ("COMMENT".equals(r.getTargetType())) {
                Comment comment = commentService.getById(r.getTargetId());
                if (comment != null) {
                    commentService.adminDelete(comment.getId());
                    // 扣除 10 分惩罚
                    pointsService.addPoints(comment.getUserId(), -10, "PENALTY", "发布违规不良评论");
                    notificationService.create(comment.getUserId(), 0L, "SYSTEM",
                            comment.getId(), "COMMENT", "由于被多名用户举报，您的违规评论已被删除，并扣除10积分，请注意站内文明！");
                }
            }
        } else if ("REJECTED".equals(status)) {
            // 若判定不构成违规
            notificationService.create(r.getReporterId(), 0L, "SYSTEM", r.getId(), "REPORT", "管理员已核实您的举报，目标内容不构成严重违规，保留展示。感谢您的监督！");
        }

        return ResultUtils.success();
    }
}
