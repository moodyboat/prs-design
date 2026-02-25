#!/bin/bash
# ========================================
# 基于系统API的完整指标定义流程
# ========================================

set -e

API_BASE="http://localhost:21050/v1"
HEADERS="Content-Type: application/json"

echo "=========================================="
echo "基于系统API的完整指标定义流程"
echo "=========================================="
echo ""

# Step 1: 配置数据源
echo "=========================================="
echo "Step 1: 配置数据源"
echo "=========================================="

curl -s -X POST "${API_BASE}/datasource" \
-H "${HEADERS}" \
-d '{
  "sourceName": "本地ADS数据库",
  "sourceType": "MYSQL",
  "host": "localhost",
  "port": 3306,
  "databaseName": "ads",
  "username": "root",
  "passwordEncrypted": "900110",
  "isActive": 1,
  "createdBy": "admin"
}' | python3 -m json.tool 2>/dev/null || echo "数据源已存在"

echo ""
echo "按Enter继续..."
read -r

# Step 2: 配置客户维度表
echo "=========================================="
echo "Step 2: 配置客户维度表"
echo "=========================================="

curl -s -X POST "${API_BASE}/dimension/table" \
-H "${HEADERS}" \
-d '{
  "tableCode": "dim_customer_api",
  "tableName": "dim_customer",
  "tableType": "customized",
  "tableComment": "客户维度表(API创建)",
  "isActive": 1,
  "createdBy": "admin"
}' | python3 -m json.tool 2>/dev/null || echo "维度表已存在"

# 配置客户维度字段
curl -s -X POST "${API_BASE}/dimension/field/batch" \
-H "${HEADERS}" \
-d '[
  {"tableCode":"dim_customer_api","fieldCode":"dim_customer_id","columnName":"customer_id","fieldType":"BIGINT","fieldComment":"客户ID","isPrimaryKey":1,"isActive":1,"createdBy":"admin"},
  {"tableCode":"dim_customer_api","fieldCode":"dim_customer_name","columnName":"customer_name","fieldType":"VARCHAR(100)","fieldComment":"客户名称","isPrimaryKey":0,"isActive":1,"createdBy":"admin"}
]' | python3 -m json.tool 2>/dev/null || echo "字段已存在"

echo ""
echo "按Enter继续..."
read -r

# Step 3: 配置币种维度表
echo "=========================================="
echo "Step 3: 配置币种维度表"
echo "=========================================="

curl -s -X POST "${API_BASE}/dimension/table" \
-H "${HEADERS}" \
-d '{
  "tableCode": "dim_currency_api",
  "tableName": "dim_currency",
  "tableType": "default",
  "tableComment": "币种维度表(API创建)",
  "isActive": 1,
  "createdBy": "admin"
}' | python3 -m json.tool 2>/dev/null || echo "维度表已存在"

curl -s -X POST "${API_BASE}/dimension/field/batch" \
-H "${HEADERS}" \
-d '[
  {"tableCode":"dim_currency_api","fieldCode":"dim_currency_code","columnName":"currency_code","fieldType":"VARCHAR(10)","fieldComment":"币种代码","isPrimaryKey":1,"isActive":1,"createdBy":"admin"}
]' | python3 -m json.tool 2>/dev/null || echo "字段已存在"

echo ""
echo "按Enter继续..."
read -r

# Step 4: 配置日期维度表
echo "=========================================="
echo "Step 4: 配置日期维度表"
echo "=========================================="

curl -s -X POST "${API_BASE}/dimension/table" \
-H "${HEADERS}" \
-d '{
  "tableCode": "dim_date_api",
  "tableName": "dim_date",
  "tableType": "default",
  "tableComment": "日期维度表(API创建)",
  "isActive": 1,
  "createdBy": "admin"
}' | python3 -m json.tool 2>/dev/null || echo "维度表已存在"

curl -s -X POST "${API_BASE}/dimension/field/batch" \
-H "${HEADERS}" \
-d '[
  {"tableCode":"dim_date_api","fieldCode":"dim_date_date","columnName":"date_value","fieldType":"DATE","fieldComment":"数据日期","isPrimaryKey":0,"isActive":1,"createdBy":"admin"}
]' | python3 -m json.tool 2>/dev/null || echo "字段已存在"

echo ""
echo "按Enter继续..."
read -r

# Step 5: 配置贷款明细事实表
echo "=========================================="
echo "Step 5: 配置贷款明细事实表"
echo "=========================================="

curl -s -X POST "${API_BASE}/data/table" \
-H "${HEADERS}" \
-d '{
  "tableCode": "fact_loan_detail_api",
  "tableName": "fact_loan_detail",
  "tableComment": "贷款明细事实表(API创建)",
  "isActive": 1,
  "createdBy": "admin"
}' | python3 -m json.tool 2>/dev/null || echo "事实表已存在"

# 配置事实表字段
curl -s -X POST "${API_BASE}/data/field/batch" \
-H "${HEADERS}" \
-d '[
  {"tableCode":"fact_loan_detail_api","fieldCode":"fact_loan_date","fieldAlias":"贷款日期","columnName":"loan_date","fieldType":"DATE","fieldUsage":"dimension","dimensionFieldCode":"dim_date_date","displayOrder":1,"isActive":1,"createdBy":"admin"},
  {"tableCode":"fact_loan_detail_api","fieldCode":"fact_loan_customer","fieldAlias":"客户ID","columnName":"customer_id","fieldType":"BIGINT","fieldUsage":"dimension","dimensionFieldCode":"dim_customer_id","displayOrder":2,"isActive":1,"createdBy":"admin"},
  {"tableCode":"fact_loan_detail_api","fieldCode":"fact_loan_currency","fieldAlias":"币种","columnName":"currency","fieldType":"VARCHAR(10)","fieldUsage":"dimension","dimensionFieldCode":"dim_currency_code","displayOrder":3,"isActive":1,"createdBy":"admin"},
  {"tableCode":"fact_loan_detail_api","fieldCode":"fact_loan_balance","fieldAlias":"贷款余额","columnName":"balance","fieldType":"DECIMAL(18,2)","fieldUsage":"fact","displayOrder":4,"isActive":1,"createdBy":"admin"}
]' | python3 -m json.tool 2>/dev/null || echo "字段已存在"

echo ""
echo "按Enter继续..."
read -r

# Step 6: 配置维度关联关系
echo "=========================================="
echo "Step 6: 配置维度关联关系"
echo "=========================================="

curl -s -X POST "${API_BASE}/dimension/relation" \
-H "${HEADERS}" \
-d '{
  "factTableCode": "fact_loan_detail_api",
  "dimTableCode": "dim_customer_api",
  "joinType": "LEFT",
  "joinCondition": "{\"fact_field\":\"customer_id\",\"dim_field\":\"customer_id\"}",
  "joinOrder": 1,
  "createdBy": "admin"
}' | python3 -m json.tool 2>/dev/null || echo "关联已存在"

curl -s -X POST "${API_BASE}/dimension/relation" \
-H "${HEADERS}" \
-d '{
  "factTableCode": "fact_loan_detail_api",
  "dimTableCode": "dim_currency_api",
  "joinType": "LEFT",
  "joinCondition": "{\"fact_field\":\"currency\",\"dim_field\":\"currency_code\"}",
  "joinOrder": 2,
  "createdBy": "admin"
}' | python3 -m json.tool 2>/dev/null || echo "关联已存在"

curl -s -X POST "${API_BASE}/dimension/relation" \
-H "${HEADERS}" \
-d '{
  "factTableCode": "fact_loan_detail_api",
  "dimTableCode": "dim_date_api",
  "joinType": "LEFT",
  "joinCondition": "{\"fact_field\":\"loan_date\",\"dim_field\":\"date_value\"}",
  "joinOrder": 3,
  "createdBy": "admin"
}' | python3 -m json.tool 2>/dev/null || echo "关联已存在"

echo ""
echo "按Enter继续..."
read -r

# Step 7: 创建L0基础指标
echo "=========================================="
echo "Step 7: 创建L0基础指标 - 贷款余额"
echo "=========================================="

curl -s -X POST "${API_BASE}/metric/base" \
-H "${HEADERS}" \
-d '{
  "metricCode": "M_LOAN_BALANCE_API",
  "metricName": "贷款余额(API)",
  "metricLevel": 0,
  "metricType": "BASE",
  "factTableCode": "fact_loan_detail_api",
  "metricFieldCode": "fact_loan_balance",
  "aggregationType": "SUM",
  "dimensions": "[{\"dimension_type\":\"NORMAL\",\"dim_table_code\":\"dim_customer_api\",\"dim_field_code\":\"dim_customer_id\",\"priority\":1},{\"dimension_type\":\"NORMAL\",\"dim_table_code\":\"dim_currency_api\",\"dim_field_code\":\"dim_currency_code\",\"priority\":2},{\"dimension_type\":\"TIME\",\"dim_table_code\":\"dim_date_api\",\"dim_field_code\":\"dim_date_date\",\"priority\":3}]",
  "description": "贷款余额指标(API创建)",
  "createdBy": "admin"
}' | python3 -m json.tool 2>/dev/null || echo "指标已存在"

echo ""
echo "按Enter继续..."
read -r

# Step 8: 生成L0指标SQL
echo "=========================================="
echo "Step 8: 生成L0指标SQL"
echo "=========================================="

curl -s "${API_BASE}/metric/base/generate-sql/M_LOAN_BALANCE_API" 2>&1

echo ""
echo ""
echo "按Enter继续..."
read -r

# Step 9: 创建L1复合指标
echo "=========================================="
echo "Step 9: 创建L1复合指标 - 贷款环比增长率"
echo "=========================================="

curl -s -X POST "${API_BASE}/metric/base" \
-H "${HEADERS}" \
-d '{
  "metricCode": "M_LOAN_BALANCE_GROWTH_API",
  "metricName": "贷款环比增长率(API)",
  "metricLevel": 1,
  "metricType": "COMPOUND",
  "formulaExpression": "M_CURRENT / M_PREVIOUS",
  "components": "[{\"base_metric_code\":\"M_LOAN_BALANCE_API\",\"component_alias\":\"M_CURRENT\",\"time_shift_type\":\"CURRENT_MONTH\",\"display_order\":0},{\"base_metric_code\":\"M_LOAN_BALANCE_API\",\"component_alias\":\"M_PREVIOUS\",\"time_shift_type\":\"PREVIOUS_MONTH\",\"display_order\":1}]",
  "dimensions": "[{\"dimension_type\":\"NORMAL\",\"dim_table_code\":\"dim_customer_api\",\"dim_field_code\":\"dim_customer_id\",\"priority\":1},{\"dimension_type\":\"NORMAL\",\"dim_table_code\":\"dim_currency_api\",\"dim_field_code\":\"dim_currency_code\",\"priority\":2}]",
  "description": "贷款余额环比增长率(API创建)",
  "createdBy": "admin"
}' | python3 -m json.tool 2>/dev/null || echo "指标已存在"

echo ""
echo "按Enter继续..."
read -r

# Step 10: 生成L1指标SQL
echo "=========================================="
echo "Step 10: 生成L1复合指标SQL"
echo "=========================================="

curl -s "${API_BASE}/metric/base/generate-sql/M_LOAN_BALANCE_GROWTH_API" 2>&1

echo ""
echo ""
echo "=========================================="
echo "🎉 所有步骤完成！"
echo "=========================================="
echo ""
echo "验证命令："
echo "1. 查询指标列表："
echo "   curl -X POST ${API_BASE}/metric/base/list -H '${HEADERS}' -d '{\"current\":1,\"size\":10}' | python3 -m json.tool"
echo ""
echo "2. 生成L0 SQL："
echo "   curl ${API_BASE}/metric/base/generate-sql/M_LOAN_BALANCE_API"
echo ""
echo "3. 生成L1 SQL："
echo "   curl ${API_BASE}/metric/base/generate-sql/M_LOAN_BALANCE_GROWTH_API"
