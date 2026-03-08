-- 重命名 dimension_relation 表为 dim_rel
-- 执行日期: 2026-03-08
-- 说明: 统一表命名规范，简化表名

USE ads;

-- 重命名表
RENAME TABLE dimension_relation TO dim_rel;

-- 验证重命名结果
SELECT
    TABLE_NAME AS '表名',
    TABLE_COMMENT AS '表说明'
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'ads'
  AND TABLE_NAME = 'dim_rel';
