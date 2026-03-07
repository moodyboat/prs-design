-- ==========================================
-- 创建简单测试指标（无维度）
-- 目的：验证基础SQL生成功能
-- ==========================================

USE ads;

-- 1. 创建测试指标
INSERT INTO metric_base_info (
    metric_code,
    metric_name,
    metric_level,
    metric_type,
    fact_table_code,
    metric_field_code,
    aggregation_type,
    dimensions,
    metric_unit,
    description,
    is_active,
    created_by,
    created_time,
    updated_by,
    updated_time,
    is_deleted
) VALUES (
    'TEST_SIMPLE_BALANCE',
    '测试-简单余额统计',
    0,
    'BASE',
    'fact_daily_balance',
    'balance',
    'SUM',
    NULL,
    '元',
    '测试无维度指标计算功能',
    1,
    'test_script',
    NOW(),
    'test_script',
    NOW(),
    0
) ON DUPLICATE KEY UPDATE
    metric_name = VALUES(metric_name),
    updated_time = NOW();

-- 2. 确保balance字段映射存在
INSERT INTO data_field_def (
    table_code,
    field_code,
    column_name,
    field_alias,
    field_type,
    field_usage,
    display_order,
    is_active,
    is_enable,
    created_by,
    created_time,
    is_deleted
) VALUES (
    'fact_daily_balance',
    'balance',
    'balance',
    '余额',
    'DECIMAL',
    'fact',
    1,
    1,
    1,
    'test_script',
    NOW(),
    0
) ON DUPLICATE KEY UPDATE
    column_name = 'balance',
    field_alias = '余额';

-- 3. 确保balance_date字段映射存在（使用biz_date作为标准日期字段码）
INSERT INTO data_field_def (
    table_code,
    field_code,
    column_name,
    field_alias,
    field_type,
    field_usage,
    display_order,
    is_active,
    is_enable,
    created_by,
    created_time,
    is_deleted
) VALUES (
    'fact_daily_balance',
    'biz_date',
    'balance_date',
    '业务日期',
    'DATE',
    'dimension',
    0,
    1,
    1,
    'test_script',
    NOW(),
    0
) ON DUPLICATE KEY UPDATE
    column_name = 'balance_date';

-- 4. 验证创建结果
SELECT
    '✅ 测试指标创建完成' as result,
    metric_code,
    metric_name,
    fact_table_code,
    metric_field_code,
    aggregation_type,
    dimensions
FROM metric_base_info
WHERE metric_code = 'TEST_SIMPLE_BALANCE'\G

-- 5. 验证字段映射
SELECT
    '✅ 字段映射验证' as info,
    field_code,
    column_name,
    field_type,
    field_usage
FROM data_field_def
WHERE table_code = 'fact_daily_balance'
AND field_code IN ('balance', 'biz_date')
AND is_deleted = 0;

-- 6. 显示fact_daily_balance表数据
SELECT
    '✅ 表数据验证' as info,
    COUNT(*) as total_rows,
    MIN(balance_date) as min_date,
    MAX(balance_date) as max_date,
    SUM(balance) as total_balance
FROM fact_daily_balance;

SELECT '========================================' as separator;
SELECT '✅ 测试指标准备完成！' as final_message;
SELECT '测试命令：' as cmd_label;
SELECT 'curl -X POST "http://localhost:21050/v1/metric/calc/calculate" -d "metricCode=TEST_SIMPLE_BALANCE&etlDate=2024-01-15"' as test_command;
SELECT '========================================' as separator2;
