package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostAddDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostFeaturedDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostStatusUpdateDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostTopDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostUpdateDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.PostAttachmentVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.PostDetailVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.Anonymous;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresPermission;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/post")
@RequiredArgsConstructor
@Tag(name = "帖子模块", description = "帖子管理接口")
public class PostController {

    private final PostService postService;

    @Anonymous
    @GetMapping("/page")
    @Operation(summary = "帖子分页查询", description = "公开查询已发布的帖子列表")
    public BaseResponse<IPage<?>> page(PostQueryDTO dto) {
        return ResultUtils.success(postService.pageQuery(dto));
    }

    @Anonymous
    @GetMapping("/detail/{id}")
    @Operation(summary = "帖子详情", description = "获取帖子详情并自增浏览量")
    public BaseResponse<PostDetailVO> detail(
            @Parameter(description = "帖子ID") @PathVariable Long id) {
        postService.incrementViewCount(id);
        return ResultUtils.success(postService.getDetailVO(id));
    }

    @com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RateLimit(max = 5, seconds = 60, key = "post-add")
    @PostMapping("/add")
    @Operation(summary = "发布帖子", description = "登录用户发布帖子")
    public BaseResponse<Long> add(@RequestBody @Validated PostAddDTO dto) {
        return ResultUtils.success(postService.add(dto));
    }

    @PostMapping("/update")
    @Operation(summary = "编辑帖子", description = "作者编辑自己的帖子")
    public BaseResponse<?> update(@RequestBody @Validated PostUpdateDTO dto) {
        postService.update(dto);
        return ResultUtils.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除帖子", description = "作者删除自己的帖子")
    public BaseResponse<?> delete(
            @Parameter(description = "帖子ID") @PathVariable Long id) {
        postService.delete(id);
        return ResultUtils.success();
    }

    @RequiresPermission("forum:post:remove")
    @DeleteMapping("/admin/{id}")
    @Operation(summary = "管理员删除帖子", description = "管理员删除任意帖子")
    public BaseResponse<?> adminDelete(
            @Parameter(description = "帖子ID") @PathVariable Long id) {
        postService.adminDelete(id);
        return ResultUtils.success();
    }

    @RequiresPermission("forum:post:top")
    @PostMapping("/top")
    @Operation(summary = "帖子置顶", description = "版主设置帖子置顶")
    public BaseResponse<?> setTop(@RequestBody @Validated PostTopDTO dto) {
        postService.setTop(dto.getId(), dto.getIsTop());
        return ResultUtils.success();
    }

    @RequiresPermission("forum:post:feature")
    @PostMapping("/featured")
    @Operation(summary = "帖子加精", description = "版主设置帖子加精")
    public BaseResponse<?> setFeatured(@RequestBody @Validated PostFeaturedDTO dto) {
        postService.setFeatured(dto.getId(), dto.getIsFeatured());
        return ResultUtils.success();
    }

    @RequiresPermission("forum:post:audit")
    @PostMapping("/status")
    @Operation(summary = "修改帖子状态", description = "版主审核帖子")
    public BaseResponse<?> updateStatus(@RequestBody @Validated PostStatusUpdateDTO dto) {
        postService.updateStatus(dto.getId(), dto.getStatus());
        return ResultUtils.success();
    }

    @GetMapping("/drafts")
    @Operation(summary = "获取草稿列表", description = "获取当前用户的草稿帖子列表")
    public BaseResponse<List<?>> getDrafts() {
        Long userId = SecurityUtils.requireUserId();
        return ResultUtils.success(postService.getUserDrafts(userId));
    }

    @PostMapping("/publish/{id}")
    @Operation(summary = "发布草稿", description = "将草稿转为发布状态")
    public BaseResponse<?> publishDraft(@Parameter(description = "帖子ID") @PathVariable Long id) {
        postService.publishDraft(id);
        return ResultUtils.success();
    }

    @GetMapping("/{id}/attachments")
    @Operation(summary = "获取帖子附件", description = "获取帖子关联的附件列表")
    public BaseResponse<List<PostAttachmentVO>> getAttachments(@Parameter(description = "帖子ID") @PathVariable Long id) {
        return ResultUtils.success(postService.getAttachments(id));
    }

    @Anonymous
    @GetMapping("/search")
    @Operation(summary = "搜索帖子", description = "按关键词搜索帖子标题+正文")
    public BaseResponse<IPage<?>> search(@RequestParam String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PostQueryDTO dto = new PostQueryDTO();
        dto.setCurrent(page);
        dto.setPageSize(size);
        dto.setKeyword(q);
        return ResultUtils.success(postService.pageQuery(dto));
    }
}
