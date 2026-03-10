# 数据字典 (Data Dictionary)

完整的数据库字段定义和说明。

## 📋 使用说明

- 表名按字母顺序排列
- 字段类型基于MySQL 8.0+
- 标有 `🔑` 的字段为主键
- 标有 `🔍` 的字段为索引
- 标有 `📝` 的字段为必填项

---

## A

### audit_log (操作审计日志)

记录所有关键数据的变更历史。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| table_name | VARCHAR(100) | 📝 表名 | - |
| record_id | BIGINT | 记录ID | - |
| operation_type | VARCHAR(20) | 操作类型（INSERT/UPDATE/DELETE） | - |
| old_value | TEXT | 变更前的JSON值 | - |
| new_value | TEXT | 变更后的JSON值 | - |
| operated_by | VARCHAR(50) | 操作人 | - |
| operated_time | DATETIME | 操作时间 | CURRENT_TIMESTAMP |
| is_deleted | TINYINT | 🔍 逻辑删除标记 | 0 |

---

### aggregation_function_config (聚合函数配置)

定义支持的聚合函数类型。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| function_type | VARCHAR(50) | 📝 函数类型（SUM/COUNT/AVG/MIN/MAX） | - |
| display_name | VARCHAR(100) | 显示名称 | - |
| description | VARCHAR(500) | 函数描述 | - |
| template | VARCHAR(200) | SQL模板（如：{function}({field})） | - |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

---

### architecture_data (架构数据快照)

存储系统架构的数据快照。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| snapshot_id | VARCHAR(50) | 🔍 快照ID | - |
| data_type | VARCHAR(50) | 数据类型（metric/dimension/table） | - |
| data_content | TEXT | 📝 数据内容（JSON格式） | - |
| created_time | DATETIME | 创建时间 | CURRENT_TIMESTAMP |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

---

### architecture_lineage (架构血缘关系)

记录指标、维度、表之间的血缘关系。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| source_type | VARCHAR(50) | 📝 源类型（metric/dimension/table） | - |
| source_code | VARCHAR(100) | 🔍 源编码 | - |
| target_type | VARCHAR(50) | 目标类型 | - |
| target_code | VARCHAR(100) | 目标编码 | - |
| relation_type | VARCHAR(50) | 关系类型（depend/ref） | - |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

---

## D

### data_field_def (事实表字段定义)

定义事实表的字段元数据。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| table_code | VARCHAR(100) | 🔍📝 表编码 | - |
| field_code | VARCHAR(100) | 📝 字段编码 | - |
| column_name | VARCHAR(100) | 📝 列名（物理字段名） | - |
| data_type | VARCHAR(50) | 数据类型 | - |
| field_length | INT | 字段长度 | - |
| is_primary_key | TINYINT | 是否主键 | 0 |
| is_required | TINYINT | 是否必填 | 0 |
| default_value | VARCHAR(200) | 默认值 | - |
| comment | VARCHAR(500) | 字段注释 | - |
| created_by | VARCHAR(50) | 创建人 | - |
| created_time | DATETIME | 创建时间 | CURRENT_TIMESTAMP |
| updated_by | VARCHAR(50) | 更新人 | - |
| updated_time | DATETIME | 更新时间 | CURRENT_TIMESTAMP ON UPDATE |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

**唯一索引**: `uk_table_field` (table_code, field_code)

---

### data_source_config (数据源配置)

数据库连接配置。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| source_name | VARCHAR(100) | 📝 数据源名称 | - |
| db_type | VARCHAR(50) | 📝 数据库类型（MySQL/PostgreSQL/Oracle） | - |
| jdbc_url | VARCHAR(500) | 📝 JDBC连接URL | - |
| username | VARCHAR(100) | 用户名 | - |
| password | VARCHAR(200) | 🔒 密码（加密存储） | - |
| host | VARCHAR(100) | 主机地址 | - |
| port | INT | 端口号 | - |
| database_name | VARCHAR(100) | 数据库名 | - |
| is_active | TINYINT | 是否激活 | 1 |
| created_by | VARCHAR(50) | 创建人 | - |
| created_time | DATETIME | 创建时间 | CURRENT_TIMESTAMP |
| updated_by | VARCHAR(50) | 更新人 | - |
| updated_time | DATETIME | 更新时间 | CURRENT_TIMESTAMP ON UPDATE |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

---

### data_table_def (事实表定义)

定义事实表的基本信息。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| table_code | VARCHAR(100) | 🔍📝 表编码 | - |
| table_name | VARCHAR(100) | 📝 表名称 | - |
| data_source_id | BIGINT | 🔍 数据源ID | - |
| table_type | VARCHAR(50) | 表类型（fact/snapshot） | - |
| row_count | BIGINT | 行数统计 | 0 |
| description | VARCHAR(500) | 表描述 | - |
| created_by | VARCHAR(50) | 创建人 | - |
| created_time | DATETIME | 创建时间 | CURRENT_TIMESTAMP |
| updated_by | VARCHAR(50) | 更新人 | - |
| updated_time | DATETIME | 更新时间 | CURRENT_TIMESTAMP ON UPDATE |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

**唯一索引**: `uk_table_code` (table_code)

---

### data_type_config (数据类型配置)

支持的数据类型定义。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| data_type | VARCHAR(50) | 🔍📝 数据类型 | - |
| display_name | VARCHAR(100) | 显示名称 | - |
| db_mapping | VARCHAR(200) | 数据库类型映射 | - |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

---

### dim_field_def (维度表字段定义)

定义维度表的字段元数据。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| table_code | VARCHAR(100) | 🔍📝 表编码 | - |
| field_code | VARCHAR(100) | 📝 字段编码 | - |
| column_name | VARCHAR(100) | 📝 列名 | - |
| data_type | VARCHAR(50) | 数据类型 | - |
| field_usage_type | VARCHAR(20) | 🔍 字段用途（维度/属性/null） | - |
| dimension_name | VARCHAR(100) | 维度名称（当field_usage_type=维度时必填） | - |
| enum_count | INT | 枚举值数量（用于排序） | 0 |
| is_primary_key | TINYINT | 是否主键 | 0 |
| comment | VARCHAR(500) | 字段注释 | - |
| created_by | VARCHAR(50) | 创建人 | - |
| created_time | DATETIME | 创建时间 | CURRENT_TIMESTAMP |
| updated_by | VARCHAR(50) | 更新人 | - |
| updated_time | DATETIME | 更新时间 | CURRENT_TIMESTAMP ON UPDATE |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

**唯一索引**: `uk_table_field` (table_code, field_code)
**索引**: `idx_field_usage` (field_usage_type)

---

### dim_table_def (维度表定义)

定义维度表的基本信息。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| table_code | VARCHAR(100) | 🔍📝 表编码 | - |
| table_name | VARCHAR(100) | 📝 表名称 | - |
| data_source_id | BIGINT | 🔍 数据源ID | - |
| row_count | BIGINT | 行数统计 | 0 |
| description | VARCHAR(500) | 表描述 | - |
| created_by | VARCHAR(50) | 创建人 | - |
| created_time | DATETIME | 创建时间 | CURRENT_TIMESTAMP |
| updated_by | VARCHAR(50) | 更新人 | - |
| updated_time | DATETIME | 更新时间 | CURRENT_TIMESTAMP ON UPDATE |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

**唯一索引**: `uk_table_code` (table_code)

---

### dimension_relation (维度关联关系)

定义维度表之间的JOIN关系。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| relation_name | VARCHAR(100) | 关系名称 | - |
| from_table | VARCHAR(100) | 📝 左表 | - |
| to_table | VARCHAR(100) | 📝 右表 | - |
| join_type | VARCHAR(20) | 🔍 连接类型（INNER/LEFT/CROSS） | - |
| join_order | INT | 🔍 连接顺序 | 1 |
| join_condition | TEXT | 📝 连接条件（JSON格式） | - |
| created_by | VARCHAR(50) | 创建人 | - |
| created_time | DATETIME | 创建时间 | CURRENT_TIMESTAMP |
| updated_by | VARCHAR(50) | 更新人 | - |
| updated_time | DATETIME | 更新时间 | CURRENT_TIMESTAMP ON UPDATE |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

**索引**: `idx_from_table` (from_table), `idx_to_table` (to_table)

---

## F

### field_usage_config (字段用途配置)

字段用途类型配置。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| usage_type | VARCHAR(20) | 🔍📝 用途类型 | - |
| display_name | VARCHAR(100) | 显示名称 | - |
| description | VARCHAR(500) | 描述 | - |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

---

## M

### metric_base_info (指标基础信息)

存储所有指标的元数据。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| metric_code | VARCHAR(100) | 🔍📝 指标编码 | - |
| metric_name | VARCHAR(200) | 📝 指标名称 | - |
| metric_type | VARCHAR(20) | 🔍 指标类型（BASE/COMPOUND/DERIVED） | - |
| metric_level | INT | 🔍 指标层级（0=L0, 1=L1, 2=L2） | 0 |
| fact_table_code | VARCHAR(100) | 事实表编码（L0指标） | - |
| dimensions | TEXT | 维度配置（JSON数组） | - |
| formula | TEXT | 计算公式（L1+指标） | - |
| aggregation_type | VARCHAR(50) | 聚合类型 | - |
| value_field_code | VARCHAR(100) | 值字段编码（L0指标） | - |
| metric_unit | VARCHAR(50) | 指标单位 | - |
| description | VARCHAR(500) | 指标描述 | - |
| status | VARCHAR(20) | 状态（draft/active/inactive） | draft |
| created_by | VARCHAR(50) | 创建人 | - |
| created_time | DATETIME | 创建时间 | CURRENT_TIMESTAMP |
| updated_by | VARCHAR(50) | 更新人 | - |
| updated_time | DATETIME | 更新时间 | CURRENT_TIMESTAMP ON UPDATE |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

**唯一索引**: `uk_metric_code` (metric_code)
**索引**: `idx_metric_type` (metric_type), `idx_metric_level` (metric_level)

---

### metric_calc_result (指标计算结果)

存储指标计算的结果数据。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| metric_code | VARCHAR(100) | 🔍📝 指标编码 | - |
| metric_name | VARCHAR(200) | 指标名称 | - |
| dimension_values | TEXT | 🔍 维度值（JSON格式，如：{"customer_no":"C001","data_date":"2026-03-10"}） | - |
| metric_value | DECIMAL(20,4) | 📝 指标值 | - |
| etl_date | DATE | 🔍 ETL日期 | - |
| calc_time | DATETIME | 计算时间 | CURRENT_TIMESTAMP |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

**索引**: `idx_metric_etl` (metric_code, etl_date)
**索引**: `idx_dimensions` (dimension_values(100))

---

### metric_component (指标组成关系)

定义复合指标与子指标的关系。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| parent_metric_code | VARCHAR(100) | 🔍📝 父指标编码 | - |
| child_metric_code | VARCHAR(100) | 🔍📝 子指标编码 | - |
| component_order | INT | 📝 组件顺序 | 1 |
| operator | VARCHAR(10) | 运算符（+/-/*/DIV） | - |
| coefficient | DECIMAL(10,4) | 系数 | 1.0 |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

**索引**: `idx_parent` (parent_metric_code), `idx_child` (child_metric_code)

---

### metric_dimension (指标维度绑定)

定义指标使用的维度。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| metric_code | VARCHAR(100) | 🔍📝 指标编码 | - |
| dim_field_code | VARCHAR(100) | 🔍 维度字段编码 | - |
| priority | INT | 优先级 | 1 |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

**唯一索引**: `uk_metric_dimension` (metric_code, dim_field_code)

---

### metric_script (指标SQL脚本)

存储指标的SQL生成脚本。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| script_name | VARCHAR(200) | 脚本名称 | - |
| metric_code | VARCHAR(100) | 🔍 指标编码 | - |
| script_type | VARCHAR(20) | 📝 脚本类型（QUERY/DELETE_INSERT） | - |
| script_content | TEXT | 📝 脚本内容 | - |
| version_no | VARCHAR(20) | 版本号 | - |
| is_active | TINYINT | 是否激活 | 1 |
| created_by | VARCHAR(50) | 创建人 | - |
| created_time | DATETIME | 创建时间 | CURRENT_TIMESTAMP |
| updated_by | VARCHAR(50) | 更新人 | - |
| updated_time | DATETIME | 更新时间 | CURRENT_TIMESTAMP ON UPDATE |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

**索引**: `idx_metric_code` (metric_code)

---

### metric_script_exec_log (脚本执行日志)

记录SQL脚本的执行历史。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| script_id | BIGINT | 🔍 脚本ID | - |
| exec_status | VARCHAR(20) | 执行状态（SUCCESS/FAILED） | - |
| exec_message | TEXT | 执行消息 | - |
| exec_time | DATETIME | 执行时间 | CURRENT_TIMESTAMP |
| duration_ms | BIGINT | 执行耗时（毫秒） | - |
| affected_rows | INT | 影响行数 | - |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

**索引**: `idx_script_id` (script_id), `idx_exec_time` (exec_time)

---

### metric_version (指标版本管理)

管理指标的版本历史。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| metric_code | VARCHAR(100) | 🔍📝 指标编码 | - |
| version_no | VARCHAR(20) | 🔍 版本号 | - |
| snapshot_data | TEXT | 📝 版本快照（JSON格式） | - |
| change_description | VARCHAR(500) | 变更说明 | - |
| created_by | VARCHAR(50) | 创建人 | - |
| created_time | DATETIME | 创建时间 | CURRENT_TIMESTAMP |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

**唯一索引**: `uk_metric_version` (metric_code, version_no)

---

## S

### style_config_group (样式配置组)

定义前端样式配置组。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| group_name | VARCHAR(100) | 🔍📝 组名称 | - |
| display_name | VARCHAR(200) | 显示名称 | - |
| config_type | VARCHAR(50) | 配置类型 | - |
| description | VARCHAR(500) | 描述 | - |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

---

### style_config_item (样式配置项)

定义样式配置的具体项目。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| group_id | BIGINT | 🔍 配置组ID | - |
| item_key | VARCHAR(100) | 📝 配置项键 | - |
| item_value | VARCHAR(500) | 配置项值 | - |
| data_type | VARCHAR(20) | 数据类型 | - |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

---

### style_config_value (样式配置值)

存储样式配置的实际值。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | BIGINT | 🔑 主键 | AUTO_INCREMENT |
| item_id | BIGINT | 🔍 配置项ID | - |
| config_value | TEXT | 📝 配置值 | - |
| context | VARCHAR(100) | 上下文（用于多场景） | - |
| is_deleted | TINYINT | 逻辑删除标记 | 0 |

---

## 🔍 字段类型说明

### 常用数据类型

| 类型 | 说明 | 示例 |
|------|------|------|
| BIGINT | 大整数 | 主键ID |
| INT | 整数 | 数量、层级 |
| DECIMAL(m,n) | 精确小数 | 金额、比率 |
| VARCHAR(n) | 变长字符串 | 名称、编码 |
| TEXT | 长文本 | JSON配置、SQL脚本 |
| DATE | 日期 | ETL日期 |
| DATETIME | 日期时间 | 创建时间、更新时间 |
| TINYINT | 微整数 | 标记位（0/1） |

### 约束说明

- **🔑 Primary Key**: 主键，使用AUTO_INCREMENT
- **🔍 Index**: 索引字段，用于提高查询性能
- **📝 Required**: 业务必填字段（非数据库NOT NULL约束）
- **🔒 Encrypted**: 加密存储字段（如密码）

---

**最后更新**: 2026-03-10
