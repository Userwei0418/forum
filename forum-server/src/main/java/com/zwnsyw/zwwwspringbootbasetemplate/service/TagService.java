package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.TagAddDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.TagQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Tag;

import java.util.List;

public interface TagService extends IService<Tag> {

    List<Tag> listAll();

    IPage<Tag> pageQuery(TagQueryDTO dto);

    Long add(TagAddDTO dto);

    void delete(Long id);

    List<Tag> resolveNames(List<String> names);
}
