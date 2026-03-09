-- =====================================================
-- 删除 dim_field_def 表中的冗余字段
-- 执行时间: 2026-03-09
-- 状态: ✅ 已执行
-- =====================================================

USE ads;

-- 1. 删除 is_active 字段（与 is_deleted 功能重复）
ALTER TABLE dim_field_def DROP COLUMN is_active;

-- 2. 删除 is_primary_key 字段（与维度管理业务逻辑无关）
ALTER TABLE dim_field_def DROP COLUMN is_primary_key;

-- 验证删除结果（已确认字段已删除）
SELECT
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'ads'
AND TABLE_NAME = 'dim_field_def'
ORDER BY ORDINAL_POSITION;
