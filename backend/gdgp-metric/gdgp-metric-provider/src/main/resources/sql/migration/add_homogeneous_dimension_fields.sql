-- 维度字段定义表增加同质维度和枚举统计相关字段
-- 用于支持同质维度识别和枚举数量统计

ALTER TABLE `dim_field_def`
ADD COLUMN `technical_field_code` VARCHAR(100) DEFAULT NULL COMMENT '技术维度字段编码（用于JOIN关联）' AFTER `is_dimension`,
ADD COLUMN `display_field_code` VARCHAR(100) DEFAULT NULL COMMENT '业务展示维度编码（用于UI显示）' AFTER `technical_field_code`,
ADD COLUMN `related_group_key` VARCHAR(100) DEFAULT NULL COMMENT '关联组标识（同质维度使用相同的key）' AFTER `display_field_code`;

-- 添加索引以提升查询性能
ALTER TABLE `dim_field_def`
ADD INDEX `idx_related_group_key` (`related_group_key`);
