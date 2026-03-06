#!/bin/bash

# 维度关联配置功能自动化测试脚本
# 测试日期: 2026-03-05

set -e

echo "=================================="
echo "维度关联配置功能自动化测试"
echo "=================================="
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 测试计数器
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

# 测试函数
test_api() {
    local test_name="$1"
    local url="$2"
    local data="$3"
    local expected_field="$4"
    local expected_value="$5"

    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    echo "测试 $TOTAL_TESTS: $test_name"
    echo "-----------------------------------"

    response=$(curl -s "$url" -X POST \
        -H "Content-Type: application/json" \
        -d "$data")

    echo "API响应: $response"

    # 使用python解析JSON
    result=$(echo "$response" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if '$expected_field' in data:
        value = data['$expected_field']
        if value == $expected_value:
            print('PASS')
        else:
            print(f'FAIL: expected $expected_value, got {value}')
    elif 'records' in data and '$expected_field' in data['records'][0]:
        value = data['records'][0]['$expected_field']
        if value == '$expected_value':
            print('PASS')
        else:
            print(f'FAIL: expected $expected_value, got {value}')
    else:
        print('FAIL: field not found')
except Exception as e:
    print(f'ERROR: {e}')
" 2>&1)

    if [[ "$result" == "PASS" ]]; then
        echo -e "${GREEN}✅ 通过${NC}"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        echo -e "${RED}❌ 失败${NC}"
        echo "错误信息: $result"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
    echo ""
}

# 检查服务状态
echo "检查服务状态..."
echo "=================================="

# 检查后端
echo -n "后端服务 (21050): "
if curl -s http://localhost:21050/actuator/health > /dev/null 2>&1; then
    echo -e "${GREEN}✅ 运行中${NC}"
else
    echo -e "${YELLOW}⚠️  未运行或actuator未启用${NC}"
fi

# 检查前端
echo -n "前端服务 (5173): "
if curl -s http://localhost:5173 > /dev/null 2>&1; then
    echo -e "${GREEN}✅ 运行中${NC}"
else
    echo -e "${RED}❌ 未运行${NC}"
    echo "请先启动前端: cd frontend/metric-app && npm run dev"
    exit 1
fi

echo ""

# 测试1: 维度表列表API
echo "=================================="
echo "测试维度表列表API"
echo "=================================="

response=$(curl -s http://localhost:21050/v1/dimension/table/list \
    -X POST \
    -H "Content-Type: application/json" \
    -d '{"current":1,"size":1000}')

table_count=$(echo "$response" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if 'records' in data:
        print(len(data['records']))
    else:
        print('0')
except:
    print('0')
" 2>&1)

echo "维度表数量: $table_count"

if [[ "$table_count" -ge 10 ]]; then
    echo -e "${GREEN}✅ 测试通过: 维度表数量 >= 10${NC}"
    PASSED_TESTS=$((PASSED_TESTS + 1))
else
    echo -e "${RED}❌ 测试失败: 维度表数量 < 10${NC}"
    FAILED_TESTS=$((FAILED_TESTS + 1))
fi
TOTAL_TESTS=$((TOTAL_TESTS + 1))
echo ""

# 显示维度表列表
echo "维度表列表:"
echo "$response" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if 'records' in data:
        for i, table in enumerate(data['records'][:10], 1):
            code = table.get('tableCode', 'N/A')
            name = table.get('tableComment', table.get('tableName', 'N/A'))
            active = table.get('isActive', 0)
            status = '✅' if active == 1 else '❌'
            print(f'{i:2}. {status} {code:20} {name}')
except Exception as e:
    print(f'Error: {e}')
"
echo ""

# 测试2: 维度字段API
echo "=================================="
echo "测试维度字段API"
echo "=================================="

test_dim_table="dim_organization"
response=$(curl -s "http://localhost:21050/v1/dimension/field/list" \
    -X POST \
    -H "Content-Type: application/json" \
    -d "{\"tableCode\":\"$test_dim_table\",\"current\":1,\"size\":1000}")

field_count=$(echo "$response" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if 'records' in data:
        print(len(data['records']))
    else:
        print('0')
except:
    print('0')
" 2>&1)

echo "测试维度表: $test_dim_table"
echo "字段数量: $field_count"

if [[ "$field_count" -ge 1 ]]; then
    echo -e "${GREEN}✅ 测试通过: 字段数量 >= 1${NC}"
    PASSED_TESTS=$((PASSED_TESTS + 1))
else
    echo -e "${RED}❌ 测试失败: 字段数量 < 1${NC}"
    FAILED_TESTS=$((FAILED_TESTS + 1))
fi
TOTAL_TESTS=$((TOTAL_TESTS + 1))
echo ""

# 显示字段列表
echo "字段列表:"
echo "$response" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if 'records' in data:
        for i, field in enumerate(data['records'][:10], 1):
            code = field.get('fieldCode', 'N/A')
            name = field.get('fieldComment', field.get('fieldName', 'N/A'))
            enable = field.get('isEnable', 0)
            status = '✅' if enable == 1 else '❌'
            print(f'{i:2}. {status} {code:20} {name}')
except Exception as e:
    print(f'Error: {e}')
"
echo ""

# 测试3: 创建事实表字段（带维度关联）
echo "=================================="
echo "测试创建字段（带维度关联）"
echo "=================================="

test_field_code="auto_test_$(date +%s)"
create_response=$(curl -s "http://localhost:21050/v1/data-table/field" \
    -X POST \
    -H "Content-Type: application/json" \
    -d "{
        \"tableCode\": \"fact_test_account\",
        \"fieldCode\": \"$test_field_code\",
        \"columnName\": \"test_column\",
        \"fieldAlias\": \"自动化测试字段\",
        \"dataType\": \"VARCHAR\",
        \"fieldLength\": 50,
        \"fieldUsageType\": \"DIMENSION\",
        \"dimensionTableCode\": \"dim_organization\",
        \"dimensionFieldCode\": \"org_id\",
        \"fieldComment\": \"自动化测试 - 维度关联配置\",
        \"isEnable\": 1
    }")

echo "创建响应: $create_response"

create_success=$(echo "$create_response" | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if data is True or data == 'true' or data.get('success') == True:
        print('SUCCESS')
    else:
        print('FAIL')
except:
    if 'true' in sys.stdin.read():
        print('SUCCESS')
    else:
        print('FAIL')
" 2>&1)

TOTAL_TESTS=$((TOTAL_TESTS + 1))

if [[ "$create_success" == "SUCCESS" ]]; then
    echo -e "${GREEN}✅ 测试通过: 字段创建成功${NC}"
    PASSED_TESTS=$((PASSED_TESTS + 1))
else
    echo -e "${RED}❌ 测试失败: 字段创建失败${NC}"
    FAILED_TESTS=$((FAILED_TESTS + 1))
fi
echo ""

# 等待数据库写入
sleep 2

# 测试4: 验证数据库中的维度关联信息
echo "=================================="
echo "验证数据库中的维度关联信息"
echo "=================================="

db_result=$(mysql -u root -p900110 ads -se "
SELECT
    CONCAT('field_code:', field_code) as info
FROM data_field_def
WHERE field_code = '$test_field_code'
  AND is_deleted = 0;
" 2>&1)

if [[ "$db_result" == *"field_code:$test_field_code"* ]]; then
    echo -e "${GREEN}✅ 测试通过: 数据库中找到记录${NC}"
    PASSED_TESTS=$((PASSED_TESTS + 1))
else
    echo -e "${RED}❌ 测试失败: 数据库中未找到记录${NC}"
    echo "查询结果: $db_result"
    FAILED_TESTS=$((FAILED_TESTS + 1))
fi
TOTAL_TESTS=$((TOTAL_TESTS + 1))
echo ""

# 查询详细信息
echo "数据库记录详情:"
mysql -u root -p900110 ads -e "
SELECT
    field_code as '字段编码',
    column_name as '列名',
    field_usage_type as '字段用途',
    dimension_table_code as '维度表',
    dimension_field_code as '维度字段'
FROM data_field_def
WHERE field_code = '$test_field_code'
  AND is_deleted = 0;
" 2>&1 | grep -v "mysql: \[Warning\]")
echo ""

# 测试5: 验证维度关联字段值
echo "=================================="
echo "验证维度关联字段值"
echo "=================================="

dimension_field_code=$(mysql -u root -p900110 ads -se "
SELECT dimension_field_code
FROM data_field_def
WHERE field_code = '$test_field_code'
  AND is_deleted = 0;
" 2>&1)

if [[ "$dimension_field_code" == "org_id" ]]; then
    echo -e "${GREEN}✅ 测试通过: dimension_field_code 正确保存为 'org_id'${NC}"
    PASSED_TESTS=$((PASSED_TESTS + 1))
else
    echo -e "${RED}❌ 测试失败: dimension_field_code 值为 '$dimension_field_code'，期望 'org_id'${NC}"
    FAILED_TESTS=$((FAILED_TESTS + 1))
fi
TOTAL_TESTS=$((TOTAL_TESTS + 1))
echo ""

# 清理测试数据
echo "=================================="
echo "清理测试数据"
echo "=================================="

delete_result=$(mysql -u root -p900110 ads -se "
DELETE FROM data_field_def
WHERE field_code = '$test_field_code';
" 2>&1)

if [[ $? -eq 0 ]]; then
    echo -e "${GREEN}✅ 测试数据清理成功${NC}"
else
    echo -e "${YELLOW}⚠️  测试数据清理失败${NC}"
fi
echo ""

# 测试总结
echo "=================================="
echo "测试总结"
echo "=================================="
echo "总测试数: $TOTAL_TESTS"
echo -e "通过: ${GREEN}$PASSED_TESTS${NC}"
echo -e "失败: ${RED}$FAILED_TESTS${NC}"
echo ""

pass_rate=0
if [[ $TOTAL_TESTS -gt 0 ]]; then
    pass_rate=$((PASSED_TESTS * 100 / TOTAL_TESTS))
fi

echo "通过率: $pass_rate%"

if [[ $pass_rate -eq 100 ]]; then
    echo -e "${GREEN}=================================${NC}"
    echo -e "${GREEN}🎉 所有测试通过！${NC}"
    echo -e "${GREEN}=================================${NC}"
    exit 0
elif [[ $pass_rate -ge 80 ]]; then
    echo -e "${YELLOW}=================================${NC}"
    echo -e "${YELLOW}⚠️  大部分测试通过，需要关注失败项${NC}"
    echo -e "${YELLOW}=================================${NC}"
    exit 0
else
    echo -e "${RED}=================================${NC}"
    echo -e "${RED}❌ 多项测试失败，需要检查${NC}"
    echo -e "${RED}=================================${NC}"
    exit 1
fi
