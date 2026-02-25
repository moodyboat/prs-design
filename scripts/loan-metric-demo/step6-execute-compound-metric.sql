-- ========================================
-- Phase 6: 执行复合指标计算 (L1)
-- ========================================

-- Step 6.1: 计算贷款环比增长率（2024-02-15）
DELETE FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE_GROWTH' AND etl_date = '2024-02-15';

INSERT INTO metric_calc_result
(metric_code, metric_name, metric_level, metric_type, formula_expression,
 etl_date, dimension_values, metric_value, calc_time, created_by, created_time)
SELECT
    'M_LOAN_BALANCE_GROWTH',
    '贷款环比增长率',
    1,
    'COMPOUND',
    'M_CURRENT / M_PREVIOUS',
    '2024-02-15',
    JSON_OBJECT(
        'customer_id', DIM.customer_id,
        'currency', DIM.currency
    ),
    -- 环比增长率 = 当期 / 上期，处理除零和NULL
    IFNULL(M_CURRENT.metric_value / NULLIF(M_PREVIOUS.metric_value, 0), 0),
    NOW(),
    'admin',
    NOW()
FROM (
    -- 维度Spine：客户 × 币种
    SELECT DISTINCT
        JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
        JSON_EXTRACT(dimension_values, '$.currency') as currency
    FROM metric_calc_result
    WHERE metric_code = 'M_LOAN_BALANCE' AND is_deleted = 0
) DIM
LEFT JOIN (
    -- 当期数据（2024-02-15）
    SELECT
        JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
        JSON_EXTRACT(dimension_values, '$.currency') as currency,
        SUM(metric_value) AS metric_value
    FROM metric_calc_result
    WHERE metric_code = 'M_LOAN_BALANCE'
      AND etl_date = '2024-02-15'
      AND is_deleted = 0
    GROUP BY customer_id, currency
) M_CURRENT
    ON M_CURRENT.customer_id = DIM.customer_id
    AND M_CURRENT.currency = DIM.currency
LEFT JOIN (
    -- 上期数据（2024-01-15）
    SELECT
        JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
        JSON_EXTRACT(dimension_values, '$.currency') as currency,
        SUM(metric_value) AS metric_value
    FROM metric_calc_result
    WHERE metric_code = 'M_LOAN_BALANCE'
      AND etl_date = '2024-01-15'
      AND is_deleted = 0
    GROUP BY customer_id, currency
) M_PREVIOUS
    ON M_PREVIOUS.customer_id = DIM.customer_id
    AND M_PREVIOUS.currency = DIM.currency;

-- Step 6.2: 验证复合指标计算结果
SELECT '复合指标计算结果:' as type;
SELECT
    metric_code,
    metric_name,
    metric_level,
    metric_type,
    etl_date as data_date,
    JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
    JSON_EXTRACT(dimension_values, '$.currency') as currency,
    ROUND(metric_value, 4) as growth_rate,
    ROUND(metric_value * 100, 2) as growth_rate_percent
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE_GROWTH'
ORDER BY customer_id, currency;

-- Step 6.3: 综合验证 - L0和L1指标对比
SELECT 'L0基础指标明细（2024-01-15）:' as type;
SELECT
    JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
    JSON_EXTRACT(dimension_values, '$.currency') as currency,
    metric_value as balance_jan
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE' AND etl_date = '2024-01-15'
ORDER BY customer_id, currency;

SELECT 'L0基础指标明细（2024-02-15）:' as type;
SELECT
    JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
    JSON_EXTRACT(dimension_values, '$.currency') as currency,
    metric_value as balance_feb
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE' AND etl_date = '2024-02-15'
ORDER BY customer_id, currency;

SELECT 'L1复合指标结果（2024-02-15）:' as type;
SELECT
    JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
    JSON_EXTRACT(dimension_values, '$.currency') as currency,
    ROUND(metric_value, 4) as growth_rate,
    ROUND(metric_value * 100, 2) as growth_rate_percent
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE_GROWTH' AND etl_date = '2024-02-15'
ORDER BY customer_id, currency;

-- 统计总数据量
SELECT '总数据量统计:' as type;
SELECT
    metric_level as layer,
    metric_code,
    etl_date as data_date,
    COUNT(*) as record_count
FROM metric_calc_result
WHERE metric_code IN ('M_LOAN_BALANCE', 'M_LOAN_BALANCE_GROWTH')
  AND is_deleted = 0
GROUP BY metric_level, metric_code, etl_date
ORDER BY layer, etl_date, metric_code;
