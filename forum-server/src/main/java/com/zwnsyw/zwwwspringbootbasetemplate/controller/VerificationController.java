package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.VerificationApplyDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.VerificationReviewDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.VerificationRequestVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresPermission;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.VerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/verify")
@RequiredArgsConstructor
@Tag(name = "身份认证模块", description = "校园身份认证申请与审批")
public class VerificationController {

    private final VerificationService verificationService;

    @PostMapping("/apply")
    @Operation(summary = "提交认证申请", description = "提交校园身份认证申请")
    public BaseResponse<?> apply(@RequestBody @Validated VerificationApplyDTO dto) {
        Long userId = SecurityUtils.requireUserId();
        verificationService.apply(userId, dto);
        return ResultUtils.success();
    }

    @GetMapping("/my-request")
    @Operation(summary = "我的申请", description = "查看当前用户的认证申请状态")
    public BaseResponse<VerificationRequestVO> myRequest() {
        Long userId = SecurityUtils.requireUserId();
        return ResultUtils.success(verificationService.getMyRequest(userId));
    }

    @RequiresPermission("forum:audit:review")
    @GetMapping("/admin/page")
    @Operation(summary = "认证申请列表", description = "管理员分页查看认证申请")
    public BaseResponse<IPage<VerificationRequestVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String status) {
        return ResultUtils.success(verificationService.pageQuery(page, pageSize, status));
    }

    @RequiresPermission("forum:audit:review")
    @PostMapping("/admin/review")
    @Operation(summary = "审批认证申请", description = "管理员通过/驳回认证申请")
    public BaseResponse<?> review(@RequestBody @Validated VerificationReviewDTO dto) {
        Long reviewerId = SecurityUtils.requireUserId();
        verificationService.review(dto, reviewerId);
        return ResultUtils.success();
    }
}
