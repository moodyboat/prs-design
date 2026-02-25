#!/bin/bash
# ========================================
# 贷款指标定义完整流程 - 一键执行脚本
# ========================================

set -e  # 遇到错误立即退出

DB_USER="root"
DB_PASS="900110"
DB_NAME="ads"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "=========================================="
echo "贷款指标定义完整流程"
echo "=========================================="
echo ""

# 检查MySQL连接
echo "检查MySQL连接..."
mysql -u "$DB_USER" -p"$DB_PASS" -e "SELECT 1" > /dev/null 2>&1 || {
    echo "❌ MySQL连接失败，请检查用户名和密码"
    exit 1
}
echo "✅ MySQL连接成功"
echo ""

# 执行各步骤
STEPS=(
    "step1-create-tables.sql:创建维度表和事实表"
    "step2-insert-metadata.sql:配置元数据（维度表、事实表、字段映射）"
    "step3-create-base-metric.sql:创建L0基础指标（贷款余额）"
    "step4-execute-base-metric.sql:执行L0指标计算"
    "step5-create-compound-metric.sql:创建L1复合指标（环比增长率）"
    "step6-execute-compound-metric.sql:执行L1指标计算"
)

for STEP_INFO in "${STEPS[@]}"; do
    IFS=':' read -r SCRIPT DESC <<< "$STEP_INFO"

    echo "=========================================="
    echo "执行: $DESC"
    echo "文件: $SCRIPT"
    echo "=========================================="

    mysql -u "$DB_USER" -p"$DB_PASS" "$DB_NAME" < "$SCRIPT_DIR/$SCRIPT" 2>&1 | tee "/tmp/loan-metric-$SCRIPT.log"

    if [ $? -eq 0 ]; then
        echo "✅ $DESC 完成"
    else
        echo "❌ $DESC 失败"
        exit 1
    fi

    echo ""
    echo "按Enter继续下一步，或Ctrl+C退出..."
    read -r
    echo ""
done

echo "=========================================="
echo "🎉 所有步骤执行完成！"
echo "=========================================="
echo ""
echo "最终验证结果："
echo ""

mysql -u "$DB_USER" -p"$DB_PASS" "$DB_NAME" << 'EOF'
SELECT '总数据量统计:' as type;
SELECT
    metric_level as layer,
    metric_code,
    data_date,
    COUNT(*) as record_count
FROM metric_calc_result
WHERE metric_code IN ('M_LOAN_BALANCE', 'M_LOAN_BALANCE_GROWTH')
  AND is_deleted = 0
GROUP BY metric_level, metric_code, data_date
ORDER BY layer, data_date, metric_code;

SELECT 'L1复合指标结果（环比增长率）:' as type;
SELECT
    JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
    JSON_EXTRACT(dimension_values, '$.currency') as currency,
    ROUND(metric_value * 100, 2) as growth_rate_percent
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE_GROWTH' AND data_date = '2024-02-15'
ORDER BY customer_id, currency;
EOF

echo ""
echo "完整日志已保存到: /tmp/loan-metric-*.log"
