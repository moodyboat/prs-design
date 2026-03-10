-- =====================================================
-- PRS Design 知识库建表语句
-- Database: ads (Analytical Data System)
-- Version: 2.0.0
-- Created: 2026-03-10
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `ads`
CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;

USE `ads`;

SET FOREIGN_KEY_CHECKS = 0;

-- 1. 数据源配置表
DROP TABLE IF EXISTS `data_source_config`;
CREATE TABLE `data_source_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `source_name` VARCHAR(100) NOT NULL COMMENT '数据源名称',
    `db_type` VARCHAR(50) NOT NULL COMMENT '数据库类型',
    `jdbc_url` VARCHAR(500) NOT NULL COMMENT 'JDBC连接URL',
    `username` VARCHAR(100) NOT NULL COMMENT '用户名',
    `password` VARCHAR(200) NOT NULL COMMENT '密码',
    `host` VARCHAR(100) DEFAULT NULL COMMENT '主机地址',
    `port` INT DEFAULT NULL COMMENT '端口号',
    `database_name` VARCHAR(100) DEFAULT NULL COMMENT '数据库名',
    `is_active` TINYINT DEFAULT 1 COMMENT '是否激活',
    `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_source_name` (`source_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据源配置表';

-- 2. 数据类型配置表
DROP TABLE IF EXISTS `data_type_config`;
CREATE TABLE `data_type_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `data_type` VARCHAR(50) NOT NULL COMMENT '数据类型',
    `display_name` VARCHAR(100) NOT NULL COMMENT '显示名称',
    `db_mapping` VARCHAR(200) DEFAULT NULL COMMENT '数据库映射',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_data_type` (`data_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据类型配置表';

-- 3. 字段用途配置表
DROP TABLE IF EXISTS `field_usage_config`;
CREATE TABLE `field_usage_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `usage_type` VARCHAR(20) NOT NULL COMMENT '用途类型',
    `display_name` VARCHAR(100) NOT NULL COMMENT '显示名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_usage_type` (`usage_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字段用途配置表';

-- 4. 聚合函数配置表
DROP TABLE IF EXISTS `aggregation_function_config`;
CREATE TABLE `aggregation_function_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `function_type` VARCHAR(50) NOT NULL COMMENT '函数类型',
    `display_name` VARCHAR(100) NOT NULL COMMENT '显示名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
    `template` VARCHAR(200) DEFAULT NULL COMMENT 'SQL模板',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_function_type` (`function_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聚合函数配置表';

-- 5. 维度表定义表
DROP TABLE IF EXISTS `dim_table_def`;
CREATE TABLE `dim_table_def` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `table_code` VARCHAR(100) NOT NULL COMMENT '表编码',
    `table_name` VARCHAR(100) NOT NULL COMMENT '表名称',
    `data_source_id` BIGINT NOT NULL COMMENT '数据源ID',
    `row_count` BIGINT DEFAULT 0 COMMENT '行数统计',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '表描述',
    `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_table_code` (`table_code`),
    KEY `idx_data_source_id` (`data_source_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度表定义表';

-- 6. 维度字段定义表
DROP TABLE IF EXISTS `dim_field_def`;
CREATE TABLE `dim_field_def` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `table_code` VARCHAR(100) NOT NULL COMMENT '表编码',
    `field_code` VARCHAR(100) NOT NULL COMMENT '字段编码',
    `column_name` VARCHAR(100) NOT NULL COMMENT '列名',
    `data_type` VARCHAR(50) DEFAULT NULL COMMENT '数据类型',
    `field_usage_type` VARCHAR(20) DEFAULT NULL COMMENT '字段用途',
    `dimension_name` VARCHAR(100) DEFAULT NULL COMMENT '维度名称',
    `enum_count` INT DEFAULT 0 COMMENT '枚举值数量',
    `is_primary_key` TINYINT DEFAULT 0 COMMENT '是否主键',
    `comment` VARCHAR(500) DEFAULT NULL COMMENT '字段注释',
    `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_table_field` (`table_code`, `field_code`),
    KEY `idx_field_usage` (`field_usage_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度字段定义表';

-- 7. 维度关联关系表
DROP TABLE IF EXISTS `dimension_relation`;
CREATE TABLE `dimension_relation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `relation_name` VARCHAR(100) DEFAULT NULL COMMENT '关系名称',
    `from_table` VARCHAR(100) NOT NULL COMMENT '左表',
    `to_table` VARCHAR(100) NOT NULL COMMENT '右表',
    `join_type` VARCHAR(20) NOT NULL COMMENT '连接类型',
    `join_order` INT DEFAULT 1 COMMENT '连接顺序',
    `join_condition` TEXT DEFAULT NULL COMMENT '连接条件',
    `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_from_table` (`from_table`),
    KEY `idx_to_table` (`to_table`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度关联关系表';

-- 8. 事实表定义表
DROP TABLE IF EXISTS `data_table_def`;
CREATE TABLE `data_table_def` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `table_code` VARCHAR(100) NOT NULL COMMENT '表编码',
    `table_name` VARCHAR(100) NOT NULL COMMENT '表名称',
    `data_source_id` BIGINT NOT NULL COMMENT '数据源ID',
    `table_type` VARCHAR(50) DEFAULT NULL COMMENT '表类型',
    `row_count` BIGINT DEFAULT 0 COMMENT '行数统计',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '表描述',
    `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_table_code` (`table_code`),
    KEY `idx_data_source_id` (`data_source_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='事实表定义表';

-- 9. 事实字段定义表
DROP TABLE IF EXISTS `data_field_def`;
CREATE TABLE `data_field_def` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `table_code` VARCHAR(100) NOT NULL COMMENT '表编码',
    `field_code` VARCHAR(100) NOT NULL COMMENT '字段编码',
    `column_name` VARCHAR(100) NOT NULL COMMENT '列名',
    `data_type` VARCHAR(50) DEFAULT NULL COMMENT '数据类型',
    `field_length` INT DEFAULT NULL COMMENT '字段长度',
    `is_primary_key` TINYINT DEFAULT 0 COMMENT '是否主键',
    `is_required` TINYINT DEFAULT 0 COMMENT '是否必填',
    `default_value` VARCHAR(200) DEFAULT NULL COMMENT '默认值',
    `comment` VARCHAR(500) DEFAULT NULL COMMENT '字段注释',
    `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_table_field` (`table_code`, `field_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='事实字段定义表';

-- 10. 指标基础信息表
DROP TABLE IF EXISTS `metric_base_info`;
CREATE TABLE `metric_base_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `metric_code` VARCHAR(100) NOT NULL COMMENT '指标编码',
    `metric_name` VARCHAR(200) NOT NULL COMMENT '指标名称',
    `metric_level` INT DEFAULT 0 COMMENT '指标层级',
    `metric_type` VARCHAR(20) NOT NULL COMMENT '指标类型',
    `fact_table_code` VARCHAR(100) DEFAULT NULL COMMENT '事实表编码',
    `aggregation_type` VARCHAR(50) DEFAULT NULL COMMENT '聚合类型',
    `aggregation_params` TEXT DEFAULT NULL COMMENT '聚合参数',
    `time_range_config` TEXT DEFAULT NULL COMMENT '时间范围配置',
    `formula_expression` TEXT DEFAULT NULL COMMENT '计算公式',
    `dimensions` TEXT DEFAULT NULL COMMENT '维度配置',
    `components` TEXT DEFAULT NULL COMMENT '组件配置',
    `metric_unit` VARCHAR(50) DEFAULT NULL COMMENT '指标单位',
    `data_date_type` VARCHAR(50) DEFAULT NULL COMMENT '数据日期类型',
    `description` TEXT DEFAULT NULL COMMENT '指标描述',
    `metric_field_code` VARCHAR(100) DEFAULT NULL COMMENT '度量字段编码',
    `metric_comment` TEXT DEFAULT NULL COMMENT '指标注释',
    `is_active` INT DEFAULT 1 COMMENT '是否激活',
    `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_metric_code` (`metric_code`),
    KEY `idx_metric_type` (`metric_type`),
    KEY `idx_metric_level` (`metric_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标基础信息表';

-- 11. 指标维度绑定表
DROP TABLE IF EXISTS `metric_dimension`;
CREATE TABLE `metric_dimension` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `metric_code` VARCHAR(100) NOT NULL COMMENT '指标编码',
    `dim_field_code` VARCHAR(100) NOT NULL COMMENT '维度字段编码',
    `priority` INT DEFAULT 1 COMMENT '优先级',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_metric_dimension` (`metric_code`, `dim_field_code`),
    KEY `idx_metric_code` (`metric_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标维度绑定表';

-- 12. 指标组成关系表
DROP TABLE IF EXISTS `metric_component`;
CREATE TABLE `metric_component` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `parent_metric_code` VARCHAR(100) NOT NULL COMMENT '父指标编码',
    `child_metric_code` VARCHAR(100) NOT NULL COMMENT '子指标编码',
    `component_order` INT DEFAULT 1 COMMENT '组件顺序',
    `operator` VARCHAR(10) DEFAULT NULL COMMENT '运算符',
    `coefficient` DECIMAL(10,4) DEFAULT 1.0 COMMENT '系数',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_parent` (`parent_metric_code`),
    KEY `idx_child` (`child_metric_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标组成关系表';

-- 13. 指标计算结果表
DROP TABLE IF EXISTS `metric_calc_result`;
CREATE TABLE `metric_calc_result` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `metric_code` VARCHAR(100) NOT NULL COMMENT '指标编码',
    `metric_name` VARCHAR(200) DEFAULT NULL COMMENT '指标名称',
    `dimension_values` TEXT DEFAULT NULL COMMENT '维度值',
    `metric_value` DECIMAL(20,4) DEFAULT NULL COMMENT '指标值',
    `etl_date` DATE DEFAULT NULL COMMENT 'ETL日期',
    `calc_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '计算时间',
    `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_metric_etl` (`metric_code`, `etl_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标计算结果表';

SET FOREIGN_KEY_CHECKS = 1;
