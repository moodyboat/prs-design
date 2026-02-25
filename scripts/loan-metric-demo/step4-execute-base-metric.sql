-- ========================================
-- Phase 4: 执行基础指标计算 (L0)
-- ========================================

-- Step 4.1: 计算2024年1月贷款余额
DELETE FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE' AND etl_date = '2024-01-15';

INSERT INTO metric_calc_result
(metric_code, metric_name, metric_level, metric_type,
 etl_date, dimension_values, metric_value, calc_time, created_by, created_time)
SELECT
    'M_LOAN_BALANCE',
    '贷款余额',
    0,
    'BASE',
    f.loan_date,
    JSON_OBJECT(
        'customer_id', f.customer_id,
        'currency', f.currency,
        'loan_date', f.loan_date
    ),
    SUM(f.balance),
    NOW(),
    'admin',
    NOW()
FROM fact_loan_detail f
WHERE f.loan_date = '2024-01-15'
GROUP BY f.customer_id, f.currency, f.loan_date;

-- Step 4.2: 计算2024年2月贷款余额
DELETE FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE' AND etl_date = '2024-02-15';

INSERT INTO metric_calc_result
(metric_code, metric_name, metric_level, metric_type,
 etl_date, dimension_values, metric_value, calc_time, created_by, created_time)
SELECT
    'M_LOAN_BALANCE',
    '贷款余额',
    0,
    'BASE',
    f.loan_date,
    JSON_OBJECT(
        'customer_id', f.customer_id,
        'currency', f.currency,
        'loan_date', f.loan_date
    ),
    SUM(f.balance),
    NOW(),
    'admin',
    NOW()
FROM fact_loan_detail f
WHERE f.loan_date = '2024-02-15'
GROUP BY f.customer_id, f.currency, f.loan_date;

-- 验证基础指标计算结果
SELECT '基础指标计算结果:' as type;
SELECT
    metric_code,
    etl_date as data_date,
    JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
    JSON_EXTRACT(dimension_values, '$.currency') as currency,
    metric_value
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE'
ORDER BY etl_date, customer_id, currency;

-- 统计数据量
SELECT '数据量统计:' as type;
SELECT
    metric_code,
    etl_date as data_date,
    COUNT(*) as record_count,
    SUM(metric_value) as total_balance
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE'
GROUP BY metric_code, etl_date
ORDER BY etl_date;
