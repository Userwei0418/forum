package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.TagAddDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.TagQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.TagVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.Anonymous;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresPermission;
import com.zwnsyw.zwwwspringbootbasetemplate.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tag")
@RequiredArgsConstructor
@Tag(name = "标签模块", description = "标签管理接口")
public class TagController {

    private final TagService tagService;

    @Anonymous
    @GetMapping("/list")
    @Operation(summary = "标签列表", description = "获取所有启用的标签")
    public BaseResponse<List<TagVO>> list() {
        List<TagVO> vos = tagService.listAll().stream().map(t -> {
            TagVO vo = new TagVO();
            vo.setId(t.getId());
            vo.setName(t.getName());
            vo.setCategory(t.getCategory());
            vo.setUseCount(t.getUseCount());
            vo.setIsOfficial(t.getIsOfficial());
            return vo;
        }).collect(Collectors.toList());
        return ResultUtils.success(vos);
    }

    @Anonymous
    @GetMapping("/page")
    @Operation(summary = "标签分页查询", description = "标签分页列表")
    public BaseResponse<IPage<com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Tag>> page(TagQueryDTO dto) {
        return ResultUtils.success(tagService.pageQuery(dto));
    }

    @PostMapping("/add")
    @Operation(summary = "创建标签", description = "登录用户创建标签")
    public BaseResponse<Long> add(@RequestBody @Validated TagAddDTO dto) {
        return ResultUtils.success(tagService.add(dto));
    }

    @RequiresPermission("forum:tag:remove")
    @DeleteMapping("/{id}")
    @Operation(summary = "删除标签", description = "管理员删除标签")
    public BaseResponse<?> delete(
            @Parameter(description = "标签ID") @PathVariable Long id) {
        tagService.delete(id);
        return ResultUtils.success();
    }

    @PostMapping("/resolve")
    @Operation(summary = "按名称解析标签", description = "输入标签名列表，已有标签返回ID，新标签自动创建后返回ID")
    public BaseResponse<List<TagVO>> resolve(@RequestBody List<String> names) {
        List<TagVO> vos = tagService.resolveNames(names).stream().map(t -> {
            TagVO vo = new TagVO();
            vo.setId(t.getId());
            vo.setName(t.getName());
            vo.setCategory(t.getCategory());
            vo.setUseCount(t.getUseCount());
            vo.setIsOfficial(t.getIsOfficial());
            return vo;
        }).collect(Collectors.toList());
        return ResultUtils.success(vos);
    }
}
