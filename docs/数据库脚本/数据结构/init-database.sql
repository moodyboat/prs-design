-- =====================================================
-- PRS指标定义模块 - 数据库初始化脚本
-- =====================================================
-- 数据库: ads
-- 用户名: root
-- 密码: 900110
-- 版本: v1.0.0
-- 创建日期: 2026-02-13
-- =====================================================

-- =====================================================
-- 1. 创建数据库
-- =====================================================

CREATE DATABASE IF NOT EXISTS ads
DEFAULT CHARACTER SET utf8mb4
DEFAULT COLLATE utf8mb4_unicode_ci
COMMENT 'PRS Metric Definition Database';

USE ads;

-- =====================================================
-- 2. M1: 数据源接入模块
-- =====================================================

-- 2.1 数据源配置表
DROP TABLE IF EXISTS data_source_config;
CREATE TABLE data_source_config (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    source_name         VARCHAR(100) NOT NULL COMMENT '数据源名称',
    source_code         VARCHAR(50) NOT NULL COMMENT '数据源编码（唯一）',
    source_type         VARCHAR(20) NOT NULL COMMENT '数据源类型：MYSQL/ORACLE/POSTGRESQL/SQLSERVER',
    host                VARCHAR(200) NOT NULL COMMENT '主机地址',
    port                INT         NOT NULL COMMENT '端口号',
    database_name       VARCHAR(100) NOT NULL COMMENT '数据库名',
    schema_name         VARCHAR(100) DEFAULT NULL COMMENT 'Schema名称（Oracle/PostgreSQL）',
    username            VARCHAR(100) NOT NULL COMMENT '用户名',
    password            VARCHAR(500) NOT NULL COMMENT '密码（AES-256加密）',
    connection_params   TEXT DEFAULT NULL COMMENT '连接参数（JSON）',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_source_code (source_code),
    INDEX idx_source_type (source_type),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据源配置表';

-- =====================================================
-- 3. M2: 维度定义模块
-- =====================================================

-- 3.1 维度表定义表
DROP TABLE IF EXISTS dim_table_def;
CREATE TABLE dim_table_def (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    table_code          VARCHAR(50) NOT NULL COMMENT '维度表编码（系统内部编码，固定）',
    table_name          VARCHAR(100) NOT NULL COMMENT '实际表名（业务表名，可变）',
    table_alias         VARCHAR(100) NOT NULL COMMENT '表别名',
    source_id           BIGINT      NOT NULL COMMENT '数据源ID',
    is_system           TINYINT NOT NULL DEFAULT 0 COMMENT '是否系统默认：0-否，1-是（系统默认禁止删除停用）',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    description         VARCHAR(500) DEFAULT NULL COMMENT '描述',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_table_code (table_code),
    INDEX idx_source_id (source_id),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度表定义表';

-- 3.2 维度字段定义表
DROP TABLE IF EXISTS dim_field_def;
CREATE TABLE dim_field_def (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    table_code          VARCHAR(50) NOT NULL COMMENT '维度表编码',
    field_code          VARCHAR(50) NOT NULL COMMENT '字段编码（系统内部编码）',
    column_name         VARCHAR(100) NOT NULL COMMENT '实际列名（业务表列名）',
    field_name          VARCHAR(100) NOT NULL COMMENT '字段名称',
    field_alias         VARCHAR(100) DEFAULT NULL COMMENT '字段别名',
    data_type           VARCHAR(50) NOT NULL COMMENT '数据类型：VARCHAR/INT/DATE等',
    is_primary_key      TINYINT NOT NULL DEFAULT 0 COMMENT '是否主键：0-否，1-是',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    display_order       INT DEFAULT 0 COMMENT '显示顺序',
    description         VARCHAR(500) DEFAULT NULL COMMENT '描述',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_field_code (field_code),
    INDEX idx_table_code (table_code),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度字段定义表';

-- 3.3 维度关联关系配置表
DROP TABLE IF EXISTS dimension_relation;
CREATE TABLE dimension_relation (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    relation_code       VARCHAR(50) NOT NULL COMMENT '关联关系编码',
    primary_table_code  VARCHAR(50) NOT NULL COMMENT '主表编码',
    related_table_code  VARCHAR(50) NOT NULL COMMENT '关联表编码',
    join_order          INT NOT NULL DEFAULT 0 COMMENT 'JOIN顺序',
    join_strategy       VARCHAR(20) NOT NULL DEFAULT 'LEFT_JOIN' COMMENT 'JOIN策略：LEFT_JOIN/INNER_JOIN/CROSS_JOIN',
    join_condition      TEXT DEFAULT NULL COMMENT 'JOIN条件（JSON）',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    description         VARCHAR(500) DEFAULT NULL COMMENT '描述',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_relation_code (relation_code),
    INDEX idx_primary_table (primary_table_code),
    INDEX idx_related_table (related_table_code),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度关联关系配置表';

-- =====================================================
-- 4. M3: 事实表接入模块
-- =====================================================

-- 4.1 事实表定义表
DROP TABLE IF EXISTS data_table_def;
CREATE TABLE data_table_def (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    table_code          VARCHAR(50) NOT NULL COMMENT '事实表编码（系统内部编码）',
    table_name          VARCHAR(100) NOT NULL COMMENT '实际表名（业务表名）',
    table_alias         VARCHAR(100) NOT NULL COMMENT '表别名',
    source_id           BIGINT      NOT NULL COMMENT '数据源ID',
    partition_field     VARCHAR(50) DEFAULT NULL COMMENT '分区字段',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    description         VARCHAR(500) DEFAULT NULL COMMENT '描述',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_table_code (table_code),
    INDEX idx_source_id (source_id),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='事实表定义表';

-- 4.2 事实表字段定义表
DROP TABLE IF EXISTS data_field_def;
CREATE TABLE data_field_def (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    table_code          VARCHAR(50) NOT NULL COMMENT '事实表编码',
    field_code          VARCHAR(50) NOT NULL COMMENT '字段编码（系统内部编码）',
    field_name          VARCHAR(100) NOT NULL COMMENT '实际列名（业务表列名）',
    field_alias         VARCHAR(100) NOT NULL COMMENT '字段别名',
    field_usage_type    VARCHAR(20) NOT NULL COMMENT '字段用途：DIMENSION/METRIC/BOTH',
    data_type           VARCHAR(50) NOT NULL COMMENT '数据类型',
    dimension_field_code VARCHAR(50) DEFAULT NULL COMMENT '关联维度字段编码（field_usage_type=DIMENSION/BOTH时必填）',
    aggregation_type    VARCHAR(20) DEFAULT NULL COMMENT '聚合函数：SUM/COUNT/AVG/MAX/MIN（field_usage_type=METRIC/BOTH时必填）',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    display_order       INT DEFAULT 0 COMMENT '显示顺序',
    description         VARCHAR(500) DEFAULT NULL COMMENT '描述',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_field_code (field_code),
    INDEX idx_table_code (table_code),
    INDEX idx_field_usage_type (field_usage_type),
    INDEX idx_dimension_field_code (dimension_field_code),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='事实表字段定义表';

-- =====================================================
-- 5. M4-M5: 指标定义模块
-- =====================================================

-- 5.1 指标基础信息表
DROP TABLE IF EXISTS metric_base_info;
CREATE TABLE metric_base_info (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    metric_code             VARCHAR(50) NOT NULL COMMENT '指标编码（唯一）',
    metric_name             VARCHAR(100) NOT NULL COMMENT '指标名称',
    metric_alias            VARCHAR(100) DEFAULT NULL COMMENT '指标别名',
    metric_level            VARCHAR(20) NOT NULL COMMENT '指标层级：L0/L1/L2/L3',
    metric_type             VARCHAR(20) NOT NULL COMMENT '指标类型：BASE/COMPOSITE',
    fact_table_code        VARCHAR(50) NOT NULL COMMENT '事实表编码',
    metric_field_codes     TEXT NOT NULL COMMENT '度量字段编码列表（JSON数组）',
    aggregation_type       VARCHAR(20) NOT NULL COMMENT '聚合函数：SUM/COUNT/AVG/MAX/MIN',
    time_range_config      TEXT DEFAULT NULL COMMENT '时间范围配置（JSON）',
    formula                TEXT DEFAULT NULL COMMENT '公式（复合指标）',
    is_enable              TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    description            VARCHAR(500) DEFAULT NULL COMMENT '描述',
    created_by             VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by             VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    updated_time           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_metric_code (metric_code),
    INDEX idx_metric_level (metric_level),
    INDEX idx_metric_type (metric_type),
    INDEX idx_fact_table_code (fact_table_code),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标基础信息表';

-- 5.2 指标维度关系表
DROP TABLE IF EXISTS metric_dimension;
CREATE TABLE metric_dimension (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    metric_id               BIGINT      NOT NULL COMMENT '指标ID',
    dim_field_code          VARCHAR(50) NOT NULL COMMENT '维度字段编码',
    dim_source             VARCHAR(20) NOT NULL DEFAULT 'DIMENSION_TABLE' COMMENT '维度来源：DIMENSION_TABLE/FACT_TABLE',
    display_order          INT DEFAULT 0 COMMENT '显示顺序',
    created_by             VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_metric_id (metric_id),
    INDEX idx_dim_field_code (dim_field_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标维度关系表';

-- 5.3 指标组成关系表（复合指标子指标配置）
DROP TABLE IF EXISTS metric_component;
CREATE TABLE metric_component (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    metric_id               BIGINT      NOT NULL COMMENT '指标ID',
    component_metric_id     BIGINT      NOT NULL COMMENT '子指标ID',
    component_alias        VARCHAR(50) NOT NULL COMMENT '子指标别名（用于公式计算）',
    time_offset_type       VARCHAR(20) DEFAULT NULL COMMENT '时间偏移类型：CURRENT/PREVIOUS_MONTH/YEAR_ON_YEAR',
    time_offset_value      INT DEFAULT NULL COMMENT '时间偏移值',
    display_order          INT DEFAULT 0 COMMENT '显示顺序',
    created_by             VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_metric_id (metric_id),
    INDEX idx_component_metric_id (component_metric_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标组成关系表';

-- =====================================================
-- 6. M6: 脚本管理模块
-- =====================================================

-- 6.1 指标计算脚本表
DROP TABLE IF EXISTS metric_script;
CREATE TABLE metric_script (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    metric_id               BIGINT      NOT NULL COMMENT '指标ID',
    metric_level            VARCHAR(20) NOT NULL COMMENT '指标层级：L0/L1/L2/L3',
    script_name             VARCHAR(100) NOT NULL COMMENT '脚本名称',
    script_content          LONGTEXT NOT NULL COMMENT '脚本内容（SQL）',
    script_hash            VARCHAR(64) DEFAULT NULL COMMENT '脚本哈希值（MD5）',
    script_type            VARCHAR(20) NOT NULL DEFAULT 'AUTO' COMMENT '脚本类型：AUTO/MANUAL',
    is_active              TINYINT NOT NULL DEFAULT 1 COMMENT '是否激活：0-否，1-是',
    description            VARCHAR(500) DEFAULT NULL COMMENT '描述',
    created_by             VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by             VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    updated_time           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_metric_id (metric_id),
    INDEX idx_metric_level (metric_level),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标计算脚本表';

-- 6.2 脚本执行日志表
DROP TABLE IF EXISTS metric_script_exec_log;
CREATE TABLE metric_script_exec_log (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    script_id              BIGINT      NOT NULL COMMENT '脚本ID',
    exec_date              DATE NOT NULL COMMENT '执行日期（ETL日期）',
    exec_status            VARCHAR(20) NOT NULL COMMENT '执行状态：SUCCESS/FAILED/RUNNING',
    start_time             DATETIME NOT NULL COMMENT '开始时间',
    end_time               DATETIME DEFAULT NULL COMMENT '结束时间',
    duration_ms            BIGINT DEFAULT NULL COMMENT '执行耗时（毫秒）',
    affected_rows          BIGINT DEFAULT NULL COMMENT '影响行数',
    error_message          TEXT DEFAULT NULL COMMENT '错误信息',
    created_by             VARCHAR(50) DEFAULT NULL COMMENT '执行人',
    created_time           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_script_id (script_id),
    INDEX idx_exec_date (exec_date),
    INDEX idx_exec_status (exec_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='脚本执行日志表';

-- =====================================================
-- 7. M7: 指标计算执行模块
-- =====================================================

-- 7.1 指标计算结果表
DROP TABLE IF EXISTS metric_calc_result;
CREATE TABLE metric_calc_result (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    metric_id               BIGINT      NOT NULL COMMENT '指标ID',
    metric_code             VARCHAR(50) NOT NULL COMMENT '指标编码',
    data_date               DATE NOT NULL COMMENT '业务日期',
    dimension_values        TEXT DEFAULT NULL COMMENT '维度值（JSON）',
    metric_value            DECIMAL(30,6) DEFAULT NULL COMMENT '指标值',
    calc_time               DATETIME NOT NULL COMMENT '计算时间',
    created_by              VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_metric_date_dim (metric_id, data_date, dimension_values(255)),
    INDEX idx_metric_code (metric_code),
    INDEX idx_data_date (data_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标计算结果表';

-- =====================================================
-- 8. M9: 版本管理模块
-- =====================================================

-- 8.1 指标版本管理表
DROP TABLE IF EXISTS metric_version;
CREATE TABLE metric_version (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    metric_id               BIGINT      NOT NULL COMMENT '指标ID',
    version_no             VARCHAR(20) NOT NULL COMMENT '版本号',
    version_status         VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '版本状态：DRAFT/ACTIVE/ARCHIVED',
    snapshot_data          LONGTEXT NOT NULL COMMENT '版本快照（JSON）',
    change_description     VARCHAR(500) DEFAULT NULL COMMENT '变更说明',
    created_by             VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_metric_id (metric_id),
    INDEX idx_version_no (version_no),
    INDEX idx_version_status (version_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标版本管理表';

-- =====================================================
-- 9. M10: 权限控制模块（依赖PRS系统管理模块）
-- =====================================================

-- 9.1 用户表（系统管理模块提供）
-- DROP TABLE IF EXISTS sys_user;
-- CREATE TABLE sys_user (
--     id              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
--     username        VARCHAR(50) NOT NULL COMMENT '用户名',
--     password        VARCHAR(100) NOT NULL COMMENT '密码',
--     real_name       VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
--     email           VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
--     phone           VARCHAR(20) DEFAULT NULL COMMENT '手机号',
--     is_enable       TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
--     created_by      VARCHAR(50) DEFAULT NULL COMMENT '创建人',
--     created_time    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
--     updated_by      VARCHAR(50) DEFAULT NULL COMMENT '更新人',
--     updated_time    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
--     PRIMARY KEY (id),
--     UNIQUE KEY uk_username (username),
--     INDEX idx_is_enable (is_enable)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 9.2 角色表（系统管理模块提供）
-- DROP TABLE IF EXISTS sys_role;
-- CREATE TABLE sys_role (
--     id              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
--     role_code       VARCHAR(50) NOT NULL COMMENT '角色编码',
--     role_name       VARCHAR(50) NOT NULL COMMENT '角色名称',
--     is_enable       TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
--     created_by      VARCHAR(50) DEFAULT NULL COMMENT '创建人',
--     created_time    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
--     updated_by      VARCHAR(50) DEFAULT NULL COMMENT '更新人',
--     updated_time    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
--     PRIMARY KEY (id),
--     UNIQUE KEY uk_role_code (role_code),
--     INDEX idx_is_enable (is_enable)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- =====================================================
-- 10. 初始化默认数据
-- =====================================================

-- 10.1 初始化默认维度表配置
-- 注意：需要先配置一个数据源（data_source_config），source_id=1
-- 这里假设已存在source_id=1的数据源配置

INSERT INTO dim_table_def (
    table_code, table_name, table_alias, source_id,
    is_system, is_enable, description, created_by
) VALUES
-- 日期维度表（系统默认，禁止删除停用）
('dim_date', 'dim_date', '日期维度表', 1,
 1, 1, '系统默认日期维度表，禁止删除和停用', 'SYSTEM'),
-- 币种维度表（系统默认，禁止删除停用）
('dim_currency', 'dim_currency', '币种维度表', 1,
 1, 1, '系统默认币种维度表，禁止删除和停用', 'SYSTEM');

-- 10.2 初始化日期维度字段配置
INSERT INTO dim_field_def (
    table_code, field_code, column_name, field_name, field_alias,
    data_type, is_primary_key, is_enable, display_order, description, created_by
) VALUES
-- 日期维度字段
('dim_date', 'dim_date_date', 'data_date', '业务日期', 'data_date',
 'DATE', 1, 1, 1, '业务日期（主键）', 'SYSTEM'),
('dim_date', 'dim_date_year', 'year', '年', 'year',
 'INT', 0, 1, 2, '年份', 'SYSTEM'),
('dim_date', 'dim_date_month', 'month', '月', 'month',
 'INT', 0, 1, 3, '月份', 'SYSTEM'),
('dim_date', 'dim_date_quarter', 'quarter', '季度', 'quarter',
 'INT', 0, 1, 4, '季度', 'SYSTEM'),
('dim_date', 'dim_date_week', 'week', '周', 'week',
 'INT', 0, 1, 5, '周', 'SYSTEM'),
('dim_date', 'dim_date_day_of_week', 'day_of_week', '星期', 'day_of_week',
 'INT', 0, 1, 6, '星期几', 'SYSTEM'),
('dim_date', 'dim_date_is_holiday', 'is_holiday', '是否节假日', 'is_holiday',
 'TINYINT', 0, 1, 7, '是否节假日', 'SYSTEM');

-- 10.3 初始化币种维度字段配置
INSERT INTO dim_field_def (
    table_code, field_code, column_name, field_name, field_alias,
    data_type, is_primary_key, is_enable, display_order, description, created_by
) VALUES
-- 币种维度字段
('dim_currency', 'dim_currency_code', 'currency_code', '币种代码', 'currency_code',
 'VARCHAR(10)', 1, 1, 1, '币种代码（主键）', 'SYSTEM'),
('dim_currency', 'dim_currency_name', 'currency_name', '币种名称', 'currency_name',
 'VARCHAR(50)', 0, 1, 2, '币种名称', 'SYSTEM'),
('dim_currency', 'dim_currency_symbol', 'currency_symbol', '币种符号', 'currency_symbol',
 'VARCHAR(10)', 0, 1, 3, '币种符号', 'SYSTEM');

-- 10.4 创建日期维度业务数据表（客制化表）
-- 注意：此表存储在业务数据源中，不在ads库
-- 这里仅为示例，实际应在业务数据源中创建

-- CREATE TABLE IF NOT EXISTS dim_date (
--     data_date      DATE NOT NULL PRIMARY KEY COMMENT '业务日期',
--     year           INT NOT NULL COMMENT '年份',
--     month          INT NOT NULL COMMENT '月份',
--     quarter        INT NOT NULL COMMENT '季度',
--     week           INT NOT NULL COMMENT '周',
--     day_of_week    INT NOT NULL COMMENT '星期几（1-7）',
--     is_holiday     TINYINT NOT NULL DEFAULT 0 COMMENT '是否节假日'
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日期维度表';

-- 10.5 创建币种维度业务数据表（客制化表）
-- 注意：此表存储在业务数据源中，不在ads库

-- CREATE TABLE IF NOT EXISTS dim_currency (
--     currency_code   VARCHAR(10) NOT NULL PRIMARY KEY COMMENT '币种代码',
--     currency_name   VARCHAR(50) NOT NULL COMMENT '币种名称',
--     currency_symbol VARCHAR(10) NOT NULL COMMENT '币种符号'
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='币种维度表';

-- 10.6 初始化币种维度数据
-- INSERT INTO dim_currency (currency_code, currency_name, currency_symbol) VALUES
-- ('CNY', '人民币', '¥'),
-- ('USD', '美元', '$'),
-- ('EUR', '欧元', '€'),
-- ('HKD', '港币', 'HK$'),
-- ('JPY', '日元', '¥'),
-- ('GBP', '英镑', '£');

-- =====================================================
-- 11. 初始化完成提示
-- =====================================================

SELECT '============================================' AS '';
SELECT 'PRS指标定义模块 - 数据库初始化完成' AS '提示';
SELECT '============================================' AS '';
SELECT '已创建数据库: ads' AS '数据库';
SELECT '已创建配置表: 12张' AS '配置表数量';
SELECT '已初始化默认维度: dim_date, dim_currency' AS '默认维度';
SELECT '' AS '';
SELECT '下一步操作:' AS '';
SELECT '1. 在 data_source_config 表中配置数据源连接信息' AS '步骤1';
SELECT '2. 确保业务数据源中存在 dim_date 和 dim_currency 表' AS '步骤2';
SELECT '3. 初始化日期维度数据（至少10年）' AS '步骤3';
SELECT '4. 开始开发模块功能（参考 metric-development-tasks.md）' AS '步骤4';
SELECT '============================================' AS '';
