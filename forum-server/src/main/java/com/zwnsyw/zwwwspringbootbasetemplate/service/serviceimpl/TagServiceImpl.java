package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ThrowUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.TagMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.TagAddDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.TagQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Tag;
import com.zwnsyw.zwwwspringbootbasetemplate.model.enums.CommonStatusEnum;
import com.zwnsyw.zwwwspringbootbasetemplate.service.TagService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    @Override
    public List<Tag> listAll() {
        return this.list(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getStatus, CommonStatusEnum.ENABLE.getCode())
                .orderByDesc(Tag::getUseCount));
    }

    @Override
    public IPage<Tag> pageQuery(TagQueryDTO dto) {
        Page<Tag> page = new Page<>(dto.getCurrent(), dto.getPageSize());
        LambdaQueryWrapper<Tag> qw = new LambdaQueryWrapper<>();
        qw.eq(Tag::getStatus, CommonStatusEnum.ENABLE.getCode());
        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            qw.like(Tag::getName, dto.getKeyword());
        }
        if (dto.getCategory() != null && !dto.getCategory().isEmpty()) {
            qw.eq(Tag::getCategory, dto.getCategory());
        }
        qw.orderByDesc(Tag::getUseCount);
        return this.page(page, qw);
    }

    @Override
    @Transactional
    public Long add(TagAddDTO dto) {
        Tag existing = this.getOne(new LambdaQueryWrapper<Tag>().eq(Tag::getName, dto.getName()));
        ThrowUtils.throwIf(existing != null, ErrorCode.TAG_ALREADY_EXISTS);
        Tag tag = new Tag();
        tag.setName(dto.getName());
        tag.setCategory(dto.getCategory());
        tag.setUseCount(0);
        tag.setIsOfficial(0);
        tag.setStatus(CommonStatusEnum.ENABLE.getCode());
        this.save(tag);
        return tag.getId();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Tag tag = this.getById(id);
        ThrowUtils.throwIfNull(tag, ErrorCode.TAG_NOT_FOUND);
        this.removeById(id);
    }

    @Override
    @Transactional
    public List<Tag> resolveNames(List<String> names) {
        if (names == null || names.isEmpty()) return java.util.Collections.emptyList();
        List<Tag> result = new java.util.ArrayList<>();
        for (String name : names) {
            String trimmed = name.trim();
            if (trimmed.isEmpty()) continue;
            Tag existing = this.getOne(new LambdaQueryWrapper<Tag>().eq(Tag::getName, trimmed));
            if (existing != null) {
                result.add(existing);
            } else {
                Tag tag = new Tag();
                tag.setName(trimmed);
                tag.setCategory("GENERAL");
                tag.setUseCount(0);
                tag.setIsOfficial(0);
                tag.setStatus(CommonStatusEnum.ENABLE.getCode());
                this.save(tag);
                result.add(tag);
            }
        }
        return result;
    }
}
