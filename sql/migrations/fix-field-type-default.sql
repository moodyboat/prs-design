-- ==========================================
-- 数据库表结构快速修复脚本
-- 目标: 为field_type字段设置默认值
-- 日期: 2026-03-06
-- ==========================================

-- 使用说明:
-- 1. 连接到MySQL数据库
-- 2. 选择ads数据库
-- 3. 执行以下SQL语句
-- ==========================================

USE ads;

-- 修复1: dim_field_def表的field_type字段
-- 设置默认值为'ATTRIBUTE'（表示这是一个属性字段）
ALTER TABLE dim_field_def
MODIFY COLUMN field_type VARCHAR(20) DEFAULT 'ATTRIBUTE';

-- 修复2: data_field_def表的field_type字段
-- 设置默认值为'COMMON'（表示这是一个普通字段）
ALTER TABLE data_field_def
MODIFY COLUMN field_type VARCHAR(20) DEFAULT 'COMMON';

-- 验证修复结果
SELECT
    TABLE_NAME,
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'ads'
  AND TABLE_NAME IN ('dim_field_def', 'data_field_def')
  AND COLUMN_NAME = 'field_type';

-- 预期结果:
-- dim_field_def  | field_type | varchar(20) | YES  | ATTRIBUTE | (NULL)
-- data_field_def | field_type | varchar(20) | YES  | COMMON    | (NULL)
