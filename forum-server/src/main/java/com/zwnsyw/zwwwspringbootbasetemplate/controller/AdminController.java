package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.CategoryModerator;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresRole;
import com.zwnsyw.zwwwspringbootbasetemplate.service.CategoryModeratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "管理后台", description = "系统管理接口")
public class AdminController {

    private final JdbcTemplate jdbcTemplate;
    private final CategoryModeratorService categoryModeratorService;

    @EventListener(ApplicationReadyEvent.class)
    public void syncCountsOnStartup() {
        try {
            doSync();
        } catch (Exception e) {
            log.warn("启动时同步统计失败（数据库可能未初始化），已跳过: {}", e.getMessage());
        }
    }

    @RequiresRole("admin")
    @PostMapping("/sync-counts")
    @Operation(summary = "同步板块/标签/帖子评论计数", description = "将板块 postCount、标签 useCount、帖子 commentCount 同步为实际值")
    public BaseResponse<String> syncCounts() {
        doSync();
        return ResultUtils.success("counts synced");
    }

    @RequiresRole("admin")
    @PostMapping("/moderator/add")
    @Operation(summary = "添加版主", description = "将用户设为指定板块的版主")
    public BaseResponse<?> addModerator(@RequestParam Long categoryId, @RequestParam Long userId) {
        categoryModeratorService.addModerator(categoryId, userId);
        return ResultUtils.success();
    }

    @RequiresRole("admin")
    @DeleteMapping("/moderator/remove")
    @Operation(summary = "移除版主", description = "取消用户在指定板块的版主身份")
    public BaseResponse<?> removeModerator(@RequestParam Long categoryId, @RequestParam Long userId) {
        categoryModeratorService.removeModerator(categoryId, userId);
        return ResultUtils.success();
    }

    @RequiresRole("admin")
    @GetMapping("/moderator/list")
    @Operation(summary = "版主列表", description = "按板块ID获取版主用户ID列表")
    public BaseResponse<List<Long>> moderatorList(@RequestParam Long categoryId) {
        List<Long> ids = categoryModeratorService.getModeratorsByCategory(categoryId)
                .stream().map(CategoryModerator::getUserId).collect(Collectors.toList());
        return ResultUtils.success(ids);
    }

    private void doSync() {
        jdbcTemplate.update(
            "UPDATE category c SET c.postCount = " +
            "(SELECT COUNT(*) FROM post p WHERE p.categoryId = c.id AND p.isDelete = 0 AND p.status = 'PUBLISHED') " +
            "WHERE c.isDelete = 0");
        jdbcTemplate.update(
            "UPDATE tag t SET t.useCount = " +
            "(SELECT COUNT(*) FROM post_tag pt JOIN post p ON pt.postId = p.id " +
            "WHERE pt.tagId = t.id AND p.isDelete = 0 AND p.status = 'PUBLISHED') " +
            "WHERE t.isDelete = 0");
        jdbcTemplate.update(
            "UPDATE post p SET p.commentCount = " +
            "(SELECT COUNT(*) FROM comment c WHERE c.postId = p.id AND c.isDelete = 0 AND c.status = 'VISIBLE') " +
            "WHERE p.isDelete = 0");
    }
}
