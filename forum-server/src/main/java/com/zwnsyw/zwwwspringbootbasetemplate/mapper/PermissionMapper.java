package com.zwnsyw.zwwwspringbootbasetemplate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Permission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

/**
 * 权限 Mapper
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {

    /**
     * 根据用户ID查询权限编码列表
     */
    @Select("SELECT DISTINCT p.code FROM permission p " +
            "INNER JOIN role_permission rp ON p.id = rp.permissionId " +
            "INNER JOIN user_role ur ON rp.roleId = ur.roleId " +
            "WHERE ur.userId = #{userId} AND p.status = 1 AND p.isDelete = 0")
    Set<String> selectPermissionCodesByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询权限编码列表
     */
    @Select("SELECT p.code FROM permission p " +
            "INNER JOIN role_permission rp ON p.id = rp.permissionId " +
            "WHERE rp.roleId = #{roleId} AND p.status = 1 AND p.isDelete = 0")
    Set<String> selectPermissionCodesByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据用户ID查询权限列表（用于菜单构建）
     */
    @Select("SELECT DISTINCT p.* FROM permission p " +
            "INNER JOIN role_permission rp ON p.id = rp.permissionId " +
            "INNER JOIN user_role ur ON rp.roleId = ur.roleId " +
            "WHERE ur.userId = #{userId} AND p.status = 1 AND p.isDelete = 0 " +
            "ORDER BY p.sort")
    List<Permission> selectPermissionsByUserId(@Param("userId") Long userId);
}