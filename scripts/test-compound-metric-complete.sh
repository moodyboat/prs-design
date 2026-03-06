#!/bin/bash

echo "=============================================="
echo "复合指标完整测试流程"
echo "配置 -> SQL生成 -> 数据库验证"
echo "=============================================="
echo ""

BASE_URL="http://localhost:21050"

# 重启后端
pkill -f "spring-boot:run" 2>/dev/null
sleep 3
mvn spring-boot:run > /tmp/backend.log 2>&1 &
echo "后端服务启动中..."
sleep 20

# 等待后端启动
for i in {1..30}; do
    if curl -s "$BASE_URL/v1/dimension/table/list" -X POST -H "Content-Type: application/json" -d '{"current":1,"size":1}' 2>/dev/null | grep -q "records"; then
        echo "✅ 后端服务已启动"
        break
    fi
    sleep 2
done

echo ""
echo "=== 步骤1: 查询现有配置 ==="
echo ""

curl -s -X POST "$BASE_URL/api/v1/temp/query-existing-config" \
  -H "Content-Type: application/json" \
  -d '{}' | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if not data.get('success'):
        print('  ⚠️  查询失败')
        print(f'  错误: {data.get(\"error\")}')
        sys.exit(0)

    compound_metrics = data.get('compoundMetrics', [])
    components = data.get('components', [])
    dimensions = data.get('dimensions', [])

    print(f'  复合指标数量: {len(compound_metrics)}')
    if len(compound_metrics) > 0:
        for m in compound_metrics[:3]:
            print(f'    - {m.get(\"metric_name\")} ({m.get(\"metric_code\")})')

    print(f'  组件关系数量: {len(components)}')
    if len(components) > 0:
        for c in components[:3]:
            print(f'    - 复合: {c.get(\"compound_metric_code\")}, 基础: {c.get(\"base_metric_code\")}, 别名: {c.get(\"component_alias\")}')

    print(f'  维度关系数量: {len(dimensions)}')
    if len(dimensions) > 0:
        for d in dimensions[:3]:
            print(f'    - 指标: {d.get(\"metric_code\")}, 维度: {d.get(\"dim_field_code\")}')

    # 判断是否需要创建测试数据
    if len(components) == 0:
        print('')
        print('  ⚠️  没有组件关系数据，需要创建测试复合指标')
    else:
        print('')
        print('  ✅ 已有组件关系数据，可以测试SQL生成')

except Exception as e:
    print(f'  错误: {e}')
"

echo ""
echo "=== 步骤2: 创建测试复合指标（简化版，不使用metric_alias字段）==="
echo ""

curl -s -X POST "$BASE_URL/api/v1/temp/create-simple-compound" \
  -H "Content-Type: application/json" \
  -d '{}' | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if data.get('success'):
        print('✅ 测试复合指标创建成功')
        print(f'  复合指标ID: {data.get(\"compoundMetricId\")}')
        print(f'  组件数量: {data.get(\"componentCount\")}')
        print(f'  维度数量: {data.get(\"dimensionCount\")}')
    else:
        print(f'❌ 创建失败: {data.get(\"error\")}')
except Exception as e:
    print(f'错误: {e}')
"

echo ""
sleep 2
echo "=== 步骤3: 测试SQL生成 ==="
echo ""

curl -s -X POST "$BASE_URL/v1/metric/script/auto-generate/TEST_BALANCE_GROWTH" | python3 -c "
import sys
script = sys.stdin.read()
print('生成的SQL:')
print('='*60)
print(script)
print('='*60)
echo('')

# 分析SQL结构
if 'FROM fact_daily_balance' in script:
    print('✅ 从事实表查询（fact_daily_balance）')
elif 'FROM metric_calc_result' in script:
    print('❌ 从metric_calc_result查询（不符合设计）')
else:
    print('⚠️  无法确定数据来源')

if 'JOIN (' in script:
    print('✅ 使用JOIN（符合设计）')
elif 'LEFT JOIN' in script:
    print('❌ 使用LEFT JOIN（不符合设计）')
else:
    print('⚠️  无法确定JOIN类型')

if 'M1.' in script or 'M2.' in script:
    print('✅ 使用子查询别名（M1, M2）')
else:
    print('⚠️  未使用子查询别名')
"

echo ""
echo "=============================================="
echo "测试完成"
echo "=============================================="
