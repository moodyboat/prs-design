-- ============================================================
-- 重新创建 dim_customer 维度表
-- 基于 ods.ods_ftms_cust_corp_info 源表
-- 执行日期: 2026-03-08
-- ============================================================

USE ads;

-- 1. 备份现有表（可选）
-- DROP TABLE IF EXISTS dim_customer_backup;
-- CREATE TABLE dim_customer_backup AS SELECT * FROM dim_customer;

-- 2. 删除现有表
DROP TABLE IF EXISTS dim_customer;

-- 3. 创建新的 dim_customer 表
CREATE TABLE dim_customer (
  customer_id VARCHAR(50) NOT NULL PRIMARY KEY COMMENT '客户ID（机构ID）',
  parent_code VARCHAR(50) COMMENT '父级代码',
  customer_name VARCHAR(200) COMMENT '客户名称',
  city VARCHAR(100) COMMENT '城市',
  industry VARCHAR(200) COMMENT '行业详情',
  created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_parent_code (parent_code),
  INDEX idx_city (city),
  INDEX idx_industry (industry)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户维度表';

-- 4. 插入数据（使用GROUP BY去重）
INSERT INTO dim_customer (customer_id, parent_code, customer_name, city, industry)
SELECT
  ORGAN_ID AS customer_id,
  MAX(PARENT_CODE) AS parent_code,
  MAX(cust_name) AS customer_name,
  MAX(CUST_CITY) AS city,
  MAX(INDUSTRY_DETAIL) AS industry
FROM ods.ods_ftms_cust_corp_info
WHERE ORGAN_ID IS NOT NULL
  AND ORGAN_ID != ''
GROUP BY ORGAN_ID;

-- 5. 验证结果
SELECT
  '✓ 表创建成功' AS status,
  COUNT(*) AS total_records,
  COUNT(DISTINCT city) AS unique_cities,
  COUNT(DISTINCT industry) AS unique_industries
FROM dim_customer;

-- 6. 显示前10条样本数据
SELECT '=== 前10条样本数据 ===' AS info;
SELECT
  customer_id,
  parent_code,
  customer_name,
  city,
  industry
FROM dim_customer
ORDER BY customer_id
LIMIT 10;
