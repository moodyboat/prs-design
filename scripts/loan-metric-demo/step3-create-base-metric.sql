-- ========================================
-- Phase 3: 基础指标定义 (L0) - 创建贷款余额指标
-- ========================================

-- Step 3.1: 创建基础指标"贷款余额"
INSERT INTO metric_base_info
(metric_code, metric_name, metric_level, metric_type, fact_table_code,
 metric_field_code, aggregation_type, dimensions, description, created_by, created_time, is_deleted)
VALUES
('M_LOAN_BALANCE', '贷款余额', 0, 'BASE', 'fact_loan_detail',
 'fact_loan_balance', 'SUM',
 '["dim_customer_id","dim_currency_code","dim_date_date"]',
 '贷款余额指标，按客户、币种、数据日期统计', 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE
    metric_name=VALUES(metric_name),
    dimensions=VALUES(dimensions),
    updated_by='admin',
    updated_time=NOW();

-- 验证基础指标配置
SELECT '基础指标定义:' as type;
SELECT
    metric_code,
    metric_name,
    metric_level,
    metric_type,
    fact_table_code,
    metric_field_code,
    aggregation_type,
    dimensions
FROM metric_base_info
WHERE metric_code = 'M_LOAN_BALANCE' AND is_deleted = 0;
