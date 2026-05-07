package com.zwnsyw.zwwwspringbootbasetemplate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Role;

import java.util.List;

/**
 * 角色服务接口
 *
 * @author Zwww
 */
public interface RoleService extends IService<Role> {

    /**
     * 根据角色编码列表查询角色
     *
     * @param roleCodes 角色编码列表
     * @return 角色列表
     */
    List<Role> listByRoleCodes(List<String> roleCodes);
}