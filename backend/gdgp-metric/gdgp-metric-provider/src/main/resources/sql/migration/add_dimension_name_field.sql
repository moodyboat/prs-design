-- 维度字段定义表增加维度名称字段
-- 用于配置维度在UI中显示的名称

ALTER TABLE `dim_field_def`
ADD COLUMN `dimension_name` VARCHAR(100) DEFAULT NULL COMMENT '维度名称（用于UI显示）' AFTER `field_comment`;

-- 更新现有数据：将列中文名复制到维度名称
UPDATE `dim_field_def`
SET `dimension_name` = `field_comment`
WHERE `field_comment` IS NOT NULL AND `field_comment` != '';
