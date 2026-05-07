package com.zwnsyw.zwwwspringbootbasetemplate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.RolePermission;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 角色权限关联 Mapper
 */
@Mapper
public interface RolePermissionMapper extends BaseMapper<RolePermission> {

    /**
     * 根据角色ID删除所有关联
     */
    @Delete("DELETE FROM role_permission WHERE roleId = #{roleId}")
    int deleteByRoleId(@Param("roleId") Long roleId);
}