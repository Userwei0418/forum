package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CategoryAddDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CategoryUpdateDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Category;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.CategoryTreeNodeVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.CategoryVO;

import java.util.List;

public interface CategoryService extends IService<Category> {

    List<CategoryVO> listEnabled(Long parentId);

    List<CategoryTreeNodeVO> listTree();

    Long add(CategoryAddDTO dto);

    void update(CategoryUpdateDTO dto);

    void delete(Long id);
}
