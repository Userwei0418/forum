package com.zwnsyw.zwwwspringbootbasetemplate.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.PostVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PostMapper extends BaseMapper<Post> {

    @Select("SELECT p.id, p.title, p.postType, p.isTop, p.isFeatured, p.viewCount, p.likeCount, " +
            "p.status, p.commentCount, p.createTime, p.isAnonymous, p.anonymousId, p.userId AS authorId, u.userName AS authorName, u.userAvatar AS authorAvatar, " +
            "p.categoryId, c.name AS categoryName " +
            "FROM post p " +
            "LEFT JOIN user u ON p.userId = u.id " +
            "LEFT JOIN category c ON p.categoryId = c.id " +
            "${ew.customSqlSegment}")
    IPage<PostVO> selectPostPage(Page<?> page, @Param("ew") QueryWrapper<?> queryWrapper);

    @Select("SELECT p.id, p.isAnonymous, p.anonymousId, p.userId AS authorId, u.userName AS authorName, u.userAvatar AS authorAvatar, " +
            "c.name AS categoryName " +
            "FROM post p " +
            "LEFT JOIN user u ON p.userId = u.id " +
            "LEFT JOIN category c ON p.categoryId = c.id " +
            "WHERE p.id = #{id}")
    PostVO selectPostById(@Param("id") Long id);

    @Select("<script>" +
            "SELECT p.id, p.title, p.postType, p.isTop, p.isFeatured, p.viewCount, p.likeCount, " +
            "p.status, p.commentCount, p.createTime, p.isAnonymous, p.anonymousId, p.userId AS authorId, u.userName AS authorName, u.userAvatar AS authorAvatar, " +
            "p.categoryId, c.name AS categoryName " +
            "FROM post p " +
            "LEFT JOIN user u ON p.userId = u.id " +
            "LEFT JOIN category c ON p.categoryId = c.id " +
            "WHERE p.id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    List<PostVO> selectPostByIds(@Param("ids") List<Long> ids);
}
