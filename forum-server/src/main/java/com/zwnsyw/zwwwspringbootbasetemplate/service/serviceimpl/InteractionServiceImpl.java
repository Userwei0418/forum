package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.CommentMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.PostMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserFavoriteMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserLikeMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Comment;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserFavorite;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.UserLike;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.PostVO;
import com.zwnsyw.zwwwspringbootbasetemplate.service.InteractionService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.NotificationService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PointsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class InteractionServiceImpl extends ServiceImpl<UserLikeMapper, UserLike> implements InteractionService {

    private final UserFavoriteMapper favoriteMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final NotificationService notificationService;
    private final PointsService pointsService;

    public InteractionServiceImpl(UserFavoriteMapper favoriteMapper, PostMapper postMapper,
                                  CommentMapper commentMapper, NotificationService notificationService,
                                  PointsService pointsService) {
        this.favoriteMapper = favoriteMapper;
        this.postMapper = postMapper;
        this.commentMapper = commentMapper;
        this.notificationService = notificationService;
        this.pointsService = pointsService;
    }

    @Override
    @Transactional
    public boolean toggleLike(Long userId, Long targetId, String targetType) {
        LambdaQueryWrapper<UserLike> qw = new LambdaQueryWrapper<>();
        qw.eq(UserLike::getUserId, userId)
          .eq(UserLike::getTargetId, targetId)
          .eq(UserLike::getTargetType, targetType);
        UserLike existing = this.getOne(qw);
        boolean liked;
        if (existing != null) {
            this.removeById(existing.getId());
            liked = false;
        } else {
            UserLike like = new UserLike();
            like.setUserId(userId);
            like.setTargetId(targetId);
            like.setTargetType(targetType);
            this.save(like);
            liked = true;
        }

        int delta = liked ? 1 : -1;
        if ("POST".equals(targetType)) {
            Post post = postMapper.selectById(targetId);
            if (post != null) {
                post.setLikeCount(Math.max(0, post.getLikeCount() + delta));
                postMapper.updateById(post);
                if (liked) {
                    notificationService.create(post.getUserId(), userId, "LIKE",
                            targetId, "POST", "赞了你的帖子");
                    pointsService.addPoints(post.getUserId(), 2, "LIKE_RECEIVED", "帖子被赞");
                }
            }
        } else if ("COMMENT".equals(targetType)) {
            Comment comment = commentMapper.selectById(targetId);
            if (comment != null) {
                comment.setLikeCount(Math.max(0, comment.getLikeCount() + delta));
                commentMapper.updateById(comment);
                if (liked) {
                    notificationService.create(comment.getUserId(), userId, "LIKE",
                            targetId, "COMMENT", "赞了你的评论");
                    pointsService.addPoints(comment.getUserId(), 2, "LIKE_RECEIVED", "评论被赞");
                }
            }
        }

        return liked;
    }

    @Override
    public boolean isLiked(Long userId, Long targetId, String targetType) {
        if (userId == null) return false;
        return this.count(new LambdaQueryWrapper<UserLike>()
                .eq(UserLike::getUserId, userId)
                .eq(UserLike::getTargetId, targetId)
                .eq(UserLike::getTargetType, targetType)) > 0;
    }

    // --- favorites ---

    @Override
    @Transactional
    public boolean toggleFavorite(Long userId, Long postId) {
        LambdaQueryWrapper<UserFavorite> qw = new LambdaQueryWrapper<>();
        qw.eq(UserFavorite::getUserId, userId).eq(UserFavorite::getPostId, postId);
        UserFavorite existing = favoriteMapper.selectOne(qw);
        if (existing != null) {
            favoriteMapper.deleteById(existing.getId());
            return false;
        }
        UserFavorite f = new UserFavorite();
        f.setUserId(userId);
        f.setPostId(postId);
        favoriteMapper.insert(f);
        return true;
    }

    @Override
    public boolean isFavorited(Long userId, Long postId) {
        if (userId == null) return false;
        return favoriteMapper.selectCount(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getPostId, postId)) > 0;
    }

    @Override
    public List<PostVO> getFavoritePosts(Long userId, int page, int pageSize) {
        Page<UserFavorite> pg = new Page<>(page, pageSize);
        List<Long> postIds = favoriteMapper.selectPage(pg, new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .orderByDesc(UserFavorite::getCreateTime))
                .getRecords().stream().map(UserFavorite::getPostId).collect(Collectors.toList());
        if (postIds.isEmpty()) return java.util.Collections.emptyList();
        return postMapper.selectPostByIds(postIds);
    }
}
