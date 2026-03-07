-- ==========================================
-- 字段码统一修复脚本
-- 目的：统一维度表和事实表的字段码命名规范
-- 执行时间：2026-03-07
-- ==========================================

USE ads;

-- 1. 统一dim_customer字段码
UPDATE dim_field_def
SET field_code = 'customer_id'
WHERE table_code = 'dim_customer'
AND column_name = 'customer_id'
AND field_code != 'customer_id';

UPDATE dim_field_def
SET field_code = 'customer_name'
WHERE table_code = 'dim_customer'
AND column_name = 'customer_name'
AND field_code != 'customer_name';

-- 删除重复的dim_customer_id
DELETE FROM dim_field_def
WHERE table_code = 'dim_customer'
AND field_code = 'dim_customer_id'
AND column_name = 'customer_id';

-- 2. 统一dim_currency字段码
UPDATE dim_field_def
SET field_code = 'currency_code'
WHERE table_code = 'dim_currency'
AND column_name = 'currency_code'
AND field_code != 'currency_code';

-- 删除重复的dim_currency_code
DELETE FROM dim_field_def
WHERE table_code = 'dim_currency'
AND field_code = 'dim_currency_code'
AND column_name = 'currency_code';

-- 3. 统一dim_date字段码
UPDATE dim_field_def
SET field_code = 'date_value'
WHERE table_code = 'dim_date'
AND column_name = 'date_value'
AND field_code != 'date_value';

-- 删除重复的dim_date_date
DELETE FROM dim_field_def
WHERE table_code = 'dim_date'
AND field_code = 'dim_date_date'
AND column_name = 'date_value';

-- 4. 统一fact_loan_detail字段码
-- 4.1 更新日期字段
UPDATE data_field_def
SET field_code = 'loan_date'
WHERE table_code = 'fact_loan_detail'
AND column_name = 'loan_date'
AND field_code != 'loan_date';

-- 4.2 更新客户ID字段
UPDATE data_field_def
SET field_code = 'customer_id'
WHERE table_code = 'fact_loan_detail'
AND column_name = 'customer_id'
AND field_code != 'customer_id';

-- 4.3 更新币种字段
UPDATE data_field_def
SET field_code = 'currency'
WHERE table_code = 'fact_loan_detail'
AND column_name = 'currency'
AND field_code != 'currency';

-- 4.4 删除重复的字段码
DELETE FROM data_field_def
WHERE table_code = 'fact_loan_detail'
AND field_code IN ('biz_date', 'dim_customer_id', 'dim_currency_code', 'fact_loan_date', 'fact_loan_customer', 'fact_loan_currency');

-- 5. 更新指标维度绑定配置
UPDATE metric_base_info
SET dimensions = JSON_ARRAY(
  JSON_OBJECT('priority', 1, 'dim_field_code', 'customer_id', 'dim_table_code', 'dim_customer', 'dimension_type', 'NORMAL'),
  JSON_OBJECT('priority', 2, 'dim_field_code', 'currency', 'dim_table_code', 'dim_currency', 'dimension_type', 'NORMAL'),
  JSON_OBJECT('priority', 3, 'dim_field_code', 'loan_date', 'dim_table_code', 'dim_date', 'dimension_type', 'TIME')
)
WHERE metric_code = 'M_LOAN_BALANCE';

-- 6. 验证修复结果
SELECT '=== dim_customer字段码 ===' as info;
SELECT field_code, column_name FROM dim_field_def WHERE table_code = 'dim_customer' AND is_deleted = 0;

SELECT '=== dim_currency字段码 ===' as info;
SELECT field_code, column_name FROM dim_field_def WHERE table_code = 'dim_currency' AND is_deleted = 0;

SELECT '=== dim_date字段码 ===' as info;
SELECT field_code, column_name FROM dim_field_def WHERE table_code = 'dim_date' AND is_deleted = 0;

SELECT '=== fact_loan_detail字段码 ===' as info;
SELECT field_code, column_name, field_usage FROM data_field_def WHERE table_code = 'fact_loan_detail' AND is_deleted = 0 ORDER BY field_usage, field_code;

SELECT '=== M_LOAN_BALANCE维度绑定 ===' as info;
SELECT dimensions FROM metric_base_info WHERE metric_code = 'M_LOAN_BALANCE'\G

SELECT '✅ 字段码统一修复完成！' as result;
