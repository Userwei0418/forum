package com.zwnsyw.zwwwspringbootbasetemplate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

/**
 * 角色 Mapper
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    /**
     * 根据用户ID查询角色编码列表
     */
    @Select("SELECT r.code FROM role r " +
            "INNER JOIN user_role ur ON r.id = ur.roleId " +
            "WHERE ur.userId = #{userId} AND r.status = 1 AND r.isDelete = 0")
    Set<String> selectRoleCodesByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询角色列表
     */
    @Select("SELECT r.* FROM role r " +
            "INNER JOIN user_role ur ON r.id = ur.roleId " +
            "WHERE ur.userId = #{userId} AND r.status = 1 AND r.isDelete = 0")
    List<Role> selectRolesByUserId(@Param("userId") Long userId);
}