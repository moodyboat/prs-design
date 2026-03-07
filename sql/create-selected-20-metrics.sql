-- ====================================================================
-- 精简指标系统：10个基础指标(L0) + 10个复合指标(L1)
-- ====================================================================

-- 1. 清理现有数据（保留系统配置表）
DELETE FROM metric_script WHERE is_deleted = 0;
DELETE FROM metric_calc_result WHERE is_deleted = 0;
DELETE FROM metric_base_info WHERE is_deleted = 0;

-- 2. 重置自增ID
ALTER TABLE metric_base_info AUTO_INCREMENT = 1;
ALTER TABLE metric_script AUTO_INCREMENT = 1;

-- ====================================================================
-- L0 基础指标（10个）
-- ====================================================================

-- L0-01: 日存款余额（仅时间维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'DAILY_DEPOSIT_BAL', '日存款余额', 0, 'BASE',
    'fact_daily_balance', 'SUM',
    'deposit_bal',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"}]',
    '银行每日存款总余额，包括活期和定期存款',
    0, 'system', NOW(), NOW(), 1
);

-- L0-02: 活期存款余额（时间+客户维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type, aggregation_params,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'CURRENT_ACCOUNT_BAL', '活期存款余额', 0, 'BASE',
    'fact_daily_balance', 'SUM', 'account_type = ''CURRENT''',
    'deposit_bal',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"},{"dim_field_code":"customer_id","dim_table_code":"dim_customer","dimension_type":"customer","priority":2,"dim_source":"MANUAL"}]',
    '企业及个人活期存款账户余额',
    0, 'system', NOW(), NOW(), 1
);

-- L0-03: 定期存款余额（时间+产品维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type, aggregation_params,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'FIXED_DEPOSIT_BAL', '定期存款余额', 0, 'BASE',
    'fact_daily_balance', 'SUM', 'account_type = ''FIXED''',
    'deposit_bal',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"},{"dim_field_code":"product_id","dim_table_code":"dim_product","dimension_type":"product","priority":2,"dim_source":"MANUAL"}]',
    '企业及个人定期存款账户余额',
    0, 'system', NOW(), NOW(), 1
);

-- L0-04: 贷款总余额（仅时间维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type, aggregation_params,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'TOTAL_LOAN_BAL', '贷款总余额', 0, 'BASE',
    'fact_daily_balance', 'SUM', 'biz_type = ''LOAN''',
    'loan_bal',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"}]',
    '银行各项贷款总余额',
    0, 'system', NOW(), NOW(), 1
);

-- L0-05: 对公贷款余额（时间+客户维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type, aggregation_params,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'CORP_LOAN_BAL', '对公贷款余额', 0, 'BASE',
    'fact_daily_balance', 'SUM', 'biz_type = ''LOAN'' AND customer_type = ''CORPORATE''',
    'loan_bal',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"},{"dim_field_code":"customer_id","dim_table_code":"dim_customer","dimension_type":"customer","priority":2,"dim_source":"MANUAL"}]',
    '对公企业贷款余额',
    0, 'system', NOW(), NOW(), 1
);

-- L0-06: 零售贷款余额（时间+产品维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type, aggregation_params,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'RETAIL_LOAN_BAL', '零售贷款余额', 0, 'BASE',
    'fact_daily_balance', 'SUM', 'biz_type = ''LOAN'' AND customer_type = ''RETAIL''',
    'loan_bal',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"},{"dim_field_code":"product_id","dim_table_code":"dim_product","dimension_type":"product","priority":2,"dim_source":"MANUAL"}]',
    '个人零售贷款余额（按产品分类）',
    0, 'system', NOW(), NOW(), 1
);

-- L0-07: 利息收入（仅时间维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'INTEREST_INCOME', '利息收入', 0, 'BASE',
    'fact_daily_income', 'SUM',
    'interest_income_amt',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"}]',
    '银行各项资产利息收入总额',
    0, 'system', NOW(), NOW(), 1
);

-- L0-08: 手续费收入（时间+机构维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type, aggregation_params,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'FEE_INCOME', '手续费收入', 0, 'BASE',
    'fact_daily_income', 'SUM', 'income_type = ''FEE''',
    'fee_income_amt',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"},{"dim_field_code":"org_id","dim_table_code":"dim_organization","dimension_type":"organization","priority":2,"dim_source":"MANUAL"}]',
    '银行各项业务手续费收入（按机构统计）',
    0, 'system', NOW(), NOW(), 1
);

-- L0-09: 利息支出（仅时间维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'INTEREST_EXPENSE', '利息支出', 0, 'BASE',
    'fact_daily_expense', 'SUM',
    'interest_expense_amt',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"}]',
    '银行各项负债利息支出总额',
    0, 'system', NOW(), NOW(), 1
);

-- L0-10: 不良贷款余额（时间+客户维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type, aggregation_params,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'NPL_BALANCE', '不良贷款余额', 0, 'BASE',
    'fact_daily_balance', 'SUM', 'biz_type = ''LOAN'' AND loan_status IN (''NPL'', ''SUBSTANDARD'', ''DOUBTFUL'', ''LOSS'')',
    'loan_bal',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"},{"dim_field_code":"customer_id","dim_table_code":"dim_customer","dimension_type":"customer","priority":2,"dim_source":"MANUAL"}]',
    '不良贷款余额（五级分类中的后四级）',
    0, 'system', NOW(), NOW(), 1
);

-- ====================================================================
-- L1 复合指标（10个）
-- ====================================================================

-- L1-01: 定活比
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'DEPOSIT_STRUCTURE', '定活比', 1, 'COMPOUND',
    '[{"metricCode":"FIXED_DEPOSIT_BAL","alias":"M1"},{"metricCode":"CURRENT_ACCOUNT_BAL","alias":"M2"}]',
    '(M1 / M2) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '定期存款与活期存款的比值，反映存款结构稳定性',
    0, 'system', NOW(), NOW(), 1
);

-- L1-02: 存款总余额
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'TOTAL_DEPOSIT_BAL', '存款总余额', 1, 'COMPOUND',
    '[{"metricCode":"FIXED_DEPOSIT_BAL","alias":"M1"},{"metricCode":"CURRENT_ACCOUNT_BAL","alias":"M2"}]',
    'M1 + M2',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '活期与定期存款的总和',
    0, 'system', NOW(), NOW(), 1
);

-- L1-03: 存款增长率
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'DEPOSIT_GROWTH_RATE', '存款增长率', 1, 'COMPOUND',
    '[{"metricCode":"TOTAL_DEPOSIT_BAL","alias":"CURRENT"},{"metricCode":"TOTAL_DEPOSIT_BAL","alias":"PREV"}]',
    '((CURRENT - PREV) / PREV) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '存款环比增长率（需要按日期对比）',
    0, 'system', NOW(), NOW(), 1
);

-- L1-04: 对公零售比
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'LOAN_STRUCTURE', '对公零售比', 1, 'COMPOUND',
    '[{"metricCode":"CORP_LOAN_BAL","alias":"M1"},{"metricCode":"RETAIL_LOAN_BAL","alias":"M2"}]',
    '(M1 / M2) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '对公贷款与零售贷款的比值',
    0, 'system', NOW(), NOW(), 1
);

-- L1-05: 贷款总余额
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'TOTAL_LOAN_BAL_L1', '贷款总余额_L1', 1, 'COMPOUND',
    '[{"metricCode":"CORP_LOAN_BAL","alias":"M1"},{"metricCode":"RETAIL_LOAN_BAL","alias":"M2"}]',
    'M1 + M2',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '对公与零售贷款的总和（L1复合指标版本）',
    0, 'system', NOW(), NOW(), 1
);

-- L1-06: 贷款增长率
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'LOAN_GROWTH_RATE', '贷款增长率', 1, 'COMPOUND',
    '[{"metricCode":"TOTAL_LOAN_BAL_L1","alias":"CURRENT"},{"metricCode":"TOTAL_LOAN_BAL_L1","alias":"PREV"}]',
    '((CURRENT - PREV) / PREV) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '贷款环比增长率（需要按日期对比）',
    0, 'system', NOW(), NOW(), 1
);

-- L1-07: 净利息收入
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'NET_INTEREST_MARGIN', '净利息收入', 1, 'COMPOUND',
    '[{"metricCode":"INTEREST_INCOME","alias":"INCOME"},{"metricCode":"INTEREST_EXPENSE","alias":"EXPENSE"}]',
    'INCOME - EXPENSE',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '利息收入减去利息支出',
    0, 'system', NOW(), NOW(), 1
);

-- L1-08: 净利息率
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'INTEREST_MARGIN_RATIO', '净利息率', 1, 'COMPOUND',
    '[{"metricCode":"NET_INTEREST_MARGIN","alias":"NIM"},{"metricCode":"TOTAL_DEPOSIT_BAL","alias":"DEPOSIT"},{"metricCode":"TOTAL_LOAN_BAL_L1","alias":"LOAN"}]',
    '(NIM / ((DEPOSIT + LOAN) / 2)) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '净利息收入与平均生息资产的比值',
    0, 'system', NOW(), NOW(), 1
);

-- L1-09: 总资产负债
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'TOTAL_BUSINESS_BAL', '总资产负债', 1, 'COMPOUND',
    '[{"metricCode":"TOTAL_DEPOSIT_BAL","alias":"DEPOSIT"},{"metricCode":"TOTAL_LOAN_BAL_L1","alias":"LOAN"}]',
    'DEPOSIT + LOAN',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '存款与贷款的总和，反映业务总规模',
    0, 'system', NOW(), NOW(), 1
);

-- L1-10: 存贷比
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'BUSINESS_STRUCTURE', '存贷比', 1, 'COMPOUND',
    '[{"metricCode":"TOTAL_LOAN_BAL_L1","alias":"LOAN"},{"metricCode":"TOTAL_DEPOSIT_BAL","alias":"DEPOSIT"}]',
    '(LOAN / DEPOSIT) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '贷款总额与存款总额的比值',
    0, 'system', NOW(), NOW(), 1
);

-- ====================================================================
-- 验证数据
-- ====================================================================
SELECT '=== L0 基础指标 ===' AS info;
SELECT metric_code, metric_name, metric_level, metric_type,
       JSON_LENGTH(dimensions) as dim_count
FROM metric_base_info
WHERE metric_level = 0 AND is_deleted = 0
ORDER BY metric_code;

SELECT '=== L1 复合指标 ===' AS info;
SELECT metric_code, metric_name, metric_level, metric_type,
       JSON_LENGTH(components) as component_count,
       JSON_LENGTH(dimensions) as dim_count
FROM metric_base_info
WHERE metric_level = 1 AND is_deleted = 0
ORDER BY metric_code;

SELECT '=== 总计 ===' AS info;
SELECT metric_level, COUNT(*) as count
FROM metric_base_info
WHERE is_deleted = 0
GROUP BY metric_level
ORDER BY metric_level;
