-- ============================================================
-- 修复 metric_calc_result 表审计字段
-- 版本: v1.3 → v1.4
-- 更新日期: 2026-03-10
-- 说明: 添加缺失的审计字段以支持 BaseEntity
-- ============================================================

USE ads;

-- 添加缺失的审计字段
ALTER TABLE metric_calc_result
ADD COLUMN IF NOT EXISTS created_by VARCHAR(50) NULL COMMENT '创建人' AFTER dimension_hash,
ADD COLUMN IF NOT EXISTS updated_by VARCHAR(50) NULL COMMENT '更新人' AFTER created_by,
ADD COLUMN IF NOT EXISTS created_time DATETIME NULL COMMENT '创建时间' AFTER updated_by,
ADD COLUMN IF NOT EXISTS updated_time DATETIME NULL COMMENT '更新时间' AFTER created_time,
ADD COLUMN IF NOT EXISTS is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除(0:正常,1:删除)' AFTER updated_time;

-- 添加索引
ALTER TABLE metric_calc_result
ADD INDEX IF NOT EXISTS idx_created_time (created_time),
ADD INDEX IF NOT EXISTS idx_updated_time (updated_time),
ADD INDEX IF NOT EXISTS idx_created_by (created_by),
ADD INDEX IF NOT EXISTS idx_updated_by (updated_by),
ADD INDEX IF NOT EXISTS idx_is_deleted (is_deleted);

-- 验证表结构
DESCRIBE metric_calc_result;

-- 显示更新完成信息
SELECT 'metric_calc_result 表审计字段添加完成！' AS message;
