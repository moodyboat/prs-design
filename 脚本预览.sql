INSERT INTO metric_calc_result (
  metric_id,
  metric_code,
  metric_name,
  metric_level,
  metric_type,
  formula_expression,
  component_metric_ids,
  data_date,
  dimension_values,
  dimension_hash,
  metric_value,
  etl_date
)
SELECT
  93 as metric_id,
  'PROFIT_RATIO' as metric_code,
  '利润率' as metric_name,
  1 as metric_level,
  1 as metric_type,
  '(日均存款余额 / 贷款余额) * 100' as formula_expression,
  '1,2' as component_metric_ids,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  MD5(JSON_OBJECT('cust_no', DIM.customer_no)) as dimension_hash,
  ((M1.`日均存款余额` / M2.`贷款余额`) * 100) as metric_value,
  CAST('${etl_date}' AS DATE) as etl_date
FROM (SELECT A.customer_no,
  B.data_date
  FROM dim_customer A
    CROSS JOIN dim_date B) DIM
  LEFT JOIN (
  /* 日均存款余额: 日均存款余额 (ID: 1) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, SUM(metric_value) AS `日均存款余额`
  FROM metric_calc_result
  WHERE metric_id = 1
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no'))
) M1 ON M1.data_date = DIM.data_date
   AND M1.customer_no = DIM.customer_no
LEFT JOIN (
  /* 贷款余额: 贷款余额 (ID: 2) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, SUM(metric_value) AS `贷款余额`
  FROM metric_calc_result
  WHERE metric_id = 2
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no'))
) M2 ON M2.data_date = DIM.data_date
   AND M2.customer_no = DIM.customer_no

WHERE DIM.data_date = CAST('${etl_date}' AS DATE);

-- 指标: ASSET_TURNOVER - 资产周转率
-- 公式: (贷款余额 / 日均存款余额) * 100
-- 维度: cust_no, date_date
-- 依赖子指标: LOAN_BALANCE, DAILY_BALANCE

-- 删除相同跑批日的旧数据，保证重跑不会重复插入
DELETE FROM metric_calc_result WHERE metric_id = 94 AND data_date = CAST('${etl_date}' AS DATE);

INSERT INTO metric_calc_result (
  metric_id,
  metric_code,
  metric_name,
  metric_level,
  metric_type,
  formula_expression,
  component_metric_ids,
  data_date,
  dimension_values,
  dimension_hash,
  metric_value,
  etl_date
)
SELECT
  94 as metric_id,
  'ASSET_TURNOVER' as metric_code,
  '资产周转率' as metric_name,
  1 as metric_level,
  1 as metric_type,
  '(贷款余额 / 日均存款余额) * 100' as formula_expression,
  '2,1' as component_metric_ids,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  MD5(JSON_OBJECT('cust_no', DIM.customer_no)) as dimension_hash,
  ((M1.`贷款余额` / M2.`日均存款余额`) * 100) as metric_value,
  CAST('${etl_date}' AS DATE) as etl_date
FROM (SELECT A.customer_no,
  B.data_date
  FROM dim_customer A
    CROSS JOIN dim_date B) DIM
  LEFT JOIN (
  /* 贷款余额: 贷款余额 (ID: 2) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, SUM(metric_value) AS `贷款余额`
  FROM metric_calc_result
  WHERE metric_id = 2
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no'))
) M1 ON M1.data_date = DIM.data_date
   AND M1.customer_no = DIM.customer_no
LEFT JOIN (
  /* 日均存款余额: 日均存款余额 (ID: 1) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, SUM(metric_value) AS `日均存款余额`
  FROM metric_calc_result
  WHERE metric_id = 1
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no'))
) M2 ON M2.data_date = DIM.data_date
   AND M2.customer_no = DIM.customer_no

WHERE DIM.data_date = CAST('${etl_date}' AS DATE);

-- 指标: NET_PROFIT_MARGIN - 净利润率
-- 公式: (净利润 / 总收入) * 100
-- 维度: cust_no, date_date, prod_code
-- 依赖子指标: NET_PROFIT, TOTAL_INCOME

-- 删除相同跑批日的旧数据，保证重跑不会重复插入
DELETE FROM metric_calc_result WHERE metric_id = 103 AND data_date = CAST('${etl_date}' AS DATE);

INSERT INTO metric_calc_result (
  metric_id,
  metric_code,
  metric_name,
  metric_level,
  metric_type,
  formula_expression,
  component_metric_ids,
  data_date,
  dimension_values,
  dimension_hash,
  metric_value,
  etl_date
)
SELECT
  103 as metric_id,
  'NET_PROFIT_MARGIN' as metric_code,
  '净利润率' as metric_name,
  1 as metric_level,
  1 as metric_type,
  '(净利润 / 总收入) * 100' as formula_expression,
  '303,96' as component_metric_ids,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no, 'prod_code', DIM.product_code) as dimension_values,
  MD5(JSON_OBJECT('cust_no', DIM.customer_no, 'prod_code', DIM.product_code)) as dimension_hash,
  ((M1.`净利润` / M2.`总收入`) * 100) as metric_value,
  CAST('${etl_date}' AS DATE) as etl_date
FROM (SELECT A.customer_no,
  B.data_date,
  C.product_code
  FROM dim_customer A
    CROSS JOIN dim_date B
    CROSS JOIN dim_product C) DIM
  LEFT JOIN (
  /* 净利润: 净利润 (ID: 303) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.prod_code')) as product_code, SUM(metric_value) AS `净利润`
  FROM metric_calc_result
  WHERE metric_id = 303
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')), JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.prod_code'))
) M1 ON M1.data_date = DIM.data_date
   AND M1.customer_no = DIM.customer_no
   AND M1.product_code = DIM.product_code
LEFT JOIN (
  /* 总收入: 总收入 (ID: 96) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.prod_code')) as product_code, SUM(metric_value) AS `总收入`
  FROM metric_calc_result
  WHERE metric_id = 96
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')), JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.prod_code'))
) M2 ON M2.data_date = DIM.data_date
   AND M2.customer_no = DIM.customer_no
   AND M2.product_code = DIM.product_code

WHERE DIM.data_date = CAST('${etl_date}' AS DATE);

-- 指标: EQUITY_RATIO - 权益比率
-- 公式: (所有者权益 / 总资产) * 100
-- 维度: cust_no, date_date
-- 依赖子指标: EQUITY, TOTAL_ASSETS

-- 删除相同跑批日的旧数据，保证重跑不会重复插入
DELETE FROM metric_calc_result WHERE metric_id = 104 AND data_date = CAST('${etl_date}' AS DATE);

INSERT INTO metric_calc_result (
  metric_id,
  metric_code,
  metric_name,
  metric_level,
  metric_type,
  formula_expression,
  component_metric_ids,
  data_date,
  dimension_values,
  dimension_hash,
  metric_value,
  etl_date
)
SELECT
  104 as metric_id,
  'EQUITY_RATIO' as metric_code,
  '权益比率' as metric_name,
  1 as metric_level,
  1 as metric_type,
  '(所有者权益 / 总资产) * 100' as formula_expression,
  '304,305' as component_metric_ids,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  MD5(JSON_OBJECT('cust_no', DIM.customer_no)) as dimension_hash,
  ((M1.`所有者权益` / M2.`总资产`) * 100) as metric_value,
  CAST('${etl_date}' AS DATE) as etl_date
FROM (SELECT A.customer_no,
  B.data_date
  FROM dim_customer A
    CROSS JOIN dim_date B) DIM
  LEFT JOIN (
  /* 所有者权益: 所有者权益 (ID: 304) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, SUM(metric_value) AS `所有者权益`
  FROM metric_calc_result
  WHERE metric_id = 304
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no'))
) M1 ON M1.data_date = DIM.data_date
   AND M1.customer_no = DIM.customer_no
LEFT JOIN (
  /* 总资产: 总资产 (ID: 305) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, SUM(metric_value) AS `总资产`
  FROM metric_calc_result
  WHERE metric_id = 305
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no'))
) M2 ON M2.data_date = DIM.data_date
   AND M2.customer_no = DIM.customer_no

WHERE DIM.data_date = CAST('${etl_date}' AS DATE);

-- 指标: OPERATING_PROFIT_MARGIN - 营业利润率
-- 公式: (净利润 / 营业收入) * 100
-- 维度: cust_no, date_date
-- 依赖子指标: NET_PROFIT, OPERATING_REVENUE

-- 删除相同跑批日的旧数据，保证重跑不会重复插入
DELETE FROM metric_calc_result WHERE metric_id = 105 AND data_date = CAST('${etl_date}' AS DATE);

INSERT INTO metric_calc_result (
  metric_id,
  metric_code,
  metric_name,
  metric_level,
  metric_type,
  formula_expression,
  component_metric_ids,
  data_date,
  dimension_values,
  dimension_hash,
  metric_value,
  etl_date
)
SELECT
  105 as metric_id,
  'OPERATING_PROFIT_MARGIN' as metric_code,
  '营业利润率' as metric_name,
  1 as metric_level,
  1 as metric_type,
  '(净利润 / 营业收入) * 100' as formula_expression,
  '303,101' as component_metric_ids,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  MD5(JSON_OBJECT('cust_no', DIM.customer_no)) as dimension_hash,
  ((M1.`净利润` / M2.`营业收入`) * 100) as metric_value,
  CAST('${etl_date}' AS DATE) as etl_date
FROM (SELECT A.customer_no,
  B.data_date
  FROM dim_customer A
    CROSS JOIN dim_date B) DIM
  LEFT JOIN (
  /* 净利润: 净利润 (ID: 303) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, SUM(metric_value) AS `净利润`
  FROM metric_calc_result
  WHERE metric_id = 303
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no'))
) M1 ON M1.data_date = DIM.data_date
   AND M1.customer_no = DIM.customer_no
LEFT JOIN (
  /* 营业收入: 营业收入 (ID: 101) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, SUM(metric_value) AS `营业收入`
  FROM metric_calc_result
  WHERE metric_id = 101
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no'))
) M2 ON M2.data_date = DIM.data_date
   AND M2.customer_no = DIM.customer_no

WHERE DIM.data_date = CAST('${etl_date}' AS DATE);

-- 指标: ROE - 净资产收益率
-- 公式: (净利润 / 所有者权益) * 100
-- 维度: cust_no, date_date, prod_code
-- 依赖子指标: NET_PROFIT, EQUITY

-- 删除相同跑批日的旧数据，保证重跑不会重复插入
DELETE FROM metric_calc_result WHERE metric_id = 106 AND data_date = CAST('${etl_date}' AS DATE);

INSERT INTO metric_calc_result (
  metric_id,
  metric_code,
  metric_name,
  metric_level,
  metric_type,
  formula_expression,
  component_metric_ids,
  data_date,
  dimension_values,
  dimension_hash,
  metric_value,
  etl_date
)
SELECT
  106 as metric_id,
  'ROE' as metric_code,
  '净资产收益率' as metric_name,
  1 as metric_level,
  1 as metric_type,
  '(净利润 / 所有者权益) * 100' as formula_expression,
  '303,304' as component_metric_ids,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no, 'prod_code', DIM.product_code) as dimension_values,
  MD5(JSON_OBJECT('cust_no', DIM.customer_no, 'prod_code', DIM.product_code)) as dimension_hash,
  ((M1.`净利润` / M2.`所有者权益`) * 100) as metric_value,
  CAST('${etl_date}' AS DATE) as etl_date
FROM (SELECT A.customer_no,
  B.data_date,
  C.product_code
  FROM dim_customer A
    CROSS JOIN dim_date B
    CROSS JOIN dim_product C) DIM
  LEFT JOIN (
  /* 净利润: 净利润 (ID: 303) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.prod_code')) as product_code, SUM(metric_value) AS `净利润`
  FROM metric_calc_result
  WHERE metric_id = 303
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')), JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.prod_code'))
) M1 ON M1.data_date = DIM.data_date
   AND M1.customer_no = DIM.customer_no
   AND M1.product_code = DIM.product_code
LEFT JOIN (
  /* 所有者权益: 所有者权益 (ID: 304) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.prod_code')) as product_code, SUM(metric_value) AS `所有者权益`
  FROM metric_calc_result
  WHERE metric_id = 304
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')), JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.prod_code'))
) M2 ON M2.data_date = DIM.data_date
   AND M2.customer_no = DIM.customer_no
   AND M2.product_code = DIM.product_code

WHERE DIM.data_date = CAST('${etl_date}' AS DATE);

-- 指标: ROI - 投资回报率
-- 公式: (净利润 / 总资产) * 100
-- 维度: cust_no, date_date
-- 依赖子指标: NET_PROFIT, TOTAL_ASSETS

-- 删除相同跑批日的旧数据，保证重跑不会重复插入
DELETE FROM metric_calc_result WHERE metric_id = 107 AND data_date = CAST('${etl_date}' AS DATE);

INSERT INTO metric_calc_result (
  metric_id,
  metric_code,
  metric_name,
  metric_level,
  metric_type,
  formula_expression,
  component_metric_ids,
  data_date,
  dimension_values,
  dimension_hash,
  metric_value,
  etl_date
)
SELECT
  107 as metric_id,
  'ROI' as metric_code,
  '投资回报率' as metric_name,
  1 as metric_level,
  1 as metric_type,
  '(净利润 / 总资产) * 100' as formula_expression,
  '303,305' as component_metric_ids,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  MD5(JSON_OBJECT('cust_no', DIM.customer_no)) as dimension_hash,
  ((M1.`净利润` / M2.`总资产`) * 100) as metric_value,
  CAST('${etl_date}' AS DATE) as etl_date
FROM (SELECT A.customer_no,
  B.data_date
  FROM dim_customer A
    CROSS JOIN dim_date B) DIM
  LEFT JOIN (
  /* 净利润: 净利润 (ID: 303) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, SUM(metric_value) AS `净利润`
  FROM metric_calc_result
  WHERE metric_id = 303
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no'))
) M1 ON M1.data_date = DIM.data_date
   AND M1.customer_no = DIM.customer_no
LEFT JOIN (
  /* 总资产: 总资产 (ID: 305) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, SUM(metric_value) AS `总资产`
  FROM metric_calc_result
  WHERE metric_id = 305
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no'))
) M2 ON M2.data_date = DIM.data_date
   AND M2.customer_no = DIM.customer_no

WHERE DIM.data_date = CAST('${etl_date}' AS DATE);

-- 指标: DEBT_ASSET_RATIO - 资产负债率
-- 公式: ((总资产 - 所有者权益) / 总资产) * 100
-- 维度: date_date, cust_no
-- 依赖子指标: TOTAL_ASSETS, EQUITY

-- 删除相同跑批日的旧数据，保证重跑不会重复插入
DELETE FROM metric_calc_result WHERE metric_id = 307 AND data_date = CAST('${etl_date}' AS DATE);

INSERT INTO metric_calc_result (
  metric_id,
  metric_code,
  metric_name,
  metric_level,
  metric_type,
  formula_expression,
  component_metric_ids,
  data_date,
  dimension_values,
  dimension_hash,
  metric_value,
  etl_date
)
SELECT
  307 as metric_id,
  'DEBT_ASSET_RATIO' as metric_code,
  '资产负债率' as metric_name,
  1 as metric_level,
  1 as metric_type,
  '((总资产 - 所有者权益) / 总资产) * 100' as formula_expression,
  '305,304' as component_metric_ids,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  MD5(JSON_OBJECT('cust_no', DIM.customer_no)) as dimension_hash,
  (((M1.`总资产` - M2.`所有者权益`) / M1.`总资产`) * 100) as metric_value,
  CAST('${etl_date}' AS DATE) as etl_date
FROM (SELECT A.customer_no,
  B.data_date
  FROM dim_customer A
    CROSS JOIN dim_date B) DIM
  LEFT JOIN (
  /* 总资产: 总资产 (ID: 305) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, SUM(metric_value) AS `总资产`
  FROM metric_calc_result
  WHERE metric_id = 305
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no'))
) M1 ON M1.data_date = DIM.data_date
   AND M1.customer_no = DIM.customer_no
LEFT JOIN (
  /* 所有者权益: 所有者权益 (ID: 304) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, SUM(metric_value) AS `所有者权益`
  FROM metric_calc_result
  WHERE metric_id = 304
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no'))
) M2 ON M2.data_date = DIM.data_date
   AND M2.customer_no = DIM.customer_no

WHERE DIM.data_date = CAST('${etl_date}' AS DATE);

-- 指标: COST_INCOME_RATIO - 成本收入比
-- 公式: (总成本 / 总收入) * 100
-- 维度: cust_no, date_date, prod_code
-- 依赖子指标: TOTAL_COST, TOTAL_INCOME

-- 删除相同跑批日的旧数据，保证重跑不会重复插入
DELETE FROM metric_calc_result WHERE metric_id = 308 AND data_date = CAST('${etl_date}' AS DATE);

INSERT INTO metric_calc_result (
  metric_id,
  metric_code,
  metric_name,
  metric_level,
  metric_type,
  formula_expression,
  component_metric_ids,
  data_date,
  dimension_values,
  dimension_hash,
  metric_value,
  etl_date
)
SELECT
  308 as metric_id,
  'COST_INCOME_RATIO' as metric_code,
  '成本收入比' as metric_name,
  1 as metric_level,
  1 as metric_type,
  '(总成本 / 总收入) * 100' as formula_expression,
  '306,96' as component_metric_ids,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no, 'prod_code', DIM.product_code) as dimension_values,
  MD5(JSON_OBJECT('cust_no', DIM.customer_no, 'prod_code', DIM.product_code)) as dimension_hash,
  ((M1.`总成本` / M2.`总收入`) * 100) as metric_value,
  CAST('${etl_date}' AS DATE) as etl_date
FROM (SELECT A.customer_no,
  B.data_date,
  C.product_code
  FROM dim_customer A
    CROSS JOIN dim_date B
    CROSS JOIN dim_product C) DIM
  LEFT JOIN (
  /* 总成本: 总成本 (ID: 306) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.prod_code')) as product_code, SUM(metric_value) AS `总成本`
  FROM metric_calc_result
  WHERE metric_id = 306
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')), JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.prod_code'))
) M1 ON M1.data_date = DIM.data_date
   AND M1.customer_no = DIM.customer_no
   AND M1.product_code = DIM.product_code
LEFT JOIN (
  /* 总收入: 总收入 (ID: 96) - 按公共维度聚合 */
  SELECT data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')) as customer_no, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.prod_code')) as product_code, SUM(metric_value) AS `总收入`
  FROM metric_calc_result
  WHERE metric_id = 96
  GROUP BY data_date, JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.cust_no')), JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.prod_code'))
) M2 ON M2.data_date = DIM.data_date
   AND M2.customer_no = DIM.customer_no
   AND M2.product_code = DIM.product_code

WHERE DIM.data_date = CAST('${etl_date}' AS DATE);