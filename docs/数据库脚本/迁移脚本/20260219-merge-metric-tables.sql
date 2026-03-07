-- =====================================================
-- 指标表深度合并方案 - SQL实施脚本
-- =====================================================
-- 版本: v1.0
-- 日期: 2026-02-19
-- 作者: Claude Code
-- =====================================================

-- =====================================================
-- 阶段1: 表结构扩展 (P0 - 第1天)
-- =====================================================

-- 1.1 备份当前数据库
-- mysqldump -u root -p900110 ads > backup_before_merge_20260219.sql

-- 1.2 添加新字段到 metric_base_info
ALTER TABLE `ads`.`metric_base_info`
ADD COLUMN `dimensions` TEXT COMMENT '维度配置（JSON数组）- 从metric_dimension合并' AFTER `time_range_config`,
ADD COLUMN `components` TEXT COMMENT '组件配置（JSON数组，复合指标专用）- 从metric_component合并' AFTER `dimensions`;

-- 1.3 更新 metric_type 字段支持复合指标
ALTER TABLE `ads`.`metric_base_info`
MODIFY COLUMN `metric_type` varchar(20) DEFAULT 'BASE' COMMENT '指标类型：BASE-基础，COMPOUND-复合，DERIVED-衍生';

-- 1.4 添加索引支持JSON字段查询（可选，根据实际查询需求）
-- ALTER TABLE `ads`.`metric_base_info`
-- ADD INDEX `idx_metric_type` (`metric_type`);

-- 1.5 废弃 metric_type_config 表（备份后删除）
RENAME TABLE `ads`.`metric_type_config` TO `ads`.`metric_type_config_backup_20260219`;

-- 验证阶段1
SELECT '阶段1完成：表结构已扩展' AS status;
SELECT COUNT(*) AS base_table_columns
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'ads'
  AND TABLE_NAME = 'metric_base_info'
  AND COLUMN_NAME IN ('dimensions', 'components');

-- =====================================================
-- 阶段2: 数据迁移 (P1 - 第2-3天)
-- =====================================================

-- 2.1 迁移 metric_compound_info 数据到 metric_base_info
-- 注意：需要在应用层或存储过程中处理数据转换
INSERT INTO `ads`.`metric_base_info` (
    `metric_code`,
    `metric_name`,
    `metric_level`,
    `metric_type`,
    `formula_expression`,
    `metric_comment`,
    `is_active`,
    `created_by`,
    `created_time`,
    `updated_by`,
    `updated_time`,
    `is_deleted`
)
SELECT
    `metric_code`,
    `metric_name`,
    1 AS `metric_level`,  -- L1层级
    `metric_type`,
    `formula` AS `formula_expression`,
    `metric_comment`,
    `is_active`,
    `created_by`,
    `created_time`,
    `updated_by`,
    `updated_time`,
    `is_deleted`
FROM `ads`.`metric_compound_info`
WHERE `is_deleted` = 0;

-- 2.2 验证数据迁移
SELECT '复合指标迁移验证' AS step;
SELECT
    '源表(metric_compound_info)' AS source,
    COUNT(*) AS count
FROM `ads`.`metric_compound_info`
WHERE `is_deleted` = 0
UNION ALL
SELECT
    '目标表(metric_base_info)' AS target,
    COUNT(*) AS count
FROM `ads`.`metric_base_info`
WHERE `metric_type` IN ('COMPOUND', 'DERIVED')
  AND `is_deleted` = 0;

-- 2.3 备份 metric_compound_info 表
RENAME TABLE `ads`.`metric_compound_info` TO `ads`.`metric_compound_info_backup_20260219`;

-- 2.4 备份 metric_dimension 表（当前无数据）
RENAME TABLE `ads`.`metric_dimension` TO `ads`.`metric_dimension_backup_20260219`;

-- 2.5 备份 metric_component 表（当前无数据）
RENAME TABLE `ads`.`metric_component` TO `ads`.`metric_component_backup_20260219`;

-- 验证阶段2
SELECT '阶段2完成：数据迁移完成' AS status;
SELECT
    COUNT(*) AS total_metrics,
    SUM(CASE WHEN `metric_type` = 'BASE' THEN 1 ELSE 0 END) AS base_metrics,
    SUM(CASE WHEN `metric_type` IN ('COMPOUND', 'DERIVED') THEN 1 ELSE 0 END) AS compound_metrics
FROM `ads`.`metric_base_info`
WHERE `is_deleted` = 0;

-- =====================================================
-- 阶段3: 数据示例（JSON格式参考）
-- =====================================================

-- 3.1 示例：更新指标的 dimensions 字段（如有现成数据）
-- UPDATE `ads`.`metric_base_info`
-- SET `dimensions` = '[
--   {
--     "dimension_type": "time",
--     "dim_table_code": "dim_date",
--     "dim_field_code": "date_id",
--     "priority": 1,
--     "dim_source": "MANUAL"
--   },
--   {
--     "dimension_type": "geo",
--     "dim_table_code": "dim_organization",
--     "dim_field_code": "org_id",
--     "priority": 2
--   }
-- ]'
-- WHERE `metric_code` = 'loan_balance';

-- 3.2 示例：更新复合指标的 components 字段
-- UPDATE `ads`.`metric_base_info`
-- SET `components` = '[
--   {
--     "base_metric_code": "loan_balance",
--     "component_type": "base",
--     "time_shift_type": "CURRENT_MONTH",
--     "time_shift_value": 0,
--     "currency_conversion": false,
--     "component_alias": "A"
--   },
--   {
--     "base_metric_code": "deposit_balance",
--     "component_type": "base",
--     "time_shift_type": "LAST_MONTH",
--     "time_shift_value": 1,
--     "currency_conversion": true,
--     "target_currency": "USD",
--     "exchange_rate_date_type": "LAST_MONTH_END",
--     "component_alias": "B"
--   }
-- ]'
-- WHERE `metric_code` = 'loan_to_deposit_ratio';

-- =====================================================
-- 阶段4: 性能优化（可选）
-- =====================================================

-- 4.1 为JSON字段创建虚拟列索引（如果需要频繁查询JSON内容）
-- 示例：为metric_type创建虚拟列
-- ALTER TABLE `ads`.`metric_base_info`
-- ADD COLUMN `metric_type_virtual` VARCHAR(20)
-- GENERATED ALWAYS AS (JSON_UNQUOTE(JSON_EXTRACT(`aggregation_params`, '$.type'))) STORED;

-- ALTER TABLE `ads`.`metric_base_info`
-- ADD INDEX `idx_metric_type_virtual` (`metric_type_virtual`);

-- 4.2 更新统计信息
ANALYZE TABLE `ads`.`metric_base_info`;

-- =====================================================
-- 阶段5: 清理脚本（6个月后执行）
-- =====================================================

-- 5.1 删除备份表（6个月后，确认无问题后执行）
-- DROP TABLE IF EXISTS `ads`.`metric_type_config_backup_20260219`;
-- DROP TABLE IF EXISTS `ads`.`metric_compound_info_backup_20260219`;
-- DROP TABLE IF EXISTS `ads`.`metric_dimension_backup_20260219`;
-- DROP TABLE IF EXISTS `ads`.`metric_component_backup_20260219`;

-- =====================================================
-- 回滚脚本（紧急情况使用）
-- =====================================================

-- 回滚阶段1：恢复表结构
/*
ALTER TABLE `ads`.`metric_base_info`
DROP COLUMN `dimensions`,
DROP COLUMN `components`;
*/

-- 回滚阶段2：恢复数据
/*
-- 1. 恢复metric_compound_info表
RENAME TABLE `ads`.`metric_compound_info_backup_20260219` TO `ads`.`metric_compound_info`;

-- 2. 删除metric_base_info中迁移的复合指标
DELETE FROM `ads`.`metric_base_info`
WHERE `metric_type` IN ('COMPOUND', 'DERIVED')
  AND `id` > (SELECT MAX(`id`) FROM (SELECT `id` FROM `ads`.`metric_base_info` WHERE `metric_type` = 'BASE') AS tmp);

-- 3. 恢复其他备份表
RENAME TABLE `ads`.`metric_dimension_backup_20260219` TO `ads`.`metric_dimension`;
RENAME TABLE `ads`.`metric_component_backup_20260219` TO `ads`.`metric_component`;
RENAME TABLE `ads`.`metric_type_config_backup_20260219` TO `ads`.`metric_type_config`;
*/

-- =====================================================
-- 验证查询（执行后检查）
-- =====================================================

-- 检查1：表结构是否正确
SELECT
    TABLE_NAME,
    COLUMN_NAME,
    COLUMN_TYPE,
    COLUMN_COMMENT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'ads'
  AND TABLE_NAME = 'metric_base_info'
  AND COLUMN_NAME IN ('dimensions', 'components', 'metric_type')
ORDER BY ORDINAL_POSITION;

-- 检查2：数据是否完整
SELECT
    '指标总数' AS metric_type,
    COUNT(*) AS count
FROM `ads`.`metric_base_info` WHERE `is_deleted` = 0
UNION ALL
SELECT
    CONCAT('L', `metric_level`, '层级指标') AS metric_type,
    COUNT(*) AS count
FROM `ads`.`metric_base_info`
WHERE `is_deleted` = 0
GROUP BY `metric_level`
UNION ALL
SELECT
    `metric_type` AS metric_type,
    COUNT(*) AS count
FROM `ads`.`metric_base_info`
WHERE `is_deleted` = 0
GROUP BY `metric_type`;

-- 检查3：备份表是否创建
SELECT
    TABLE_NAME,
    TABLE_ROWS,
    CREATE_TIME
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'ads'
  AND TABLE_NAME LIKE '%_backup_20260219'
ORDER BY TABLE_NAME;

-- 检查4：JSON字段使用情况
SELECT
    COUNT(*) AS total_metrics,
    SUM(CASE WHEN `dimensions` IS NOT NULL THEN 1 ELSE 0 END) AS has_dimensions,
    SUM(CASE WHEN `components` IS NOT NULL THEN 1 ELSE 0 END) AS has_components,
    SUM(CASE WHEN `formula_expression` IS NOT NULL THEN 1 ELSE 0 END) AS has_formula
FROM `ads`.`metric_base_info`
WHERE `is_deleted` = 0;

-- =====================================================
-- 最终确认
-- =====================================================

SELECT '✅ 合并完成！' AS status,
       '7张表 → 3张表' AS optimization,
       '请执行应用层代码更新' AS next_step;
