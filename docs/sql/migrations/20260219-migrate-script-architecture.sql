-- =====================================================
-- 脚本管理架构优化 - 数据库迁移脚本
-- =====================================================
-- 版本: v2.11.0
-- 日期: 2026-02-19
-- 说明: 实施单数据源架构，删除冗余的 script_content 字段
-- =====================================================

USE ads;

-- =====================================================
-- 1. 备份现有数据
-- =====================================================

CREATE TABLE IF NOT EXISTS metric_layer_script_backup_20260219 AS
SELECT * FROM metric_layer_script;

SELECT '✅ 备份完成: metric_layer_script_backup_20260219' AS '步骤1';

-- =====================================================
-- 2. 添加新字段 execution_order
-- =====================================================

-- 检查字段是否已存在
SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'ads'
      AND TABLE_NAME = 'metric_layer_script'
      AND COLUMN_NAME = 'execution_order'
);

SET @sql = IF(@column_exists = 0,
    'ALTER TABLE metric_layer_script ADD COLUMN execution_order TEXT COMMENT ''执行顺序（JSON数组）''',
    'SELECT ''字段已存在，跳过'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT '✅ 新字段添加完成: execution_order' AS '步骤2';

-- =====================================================
-- 3. 初始化 execution_order 数据（与 metric_codes 相同）
-- =====================================================

UPDATE metric_layer_script
SET execution_order = metric_codes
WHERE execution_order IS NULL;

SELECT CONCAT('✅ 初始化完成: ', ROW_COUNT(), ' 条记录') AS '步骤3';

-- =====================================================
-- 4. 验证数据一致性
-- =====================================================

-- 检查是否有孤立的 metric_script（未关联到层级）
SELECT
    COUNT(*) AS orphan_scripts,
    '⚠️ 发现孤立脚本（未关联到层级）' AS warning
FROM metric_script s
WHERE s.is_deleted = 0
  AND s.layer_script_id IS NULL
  AND s.script_type = 'AUTO';

-- 检查是否有层级脚本没有对应的 metric_script
SELECT
    l.layer_code,
    l.layer_level,
    l.metric_count,
    COUNT(s.id) AS actual_script_count,
    CASE
        WHEN l.metric_count != COUNT(s.id)
        THEN '⚠️ 数量不匹配'
        ELSE '✅ 正常'
    END AS status
FROM metric_layer_script l
LEFT JOIN metric_script s ON s.layer_script_id = l.id AND s.is_deleted = 0
WHERE l.is_deleted = 0
GROUP BY l.id, l.layer_code, l.layer_level, l.metric_count;

-- =====================================================
-- 5. 标记废弃字段（但不删除，保持向后兼容）
-- =====================================================

-- 注意：我们暂时不删除 script_content 字段，而是保留它用于向后兼容
-- 在下一个大版本（v3.0）中再删除

ALTER TABLE metric_layer_script
MODIFY COLUMN script_content LONGTEXT COMMENT '脚本内容（已废弃v2.11.0，请使用 GET /layer-script/content/{layerCode} 动态聚合）';

SELECT '✅ 字段标记为废弃: script_content' AS '步骤5';

-- =====================================================
-- 6. 添加索引（优化查询性能）
-- =====================================================

-- 为 metric_script 添加索引
SET @index_exists = (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = 'ads'
      AND TABLE_NAME = 'metric_script'
      AND INDEX_NAME = 'idx_metric_script_layer_id'
);

SET @sql = IF(@index_exists = 0,
    'CREATE INDEX idx_metric_script_layer_id ON metric_script(layer_script_id)',
    'SELECT ''索引已存在，跳过'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 为 batch_code 添加索引
SET @index_exists = (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = 'ads'
      AND TABLE_NAME = 'metric_script'
      AND INDEX_NAME = 'idx_metric_script_batch_code'
);

SET @sql = IF(@index_exists = 0,
    'CREATE INDEX idx_metric_script_batch_code ON metric_script(batch_code)',
    'SELECT ''索引已存在，跳过'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT '✅ 索引添加完成' AS '步骤6';

-- =====================================================
-- 7. 生成迁移报告
-- =====================================================

SELECT '======================================' AS '';
SELECT '数据库迁移完成报告' AS '';
SELECT '======================================' AS '';
SELECT CONCAT('备份表: metric_layer_script_backup_20260219') AS '备份';
SELECT CONCAT('新增字段: execution_order') AS '新字段';
SELECT '废弃字段: script_content（保留但标记为废弃）' AS '废弃';
SELECT '建议: 在 v3.0 版本中删除 script_content 字段' AS '后续';
SELECT '======================================' AS '';

-- =====================================================
-- 8. 验证迁移成功
-- =====================================================

SELECT
    '✅ 迁移成功' AS status,
    COUNT(*) AS total_layer_scripts,
    SUM(CASE WHEN execution_order IS NOT NULL THEN 1 ELSE 0 END) AS with_execution_order,
    SUM(CASE WHEN script_content IS NOT NULL THEN 1 ELSE 0 END) AS with_script_content
FROM metric_layer_script
WHERE is_deleted = 0;
