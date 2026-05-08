package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.SensitiveWordMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.SensitiveWord;
import com.zwnsyw.zwwwspringbootbasetemplate.security.annotation.RequiresRole;
import com.zwnsyw.zwwwspringbootbasetemplate.utils.SensitiveWordFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/sensitive-word")
@RequiredArgsConstructor
@Tag(name = "敏感词管理", description = "敏感词库动态管理接口")
public class SensitiveWordController {

    private final SensitiveWordMapper sensitiveWordMapper;
    private final SensitiveWordFilter sensitiveWordFilter;

    @RequiresRole("admin")
    @GetMapping("/page")
    @Operation(summary = "敏感词列表", description = "分页查看敏感词库")
    public BaseResponse<?> page(@RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Page<SensitiveWord> pg = new Page<>(page, pageSize);
        LambdaQueryWrapper<SensitiveWord> qw = new LambdaQueryWrapper<>();
        qw.orderByDesc(SensitiveWord::getId);
        return ResultUtils.success(sensitiveWordMapper.selectPage(pg, qw));
    }

    @RequiresRole("admin")
    @PostMapping("/add")
    @Operation(summary = "添加敏感词", description = "添加敏感词并热更新过滤库")
    public BaseResponse<?> add(@RequestBody Map<String, String> body) {
        String word = body.get("word");
        String level = body.getOrDefault("level", "MEDIUM");
        SensitiveWord sw = new SensitiveWord();
        sw.setWord(word);
        sw.setLevel(level.toUpperCase());
        sw.setStatus(1);
        sensitiveWordMapper.insert(sw);
        sensitiveWordFilter.reload();
        return ResultUtils.success();
    }

    @RequiresRole("admin")
    @DeleteMapping("/{id}")
    @Operation(summary = "删除敏感词", description = "删除敏感词并热更新过滤库")
    public BaseResponse<?> delete(@PathVariable Long id) {
        sensitiveWordMapper.deleteById(id);
        sensitiveWordFilter.reload();
        return ResultUtils.success();
    }

    @RequiresRole("admin")
    @PostMapping("/reload")
    @Operation(summary = "重新加载敏感词库", description = "手动触发从数据库重新加载敏感词过滤库")
    public BaseResponse<?> reload() {
        sensitiveWordFilter.reload();
        return ResultUtils.success();
    }
}
