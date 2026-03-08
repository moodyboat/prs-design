-- ============================================================
-- PRS 指标定义系统 - 数据库建表语句
-- 版本: v1.4
-- 更新日期: 2026-03-08
-- 说明: 本文件包含系统所有核心表的建表语句
--
-- ⚠️ 重要约束：
-- 1. 任何时候修改数据库表结构，必须同步更新此文件
-- 2. 更新时请在顶部更新版本号和更新日期
-- 3. 在更新说明中记录变更内容
-- ============================================================

-- ============================================================
-- 1. 数据源配置表 (data_source_config)
-- ============================================================
CREATE TABLE IF NOT EXISTS data_source_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    source_name VARCHAR(200) NOT NULL COMMENT '数据源名称',
    source_type VARCHAR(50) NOT NULL COMMENT '数据源类型(MySQL/PostgreSQL/Oracle等)',
    host VARCHAR(200) NOT NULL COMMENT '数据库主机地址',
    port INT NOT NULL COMMENT '端口号',
    database_name VARCHAR(200) NOT NULL COMMENT '数据库名称',
    username VARCHAR(100) NOT NULL COMMENT '用户名',
    password_encrypted VARCHAR(500) NOT NULL COMMENT '加密后的密码',
    is_active INT DEFAULT 1 COMMENT '是否激活(0:否 1:是)',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_source_type (source_type),
    INDEX idx_is_active (is_active),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据源配置表';

-- ============================================================
-- 2. 维度表定义 (dim_table_def)
-- ============================================================
CREATE TABLE IF NOT EXISTS dim_table_def (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    table_code VARCHAR(100) NOT NULL UNIQUE COMMENT '表编码(系统内部标识)',
    table_name VARCHAR(200) NOT NULL COMMENT '表名(数据库实际表名)',
    table_name_cn VARCHAR(200) COMMENT '表中文名称',
    source_code VARCHAR(100) COMMENT '数据源编码',
    dim_type VARCHAR(50) COMMENT '维度类型(ORG/DATE/PRODUCT等)',
    grain_field VARCHAR(100) COMMENT '粒度字段',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_table_code (table_code),
    INDEX idx_dim_type (dim_type),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度表定义';

-- ============================================================
-- 3. 维度字段定义 (dim_field_def)
-- ============================================================
CREATE TABLE IF NOT EXISTS dim_field_def (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    table_code VARCHAR(100) NOT NULL COMMENT '表编码',
    field_code VARCHAR(100) NOT NULL COMMENT '字段编码(系统内部标识)',
    column_name VARCHAR(200) NOT NULL COMMENT '列名(数据库实际列名)',
    column_name_cn VARCHAR(200) COMMENT '列中文名称',
    data_type VARCHAR(50) COMMENT '数据类型',
    is_primary INT DEFAULT 0 COMMENT '是否主键(0:否 1:是)',
    is_active INT DEFAULT 1 COMMENT '是否激活(0:否 1:是)',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_table_code (table_code),
    INDEX idx_field_code (field_code),
    INDEX idx_is_deleted (is_deleted),
    UNIQUE KEY uk_table_field (table_code, field_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度字段定义';

-- ============================================================
-- 4. 维度关联关系 (dim_rel)
-- ============================================================
CREATE TABLE IF NOT EXISTS dim_rel (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    relation_name VARCHAR(200) NOT NULL COMMENT '关联名称',
    left_table_code VARCHAR(100) NOT NULL COMMENT '左表编码',
    left_field_code VARCHAR(100) NOT NULL COMMENT '左表字段编码',
    right_table_code VARCHAR(100) NOT NULL COMMENT '右表编码',
    right_field_code VARCHAR(100) NOT NULL COMMENT '右表字段编码',
    join_type VARCHAR(20) DEFAULT 'LEFT_JOIN' COMMENT '关联类型(INNER/LEFT/RIGHT/FULL_JOIN)',
    join_order INT DEFAULT 0 COMMENT '关联顺序',
    relation_condition TEXT COMMENT '关联条件(复杂条件)',
    is_active INT DEFAULT 1 COMMENT '是否激活(0:否 1:是)',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_left_table (left_table_code),
    INDEX idx_right_table (right_table_code),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度关联关系';

-- ============================================================
-- 5. 数据表定义 (data_table_def)
-- ============================================================
CREATE TABLE IF NOT EXISTS data_table_def (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    table_code VARCHAR(100) NOT NULL UNIQUE COMMENT '表编码',
    table_name VARCHAR(200) NOT NULL COMMENT '表名',
    table_name_cn VARCHAR(200) COMMENT '表中文名称',
    table_type VARCHAR(50) COMMENT '表类型(FACT/DIM)',
    source_code VARCHAR(100) COMMENT '数据源编码',
    is_active INT DEFAULT 1 COMMENT '是否激活(0:否 1:是)',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_table_code (table_code),
    INDEX idx_table_type (table_type),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据表定义';

-- ============================================================
-- 6. 数据字段定义 (data_field_def)
-- ============================================================
CREATE TABLE IF NOT EXISTS data_field_def (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    table_code VARCHAR(100) NOT NULL COMMENT '表编码',
    field_code VARCHAR(100) NOT NULL COMMENT '字段编码',
    column_name VARCHAR(200) NOT NULL COMMENT '列名',
    column_name_cn VARCHAR(200) COMMENT '列中文名称',
    data_type VARCHAR(50) COMMENT '数据类型',
    is_metric INT DEFAULT 0 COMMENT '是否指标字段(0:否 1:是)',
    is_dimension INT DEFAULT 0 COMMENT '是否维度字段(0:否 1:是)',
    is_active INT DEFAULT 1 COMMENT '是否激活(0:否 1:是)',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_table_code (table_code),
    INDEX idx_field_code (field_code),
    INDEX idx_is_deleted (is_deleted),
    UNIQUE KEY uk_table_field (table_code, field_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字段定义';

-- ============================================================
-- 7. 指标基础信息 (metric_base_info)
-- ============================================================
CREATE TABLE IF NOT EXISTS metric_base_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    metric_code VARCHAR(100) NOT NULL UNIQUE COMMENT '指标编码',
    metric_name VARCHAR(200) NOT NULL COMMENT '指标名称',
    metric_level INT DEFAULT 0 COMMENT '指标层级(0:基础L0 1:复合L1 2:衍生L2)',
    metric_type VARCHAR(20) NOT NULL COMMENT '指标类型(BASE/COMPOUND/DERIVED)',
    fact_table_code VARCHAR(100) COMMENT '事实表编码',
    aggregation_type VARCHAR(50) COMMENT '聚合类型(SUM/COUNT/AVG/MAX/MIN)',
    aggregation_params TEXT COMMENT '聚合参数(JSON)',
    time_range_config TEXT COMMENT '时间范围配置(JSON)',
    formula_expression TEXT COMMENT '计算公式表达式',
    components TEXT COMMENT '复合指标组件(JSON)',
    dimensions TEXT COMMENT '关联维度(JSON数组)',
    metric_unit VARCHAR(50) COMMENT '指标单位',
    data_date_type VARCHAR(50) COMMENT '数据日期类型',
    description TEXT COMMENT '指标描述',
    metric_field_code VARCHAR(100) COMMENT '指标字段编码',
    metric_comment TEXT COMMENT '指标说明',
    is_active INT DEFAULT 1 COMMENT '是否激活(0:否 1:是)',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_metric_code (metric_code),
    INDEX idx_metric_type (metric_type),
    INDEX idx_metric_level (metric_level),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标基础信息';

-- ============================================================
-- 8. 指标计算结果 (metric_calc_result)
-- ============================================================
CREATE TABLE IF NOT EXISTS metric_calc_result (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    metric_code VARCHAR(100) NOT NULL COMMENT '指标编码',
    metric_name VARCHAR(200) COMMENT '指标名称',
    metric_level INT DEFAULT 0 COMMENT '指标层级(0:L0基础, 1:L1复合, 2:L2复合)',
    metric_type VARCHAR(50) COMMENT '指标类型(BASE/COMPOUND)',
    formula_expression TEXT COMMENT '公式表达式(复合指标)',
    component_metric_ids VARCHAR(500) COMMENT '组成指标ID列表(复合指标,逗号分隔)',
    data_date DATE COMMENT '数据日期(业务日期,单独字段因为95%以上查询都按日期过滤)',
    etl_date DATE COMMENT 'ETL日期(数据处理日期)',
    dimension_values JSON COMMENT '维度值(JSON格式,如：{"customer_no":"C001","product_id":"P001"})',
    dimension_hash VARCHAR(32) COMMENT '维度哈希值(MD5,用于去重)',
    metric_value DECIMAL(30,6) COMMENT '指标值',
    batch_no VARCHAR(100) COMMENT '批次号',
    created_by VARCHAR(50) COMMENT '创建人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_metric_code (metric_code),
    INDEX idx_data_date (data_date),
    INDEX idx_etl_date (etl_date),
    INDEX idx_dimension_hash (dimension_hash),
    INDEX idx_batch_no (batch_no),
    INDEX idx_is_deleted (is_deleted),
    INDEX idx_metric_date (metric_code, data_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标计算结果';

-- ============================================================
-- 9. 指标维度关联 (metric_dimension)
-- ============================================================
CREATE TABLE IF NOT EXISTS metric_dimension (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    metric_code VARCHAR(100) NOT NULL COMMENT '指标编码',
    dimension_code VARCHAR(100) NOT NULL COMMENT '维度编码',
    dimension_order INT COMMENT '维度顺序',
    is_required INT DEFAULT 1 COMMENT '是否必需(0:否 1:是)',
    is_active INT DEFAULT 1 COMMENT '是否激活(0:否 1:是)',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_metric_code (metric_code),
    INDEX idx_dimension_code (dimension_code),
    INDEX idx_is_deleted (is_deleted),
    UNIQUE KEY uk_metric_dimension (metric_code, dimension_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标维度关联';

-- ============================================================
-- 9. 指标脚本 (metric_script)
-- ============================================================
CREATE TABLE IF NOT EXISTS metric_script (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    script_name VARCHAR(200) NOT NULL COMMENT '脚本名称',
    script_code VARCHAR(100) NOT NULL UNIQUE COMMENT '脚本编码',
    script_type VARCHAR(50) COMMENT '脚本类型(SQL/PYTHON/SHELL)',
    script_content LONGTEXT COMMENT '脚本内容',
    source_type VARCHAR(50) COMMENT '来源类型(MANUAL/AUTO/IMPORT)',
    target_metric_code VARCHAR(100) COMMENT '目标指标编码',
    is_active INT DEFAULT 1 COMMENT '是否激活(0:否 1:是)',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_script_code (script_code),
    INDEX idx_script_type (script_type),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标脚本';

-- ============================================================
-- 10. 指标脚本执行日志 (metric_script_exec_log)
-- ============================================================
CREATE TABLE IF NOT EXISTS metric_script_exec_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    script_id BIGINT COMMENT '脚本ID',
    script_code VARCHAR(100) COMMENT '脚本编码',
    exec_status VARCHAR(20) COMMENT '执行状态(SUCCESS/FAILED/RUNNING)',
    exec_start_time DATETIME COMMENT '执行开始时间',
    exec_end_time DATETIME COMMENT '执行结束时间',
    exec_duration INT COMMENT '执行时长(毫秒)',
    affected_rows INT COMMENT '影响行数',
    error_message TEXT COMMENT '错误信息',
    exec_result LONGTEXT COMMENT '执行结果',
    created_by VARCHAR(50) COMMENT '执行人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_script_id (script_id),
    INDEX idx_script_code (script_code),
    INDEX idx_exec_status (exec_status),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标脚本执行日志';

-- ============================================================
-- 11. 指标版本 (metric_version)
-- ============================================================
CREATE TABLE IF NOT EXISTS metric_version (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    metric_code VARCHAR(100) NOT NULL COMMENT '指标编码',
    version_no VARCHAR(50) NOT NULL COMMENT '版本号',
    version_name VARCHAR(200) COMMENT '版本名称',
    version_desc TEXT COMMENT '版本描述',
    metric_config LONGTEXT COMMENT '指标配置(JSON)',
    is_published INT DEFAULT 0 COMMENT '是否发布(0:否 1:是)',
    publish_time DATETIME COMMENT '发布时间',
    created_by VARCHAR(50) COMMENT '创建人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_metric_code (metric_code),
    INDEX idx_version_no (version_no),
    INDEX idx_is_deleted (is_deleted),
    UNIQUE KEY uk_metric_version (metric_code, version_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标版本';

-- ============================================================
-- 12. 分层脚本 (metric_layer_script)
-- ============================================================
CREATE TABLE IF NOT EXISTS metric_layer_script (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    script_name VARCHAR(200) NOT NULL COMMENT '脚本名称',
    layer_type VARCHAR(50) COMMENT '分层类型(ODS/DWD/DWS/ADS)',
    script_content LONGTEXT COMMENT '脚本内容',
    dependency_script TEXT COMMENT '依赖脚本(JSON)',
    is_active INT DEFAULT 1 COMMENT '是否激活(0:否 1:是)',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_layer_type (layer_type),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分层脚本';

-- ============================================================
-- 13. 审计日志 (audit_log)
-- ============================================================
CREATE TABLE IF NOT EXISTS audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    module_name VARCHAR(100) COMMENT '模块名称',
    operation_type VARCHAR(50) COMMENT '操作类型(CREATE/UPDATE/DELETE/QUERY)',
    operation_desc VARCHAR(500) COMMENT '操作描述',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    operator VARCHAR(50) COMMENT '操作人',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    execution_time INT COMMENT '执行时长(毫秒)',
    client_ip VARCHAR(50) COMMENT '客户端IP',
    is_success INT DEFAULT 1 COMMENT '是否成功(0:否 1:是)',
    error_message TEXT COMMENT '错误信息',
    INDEX idx_module_name (module_name),
    INDEX idx_operation_type (operation_type),
    INDEX idx_operator (operator),
    INDEX idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志';

-- ============================================================
-- 14. 配置类表
-- ============================================================

-- 聚合函数配置 (aggregation_function_config)
CREATE TABLE IF NOT EXISTS aggregation_function_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    func_name VARCHAR(100) NOT NULL UNIQUE COMMENT '函数名称',
    func_name_cn VARCHAR(200) COMMENT '函数中文名称',
    func_category VARCHAR(50) COMMENT '函数类别(数值/字符/日期/逻辑)',
    func_template VARCHAR(500) COMMENT '函数模板',
    return_type VARCHAR(50) COMMENT '返回类型',
    description TEXT COMMENT '函数描述',
    example TEXT COMMENT '使用示例',
    is_active INT DEFAULT 1 COMMENT '是否激活(0:否 1:是)',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_func_category (func_category),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聚合函数配置';

-- 数据类型配置 (data_type_config)
CREATE TABLE IF NOT EXISTS data_type_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    type_name VARCHAR(100) NOT NULL UNIQUE COMMENT '类型名称',
    type_name_cn VARCHAR(200) COMMENT '类型中文名称',
    type_category VARCHAR(50) COMMENT '类型类别(数值/字符/日期/其他)',
    db_mapping TEXT COMMENT '数据库类型映射(JSON)',
    java_type VARCHAR(100) COMMENT 'Java类型',
    description TEXT COMMENT '类型描述',
    is_active INT DEFAULT 1 COMMENT '是否激活(0:否 1:是)',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_type_category (type_category),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据类型配置';

-- 字段使用配置 (field_usage_config)
CREATE TABLE IF NOT EXISTS field_usage_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    field_code VARCHAR(100) NOT NULL COMMENT '字段编码',
    usage_type VARCHAR(50) COMMENT '使用类型(DIMENSION/METRIC/FILTER)',
    usage_scenario TEXT COMMENT '使用场景(JSON)',
    is_required INT DEFAULT 0 COMMENT '是否必需(0:否 1:是)',
    is_active INT DEFAULT 1 COMMENT '是否激活(0:否 1:是)',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)',
    INDEX idx_field_code (field_code),
    INDEX idx_usage_type (usage_type),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字段使用配置';

-- ============================================================
-- 15. 架构扫描相关表
-- ============================================================

-- 架构数据 (architecture_data)
CREATE TABLE IF NOT EXISTS architecture_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    node_id VARCHAR(100) NOT NULL UNIQUE COMMENT '节点ID',
    node_type VARCHAR(50) COMMENT '节点类型(CONTROLLER/SERVICE/ENTITY/TABLE等)',
    node_name VARCHAR(200) COMMENT '节点名称',
    node_data LONGTEXT COMMENT '节点数据(JSON)',
    layer_type VARCHAR(50) COMMENT '层级类型(FRONTEND/BACKEND/DATABASE)',
    parent_node_id VARCHAR(100) COMMENT '父节点ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_node_type (node_type),
    INDEX idx_layer_type (layer_type),
    INDEX idx_parent_node (parent_node_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='架构数据';

-- 架构血缘 (architecture_lineage)
CREATE TABLE IF NOT EXISTS architecture_lineage (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    source_node_id VARCHAR(100) NOT NULL COMMENT '源节点ID',
    target_node_id VARCHAR(100) NOT NULL COMMENT '目标节点ID',
    relation_type VARCHAR(50) COMMENT '关联类型(CALLS/EXTENDS/IMPLEMENTS/REFERENCES)',
    relation_data TEXT COMMENT '关联数据(JSON)',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_source_node (source_node_id),
    INDEX idx_target_node (target_node_id),
    INDEX idx_relation_type (relation_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='架构血缘';

-- ============================================================
-- 更新日志
-- ============================================================
/*
版本   | 日期       | 更新人 | 更新内容
--------|------------|--------|--------------------------------------------------
v1.4   | 2026-03-08 | -      | 删除 dim_table_def.is_active 字段
                      |       | 原因：已有 is_deleted 逻辑删除字段，无需重复的激活状态字段
v1.3   | 2026-03-07 | -      | 修复 metric_calc_result 表结构：
                      |       | 1. 添加缺失字段：metric_level, metric_type, formula_expression,
                      |       |    component_metric_ids, dimension_hash, updated_time
                      |       | 2. 修正字段类型：dimension_values 从 TEXT 改为 JSON
                      |       | 3. 修正字段类型：etl_date 从 DATETIME 改为 DATE
                      |       | 4. 添加索引：idx_dimension_hash, idx_metric_date
                      |       | 5. 明确设计原则：data_date 单独字段，其他维度在 dimension_values JSON 中
v1.2   | 2026-03-07 | -      | 表重命名：dimension_relation → dim_rel
v1.1   | 2026-03-07 | -      | 删除已废弃的 metric_component 和 metric_dimension 表
                      |       | 这两个表的数据已合并到 metric_base_info 的 JSON 字段中
v1.0   | 2026-03-07 | -      | 初始版本，创建所有核心表
*/
