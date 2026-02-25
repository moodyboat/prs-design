-- ========================================
-- 最终验证脚本 - 查看完整结果
-- ========================================

-- 1. 验证维度表数据
SELECT '1. 维度表数据验证' as section;
SELECT 'dim_customer' as table_name, COUNT(*) as count FROM dim_customer
UNION ALL
SELECT 'dim_currency', COUNT(*) FROM dim_currency
UNION ALL
SELECT 'dim_date', COUNT(*) FROM dim_date;

-- 2. 验证事实表数据
SELECT '2. 事实表数据验证' as section;
SELECT
    loan_date,
    COUNT(*) as record_count,
    COUNT(DISTINCT customer_id) as customer_count,
    COUNT(DISTINCT currency) as currency_count,
    SUM(balance) as total_balance
FROM fact_loan_detail
GROUP BY loan_date
ORDER BY loan_date;

-- 3. 验证元数据配置
SELECT '3. 维度表元数据' as section;
SELECT table_code, table_name, table_comment
FROM dim_table_def
WHERE table_code IN ('dim_customer', 'dim_currency', 'dim_date') AND is_deleted = 0;

SELECT '4. 事实表元数据' as section;
SELECT table_code, table_name, table_comment
FROM data_table_def
WHERE table_code = 'fact_loan_detail' AND is_deleted = 0;

SELECT '5. 事实表字段映射' as section;
SELECT
    field_code,
    column_name,
    field_usage,
    dimension_field_code,
    display_order
FROM data_field_def
WHERE table_code = 'fact_loan_detail' AND is_deleted = 0
ORDER BY display_order;

-- 6. 验证指标定义
SELECT '6. 指标定义验证' as section;
SELECT
    metric_level as layer,
    metric_code,
    metric_name,
    metric_type,
    fact_table_code,
    aggregation_type,
    formula_expression
FROM metric_base_info
WHERE metric_code IN ('M_LOAN_BALANCE', 'M_LOAN_BALANCE_GROWTH') AND is_deleted = 0
ORDER BY metric_level;

-- 7. 详细结果 - L0基础指标
SELECT '7. L0基础指标明细（2024-01-15）' as section;
SELECT
    JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
    JSON_EXTRACT(dimension_values, '$.currency') as currency,
    metric_value as balance
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE' AND etl_date = '2024-01-15'
ORDER BY customer_id, currency;

SELECT '8. L0基础指标明细（2024-02-15）' as section;
SELECT
    JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
    JSON_EXTRACT(dimension_values, '$.currency') as currency,
    metric_value as balance
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE' AND etl_date = '2024-02-15'
ORDER BY customer_id, currency;

-- 9. 详细结果 - L1复合指标
SELECT '9. L1复合指标结果（环比增长率）' as section;
SELECT
    JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
    JSON_EXTRACT(dimension_values, '$.currency') as currency,
    ROUND(metric_value, 4) as growth_rate,
    CONCAT(ROUND(metric_value * 100, 2), '%') as growth_rate_percent
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE_GROWTH' AND etl_date = '2024-02-15'
ORDER BY customer_id, currency;

-- 10. 数据量统计
SELECT '10. 总数据量统计' as section;
SELECT
    metric_level as layer,
    metric_code,
    metric_name,
    etl_date as data_date,
    COUNT(*) as record_count,
    SUM(metric_value) as total_value
FROM metric_calc_result
WHERE metric_code IN ('M_LOAN_BALANCE', 'M_LOAN_BALANCE_GROWTH')
  AND is_deleted = 0
GROUP BY metric_level, metric_code, metric_name, etl_date
ORDER BY layer, etl_date, metric_code;

-- 11. 环比增长率计算验证（手动计算对比）
SELECT '11. 环比增长率计算验证' as section;
SELECT
    jan.customer_id,
    jan.currency,
    jan.balance as balance_jan,
    feb.balance as balance_feb,
    ROUND(feb.balance / jan.balance, 4) as manual_growth_rate,
    ROUND(calc.metric_value, 4) as system_growth_rate,
    CASE
        WHEN ROUND(feb.balance / jan.balance, 4) = ROUND(calc.metric_value, 4)
        THEN '✅ 一致'
        ELSE '❌ 不一致'
    END as validation
FROM (
    SELECT
        JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
        JSON_EXTRACT(dimension_values, '$.currency') as currency,
        metric_value as balance
    FROM metric_calc_result
    WHERE metric_code = 'M_LOAN_BALANCE' AND etl_date = '2024-01-15'
) jan
INNER JOIN (
    SELECT
        JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
        JSON_EXTRACT(dimension_values, '$.currency') as currency,
        metric_value as balance
    FROM metric_calc_result
    WHERE metric_code = 'M_LOAN_BALANCE' AND etl_date = '2024-02-15'
) feb ON jan.customer_id = feb.customer_id AND jan.currency = feb.currency
INNER JOIN (
    SELECT
        JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
        JSON_EXTRACT(dimension_values, '$.currency') as currency,
        metric_value
    FROM metric_calc_result
    WHERE metric_code = 'M_LOAN_BALANCE_GROWTH' AND etl_date = '2024-02-15'
) calc ON jan.customer_id = calc.customer_id AND jan.currency = calc.currency
ORDER BY jan.customer_id, jan.currency;
