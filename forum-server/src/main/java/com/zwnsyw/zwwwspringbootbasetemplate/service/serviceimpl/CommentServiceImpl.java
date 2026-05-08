package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.PageResult;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ThrowUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.CommentMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CommentAddDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CommentAdminQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CommentQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.CommentUpdateDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Comment;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import com.zwnsyw.zwwwspringbootbasetemplate.model.enums.CommentStatusEnum;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.CommentVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.CommentService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.NotificationService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PointsService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PostService;
import com.zwnsyw.zwwwspringbootbasetemplate.utils.SensitiveWordFilter;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final PostService postService;
    private final NotificationService notificationService;
    private final SensitiveWordFilter sensitiveWordFilter;
    private final PointsService pointsService;
    private final UserMapper userMapper;

    public CommentServiceImpl(PostService postService, NotificationService notificationService,
                              SensitiveWordFilter sensitiveWordFilter, PointsService pointsService,
                              UserMapper userMapper) {
        this.postService = postService;
        this.notificationService = notificationService;
        this.sensitiveWordFilter = sensitiveWordFilter;
        this.pointsService = pointsService;
        this.userMapper = userMapper;
    }

    @Override
    public PageResult<CommentVO> pageQuery(CommentQueryDTO dto) {
        Page<Comment> page = new Page<>(dto.getCurrent(), dto.getPageSize());
        LambdaQueryWrapper<Comment> qw = new LambdaQueryWrapper<>();
        qw.eq(Comment::getPostId, dto.getPostId())
          .eq(Comment::getStatus, CommentStatusEnum.VISIBLE.getCode());
        if (dto.getParentId() != null) {
            qw.eq(Comment::getParentId, dto.getParentId());
        } else {
            qw.isNull(Comment::getParentId).or().eq(Comment::getParentId, 0L);
        }

        if ("asc".equalsIgnoreCase(dto.getSortOrder())) {
            qw.orderByAsc(Comment::getCreateTime);
        } else {
            qw.orderByDesc(Comment::getCreateTime);
        }

        IPage<Comment> result = this.page(page, qw);
        List<CommentVO> voList = enrichWithUserInfo(result.getRecords());

        return PageResult.of(voList, result.getTotal(),
                (int) result.getCurrent(), (int) result.getSize());
    }

    @Override
    @Transactional
    public Long add(CommentAddDTO dto) {
        Long userId = SecurityUtils.requireUserId();
        checkUserBan(userId);
        Post post = postService.getById(dto.getPostId());
        ThrowUtils.throwIfNull(post, ErrorCode.POST_NOT_FOUND, "帖子不存在");

        Comment comment = new Comment();
        BeanUtils.copyProperties(dto, comment);
        comment.setContent(sensitiveWordFilter.filter(comment.getContent()));
        comment.setUserId(userId);
        comment.setLikeCount(0);
        comment.setStatus(CommentStatusEnum.VISIBLE.getCode());
        this.save(comment);

        post.setCommentCount(post.getCommentCount() + 1);
        postService.updateById(post);
        pointsService.addPoints(userId, 3, "COMMENT", "发表评论");

        if (!userId.equals(post.getUserId())) {
            notificationService.create(post.getUserId(), userId, "REPLY",
                    comment.getId(), "COMMENT", "评论了你的帖子");
        }
        if (dto.getReplyToUserId() != null && !dto.getReplyToUserId().equals(userId)) {
            notificationService.create(dto.getReplyToUserId(), userId, "REPLY",
                    comment.getId(), "COMMENT", "回复了你的评论");
        }

        return comment.getId();
    }

    @Override
    @Transactional
    public void update(CommentUpdateDTO dto) {
        Long userId = SecurityUtils.requireUserId();
        Comment comment = this.getById(dto.getId());
        ThrowUtils.throwIfNull(comment, ErrorCode.COMMENT_NOT_FOUND);
        ThrowUtils.throwIf(!comment.getUserId().equals(userId),
                ErrorCode.COMMENT_PERMISSION_DENIED);
        if (dto.getContent() != null && !dto.getContent().trim().isEmpty()) {
            comment.setContent(sensitiveWordFilter.filter(dto.getContent()));
        }
        this.updateById(comment);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Long userId = SecurityUtils.requireUserId();
        Comment comment = this.getById(id);
        ThrowUtils.throwIfNull(comment, ErrorCode.COMMENT_NOT_FOUND);
        ThrowUtils.throwIf(!comment.getUserId().equals(userId),
                ErrorCode.COMMENT_PERMISSION_DENIED);
        this.removeById(id);
        decrementPostCommentCount(comment.getPostId());
    }

    @Override
    @Transactional
    public void adminDelete(Long id) {
        Comment comment = this.getById(id);
        ThrowUtils.throwIfNull(comment, ErrorCode.COMMENT_NOT_FOUND);
        this.removeById(id);
        decrementPostCommentCount(comment.getPostId());
    }

    @Override
    public IPage<Comment> adminPageQuery(CommentAdminQueryDTO dto) {
        Page<Comment> page = new Page<>(dto.getCurrent(), dto.getPageSize());
        LambdaQueryWrapper<Comment> qw = new LambdaQueryWrapper<>();
        if (dto.getStatus() != null && !dto.getStatus().isEmpty()) {
            qw.eq(Comment::getStatus, dto.getStatus());
        }
        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            qw.like(Comment::getContent, dto.getKeyword());
        }
        if (dto.getUserId() != null) {
            qw.eq(Comment::getUserId, dto.getUserId());
        }
        if (dto.getPostId() != null) {
            qw.eq(Comment::getPostId, dto.getPostId());
        }
        qw.orderByDesc(Comment::getCreateTime);
        return this.page(page, qw);
    }

    @Override
    @Transactional
    public void adminBatchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return;
        for (Long id : ids) {
            Comment comment = this.getById(id);
            if (comment != null) {
                this.removeById(id);
                decrementPostCommentCount(comment.getPostId());
            }
        }
    }

    private void decrementPostCommentCount(Long postId) {
        Post post = postService.getById(postId);
        if (post != null && post.getCommentCount() > 0) {
            post.setCommentCount(post.getCommentCount() - 1);
            postService.updateById(post);
        }
    }

    private void checkUserBan(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) return;
        String status = user.getUserStatus();
        if (status == null) return;

        if (user.getBanUntil() != null && user.getBanUntil().isBefore(LocalDateTime.now())) {
            return;
        }

        if ("DISABLED".equals(status) || "BANNED".equals(status)) {
            ThrowUtils.throwIf(true, ErrorCode.FORBIDDEN, "您的账号已被封禁，无法执行此操作");
        }
        if ("MUTED_COMMENT".equals(status)) {
            ThrowUtils.throwIf(true, ErrorCode.FORBIDDEN, "您的评论权限已被管理员限制");
        }
    }

    private List<CommentVO> enrichWithUserInfo(List<Comment> comments) {
        if (comments.isEmpty()) return Collections.emptyList();

        Set<Long> userIds = new HashSet<>();
        for (Comment c : comments) {
            userIds.add(c.getUserId());
            if (c.getReplyToUserId() != null && c.getReplyToUserId() > 0) {
                userIds.add(c.getReplyToUserId());
            }
        }
        userIds.remove(0L);

        Map<Long, User> userMap = Collections.emptyMap();
        if (!userIds.isEmpty()) {
            userMap = userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
        }

        List<Long> parentIds = comments.stream()
                .map(Comment::getId)
                .collect(Collectors.toList());

        Map<Long, List<Comment>> repliesMap = Collections.emptyMap();
        if (!parentIds.isEmpty()) {
            List<Comment> childReplies = this.list(new LambdaQueryWrapper<Comment>()
                    .in(Comment::getParentId, parentIds)
                    .eq(Comment::getStatus, CommentStatusEnum.VISIBLE.getCode())
                    .orderByAsc(Comment::getCreateTime));
            repliesMap = childReplies.stream()
                    .collect(Collectors.groupingBy(Comment::getParentId));
        }

        Map<Long, User> finalUserMap = userMap;
        Map<Long, List<Comment>> finalRepliesMap = repliesMap;
        return comments.stream()
                .map(c -> toVO(c, finalUserMap, finalRepliesMap))
                .collect(Collectors.toList());
    }

    private CommentVO toVO(Comment c, Map<Long, User> userMap) {
        return toVO(c, userMap, Collections.emptyMap());
    }

    private CommentVO toVO(Comment c, Map<Long, User> userMap, Map<Long, List<Comment>> repliesMap) {
        CommentVO vo = new CommentVO();
        BeanUtils.copyProperties(c, vo);
        vo.setAuthorId(c.getUserId());

        User author = userMap.get(c.getUserId());
        if (author != null) {
            if (Integer.valueOf(1).equals(c.getIsAnonymous())) {
                vo.setAuthorName("匿名同学#" + (c.getAnonymousId() != null ? c.getAnonymousId() : ""));
                vo.setAuthorAvatar("https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png");
                vo.setAuthorId(null);
            } else {
                vo.setAuthorName(author.getUserName());
                vo.setAuthorAvatar(author.getUserAvatar());
            }
        }

        if (c.getReplyToUserId() != null && c.getReplyToUserId() > 0) {
            User replyTo = userMap.get(c.getReplyToUserId());
            if (replyTo != null) {
                // 如果回复的人也是匿名的，这里可能无法感知，
                // 但在需求里匿名主要是保护发送人的身份。此处先保持原逻辑，
                // 或者统一可以加上对被回复者的匿名判断。
                vo.setReplyToUserName(replyTo.getUserName());
            }
        }

        List<Comment> childComments = repliesMap.getOrDefault(c.getId(), Collections.emptyList());
        if (!childComments.isEmpty()) {
            vo.setReplies(childComments.stream()
                    .map(r -> toVO(r, userMap))
                    .collect(Collectors.toList()));
        }

        return vo;
    }
}
