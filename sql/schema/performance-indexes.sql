-- ============================================
-- PRS指标定义系统 - 性能优化索引
-- ============================================
-- 创建日期: 2026-02-25
-- 用途: 为常用查询添加索引以提升性能
-- ============================================

USE ads;

-- 1. metric_base_info 表索引
-- 用于指标查询、过滤和排序

-- 1.1 查询优化索引（支持 queryPage 方法）
-- 覆盖：is_deleted, metric_type, created_time
CREATE INDEX IF NOT EXISTS idx_metric_query
ON metric_base_info(is_deleted, metric_type, created_time DESC);

-- 1.2 指标编码查询索引（唯一）
-- 用于 getByCode 方法
CREATE INDEX IF NOT EXISTS idx_metric_code
ON metric_base_info(metric_code);

-- 1.3 事实表查询索引
-- 用于 listByFactTable 方法
CREATE INDEX IF NOT EXISTS idx_metric_fact_table
ON metric_base_info(fact_table_code, is_deleted);

-- 1.4 指标类型查询索引
-- 用于 listByType 方法
CREATE INDEX IF NOT EXISTS idx_metric_type
ON metric_base_info(metric_type, is_deleted);

-- 2. dim_table_def 表索引
-- 用于维度表查询

CREATE INDEX IF NOT EXISTS idx_dim_table_code
ON dim_table_def(table_code, is_deleted);

CREATE INDEX IF NOT EXISTS idx_dim_table_source
ON dim_table_def(source_id, is_deleted);

-- 3. dim_field_def 表索引
-- 用于维度字段查询

CREATE INDEX IF NOT EXISTS idx_dim_field_table
ON dim_field_def(table_code, is_deleted);

CREATE INDEX IF NOT EXISTS idx_dim_field_code
ON dim_field_def(table_code, field_code, is_deleted);

-- 4. data_table_def 表索引
-- 用于事实表查询

CREATE INDEX IF NOT EXISTS idx_data_table_code
ON data_table_def(table_code, is_deleted);

CREATE INDEX IF NOT EXISTS idx_data_table_source
ON data_table_def(source_id, is_deleted);

-- 5. data_field_def 表索引
-- 用于事实字段查询

CREATE INDEX IF NOT EXISTS idx_data_field_table
ON data_field_def(table_code, is_deleted);

CREATE INDEX IF NOT EXISTS idx_data_field_code
ON data_field_def(table_code, field_code, is_deleted);

-- 6. metric_script 表索引
-- 用于脚本查询

CREATE INDEX IF NOT EXISTS idx_script_metric
ON metric_script(metric_code, is_deleted);

-- 7. metric_calc_result 表索引
-- 用于指标结果查询

CREATE INDEX IF NOT EXISTS idx_calc_metric
ON metric_calc_result(metric_code, data_date);

CREATE INDEX IF NOT EXISTS idx_calc_date
ON metric_calc_result(data_date, metric_code);

-- ============================================
-- 验证索引创建
-- ============================================

-- 查看所有索引
SELECT
    TABLE_NAME,
    INDEX_NAME,
    COLUMN_NAME,
    SEQ_IN_INDEX
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'ads'
  AND TABLE_NAME IN (
    'metric_base_info',
    'dim_table_def',
    'dim_field_def',
    'data_table_def',
    'data_field_def',
    'metric_script',
    'metric_calc_result'
  )
ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;

-- ============================================
-- 性能分析建议
-- ============================================

-- 使用 EXPLAIN 分析查询性能
-- 示例：
-- EXPLAIN SELECT * FROM metric_base_info
-- WHERE is_deleted = 0 AND metric_type = 'BASE'
-- ORDER BY created_time DESC
-- LIMIT 10;

-- 定期更新统计信息（建议每周执行一次）
-- ANALYZE TABLE metric_base_info;
-- ANALYZE TABLE dim_table_def;
-- ANALYZE TABLE data_table_def;

-- ============================================
-- 清理脚本（仅在需要删除索引时使用）
-- ============================================

-- DROP INDEX IF EXISTS idx_metric_query ON metric_base_info;
-- DROP INDEX IF EXISTS idx_metric_code ON metric_base_info;
-- DROP INDEX IF EXISTS idx_metric_fact_table ON metric_base_info;
-- DROP INDEX IF EXISTS idx_metric_type ON metric_base_info;
-- DROP INDEX IF EXISTS idx_dim_table_code ON dim_table_def;
-- DROP INDEX IF EXISTS idx_dim_table_source ON dim_table_def;
-- DROP INDEX IF EXISTS idx_dim_field_table ON dim_field_def;
-- DROP INDEX IF EXISTS idx_dim_field_code ON dim_field_def;
-- DROP INDEX IF EXISTS idx_data_table_code ON data_table_def;
-- DROP INDEX IF EXISTS idx_data_table_source ON data_table_def;
-- DROP INDEX IF EXISTS idx_data_field_table ON data_field_def;
-- DROP INDEX IF EXISTS idx_data_field_code ON data_field_def;
-- DROP INDEX IF EXISTS idx_script_metric ON metric_script;
-- DROP INDEX IF EXISTS idx_calc_metric ON metric_calc_result;
-- DROP INDEX IF EXISTS idx_calc_date ON metric_calc_result;
