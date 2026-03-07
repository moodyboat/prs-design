-- ====================================================================
-- 精简指标系统 v2.0：10个基础指标(L0) + 10个复合指标(L1)
-- 新增：同比指标、多指标复合、维度继承验证
-- ====================================================================

-- 1. 清理现有数据
DELETE FROM metric_script WHERE is_deleted = 0;
DELETE FROM metric_calc_result WHERE is_deleted = 0;
DELETE FROM metric_base_info WHERE is_deleted = 0;

-- 2. 重置自增ID
ALTER TABLE metric_base_info AUTO_INCREMENT = 1;
ALTER TABLE metric_script AUTO_INCREMENT = 1;

-- ====================================================================
-- L0 基础指标（10个）- 保持不变
-- ====================================================================

-- L0-01: 日存款余额（仅时间维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type, aggregation_params,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'DAILY_DEPOSIT_BAL', '日存款余额', 0, 'BASE',
    'fact_daily_balance', 'SUM', 'biz_type IN (''DEPOSIT'', ''SAVINGS'')',
    'balance',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"}]',
    '银行每日存款总余额（仅时间维度）',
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
    'balance',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"},{"dim_field_code":"customer_id","dim_table_code":"dim_customer","dimension_type":"customer","priority":2,"dim_source":"MANUAL"}]',
    '企业及个人活期存款账户余额（时间+客户维度）',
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
    'balance',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"},{"dim_field_code":"product_id","dim_table_code":"dim_product","dimension_type":"product","priority":2,"dim_source":"MANUAL"}]',
    '企业及个人定期存款账户余额（时间+产品维度）',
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
    'balance',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"}]',
    '银行各项贷款总余额（仅时间维度）',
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
    'balance',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"},{"dim_field_code":"customer_id","dim_table_code":"dim_customer","dimension_type":"customer","priority":2,"dim_source":"MANUAL"}]',
    '对公企业贷款余额（时间+客户维度）',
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
    'balance',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"},{"dim_field_code":"product_id","dim_table_code":"dim_product","dimension_type":"product","priority":2,"dim_source":"MANUAL"}]',
    '个人零售贷款余额（时间+产品维度）',
    0, 'system', NOW(), NOW(), 1
);

-- L0-07: 利息收入（仅时间维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type, aggregation_params,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'INTEREST_INCOME', '利息收入', 0, 'BASE',
    'fact_daily_balance', 'SUM', 'trans_type = ''INTEREST_INCOME''',
    'balance',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"}]',
    '银行各项资产利息收入总额（仅时间维度）',
    0, 'system', NOW(), NOW(), 1
);

-- L0-08: 手续费收入（时间+机构维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type, aggregation_params,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'FEE_INCOME', '手续费收入', 0, 'BASE',
    'fact_daily_balance', 'SUM', 'trans_type = ''FEE_INCOME''',
    'balance',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"},{"dim_field_code":"org_id","dim_table_code":"dim_organization","dimension_type":"organization","priority":2,"dim_source":"MANUAL"}]',
    '银行各项业务手续费收入（时间+机构维度）',
    0, 'system', NOW(), NOW(), 1
);

-- L0-09: 利息支出（仅时间维度）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    fact_table_code, aggregation_type, aggregation_params,
    metric_field_code, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'INTEREST_EXPENSE', '利息支出', 0, 'BASE',
    'fact_daily_balance', 'SUM', 'trans_type = ''INTEREST_EXPENSE''',
    'balance',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"}]',
    '银行各项负债利息支出总额（仅时间维度）',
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
    'balance',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"MANUAL"},{"dim_field_code":"customer_id","dim_table_code":"dim_customer","dimension_type":"customer","priority":2,"dim_source":"MANUAL"}]',
    '不良贷款余额（时间+客户维度）',
    0, 'system', NOW(), NOW(), 1
);

-- ====================================================================
-- L1 复合指标（10个）- 重新设计
-- ====================================================================

-- L1-01: 存款余额同比（类型：同比指标，使用同一指标2次）
-- 说明：使用DAILY_DEPOSIT_BAL 2次，本期 vs 去年同期
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'DEPOSIT_YOY_GROWTH', '存款余额同比', 1, 'COMPOUND',
    '[{"base_metric_code":"DAILY_DEPOSIT_BAL","component_alias":"CURRENT"},{"base_metric_code":"DAILY_DEPOSIT_BAL","component_alias":"LAST_YEAR","time_shift_type":"LAST_YEAR"}]',
    '((CURRENT - NULLIF(LAST_YEAR, 0)) / NULLIF(LAST_YEAR, 0)) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '存款余额同比增长率 = (本期 - 去年同期) / 去年同期 * 100',
    0, 'system', NOW(), NOW(), 1
);

-- L1-02: 贷款余额同比（类型：同比指标，使用同一指标2次）
-- 说明：使用TOTAL_LOAN_BAL 2次，本期 vs 去年同期
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'LOAN_YOY_GROWTH', '贷款余额同比', 1, 'COMPOUND',
    '[{"base_metric_code":"TOTAL_LOAN_BAL","component_alias":"CURRENT"},{"base_metric_code":"TOTAL_LOAN_BAL","component_alias":"LAST_YEAR"}]',
    '((CURRENT - NULLIF(LAST_YEAR, 0)) / NULLIF(LAST_YEAR, 0)) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '贷款余额同比增长率 = (本期 - 去年同期) / 去年同期 * 100',
    0, 'system', NOW(), NOW(), 1
);

-- L1-03: 净利息收入（类型：3指标复合）
-- 说明：使用利息收入、利息支出2个指标
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'NET_INTEREST_INCOME', '净利息收入', 1, 'COMPOUND',
    '[{"base_metric_code":"INTEREST_INCOME","component_alias":"INCOME"},{"base_metric_code":"INTEREST_EXPENSE","component_alias":"EXPENSE"}]',
    'INCOME - EXPENSE',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '净利息收入 = 利息收入 - 利息支出',
    0, 'system', NOW(), NOW(), 1
);

-- L1-04: 息差（类型：4指标复合）
-- 说明：使用利息收入、利息支出、存款余额、贷款余额4个指标
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'INTEREST_SPREAD', '息差', 1, 'COMPOUND',
    '[{"base_metric_code":"INTEREST_INCOME","component_alias":"INCOME"},{"base_metric_code":"INTEREST_EXPENSE","component_alias":"EXPENSE"},{"base_metric_code":"DAILY_DEPOSIT_BAL","component_alias":"DEPOSIT"},{"base_metric_code":"TOTAL_LOAN_BAL","component_alias":"LOAN"}]',
    '((INCOME - EXPENSE) / NULLIF((DEPOSIT + LOAN) / 2, 0)) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '息差 = 净利息收入 / 平均生息资产 * 100',
    0, 'system', NOW(), NOW(), 1
);

-- L1-05: 存款结构比（类型：维度继承验证 - 仅时间 vs 时间+客户）
-- 说明：DAILY_DEPOSIT_BAL（仅时间）+ CURRENT_ACCOUNT_BAL（时间+客户）
-- 共性维度：data_date（时间）
-- 非共性维度：customer_id（仅CURRENT_ACCOUNT_BAL有）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'DEPOSIT_STRUCT_RATIO', '存款结构比', 1, 'COMPOUND',
    '[{"base_metric_code":"CURRENT_ACCOUNT_BAL","component_alias":"CURRENT"},{"base_metric_code":"DAILY_DEPOSIT_BAL","component_alias":"TOTAL"}]',
    '(CURRENT / NULLIF(TOTAL, 0)) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '活期存款占存款总额比例 = CURRENT_ACCOUNT_BAL(按客户) / DAILY_DEPOSIT_BAL(总计) * 100。共性维度: data_date; 非共性维度: customer_id将被汇总忽略',
    0, 'system', NOW(), NOW(), 1
);

-- L1-06: 贷款结构比（类型：维度继承验证 - 仅时间 vs 时间+客户 vs 时间+产品）
-- 说明：TOTAL_LOAN_BAL（仅时间）+ CORP_LOAN_BAL（时间+客户）+ RETAIL_LOAN_BAL（时间+产品）
-- 共性维度：data_date（时间）
-- 非共性维度：customer_id（CORP_LOAN_BAL有）、product_id（RETAIL_LOAN_BAL有）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'LOAN_STRUCT_RATIO', '贷款结构比', 1, 'COMPOUND',
    '[{"base_metric_code":"CORP_LOAN_BAL","component_alias":"CORP"},{"base_metric_code":"RETAIL_LOAN_BAL","component_alias":"RETAIL"},{"base_metric_code":"TOTAL_LOAN_BAL","component_alias":"TOTAL"}]',
    '(CORP + RETAIL) / NULLIF(TOTAL, 0) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '对公零售贷款占比 = (CORP_LOAN_BAL + RETAIL_LOAN_BAL) / TOTAL_LOAN_BAL * 100。共性维度: data_date; 非共性维度: customer_id, product_id将被汇总忽略',
    0, 'system', NOW(), NOW(), 1
);

-- L1-07: 收入贡献率（类型：维度继承验证 - 仅时间 vs 时间+机构）
-- 说明：INTEREST_INCOME（仅时间）+ FEE_INCOME（时间+机构）
-- 共性维度：data_date（时间）
-- 非共性维度：org_id（仅FEE_INCOME有）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'FEE_INCOME_RATIO', '手续费收入贡献率', 1, 'COMPOUND',
    '[{"base_metric_code":"FEE_INCOME","component_alias":"FEE"},{"base_metric_code":"INTEREST_INCOME","component_alias":"INTEREST"}]',
    '(FEE / NULLIF((FEE + INTEREST), 0)) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '手续费收入占收入总额比例 = FEE_INCOME / (FEE_INCOME + INTEREST_INCOME) * 100。共性维度: data_date; 非共性维度: org_id将被汇总忽略',
    0, 'system', NOW(), NOW(), 1
);

-- L1-08: 不良贷款率（类型：2指标复合，不同维度）
-- 说明：NPL_BALANCE（时间+客户）+ TOTAL_LOAN_BAL（仅时间）
-- 共性维度：data_date（时间）
-- 非共性维度：customer_id（仅NPL_BALANCE有）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'NPL_RATIO', '不良贷款率', 1, 'COMPOUND',
    '[{"base_metric_code":"NPL_BALANCE","component_alias":"NPL"},{"base_metric_code":"TOTAL_LOAN_BAL","component_alias":"TOTAL"}]',
    '(NPL / NULLIF(TOTAL, 0)) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '不良贷款率 = NPL_BALANCE / TOTAL_LOAN_BAL * 100。共性维度: data_date; 非共性维度: customer_id将被汇总忽略',
    0, 'system', NOW(), NOW(), 1
);

-- L1-09: 存贷比（类型：2指标复合，仅时间维度）
-- 说明：TOTAL_LOAN_BAL + DAILY_DEPOSIT_BAL，都是仅时间维度
-- 共性维度：data_date（时间）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'LOAN_DEPOSIT_RATIO', '存贷比', 1, 'COMPOUND',
    '[{"base_metric_code":"TOTAL_LOAN_BAL","component_alias":"LOAN"},{"base_metric_code":"DAILY_DEPOSIT_BAL","component_alias":"DEPOSIT"}]',
    '(LOAN / NULLIF(DEPOSIT, 0)) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '存贷比 = 贷款总额 / 存款总额 * 100。共性维度: data_date; 无非共性维度',
    0, 'system', NOW(), NOW(), 1
);

-- L1-10: 综合收益率（类型：3指标复合，混合维度）
-- 说明：INTEREST_INCOME（仅时间）+ FEE_INCOME（时间+机构）+ TOTAL_LOAN_BAL（仅时间）
-- 共性维度：data_date（时间）
-- 非共性维度：org_id（仅FEE_INCOME有）
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_level, metric_type,
    components, formula_expression, dimensions, description, is_deleted, created_by, created_time, updated_time, is_active
) VALUES (
    'TOTAL_YIELD_RATIO', '综合收益率', 1, 'COMPOUND',
    '[{"base_metric_code":"INTEREST_INCOME","component_alias":"INTEREST"},{"base_metric_code":"FEE_INCOME","component_alias":"FEE"},{"base_metric_code":"TOTAL_LOAN_BAL","component_alias":"LOAN"}]',
    '((INTEREST + FEE) / NULLIF(LOAN, 0)) * 100',
    '[{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"time","priority":1,"dim_source":"AUTO"}]',
    '综合收益率 = (利息收入 + 手续费收入) / 贷款总额 * 100。共性维度: data_date; 非共性维度: org_id将被汇总忽略',
    0, 'system', NOW(), NOW(), 1
);

-- ====================================================================
-- 验证数据
-- ====================================================================
SELECT '=== L0 基础指标 ===' AS info;
SELECT metric_code, metric_name, metric_level, metric_type,
       fact_table_code, metric_field_code,
       JSON_LENGTH(dimensions) as dim_count,
       dimensions
FROM metric_base_info
WHERE metric_level = 0 AND is_deleted = 0
ORDER BY metric_code;

SELECT '=== L1 复合指标 ===' AS info;
SELECT metric_code, metric_name, metric_level, metric_type,
       JSON_LENGTH(components) as component_count,
       JSON_LENGTH(dimensions) as dim_count,
       components,
       description
FROM metric_base_info
WHERE metric_level = 1 AND is_deleted = 0
ORDER BY metric_code;

SELECT '=== 总计 ===' AS info;
SELECT metric_level, COUNT(*) as count
FROM metric_base_info
WHERE is_deleted = 0
GROUP BY metric_level
ORDER BY metric_level;

SELECT '=== 维度分析 ===' AS info;
SELECT
    metric_code,
    metric_name,
    -- 提取维度信息
    SUBSTRING_INDEX(SUBSTRING_INDEX(dimensions, '"dim_field_code":"', -1), '"', 1) as primary_dim,
    JSON_LENGTH(dimensions) as dim_count,
    CASE
        WHEN JSON_LENGTH(dimensions) = 1 THEN '仅时间'
        WHEN JSON_SEARCH(dimensions, 'one', 'customer_id') IS NOT NULL THEN '时间+客户'
        WHEN JSON_SEARCH(dimensions, 'one', 'product_id') IS NOT NULL THEN '时间+产品'
        WHEN JSON_SEARCH(dimensions, 'one', 'org_id') IS NOT NULL THEN '时间+机构'
        ELSE '其他'
    END as dim_type
FROM metric_base_info
WHERE is_deleted = 0
ORDER BY metric_level, metric_code;
