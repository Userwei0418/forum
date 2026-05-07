package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CategoryAddDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CategoryUpdateDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.CategoryTreeNodeVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.CategoryVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.Anonymous;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresPermission;
import com.zwnsyw.zwwwspringbootbasetemplate.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
@Tag(name = "板块模块", description = "板块管理接口")
public class CategoryController {

    private final CategoryService categoryService;

    @Anonymous
    @GetMapping("/tree")
    @Operation(summary = "获取板块树", description = "获取所有启用板块的树形结构")
    public BaseResponse<List<CategoryTreeNodeVO>> getTree() {
        return ResultUtils.success(categoryService.listTree());
    }

    @Anonymous
    @GetMapping("/list")
    @Operation(summary = "获取板块列表", description = "获取指定父板块下的子板块列表")
    public BaseResponse<List<CategoryVO>> list(
            @Parameter(description = "父板块ID（为空则查询顶级板块）") @RequestParam(required = false) Long parentId) {
        return ResultUtils.success(categoryService.listEnabled(parentId));
    }

    @RequiresPermission("forum:category:add")
    @PostMapping("/add")
    @Operation(summary = "添加板块", description = "管理员添加板块")
    public BaseResponse<Long> add(@RequestBody @Validated CategoryAddDTO dto) {
        return ResultUtils.success(categoryService.add(dto));
    }

    @RequiresPermission("forum:category:edit")
    @PostMapping("/update")
    @Operation(summary = "更新板块", description = "管理员更新板块信息")
    public BaseResponse<?> update(@RequestBody @Validated CategoryUpdateDTO dto) {
        categoryService.update(dto);
        return ResultUtils.success();
    }

    @RequiresPermission("forum:category:remove")
    @DeleteMapping("/{id}")
    @Operation(summary = "删除板块", description = "管理员删除板块（需无子板块）")
    public BaseResponse<?> delete(
            @Parameter(description = "板块ID") @PathVariable Long id) {
        categoryService.delete(id);
        return ResultUtils.success();
    }
}
