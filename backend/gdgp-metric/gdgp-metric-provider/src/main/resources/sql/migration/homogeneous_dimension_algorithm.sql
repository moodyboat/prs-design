-- 识别同质维度的SQL算法
-- 用于自动识别1:1关系的字段对

-- 方案1：实时查询（推荐）
-- 查询 dim_region 表中所有同质的字段对
SELECT
  df1.field_code as field1_code,
  df1.column_name as field1_column,
  df1.field_comment as field1_comment,
  df1.enum_count as enum_count1,
  df2.field_code as field2_code,
  df2.column_name as field2_column,
  df2.field_comment as field2_comment,
  df2.enum_count as enum_count2,
  pair_stats.pair_count,
  pair_stats.pair_count as related_count
FROM dim_field_def df1
CROSS JOIN dim_field_def df2
INNER JOIN LATERAL (
  SELECT
    COUNT(*) as pair_count,
    COUNT(DISTINCT df1.column_name) as count1,
    COUNT(DISTINCT df2.column_name) as count2
  FROM dim_region dr
  WHERE dr.l3_code IS NOT NULL AND dr.l3_name IS NOT NULL
) pair_stats ON 1=1
WHERE df1.table_code = 'dim_region'
  AND df2.table_code = 'dim_region'
  AND df1.field_code < df2.field_code  -- 避免重复
  AND df1.enum_count IS NOT NULL
  AND df2.enum_count IS NOT NULL
  AND df1.enum_count = pair_stats.count1
  AND df2.enum_count = pair_stats.count2
  AND df1.enum_count = pair_stats.pair_count
  AND df2.enum_count = pair_stats.pair_count
  AND df1.enum_count > 1  -- 过滤掉主键等唯一值
  AND df2.enum_count > 1;

-- 方案2：创建存储过程（如果需要频繁使用）
DELIMITER $$

CREATE PROCEDURE identify_homogeneous_dimensions(IN p_table_code VARCHAR(100))
BEGIN
  -- 自动识别并更新同质维度配置
  -- ...

END$$

DELIMITER ;

-- 方案3：创建触发器（自动维护）
-- 当同步元数据后自动识别
DELIMITER $$

CREATE TRIGGER after_sync_metadata
AFTER UPDATE ON dim_field_def
FOR EACH ROW
-- 识别逻辑
BEGIN
  -- ...
END$$

DELIMITER ;
