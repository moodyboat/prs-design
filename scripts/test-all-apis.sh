#!/bin/bash

# PRS指标定义系统 - 自动化API测试脚本
# 执行所有模块的API健康检查

BASE_URL="http://localhost:21050"
PASS=0
FAIL=0
TOTAL=0

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 测试函数
test_api() {
    local name=$1
    local method=$2
    local endpoint=$3
    local data=$4

    TOTAL=$((TOTAL + 1))
    echo -n "测试 $TOTAL: $name ... "

    if [ "$method" = "GET" ]; then
        response=$(curl -s -w "\n%{http_code}" "$BASE_URL$endpoint")
    else
        if [ -z "$data" ]; then
            response=$(curl -s -w "\n%{http_code}" -X $method "$BASE_URL$endpoint")
        else
            response=$(curl -s -w "\n%{http_code}" -X $method "$BASE_URL$endpoint" \
                -H "Content-Type: application/json" \
                -d "$data")
        fi
    fi

    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')

    if [ "$http_code" = "200" ]; then
        echo -e "${GREEN}✅ 通过${NC} (HTTP $http_code)"
        PASS=$((PASS + 1))
    else
        echo -e "${RED}❌ 失败${NC} (HTTP $http_code)"
        FAIL=$((FAIL + 1))
        echo "   响应: $body" | head -c 200
        echo ""
    fi
}

echo "======================================"
echo "  PRS指标定义系统 - API测试"
echo "======================================"
echo ""
echo "测试环境: $BASE_URL"
echo "开始时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo ""

# 模块1: 数据源管理
echo "--- 模块1: 数据源管理 ---"
test_api "查询数据源列表" POST "/v1/datasource/list?current=1&size=10"
test_api "查询数据源详情" GET "/v1/datasource/1"

# 模块2: 维度表管理
echo ""
echo "--- 模块2: 维度表管理 ---"
test_api "查询维度表列表" POST "/v1/dimension/table/list?current=1&size=10"
test_api "查询维度表详情" GET "/v1/dimension/table/1"

# 模块3: 维度字段管理
echo ""
echo "--- 模块3: 维度字段管理 ---"
test_api "查询维度字段列表" GET "/v1/dimension/field/list?current=1&size=10"
test_api "查询维度字段详情" GET "/v1/dimension/field/1"

# 模块4: 维度关联关系
echo ""
echo "--- 模块4: 维度关联关系 ---"
test_api "查询维度关联关系列表" GET "/v1/dimension/relation/list"

# 模块5: 事实表管理
echo ""
echo "--- 模块5: 事实表管理 ---"
test_api "查询事实表列表" POST "/v1/fact/table/list" '{"current":1,"size":10}'
test_api "查询事实表详情" GET "/v1/fact/table/1"

# 模块6: 事实表字段管理
echo ""
echo "--- 模块6: 事实表字段管理 ---"
test_api "查询事实字段列表" POST "/v1/data-table/field/list" '{"current":1,"size":10}'
test_api "查询字段用途列表" GET "/v1/data-table/field/usage/list?tableCode=fact01"

# 模块7: 指标管理
echo ""
echo "--- 模块7: 指标管理 ---"
test_api "查询指标列表(全部)" POST "/v1/metric/base/list" '{"current":1,"size":10}'
test_api "查询指标列表(基础)" POST "/v1/metric/base/list" '{"current":1,"size":10,"metricType":"BASE"}'
test_api "查询指标列表(复合)" POST "/v1/metric/base/list" '{"current":1,"size":10,"metricType":"COMPOUND"}'
test_api "查询指标详情" GET "/v1/metric/base/1"
test_api "生成指标SQL" GET "/v1/metric/base/generate-sql/M_LOAN_BALANCE"

# 模块8: 脚本管理
echo ""
echo "--- 模块8: 脚本管理 ---"
test_api "查询脚本列表" POST "/v1/metric/script/list?current=1&size=10"
test_api "查询脚本详情" GET "/v1/metric/script/1"
test_api "查询执行日志列表" POST "/v1/metric/script-exec-log/list?current=1&size=10"

# 模块9: 指标超市
echo ""
echo "--- 模块9: 指标超市 ---"
test_api "查询指标列表(选择器)" POST "/v1/metric/market/list" '{"current":1,"size":10}'
test_api "查询指标维度" GET "/v1/metric/market/dimensions/M_LOAN_BALANCE"

# 模块10: 架构扫描
echo ""
echo "--- 模块10: 架构扫描 ---"
test_api "获取架构数据" GET "/v1/system/architecture/data"
test_api "获取最新批次" GET "/v1/system/architecture/batch/latest"

# 模块11: 配置管理
echo ""
echo "--- 模块11: 配置管理 ---"
test_api "获取所有配置" GET "/v1/config/all"
test_api "获取聚合函数配置" GET "/v1/config/aggregation-functions"
test_api "获取数据类型配置" GET "/v1/config/data-types"
test_api "获取字段用途配置" GET "/v1/config/field-usages"
test_api "获取指标类型配置" GET "/v1/config/metric-types"

# 模块12: 汇率管理
echo ""
echo "--- 模块12: 汇率管理 ---"
test_api "获取可用币种" GET "/v1/exchange-rate/available-currencies"

# 模块13: 指标维度管理
echo ""
echo "--- 模块13: 指标维度管理 ---"
test_api "获取指标维度列表" GET "/v1/metric/dimension/list?metricCode=M_LOAN_BALANCE"

echo ""
echo "======================================"
echo "  测试结果统计"
echo "======================================"
echo ""
echo -e "总计测试: $TOTAL"
echo -e "通过: ${GREEN}$PASS${NC}"
echo -e "失败: ${RED}$FAIL${NC}"
if [ $TOTAL -gt 0 ]; then
    pass_rate=$(echo "scale=1; ($PASS * 100) / $TOTAL" | bc)
    echo -e "通过率: ${pass_rate}%"
fi
echo ""
echo "结束时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo ""

if [ $FAIL -eq 0 ]; then
    echo -e "${GREEN}✅ 所有测试通过！${NC}"
    exit 0
else
    echo -e "${RED}❌ 存在失败的测试，请检查！${NC}"
    exit 1
fi
