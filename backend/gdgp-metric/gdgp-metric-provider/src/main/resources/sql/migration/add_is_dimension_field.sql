-- 维度字段定义表增加"是否为维度"字段
-- 用于区分普通字段和维度字段，实现关联维度的完整支持

ALTER TABLE `dim_field_def`
ADD COLUMN `is_dimension` TINYINT(1) DEFAULT 0 COMMENT '是否为维度：1=是维度，0=普通字段' AFTER `is_primary_key`;

-- 更新现有数据：将已有字段默认标记为维度
-- 这样可以保持向后兼容
UPDATE `dim_field_def`
SET `is_dimension` = 1
WHERE `field_code` IN (
  'data_date', 'biz_date', 'trans_date', 'balance_date',  -- 时间维度
  'customer_no', 'customer_id', 'customer_name',             -- 客户维度
  'org_id', 'org_name', 'org_code',                          -- 机构维度
  'product_id', 'product_code', 'product_type',              -- 产品维度
  'region_id', 'region_name', 'region_code'                  -- 地区维度
);

-- 创建索引提升查询性能
CREATE INDEX `idx_table_dimension` ON `dim_field_def`(`table_code`, `is_dimension`, `is_deleted`);
