-- 检查fact_daily_balance表结构的SQL
-- 如果表不存在，创建测试表

-- 1. 先检查表是否存在
SHOW TABLES LIKE 'fact_daily_balance';

-- 2. 查看表结构
DESC fact_daily_balance;

-- 3. 查看建表语句
SHOW CREATE TABLE fact_daily_balance;

-- 4. 如果需要添加balance_date列
-- ALTER TABLE fact_daily_balance ADD COLUMN balance_date DATE COMMENT '余额日期';
-- ALTER TABLE fact_daily_balance ADD INDEX idx_balance_date (balance_date);

-- 5. 检查现有数据
SELECT COUNT(*) as row_count,
       MIN(data_date) as min_date,
       MAX(data_date) as max_date
FROM fact_daily_balance;
