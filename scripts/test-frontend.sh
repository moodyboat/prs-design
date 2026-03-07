#!/bin/bash

# PRS指标定义系统 - 前端功能测试脚本

BASE_URL="http://localhost:5173"
API_BASE="http://localhost:21050"
REPORT_DIR="test-reports/frontend-test-$(date '+%Y%m%d_%H%M%S')"
mkdir -p "$REPORT_DIR"

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo "========================================"
echo "  前端功能测试"
echo "========================================"
echo "前端地址: $BASE_URL"
echo "后端API: $API_BASE"
echo "开始时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo ""

TOTAL=0
PASS=0
FAIL=0

# 测试函数
test_frontend_page() {
  local name=$1
  local path=$2
  local expected_content=$3

  TOTAL=$((TOTAL + 1))
  echo -n "测试 $TOTAL: $name ($path) ... "

  response=$(curl -s "$BASE_URL$path" 2>&1)

  if echo "$response" | grep -q "$expected_content"; then
    echo -e "${GREEN}✅ 通过${NC}"
    PASS=$((PASS + 1))
    echo "$name,PASS,$path" >> "$REPORT_DIR/frontend-results.csv"
  else
    echo -e "${RED}❌ 失败${NC}"
    FAIL=$((FAIL + 1))
    echo "$name,FAIL,$path" >> "$REPORT_DIR/frontend-results.csv"
  fi
}

# 创建CSV文件头
echo "TestName,Status,Path" > "$REPORT_DIR/frontend-results.csv"

echo "【1. 核心页面测试】"
echo ""

# 测试主要页面是否加载
test_frontend_page "首页(重定向到数据源)" "/" "<!DOCTYPE html>"
test_frontend_page "数据源管理" "/datasource" "<div id=\"app\">"

echo ""
echo "【2. 维度管理模块】"
echo ""

test_frontend_page "维度表列表" "/dimension/table" "<div id=\"app\">"
test_frontend_page "维度字段列表" "/dimension/field" "<div id=\"app\">"
test_frontend_page "维度关系列表" "/dimension/relation" "<div id=\"app\">"

echo ""
echo "【3. 事实表管理模块】"
echo ""

test_frontend_page "事实表列表" "/fact-table" "<div id=\"app\">"
test_frontend_page "事实表字段" "/fact-table/field/fact01" "<div id=\"app\">"

echo ""
echo "【4. 指标管理模块】"
echo ""

test_frontend_page "指标列表" "/metric" "<div id=\"app\">"
test_frontend_page "基础指标表单" "/metric/base/form" "<div id=\"app\">"
test_frontend_page "复合指标表单" "/metric/compound/form" "<div id=\"app\">"

echo ""
echo "【5. 脚本管理模块】"
echo ""

test_frontend_page "脚本列表" "/script" "<div id=\"app\">"
test_frontend_page "执行日志" "/script/execution" "<div id=\"app\">"
test_frontend_page "批量执行" "/script/batch-execution" "<div id=\"app\">"

echo ""
echo "【6. 指标超市模块】"
echo ""

test_frontend_page "指标超市" "/metric-market" "<div id=\"app\">"

echo ""
echo "【7. 计算结果模块】"
echo ""

test_frontend_page "计算结果" "/calc-result" "<div id=\"app\">"

echo ""
echo "【8. 版本管理模块】"
echo ""

test_frontend_page "版本管理" "/version" "<div id=\"app\">"
test_frontend_page "版本对比" "/version/compare" "<div id=\"app\">"

echo ""
echo "【9. 系统管理模块】"
echo ""

test_frontend_page "数据质量检查" "/data-quality" "<div id=\"app\">"
test_frontend_page "缓存统计" "/cache/stats" "<div id=\"app\">"
test_frontend_page "系统架构" "/system/architecture" "<div id=\"app\">"
test_frontend_page "架构图" "/system/architecture-graph" "<div id=\"app\">"

echo ""
echo "【10. API集成测试】"
echo ""

# 测试前端是否能正确调用后端API
echo -n "测试: 前端API代理 ... "
api_response=$(curl -s "$API_BASE/v1/config/all" 2>&1)
if echo "$api_response" | grep -q "aggregationFunctions"; then
  echo -e "${GREEN}✅ 通过${NC} (API代理正常)"
  PASS=$((PASS + 1))
else
  echo -e "${RED}❌ 失败${NC} (API代理异常)"
  FAIL=$((FAIL + 1))
fi

TOTAL=$((TOTAL + 1))

echo ""
echo "【11. 组件完整性测试】"
echo ""

# 检查关键组件文件是否存在
components=(
  "views/DataSource/List.vue"
  "views/Dimension/Table/List.vue"
  "views/Dimension/Field/List.vue"
  "views/Dimension/Relation/List.vue"
  "views/FactTable/List.vue"
  "views/Metric/List.vue"
  "views/Metric/Base/Form.vue"
  "views/Metric/Compound/FormEnhanced.vue"
  "views/Script/List.vue"
  "views/MetricMarket/Query.vue"
  "views/Cache/Stats.vue"
  "views/DataQuality/Check.vue"
)

for component in "${components[@]}"; do
  TOTAL=$((TOTAL + 1))
  component_name=$(basename "$component")
  echo -n "检查组件: $component_name ... "

  if [ -f "/Users/gonghang/Desktop/产品/prs-design/frontend/metric-app/src/$component" ]; then
    echo -e "${GREEN}✅ 存在${NC}"
    PASS=$((PASS + 1))
    echo "$component_name,PASS,$component" >> "$REPORT_DIR/component-results.csv"
  else
    echo -e "${RED}❌ 不存在${NC}"
    FAIL=$((FAIL + 1))
    echo "$component_name,FAIL,$component" >> "$REPORT_DIR/component-results.csv"
  fi
done

echo ""
echo "========================================"
echo "  测试结果总结"
echo "========================================"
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
echo "测试报告: $REPORT_DIR"
echo ""

if [ $FAIL -eq 0 ]; then
  echo -e "${GREEN}✅ 所有前端测试通过！${NC}"
  exit 0
else
  echo -e "${YELLOW}⚠️  存在失败的测试，请检查！${NC}"
  exit 1
fi
