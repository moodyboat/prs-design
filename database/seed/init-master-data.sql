-- =====================================================
-- PRS Design 知识库初始化数据脚本
-- Database: ads
-- Version: 2.0.0
-- Created: 2026-03-10
-- =====================================================

USE `ads`;

-- =====================================================
-- 1. 主数据配置 (Master Data)
-- =====================================================

-- 1.1 数据类型配置
INSERT INTO `data_type_config` (`data_type`, `display_name`, `db_mapping`) VALUES
('VARCHAR', '字符串', 'VARCHAR(255)'),
('VARCHAR_LONG', '长文本', 'VARCHAR(1000)'),
('TEXT', '文本', 'TEXT'),
('INT', '整数', 'INT(11)'),
('BIGINT', '长整数', 'BIGINT(20)'),
('DECIMAL', '小数', 'DECIMAL(20,4)'),
('DATE', '日期', 'DATE'),
('DATETIME', '日期时间', 'DATETIME'),
('TIMESTAMP', '时间戳', 'TIMESTAMP'),
('BOOLEAN', '布尔', 'TINYINT(1)')
ON DUPLICATE KEY UPDATE `display_name` = VALUES(`display_name`);

-- 1.2 字段用途配置
INSERT INTO `field_usage_config` (`usage_type`, `display_name`, `description`) VALUES
('维度', '维度', '作为分析维度使用，必须设置dimension_name'),
('属性', '属性', '作为属性字段使用，dimension_name为null')
ON DUPLICATE KEY UPDATE `display_name` = VALUES(`display_name`);

-- 1.3 聚合函数配置
INSERT INTO `aggregation_function_config` (`function_type`, `display_name`, `description`, `template`) VALUES
('SUM', '求和', '计算数值总和', '{function}({field})'),
('COUNT', '计数', '计算记录数', '{function}({field})'),
('COUNT_DISTINCT', '去重计数', '计算不重复值的数量', 'COUNT(DISTINCT {field})'),
('AVG', '平均值', '计算数值平均值', '{function}({field})'),
('MIN', '最小值', '计算最小值', '{function}({field})'),
('MAX', '最大值', '计算最大值', '{function}({field})'),
('STDDEV', '标准差', '计算标准差', 'STDDEV({field})'),
('VARIANCE', '方差', '计算方差', 'VARIANCE({field})')
ON DUPLICATE KEY UPDATE `display_name` = VALUES(`display_name`);

-- =====================================================
-- 2. 示例数据源配置
-- =====================================================

-- 注意：密码需要加密存储，此处为明文示例，实际使用时请修改
INSERT INTO `data_source_config`
(`source_name`, `db_type`, `jdbc_url`, `username`, `password`, `host`, `port`, `database_name`, `is_active`)
VALUES
('本地MySQL', 'MySQL', 'jdbc:mysql://localhost:3306/ads?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai', 'root', 'p900110', 'localhost', 3306, 'ads', 1)
ON DUPLICATE KEY UPDATE `jdbc_url` = VALUES(`jdbc_url`);

-- =====================================================
-- 3. 示例指标定义
-- =====================================================

-- 清空测试数据（避免重复）
DELETE FROM `metric_base_info` WHERE `metric_code` IN (
    'TOTAL_LOAN_BALANCE',
    'TOTAL_DEPOSIT_BALANCE',
    'LOAN_TO_DEPOSIT_RATIO',
    'NPL_RATIO',
    'NET_INTEREST_INCOME',
    'INTEREST_INCOME',
    'INTEREST_EXPENSE'
);

-- 插入L0基础指标示例
INSERT INTO `metric_base_info`
(`metric_code`, `metric_name`, `metric_level`, `metric_type`, `fact_table_code`, `aggregation_type`, `dimensions`, `metric_unit`, `data_date_type`, `description`, `is_active`, `is_deleted`)
VALUES
('TOTAL_LOAN_BALANCE', '贷款总余额', 0, 'BASE', 'fact_daily_balance', 'SUM', '[{"dim_source":"USER","dim_field_code":"customer_no","priority":1},{"dim_source":"USER","dim_field_code":"data_date","priority":2}]', '元', 'balance_date', '截至某日的贷款总余额', 1, 0),
('TOTAL_DEPOSIT_BALANCE', '存款总余额', 0, 'BASE', 'fact_daily_balance', 'SUM', '[{"dim_source":"USER","dim_field_code":"customer_no","priority":1},{"dim_source":"USER","dim_field_code":"data_date","priority":2}]', '元', 'balance_date', '截至某日的存款总余额', 1, 0),
('INTEREST_INCOME', '利息收入', 0, 'BASE', 'fact_interest', 'SUM', '[{"dim_source":"USER","dim_field_code":"customer_no","priority":1},{"dim_source":"USER","dim_field_code":"data_date","priority":2}]', '元', 'data_date', '某日的利息收入', 1, 0),
('INTEREST_EXPENSE', '利息支出', 0, 'BASE', 'fact_interest', 'SUM', '[{"dim_source":"USER","dim_field_code":"customer_no","priority":1},{"dim_source":"USER","dim_field_code":"data_date","priority":2}]', '元', 'data_date', '某日的利息支出', 1, 0);

-- 插入L1复合指标示例
INSERT INTO `metric_base_info`
(`metric_code`, `metric_name`, `metric_level`, `metric_type`, `dimensions`, `components`, `formula_expression`, `metric_unit`, `data_date_type`, `description`, `is_active`, `is_deleted`)
VALUES
('LOAN_TO_DEPOSIT_RATIO', '存贷比', 1, 'COMPOUND', '[{"dim_source":"AUTO","dim_field_code":"customer_no","priority":1},{"dim_source":"AUTO","dim_field_code":"data_date","priority":2}]', '[{"metricCode":"TOTAL_LOAN_BALANCE","order":1,"operator":"/","coefficient":1.0},{"metricCode":"TOTAL_DEPOSIT_BALANCE","order":2,"operator":null,"coefficient":1.0}]', '(TOTAL_LOAN_BALANCE / TOTAL_DEPOSIT_BALANCE) * 100', '%', 'balance_date', '贷款余额与存款余额的比值', 1, 0),
('NPL_RATIO', '不良贷款率', 1, 'COMPOUND', '[{"dim_source":"AUTO","dim_field_code":"customer_no","priority":1},{"dim_source":"AUTO","dim_field_code":"data_date","priority":2}]', NULL, '(NPL_AMOUNT / TOTAL_LOAN_BALANCE) * 100', '%', 'balance_date', '不良贷款与总贷款的比值', 1, 0),
('NET_INTEREST_INCOME', '净利息收入', 1, 'COMPOUND', '[{"dim_source":"AUTO","dim_field_code":"customer_no","priority":1},{"dim_source":"AUTO","dim_field_code":"data_date","priority":2}]', '[{"metricCode":"INTEREST_INCOME","order":1,"operator":"-","coefficient":1.0},{"metricCode":"INTEREST_EXPENSE","order":2,"operator":null,"coefficient":1.0}]', 'INTEREST_INCOME - INTEREST_EXPENSE', '元', 'data_date', '利息收入减去利息支出', 1, 0);

-- 插入指标组成关系（L1复合指标）
DELETE FROM `metric_component` WHERE `parent_metric_code` IN ('LOAN_TO_DEPOSIT_RATIO', 'NET_INTEREST_INCOME');

INSERT INTO `metric_component` (`parent_metric_code`, `child_metric_code`, `component_order`, `operator`, `coefficient`, `is_deleted`) VALUES
('LOAN_TO_DEPOSIT_RATIO', 'TOTAL_LOAN_BALANCE', 1, '/', 1.0, 0),
('LOAN_TO_DEPOSIT_RATIO', 'TOTAL_DEPOSIT_BALANCE', 2, NULL, 1.0, 0),
('NET_INTEREST_INCOME', 'INTEREST_INCOME', 1, '-', 1.0, 0),
('NET_INTEREST_INCOME', 'INTEREST_EXPENSE', 2, NULL, 1.0, 0);

-- =====================================================
-- 4. 示例维度表定义
-- =====================================================

-- 清空测试数据
DELETE FROM `dim_table_def` WHERE `table_code` IN ('dim_date', 'dim_customer', 'dim_product');

-- 插入维度表定义
INSERT INTO `dim_table_def`
(`table_code`, `table_name`, `data_source_id`, `row_count`, `description`, `is_deleted`)
VALUES
('dim_date', '日期维度表', 1, 0, '存储日期相关维度信息', 0),
('dim_customer', '客户维度表', 1, 0, '存储客户相关维度信息', 0),
('dim_product', '产品维度表', 1, 0, '存储产品相关维度信息', 0);

-- =====================================================
-- 5. 示例维度字段定义
-- =====================================================

-- 日期维度字段
DELETE FROM `dim_field_def` WHERE `table_code` = 'dim_date';

INSERT INTO `dim_field_def`
(`table_code`, `field_code`, `column_name`, `data_type`, `field_usage_type`, `dimension_name`, `enum_count`, `is_primary_key`, `comment`, `is_deleted`)
VALUES
('dim_date', 'data_date', 'data_date', 'DATE', '维度', 'data_date', 3653, 1, '日期', 0),
('dim_date', 'year_no', 'year_no', 'INT', '属性', NULL, 10, 0, '年', 0),
('dim_date', 'month_no', 'month_no', 'INT', '属性', NULL, 12, 0, '月', 0),
('dim_date', 'day_no', 'day_no', 'INT', '属性', NULL, 31, 0, '日', 0),
('dim_date', 'quarter_no', 'quarter_no', 'INT', '属性', NULL, 4, 0, '季度', 0),
('dim_date', 'week_no', 'week_no', 'INT', '属性', NULL, 53, 0, '周', 0),
('dim_date', 'year_month', 'year_month', 'VARCHAR(10)', '属性', NULL, 120, 0, '年月', 0);

-- 客户维度字段
DELETE FROM `dim_field_def` WHERE `table_code` = 'dim_customer';

INSERT INTO `dim_field_def`
(`table_code`, `field_code`, `column_name`, `data_type`, `field_usage_type`, `dimension_name`, `enum_count`, `is_primary_key`, `comment`, `is_deleted`)
VALUES
('dim_customer', 'customer_no', 'customer_no', 'VARCHAR(50)', '维度', 'customer_no', 1000, 1, '客户编号', 0),
('dim_customer', 'customer_name', 'customer_name', 'VARCHAR(200)', '属性', NULL, 1000, 0, '客户名称', 0),
('dim_customer', 'customer_type', 'customer_type', 'VARCHAR(50)', '属性', NULL, 10, 0, '客户类型', 0),
('dim_customer', 'industry', 'industry', 'VARCHAR(100)', '属性', NULL, 50, 0, '所属行业', 0);

-- 产品维度字段
DELETE FROM `dim_field_def` WHERE `table_code` = 'dim_product';

INSERT INTO `dim_field_def`
(`table_code`, `field_code`, `column_name`, `data_type`, `field_usage_type`, `dimension_name`, `enum_count`, `is_primary_key`, `comment`, `is_deleted`)
VALUES
('dim_product', 'product_id', 'product_id', 'VARCHAR(50)', '维度', 'product_id', 100, 1, '产品编号', 0),
('dim_product', 'product_name', 'product_name', 'VARCHAR(200)', '属性', NULL, 100, 0, '产品名称', 0),
('dim_product', 'product_category', 'product_category', 'VARCHAR(100)', '属性', NULL, 20, 0, '产品类别', 0),
('dim_product', 'product_line', 'product_line', 'VARCHAR(100)', '属性', NULL, 10, 0, '产品线', 0);

-- =====================================================
-- 6. 示例维度关联关系
-- =====================================================

-- 清空测试数据
DELETE FROM `dimension_relation` WHERE `from_table` IN ('dim_date', 'dim_customer', 'dim_product');

-- 插入维度关联关系
INSERT INTO `dimension_relation`
(`relation_name`, `from_table`, `to_table`, `join_type`, `join_order`, `join_condition`, `is_deleted`)
VALUES
('日期-客户关联', 'dim_date', 'dim_customer', 'CROSS', 1, '[]', 0),
('日期-产品关联', 'dim_date', 'dim_product', 'CROSS', 1, '[]', 0);

-- =====================================================
-- 7. 示例事实表定义
-- =====================================================

-- 清空测试数据
DELETE FROM `data_table_def` WHERE `table_code` IN ('fact_daily_balance', 'fact_interest');

-- 插入事实表定义
INSERT INTO `data_table_def`
(`table_code`, `table_name`, `data_source_id`, `table_type`, `row_count`, `description`, `is_deleted`)
VALUES
('fact_daily_balance', '每日余额事实表', 1, 'fact', 0, '存储每日的贷款和存款余额数据', 0),
('fact_interest', '利息事实表', 1, 'fact', 0, '存储每日的利息收入和支出数据', 0);

-- =====================================================
-- 8. 示例事实字段定义
-- =====================================================

-- 每日余额事实表字段
DELETE FROM `data_field_def` WHERE `table_code` = 'fact_daily_balance';

INSERT INTO `data_field_def`
(`table_code`, `field_code`, `column_name`, `data_type`, `field_length`, `is_primary_key`, `is_required`, `comment`, `is_deleted`)
VALUES
('fact_daily_balance', 'customer_no', 'customer_no', 'VARCHAR', 50, 1, 1, '客户编号', 0),
('fact_daily_balance', 'balance_date', 'balance_date', 'DATE', NULL, 1, 1, '余额日期', 0),
('fact_daily_balance', 'loan_balance', 'loan_balance', 'DECIMAL', '20,4', 0, 1, '贷款余额', 0),
('fact_daily_balance', 'deposit_balance', 'deposit_balance', 'DECIMAL', '20,4', 0, 1, '存款余额', 0),
('fact_daily_balance', 'npl_balance', 'npl_balance', 'DECIMAL', '20,4', 0, 0, '不良贷款余额', 0);

-- 利息事实表字段
DELETE FROM `data_field_def` WHERE `table_code` = 'fact_interest';

INSERT INTO `data_field_def`
(`table_code`, `field_code`, `column_name`, `data_type`, `field_length`, `is_primary_key`, `is_required`, `comment`, `is_deleted`)
VALUES
('fact_interest', 'customer_no', 'customer_no', 'VARCHAR', 50, 1, 1, '客户编号', 0),
('fact_interest', 'data_date', 'data_date', 'DATE', NULL, 1, 1, '数据日期', 0),
('fact_interest', 'interest_income', 'interest_income', 'DECIMAL', '20,4', 0, 1, '利息收入', 0),
('fact_interest', 'interest_expense', 'interest_expense', 'DECIMAL', '20,4', 0, 1, '利息支出', 0);

-- =====================================================
-- 初始化完成
-- =====================================================

-- 显示初始化统计
SELECT '=== 初始化完成 ===' AS message;
SELECT CONCAT('数据类型配置: ', COUNT(*), ' 条') AS stat FROM `data_type_config` WHERE `is_deleted` = 0;
SELECT CONCAT('字段用途配置: ', COUNT(*), ' 条') AS stat FROM `field_usage_config` WHERE `is_deleted` = 0;
SELECT CONCAT('聚合函数配置: ', COUNT(*), ' 条') AS stat FROM `aggregation_function_config` WHERE `is_deleted` = 0;
SELECT CONCAT('数据源配置: ', COUNT(*), ' 条') AS stat FROM `data_source_config` WHERE `is_deleted` = 0;
SELECT CONCAT('指标定义: ', COUNT(*), ' 条') AS stat FROM `metric_base_info` WHERE `is_deleted` = 0;
SELECT CONCAT('维度表定义: ', COUNT(*), ' 条') AS stat FROM `dim_table_def` WHERE `is_deleted` = 0;
SELECT CONCAT('维度字段定义: ', COUNT(*), ' 条') AS stat FROM `dim_field_def` WHERE `is_deleted` = 0;
SELECT CONCAT('事实表定义: ', COUNT(*), ' 条') AS stat FROM `data_table_def` WHERE `is_deleted` = 0;
