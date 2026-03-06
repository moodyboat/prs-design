-- ==========================================
-- 维度关联配置功能 - 完整实现SQL脚本
-- 目标: 添加dimension_table_code字段以支持完整的维度关联
-- 日期: 2026-03-06
-- ==========================================

-- 使用说明:
-- 1. 连接到MySQL数据库
-- 2. 选择ads数据库
-- 3. 执行以下SQL语句
-- ==========================================

USE ads;

-- 步骤1: 添加dimension_table_code字段到data_field_def表
-- 这个字段用于存储事实表字段关联的维度表编码
ALTER TABLE data_field_def
ADD COLUMN dimension_table_code VARCHAR(50) DEFAULT NULL
COMMENT '关联维度表编码（与dimension_field_code配合使用）'
AFTER dimension_field_code;

-- 步骤2: 添加索引以优化关联查询性能
CREATE INDEX idx_dimension_table_code
ON data_field_def(dimension_table_code);

-- 步骤3: 创建联合索引（用于同时查询表和字段）
CREATE INDEX idx_dimension_relation
ON data_field_def(dimension_table_code, dimension_field_code);

-- 步骤4: 验证字段添加成功
SELECT
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'ads'
  AND TABLE_NAME = 'data_field_def'
  AND COLUMN_NAME IN ('dimension_table_code', 'dimension_field_code')
ORDER BY ORDINAL_POSITION;

-- 预期结果:
-- dimension_field_code | varchar(50) | YES | NULL | 关联维度字段编码（数据库有）
-- dimension_table_code  | varchar(50) | YES | NULL | 关联维度表编码（与dimension_field_code配合使用）

-- ==========================================
-- 完成后的验证测试
-- ==========================================

-- 测试1: 创建维度字段（应该成功）
-- INSERT INTO data_field_def (
--     table_code, field_code, field_alias, column_name,
--     field_usage, dimension_table_code, dimension_field_code,
--     field_comment, is_enable, is_active, is_deleted
-- ) VALUES (
--     'fact_test_account', 'test_org_id', '机构ID', 'org_id',
--     'DIM', 'dim_organization', 'org_id',
--     '测试维度关联', 1, 1, 0
-- );

-- 测试2: 查询维度字段关联
-- SELECT
--     f.field_code,
--     f.field_alias,
--     f.dimension_table_code,
--     f.dimension_field_code,
--     d.field_name as dimension_field_name,
--     d.table_name as dimension_table_name
-- FROM data_field_def f
-- LEFT JOIN dim_field_def d
--     ON f.dimension_field_code = d.field_code
--     AND (f.dimension_table_code IS NULL OR f.dimension_table_code = d.table_code)
-- WHERE f.table_code = 'fact_test_account'
--   AND f.is_deleted = 0;

-- ==========================================
-- 如果需要回滚（删除添加的字段）
-- ==========================================

-- DROP INDEX idx_dimension_relation ON data_field_def;
-- DROP INDEX idx_dimension_table_code ON data_field_def;
-- ALTER TABLE data_field_def DROP COLUMN dimension_table_code;
