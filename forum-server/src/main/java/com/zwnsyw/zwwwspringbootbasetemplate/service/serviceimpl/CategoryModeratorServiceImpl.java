package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.BusinessException;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.CategoryModeratorMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserRoleMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.CategoryModerator;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Role;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserRole;
import com.zwnsyw.zwwwspringbootbasetemplate.service.CategoryModeratorService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PermissionCacheService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.RoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class CategoryModeratorServiceImpl implements CategoryModeratorService {

    private final CategoryModeratorMapper mapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleService roleService;
    private final PermissionCacheService permissionCacheService;

    public CategoryModeratorServiceImpl(CategoryModeratorMapper mapper,
                                         UserRoleMapper userRoleMapper,
                                         RoleService roleService,
                                         PermissionCacheService permissionCacheService) {
        this.mapper = mapper;
        this.userRoleMapper = userRoleMapper;
        this.roleService = roleService;
        this.permissionCacheService = permissionCacheService;
    }

    @Override
    @Transactional
    public void addModerator(Long categoryId, Long userId) {
        Long count = mapper.selectCount(new LambdaQueryWrapper<CategoryModerator>()
                .eq(CategoryModerator::getCategoryId, categoryId)
                .eq(CategoryModerator::getUserId, userId));
        if (count > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "该用户已是该板块的版主");
        }

        CategoryModerator cm = new CategoryModerator();
        cm.setCategoryId(categoryId);
        cm.setUserId(userId);
        mapper.insert(cm);

        Role moderatorRole = roleService.listByRoleCodes(Arrays.asList("moderator"))
                .stream().findFirst().orElse(null);
        if (moderatorRole != null) {
            Long urCount = userRoleMapper.selectCount(new LambdaQueryWrapper<UserRole>()
                    .eq(UserRole::getUserId, userId)
                    .eq(UserRole::getRoleId, moderatorRole.getId()));
            if (urCount == 0) {
                UserRole ur = new UserRole();
                ur.setUserId(userId);
                ur.setRoleId(moderatorRole.getId());
                userRoleMapper.insert(ur);
                permissionCacheService.clearUserCache(userId);
            }
        }
    }

    @Override
    @Transactional
    public void removeModerator(Long categoryId, Long userId) {
        mapper.delete(new LambdaQueryWrapper<CategoryModerator>()
                .eq(CategoryModerator::getCategoryId, categoryId)
                .eq(CategoryModerator::getUserId, userId));

        Long remaining = mapper.selectCount(new LambdaQueryWrapper<CategoryModerator>()
                .eq(CategoryModerator::getUserId, userId));
        if (remaining == 0) {
            Role moderatorRole = roleService.listByRoleCodes(Arrays.asList("moderator"))
                    .stream().findFirst().orElse(null);
            if (moderatorRole != null) {
                userRoleMapper.delete(new LambdaQueryWrapper<UserRole>()
                        .eq(UserRole::getUserId, userId)
                        .eq(UserRole::getRoleId, moderatorRole.getId()));
                permissionCacheService.clearUserCache(userId);
            }
        }
    }

    @Override
    public List<CategoryModerator> getModeratorsByCategory(Long categoryId) {
        return mapper.selectList(new LambdaQueryWrapper<CategoryModerator>()
                .eq(CategoryModerator::getCategoryId, categoryId));
    }

    @Override
    public List<CategoryModerator> getCategoriesByModerator(Long userId) {
        return mapper.selectList(new LambdaQueryWrapper<CategoryModerator>()
                .eq(CategoryModerator::getUserId, userId));
    }

    @Override
    public boolean isModeratorOf(Long userId, Long categoryId) {
        return mapper.selectCount(new LambdaQueryWrapper<CategoryModerator>()
                .eq(CategoryModerator::getUserId, userId)
                .eq(CategoryModerator::getCategoryId, categoryId)) > 0;
    }
}
