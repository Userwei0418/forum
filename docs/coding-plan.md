# 码上校园 - 编码规划

## 当前进度（2026-04-23）

### 已完成

| 交付物 | 位置 | 说明 |
|--------|------|------|
| 论坛业务表 DDL | `forum-server/db/forum-tables.sql` | category/post/comment/tag/互动/消息/积分/审核全部表 |
| 角色权限初始化数据 | `forum-server/db/forum-init-data.sql` | 新增 verified/moderator/alumni 角色，论坛权限树，板块初始数据，标签/勋章种子数据 |
| Vue 3 前端框架 | `forum-web/` | Vite + Vue 3 + TypeScript + Pinia + Vue Router + Element Plus |
| 前端目录结构 | `forum-web/src/` | views/stores/router/layouts/api 完整骨架 |
| 主布局 | `forum-web/src/layouts/MainLayout.vue` | 顶栏导航、登录/注册/发帖入口、用户下拉菜单 |
| 登录/注册页 | `forum-web/src/views/auth/` | 表单 + 调用后端接口 |
| 首页骨架 | `forum-web/src/views/home/HomePage.vue` | 三 Tab 信息流 + 侧边栏占位 |
| 其余页面骨架 | `forum-web/src/views/` | 帖子详情/发帖/板块/个人主页/消息/管理后台 |
| 用户状态管理 | `forum-web/src/stores/user.ts` | 登录/登出/获取用户信息 |
| 路由守卫 | `forum-web/src/router/index.ts` | 未登录跳转 /login，懒加载 |
| API 客户端 | `forum-web/src/api/client.ts` | 统一 axios 实例，Bearer Token，错误拦截 |
| OpenAPI 代码生成 | `forum-web/openapi-ts.config.ts` | 后端启动后 `npm run generate-api` 自动生成 SDK |

### 下一步：Phase 1 后端开发（Sprint 1）

**目标：跑通「建板块 → 发帖 → 看帖 → 评论」完整链路**

- [ ] 后端 Entity：Category / Post / PostAttachment / Tag / PostTag / Comment
- [ ] 后端 Mapper：各实体 MyBatis Plus Mapper
- [ ] 后端 Service + Controller：CategoryController（CRUD）
- [ ] 后端 Service + Controller：PostController（发帖/列表/详情/置顶/加精）
- [ ] 后端 Service + Controller：CommentController（发评论/列表）
- [ ] 后端 Service + Controller：TagController（标签列表/创建）
- [ ] ErrorCode 补充论坛业务错误码
- [ ] 前端：运行 `npm run generate-api` 生成 SDK
- [ ] 前端：首页接入真实板块列表和帖子列表
- [ ] 前端：帖子详情页（Markdown 渲染 + 评论列表）
- [ ] 前端：发帖页（Markdown 编辑器）

---

## 一、现有脚手架能力盘点

forum-server 已具备以下基础设施，**无需重复开发**：

| 能力 | 说明 |
|------|------|
| 用户体系 | User/Role/Permission 三表 + RBAC，注册/登录/密码重置 |
| 认证鉴权 | JWT + Session 双模式，Token 刷新/黑名单，@RequiresRole/@RequiresPermission 注解 |
| 管理后台基础 | 用户分页查询、状态管理、角色分配、封禁/解锁 |
| 通用基础设施 | 统一响应体、全局异常处理、分页封装、参数校验分组 |
| 中间件集成 | MySQL + MyBatis Plus、Redis（缓存/会话/黑名单）、Knife4j 文档 |
| 安全机制 | BCrypt 加盐、登录重试锁定、CORS、邀请码体系 |
| 配置管理 | 三层配置 + 多环境 profile |

## 二、需求 vs 现有 差距分析

### 需要新建的模块

| 模块 | 优先级 | 复杂度 | 说明 |
|------|--------|--------|------|
| 板块/分区 | P0 | 中 | 两级板块结构（大板块+子板块），版主关联 |
| 帖子系统 | P0 | 高 | Markdown/富文本、代码高亮、附件、草稿、置顶/加精 |
| 评论系统 | P0 | 中 | 盖楼+楼中楼，热度/时间排序 |
| 标签系统 | P0 | 中 | 预置标签+用户自建，结构化标签（岗位/课程） |
| 点赞/收藏 | P1 | 低 | 帖子和评论的点赞、帖子收藏 |
| 关注系统 | P1 | 中 | 关注用户/标签/板块，生成关注流 |
| 信息流 | P1 | 高 | 推荐流/最新/关注 三种 Feed |
| 消息通知 | P1 | 高 | 回复/@ /关注更新/系统公告，消息免打扰 |
| 私信 | P2 | 中 | 双向确认制，敏感词过滤 |
| 积分等级 | P2 | 中 | 积分规则、等级体系、勋章 |
| 匿名机制 | P2 | 中 | 表白墙/树洞专用，前台匿名后台可溯 |
| 内容审核 | P1 | 高 | 敏感词库、举报、审核队列、自动风控 |
| 搜索 | P2 | 中 | 先用 MySQL LIKE/全文索引，后期迁移 ES |
| 文件存储 | P1 | 低 | 对接腾讯云 COS，图片/附件上传 |
| 签到 | P3 | 低 | 每日签到获取积分 |

### 需要扩展的现有模块

| 模块 | 改动点 |
|------|--------|
| 用户角色 | 新增"认证用户""版主""校友/教师"角色，校园邮箱+学号验证逻辑 |
| 个人主页 | 扩展 UserVO，增加发帖数/获赞数/粉丝数/技能标签 |
| 权限数据 | init.sql 补充帖子/评论/板块/审核相关权限 |

---

## 三、数据库设计概要（新增表）

```
-- 板块
category          (id, parent_id, name, icon, description, sort, status, is_delete)
category_moderator(id, category_id, user_id)

-- 帖子
post              (id, user_id, category_id, title, content, content_html, 
                   post_type, is_anonymous, anonymous_id,
                   view_count, like_count, comment_count, favorite_count,
                   is_top, is_featured, is_draft, status, 
                   create_time, update_time, is_delete)
post_tag          (id, post_id, tag_id)
post_attachment    (id, post_id, file_name, file_url, file_size, file_type)

-- 标签
tag               (id, name, category, use_count, is_official, status, create_time)

-- 评论
comment           (id, post_id, user_id, parent_id, reply_to_user_id,
                   content, like_count, is_anonymous, anonymous_id,
                   status, create_time, is_delete)

-- 互动
user_like         (id, user_id, target_id, target_type[POST/COMMENT], create_time)
user_favorite     (id, user_id, post_id, create_time)
user_follow       (id, follower_id, following_id, follow_type[USER/TAG/CATEGORY], create_time)

-- 消息
notification      (id, user_id, sender_id, type, target_id, target_type,
                   content, is_read, create_time)
private_message   (id, sender_id, receiver_id, content, is_confirmed,
                   status, create_time)

-- 积分
user_points       (id, user_id, points, level, exp)
points_record     (id, user_id, points, type, description, create_time)
badge             (id, name, icon, description, condition_type, condition_value)
user_badge        (id, user_id, badge_id, create_time)
check_in          (id, user_id, check_date, continuous_days)

-- 审核
audit_record      (id, target_id, target_type, reason, status, 
                   auditor_id, audit_time, create_time)
report            (id, reporter_id, target_id, target_type, reason,
                   status, handler_id, handle_time, create_time)
sensitive_word    (id, word, level, category, status)
```

---

## 四、分期迭代计划

### Phase 1：核心内容体系（约 3-4 周）

> 目标：能发帖、能评论、能浏览，论坛跑起来

**Sprint 1（第 1-2 周）- 板块 + 帖子**
- [ ] 板块管理（CRUD、两级结构、排序）
- [ ] 帖子发布（Markdown 存储、分类、状态管理）
- [ ] 帖子列表（分页、按板块筛选、排序）
- [ ] 帖子详情（浏览量统计）
- [ ] 文件上传服务（对接腾讯云 COS）
- [ ] 帖子附件管理

**Sprint 2（第 3-4 周）- 评论 + 标签**
- [ ] 标签 CRUD（预置+用户创建）
- [ ] 帖子打标签
- [ ] 评论发布（盖楼+楼中楼）
- [ ] 评论列表（热度/时间排序、分页）
- [ ] 管理操作：置顶、加精、删帖

### Phase 2：互动与社交（约 3 周）

> 目标：用户之间能互动，内容有温度

**Sprint 3（第 5-6 周）- 点赞/收藏/关注**
- [ ] 点赞（帖子+评论，Redis 计数 + 异步落库）
- [ ] 收藏帖子
- [ ] 关注用户
- [ ] 个人主页（发帖/评论/收藏/获赞统计）
- [ ] 用户技能标签

**Sprint 4（第 7 周）- 信息流 + 通知**
- [ ] 信息流：最新 / 关注 / 推荐（初版按热度算分）
- [ ] 通知中心（回复/点赞/@/系统通知）
- [ ] 消息已读/未读管理
- [ ] 关注标签/板块订阅

### Phase 3：安全与治理（约 2 周）

> 目标：内容可控，社区健康

**Sprint 5（第 8-9 周）- 审核 + 匿名**
- [ ] 敏感词库管理 + 实时过滤
- [ ] 举报功能（帖子/评论/用户）
- [ ] 审核队列（待审/通过/拒绝）
- [ ] 匿名发帖机制（表白墙/树洞板块）
- [ ] 接口限流（发帖/评论频率控制）
- [ ] 角色扩展：认证用户、版主

### Phase 4：增长与体验（约 2 周）

> 目标：提升粘性和活跃度

**Sprint 6（第 10-11 周）- 积分 + 私信 + 搜索**
- [ ] 积分系统（发帖/被赞/签到得分）
- [ ] 等级体系
- [ ] 勋章系统
- [ ] 每日签到
- [ ] 私信（双向确认制）
- [ ] 搜索（MySQL 全文索引，标题+正文+标签）

---

## 五、各模块后端包结构规划

在现有 `com.zwnsyw.zwwwspringbootbasetemplate` 下新增：

```
├── controller/
│   ├── CategoryController.java      # 板块
│   ├── PostController.java          # 帖子
│   ├── CommentController.java       # 评论
│   ├── TagController.java           # 标签
│   ├── InteractionController.java   # 点赞/收藏
│   ├── FollowController.java        # 关注
│   ├── FeedController.java          # 信息流
│   ├── NotificationController.java  # 通知
│   ├── MessageController.java       # 私信
│   ├── PointsController.java        # 积分/签到
│   ├── ReportController.java        # 举报
│   ├── AuditController.java         # 审核（管理端）
│   ├── FileController.java          # 文件上传
│   └── SearchController.java        # 搜索
├── model/
│   ├── entity/    # 上述所有新增表对应实体
│   ├── dto/       # 各模块请求 DTO
│   ├── vo/        # 各模块响应 VO
│   └── enums/     # PostType, AuditStatus, NotificationType 等
├── mapper/        # 各实体 Mapper 接口
├── service/       # 各模块 Service 接口 + Impl
└── utils/
    ├── SensitiveWordUtils.java   # 敏感词过滤
    ├── AnonymousIdUtils.java     # 匿名 ID 生成
    └── PointsRuleUtils.java      # 积分规则
```

## 六、关键技术方案

| 场景 | 方案 |
|------|------|
| 帖子内容存储 | Markdown 原文 + 渲染后 HTML 双存，减少前端渲染压力 |
| 点赞计数 | Redis INCR 实时计数 + 定时任务批量同步到 MySQL |
| 信息流-关注 | 写扩散（发帖时推送到粉丝 Feed 表）或拉模式（查询时聚合），初期用拉模式 |
| 信息流-推荐 | 初版按 `热度 = like*3 + comment*2 + view*0.1 + 时间衰减` 算分 |
| 匿名 ID | 同一帖子内 `Hash(userId + postId + salt)` 取前 6 位作为匿名编号 |
| 敏感词过滤 | DFA（确定有限自动机）算法，内存加载词库，O(n) 扫描 |
| 文件上传 | 前端直传 COS（后端签发临时凭证），大文件分片上传 |
| 搜索 | Phase 1-3 用 MySQL FULLTEXT INDEX；Phase 4+ 视数据量迁移 ES |
| 接口限流 | Redis + Lua 脚本实现滑动窗口限流，注解式 @RateLimit |

## 七、开发优先级建议

```
Phase 1 是 MVP，完成后即可内测。
Phase 2 让社区有社交属性，可以小范围推广。
Phase 3 是上线前必须完成的安全底线。
Phase 4 是增长功能，可根据用户反馈调整优先级。

建议先跑通 Phase 1 的完整链路（建板块 → 发帖 → 看帖 → 评论），
再逐步叠加功能，避免一次性铺太多导致联调困难。
```
