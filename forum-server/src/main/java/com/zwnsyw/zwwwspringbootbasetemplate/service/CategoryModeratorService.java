package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.CategoryModerator;

import java.util.List;

public interface CategoryModeratorService {

    void addModerator(Long categoryId, Long userId);

    void removeModerator(Long categoryId, Long userId);

    List<CategoryModerator> getModeratorsByCategory(Long categoryId);

    List<CategoryModerator> getCategoriesByModerator(Long userId);

    boolean isModeratorOf(Long userId, Long categoryId);
}
