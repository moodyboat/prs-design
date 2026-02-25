-- ========================================
-- 银行业指标体系测试数据
-- ========================================

-- 1. 创建维度表

-- 1.1 客户维度表
CREATE TABLE IF NOT EXISTS dim_customer (
    customer_id BIGINT PRIMARY KEY COMMENT '客户ID',
    customer_name VARCHAR(100) COMMENT '客户名称',
    customer_type VARCHAR(20) COMMENT '客户类型(个人/企业)',
    industry VARCHAR(50) COMMENT '行业',
    region VARCHAR(50) COMMENT '地区',
    credit_level VARCHAR(10) COMMENT '信用等级',
    open_date DATE COMMENT '开户日期',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='客户维度表';

-- 1.2 日期维度表
CREATE TABLE IF NOT EXISTS dim_date (
    date_id INT PRIMARY KEY COMMENT '日期ID(YYYYMMDD)',
    date_value DATE COMMENT '日期',
    year INT COMMENT '年份',
    quarter INT COMMENT '季度',
    month INT COMMENT '月份',
    day INT COMMENT '日',
    week INT COMMENT '周',
    is_weekend TINYINT COMMENT '是否周末',
    is_holiday TINYINT COMMENT '是否节假日',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='日期维度表';

-- 1.3 机构维度表
CREATE TABLE IF NOT EXISTS dim_organization (
    org_id INT PRIMARY KEY COMMENT '机构ID',
    org_name VARCHAR(100) COMMENT '机构名称',
    org_level INT COMMENT '机构层级',
    parent_org_id INT COMMENT '上级机构ID',
    org_type VARCHAR(20) COMMENT '机构类型',
    region VARCHAR(50) COMMENT '所在地区',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='机构维度表';

-- 1.4 产品维度表
CREATE TABLE IF NOT EXISTS dim_product (
    product_id INT PRIMARY KEY COMMENT '产品ID',
    product_name VARCHAR(100) COMMENT '产品名称',
    product_type VARCHAR(50) COMMENT '产品类型',
    risk_level VARCHAR(10) COMMENT '风险等级',
    currency VARCHAR(10) COMMENT '币种',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='产品维度表';

-- 2. 创建事实表

-- 2.1 日余额事实表
CREATE TABLE IF NOT EXISTS fact_daily_balance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    balance_date DATE COMMENT '余额日期',
    customer_id BIGINT COMMENT '客户ID',
    org_id INT COMMENT '机构ID',
    product_id INT COMMENT '产品ID',
    account_type VARCHAR(20) COMMENT '账户类型(DEPOSIT-存款/LOAN-贷款)',
    balance DECIMAL(18,2) COMMENT '余额',
    avg_balance DECIMAL(18,2) COMMENT '日均余额',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_date (balance_date),
    INDEX idx_customer (customer_id),
    INDEX idx_org (org_id),
    INDEX idx_product (product_id)
) COMMENT='日余额事实表';

-- 2.2 交易明细事实表
CREATE TABLE IF NOT EXISTS fact_transaction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trans_date DATE COMMENT '交易日期',
    customer_id BIGINT COMMENT '客户ID',
    org_id INT COMMENT '机构ID',
    product_id INT COMMENT '产品ID',
    trans_type VARCHAR(20) COMMENT '交易类型',
    trans_amount DECIMAL(18,2) COMMENT '交易金额',
    balance_after DECIMAL(18,2) COMMENT '交易后余额',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_date (trans_date),
    INDEX idx_customer (customer_id),
    INDEX idx_type (trans_type)
) COMMENT='交易明细事实表';

-- 3. 插入测试数据

-- 3.1 插入客户数据
INSERT INTO dim_customer (customer_id, customer_name, customer_type, industry, region, credit_level, open_date) VALUES
(1001, '张三', '个人', 'IT', '北京', 'A', '2020-01-15'),
(1002, '李四', '个人', '金融', '上海', 'AA', '2019-06-20'),
(1003, '王五', '个人', '制造业', '广州', 'BBB', '2021-03-10'),
(1004, '华为技术有限公司', '企业', 'IT', '深圳', 'AAA', '2015-01-01'),
(1005, '腾讯科技', '企业', 'IT', '深圳', 'AAA', '2016-05-15'),
(1006, '阿里巴巴', '企业', '电商', '杭州', 'AAA', '2014-08-20'),
(1007, '赵六', '个人', '教育', '成都', 'BB', '2022-01-01'),
(1008, '中国石化', '企业', '能源', '北京', 'AA', '2010-03-15');

-- 3.2 插入机构数据
INSERT INTO dim_organization (org_id, org_name, org_level, parent_org_id, org_type, region) VALUES
(1, '总行', 1, NULL, '总行', '北京'),
(2, '北京分行', 2, 1, '分行', '北京'),
(3, '上海分行', 2, 1, '分行', '上海'),
(4, '深圳分行', 2, 1, '分行', '深圳'),
(5, '北京朝阳支行', 3, 2, '支行', '北京'),
(6, '上海浦东支行', 3, 3, '支行', '上海'),
(7, '深圳南山支行', 3, 4, '支行', '深圳');

-- 3.3 插入产品数据
INSERT INTO dim_product (product_id, product_name, product_type, risk_level, currency) VALUES
(101, '活期存款', '存款', '低', 'CNY'),
(102, '定期存款', '存款', '低', 'CNY'),
(103, '个人住房贷款', '贷款', '中', 'CNY'),
(104, '企业流动资金贷款', '贷款', '中', 'CNY'),
(105, '信用卡', '信用卡', '中', 'CNY'),
(106, '理财产品', '理财', '高', 'CNY'),
(107, '不良贷款', '贷款', '高', 'CNY');

-- 3.4 插入日期数据（2024年1月）
INSERT INTO dim_date (date_id, date_value, year, quarter, month, day, week, is_weekend, is_holiday)
SELECT
    CAST(DATE_FORMAT(d, '%Y%m%d') as UNSIGNED) as date_id,
    d as date_value,
    YEAR(d) as year,
    QUARTER(d) as quarter,
    MONTH(d) as month,
    DAY(d) as day,
    WEEK(d) as week,
    CASE WHEN DAYOFWEEK(d) IN (1, 7) THEN 1 ELSE 0 END as is_weekend,
    0 as is_holiday
FROM (
    SELECT DATE('2024-01-01') + INTERVAL seq DAY as d
    FROM (
        SELECT 0 as seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
        SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
        SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION
        SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION
        SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION
        SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30
    ) days
) dates;

-- 3.5 插入日余额数据（2024年1月）
-- 个人客户存款
INSERT INTO fact_daily_balance (balance_date, customer_id, org_id, product_id, account_type, balance, avg_balance)
SELECT
    DATE_ADD('2024-01-01', INTERVAL seq DAY) as balance_date,
    1001 as customer_id,
    5 as org_id,
    101 as product_id,
    'DEPOSIT' as account_type,
    50000 + FLOOR(RAND() * 10000) as balance,
    48000 + FLOOR(RAND() * 5000) as avg_balance
FROM (
    SELECT 0 as seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
    SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
    SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION
    SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION
    SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION
    SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30
) days;

-- 企业客户存款
INSERT INTO fact_daily_balance (balance_date, customer_id, org_id, product_id, account_type, balance, avg_balance)
SELECT
    DATE_ADD('2024-01-01', INTERVAL seq DAY) as balance_date,
    1004 as customer_id,
    5 as org_id,
    102 as product_id,
    'DEPOSIT' as account_type,
    5000000 + FLOOR(RAND() * 500000) as balance,
    4800000 + FLOOR(RAND() * 200000) as avg_balance
FROM (
    SELECT 0 as seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
    SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
    SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION
    SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION
    SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION
    SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30
) days;

-- 个人贷款
INSERT INTO fact_daily_balance (balance_date, customer_id, org_id, product_id, account_type, balance, avg_balance)
SELECT
    DATE_ADD('2024-01-01', INTERVAL seq DAY) as balance_date,
    1001 as customer_id,
    5 as org_id,
    103 as product_id,
    'LOAN' as account_type,
    200000 - FLOOR(seq * 100) as balance,
    200000 - FLOOR(seq * 95) as avg_balance
FROM (
    SELECT 0 as seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
    SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
    SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION
    SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION
    SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION
    SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30
) days;

-- 企业贷款
INSERT INTO fact_daily_balance (balance_date, customer_id, org_id, product_id, account_type, balance, avg_balance)
SELECT
    DATE_ADD('2024-01-01', INTERVAL seq DAY) as balance_date,
    1004 as customer_id,
    5 as org_id,
    104 as product_id,
    'LOAN' as account_type,
    10000000 - FLOOR(seq * 1000) as balance,
    10000000 - FLOOR(seq * 950) as avg_balance
FROM (
    SELECT 0 as seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
    SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
    SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION
    SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION
    SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION
    SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30
) days;

-- 不良贷款
INSERT INTO fact_daily_balance (balance_date, customer_id, org_id, product_id, account_type, balance, avg_balance)
SELECT
    DATE_ADD('2024-01-01', INTERVAL seq DAY) as balance_date,
    1003 as customer_id,
    6 as org_id,
    107 as product_id,
    'LOAN' as account_type,
    500000 as balance,
    500000 as avg_balance
FROM (
    SELECT 0 as seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
    SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
    SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION
    SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION
    SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION
    SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30
) days;

-- 3.6 插入交易数据
INSERT INTO fact_transaction (trans_date, customer_id, org_id, product_id, trans_type, trans_amount, balance_after)
SELECT
    DATE_ADD('2024-01-01', INTERVAL seq DAY) as trans_date,
    1001 as customer_id,
    5 as org_id,
    101 as product_id,
    CASE WHEN RAND() > 0.5 THEN 'DEPOSIT' ELSE 'WITHDRAW' END as trans_type,
    FLOOR(RAND() * 10000) + 1000 as trans_amount,
    50000 + FLOOR(RAND() * 10000) as balance_after
FROM (
    SELECT 0 as seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
    SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
    SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION
    SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION
    SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION
    SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30
) days;

-- 验证数据
SELECT '维度表数据' as type, 'dim_customer' as table_name, COUNT(*) as count FROM dim_customer
UNION ALL
SELECT '维度表数据', 'dim_organization', COUNT(*) FROM dim_organization
UNION ALL
SELECT '维度表数据', 'dim_product', COUNT(*) FROM dim_product
UNION ALL
SELECT '维度表数据', 'dim_date', COUNT(*) FROM dim_date
UNION ALL
SELECT '事实表数据', 'fact_daily_balance', COUNT(*) FROM fact_daily_balance
UNION ALL
SELECT '事实表数据', 'fact_transaction', COUNT(*) FROM fact_transaction;
