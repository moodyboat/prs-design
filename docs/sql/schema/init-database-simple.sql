-- PRS Metric Definition Database
-- Initialization Script (Simplified)

CREATE DATABASE IF NOT EXISTS ads
DEFAULT CHARACTER SET utf8mb4
DEFAULT COLLATE utf8mb4_unicode_ci;

USE ads;

-- =====================================================
-- Data Source Config Table
-- =====================================================

DROP TABLE IF EXISTS data_source_config;

CREATE TABLE data_source_config (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    source_name         VARCHAR(100) NOT NULL COMMENT 'Source Name',
    source_code         VARCHAR(50) NOT NULL COMMENT 'Source Code',
    source_type         VARCHAR(20) NOT NULL COMMENT 'Source Type',
    host                VARCHAR(200) NOT NULL COMMENT 'Host',
    port                INT         NOT NULL COMMENT 'Port',
    database_name       VARCHAR(100) NOT NULL COMMENT 'Database Name',
    schema_name         VARCHAR(100) DEFAULT NULL COMMENT 'Schema Name',
    username            VARCHAR(100) NOT NULL COMMENT 'Username',
    password            VARCHAR(500) NOT NULL COMMENT 'Password (Encrypted)',
    connection_params   TEXT DEFAULT NULL COMMENT 'Connection Params (JSON)',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT 'Enable Status',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT 'Updated By',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated Time',
    PRIMARY KEY (id),
    UNIQUE KEY uk_source_code (source_code),
    INDEX idx_source_type (source_type),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Data Source Configuration';

-- =====================================================
-- Insert Default Data Source
-- =====================================================

INSERT INTO data_source_config (
    source_name,
    source_code,
    source_type,
    host,
    port,
    database_name,
    username,
    password,
    is_enable,
    created_by
) VALUES (
    'Local MySQL',
    'LOCAL_MYSQL_001',
    'MYSQL',
    'localhost',
    3306,
    'ads',
    'root',
    'AES_ENCRYPTED_PASSWORD_PLACEHOLDER',
    1,
    'SYSTEM'
);

-- =====================================================
-- Dimension Table Definition
-- =====================================================

DROP TABLE IF EXISTS dim_table_def;

CREATE TABLE dim_table_def (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    table_code          VARCHAR(50) NOT NULL COMMENT 'Table Code',
    table_name          VARCHAR(100) NOT NULL COMMENT 'Table Name',
    table_alias         VARCHAR(100) NOT NULL COMMENT 'Table Alias',
    source_id           BIGINT      NOT NULL COMMENT 'Data Source ID',
    is_system           TINYINT NOT NULL DEFAULT 0 COMMENT 'System Default',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT 'Enable Status',
    description         VARCHAR(500) DEFAULT NULL COMMENT 'Description',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT 'Updated By',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated Time',
    PRIMARY KEY (id),
    UNIQUE KEY uk_table_code (table_code),
    INDEX idx_source_id (source_id),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Dimension Table Definition';

-- =====================================================
-- Insert Default Dimension Tables
-- =====================================================

INSERT INTO dim_table_def (
    table_code,
    table_name,
    table_alias,
    source_id,
    is_system,
    is_enable,
    description,
    created_by
) VALUES
    ('dim_date', 'dim_date', 'Date Dimension', 1, 1, 1, 'System default dimension - prohibited to delete or disable', 'SYSTEM'),
    ('dim_currency', 'dim_currency', 'Currency Dimension', 1, 1, 1, 'System default dimension - prohibited to delete or disable', 'SYSTEM');

-- =====================================================
-- Dimension Field Definition
-- =====================================================

DROP TABLE IF EXISTS dim_field_def;

CREATE TABLE dim_field_def (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    table_code          VARCHAR(50) NOT NULL COMMENT 'Table Code',
    field_code          VARCHAR(50) NOT NULL COMMENT 'Field Code',
    column_name         VARCHAR(100) NOT NULL COMMENT 'Column Name',
    field_name          VARCHAR(100) NOT NULL COMMENT 'Field Name',
    field_alias         VARCHAR(100) DEFAULT NULL COMMENT 'Field Alias',
    data_type           VARCHAR(50) NOT NULL COMMENT 'Data Type',
    is_primary_key      TINYINT NOT NULL DEFAULT 0 COMMENT 'Primary Key',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT 'Enable Status',
    display_order       INT DEFAULT 0 COMMENT 'Display Order',
    description         VARCHAR(500) DEFAULT NULL COMMENT 'Description',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT 'Updated By',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated Time',
    PRIMARY KEY (id),
    UNIQUE KEY uk_field_code (field_code),
    INDEX idx_table_code (table_code),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Dimension Field Definition';

-- =====================================================
-- Insert Default Dimension Fields (Date Dimension)
-- =====================================================

INSERT INTO dim_field_def (
    table_code,
    field_code,
    column_name,
    field_name,
    field_alias,
    data_type,
    is_primary_key,
    is_enable,
    display_order,
    description,
    created_by
) VALUES
    ('dim_date', 'dim_date_date', 'data_date', 'Business Date', 'Business Date', 'DATE', 1, 1, 1, 'Business Date (Primary Key)', 1, 'SYSTEM'),
    ('dim_date', 'dim_date_year', 'year', 'Year', 'Year', 'INT', 0, 1, 2, 'Year', 1, 'SYSTEM'),
    ('dim_date', 'dim_date_month', 'month', 'Month', 'Month', 'INT', 0, 1, 3, 'Month', 1, 'SYSTEM'),
    ('dim_date', 'dim_date_quarter', 'quarter', 'quarter', 'Quarter', 'INT', 0, 1, 4, 'Quarter', 1, 'SYSTEM'),
    ('dim_date', 'dim_date_week', 'week', 'Week', 'INT', 0, 1, 5, 'Week', 1, 'SYSTEM'),
    ('dim_date', 'dim_date_day_of_week', 'day_of_week', 'Day of Week', 'INT', 0, 1, 6, 'Day of Week (1-7)', 1, 'SYSTEM'),
    ('dim_date', 'dim_date_is_holiday', 'is_holiday', 'Is Holiday', 'TINYINT', 0, 1, 7, 'Is Holiday', 1, 'SYSTEM');

-- Insert Default Dimension Fields (Currency Dimension)

INSERT INTO dim_field_def (
    table_code,
    field_code,
    column_name,
    field_name,
    field_alias,
    data_type,
    is_primary_key,
    is_enable,
    display_order,
    description,
    created_by
) VALUES
    ('dim_currency', 'dim_currency_code', 'currency_code', 'Currency Code', 'Currency Code', 'VARCHAR(10)', 1, 1, 1, 'Currency Code (Primary Key)', 1, 'SYSTEM'),
    ('dim_currency', 'dim_currency_name', 'currency_name', 'Currency Name', 'Currency Name', 'VARCHAR(50)', 0, 1, 2, 'Currency Name', 1, 'SYSTEM'),
    ('dim_currency', 'dim_currency_symbol', 'currency_symbol', 'Currency Symbol', 'Currency Symbol', 'VARCHAR(10)', 0, 1, 3, 'Currency Symbol', 1, 'SYSTEM');

-- =====================================================
-- Business Data Table Definition
-- =====================================================

DROP TABLE IF EXISTS data_table_def;

CREATE TABLE data_table_def (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    table_code          VARCHAR(50) NOT NULL COMMENT 'Table Code',
    table_name          VARCHAR(100) NOT NULL COMMENT 'Table Name',
    table_alias         VARCHAR(100) NOT NULL COMMENT 'Table Alias',
    source_id           BIGINT      NOT NULL COMMENT 'Data Source ID',
    partition_field     VARCHAR(50) DEFAULT NULL COMMENT 'Partition Field',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT 'Enable Status',
    description         VARCHAR(500) DEFAULT NULL COMMENT 'Description',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT 'Updated By',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated Time',
    PRIMARY KEY (id),
    UNIQUE KEY uk_table_code (table_code),
    INDEX idx_source_id (source_id),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Business Data Table Definition';

-- =====================================================
-- Business Data Field Definition
-- =====================================================

DROP TABLE IF EXISTS data_field_def;

CREATE TABLE data_field_def (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    table_code          VARCHAR(50) NOT NULL COMMENT 'Table Code',
    field_code          VARCHAR(50) NOT NULL COMMENT 'Field Code',
    field_name          VARCHAR(100) NOT NULL COMMENT 'Field Name',
    field_alias         VARCHAR(100) NOT NULL COMMENT 'Field Alias',
    field_usage_type    VARCHAR(20) NOT NULL COMMENT 'Field Usage Type',
    data_type           VARCHAR(50) NOT NULL COMMENT 'Data Type',
    dimension_field_code VARCHAR(50) DEFAULT NULL COMMENT 'Dimension Field Code',
    aggregation_type    VARCHAR(20) DEFAULT NULL COMMENT 'Aggregation Type',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT 'Enable Status',
    display_order       INT DEFAULT 0 COMMENT 'Display Order',
    description         VARCHAR(500) DEFAULT NULL COMMENT 'Description',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT 'Updated By',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated Time',
    PRIMARY KEY (id),
    UNIQUE KEY uk_field_code (field_code),
    INDEX idx_table_code (table_code),
    INDEX idx_field_usage_type (field_usage_type),
    INDEX idx_dimension_field_code (dimension_field_code),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Business Data Field Definition';

-- =====================================================
-- Metric Base Info
-- =====================================================

DROP TABLE IF EXISTS metric_base_info;

CREATE TABLE metric_base_info (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    metric_code             VARCHAR(50) NOT NULL COMMENT 'Metric Code',
    metric_name             VARCHAR(100) NOT NULL COMMENT 'Metric Name',
    metric_alias            VARCHAR(100) DEFAULT NULL COMMENT 'Metric Alias',
    metric_level            VARCHAR(20) NOT NULL COMMENT 'Metric Level',
    metric_type             VARCHAR(20) NOT NULL COMMENT 'Metric Type',
    fact_table_code        VARCHAR(50) NOT NULL COMMENT 'Fact Table Code',
    metric_field_codes     TEXT NOT NULL COMMENT 'Metric Field Codes',
    aggregation_type       VARCHAR(20) NOT NULL COMMENT 'Aggregation Type',
    time_range_config      TEXT DEFAULT NULL COMMENT 'Time Range Config',
    formula                 TEXT DEFAULT NULL COMMENT 'Formula',
    is_enable               TINYINT NOT NULL DEFAULT 1 COMMENT 'Enable Status',
    description             VARCHAR(500) DEFAULT NULL COMMENT 'Description',
    created_by              VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    updated_by              VARCHAR(50) DEFAULT NULL COMMENT 'Updated By',
    updated_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated Time',
    PRIMARY KEY (id),
    UNIQUE KEY uk_metric_code (metric_code),
    INDEX idx_metric_level (metric_level),
    INDEX idx_fact_table_code (fact_table_code),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Metric Base Info';

-- =====================================================
-- Metric Dimension
-- =====================================================

DROP TABLE IF EXISTS metric_dimension;

CREATE TABLE metric_dimension (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    metric_id               BIGINT      NOT NULL COMMENT 'Metric ID',
    dim_field_code          VARCHAR(50) NOT NULL COMMENT 'Dimension Field Code',
    dim_source             VARCHAR(20) NOT NULL COMMENT 'Dimension Source',
    display_order          INT DEFAULT 0 COMMENT 'Display Order',
    created_by              VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    PRIMARY KEY (id),
    INDEX idx_metric_id (metric_id),
    INDEX idx_dim_field_code (dim_field_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Metric Dimension';

-- =====================================================
-- Metric Component
-- =====================================================

DROP TABLE IF EXISTS metric_component;

CREATE TABLE metric_component (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    metric_id               BIGINT      NOT NULL COMMENT 'Metric ID',
    component_metric_id     BIGINT      NOT NULL COMMENT 'Component Metric ID',
    component_alias        VARCHAR(50) NOT NULL COMMENT 'Component Alias',
    time_offset_type       VARCHAR(20) DEFAULT NULL COMMENT 'Time Offset Type',
    time_offset_value      INT DEFAULT NULL COMMENT 'Time Offset Value',
    display_order          INT DEFAULT 0 COMMENT 'Display Order',
    created_by              VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    PRIMARY KEY (id),
    INDEX idx_metric_id (metric_id),
    INDEX idx_component_metric_id (component_metric_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Metric Component';

-- =====================================================
-- Metric Script
-- =====================================================

DROP TABLE IF EXISTS metric_script;

CREATE TABLE metric_script (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    metric_id               BIGINT      NOT NULL COMMENT 'Metric ID',
    metric_level            VARCHAR(20) NOT NULL COMMENT 'Metric Level',
    script_name             VARCHAR(100) NOT NULL COMMENT 'Script Name',
    script_content          LONGTEXT NOT NULL COMMENT 'Script Content',
    script_hash            VARCHAR(64) DEFAULT NULL COMMENT 'Script Hash',
    script_type             VARCHAR(20) NOT NULL COMMENT 'Script Type',
    is_active              TINYINT NOT NULL DEFAULT 1 COMMENT 'Is Active',
    description             VARCHAR(500) DEFAULT NULL COMMENT 'Description',
    created_by              VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    updated_by              VARCHAR(50) DEFAULT NULL COMMENT 'Updated By',
    updated_time            DATETIME    NOT NULL DEFAULT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated Time',
    PRIMARY KEY (id),
    INDEX idx_metric_id (metric_id),
    INDEX idx_metric_level (metric_level),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Metric Script';

-- =====================================================
-- Metric Script Execution Log
-- =====================================================

DROP TABLE IF EXISTS metric_script_exec_log;

CREATE TABLE metric_script_exec_log (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    script_id              BIGINT      NOT NULL COMMENT 'Script ID',
    exec_date               DATE NOT NULL COMMENT 'Execution Date',
    exec_status             VARCHAR(20) NOT NULL COMMENT 'Execution Status',
    start_time              DATETIME NOT NULL COMMENT 'Start Time',
    end_time                DATETIME DEFAULT NULL COMMENT 'End Time',
    duration_ms             BIGINT DEFAULT NULL COMMENT 'Duration (ms)',
    affected_rows          BIGINT DEFAULT NULL COMMENT 'Affected Rows',
    error_message           TEXT DEFAULT NULL COMMENT 'Error Message',
    created_by              VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    PRIMARY KEY (id),
    INDEX idx_script_id (script_id),
    INDEX idx_exec_date (exec_date),
    INDEX idx_exec_status (exec_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Metric Script Execution Log';

-- =====================================================
-- Metric Calculation Result
-- =====================================================

DROP TABLE IF EXISTS metric_calc_result;

CREATE TABLE metric_calc_result (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    metric_id               BIGINT      NOT NULL COMMENT 'Metric ID',
    metric_code             VARCHAR(50) NOT NULL COMMENT 'Metric Code',
    data_date               DATE NOT NULL COMMENT 'Data Date',
    dimension_values        TEXT DEFAULT NULL COMMENT 'Dimension Values',
    metric_value            DECIMAL(30,6) DEFAULT NULL COMMENT 'Metric Value',
    calc_time               DATETIME NOT NULL COMMENT 'Calculation Time',
    created_by              VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    PRIMARY KEY (id),
    UNIQUE KEY uk_metric_date_dim (metric_id, data_date, dimension_values(255)),
    INDEX idx_metric_code (metric_code),
    INDEX idx_data_date (data_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Metric Calculation Result';

-- =====================================================
-- Metric Version
-- =====================================================

DROP TABLE IF EXISTS metric_version;

CREATE TABLE metric_version (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    metric_id               BIGINT      NOT NULL COMMENT 'Metric ID',
    version_no              VARCHAR(20) NOT NULL COMMENT 'Version No',
    version_status         VARCHAR(20) NOT NULL COMMENT 'Version Status',
    snapshot_data           LONGTEXT NOT NULL COMMENT 'Snapshot Data',
    change_description      VARCHAR(500) DEFAULT NULL COMMENT 'Change Description',
    created_by              VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    PRIMARY KEY (id),
    INDEX idx_metric_id (metric_id),
    INDEX idx_version_no (version_no),
    INDEX idx_version_status (version_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Metric Version';

-- =====================================================
-- Dimension Relation
-- =====================================================

DROP TABLE IF EXISTS dimension_relation;

CREATE TABLE dimension_relation (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
    relation_code       VARCHAR(50) NOT NULL COMMENT 'Relation Code',
    primary_table_code  VARCHAR(50) NOT NULL COMMENT 'Primary Table Code',
    related_table_code  VARCHAR(50) NOT NULL COMMENT 'Related Table Code',
    join_order          INT NOT NULL COMMENT 'Join Order',
    join_strategy        VARCHAR(20) NOT NULL COMMENT 'Join Strategy',
    join_condition       TEXT DEFAULT NULL COMMENT 'Join Condition',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT 'Enable Status',
    description         VARCHAR(500) DEFAULT NULL COMMENT 'Description',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT 'Created By',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Created Time',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT COMMENT 'Updated By',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated Time',
    PRIMARY KEY (id),
    UNIQUE KEY uk_relation_code (relation_code),
    INDEX idx_primary_table (primary_table_code),
    INDEX idx_related_table (related_table_code),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Dimension Relation';

-- =====================================================
-- Success Message
-- =====================================================

SELECT 'Database initialization completed successfully!' AS status;
