-- ============================================
-- L0->L1复合指标计算流程完整验证脚本
-- ============================================

-- 1. 清理环境
DROP TABLE IF EXISTS dim_date;
DROP TABLE IF EXISTS metric_calc_result;

-- 2. 创建维度表
CREATE TABLE dim_date (
    data_date DATE PRIMARY KEY,
    year INT,
    month INT,
    day INT,
    quarter INT,
    week INT,
    day_of_week INT
);

-- 3. 插入维度数据
INSERT INTO dim_date VALUES ('2026-02-06', 2026, 2, 6, 1, 6, 5);
INSERT INTO dim_date VALUES ('2026-03-06', 2026, 3, 6, 1, 10, 5);

-- 4. 创建metric_calc_result表
CREATE TABLE metric_calc_result (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    metric_id INT,
    metric_code VARCHAR(100),
    metric_name VARCHAR(200),
    metric_level INT,
    metric_type INT,
    formula_expression VARCHAR(500),
    component_metric_ids VARCHAR(500),
    data_date DATE,
    dimension_values JSON,
    dimension_hash VARCHAR(32),
    metric_value DECIMAL(18,2),
    etl_date DATE,
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_metric_date (metric_id, data_date)
);

-- 5. 插入L0基础指标数据
-- 上月数据（2026-02-06）
INSERT INTO metric_calc_result
(metric_id, metric_code, metric_name, metric_level, metric_type,
 data_date, dimension_values, dimension_hash, metric_value, etl_date)
VALUES (253, 'test_daily_balance', '日均存款余额_完整测试', 0, 1,
        '2026-02-06', '{"data_date": "2026-02-06"}',
        MD5('{"data_date": "2026-02-06"}'), 150000.00, '2026-02-06');

-- 当月数据（2026-03-06）
INSERT INTO metric_calc_result
(metric_id, metric_code, metric_name, metric_level, metric_type,
 data_date, dimension_values, dimension_hash, metric_value, etl_date)
VALUES (253, 'test_daily_balance', '日均存款余额_完整测试', 0, 1,
        '2026-03-06', '{"data_date": "2026-03-06"}',
        MD5('{"data_date": "2026-03-06"}'), 180000.00, '2026-03-06');

-- 6. 查看L0基础指标数据
SELECT '=== L0基础指标数据 ===' AS '';
SELECT metric_id, metric_code, metric_name, data_date,
       dimension_values, metric_value
FROM metric_calc_result
WHERE metric_id = 253
ORDER BY data_date;

-- 7. 执行复合指标SQL（L1计算）
-- 删除旧数据
DELETE FROM metric_calc_result WHERE metric_code = 'TEST_BALANCE_GROWTH' AND data_date = '2026-03-06';

-- 插入L1复合指标数据
INSERT INTO metric_calc_result (
  metric_id, metric_code, metric_name, metric_level, metric_type,
  formula_expression, component_metric_ids, data_date,
  dimension_values, dimension_hash, metric_value, etl_date
)
SELECT
  254 as metric_id,
  'TEST_BALANCE_GROWTH' as metric_code,
  '余额增长率测试' as metric_name,
  1 as metric_level,
  2 as metric_type,
  '((M1 - M2) / M2) * 100' as formula_expression,
  '253,253' as component_metric_codes,
  DIM.data_date,
  JSON_OBJECT('data_date', DIM.data_date) as dimension_values,
  MD5(JSON_OBJECT('data_date', DIM.data_date)) as dimension_hash,
  (((`M1`.`M1` - `M2`.`M2`) / `M2`.`M2`) * 100) as metric_value,
  '2026-03-06' as etl_date
FROM (
  SELECT data_date FROM dim_date
) DIM
LEFT JOIN (
  SELECT data_date, SUM(metric_value) AS `M1`
  FROM metric_calc_result
  WHERE metric_id = 253 AND data_date = '2026-03-06'
  GROUP BY data_date
) M1 ON M1.data_date = DIM.data_date
LEFT JOIN (
  SELECT data_date, SUM(metric_value) AS `M2`
  FROM metric_calc_result
  WHERE metric_id = 253 AND data_date = DATE_ADD('2026-03-06', INTERVAL -1 MONTH)
  GROUP BY data_date
) M2 ON M2.data_date = DIM.data_date
WHERE DIM.data_date = '2026-03-06';

-- 8. 查看L1复合指标计算结果
SELECT '=== L1复合指标计算结果 ===' AS '';
SELECT metric_id, metric_code, metric_name, data_date,
       dimension_values, metric_value
FROM metric_calc_result
WHERE metric_code = 'TEST_BALANCE_GROWTH'
ORDER BY data_date;

-- 9. 验证结果
SELECT '=== 预期vs实际验证 ===' AS '';
SELECT
  '预期增长率' as metric,
  ((180000 - 150000) / 150000 * 100) as value,
  '%' as unit
UNION ALL
SELECT
  '实际增长率',
  (SELECT metric_value FROM metric_calc_result WHERE metric_code = 'TEST_BALANCE_GROWTH'),
  '%';

-- 10. 验证结论
SELECT '=== 验证结论 ===' AS '';
SELECT
  CASE
    WHEN ABS((SELECT metric_value FROM metric_calc_result WHERE metric_code = 'TEST_BALANCE_GROWTH') - ((180000 - 150000) / 150000 * 100)) < 0.01
    THEN '✅ 验证通过！L0->L1计算流程完全正确'
    ELSE '❌ 验证失败'
  END as result;
