-- ============================================
-- 复合指标SQL生成验证脚本
-- ============================================

-- 1. 创建fact_daily_balance事实表（如果不存在）
DROP TABLE IF EXISTS fact_daily_balance;

CREATE TABLE fact_daily_balance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    data_date DATE NOT NULL COMMENT '数据日期',
    customer_id BIGINT COMMENT '客户ID',
    org_id INT COMMENT '机构ID',
    product_id INT COMMENT '产品ID',
    account_type VARCHAR(20) COMMENT '账户类型(DEPOSIT-存款/LOAN-贷款)',
    balance DECIMAL(18,2) COMMENT '余额',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_data_date (data_date),
    KEY idx_customer (customer_id),
    KEY idx_org (org_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日余额事实表';

-- 2. 插入测试数据（2个月的数据）
INSERT INTO fact_daily_balance (data_date, balance, customer_id, org_id, product_id, account_type)
VALUES
  -- 2026年2月数据（上月）
  ('2026-02-06', 100000.00, 1001, 101, 1, 'DEPOSIT'),
  ('2026-02-06', 150000.00, 1002, 102, 1, 'DEPOSIT'),
  ('2026-02-06', 200000.00, 1003, 103, 2, 'DEPOSIT'),

  -- 2026年3月数据（当月）
  ('2026-03-06', 120000.00, 1001, 101, 1, 'DEPOSIT'),
  ('2026-03-06', 180000.00, 1002, 102, 1, 'DEPOSIT'),
  ('2026-03-06', 240000.00, 1003, 103, 2, 'DEPOSIT');

-- 3. 验证测试数据
SELECT '=== 测试数据汇总 ===' AS '';
SELECT data_date, COUNT(*) AS record_count, AVG(balance) AS avg_balance, SUM(balance) AS total_balance
FROM fact_daily_balance
GROUP BY data_date
ORDER BY data_date;

-- 4. 执行复合指标SQL（余额增长率计算）
SELECT '=== 复合指标计算结果 ===' AS '';
SELECT
  M1.data_date,
  M1.avg_balance AS current_month_avg,
  M2.avg_balance AS last_month_avg,
  ROUND(((M1.avg_balance - M2.avg_balance) / M2.avg_balance * 100), 2) AS growth_rate_percent
FROM (
  -- 当月数据（2026-03-06）
  SELECT
    data_date,
    AVG(balance) AS avg_balance
  FROM fact_daily_balance
  WHERE data_date = '2026-03-06'
  GROUP BY data_date
) M1
JOIN (
  -- 上月数据（2026-02-06）
  SELECT
    data_date,
    AVG(balance) AS avg_balance
  FROM fact_daily_balance
  WHERE data_date = DATE_ADD('2026-03-06', INTERVAL -1 MONTH)
  GROUP BY data_date
) M2
  ON M1.data_date = M2.data_date;

-- 5. 预期结果验证
SELECT '=== 预期结果验证 ===' AS '';
SELECT
  '当月平均值' AS metric,
  (120000 + 180000 + 240000) / 3 AS expected_value
UNION ALL
SELECT
  '上月平均值' AS metric,
  (100000 + 150000 + 200000) / 3 AS expected_value
UNION ALL
SELECT
  '增长率(%)' AS metric,
  (((120000 + 180000 + 240000) / 3) - ((100000 + 150000 + 200000) / 3)) / ((100000 + 150000 + 200000) / 3) * 100 AS expected_value;
