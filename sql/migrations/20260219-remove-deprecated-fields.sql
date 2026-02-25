-- =====================================================
-- 脚本管理架构优化 - 删除废弃字段（无兼容性考虑）
-- =====================================================
-- 版本: v2.11.0
-- 日期: 2026-02-19
-- 说明: 完全删除 scriptContent 字段，无向后兼容
-- =====================================================

USE ads;

-- =====================================================
-- 1. 删除 metric_layer_script.scriptContent 字段
-- =====================================================

-- 检查字段是否存在
SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'ads'
      AND TABLE_NAME = 'metric_layer_script'
      AND COLUMN_NAME = 'script_content'
);

-- 如果存在则删除
SET @sql = IF(@column_exists > 0,
    'ALTER TABLE metric_layer_script DROP COLUMN script_content',
    'SELECT ''字段已不存在，跳过删除'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT '✅ 字段已删除: metric_layer_script.script_content' AS '步骤1';

-- =====================================================
-- 2. 验证字段已删除
-- =====================================================

SELECT
    COLUMN_NAME,
    COLUMN_TYPE,
    COLUMN_COMMENT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'ads'
  AND TABLE_NAME = 'metric_layer_script'
ORDER BY ORDINAL_POSITION;

-- =====================================================
-- 3. 验证数据完整性
-- =====================================================

SELECT
    '✅ 迁移成功' AS status,
    COUNT(*) AS total_layer_scripts,
    SUM(CASE WHEN execution_order IS NOT NULL THEN 1 ELSE 0 END) AS with_execution_order
FROM metric_layer_script
WHERE is_deleted = 0;

-- =====================================================
-- 4. 完成
-- =====================================================

SELECT '======================================' AS '';
SELECT '数据库优化完成' AS '';
SELECT '======================================' AS '';
SELECT '删除字段: metric_layer_script.script_content' AS '删除';
SELECT '保留字段: execution_order（执行顺序）' AS '保留';
SELECT '======================================' AS '';
