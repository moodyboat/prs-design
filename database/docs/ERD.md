# 实体关系图 (Entity Relationship Diagram)

数据库表关系可视化。

## 📖 使用说明

本文档使用Mermaid图表语法展示实体关系。支持的工具：
- GitHub/GitLab（原生支持）
- VS Code（需安装Mermaid插件）
- 在线工具：https://mermaid.live

---

## 🎯 核心实体关系

### 指标计算核心流程

```mermaid
erDiagram
    METRIC_BASE_INFO ||--o{ METRIC_DIMENSION : "使用"
    METRIC_BASE_INFO ||--o{ METRIC_COMPONENT : "组成"
    METRIC_BASE_INFO ||--o{ METRIC_SCRIPT : "生成"
    METRIC_BASE_INFO ||--o{ METRIC_CALC_RESULT : "计算结果"
    METRIC_BASE_INFO ||--o{ METRIC_VERSION : "版本历史"

    DATA_TABLE_DEF ||--o{ DATA_FIELD_DEF : "包含字段"
    DATA_TABLE_DEF }o--|| DATA_SOURCE_CONFIG : "属于数据源"

    DIM_TABLE_DEF ||--o{ DIM_FIELD_DEF : "包含字段"
    DIM_TABLE_DEF }o--|| DATA_SOURCE_CONFIG : "属于数据源"

    DIM_TABLE_DEF ||--o{ DIMENSION_RELATION : "关联关系"

    METRIC_BASE_INFO {
        BIGINT id PK
        VARCHAR metric_code UK "指标编码"
        VARCHAR metric_name "指标名称"
        VARCHAR metric_type "指标类型"
        INT metric_level "指标层级"
        TEXT dimensions "维度配置JSON"
        TEXT formula "计算公式"
    }

    DATA_TABLE_DEF {
        BIGINT id PK
        VARCHAR table_code UK "表编码"
        VARCHAR table_name "表名称"
        BIGINT data_source_id FK "数据源ID"
    }

    DIM_TABLE_DEF {
        BIGINT id PK
        VARCHAR table_code UK "表编码"
        VARCHAR table_name "表名称"
        BIGINT data_source_id FK "数据源ID"
    }

    DATA_SOURCE_CONFIG {
        BIGINT id PK
        VARCHAR source_name "数据源名称"
        VARCHAR db_type "数据库类型"
        VARCHAR jdbc_url "JDBC连接URL"
    }
```

---

## 📊 元数据配置层

### 数据源与表定义

```mermaid
erDiagram
    DATA_SOURCE_CONFIG ||--o{ DATA_TABLE_DEF : "连接"
    DATA_SOURCE_CONFIG ||--o{ DIM_TABLE_DEF : "连接"

    DATA_TABLE_DEF ||--o{ DATA_FIELD_DEF : "定义字段"
    DIM_TABLE_DEF ||--o{ DIM_FIELD_DEF : "定义字段"

    DIM_TABLE_DEF ||--o{ DIMENSION_RELATION : "关联"
    DIM_TABLE_DEF ||--o{ DIMENSION_RELATION : "被关联"

    DATA_SOURCE_CONFIG {
        BIGINT id PK
        VARCHAR source_name "数据源名称"
        VARCHAR db_type "数据库类型"
        VARCHAR jdbc_url "JDBC URL"
        VARCHAR username "用户名"
        VARCHAR password "密码（加密）"
        VARCHAR host "主机地址"
        INT port "端口"
        VARCHAR database_name "数据库名"
        TINYINT is_active "是否激活"
    }

    DATA_TABLE_DEF {
        BIGINT id PK
        VARCHAR table_code UK "表编码"
        VARCHAR table_name "表名称"
        BIGINT data_source_id FK
        VARCHAR table_type "表类型"
        BIGINT row_count "行数统计"
    }

    DATA_FIELD_DEF {
        BIGINT id PK
        VARCHAR table_code FK
        VARCHAR field_code "字段编码"
        VARCHAR column_name "列名"
        VARCHAR data_type "数据类型"
        INT field_length "字段长度"
        TINYINT is_primary_key "是否主键"
    }

    DIM_TABLE_DEF {
        BIGINT id PK
        VARCHAR table_code UK "表编码"
        VARCHAR table_name "表名称"
        BIGINT data_source_id FK
        BIGINT row_count "行数统计"
    }

    DIM_FIELD_DEF {
        BIGINT id PK
        VARCHAR table_code FK
        VARCHAR field_code "字段编码"
        VARCHAR column_name "列名"
        VARCHAR data_type "数据类型"
        VARCHAR field_usage_type "字段用途（维度/属性）"
        VARCHAR dimension_name "维度名称"
        INT enum_count "枚举值数量"
    }

    DIMENSION_RELATION {
        BIGINT id PK
        VARCHAR relation_name "关系名称"
        VARCHAR from_table "左表"
        VARCHAR to_table "右表"
        VARCHAR join_type "连接类型"
        INT join_order "连接顺序"
        TEXT join_condition "连接条件JSON"
    }
```

---

## 🧮 指标定义层

### 指标与维度绑定

```mermaid
erDiagram
    METRIC_BASE_INFO ||--o{ METRIC_DIMENSION : "绑定"
    METRIC_BASE_INFO ||--o{ METRIC_COMPONENT : "包含"

    METRIC_BASE_INFO {
        BIGINT id PK
        VARCHAR metric_code UK "指标编码"
        VARCHAR metric_name "指标名称"
        VARCHAR metric_type "BASE/COMPOUND/DERIVED"
        INT metric_level "0=L0, 1=L1, 2=L2"
        VARCHAR fact_table_code "事实表编码"
        TEXT dimensions "维度配置JSON"
        TEXT formula "计算公式"
        VARCHAR aggregation_type "聚合类型"
        VARCHAR value_field_code "值字段编码"
        VARCHAR status "draft/active/inactive"
    }

    METRIC_DIMENSION {
        BIGINT id PK
        VARCHAR metric_code FK
        VARCHAR dim_field_code "维度字段编码"
        INT priority "优先级"
    }

    METRIC_COMPONENT {
        BIGINT id PK
        VARCHAR parent_metric_code FK "父指标"
        VARCHAR child_metric_code FK "子指标"
        INT component_order "组件顺序"
        VARCHAR operator "运算符"
        DECIMAL coefficient "系数"
    }
```

### 指标脚本管理

```mermaid
erDiagram
    METRIC_BASE_INFO ||--o{ METRIC_SCRIPT : "生成脚本"
    METRIC_SCRIPT ||--o{ METRIC_SCRIPT_EXEC_LOG : "执行记录"

    METRIC_SCRIPT {
        BIGINT id PK
        VARCHAR script_name "脚本名称"
        VARCHAR metric_code FK
        VARCHAR script_type "QUERY/DELETE_INSERT"
        TEXT script_content "脚本内容"
        VARCHAR version_no "版本号"
        TINYINT is_active "是否激活"
    }

    METRIC_SCRIPT_EXEC_LOG {
        BIGINT id PK
        BIGINT script_id FK
        VARCHAR exec_status "SUCCESS/FAILED"
        TEXT exec_message "执行消息"
        DATETIME exec_time "执行时间"
        BIGINT duration_ms "耗时毫秒"
        INT affected_rows "影响行数"
    }
```

---

## 📈 计算结果层

### 指标计算结果存储

```mermaid
erDiagram
    METRIC_BASE_INFO ||--o{ METRIC_CALC_RESULT : "计算结果"

    METRIC_CALC_RESULT {
        BIGINT id PK
        VARCHAR metric_code FK "指标编码"
        VARCHAR metric_name "指标名称"
        TEXT dimension_values "维度值JSON"
        DECIMAL metric_value "指标值"
        DATE etl_date "ETL日期"
        DATETIME calc_time "计算时间"
    }
```

---

## ⚙️ 系统配置层

### 配置表关系

```mermaid
erDiagram
    DATA_TYPE_CONFIG ||--o{ DATA_FIELD_DEF : "定义类型"
    DATA_TYPE_CONFIG ||--o{ DIM_FIELD_DEF : "定义类型"

    AGGREGATION_FUNCTION_CONFIG ||--o{ METRIC_BASE_INFO : "提供聚合函数"

    FIELD_USAGE_CONFIG ||--o{ DIM_FIELD_DEF : "定义用途"

    STYLE_CONFIG_GROUP ||--o{ STYLE_CONFIG_ITEM : "包含配置项"
    STYLE_CONFIG_ITEM ||--o{ STYLE_CONFIG_VALUE : "配置值"

    DATA_TYPE_CONFIG {
        BIGINT id PK
        VARCHAR data_type UK "数据类型"
        VARCHAR display_name "显示名称"
        VARCHAR db_mapping "数据库映射"
    }

    AGGREGATION_FUNCTION_CONFIG {
        BIGINT id PK
        VARCHAR function_type UK "函数类型"
        VARCHAR display_name "显示名称"
        VARCHAR template "SQL模板"
    }

    FIELD_USAGE_CONFIG {
        BIGINT id PK
        VARCHAR usage_type UK "用途类型"
        VARCHAR display_name "显示名称"
        VARCHAR description "描述"
    }

    STYLE_CONFIG_GROUP {
        BIGINT id PK
        VARCHAR group_name UK "组名称"
        VARCHAR display_name "显示名称"
        VARCHAR config_type "配置类型"
    }

    STYLE_CONFIG_ITEM {
        BIGINT id PK
        BIGINT group_id FK "配置组ID"
        VARCHAR item_key "配置项键"
        VARCHAR item_value "配置项值"
        VARCHAR data_type "数据类型"
    }

    STYLE_CONFIG_VALUE {
        BIGINT id PK
        BIGINT item_id FK "配置项ID"
        TEXT config_value "配置值"
        VARCHAR context "上下文"
    }
```

---

## 📋 审计与版本层

### 数据变更追踪

```mermaid
erDiagram
    METRIC_BASE_INFO ||--o{ AUDIT_LOG : "操作日志"
    METRIC_BASE_INFO ||--o{ METRIC_VERSION : "版本历史"

    AUDIT_LOG {
        BIGINT id PK
        VARCHAR table_name "表名"
        BIGINT record_id "记录ID"
        VARCHAR operation_type "INSERT/UPDATE/DELETE"
        TEXT old_value "变更前JSON"
        TEXT new_value "变更后JSON"
        VARCHAR operated_by "操作人"
        DATETIME operated_time "操作时间"
    }

    METRIC_VERSION {
        BIGINT id PK
        VARCHAR metric_code FK "指标编码"
        VARCHAR version_no "版本号"
        TEXT snapshot_data "版本快照JSON"
        VARCHAR change_description "变更说明"
        DATETIME created_time "创建时间"
    }
```

### 架构血缘关系

```mermaid
erDiagram
    ARCHITECTURE_LINEAGE }o--o{ ARCHITECTURE_DATA : "快照数据"

    ARCHITECTURE_LINEAGE {
        BIGINT id PK
        VARCHAR source_type "源类型"
        VARCHAR source_code "源编码"
        VARCHAR target_type "目标类型"
        VARCHAR target_code "目标编码"
        VARCHAR relation_type "关系类型"
    }

    ARCHITECTURE_DATA {
        BIGINT id PK
        VARCHAR snapshot_id "快照ID"
        VARCHAR data_type "数据类型"
        TEXT data_content "数据内容JSON"
        DATETIME created_time "创建时间"
    }
```

---

## 🔄 完整数据流

### 端到端数据流程

```mermaid
graph TB
    Start[开始] --> Config1[配置数据源]
    Config1 --> Config2[定义维度表]
    Config2 --> Config3[定义维度字段]
    Config3 --> Config4[配置维度关系]

    Config1 --> Config5[定义事实表]
    Config5 --> Config6[定义事实字段]

    Config4 --> Metric1[创建L0基础指标]
    Config6 --> Metric1
    Metric1 --> Script1[生成SQL脚本]

    Metric1 --> Metric2[创建L1复合指标]
    Metric2 --> Script2[生成SQL脚本]

    Script1 --> Calc[执行计算]
    Script2 --> Calc
    Calc --> Result[(metric_calc_result)]

    Result --> Query[指标超市查询]

    Metric1 --> Version[版本管理]
    Metric2 --> Version

    Metric1 --> Audit[审计日志]
    Metric2 --> Audit
    Calc --> Audit

    Query --> End[结束]
```

---

## 🗂️ 表分类统计

### 按业务领域分类

| 分类 | 表数量 | 表列表 |
|------|--------|--------|
| **元数据配置** | 8张 | data_source_config, data_table_def, data_field_def, dim_table_def, dim_field_def, dimension_relation, data_type_config, field_usage_config |
| **指标定义** | 5张 | metric_base_info, metric_dimension, metric_component, metric_script, metric_version |
| **计算结果** | 1张 | metric_calc_result |
| **系统配置** | 6张 | aggregation_function_config, style_config_group, style_config_item, style_config_value |
| **审计版本** | 5张 | audit_log, metric_script_exec_log, architecture_lineage, architecture_data |

### 按数据特征分类

| 分类 | 表数量 | 说明 |
|------|--------|------|
| **主数据表** | 15张 | 存储业务配置和定义 |
| **事务表** | 2张 | 存储计算结果和日志 |
| **快照表** | 2张 | 存储历史版本和数据 |
| **关系表** | 3张 | 存储关联关系 |

---

## 🔍 关键关系说明

### 1. 指标与维度

```
metric_base_info (1) ←→ (N) metric_dimension (N) ←→ (1) dim_field_def
```

- 一个指标可以使用多个维度
- 一个维度字段可以被多个指标使用
- 通过`metric_dimension`表建立多对多关系

### 2. 复合指标组成

```
metric_base_info (父指标) (1) ←→ (N) metric_component (N) ←→ (1) metric_base_info (子指标)
```

- 自关联关系（父子指标）
- 通过`metric_component`表建立层级关系
- 支持多层级嵌套（L0 → L1 → L2 → L3+）

### 3. 维度关联

```
dim_table_def (1) ←→ (N) dimension_relation (N) ←→ (1) dim_table_def
```

- 自关联关系（左表→右表）
- 支持 INNER/LEFT/CROSS JOIN
- 通过`join_order`控制连接顺序

### 4. 数据源连接

```
data_source_config (1) ←→ (N) data_table_def
data_source_config (1) ←→ (N) dim_table_def
```

- 支持多数据源配置
- 每个表必须属于一个数据源
- 通过JDBC URL连接到不同数据库

---

## 📐 索引关系图

### 高频查询路径

```mermaid
graph LR
    A[metric_code] -->|查询| B[metric_base_info]
    B -->|JOIN| C[metric_dimension]
    C -->|JOIN| D[dim_field_def]
    D -->|JOIN| E[dim_table_def]

    B -->|JOIN| F[data_table_def]
    F -->|JOIN| G[data_field_def]

    B -->|JOIN| H[metric_calc_result]

    style B fill:#e1f5ff
    style H fill:#ffe1e1
```

---

**最后更新**: 2026-03-10
**维护人**: 开发团队
