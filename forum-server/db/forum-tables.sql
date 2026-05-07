-- ============================================================
-- 码上校园 - 论坛业务表结构
-- 命名规范：camelCase 列名，与现有 user/role/permission 表一致
-- ============================================================

USE forum;

-- ==================== 板块模块 ====================

-- 板块/分区表（两级结构：parentId=0 为大板块，否则为子板块）
CREATE TABLE IF NOT EXISTS category
(
    id          BIGINT AUTO_INCREMENT COMMENT '板块ID' PRIMARY KEY,
    parentId    BIGINT        DEFAULT 0                 NOT NULL COMMENT '父板块ID（0为顶级板块）',
    name        VARCHAR(64)                             NOT NULL COMMENT '板块名称',
    icon        VARCHAR(256)                            NULL COMMENT '板块图标',
    description VARCHAR(512)                            NULL COMMENT '板块描述',
    sort        INT           DEFAULT 0                 NOT NULL COMMENT '排序',
    postCount   INT           DEFAULT 0                 NOT NULL COMMENT '帖子数',
    isAnonymous TINYINT       DEFAULT 0                 NOT NULL COMMENT '是否允许匿名发帖（0否1是）',
    status      TINYINT       DEFAULT 1                 NOT NULL COMMENT '状态（1启用 0禁用）',
    createTime  DATETIME      DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    updateTime  DATETIME      DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    isDelete    TINYINT       DEFAULT 0                 NOT NULL COMMENT '是否删除',
    INDEX idx_parentId (parentId),
    INDEX idx_sort (sort),
    INDEX idx_status (status)
) COMMENT '板块' COLLATE = utf8mb4_unicode_ci;

-- 板块版主关联表
CREATE TABLE IF NOT EXISTS category_moderator
(
    id         BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    categoryId BIGINT                              NOT NULL COMMENT '板块ID',
    userId     BIGINT                              NOT NULL COMMENT '用户ID（版主）',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    UNIQUE KEY uk_category_user (categoryId, userId),
    INDEX idx_categoryId (categoryId),
    INDEX idx_userId (userId)
) COMMENT '板块版主' COLLATE = utf8mb4_unicode_ci;

-- ==================== 帖子模块 ====================

-- 帖子表
CREATE TABLE IF NOT EXISTS post
(
    id            BIGINT AUTO_INCREMENT COMMENT '帖子ID' PRIMARY KEY,
    userId        BIGINT                              NOT NULL COMMENT '作者ID',
    categoryId    BIGINT                              NOT NULL COMMENT '板块ID',
    title         VARCHAR(256)                        NOT NULL COMMENT '标题',
    content       MEDIUMTEXT                          NOT NULL COMMENT 'Markdown原文',
    contentHtml   MEDIUMTEXT                          NULL COMMENT '渲染后HTML',
    postType      VARCHAR(20)  DEFAULT 'NORMAL'       NOT NULL COMMENT '帖子类型（NORMAL/RESOURCE/JOB/QUESTION）',
    isAnonymous   TINYINT      DEFAULT 0              NOT NULL COMMENT '是否匿名',
    anonymousId   VARCHAR(32)                         NULL COMMENT '匿名编号（同帖内唯一）',
    viewCount     INT          DEFAULT 0              NOT NULL COMMENT '浏览量',
    likeCount     INT          DEFAULT 0              NOT NULL COMMENT '点赞数',
    commentCount  INT          DEFAULT 0              NOT NULL COMMENT '评论数',
    favoriteCount INT          DEFAULT 0              NOT NULL COMMENT '收藏数',
    isTop         TINYINT      DEFAULT 0              NOT NULL COMMENT '是否置顶',
    isFeatured    TINYINT      DEFAULT 0              NOT NULL COMMENT '是否加精',
    isDraft       TINYINT      DEFAULT 0              NOT NULL COMMENT '是否草稿',
    status        VARCHAR(20)  DEFAULT 'PUBLISHED'    NOT NULL COMMENT '状态（DRAFT/PENDING/PUBLISHED/REJECTED/HIDDEN）',
    createTime    DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    updateTime    DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    isDelete      TINYINT      DEFAULT 0              NOT NULL COMMENT '是否删除',
    INDEX idx_userId (userId),
    INDEX idx_categoryId (categoryId),
    INDEX idx_status (status),
    INDEX idx_createTime (createTime),
    INDEX idx_isTop_isFeatured (isTop, isFeatured),
    FULLTEXT INDEX ft_title_content (title, content) WITH PARSER ngram
) COMMENT '帖子' COLLATE = utf8mb4_unicode_ci;

-- 帖子附件表
CREATE TABLE IF NOT EXISTS post_attachment
(
    id         BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    postId     BIGINT                              NOT NULL COMMENT '帖子ID',
    fileName   VARCHAR(256)                        NOT NULL COMMENT '文件名',
    fileUrl    VARCHAR(1024)                       NOT NULL COMMENT '文件URL',
    fileSize   BIGINT       DEFAULT 0              NOT NULL COMMENT '文件大小（字节）',
    fileType   VARCHAR(32)                         NOT NULL COMMENT '文件类型（image/pdf/zip等）',
    createTime DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    isDelete   TINYINT      DEFAULT 0              NOT NULL COMMENT '是否删除',
    INDEX idx_postId (postId)
) COMMENT '帖子附件' COLLATE = utf8mb4_unicode_ci;

-- ==================== 标签模块 ====================

CREATE TABLE IF NOT EXISTS tag
(
    id         BIGINT AUTO_INCREMENT COMMENT '标签ID' PRIMARY KEY,
    name       VARCHAR(64)                             NOT NULL COMMENT '标签名',
    category   VARCHAR(32)  DEFAULT 'GENERAL'          NOT NULL COMMENT '标签分类（GENERAL/COURSE/JOB/TECH）',
    useCount   INT          DEFAULT 0                  NOT NULL COMMENT '使用次数',
    isOfficial TINYINT      DEFAULT 0                  NOT NULL COMMENT '是否官方预置',
    status     TINYINT      DEFAULT 1                  NOT NULL COMMENT '状态（1启用 0禁用）',
    createTime DATETIME     DEFAULT CURRENT_TIMESTAMP  NOT NULL COMMENT '创建时间',
    isDelete   TINYINT      DEFAULT 0                  NOT NULL COMMENT '是否删除',
    UNIQUE KEY uk_name (name),
    INDEX idx_category (category),
    INDEX idx_useCount (useCount)
) COMMENT '标签' COLLATE = utf8mb4_unicode_ci;

-- 帖子标签关联表
CREATE TABLE IF NOT EXISTS post_tag
(
    id     BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    postId BIGINT NOT NULL COMMENT '帖子ID',
    tagId  BIGINT NOT NULL COMMENT '标签ID',
    UNIQUE KEY uk_post_tag (postId, tagId),
    INDEX idx_postId (postId),
    INDEX idx_tagId (tagId)
) COMMENT '帖子标签' COLLATE = utf8mb4_unicode_ci;

-- ==================== 评论模块 ====================

CREATE TABLE IF NOT EXISTS comment
(
    id            BIGINT AUTO_INCREMENT COMMENT '评论ID' PRIMARY KEY,
    postId        BIGINT                              NOT NULL COMMENT '帖子ID',
    userId        BIGINT                              NOT NULL COMMENT '评论者ID',
    parentId      BIGINT       DEFAULT 0              NOT NULL COMMENT '父评论ID（0为顶级评论）',
    replyToUserId BIGINT                              NULL COMMENT '回复目标用户ID',
    content       TEXT                                NOT NULL COMMENT '评论内容',
    likeCount     INT          DEFAULT 0              NOT NULL COMMENT '点赞数',
    isAnonymous   TINYINT      DEFAULT 0              NOT NULL COMMENT '是否匿名',
    anonymousId   VARCHAR(32)                         NULL COMMENT '匿名编号',
    status        VARCHAR(20)  DEFAULT 'VISIBLE'      NOT NULL COMMENT '状态（VISIBLE/HIDDEN/PENDING）',
    createTime    DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    isDelete      TINYINT      DEFAULT 0              NOT NULL COMMENT '是否删除',
    INDEX idx_postId (postId),
    INDEX idx_userId (userId),
    INDEX idx_parentId (parentId),
    INDEX idx_createTime (createTime)
) COMMENT '评论' COLLATE = utf8mb4_unicode_ci;

-- ==================== 互动模块 ====================

-- 点赞表（帖子+评论通用）
CREATE TABLE IF NOT EXISTS user_like
(
    id         BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    userId     BIGINT                              NOT NULL COMMENT '用户ID',
    targetId   BIGINT                              NOT NULL COMMENT '目标ID',
    targetType VARCHAR(20)                         NOT NULL COMMENT '目标类型（POST/COMMENT）',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    UNIQUE KEY uk_user_target (userId, targetId, targetType),
    INDEX idx_targetId_type (targetId, targetType)
) COMMENT '点赞' COLLATE = utf8mb4_unicode_ci;

-- 收藏表
CREATE TABLE IF NOT EXISTS user_favorite
(
    id         BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    userId     BIGINT                              NOT NULL COMMENT '用户ID',
    postId     BIGINT                              NOT NULL COMMENT '帖子ID',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    UNIQUE KEY uk_user_post (userId, postId),
    INDEX idx_userId (userId),
    INDEX idx_postId (postId)
) COMMENT '收藏' COLLATE = utf8mb4_unicode_ci;

-- 关注表（关注用户/标签/板块）
CREATE TABLE IF NOT EXISTS user_follow
(
    id          BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    followerId  BIGINT                              NOT NULL COMMENT '关注者ID',
    followingId BIGINT                              NOT NULL COMMENT '被关注目标ID',
    followType  VARCHAR(20)                         NOT NULL COMMENT '关注类型（USER/TAG/CATEGORY）',
    createTime  DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    UNIQUE KEY uk_follower_following (followerId, followingId, followType),
    INDEX idx_followerId (followerId),
    INDEX idx_followingId_type (followingId, followType)
) COMMENT '关注' COLLATE = utf8mb4_unicode_ci;

-- ==================== 消息模块 ====================

-- 通知表
CREATE TABLE IF NOT EXISTS notification
(
    id         BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    userId     BIGINT                              NOT NULL COMMENT '接收者ID',
    senderId   BIGINT                              NULL COMMENT '发送者ID（系统通知为空）',
    type       VARCHAR(32)                         NOT NULL COMMENT '通知类型（REPLY/LIKE/FOLLOW/AT/SYSTEM）',
    targetId   BIGINT                              NULL COMMENT '关联目标ID',
    targetType VARCHAR(20)                         NULL COMMENT '关联目标类型（POST/COMMENT）',
    content    VARCHAR(512)                        NULL COMMENT '通知内容摘要',
    isRead     TINYINT      DEFAULT 0              NOT NULL COMMENT '是否已读',
    createTime DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    INDEX idx_userId_isRead (userId, isRead),
    INDEX idx_createTime (createTime)
) COMMENT '通知' COLLATE = utf8mb4_unicode_ci;

-- 私信表
CREATE TABLE IF NOT EXISTS private_message
(
    id          BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    senderId    BIGINT                              NOT NULL COMMENT '发送者ID',
    receiverId  BIGINT                              NOT NULL COMMENT '接收者ID',
    content     TEXT                                NOT NULL COMMENT '消息内容',
    isConfirmed TINYINT      DEFAULT 0              NOT NULL COMMENT '是否已确认会话（双向确认制）',
    isRead      TINYINT      DEFAULT 0              NOT NULL COMMENT '是否已读',
    status      VARCHAR(20)  DEFAULT 'NORMAL'       NOT NULL COMMENT '状态（NORMAL/FILTERED/DELETED）',
    createTime  DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    INDEX idx_senderId (senderId),
    INDEX idx_receiverId (receiverId),
    INDEX idx_createTime (createTime)
) COMMENT '私信' COLLATE = utf8mb4_unicode_ci;

-- ==================== 积分模块 ====================

-- 用户积分表
CREATE TABLE IF NOT EXISTS user_points
(
    id     BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    userId BIGINT NOT NULL COMMENT '用户ID',
    points INT    DEFAULT 0 NOT NULL COMMENT '当前积分',
    level  INT    DEFAULT 1 NOT NULL COMMENT '等级',
    exp    INT    DEFAULT 0 NOT NULL COMMENT '经验值',
    UNIQUE KEY uk_userId (userId)
) COMMENT '用户积分' COLLATE = utf8mb4_unicode_ci;

-- 积分记录表
CREATE TABLE IF NOT EXISTS points_record
(
    id          BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    userId      BIGINT                              NOT NULL COMMENT '用户ID',
    points      INT                                 NOT NULL COMMENT '积分变动（正为获得，负为消耗）',
    type        VARCHAR(32)                         NOT NULL COMMENT '类型（POST/LIKE/FEATURED/CHECK_IN/INVITE）',
    description VARCHAR(256)                        NULL COMMENT '描述',
    createTime  DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    INDEX idx_userId (userId),
    INDEX idx_createTime (createTime)
) COMMENT '积分记录' COLLATE = utf8mb4_unicode_ci;

-- 勋章表
CREATE TABLE IF NOT EXISTS badge
(
    id             BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    name           VARCHAR(64)                         NOT NULL COMMENT '勋章名称',
    icon           VARCHAR(256)                        NULL COMMENT '勋章图标',
    description    VARCHAR(256)                        NULL COMMENT '勋章描述',
    conditionType  VARCHAR(32)                         NOT NULL COMMENT '获取条件类型（POST_COUNT/LIKE_COUNT/CHECK_IN_DAYS等）',
    conditionValue INT                                 NOT NULL COMMENT '条件阈值',
    UNIQUE KEY uk_name (name)
) COMMENT '勋章' COLLATE = utf8mb4_unicode_ci;

-- 用户勋章关联表
CREATE TABLE IF NOT EXISTS user_badge
(
    id         BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    userId     BIGINT                              NOT NULL COMMENT '用户ID',
    badgeId    BIGINT                              NOT NULL COMMENT '勋章ID',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '获得时间',
    UNIQUE KEY uk_user_badge (userId, badgeId)
) COMMENT '用户勋章' COLLATE = utf8mb4_unicode_ci;

-- 签到表
CREATE TABLE IF NOT EXISTS check_in
(
    id             BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    userId         BIGINT                              NOT NULL COMMENT '用户ID',
    checkDate      DATE                                NOT NULL COMMENT '签到日期',
    continuousDays INT    DEFAULT 1                    NOT NULL COMMENT '连续签到天数',
    UNIQUE KEY uk_user_date (userId, checkDate),
    INDEX idx_userId (userId)
) COMMENT '签到' COLLATE = utf8mb4_unicode_ci;

-- ==================== 审核模块 ====================

-- 举报表
CREATE TABLE IF NOT EXISTS report
(
    id         BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    reporterId BIGINT                              NOT NULL COMMENT '举报人ID',
    targetId   BIGINT                              NOT NULL COMMENT '被举报目标ID',
    targetType VARCHAR(20)                         NOT NULL COMMENT '目标类型（POST/COMMENT/USER）',
    reason     VARCHAR(512)                        NOT NULL COMMENT '举报原因',
    status     VARCHAR(20)  DEFAULT 'PENDING'      NOT NULL COMMENT '状态（PENDING/ACCEPTED/REJECTED）',
    handlerId  BIGINT                              NULL COMMENT '处理人ID',
    handleTime DATETIME                            NULL COMMENT '处理时间',
    handleNote VARCHAR(512)                        NULL COMMENT '处理备注',
    createTime DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    INDEX idx_status (status),
    INDEX idx_targetId_type (targetId, targetType),
    INDEX idx_createTime (createTime)
) COMMENT '举报' COLLATE = utf8mb4_unicode_ci;

-- 审核流水表（记录所有审核操作）
CREATE TABLE IF NOT EXISTS audit_record
(
    id          BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    targetId    BIGINT                              NOT NULL COMMENT '目标ID（帖子/评论）',
    targetType  VARCHAR(20)                         NOT NULL COMMENT '目标类型（POST/COMMENT）',
    targetTitle VARCHAR(256)                        NULL COMMENT '目标标题（截取）',
    action      VARCHAR(20)                         NOT NULL COMMENT '操作（APPROVED/REJECTED/PENDING）',
    auditorId   BIGINT                              NOT NULL COMMENT '审核人ID',
    reason      VARCHAR(512)                        NULL COMMENT '审核意见',
    auditTime   DATETIME DEFAULT CURRENT_TIMESTAMP  NOT NULL COMMENT '审核时间',
    INDEX idx_targetId_type (targetId, targetType),
    INDEX idx_auditorId (auditorId),
    INDEX idx_auditTime (auditTime)
) COMMENT '审核流水' COLLATE = utf8mb4_unicode_ci;

-- 敏感词表
CREATE TABLE IF NOT EXISTS sensitive_word
(
    id       BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    word     VARCHAR(64)                         NOT NULL COMMENT '敏感词',
    level    VARCHAR(20) DEFAULT 'MEDIUM'        NOT NULL COMMENT '级别（LOW/MEDIUM/HIGH）',
    category VARCHAR(32) DEFAULT 'GENERAL'       NOT NULL COMMENT '分类（POLITICAL/ABUSE/PORN/CONTACT/GENERAL）',
    status   TINYINT     DEFAULT 1               NOT NULL COMMENT '状态（1启用 0禁用）',
    UNIQUE KEY uk_word (word)
) COMMENT '敏感词' COLLATE = utf8mb4_unicode_ci;

-- 身份认证申请表
CREATE TABLE IF NOT EXISTS verification_request
(
    id           BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    userId       BIGINT                              NOT NULL COMMENT '申请人ID',
    requestType  VARCHAR(20)                         NOT NULL COMMENT '申请类型（VERIFIED/ALUMNI）',
    realName     VARCHAR(64)                         NOT NULL COMMENT '真实姓名',
    campusEmail  VARCHAR(128)                        NOT NULL COMMENT '校园邮箱',
    studentId    VARCHAR(64)                         NOT NULL COMMENT '学号/工号',
    reason       VARCHAR(512)                        NULL COMMENT '申请理由',
    status       VARCHAR(20)  DEFAULT 'PENDING'      NOT NULL COMMENT '状态（PENDING/APPROVED/REJECTED）',
    reviewerId   BIGINT                              NULL COMMENT '审核人ID',
    reviewNote   VARCHAR(512)                        NULL COMMENT '审核备注',
    createTime   DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '申请时间',
    updateTime   DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_userId (userId),
    INDEX idx_status (status),
    INDEX idx_createTime (createTime)
) COMMENT '身份认证申请' COLLATE = utf8mb4_unicode_ci;
