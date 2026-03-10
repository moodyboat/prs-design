# 数据库设计说明 (Database Design Overview)

## 📊 数据库概述

**数据库名称**: `ads` (Analytical Data System)
**字符集**: `utf8mb4`
**排序规则**: `utf8mb4_general_ci`
**引擎**: InnoDB

## 🏗️ 系统架构

这是一个**配置驱动的SQL生成引擎**，核心特点是：
- 通过配置表定义元数据
- 运行时动态生成SQL
- 支持多维度指标计算

## 📦 表分类

### 1. 元数据配置表 (Metadata Configuration)

定义数据源、表结构、字段映射等基础配置。

| 表名 | 用途 | 关键字段 |
|------|------|---------|
| `data_source_config` | 数据源配置 | db_type, jdbc_url, username |
| `data_table_def` | 事实表定义 | table_code, table_name, data_source_id |
| `data_field_def` | 事实表字段定义 | field_code, column_name, data_type |
| `dim_table_def` | 维度表定义 | table_code, table_name, data_source_id |
| `dim_field_def` | 维度表字段定义 | field_code, column_name, field_usage_type |
| `dimension_relation` | 维度关联关系 | from_table, to_table, join_type |

### 2. 指标定义表 (Metric Definition)

存储指标的元数据和计算公式。

| 表名 | 用途 | 关键字段 |
|------|------|---------|
| `metric_base_info` | 指标基础信息 | metric_code, metric_type, metric_level |
| `metric_dimension` | 指标维度绑定 | metric_code, dim_field_code |
| `metric_component` | 指标组成（复合指标） | parent_metric_code, child_metric_code |
| `metric_script` | 指标SQL脚本 | script_type, script_content |

### 3. 计算结果表 (Calculation Results)

存储指标计算的结果数据。

| 表名 | 用途 | 关键字段 |
|------|------|---------|
| `metric_calc_result` | 指标计算结果 | metric_code, etl_date, metric_value |

### 4. 系统配置表 (System Configuration)

系统运行时配置和字典数据。

| 表名 | 用途 | 关键字段 |
|------|------|---------|
| `data_type_config` | 数据类型配置 | data_type, display_name |
| `aggregation_function_config` | 聚合函数配置 | function_type, display_name |
| `field_usage_config` | 字段用途配置 | usage_type, display_name |
| `style_config_group` | 样式配置组 | group_name, config_type |
| `style_config_item` | 样式配置项 | group_id, item_key |
| `style_config_value` | 样式配置值 | item_id, config_value |

### 5. 审计与版本表 (Audit & Version)

记录数据变更历史和版本管理。

| 表名 | 用途 | 关键字段 |
|------|------|---------|
| `audit_log` | 操作审计日志 | table_name, record_id, operation_type |
| `metric_version` | 指标版本管理 | metric_code, version_no |
| `metric_script_exec_log` | 脚本执行日志 | script_id, exec_status |
| `architecture_lineage` | 架构血缘关系 | source_type, source_code, target_code |
| `architecture_data` | 架构数据快照 | snapshot_id, data_content |

## 🔄 核心设计原则

### 1. 配置驱动 (Configuration-Driven)

所有SQL生成逻辑基于配置表，不硬编码表结构和字段映射。

**示例**：
```sql
-- 从配置表读取字段映射
SELECT
    mfc.column_name AS field_column,
    dfc.column_name AS data_column
FROM metric_field_config mfc
JOIN data_field_def dfd ON mfc.field_code = dfd.field_code
```

### 2. 维度脊生成 (Dimension Spine)

维度脊不是物理表，而是运行时动态生成的SQL子查询。

**生成逻辑**：
```sql
-- 根据维度关联配置生成
SELECT DISTINCT
    d1.customer_no,
    d2.data_date
FROM dim_customer d1
CROSS JOIN dim_date d2
```

### 3. 分层计算架构 (Layered Calculation)

```
L0 (基础指标) → 直接从事实表聚合
L1 (复合指标) → 基于L0指标计算
L2+ (衍生指标) → 基于L1+指标计算
```

## 🗂️ 索引策略

### 高频查询字段

- `metric_base_info(metric_code, is_deleted)`
- `metric_calc_result(metric_code, etl_date)`
- `dimension_relation(from_table, to_table)`

### 业务查询索引

- `metric_base_info(metric_type, metric_level)`
- `data_table_def(data_source_id)`
- `dim_field_def(table_code, field_usage_type)`

## 📐 数据完整性

### 外键关系

由于使用配置驱动架构，大部分"外键"关系通过应用层维护，不在数据库层面创建物理外键约束。

**原因**：
1. 支持灵活的配置变更
2. 避免锁竞争
3. 提高批量导入性能

### 数据校验

- 使用触发器进行关键数据校验
- 应用层Service进行业务逻辑校验
- 定期运行数据质量检查脚本

## 🔍 查询性能优化

### 1. 维度脊优化

- 使用 `CROSS JOIN` 生成完整维度组合
- 在维度表关键字段上创建索引
- 预生成常用维度脊到临时表

### 2. 指标计算优化

- 使用 `metric_calc_result` 表缓存计算结果
- 批量计算时使用临时表
- 复杂查询使用执行计划分析

### 3. 分区策略

建议对以下表进行分区：
- `metric_calc_result`: 按 `etl_date` 范围分区
- `audit_log`: 按 `created_time` 范围分区

## 📚 扩展阅读

- [数据字典](./data-dictionary.md) - 详细的字段说明
- [ERD图](./ERD.md) - 实体关系图
- [迁移历史](./migration-history.md) - Schema变更记录

---

**最后更新**: 2026-03-10
**维护人**: 开发团队
