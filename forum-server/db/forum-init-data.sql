-- ============================================================
-- 码上校园 - 角色权限初始化数据
-- 在 init.sql 执行完毕后运行
-- ============================================================

USE forum;


-- ==================== 新增角色 ====================

INSERT INTO role (code, name, description, sort) VALUES
    ('verified', '认证用户', '通过实名认证的用户，可发布内推等高可信内容', 3),
    ('moderator', '版主', '板块版主，拥有板块内容管理权限', 10),
    ('alumni', '校友/教师', '已毕业校友或教师，邀请制', 5);

-- ==================== 新增论坛权限 ====================

-- 论坛管理模块（顶级菜单）
INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (0, '论坛管理', 'forum', 'MENU', 3);

SET @forumId = LAST_INSERT_ID();

-- 板块管理
INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@forumId, '板块管理', 'forum:category', 'MENU', 1);
SET @categoryMenuId = LAST_INSERT_ID();

INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@categoryMenuId, '板块查询', 'forum:category:query', 'BUTTON', 1),
    (@categoryMenuId, '板块新增', 'forum:category:add', 'BUTTON', 2),
    (@categoryMenuId, '板块修改', 'forum:category:edit', 'BUTTON', 3),
    (@categoryMenuId, '板块删除', 'forum:category:remove', 'BUTTON', 4);

-- 帖子管理
INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@forumId, '帖子管理', 'forum:post', 'MENU', 2);
SET @postMenuId = LAST_INSERT_ID();

INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@postMenuId, '帖子查询', 'forum:post:query', 'BUTTON', 1),
    (@postMenuId, '帖子发布', 'forum:post:add', 'BUTTON', 2),
    (@postMenuId, '帖子编辑', 'forum:post:edit', 'BUTTON', 3),
    (@postMenuId, '帖子删除', 'forum:post:remove', 'BUTTON', 4),
    (@postMenuId, '帖子置顶', 'forum:post:top', 'BUTTON', 5),
    (@postMenuId, '帖子加精', 'forum:post:feature', 'BUTTON', 6),
    (@postMenuId, '帖子审核', 'forum:post:audit', 'BUTTON', 7);

-- 评论管理
INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@forumId, '评论管理', 'forum:comment', 'MENU', 3);
SET @commentMenuId = LAST_INSERT_ID();

INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@commentMenuId, '评论查询', 'forum:comment:query', 'BUTTON', 1),
    (@commentMenuId, '评论发布', 'forum:comment:add', 'BUTTON', 2),
    (@commentMenuId, '评论删除', 'forum:comment:remove', 'BUTTON', 3);

-- 标签管理
INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@forumId, '标签管理', 'forum:tag', 'MENU', 4);
SET @tagMenuId = LAST_INSERT_ID();

INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@tagMenuId, '标签查询', 'forum:tag:query', 'BUTTON', 1),
    (@tagMenuId, '标签新增', 'forum:tag:add', 'BUTTON', 2),
    (@tagMenuId, '标签修改', 'forum:tag:edit', 'BUTTON', 3),
    (@tagMenuId, '标签删除', 'forum:tag:remove', 'BUTTON', 4);

-- 互动权限
INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@forumId, '互动管理', 'forum:interaction', 'MENU', 5);
SET @interactionMenuId = LAST_INSERT_ID();

INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@interactionMenuId, '点赞', 'forum:like:add', 'BUTTON', 1),
    (@interactionMenuId, '取消点赞', 'forum:like:remove', 'BUTTON', 2),
    (@interactionMenuId, '收藏', 'forum:favorite:add', 'BUTTON', 3),
    (@interactionMenuId, '取消收藏', 'forum:favorite:remove', 'BUTTON', 4),
    (@interactionMenuId, '关注', 'forum:follow:add', 'BUTTON', 5),
    (@interactionMenuId, '取消关注', 'forum:follow:remove', 'BUTTON', 6);

-- 举报与审核
INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@forumId, '审核管理', 'forum:audit', 'MENU', 6);
SET @auditMenuId = LAST_INSERT_ID();

INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@auditMenuId, '举报提交', 'forum:report:add', 'BUTTON', 1),
    (@auditMenuId, '举报处理', 'forum:report:handle', 'BUTTON', 2),
    (@auditMenuId, '审核列表', 'forum:audit:query', 'BUTTON', 3),
    (@auditMenuId, '内容审核', 'forum:audit:review', 'BUTTON', 4);

-- 消息权限
INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@forumId, '消息管理', 'forum:message', 'MENU', 7);
SET @messageMenuId = LAST_INSERT_ID();

INSERT INTO permission (parentId, name, code, type, sort) VALUES
    (@messageMenuId, '发送私信', 'forum:message:send', 'BUTTON', 1),
    (@messageMenuId, '通知查询', 'forum:notification:query', 'BUTTON', 2);

-- ==================== 角色权限分配 ====================

-- 普通用户(roleId=1)：浏览、发帖、评论、点赞、收藏、关注、举报、私信
INSERT INTO role_permission (roleId, permissionId)
SELECT 1, id FROM permission WHERE code IN (
    'forum:category:query',
    'forum:post:query', 'forum:post:add', 'forum:post:edit',
    'forum:comment:query', 'forum:comment:add',
    'forum:tag:query',
    'forum:like:add', 'forum:like:remove',
    'forum:favorite:add', 'forum:favorite:remove',
    'forum:follow:add', 'forum:follow:remove',
    'forum:report:add',
    'forum:message:send', 'forum:notification:query'
);

-- VIP用户(roleId=2)：在普通用户基础上 + 标签创建
INSERT INTO role_permission (roleId, permissionId)
SELECT 2, id FROM permission WHERE code IN (
    'forum:category:query',
    'forum:post:query', 'forum:post:add', 'forum:post:edit',
    'forum:comment:query', 'forum:comment:add',
    'forum:tag:query', 'forum:tag:add',
    'forum:like:add', 'forum:like:remove',
    'forum:favorite:add', 'forum:favorite:remove',
    'forum:follow:add', 'forum:follow:remove',
    'forum:report:add',
    'forum:message:send', 'forum:notification:query'
);

-- 认证用户：同VIP + 可发布内推帖
INSERT INTO role_permission (roleId, permissionId)
SELECT r.id, p.id FROM role r, permission p
WHERE r.code = 'verified' AND p.code IN (
    'forum:category:query',
    'forum:post:query', 'forum:post:add', 'forum:post:edit',
    'forum:comment:query', 'forum:comment:add',
    'forum:tag:query', 'forum:tag:add',
    'forum:like:add', 'forum:like:remove',
    'forum:favorite:add', 'forum:favorite:remove',
    'forum:follow:add', 'forum:follow:remove',
    'forum:report:add',
    'forum:message:send', 'forum:notification:query'
);

-- 版主：在认证用户基础上 + 置顶/加精/删帖/删评论/审核
INSERT INTO role_permission (roleId, permissionId)
SELECT r.id, p.id FROM role r, permission p
WHERE r.code = 'moderator' AND p.code IN (
    'forum:category:query',
    'forum:post:query', 'forum:post:add', 'forum:post:edit', 'forum:post:remove',
    'forum:post:top', 'forum:post:feature', 'forum:post:audit',
    'forum:comment:query', 'forum:comment:add', 'forum:comment:remove',
    'forum:tag:query', 'forum:tag:add', 'forum:tag:edit',
    'forum:like:add', 'forum:like:remove',
    'forum:favorite:add', 'forum:favorite:remove',
    'forum:follow:add', 'forum:follow:remove',
    'forum:report:add', 'forum:report:handle',
    'forum:audit:query', 'forum:audit:review',
    'forum:message:send', 'forum:notification:query'
);

-- 校友/教师：浏览 + 发帖 + 评论 + 互动
INSERT INTO role_permission (roleId, permissionId)
SELECT r.id, p.id FROM role r, permission p
WHERE r.code = 'alumni' AND p.code IN (
    'forum:category:query',
    'forum:post:query', 'forum:post:add', 'forum:post:edit',
    'forum:comment:query', 'forum:comment:add',
    'forum:tag:query',
    'forum:like:add', 'forum:like:remove',
    'forum:favorite:add', 'forum:favorite:remove',
    'forum:follow:add', 'forum:follow:remove',
    'forum:report:add',
    'forum:message:send', 'forum:notification:query'
);

-- 管理员(roleId=3)：拥有所有新增论坛权限
INSERT INTO role_permission (roleId, permissionId)
SELECT 3, id FROM permission WHERE code LIKE 'forum:%'
AND id NOT IN (SELECT permissionId FROM role_permission WHERE roleId = 3);

-- ==================== 初始化板块数据 ====================

-- 核心板块（硬核区）
INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (0, '技术交流', 'code', '技术讨论与学习交流', 1, 0);
SET @techId = LAST_INSERT_ID();

INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (@techId, '算法与数据结构', 'function', 'ACM、LeetCode、算法竞赛', 1, 0),
    (@techId, '前端开发', 'monitor', 'HTML/CSS/JS/Vue/React', 2, 0),
    (@techId, '后端开发', 'server', 'Java/Go/Python/Node.js', 3, 0),
    (@techId, 'AI/机器学习', 'cpu', 'ML/DL/NLP/CV', 4, 0),
    (@techId, '系统与网络', 'connection', 'OS/网络/数据库/运维', 5, 0),
    (@techId, '移动开发', 'cellphone', 'Android/iOS/Flutter', 6, 0),
    (@techId, '开源与工具', 'tools', 'Git/Docker/IDE/效率工具', 7, 0);

INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (0, '学习资源', 'reading', '课程资料与学习笔记', 2, 0);
SET @resourceId = LAST_INSERT_ID();

INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (@resourceId, '课程资料', 'notebook', '按课程聚合的学习资料', 1, 0),
    (@resourceId, '学习笔记', 'edit-pen', '个人学习笔记分享', 2, 0),
    (@resourceId, '书单推荐', 'collection', '技术书籍与公开课推荐', 3, 0),
    (@resourceId, '竞赛信息', 'trophy', 'ACM/数学建模/蓝桥杯等', 4, 0);

INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (0, '求职实习', 'briefcase', '秋招春招与职业发展', 3, 0);
SET @jobId = LAST_INSERT_ID();

INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (@jobId, '面经分享', 'document', '按公司+岗位标签化的面试经验', 1, 0),
    (@jobId, '内推信息', 'promotion', '仅认证用户可发布，带有效期', 2, 0),
    (@jobId, 'Offer比较', 'scale-to-original', 'Offer选择与薪资讨论', 3, 0),
    (@jobId, '考研/保研/出国', 'school', '升学方向讨论', 4, 0);

INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (0, '科研项目', 'data-analysis', '科研与项目合作', 4, 0);
SET @researchId = LAST_INSERT_ID();

INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (@researchId, '导师介绍', 'user', '客观信息，禁评价性攻击', 1, 0),
    (@researchId, '组队招募', 'user-filled', '课程大作业/比赛/开源项目', 2, 0),
    (@researchId, '论文讨论', 'document-copy', '论文阅读与讨论', 3, 0);

-- 娱乐社交板块（软性区）
INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (0, '表白墙', 'heart', '匿名表白，后台可追溯', 5, 1);

INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (0, '树洞/吐槽', 'chat-line-round', '匿名情绪宣泄', 6, 1);

INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (0, '校园生活', 'house', '食堂/自习室/失物招领/二手', 7, 0);
SET @lifeId = LAST_INSERT_ID();

INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (@lifeId, '食堂测评', 'food', '校园美食推荐', 1, 0),
    (@lifeId, '自习室推荐', 'office-building', '学习场所分享', 2, 0),
    (@lifeId, '失物招领', 'search', '丢失与拾获信息', 3, 0),
    (@lifeId, '二手闲置', 'goods', '仅信息展示，交易在站外', 4, 0);

INSERT INTO category (parentId, name, icon, description, sort, isAnonymous) VALUES
    (0, '兴趣小组', 'star', '游戏/动漫/运动/摄影', 8, 0);

-- ==================== 初始化标签数据 ====================

INSERT INTO tag (name, category, isOfficial) VALUES
    ('Java', 'TECH', 1), ('Python', 'TECH', 1), ('C/C++', 'TECH', 1),
    ('JavaScript', 'TECH', 1), ('Go', 'TECH', 1), ('Rust', 'TECH', 1),
    ('Vue', 'TECH', 1), ('React', 'TECH', 1), ('Spring Boot', 'TECH', 1),
    ('MySQL', 'TECH', 1), ('Redis', 'TECH', 1), ('Docker', 'TECH', 1),
    ('LeetCode', 'TECH', 1), ('ACM', 'TECH', 1),
    ('数据结构', 'COURSE', 1), ('操作系统', 'COURSE', 1),
    ('计算机网络', 'COURSE', 1), ('编译原理', 'COURSE', 1),
    ('数据库原理', 'COURSE', 1), ('软件工程', 'COURSE', 1),
    ('秋招', 'JOB', 1), ('春招', 'JOB', 1), ('实习', 'JOB', 1),
    ('考研', 'JOB', 1), ('保研', 'JOB', 1), ('出国', 'JOB', 1),
    ('经验分享', 'GENERAL', 1), ('求助', 'GENERAL', 1),
    ('资源分享', 'GENERAL', 1), ('讨论', 'GENERAL', 1);

-- ==================== 初始化勋章数据 ====================

INSERT INTO badge (name, icon, description, conditionType, conditionValue) VALUES
    ('初来乍到', NULL, '完成首次发帖', 'POST_COUNT', 1),
    ('笔耕不辍', NULL, '累计发帖10篇', 'POST_COUNT', 10),
    ('百帖达人', NULL, '累计发帖100篇', 'POST_COUNT', 100),
    ('人气之星', NULL, '累计获赞100次', 'LIKE_COUNT', 100),
    ('万人迷', NULL, '累计获赞1000次', 'LIKE_COUNT', 1000),
    ('签到达人', NULL, '连续签到7天', 'CHECK_IN_DAYS', 7),
    ('签到狂人', NULL, '连续签到30天', 'CHECK_IN_DAYS', 30),
    ('面经贡献者', NULL, '发布5篇面经帖', 'JOB_POST_COUNT', 5),
    ('算法达人', NULL, '在算法板块发帖20篇', 'ALGO_POST_COUNT', 20),
    ('十级潜水员', NULL, '注册满30天未发帖', 'LURKER_DAYS', 30);
