-- ============================================================
-- 码上校园 - 审核流水 + 身份认证申请表
-- 执行方式: USE forum; source migration-add-audit-verify.sql;
-- ============================================================

USE forum;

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
