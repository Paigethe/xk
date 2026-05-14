-- ============================================================
-- 管理员模块 - 数据库迁移脚本
-- 版本: v1.1
-- 日期: 2026-05
-- 说明: 新增作品审核相关字段
-- ============================================================

USE literature_db;

-- 1. literature 表新增审核相关字段
ALTER TABLE `literature`
  ADD COLUMN `audit_status` VARCHAR(20) NOT NULL DEFAULT 'APPROVED'
    COMMENT '审核状态: PENDING-待审核, APPROVED-通过, REJECTED-拒绝' AFTER `is_published`,
  ADD COLUMN `reject_reason` VARCHAR(500) DEFAULT NULL
    COMMENT '审核拒绝原因' AFTER `audit_status`,
  ADD COLUMN `auditor_id` BIGINT DEFAULT NULL
    COMMENT '审核人ID' AFTER `reject_reason`,
  ADD COLUMN `audit_time` DATETIME DEFAULT NULL
    COMMENT '审核时间' AFTER `auditor_id`,
  ADD INDEX `idx_audit_status` (`audit_status`);

-- 2. 已有历史数据标记为审核通过，保证老数据兼容
UPDATE `literature`
SET `audit_status` = 'APPROVED',
    `auditor_id` = (SELECT id FROM `user` WHERE role = 'ADMIN' LIMIT 1),
    `audit_time` = NOW()
WHERE `audit_status` IS NULL OR `audit_status` = '';

-- 3. 确保至少存在一个管理员账号（如果SQL种子数据已创建则跳过）
-- admin / 123456 (BCrypt)
INSERT IGNORE INTO `user` (`username`, `password`, `nickname`, `email`, `avatar`, `role`, `status`)
VALUES (
  'admin',
  '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2',
  '管理员',
  'admin@literature.com',
  '/api/avatars/lily.svg',
  'ADMIN',
  1
);
