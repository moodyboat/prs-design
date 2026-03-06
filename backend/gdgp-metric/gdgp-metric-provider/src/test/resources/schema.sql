-- Test Schema for H2 Database

CREATE TABLE IF NOT EXISTS metric_base_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    metric_code VARCHAR(100) NOT NULL UNIQUE,
    metric_name VARCHAR(200) NOT NULL,
    metric_level INT DEFAULT 0,
    metric_type VARCHAR(20) NOT NULL,
    fact_table_code VARCHAR(100),
    aggregation_type VARCHAR(50),
    metric_field_codes TEXT,
    formula_expression TEXT,
    components TEXT,
    dimensions TEXT,
    description TEXT,
    is_active INT DEFAULT 1,
    created_by VARCHAR(50),
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(50),
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted INT DEFAULT 0
);

-- Insert test data
INSERT INTO metric_base_info (metric_code, metric_name, metric_level, metric_type, fact_table_code, aggregation_type, dimensions, is_active, is_deleted)
VALUES
('M_LOAN_BALANCE', '贷款余额', 0, 'BASE', 'fact_loan', 'SUM', '["dim_org","dim_date"]', 1, 0),
('M_DEPOSIT_BALANCE', '存款余额', 0, 'BASE', 'fact_deposit', 'SUM', '["dim_org","dim_date"]', 1, 0),
('M_NPL_RATIO', '不良贷款率', 1, 'COMPOUND', NULL, NULL, '["dim_org","dim_date"]', 1, 0);
