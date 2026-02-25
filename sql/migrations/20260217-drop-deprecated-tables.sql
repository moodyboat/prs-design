-- =====================================================
-- 删除已废弃的指标相关表
-- 执行时间: 2026-02-19
-- 说明: 系统已重构为使用 metric_base_info 统一表
--       这些备份表不再需要，直接删除
-- =====================================================

USE ads;

-- 显示要删除的表
SELECT '以下表将被删除:' AS message;
SELECT TABLE_NAME
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'ads'
AND TABLE_NAME LIKE '%backup_20260219%';

-- 删除备份表
DROP TABLE IF EXISTS metric_compound_info_backup_20260219;
DROP TABLE IF EXISTS metric_dimension_backup_20260219;
DROP TABLE IF EXISTS metric_component_backup_20260219;
DROP TABLE IF EXISTS metric_type_config_backup_20260219;

-- 验证删除结果
SELECT '删除完成，验证结果:' AS message;
SELECT COUNT(*) AS remaining_backup_tables
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'ads'
AND TABLE_NAME LIKE '%backup%';

-- 显示当前指标相关表
SELECT '当前指标相关表:' AS message;
SELECT TABLE_NAME
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'ads'
AND TABLE_NAME LIKE 'metric%'
ORDER BY TABLE_NAME;
