package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.AuditRecord;
import com.zwnsyw.zwwwspringbootbasetemplate.model.enums.PostStatusEnum;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresPermission;
import com.zwnsyw.zwwwspringbootbasetemplate.service.AuditService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
@Tag(name = "审核模块", description = "内容审核队列与审核流水管理")
public class AuditController {

    private final AuditService auditService;
    private final PostService postService;

    @RequiresPermission("forum:audit:query")
    @GetMapping("/records")
    @Operation(summary = "审核流水", description = "分页查询审核记录")
    public BaseResponse<IPage<AuditRecord>> records(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String targetType) {
        return ResultUtils.success(auditService.pageQuery(page, pageSize, targetType));
    }

    @RequiresPermission("forum:audit:query")
    @GetMapping("/queue/posts")
    @Operation(summary = "帖子审核队列", description = "获取待审核的帖子列表")
    public BaseResponse<IPage<?>> postQueue(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        PostQueryDTO dto = new PostQueryDTO();
        dto.setCurrent(page);
        dto.setPageSize(pageSize);
        dto.setStatus(PostStatusEnum.PENDING.getCode());
        return ResultUtils.success(postService.pageQuery(dto));
    }
}
