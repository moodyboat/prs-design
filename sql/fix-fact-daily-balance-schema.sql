-- ========================================
-- 数据库Schema修复脚本
-- 修复fact_daily_balance表结构
-- ========================================

-- 说明：当前数据库的fact_daily_balance表结构可能过旧
-- 需要添加balance_date列以匹配metadata定义

USE ads;

-- 1. 检查表当前结构
DESC fact_daily_balance;
SHOW COLUMNS FROM fact_daily_balance LIKE '%balance%';
SHOW COLUMNS FROM fact_daily_balance LIKE '%date%';

-- 2. 备份数据（可选，建议先备份）
-- CREATE TABLE fact_daily_balance_backup AS SELECT * FROM fact_daily_balance;

-- 3. 添加balance_date列（如果不存在）
-- 先检查列是否已存在
SELECT COUNT(*) INTO @col_exists
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'ads'
  AND TABLE_NAME = 'fact_daily_balance'
  AND COLUMN_NAME = 'balance_date';

-- 如果列不存在，则添加
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE fact_daily_balance ADD COLUMN balance_date DATE COMMENT ''余额日期'' AFTER id',
    'SELECT ''balance_date列已存在，跳过添加'''
);

PREPARE stmt FROM @sql;
EXECUTE stmt;

DEALLOCATE PREPARE stmt;

-- 4. 添加索引
ALTER TABLE fact_daily_balance ADD INDEX IF NOT EXISTS idx_balance_date (balance_date);

-- 5. 验证修改
DESC fact_daily_balance;

-- 6. 更新数据（如果需要将data_date复制到balance_date）
-- UPDATE fact_daily_balance SET balance_date = data_date WHERE balance_date IS NULL;

-- 7. 检查结果
SELECT
    COUNT(*) as total_rows,
    COUNT(balance_date) as balance_date_count,
    COUNT(data_date) as data_date_count
FROM fact_daily_balance;

-- 8. 显示表结构
SHOW CREATE TABLE fact_daily_balance\G
