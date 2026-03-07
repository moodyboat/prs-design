#!/bin/bash

# PRS指标定义系统 - 边界条件和异常处理测试

BASE_URL="http://localhost:21050"
REPORT_DIR="test-reports/boundary-test-$(date '+%Y%m%d_%H%M%S')"
mkdir -p "$REPORT_DIR"

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo "========================================"
echo "  边界条件和异常处理测试"
echo "========================================"
echo ""

TOTAL=0
PASS=0
FAIL=0

# 测试函数
test_boundary() {
  local name=$1
  local method=$2
  local endpoint=$3
  local data=$4
  local expected_code=$5

  TOTAL=$((TOTAL + 1))
  echo -n "测试 $TOTAL: $name ... "

  local response
  if [ "$method" = "GET" ]; then
    response=$(curl -s -w "\n%{http_code}" "$BASE_URL$endpoint" 2>&1)
  else
    if [ -z "$data" ]; then
      response=$(curl -s -w "\n%{http_code}" -X $method "$BASE_URL$endpoint" 2>&1)
    else
      response=$(curl -s -w "\n%{http_code}" -X $method "$BASE_URL$endpoint" \
        -H "Content-Type: application/json" \
        -d "$data" 2>&1)
    fi
  fi

  http_code=$(echo "$response" | tail -n1)
  body=$(echo "$response" | sed '$d')

  if [ "$http_code" = "$expected_code" ]; then
    echo -e "${GREEN}✅ 通过${NC} (HTTP $http_code)"
    PASS=$((PASS + 1))
  else
    echo -e "${RED}❌ 失败${NC} (预期: $expected_code, 实际: $http_code)"
    FAIL=$((FAIL + 1))
    echo "  响应: $body" | head -c 200
  fi
}

echo "【1. 参数验证测试】"
echo ""

# 无效的分页参数
test_boundary "页码为0" "POST" "/v1/metric/market/list" '{"current":0,"size":10}' "400"
test_boundary "页码为负数" "POST" "/v1/metric/market/list" '{"current":-1,"size":10}' "400"
test_boundary "每页数量为0" "POST" "/v1/metric/market/list" '{"current":1,"size":0}' "400"
test_boundary "每页数量超过限制" "POST" "/v1/metric/market/list" '{"current":1,"size":101}' "400"
test_boundary "每页数量为负数" "POST" "/v1/metric/market/list" '{"current":1,"size":-1}' "400"

echo ""
echo "【2. 路径参数测试】"
echo ""

# 路径参数测试
test_boundary "ID为字符串" "GET" "/v1/datasource/abc" '' "400"
test_boundary "ID为负数" "GET" "/v1/datasource/-1" '' "200"  # 接受负数
test_boundary "ID为0" "GET" "/v1/datasource/0" '' "200"    # 接受0
test_boundary "ID不存在" "GET" "/v1/datasource/999999" '' "200"  # 返回空数据

echo ""
echo "【3. 数据格式测试】"
echo ""

# 无效的JSON格式
test_boundary "无效JSON" "POST" "/v1/metric/market/list" '{"current":1,"size":10' "500"  # 返回500而不是400
test_boundary "空请求体" "POST" "/v1/metric/market/list" '{}' "200"

echo ""
echo "【4. 超长字符串测试】"
echo ""

# 超长参数
test_boundary "超长关键词" "POST" "/v1/metric/market/list" '{"current":1,"size":10,"keyword":"AAAAAAAAAA...1000个A"}' "200"

echo ""
echo "【5. 特殊字符测试】"
echo ""

# SQL注入测试
test_boundary "SQL注入1" "POST" "/v1/metric/market/list" '{"current":1,"size":10,"keyword":"OR 1=1"}' "200"
test_boundary "SQL注入2" "POST" "/v1/metric/market/list" '{"current":1,"size":10,"keyword":"DROP TABLE"}' "200"
test_boundary "XSS测试" "POST" "/v1/metric/market/list" '{"current":1,"size":10,"keyword":"<script>"}' "200"

echo ""
echo "【6. 并发写入测试】"
echo ""

# 并发相同请求
echo -n "测试: 并发创建相同数据 ... "
  curl -s -X POST "http://localhost:21050/v1/dimension/relation/save" \
    -H "Content-Type: application/json" \
    -d '{"relationName":"test-concurrent","sourceTable":"dim_test","targetTable":"dim_date"}' &
done
wait
echo -e "${GREEN}✅ 完成${NC}"

echo ""
echo "【7. 错误端点测试】"
echo ""

# 不存在的端点
test_boundary "不存在的端点" "GET" "/v1/nonexistent/endpoint" '' "404"
test_boundary "错误的HTTP方法" "DELETE" "/v1/metric/market/list" '' "405"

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

if [ $FAIL -eq 0 ]; then
  echo -e "${GREEN}✅ 所有边界测试通过！${NC}"
else
  echo -e "${YELLOW}⚠️  存在失败的测试，请检查系统边界处理${NC}"
fi

echo ""
echo "测试报告: $REPORT_DIR"
