-- ========================================
-- Phase 1: 数据准备 - 创建维度表和事实表
-- ========================================

-- Step 1.1: 创建客户维度表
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户维度表';

-- 插入4个测试客户
INSERT INTO dim_customer VALUES
(1001, '张三', '个人', 'IT', '北京', 'A', '2020-01-15', NOW(), NOW()),
(1002, '李四', '个人', '金融', '上海', 'AA', '2019-06-20', NOW(), NOW()),
(1003, '华为技术有限公司', '企业', 'IT', '深圳', 'AAA', '2015-01-01', NOW(), NOW()),
(1004, '腾讯科技', '企业', 'IT', '深圳', 'AAA', '2016-05-15', NOW(), NOW())
ON DUPLICATE KEY UPDATE customer_name=VALUES(customer_name);

-- Step 1.2: 创建币种维度表
CREATE TABLE IF NOT EXISTS dim_currency (
    currency_code VARCHAR(10) PRIMARY KEY,
    currency_name VARCHAR(50) NOT NULL,
    currency_symbol VARCHAR(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='币种维度表';

INSERT INTO dim_currency VALUES
('CNY', '人民币', '¥'),
('USD', '美元', '$'),
('EUR', '欧元', '€')
ON DUPLICATE KEY UPDATE currency_name=VALUES(currency_name);

-- Step 1.3: 插入日期维度数据（使用现有dim_date表结构）
INSERT INTO dim_date (date_id, date_value, year, month, quarter, day, week, is_weekend, is_holiday)
VALUES
(20240115, '2024-01-15', 2024, 1, 1, 15, 3, 0, 0),
(20240215, '2024-02-15', 2024, 2, 1, 15, 7, 0, 0)
ON DUPLICATE KEY UPDATE year=VALUES(year);

-- Step 1.4: 创建贷款明细事实表
CREATE TABLE IF NOT EXISTS fact_loan_detail (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_date DATE NOT NULL COMMENT '贷款日期(余额日期)',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    currency VARCHAR(10) NOT NULL COMMENT '币种代码',
    loan_amount DECIMAL(18,2) COMMENT '贷款金额',
    balance DECIMAL(18,2) COMMENT '贷款余额',
    interest_rate DECIMAL(5,4) COMMENT '利率',
    loan_term INT COMMENT '贷款期限(月)',
    product_type VARCHAR(50) COMMENT '产品类型',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_loan_date (loan_date),
    INDEX idx_customer (customer_id),
    INDEX idx_currency (currency)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='贷款明细事实表';

-- 清空旧数据（如果存在）
DELETE FROM fact_loan_detail WHERE loan_date IN ('2024-01-15', '2024-02-15');

-- 插入2024年1月数据
INSERT INTO fact_loan_detail VALUES
(NULL, '2024-01-15', 1001, 'CNY', 200000.00, 199800.00, 0.0490, 360, '个人住房贷款', NOW(), NOW()),
(NULL, '2024-01-15', 1002, 'CNY', 150000.00, 149500.00, 0.0475, 240, '个人消费贷款', NOW(), NOW()),
(NULL, '2024-01-15', 1003, 'CNY', 5000000.00, 4950000.00, 0.0435, 60, '企业流动资金贷款', NOW(), NOW()),
(NULL, '2024-01-15', 1003, 'USD', 1000000.00, 995000.00, 0.0450, 36, '企业外币贷款', NOW(), NOW()),
(NULL, '2024-01-15', 1004, 'CNY', 8000000.00, 7950000.00, 0.0425, 84, '企业项目贷款', NOW(), NOW());

-- 插入2024年2月数据（环比增长）
INSERT INTO fact_loan_detail VALUES
(NULL, '2024-02-15', 1001, 'CNY', 200000.00, 199600.00, 0.0490, 360, '个人住房贷款', NOW(), NOW()),
(NULL, '2024-02-15', 1002, 'CNY', 150000.00, 149000.00, 0.0475, 240, '个人消费贷款', NOW(), NOW()),
(NULL, '2024-02-15', 1003, 'CNY', 5500000.00, 5445000.00, 0.0435, 60, '企业流动资金贷款', NOW(), NOW()),
(NULL, '2024-02-15', 1003, 'USD', 1100000.00, 1094500.00, 0.0450, 36, '企业外币贷款', NOW(), NOW()),
(NULL, '2024-02-15', 1004, 'CNY', 8500000.00, 8450000.00, 0.0425, 84, '企业项目贷款', NOW(), NOW());

-- 验证数据
SELECT '维度表数据:' as type;
SELECT 'dim_customer' as table_name, COUNT(*) as count FROM dim_customer
UNION ALL
SELECT 'dim_currency', COUNT(*) FROM dim_currency
UNION ALL
SELECT 'dim_date', COUNT(*) FROM dim_date;

SELECT '事实表数据:' as type;
SELECT
    loan_date,
    COUNT(*) as record_count,
    SUM(balance) as total_balance
FROM fact_loan_detail
GROUP BY loan_date
ORDER BY loan_date;
