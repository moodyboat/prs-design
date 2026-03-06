#!/bin/bash

echo "==================================="
echo "完整业务流程验证测试"
echo "从事实表字段配置到指标查询"
echo "==================================="
echo ""

BASE_URL="http://localhost:21050"

# 步骤1: 创建事实表字段
echo "=== 步骤1: 创建事实表字段 ==="
echo "为 fact_daily_balance 表创建字段"

# 创建 balance 字段 (度量)
FIELD_RESPONSE=$(curl -s -X POST "$BASE_URL/v1/data-table/field" \
  -H "Content-Type: application/json" \
  -d '{
    "tableCode": "fact_daily_balance",
    "fieldCode": "balance",
    "columnName": "balance",
    "fieldAlias": "余额",
    "fieldUsage": "MEASURE",
    "dataType": "DECIMAL",
    "fieldLength": 18,
    "fieldScale": 2,
    "isEnable": 1,
    "isActive": 1
  }')

echo "$FIELD_RESPONSE" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if data is True or data == 'true' or data.get('success') == True or data == True:
        print('  ✅ balance 字段创建成功')
    else:
        print(f'  响应: {data}')
except Exception as e:
    print(f'  ⚠️  可能已存在或错误: {e}')
"

# 创建 data_date 字段 (维度)
FIELD_RESPONSE=$(curl -s -X POST "$BASE_URL/v1/data-table/field" \
  -H "Content-Type: application/json" \
  -d '{
    "tableCode": "fact_daily_balance",
    "fieldCode": "data_date",
    "columnName": "data_date",
    "fieldAlias": "数据日期",
    "fieldUsage": "DIMENSION",
    "dataType": "DATE",
    "isEnable": 1,
    "isActive": 1
  }')

echo "$FIELD_RESPONSE" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if data is True or data == 'true' or data.get('success') == True or data == True:
        print('  ✅ data_date 字段创建成功')
    else:
        print(f'  响应: {data}')
except Exception as e:
    print(f'  ⚠️  可能已存在或错误: {e}')
"

echo ""
echo "=== 步骤2: 验证字段创建 ==="
curl -s -X POST "$BASE_URL/v1/data-table/field/list" \
  -H "Content-Type: application/json" \
  -d '{
    "tableCode": "fact_daily_balance",
    "current": 1,
    "size": 10
  }' | python3 -c "
import sys, json
data = json.load(sys.stdin)
records = data.get('records', [])
print(f'  fact_daily_balance 字段数量: {len(records)}')
if len(records) > 0:
    for r in records:
        field_code = r.get('fieldCode', 'N/A')
        field_usage = r.get('fieldUsage', 'N/A')
        print(f'    - {field_code} ({field_usage})')
else:
    print('  ⚠️  没有配置字段')
"

echo ""
echo "=== 步骤3: 创建基础指标 ==="
METRIC_RESPONSE=$(curl -s -X POST "$BASE_URL/v1/metric/base" \
  -H "Content-Type: application/json" \
  -d '{
    "metricCode": "test_daily_balance",
    "metricName": "日均存款余额_完整测试",
    "metricAlias": "日均存款余额",
    "metricLevel": 0,
    "metricType": "BASE",
    "factTableCode": "fact_daily_balance",
    "metricFieldCode": "balance",
    "aggregationType": "AVG",
    "metricUnit": "元",
    "dataDateType": "DAY",
    "description": "完整流程测试指标"
  }')

echo "$METRIC_RESPONSE" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if data is True or data == 'true' or data.get('success') == True or data == True:
        print('  ✅ 指标创建成功')
    else:
        print(f'  ⚠️  响应: {data}')
except Exception as e:
    print(f'  错误: {e}')
"

echo ""
sleep 2
echo "=== 步骤4: 生成SQL脚本 ==="
SCRIPT_RESPONSE=$(curl -s -X POST "$BASE_URL/v1/metric/script/auto-generate/test_daily_balance")

echo "$SCRIPT_RESPONSE" | python3 -c "
import sys
script_content = sys.stdin.read()
if script_content and 'AVG' in script_content and 'SELECT' in script_content:
    print('  ✅ SQL脚本生成成功')
    print(f'  脚本内容:')
    print('  ' + script_content)
elif '字段映射缓存为空' in script_content:
    print('  ❌ 脚本生成失败: 字段映射缓存为空')
    print('  这意味着事实表字段没有正确配置或缓存未建立')
else:
    print(f'  ⚠️  脚本内容:')
    print('  ' + script_content[:500])
"

echo ""
echo "=== 步骤5: 查询指标数据 ==="
QUERY_RESPONSE=$(curl -s -X POST "$BASE_URL/v1/metric/market/query-single" \
  -H "Content-Type: application/json" \
  -d '{
    "metricCode": "test_daily_balance",
    "current": 1,
    "size": 10,
    "dimensionFilters": {}
  }')

echo "$QUERY_RESPONSE" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if isinstance(data, dict) and 'records' in data:
        records = data.get('records', [])
        print(f'  ✅ 查询成功，返回 {len(records)} 条记录')
        if len(records) > 0:
            for i, r in enumerate(records[:3], 1):
                print(f'    {i}. {r}')
        else:
            print('  ⚠️  查询成功但无数据（可能是数据表中没有实际数据）')
    else:
        print(f'  响应: {str(data)[:500]}')
except Exception as e:
    print(f'  错误: {e}')
"

echo ""
echo "==================================="
echo "测试完成"
echo "==================================="
