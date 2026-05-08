-- Stage 6: Admin Panel Enhancements — DB Migration
-- 执行前请备份数据库
use forum;
-- 1. 用户封禁梯度：新增 ban_until 和 ban_scope 列
ALTER TABLE user
    ADD COLUMN banUntil DATETIME NULL COMMENT '封禁截止时间',
    ADD COLUMN banScope VARCHAR(20) NULL COMMENT '封禁范围：ALL/POST/COMMENT';

-- 2. 新增系统配置管理权限（敏感词）
SET @forumMenuId = (SELECT id FROM permission WHERE code = 'forum' LIMIT 1);
INSERT IGNORE INTO permission (parentId, name, code, type, sort) VALUES
    (@forumMenuId, '系统配置', 'forum:config', 'MENU', 8);
SET @configMenuId = LAST_INSERT_ID();
INSERT IGNORE INTO permission (parentId, name, code, type, sort) VALUES
    (@configMenuId, '配置更新', 'forum:config:update', 'BUTTON', 1);

-- 管理员(roleId=3) 自动获得所有 forum:* 权限
INSERT IGNORE INTO role_permission (roleId, permissionId)
SELECT 3, id FROM permission WHERE code LIKE 'forum:%'
AND id NOT IN (SELECT permissionId FROM role_permission WHERE roleId = 3);
