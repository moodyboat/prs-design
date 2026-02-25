-- ========================================
-- Phase 2: 元数据配置 - 配置数据源、维度表、事实表
-- ========================================

-- Step 2.1: 配置数据源
INSERT INTO data_source_config
(source_name, source_type, host, port, database_name, username, password_encrypted, is_active, created_by, created_time, is_deleted)
SELECT '本地ADS数据库', 'MYSQL', 'localhost', 3306, 'ads', 'root', '900110', 1, 'admin', NOW(), 0
WHERE NOT EXISTS (
    SELECT 1 FROM data_source_config WHERE database_name = 'ads' AND is_deleted = 0
);

-- 获取数据源ID
SET @source_id = (SELECT id FROM data_source_config WHERE database_name = 'ads' AND is_deleted = 0 LIMIT 1);

-- Step 2.2: 配置客户维度表元数据
INSERT INTO dim_table_def
(table_code, table_name, table_type, table_comment, source_id, is_active, created_by, created_time, is_deleted)
VALUES
('dim_customer', 'dim_customer', 'default', '客户维度表', @source_id, 1, 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE table_name=VALUES(table_name), updated_by='admin', updated_time=NOW();

-- 配置客户维度字段
INSERT INTO dim_field_def
(table_code, field_code, column_name, field_type, field_comment, is_primary_key, is_active, created_by, created_time, is_deleted)
VALUES
('dim_customer', 'dim_customer_id', 'customer_id', 'BIGINT', '客户ID', 1, 1, 'admin', NOW(), 0),
('dim_customer', 'dim_customer_name', 'customer_name', 'VARCHAR(100)', '客户名称', 0, 1, 'admin', NOW(), 0),
('dim_customer', 'dim_customer_type', 'customer_type', 'VARCHAR(20)', '客户类型', 0, 1, 'admin', NOW(), 0),
('dim_customer', 'dim_customer_industry', 'industry', 'VARCHAR(50)', '行业', 0, 1, 'admin', NOW(), 0),
('dim_customer', 'dim_customer_region', 'region', 'VARCHAR(50)', '地区', 0, 1, 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE column_name=VALUES(column_name), updated_by='admin', updated_time=NOW();

-- Step 2.3: 配置币种维度表元数据
INSERT INTO dim_table_def
(table_code, table_name, table_type, table_comment, source_id, is_active, created_by, created_time, is_deleted)
VALUES
('dim_currency', 'dim_currency', 'default', '币种维度表', @source_id, 1, 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE table_name=VALUES(table_name);

INSERT INTO dim_field_def
(table_code, field_code, column_name, field_type, field_comment, is_primary_key, is_active, created_by, created_time, is_deleted)
VALUES
('dim_currency', 'dim_currency_code', 'currency_code', 'VARCHAR(10)', '币种代码', 1, 1, 'admin', NOW(), 0),
('dim_currency', 'dim_currency_name', 'currency_name', 'VARCHAR(50)', '币种名称', 0, 1, 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE column_name=VALUES(column_name);

-- Step 2.4: 配置日期维度表元数据
INSERT INTO dim_table_def
(table_code, table_name, table_type, table_comment, source_id, is_active, created_by, created_time, is_deleted)
VALUES
('dim_date', 'dim_date', 'default', '日期维度表', @source_id, 1, 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE table_name=VALUES(table_name);

INSERT INTO dim_field_def
(table_code, field_code, column_name, field_type, field_comment, is_primary_key, is_active, created_by, created_time, is_deleted)
VALUES
('dim_date', 'dim_date_date', 'date_value', 'DATE', '数据日期', 0, 1, 'admin', NOW(), 0),
('dim_date', 'dim_date_year', 'year', 'INT', '年份', 0, 1, 'admin', NOW(), 0),
('dim_date', 'dim_date_month', 'month', 'INT', '月份', 0, 1, 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE column_name=VALUES(column_name);

-- Step 2.5: 接入贷款明细事实表
INSERT INTO data_table_def
(table_code, table_name, table_comment, source_id, is_active, created_by, created_time, is_deleted)
VALUES
('fact_loan_detail', 'fact_loan_detail', '贷款明细事实表', @source_id, 1, 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE table_name=VALUES(table_name);

-- 配置事实表字段定义（关键：field_usage和dimension_field_code）
INSERT INTO data_field_def
(table_code, field_code, field_alias, column_name, field_type, field_usage, dimension_field_code, field_comment, display_order, is_enable, created_by, created_time, is_deleted)
VALUES
-- 维度字段（绑定到维度表字段）
('fact_loan_detail', 'fact_loan_date', '贷款日期', 'loan_date', 'DATE', 'dimension', 'dim_date_date', '贷款日期', 1, 1, 'admin', NOW(), 0),
('fact_loan_detail', 'fact_loan_customer', '客户ID', 'customer_id', 'BIGINT', 'dimension', 'dim_customer_id', '客户ID', 2, 1, 'admin', NOW(), 0),
('fact_loan_detail', 'fact_loan_currency', '币种', 'currency', 'VARCHAR(10)', 'dimension', 'dim_currency_code', '币种', 3, 1, 'admin', NOW(), 0),
-- 度量字段
('fact_loan_detail', 'fact_loan_amount', '贷款金额', 'loan_amount', 'DECIMAL(18,2)', 'fact', NULL, '贷款金额', 4, 1, 'admin', NOW(), 0),
('fact_loan_detail', 'fact_loan_balance', '贷款余额', 'balance', 'DECIMAL(18,2)', 'fact', NULL, '贷款余额', 5, 1, 'admin', NOW(), 0),
('fact_loan_detail', 'fact_loan_rate', '利率', 'interest_rate', 'DECIMAL(5,4)', 'fact', NULL, '利率', 6, 1, 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE
    column_name=VALUES(column_name),
    dimension_field_code=VALUES(dimension_field_code),
    updated_by='admin', updated_time=NOW();

-- Step 2.6: 配置维度关联关系
-- 关联客户维度
INSERT INTO dimension_relation
(fact_table_code, dim_table_code, join_type, join_condition, join_order, created_by, created_time)
VALUES
('fact_loan_detail', 'dim_customer', 'LEFT',
 '{"fact_field":"customer_id","dim_field":"customer_id"}', 1, 'admin', NOW())
ON DUPLICATE KEY UPDATE join_condition=VALUES(join_condition);

-- 关联币种维度
INSERT INTO dimension_relation
(fact_table_code, dim_table_code, join_type, join_condition, join_order, created_by, created_time)
VALUES
('fact_loan_detail', 'dim_currency', 'LEFT',
 '{"fact_field":"currency","dim_field":"currency_code"}', 2, 'admin', NOW())
ON DUPLICATE KEY UPDATE join_condition=VALUES(join_condition);

-- 关联日期维度
INSERT INTO dimension_relation
(fact_table_code, dim_table_code, join_type, join_condition, join_order, created_by, created_time)
VALUES
('fact_loan_detail', 'dim_date', 'LEFT',
 '{"fact_field":"loan_date","dim_field":"date_value"}', 3, 'admin', NOW())
ON DUPLICATE KEY UPDATE join_condition=VALUES(join_condition);

-- 验证元数据
SELECT '维度表定义:' as type;
SELECT table_code, table_name FROM dim_table_def WHERE table_code IN ('dim_customer', 'dim_currency', 'dim_date') AND is_deleted = 0;

SELECT '事实表定义:' as type;
SELECT table_code, table_name FROM data_table_def WHERE table_code = 'fact_loan_detail' AND is_deleted = 0;

SELECT '事实表字段映射:' as type;
SELECT
    field_code,
    column_name,
    field_usage,
    dimension_field_code
FROM data_field_def
WHERE table_code = 'fact_loan_detail' AND is_deleted = 0
ORDER BY display_order;

SELECT '维度关联关系:' as type;
SELECT
    fact_table_code,
    dim_table_code,
    join_type
FROM dimension_relation
WHERE fact_table_code = 'fact_loan_detail';
