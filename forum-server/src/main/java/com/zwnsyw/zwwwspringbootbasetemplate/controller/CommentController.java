package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.PageResult;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CommentAddDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CommentAdminQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CommentQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CommentUpdateDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.CommentVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.Anonymous;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresPermission;
import com.zwnsyw.zwwwspringbootbasetemplate.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comment")
@RequiredArgsConstructor
@Tag(name = "评论模块", description = "评论管理接口")
public class CommentController {

    private final CommentService commentService;

    @Anonymous
    @GetMapping("/page")
    @Operation(summary = "评论分页查询", description = "帖子评论分页列表")
    public BaseResponse<PageResult<CommentVO>> page(CommentQueryDTO dto) {
        return ResultUtils.success(commentService.pageQuery(dto));
    }

    @com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RateLimit(max = 10, seconds = 60, key = "comment-add")
    @PostMapping("/add")
    @Operation(summary = "发布评论", description = "登录用户发布评论")
    public BaseResponse<Long> add(@RequestBody @Validated CommentAddDTO dto) {
        return ResultUtils.success(commentService.add(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "编辑评论", description = "编辑自己的评论")
    public BaseResponse<?> update(@PathVariable Long id,
            @RequestBody @Validated CommentUpdateDTO dto) {
        dto.setId(id);
        commentService.update(dto);
        return ResultUtils.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除评论", description = "删除自己的评论")
    public BaseResponse<?> delete(
            @Parameter(description = "评论ID") @PathVariable Long id) {
        commentService.delete(id);
        return ResultUtils.success();
    }

    @RequiresPermission("forum:comment:remove")
    @DeleteMapping("/admin/{id}")
    @Operation(summary = "管理员删除评论", description = "管理员删除任意评论")
    public BaseResponse<?> adminDelete(
            @Parameter(description = "评论ID") @PathVariable Long id) {
        commentService.adminDelete(id);
        return ResultUtils.success();
    }

    @RequiresPermission("forum:comment:remove")
    @GetMapping("/admin/page")
    @Operation(summary = "全站评论列表", description = "管理员查看全站评论流水")
    public BaseResponse<?> adminPage(CommentAdminQueryDTO dto) {
        return ResultUtils.success(commentService.adminPageQuery(dto));
    }

    @RequiresPermission("forum:comment:remove")
    @PostMapping("/admin/batch-delete")
    @Operation(summary = "批量删除评论", description = "管理员批量删除评论")
    public BaseResponse<?> adminBatchDelete(@RequestBody List<Long> ids) {
        commentService.adminBatchDelete(ids);
        return ResultUtils.success();
    }
}
