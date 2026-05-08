use forum;

-- ==================== RBAC 用户模块 ====================

-- 用户表
CREATE TABLE IF NOT EXISTS user
(
    id           BIGINT AUTO_INCREMENT COMMENT 'id' PRIMARY KEY,
    userAccount  VARCHAR(256)                            NOT NULL COMMENT '账号',
    userPassword VARCHAR(512)                            NOT NULL COMMENT '密码',
    salt         VARCHAR(128)  DEFAULT NULL COMMENT '动态盐值',
    userName     VARCHAR(256)                            NULL COMMENT '用户昵称',
    userGender   VARCHAR(20)                             NULL COMMENT '性别',
    userAvatar   VARCHAR(1024) DEFAULT 'https://q6.itc.cn/q_70/images03/20240613/ee600a212edb436785cece5554261729.jpeg' COMMENT '用户头像',
    userPhone    VARCHAR(20)                             NULL COMMENT '电话',
    userEmail    VARCHAR(255)                            NULL COMMENT '邮箱',
    userProfile  VARCHAR(512)                            NULL COMMENT '用户简介',
    shareCode    VARCHAR(20)                             NULL COMMENT '邀请码',
    inviteUserId BIGINT                                  NULL COMMENT '邀请用户ID',
    editTime     DATETIME      DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '编辑时间',
    createTime   DATETIME      DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    updateTime   DATETIME      DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    userStatus   VARCHAR(20)   DEFAULT 'ACTIVE'          NOT NULL COMMENT '用户状态',
    isDelete     TINYINT       DEFAULT 0                 NOT NULL COMMENT '是否删除',
    UNIQUE KEY uk_userAccount (userAccount),
    UNIQUE KEY uk_shareCode (shareCode),
    INDEX idx_userName (userName),
    INDEX idx_userStatus (userStatus)
) COMMENT '用户' COLLATE = utf8mb4_unicode_ci;

-- 角色表
CREATE TABLE IF NOT EXISTS role
(
    id          BIGINT AUTO_INCREMENT COMMENT '角色ID' PRIMARY KEY,
    code        VARCHAR(64)                             NOT NULL COMMENT '角色编码（用于程序判断）',
    name        VARCHAR(256)                            NOT NULL COMMENT '角色名称（用于显示）',
    description VARCHAR(512)                            NULL COMMENT '角色描述',
    sort        INT           DEFAULT 0                 NOT NULL COMMENT '排序',
    status      TINYINT       DEFAULT 1                 NOT NULL COMMENT '状态（1:启用 0:禁用）',
    createTime  DATETIME      DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    updateTime  DATETIME      DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    isDelete    TINYINT       DEFAULT 0                 NOT NULL COMMENT '是否删除',
    UNIQUE KEY uk_code (code),
    INDEX idx_status (status)
) COMMENT '角色' COLLATE = utf8mb4_unicode_ci;

-- 权限表
CREATE TABLE IF NOT EXISTS permission
(
    id          BIGINT AUTO_INCREMENT COMMENT '权限ID' PRIMARY KEY,
    parentId    BIGINT        DEFAULT 0                 NOT NULL COMMENT '父权限ID（0表示顶级）',
    name        VARCHAR(256)                            NOT NULL COMMENT '权限名称',
    code        VARCHAR(256)                            NOT NULL COMMENT '权限代码',
    type        VARCHAR(20)   DEFAULT 'BUTTON'          NOT NULL COMMENT '权限类型（MENU:菜单 BUTTON:按钮 API:接口）',
    path        VARCHAR(256)                            NULL COMMENT '路由路径（菜单类型使用）',
    icon        VARCHAR(128)                            NULL COMMENT '图标',
    sort        INT           DEFAULT 0                 NOT NULL COMMENT '排序',
    status      TINYINT       DEFAULT 1                 NOT NULL COMMENT '状态（1:启用 0:禁用）',
    createTime  DATETIME      DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    updateTime  DATETIME      DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    isDelete    TINYINT       DEFAULT 0                 NOT NULL COMMENT '是否删除',
    UNIQUE KEY uk_code (code),
    INDEX idx_parentId (parentId),
    INDEX idx_type (type),
    INDEX idx_status (status)
) COMMENT '权限' COLLATE = utf8mb4_unicode_ci;

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS user_role
(
    id         BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    userId     BIGINT                              NOT NULL COMMENT '用户ID',
    roleId     BIGINT                              NOT NULL COMMENT '角色ID',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    UNIQUE KEY uk_user_role (userId, roleId),
    INDEX idx_userId (userId),
    INDEX idx_roleId (roleId)
) COMMENT '用户角色关联' COLLATE = utf8mb4_unicode_ci;

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS role_permission
(
    id           BIGINT AUTO_INCREMENT COMMENT 'ID' PRIMARY KEY,
    roleId       BIGINT                              NOT NULL COMMENT '角色ID',
    permissionId BIGINT                              NOT NULL COMMENT '权限ID',
    createTime   DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    UNIQUE KEY uk_role_permission (roleId, permissionId),
    INDEX idx_roleId (roleId),
    INDEX idx_permissionId (permissionId)
) COMMENT '角色权限关联' COLLATE = utf8mb4_unicode_ci;



-- ==================== 初始化数据 ====================

-- 初始化角色
INSERT INTO role (code, name, description, sort)
VALUES ('user', '普通用户', '普通注册用户，拥有基础权限', 1),
       ('vip', 'VIP用户', 'VIP会员用户，拥有更多权限', 2),
       ('admin', '管理员', '系统管理员，拥有所有权限', 99);

-- 初始化权限（分层结构）
-- 系统管理模块
INSERT INTO permission (parentId, name, code, type, sort) VALUES
                                                              (0, '系统管理', 'system', 'MENU', 1),
                                                              (1, '用户管理', 'system:user', 'MENU', 1),
                                                              (2, '用户查询', 'system:user:query', 'BUTTON', 1),
                                                              (2, '用户新增', 'system:user:add', 'BUTTON', 2),
                                                              (2, '用户修改', 'system:user:edit', 'BUTTON', 3),
                                                              (2, '用户删除', 'system:user:remove', 'BUTTON', 4),
                                                              (2, '用户导出', 'system:user:export', 'BUTTON', 5),
                                                              (2, '用户导入', 'system:user:import', 'BUTTON', 6),
                                                              (2, '重置密码', 'system:user:resetPwd', 'BUTTON', 7),
                                                              (2, '更新用户状态', 'user:status:update', 'BUTTON', 8),
                                                              (2, '删除用户', 'user:delete', 'BUTTON', 9),
                                                              (2, '重置用户密码', 'user:password:reset', 'BUTTON', 10),
                                                              (2, '设置用户角色', 'user:role:update', 'BUTTON', 11),
                                                              (2, '解锁用户', 'user:unlock', 'BUTTON', 12),
                                                              (1, '角色管理', 'system:role', 'MENU', 2),
                                                              (15, '角色查询', 'system:role:query', 'BUTTON', 1),
                                                              (15, '角色新增', 'system:role:add', 'BUTTON', 2),
                                                              (15, '角色修改', 'system:role:edit', 'BUTTON', 3),
                                                              (15, '角色删除', 'system:role:remove', 'BUTTON', 4),
                                                              (15, '角色导出', 'system:role:export', 'BUTTON', 5);

-- 博客管理模块
INSERT INTO permission (parentId, name, code, type, sort) VALUES
                                                              (0, '博客管理', 'blog', 'MENU', 2),
                                                              (21, '文章管理', 'blog:article', 'MENU', 1),
                                                              (22, '文章查询', 'blog:article:query', 'BUTTON', 1),
                                                              (22, '文章新增', 'blog:article:add', 'BUTTON', 2),
                                                              (22, '文章修改', 'blog:article:edit', 'BUTTON', 3),
                                                              (22, '文章删除', 'blog:article:remove', 'BUTTON', 4),
                                                              (22, '文章发布', 'blog:article:publish', 'BUTTON', 5),
                                                              (22, '文章下架', 'blog:article:unpublish', 'BUTTON', 6),
                                                              (21, '标签管理', 'blog:tag', 'MENU', 2),
                                                              (29, '标签查询', 'blog:tag:query', 'BUTTON', 1),
                                                              (29, '标签新增', 'blog:tag:add', 'BUTTON', 2),
                                                              (29, '标签修改', 'blog:tag:edit', 'BUTTON', 3),
                                                              (29, '标签删除', 'blog:tag:remove', 'BUTTON', 4),
                                                              (21, '评论管理', 'blog:comment', 'MENU', 3),
                                                              (34, '评论查询', 'blog:comment:query', 'BUTTON', 1),
                                                              (34, '评论新增', 'blog:comment:add', 'BUTTON', 2),
                                                              (34, '评论修改', 'blog:comment:edit', 'BUTTON', 3),
                                                              (34, '评论删除', 'blog:comment:remove', 'BUTTON', 4),
                                                              (21, '点赞管理', 'blog:like', 'MENU', 4),
                                                              (39, '点赞查询', 'blog:like:query', 'BUTTON', 1),
                                                              (39, '点赞新增', 'blog:like:add', 'BUTTON', 2),
                                                              (39, '点赞取消', 'blog:like:remove', 'BUTTON', 3);

-- 初始化管理员用户
INSERT INTO user (userAccount, userPassword, salt, userName, userGender, userPhone, userEmail, userProfile, shareCode, userStatus)
VALUES ('admin', '$2a$10$L7XBdkHFiP2n2DD8opL1ROg.HqdKWE89nVp0W9Ma92ootpDvfX5te', 'DfCyU/Ds2BlpHiS/aKdxGA==',
        'admin', 'MALE', '19807940898', 'zv041118@163.com', '系统管理员', 'hB2zPgfMR4', 'active');

-- 给管理员分配角色
INSERT INTO user_role (userId, roleId) VALUES (1, 3);

-- 给普通用户角色分配权限
INSERT INTO role_permission (roleId, permissionId)
SELECT 1, id FROM permission WHERE code IN (
                                            'system:user:query', 'system:user:edit',
                                            'blog:article:query', 'blog:comment:add', 'blog:like:add', 'blog:like:remove'
    );

-- 给VIP用户角色分配权限
INSERT INTO role_permission (roleId, permissionId)
SELECT 2, id FROM permission WHERE code IN (
                                            'system:user:query', 'system:user:edit',
                                            'blog:article:query', 'blog:article:add', 'blog:article:edit',
                                            'blog:comment:query', 'blog:comment:add',
                                            'blog:like:query', 'blog:like:add', 'blog:like:remove'
    );

-- 给管理员角色分配所有权限
INSERT INTO role_permission (roleId, permissionId)
SELECT 3, id FROM permission;
