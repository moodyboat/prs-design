-- ========================================
-- Phase 5: 复合指标定义 (L1) - 创建贷款环比增长率指标
-- ========================================

-- Step 5.1: 创建复合指标"贷款环比增长率"
INSERT INTO metric_base_info
(metric_code, metric_name, metric_level, metric_type, formula_expression, components, dimensions, description, created_by, created_time, is_deleted)
VALUES
('M_LOAN_BALANCE_GROWTH', '贷款环比增长率', 1, 'COMPOUND',
 'M_CURRENT / M_PREVIOUS',
 '[{"base_metric_code":"M_LOAN_BALANCE","component_alias":"M_CURRENT","time_shift_type":"CURRENT_MONTH"},{"base_metric_code":"M_LOAN_BALANCE","component_alias":"M_PREVIOUS","time_shift_type":"PREVIOUS_MONTH"}]',
 '["dim_customer_id","dim_currency_code"]',
 '贷款余额环比增长率 = 当期余额 / 上期余额', 'admin', NOW(), 0)
ON DUPLICATE KEY UPDATE
    formula_expression=VALUES(formula_expression),
    components=VALUES(components),
    dimensions=VALUES(dimensions),
    updated_by='admin',
    updated_time=NOW();

-- 验证复合指标配置
SELECT '复合指标定义:' as type;
SELECT
    metric_code,
    metric_name,
    metric_level,
    metric_type,
    formula_expression,
    components,
    dimensions
FROM metric_base_info
WHERE metric_code = 'M_LOAN_BALANCE_GROWTH' AND is_deleted = 0;
