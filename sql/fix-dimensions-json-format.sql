-- ============================================================
-- 维度配置JSON格式标准化修复脚本
-- ============================================================
-- 功能：
-- 1. 检查非标准格式的dimensions数据
-- 2. 将字符串数组格式转换为标准对象数组格式
-- ============================================================

-- 标准JSON格式定义：
-- [{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"customized","priority":1,"dim_source":"MANUAL"}]

-- 步骤1：检查非标准格式的数据
SELECT 
    id,
    metric_code,
    metric_name,
    dimensions,
    CASE 
        WHEN dimensions IS NULL OR dimensions = '' THEN 'EMPTY'
        WHEN dimensions LIKE '[%' AND dimensions NOT LIKE '%{%}' THEN 'STRING_ARRAY'
        WHEN dimensions LIKE '%{%' THEN 'OBJECT_ARRAY'
        ELSE 'UNKNOWN'
    END AS format_type
FROM metric_base_info
WHERE is_deleted = 0
  AND dimensions IS NOT NULL 
  AND dimensions != ''
ORDER BY format_type, metric_code;

-- 步骤2：修复字符串数组格式的数据（将 ["data_date","customer_id"] 转换为标准格式）
-- 注意：需要根据字段推断dim_table_code

UPDATE metric_base_info 
SET dimensions = JSON_ARRAY(
    JSON_OBJECT(
        'dim_field_code', TRIM(BOTH '"' FROM UNQUOTE(JSON_EXTRACT(item, '$'))),
        'dim_table_code', CONCAT('dim_', 
            CASE 
                WHEN TRIM(BOTH '"' FROM UNQUOTE(JSON_EXTRACT(item, '$'))) LIKE '%date%' THEN 'date'
                WHEN TRIM(BOTH '"' FROM UNQUOTE(JSON_EXTRACT(item, '$'))) LIKE '%customer%' THEN 'customer'
                WHEN TRIM(BOTH '"' FROM UNQUOTE(JSON_EXTRACT(item, '$'))) LIKE '%org%' THEN 'organization'
                WHEN TRIM(BOTH '"' FROM UNQUOTE(JSON_EXTRACT(item, '$'))) LIKE '%product%' THEN 'product'
                ELSE 'unknown'
            END
        ),
        'dimension_type', 'customized',
        'priority', 1,
        'dim_source', 'MANUAL'
    )
)
WHERE is_deleted = 0
  AND dimensions LIKE '[%'
  AND dimensions NOT LIKE '%{%'
  AND dimensions REGEXP '^\\["[^"]+"\\]$';

-- 步骤3：验证修复结果
SELECT 
    id,
    metric_code,
    dimensions,
    JSON_LENGTH(dimensions) AS dimension_count
FROM metric_base_info
WHERE is_deleted = 0
  AND dimensions IS NOT NULL 
  AND dimensions != ''
ORDER BY metric_code
LIMIT 10;

