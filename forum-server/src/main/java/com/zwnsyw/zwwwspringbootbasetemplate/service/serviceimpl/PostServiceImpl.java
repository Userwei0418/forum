package com.zwnsyw.zwwwspringbootbasetemplate.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ThrowUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.CategoryMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.PostAttachmentMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.PostMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.PostTagMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.TagMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.UserMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostAddDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostQueryDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.dto.PostUpdateDTO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Category;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.PostAttachment;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.PostTag;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Tag;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.User;
import com.zwnsyw.zwwwspringbootbasetemplate.model.enums.PostStatusEnum;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.PostAttachmentVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.PostDetailVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.PostVO;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.TagVO;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.service.AuditService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.FollowService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.NotificationService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PointsService;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PostService;
import com.zwnsyw.zwwwspringbootbasetemplate.utils.SensitiveWordFilter;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    private final PostTagMapper postTagMapper;
    private final TagMapper tagMapper;
    private final PostAttachmentMapper attachmentMapper;
    private final CategoryMapper categoryMapper;
    private final FollowService followService;
    private final SensitiveWordFilter sensitiveWordFilter;
    private final PointsService pointsService;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final UserMapper userMapper;

    public PostServiceImpl(PostTagMapper postTagMapper, TagMapper tagMapper,
                           PostAttachmentMapper attachmentMapper, CategoryMapper categoryMapper,
                           FollowService followService, SensitiveWordFilter sensitiveWordFilter,
                           PointsService pointsService, AuditService auditService,
                           NotificationService notificationService, UserMapper userMapper) {
        this.postTagMapper = postTagMapper;
        this.tagMapper = tagMapper;
        this.attachmentMapper = attachmentMapper;
        this.categoryMapper = categoryMapper;
        this.followService = followService;
        this.sensitiveWordFilter = sensitiveWordFilter;
        this.pointsService = pointsService;
        this.auditService = auditService;
        this.notificationService = notificationService;
        this.userMapper = userMapper;
    }

    @Override
    public IPage<?> pageQuery(PostQueryDTO dto) {
        Page<PostVO> page = new Page<>(dto.getCurrent(), dto.getPageSize());
        QueryWrapper<?> qw = new QueryWrapper<>();
        qw.eq("p.isDelete", 0);
        if (dto.getStatus() != null && !dto.getStatus().isEmpty()) {
            qw.eq("p.status", dto.getStatus());
        } else {
            qw.eq("p.status", PostStatusEnum.PUBLISHED.getCode());
        }

        if (dto.getCategoryId() != null) {
            qw.eq("p.categoryId", dto.getCategoryId());
        }
        if (dto.getUserId() != null) {
            qw.eq("p.userId", dto.getUserId());
        }
        if (dto.getIsTop() != null) {
            qw.eq("p.isTop", dto.getIsTop());
        }
        if (dto.getIsFeatured() != null) {
            qw.eq("p.isFeatured", dto.getIsFeatured());
        }
        if (dto.getPostType() != null && !dto.getPostType().isEmpty()) {
            qw.eq("p.postType", dto.getPostType());
        }
        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            qw.and(w -> w.like("p.title", dto.getKeyword()).or().like("p.content", dto.getKeyword()));
        }
        if (dto.getTagId() != null) {
            qw.exists("SELECT 1 FROM post_tag pt WHERE pt.postId = p.id AND pt.tagId = " + dto.getTagId());
        }

        // 关注流：查询关注用户的帖子
        if (dto.getFollowingUserId() != null) {
            List<Long> followedIds = followService.getFollowing(dto.getFollowingUserId(), "USER", 1, 1000)
                    .stream().map(u -> u.getId()).collect(Collectors.toList());
            if (followedIds.isEmpty()) {
                followedIds.add(-1L);
            }
            String ids = followedIds.stream().map(String::valueOf).collect(Collectors.joining(","));
            qw.inSql("p.userId", ids);
        }

        // 置顶帖子始终排在最前
        qw.orderByDesc("p.isTop");

        String sortField = dto.getSortField() != null ? dto.getSortField() : "p.createTime";
        boolean isAsc = "asc".equalsIgnoreCase(dto.getSortOrder());
        if ("hotness".equals(sortField)) {
            qw.orderByDesc("(p.likeCount * 3 + p.commentCount * 2 + p.viewCount * 0.1)");
        } else {
            qw.orderBy(true, !isAsc, sortField);
        }

        IPage<PostVO> result = baseMapper.selectPostPage(page, qw);
        if (result.getRecords() != null) {
            List<Long> postIds = result.getRecords().stream().map(PostVO::getId).collect(Collectors.toList());
            if (!postIds.isEmpty()) {
                Map<Long, List<TagVO>> tagMap = loadTagsGrouped(postIds);
                result.getRecords().forEach(vo -> {
                    vo.setTags(tagMap.getOrDefault(vo.getId(), java.util.Collections.emptyList()));

                    // 匿名脱敏处理
                    if (Integer.valueOf(1).equals(vo.getIsAnonymous())) {
                        vo.setAuthorName("匿名同学#" + (vo.getAnonymousId() != null ? vo.getAnonymousId() : ""));
                        vo.setAuthorAvatar("https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"); // 默认匿名头像
                        vo.setAuthorId(null); // 隐藏真实的 authorId
                    }
                });
            }
        }
        return result;
    }

    @Override
    public PostDetailVO getDetailVO(Long id) {
        Post post = this.getById(id);
        ThrowUtils.throwIfNull(post, ErrorCode.POST_NOT_FOUND);
        ThrowUtils.throwIf(post.getIsDelete() == 1, ErrorCode.POST_NOT_FOUND);

        PostDetailVO vo = new PostDetailVO();
        BeanUtils.copyProperties(post, vo);
        vo.setAuthorId(post.getUserId());
        vo.setTags(loadTags(post.getId()));

        PostVO base = baseMapper.selectPostById(id);
        if (base != null) {
            if (Integer.valueOf(1).equals(post.getIsAnonymous())) {
                vo.setAuthorName("匿名同学#" + (post.getAnonymousId() != null ? post.getAnonymousId() : ""));
                vo.setAuthorAvatar("https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png");
                vo.setAuthorId(null);
            } else {
                vo.setAuthorName(base.getAuthorName());
                vo.setAuthorAvatar(base.getAuthorAvatar());
            }
            vo.setCategoryName(base.getCategoryName());
        }

        return vo;
    }

    @Override
    @Transactional
    public Long add(PostAddDTO dto) {
        Long userId = SecurityUtils.requireUserId();
        checkUserBan(userId, "POST");
        Post post = new Post();
        BeanUtils.copyProperties(dto, post);
        post.setUserId(userId);
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setFavoriteCount(0);

        post.setTitle(sensitiveWordFilter.filter(post.getTitle()));
        post.setContent(sensitiveWordFilter.filter(post.getContent()));

        if (dto.getIsDraft() == 1) {
            post.setStatus(PostStatusEnum.DRAFT.getCode());
        } else {
            post.setStatus(PostStatusEnum.PUBLISHED.getCode());
        }

        this.save(post);

        if (dto.getIsAnonymous() != null && dto.getIsAnonymous() == 1) {
            String raw = userId + "-" + post.getId() + "-forum";
            post.setAnonymousId(Integer.toHexString(raw.hashCode()).substring(0, 6));
            this.updateById(post);
        }

        if (dto.getTagIds() != null && !dto.getTagIds().isEmpty()) {
            bindTags(post.getId(), dto.getTagIds());
        }

        if (dto.getIsDraft() != 1 && PostStatusEnum.PUBLISHED.getCode().equals(post.getStatus())) {
            Category cat = categoryMapper.selectById(dto.getCategoryId());
            if (cat != null) {
                cat.setPostCount(cat.getPostCount() + 1);
                categoryMapper.updateById(cat);
            }
            pointsService.addPoints(userId, 10, "POST", "发布帖子");
        }

        return post.getId();
    }

    @Override
    @Transactional
    public void update(PostUpdateDTO dto) {
        Long userId = SecurityUtils.requireUserId();
        Post post = this.getById(dto.getId());
        ThrowUtils.throwIfNull(post, ErrorCode.POST_NOT_FOUND);
        ThrowUtils.throwIf(!post.getUserId().equals(userId), ErrorCode.POST_PERMISSION_DENIED);

        if (dto.getTitle() != null) post.setTitle(dto.getTitle());
        if (dto.getContent() != null) post.setContent(dto.getContent());
        if (dto.getContentHtml() != null) post.setContentHtml(dto.getContentHtml());
        if (dto.getPostType() != null) post.setPostType(dto.getPostType());
        if (dto.getIsAnonymous() != null) post.setIsAnonymous(dto.getIsAnonymous());
        this.updateById(post);

        if (dto.getTagIds() != null) {
            postTagMapper.delete(new LambdaQueryWrapper<PostTag>().eq(PostTag::getPostId, post.getId()));
            bindTags(post.getId(), dto.getTagIds());
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Long userId = SecurityUtils.requireUserId();
        Post post = this.getById(id);
        ThrowUtils.throwIfNull(post, ErrorCode.POST_NOT_FOUND);
        ThrowUtils.throwIf(!post.getUserId().equals(userId), ErrorCode.POST_PERMISSION_DENIED);
        this.removeById(id);
        decrementCategoryPostCount(post.getCategoryId());
    }

    @Override
    @Transactional
    public void adminDelete(Long id) {
        Long adminId = SecurityUtils.requireUserId();
        Post post = this.getById(id);
        ThrowUtils.throwIfNull(post, ErrorCode.POST_NOT_FOUND);
        this.removeById(id);
        decrementCategoryPostCount(post.getCategoryId());
        notificationService.create(post.getUserId(), adminId, "SYSTEM",
                id, "POST", "你的帖子已被管理员删除");
    }

    private void decrementCategoryPostCount(Long categoryId) {
        Category cat = categoryMapper.selectById(categoryId);
        if (cat != null && cat.getPostCount() > 0) {
            cat.setPostCount(cat.getPostCount() - 1);
            categoryMapper.updateById(cat);
        }
    }

    @Override
    @Transactional
    public void updateStatus(Long id, String status) {
        Long adminId = SecurityUtils.requireUserId();
        Post post = this.getById(id);
        ThrowUtils.throwIfNull(post, ErrorCode.POST_NOT_FOUND);

        String oldStatus = post.getStatus();
        post.setStatus(status);
        this.updateById(post);

        String title = post.getTitle();
        if (title != null && title.length() > 200) title = title.substring(0, 200);
        auditService.record(id, "POST", title, status, adminId, null);

        // 发布通过：补计数+积分
        if (PostStatusEnum.PUBLISHED.getCode().equals(status)
                && !PostStatusEnum.PUBLISHED.getCode().equals(oldStatus)) {
            Category cat = categoryMapper.selectById(post.getCategoryId());
            if (cat != null) {
                cat.setPostCount(cat.getPostCount() + 1);
                categoryMapper.updateById(cat);
            }
            pointsService.addPoints(post.getUserId(), 10, "POST", "发布帖子");
            notificationService.create(post.getUserId(), adminId, "SYSTEM",
                    id, "POST", "你的帖子已通过审核并发布");
        }

        // 下架：减计数
        if (PostStatusEnum.HIDDEN.getCode().equals(status)
                && PostStatusEnum.PUBLISHED.getCode().equals(oldStatus)) {
            decrementCategoryPostCount(post.getCategoryId());
            notificationService.create(post.getUserId(), adminId, "SYSTEM",
                    id, "POST", "你的帖子已被管理员下架");
        }

        // 退回草稿：减计数
        if (PostStatusEnum.DRAFT.getCode().equals(status)
                && PostStatusEnum.PUBLISHED.getCode().equals(oldStatus)) {
            decrementCategoryPostCount(post.getCategoryId());
            notificationService.create(post.getUserId(), adminId, "SYSTEM",
                    id, "POST", "你的帖子已被退回草稿箱");
        }

        // 拒绝
        if (PostStatusEnum.REJECTED.getCode().equals(status)) {
            notificationService.create(post.getUserId(), adminId, "SYSTEM",
                    id, "POST", "你的帖子未通过审核，请联系管理员");
        }
    }

    @Override
    @Transactional
    public void setFeatured(Long id, Integer isFeatured) {
        Post post = this.getById(id);
        ThrowUtils.throwIfNull(post, ErrorCode.POST_NOT_FOUND);
        post.setIsFeatured(isFeatured);
        this.updateById(post);
    }

    @Override
    @Transactional
    public void setTop(Long id, Integer isTop) {
        Post post = this.getById(id);
        ThrowUtils.throwIfNull(post, ErrorCode.POST_NOT_FOUND);
        post.setIsTop(isTop);
        this.updateById(post);
    }

    @Override
    public void incrementViewCount(Long id) {
        Post post = this.getById(id);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            this.updateById(post);
        }
    }

    @Override
    public List<PostVO> getUserDrafts(Long userId) {
        List<Post> drafts = this.list(new LambdaQueryWrapper<Post>()
                .eq(Post::getUserId, userId)
                .eq(Post::getStatus, PostStatusEnum.DRAFT.getCode())
                .orderByDesc(Post::getUpdateTime));
        return drafts.stream().map(p -> {
            PostVO vo = new PostVO();
            BeanUtils.copyProperties(p, vo);
            vo.setAuthorId(p.getUserId());
            vo.setCategoryId(p.getCategoryId());
            vo.setTags(loadTags(p.getId()));
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void publishDraft(Long id) {
        Long userId = SecurityUtils.requireUserId();
        Post post = this.getById(id);
        ThrowUtils.throwIfNull(post, ErrorCode.POST_NOT_FOUND);
        ThrowUtils.throwIf(!post.getUserId().equals(userId), ErrorCode.POST_PERMISSION_DENIED);

        post.setStatus(PostStatusEnum.PUBLISHED.getCode());
        this.updateById(post);

        Category cat = categoryMapper.selectById(post.getCategoryId());
        if (cat != null) {
            cat.setPostCount(cat.getPostCount() + 1);
            categoryMapper.updateById(cat);
        }
    }

    @Override
    public List<PostAttachmentVO> getAttachments(Long postId) {
        return attachmentMapper.selectList(
                        new LambdaQueryWrapper<PostAttachment>().eq(PostAttachment::getPostId, postId))
                .stream().map(a -> {
                    PostAttachmentVO vo = new PostAttachmentVO();
                    BeanUtils.copyProperties(a, vo);
                    return vo;
                }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteAttachment(Long attachmentId) {
        attachmentMapper.deleteById(attachmentId);
    }

    @Override
    @Transactional
    public Long addAttachment(Long postId, String fileName, String fileUrl, Long fileSize, String fileType) {
        PostAttachment a = new PostAttachment();
        a.setPostId(postId);
        a.setFileName(fileName);
        a.setFileUrl(fileUrl);
        a.setFileSize(fileSize);
        a.setFileType(fileType);
        attachmentMapper.insert(a);
        return a.getId();
    }

    private void bindTags(Long postId, List<Long> tagIds) {
        for (Long tagId : tagIds) {
            PostTag pt = new PostTag();
            pt.setPostId(postId);
            pt.setTagId(tagId);
            postTagMapper.insert(pt);
            Tag tag = tagMapper.selectById(tagId);
            if (tag != null) {
                tag.setUseCount(tag.getUseCount() + 1);
                tagMapper.updateById(tag);
            }
        }
    }

    private List<TagVO> loadTags(Long postId) {
        List<Long> tagIds = postTagMapper.selectList(
                        new LambdaQueryWrapper<PostTag>().eq(PostTag::getPostId, postId))
                .stream().map(PostTag::getTagId).collect(Collectors.toList());
        if (tagIds.isEmpty()) return Collections.emptyList();
        return tagMapper.selectBatchIds(tagIds).stream()
                .map(this::toTagVO)
                .collect(Collectors.toList());
    }

    private Map<Long, List<TagVO>> loadTagsGrouped(List<Long> postIds) {
        List<PostTag> pts = postTagMapper.selectList(
                new LambdaQueryWrapper<PostTag>().in(PostTag::getPostId, postIds));
        if (pts.isEmpty()) return Collections.emptyMap();
        List<Long> allTagIds = pts.stream().map(PostTag::getTagId).distinct().collect(Collectors.toList());
        Map<Long, Tag> tagMap = tagMapper.selectBatchIds(allTagIds).stream()
                .collect(Collectors.toMap(Tag::getId, t -> t, (a, b) -> a));
        return pts.stream()
                .collect(Collectors.groupingBy(PostTag::getPostId,
                        Collectors.mapping(pt -> {
                            Tag tag = tagMap.get(pt.getTagId());
                            return tag != null ? toTagVO(tag) : new TagVO();
                        }, Collectors.toList())));
    }

    private TagVO toTagVO(Tag tag) {
        TagVO vo = new TagVO();
        vo.setId(tag.getId());
        vo.setName(tag.getName());
        vo.setCategory(tag.getCategory());
        vo.setUseCount(tag.getUseCount());
        vo.setIsOfficial(tag.getIsOfficial());
        return vo;
    }

    private void checkUserBan(Long userId, String action) {
        User user = userMapper.selectById(userId);
        if (user == null) return;
        String status = user.getUserStatus();
        if (status == null) return;

        // 检查定时封禁是否已过期
        if (user.getBanUntil() != null && user.getBanUntil().isBefore(LocalDateTime.now())) {
            return; // ban expired, allow action
        }

        if ("DISABLED".equals(status) || "BANNED".equals(status)) {
            ThrowUtils.throwIf(true, ErrorCode.FORBIDDEN, "您的账号已被封禁，无法执行此操作");
        }
        if ("MUTED_POST".equals(status) && "POST".equals(action)) {
            ThrowUtils.throwIf(true, ErrorCode.FORBIDDEN, "您的发帖权限已被管理员限制");
        }
        if ("MUTED_COMMENT".equals(status) && "COMMENT".equals(action)) {
            ThrowUtils.throwIf(true, ErrorCode.FORBIDDEN, "您的评论权限已被管理员限制");
        }
    }
}
