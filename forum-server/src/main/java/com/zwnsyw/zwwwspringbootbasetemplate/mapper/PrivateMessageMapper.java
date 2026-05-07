package com.zwnsyw.zwwwspringbootbasetemplate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.PrivateMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PrivateMessageMapper extends BaseMapper<PrivateMessage> {

    @Select("SELECT DISTINCT CASE WHEN senderId = #{userId} THEN receiverId ELSE senderId END " +
            "FROM private_message WHERE senderId = #{userId} OR receiverId = #{userId}")
    List<Long> selectConversationUserIds(@Param("userId") Long userId);
}
