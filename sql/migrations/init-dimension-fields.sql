-- ==========================================
-- 维度字段定义初始化脚本
-- 目标: 为主要维度表定义字段，使维度关联功能可用
-- 日期: 2026-03-06
-- ==========================================

USE ads;

-- 为dim_organization表添加字段
INSERT INTO dim_field_def (table_code, field_code, field_name, field_alias, data_type, field_length, is_primary_key, is_enable, display_order, description) VALUES
('dim_organization', 'org_id', 'org_id', '机构ID', 'VARCHAR', 50, 1, 1, 1, '机构唯一标识'),
('dim_organization', 'org_name', 'org_name', '机构名称', 'VARCHAR', 100, 0, 1, 2, '机构名称'),
('dim_organization', 'org_level', 'org_level', '机构级别', 'INT', NULL, 0, 1, 3, '机构层级'),
('dim_organization', 'org_type', 'org_type', '机构类型', 'VARCHAR', 20, 0, 1, 4, '机构类型'),
('dim_organization', 'parent_org_id', 'parent_org_id', '上级机构ID', 'VARCHAR', 50, 0, 1, 5, '上级机构ID');

-- 为dim_customer表添加字段
INSERT INTO dim_field_def (table_code, field_code, field_name, field_alias, data_type, field_length, is_primary_key, is_enable, display_order, description) VALUES
('dim_customer', 'customer_id', 'customer_id', '客户ID', 'VARCHAR', 50, 1, 1, 1, '客户唯一标识'),
('dim_customer', 'customer_name', 'customer_name', '客户名称', 'VARCHAR', 100, 0, 1, 2, '客户名称'),
('dim_customer', 'customer_type', 'customer_type', '客户类型', 'VARCHAR', 20, 0, 1, 3, '客户类型'),
('dim_customer', 'customer_level', 'customer_level', '客户等级', 'VARCHAR', 20, 0, 1, 4, '客户等级');

-- 为dim_date表添加字段
INSERT INTO dim_field_def (table_code, field_code, field_name, field_alias, data_type, field_length, is_primary_key, is_enable, display_order, description) VALUES
('dim_date', 'date_id', 'date_id', '日期ID', 'VARCHAR', 50, 1, 1, 1, '日期唯一标识'),
('dim_date', 'date_value', 'date_value', '日期值', 'DATE', NULL, 0, 1, 2, '日期值'),
('dim_date', 'year', 'year', '年份', 'INT', NULL, 0, 1, 3, '年份'),
('dim_date', 'month', 'month', '月份', 'INT', NULL, 0, 1, 4, '月份'),
('dim_date', 'quarter', 'quarter', '季度', 'VARCHAR', 10, 0, 1, 5, '季度'),
('dim_date', 'week', 'week', '周', 'INT', NULL, 0, 1, 6, '周');

-- 验证插入结果
SELECT
    df.table_code,
    COUNT(*) as field_count,
    GROUP_CONCAT(df.field_code ORDER BY df.display_order) as fields
FROM dim_field_def df
WHERE df.table_code IN ('dim_organization', 'dim_customer', 'dim_date')
GROUP BY df.table_code;

-- 预期结果:
-- dim_customer:    4 个字段
-- dim_date:        6 个字段
-- dim_organization: 5 个字段
