#!/bin/bash

echo "==================================="
echo "配置复合指标组件关系并测试SQL生成"
echo "==================================="
echo ""

BASE_URL="http://localhost:21050"

# 步骤1: 创建新的复合指标
echo "=== 步骤1: 创建测试复合指标（环比增长率）==="
echo ""

METRIC_RESPONSE=$(curl -s -X POST "$BASE_URL/v1/metric/compound" \
  -H "Content-Type: application/json" \
  -d '{
    "metricCode": "TEST_MOM_GROWTH",
    "metricName": "存款环比增长率测试",
    "metricAlias": "存款环比增长率",
    "metricLevel": 1,
    "metricType": "COMPOUND",
    "formulaExpression": "((M1 - M2) / M2) * 100",
    "metricUnit": "%",
    "dataDateType": "MONTH",
    "description": "测试复合指标SQL生成功能",
    "components": [
      {
        "baseMetricCode": "test_daily_balance",
        "componentAlias": "M1",
        "timeShiftType": "CURRENT",
        "displayOrder": 1
      },
      {
        "baseMetricCode": "test_daily_balance",
        "componentAlias": "M2",
        "timeShiftType": "LAST_MONTH",
        "displayOrder": 2
      }
    ]
  }')

echo "$METRIC_RESPONSE" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if data is True or data == 'true' or data.get('success') == True:
        print('  ✅ 复合指标创建成功')
    elif data.get('id'):
        print(f'  ✅ 复合指标创建成功，ID: {data.get(\"id\")}')
    else:
        print(f'  ⚠️  响应: {data}')
except Exception as e:
    print(f'  ⚠️  响应解析: {e}')
    # 打印原始响应用于调试
    import sys
    print(f'  原始响应: {sys.stdin.read()}')
"

echo ""
sleep 2

# 步骤2: 查询新创建的复合指标ID
echo "=== 步骤2: 查询复合指标ID ==="
echo ""

curl -s -X POST "$BASE_URL/v1/metric/market/list" \
  -H "Content-Type: application/json" \
  -d '{
    "keyword": "TEST_MOM_GROWTH",
    "current": 1,
    "size": 1
  }' | python3 -c "
import sys, json
data = json.load(sys.stdin)
records = data.get('records', [])
if len(records) > 0:
    r = records[0]
    print(f'  复合指标ID: {r.get(\"id\")}')
    print(f'  编码: {r.get(\"metricCode\")}')
    print(f'  名称: {r.get(\"metricName\")}')
    # 保存ID到文件供后续使用
    with open('/tmp/compound_metric_id.txt', 'w') as f:
        f.write(str(r.get('id')))
    print('  ✅ ID已保存到 /tmp/compound_metric_id.txt')
else:
    print('  ❌ 未找到复合指标')
"

echo ""
sleep 1

# 步骤3: 手动配置组件关系到数据库
echo "=== 步骤3: 配置组件关系到数据库 ==="
echo "注意: 这一步应该通过前端或API完成，这里使用SQL直接插入用于测试"
echo ""

COMPOUND_METRIC_ID=$(cat /tmp/compound_metric_id.txt 2>/dev/null || echo "")
BASE_METRIC_ID=$(curl -s -X POST "$BASE_URL/v1/metric/market/list" \
  -H "Content-Type: application/json" \
  -d '{
    "keyword": "test_daily_balance",
    "current": 1,
    "size": 1
  }' | python3 -c "
import sys, json
data = json.load(sys.stdin)
records = data.get('records', [])
if len(records) > 0:
    print(records[0].get('id'), end='')
")

if [ -z "$COMPOUND_METRIC_ID" ] || [ "$COMPOUND_METRIC_ID" = "null" ]; then
    echo "  ❌ 无法获取复合指标ID"
    exit 1
fi

echo "  复合指标ID: $COMPOUND_METRIC_ID"
echo "  基础指标ID: $BASE_METRIC_ID"

# 使用TempInitController添加组件关系
echo ""
echo "调用API配置组件关系..."

curl -s -X POST "$BASE_URL/api/v1/temp/config-compound-components" \
  -H "Content-Type: application/json" \
  -d "{
    \"compoundMetricId\": $COMPOUND_METRIC_ID,
    \"compoundMetricCode\": \"TEST_MOM_GROWTH\",
    \"components\": [
      {
        \"baseMetricId\": $BASE_METRIC_ID,
        \"baseMetricCode\": \"test_daily_balance\",
        \"componentAlias\": \"M1\",
        \"timeShiftType\": \"CURRENT\",
        \"displayOrder\": 1
      },
      {
        \"baseMetricId\": $BASE_METRIC_ID,
        \"baseMetricCode\": \"test_daily_balance\",
        \"componentAlias\": \"M2\",
        \"timeShiftType\": \"LAST_MONTH\",
        \"displayOrder\": 2
      }
    ]
  }" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if data.get('success'):
        print('  ✅ 组件关系配置成功')
    else:
        error = data.get('error', '未知错误')
        print(f'  ❌ 配置失败: {error}')
        print(f'  完整响应: {data}')
except Exception as e:
    print(f'  ⚠️  API可能不存在，尝试直接插入数据库...')
    # 如果API不存在，输出SQL供手动执行
    print(f'  提示: 请手动执行以下SQL')
"

echo ""
sleep 2

# 步骤4: 配置公共维度
echo "=== 步骤4: 配置公共维度 ==="
echo ""

curl -s -X POST "$BASE_URL/api/v1/temp/config-compound-dimensions" \
  -H "Content-Type: application/json" \
  -d "{
    \"compoundMetricId\": $COMPOUND_METRIC_ID,
    \"compoundMetricCode\": \"TEST_MOM_GROWTH\",
    \"dimensions\": [
      {
        \"dimFieldCode\": \"data_date\",
        \"dimSource\": \"AUTO\",
        \"displayOrder\": 1
      }
    ]
  }" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if data.get('success'):
        print('  ✅ 公共维度配置成功')
    else:
        print(f'  响应: {data}')
except Exception as e:
    print(f'  ⚠️  API响应: {e}')
"

echo ""
echo "==================================="
echo "配置完成"
echo "==================================="
