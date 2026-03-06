#!/bin/bash

echo "==================================="
echo "基础指标和复合指标脚本生成与执行验证"
echo "==================================="
echo ""

BASE_URL="http://localhost:21050"
FRONT_URL="http://localhost:5175"

# 步骤1: 查询现有指标
echo "=== 步骤1: 查询现有基础指标 ==="
curl -s "$BASE_URL/v1/metric/market/list" \
  -H "Content-Type: application/json" \
  -d '{"current":1,"size":10}' | python3 -c "
import sys, json
data = json.load(sys.stdin)
records = data.get('records', [])
print(f'现有指标数量: {len(records)}')

for r in records[:5]:
    print(f\"  - {r.get('metricName')} ({r.get('metricLevel')}): {r.get('metricType')}\")
"

echo ""
echo "=== 步骤2: 创建测试基础指标 ==="
echo "创建一个简单的基础指标：日均余额"

# 创建基础指标
METRIC_RESPONSE=$(curl -s -X POST "$BASE_URL/v1/metric/base" \
  -H "Content-Type: application/json" \
  -d '{
    "metricCode": "daily_avg_balance_test",
    "metricName": "日均余额_测试",
    "metricAlias": "日均余额",
    "metricLevel": 0,
    "metricType": "BASE",
    "factTableCode": "fact_account",
    "metricFieldCode": "balance",
    "aggregationType": "AVG",
    "metricUnit": "元",
    "dataDateType": "DAY",
    "description": "测试基础指标脚本生成功能"
  }')

echo "$METRIC_RESPONSE" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if data is True or data == 'true' or data.get('success') == True:
        print('  ✅ 基础指标创建成功')
    else:
        print(f'  ❌ 创建失败')
        print(f'  错误信息: {data.get(\"message\", \"未知错误\")}')
except Exception as e:
    print(f'  ⚠️  响应解析错误: {e}')
"

echo ""
echo "=== 步骤3: 自动生成SQL脚本 ==="
sleep 2

# 自动生成脚本
SCRIPT_RESPONSE=$(curl -s -X POST "$BASE_URL/v1/metric/script/auto-generate/daily_avg_balance_test")

echo "$SCRIPT_RESPONSE" | python3 -c "
import sys, json
try:
    script_content = json.loads(json.dumps(sys.stdin.read()))
    if script_content and len(script_content) > 0:
        print('  ✅ 脚本生成成功')
        print(f'  脚本长度: {len(script_content)} 字符')
        print(f'\n  脚本内容:')
        print('  ' + script_content[:1000])
    else:
        print(f'  ⚠️  脚本内容为空')
except Exception as e:
    print(f'  ⚠️  脚本生成可能失败: {e}')
    print(f'  响应: {script_content[:500] if script_content else \"无响应\"}')
"

echo ""
echo "=== 步骤4: 执行SQL脚本 ==="
echo "准备执行生成的SQL脚本..."

# 模拟执行（实际需要在数据源数据库执行）
echo "  ⚠️  注意: 实际执行需要在对应的数据源数据库中执行"
echo "  ⚠️  当前数据源表: fact_account"
echo "  ⚠️  字段: balance (余额)"
echo "  ⚠️  聚合函数: AVG (平均值)"

echo ""
echo "=== 步骤4: 查询指标数据（模拟执行SQL脚本） ==="

# 查询指标数据
EXECUTE_RESPONSE=$(curl -s -X POST "$BASE_URL/v1/metric/market/query-single" \
  -H "Content-Type: application/json" \
  -d '{
    "metricCode": "daily_avg_balance_test",
    "current": 1,
    "size": 10,
    "dimensionFilters": {}
  }')

echo "$EXECUTE_RESPONSE" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if data and 'records' in data:
        records = data.get('records', [])
        print(f'  ✅ 查询成功，返回 {len(records)} 条记录')
        if len(records) > 0:
            print(f'\n  前3条数据:')
            for i, r in enumerate(records[:3], 1):
                print(f'    {i}. 日期: {r.get(\"data_date\", \"N/A\")}, 值: {r.get(\"value\", \"N/A\")}')
        else:
            print('  ⚠️  查询成功但无数据（可能是数据表中没有数据）')
    else:
        print(f'  ⚠️ 查询响应格式异常')
        print(f'  响应: {str(data)[:500]}')
except Exception as e:
    print(f'  ❌ 查询失败: {e}')
"

echo ""
echo "==================================="
echo "测试完成"
echo "==================================="
