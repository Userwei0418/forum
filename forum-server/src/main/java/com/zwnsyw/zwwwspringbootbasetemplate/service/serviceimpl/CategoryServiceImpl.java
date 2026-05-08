package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ThrowUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.CategoryMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CategoryAddDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CategoryUpdateDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Category;
import com.zwnsyw.zwwwspringbootbasetemplate.model.enums.CommonStatusEnum;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.CategoryTreeNodeVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.CategoryVO;
import com.zwnsyw.zwwwspringbootbasetemplate.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<CategoryVO> listEnabled(Long parentId) {
        LambdaQueryWrapper<Category> qw = new LambdaQueryWrapper<>();
        qw.eq(Category::getStatus, CommonStatusEnum.ENABLE.getCode());
        if (parentId != null) {
            qw.eq(Category::getParentId, parentId);
        }
        qw.orderByAsc(Category::getSort);

        List<Category> list = this.list(qw);
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<CategoryTreeNodeVO> listTree() {
        List<Category> all = this.list(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, CommonStatusEnum.ENABLE.getCode())
                .orderByAsc(Category::getSort));

        Map<Long, List<Category>> parentMap = all.stream()
                .collect(Collectors.groupingBy(Category::getParentId));

        return buildTree(0L, parentMap);
    }

    private List<CategoryTreeNodeVO> buildTree(Long parentId, Map<Long, List<Category>> parentMap) {
        List<Category> children = parentMap.getOrDefault(parentId, new ArrayList<>());
        return children.stream().map(c -> {
            CategoryTreeNodeVO node = new CategoryTreeNodeVO();
            node.setId(c.getId());
            node.setName(c.getName());
            node.setIcon(c.getIcon());
            node.setSort(c.getSort());
            node.setPostCount(c.getPostCount());
            node.setChildren(buildTree(c.getId(), parentMap));
            return node;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Long add(CategoryAddDTO dto) {
        if (dto.getParentId() != 0) {
            Category parent = this.getById(dto.getParentId());
            ThrowUtils.throwIf(parent == null, ErrorCode.CATEGORY_NOT_FOUND, "父板块不存在");
        }
        Category category = new Category();
        BeanUtils.copyProperties(dto, category);
        category.setStatus(CommonStatusEnum.ENABLE.getCode());
        this.save(category);
        return category.getId();
    }

    @Override
    @Transactional
    public void update(CategoryUpdateDTO dto) {
        Category category = this.getById(dto.getId());
        ThrowUtils.throwIfNull(category, ErrorCode.CATEGORY_NOT_FOUND);
        if (dto.getName() != null) category.setName(dto.getName());
        if (dto.getIcon() != null) category.setIcon(dto.getIcon());
        if (dto.getDescription() != null) category.setDescription(dto.getDescription());
        if (dto.getSort() != null) category.setSort(dto.getSort());
        if (dto.getIsAnonymous() != null) category.setIsAnonymous(dto.getIsAnonymous());
        if (dto.getParentId() != null) {
            if (dto.getParentId() != 0) {
                Category parent = this.getById(dto.getParentId());
                ThrowUtils.throwIf(parent == null, ErrorCode.CATEGORY_NOT_FOUND, "父板块不存在");
            }
            category.setParentId(dto.getParentId());
        }
        if (dto.getStatus() != null) category.setStatus(dto.getStatus());
        this.updateById(category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = this.getById(id);
        ThrowUtils.throwIfNull(category, ErrorCode.CATEGORY_NOT_FOUND);
        long childCount = this.count(new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, id));
        ThrowUtils.throwIf(childCount > 0, ErrorCode.CATEGORY_HAS_CHILDREN);
        this.removeById(id);
    }

    private CategoryVO toVO(Category c) {
        CategoryVO vo = new CategoryVO();
        BeanUtils.copyProperties(c, vo);
        return vo;
    }
}
