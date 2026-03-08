-- 检查 dim_region 表的三级名称数据
SELECT
  l3_code,
  l3_name,
  l2_name,
  l1_name,
  CONCAT(l1_name, '-', SUBSTRING_INDEX(l2_name, '-', -1), '-', SUBSTRING_INDEX(l3_name, '-', -1)) as expected_format
FROM dim_region
WHERE l3_code IS NOT NULL
ORDER BY l3_code
LIMIT 10;
