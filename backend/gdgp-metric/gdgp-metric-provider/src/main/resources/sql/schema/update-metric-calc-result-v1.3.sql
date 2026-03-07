-- ============================================================
-- metric_calc_result 表结构更新脚本
-- 版本: v1.2 → v1.3
-- 更新日期: 2026-03-07
-- 说明: 同步表结构与建表语句.sql v1.3
-- ============================================================

USE ads;

-- 1. 添加缺失的字段
ALTER TABLE metric_calc_result
ADD COLUMN IF NOT EXISTS metric_level INT DEFAULT 0 COMMENT '指标层级(0:L0基础, 1:L1复合, 2:L2复合)' AFTER metric_name,
ADD COLUMN IF NOT EXISTS metric_type VARCHAR(50) COMMENT '指标类型(BASE/COMPOUND)' AFTER metric_level,
ADD COLUMN IF NOT EXISTS formula_expression TEXT COMMENT '公式表达式(复合指标)' AFTER metric_type,
ADD COLUMN IF NOT EXISTS component_metric_ids VARCHAR(500) COMMENT '组成指标ID列表(复合指标,逗号分隔)' AFTER formula_expression,
ADD COLUMN IF NOT EXISTS dimension_hash VARCHAR(32) COMMENT '维度哈希值(MD5,用于去重)' AFTER dimension_values,
ADD COLUMN IF NOT EXISTS updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER created_time;

-- 2. 修改字段类型（MySQL 5.7+ 支持 IF EXISTS 语法，否则需要先检查）
-- 注意：执行前请先检查字段类型，如果已经是正确类型则跳过

-- 修改 dimension_values 从 TEXT 到 JSON（如果当前是 TEXT）
-- ALTER TABLE metric_calc_result MODIFY COLUMN dimension_values JSON COMMENT '维度值(JSON格式)';

-- 修改 etl_date 从 DATETIME 到 DATE（如果当前是 DATETIME）
-- ALTER TABLE metric_calc_result MODIFY COLUMN etl_date DATE COMMENT 'ETL日期(数据处理日期)';

-- 3. 添加缺失的索引
ALTER TABLE metric_calc_result
ADD INDEX IF NOT EXISTS idx_dimension_hash (dimension_hash),
ADD INDEX IF NOT EXISTS idx_metric_date (metric_code, data_date);

-- 4. 验证表结构
DESCRIBE metric_calc_result;

-- 5. 显示更新完成信息
SELECT 'metric_calc_result 表结构更新完成！' AS message;
