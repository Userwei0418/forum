package com.zwnsyw.zwwwspringbootbasetemplate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

/**
 * 用户数据访问层
 *
 * @author Zwww
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据账号查询用户
     */
    @Select("SELECT * FROM user WHERE userAccount = #{userAccount} AND isDelete = 0")
    Optional<User> selectByUserAccount(@Param("userAccount") String userAccount);

    /**
     * 根据手机号查询用户
     */
    @Select("SELECT * FROM user WHERE userPhone = #{userPhone} AND isDelete = 0")
    Optional<User> selectByUserPhone(@Param("userPhone") String userPhone);

    /**
     * 根据邮箱查询用户
     */
    @Select("SELECT * FROM user WHERE userEmail = #{userEmail} AND isDelete = 0")
    Optional<User> selectByUserEmail(@Param("userEmail") String userEmail);

    /**
     * 根据邀请码查询用户
     */
    @Select("SELECT * FROM user WHERE shareCode = #{shareCode} AND isDelete = 0")
    Optional<User> selectByShareCode(@Param("shareCode") String shareCode);

    /**
     * 检查账号是否存在
     */
    @Select("SELECT COUNT(1) > 0 FROM user WHERE userAccount = #{userAccount} AND isDelete = 0")
    boolean existsByUserAccount(@Param("userAccount") String userAccount);

    /**
     * 检查邀请码是否存在
     */
    @Select("SELECT COUNT(1) > 0 FROM user WHERE shareCode = #{shareCode} AND isDelete = 0")
    boolean existsByShareCode(@Param("shareCode") String shareCode);
}