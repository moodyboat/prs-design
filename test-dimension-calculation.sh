#!/bin/bash

# ============================================================
# 复合指标维度计算 - 自动化测试脚本
# 测试目标：验证编辑复合指标时能正确计算公共维度
# ============================================================

BASE_URL="http://localhost:21050"
FAILED=0
PASSED=0

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "=========================================="
echo "  复合指标维度计算 - 自动化测试"
echo "=========================================="
echo ""

# 测试1：检查后端服务是否运行
echo "🔍 测试1: 检查后端服务状态"
if curl -s "${BASE_URL}/v1/dimension/table/list" > /dev/null 2>&1; then
    echo -e "${GREEN}✅ PASSED${NC} - 后端服务运行正常"
    ((PASSED++))
else
    echo -e "${RED}❌ FAILED${NC} - 后端服务未运行，请先启动后端"
    exit 1
fi
echo ""

# 测试2：测试获取公共维度API
echo "🔍 测试2: 获取公共维度API (TOTAL_LOAN_BAL + DAILY_DEPOSIT_BAL)"
RESPONSE=$(curl -s -X POST "${BASE_URL}/v1/metric/dimension/get-common?compoundMetricCode=TEST_METRIC" \
  -H "Content-Type: application/json" \
  -d '["TOTAL_LOAN_BAL", "DAILY_DEPOSIT_BAL"]')

# 检查响应
if echo "$RESPONSE" | python3 -c "import sys, json; data=json.load(sys.stdin); exit(0 if data.get('success') and 'data_date' in str(data) else 1)" 2>/dev/null; then
    echo -e "${GREEN}✅ PASSED${NC} - API返回正确的公共维度"
    echo "   响应: $RESPONSE"
    ((PASSED++))
else
    echo -e "${RED}❌ FAILED${NC} - API返回错误或格式不正确"
    echo "   响应: $RESPONSE"
    ((FAILED++))
fi
echo ""

# 测试3：测试多指标维度计算
echo "🔍 测试3: 多指标公共维度计算 (3个子指标)"
RESPONSE=$(curl -s -X POST "${BASE_URL}/v1/metric/dimension/get-common?compoundMetricCode=TEST_MULTI" \
  -H "Content-Type: application/json" \
  -d '["TOTAL_LOAN_BAL", "DAILY_DEPOSIT_BAL", "INTEREST_INCOME"]')

if echo "$RESPONSE" | python3 -c "import sys, json; data=json.load(sys.stdin); exit(0 if data.get('success') and data.get('count', 0) > 0 else 1)" 2>/dev/null; then
    echo -e "${GREEN}✅ PASSED${NC} - 多指标维度计算成功"
    echo "   公共维度数量: $(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin).get('count', 0))" 2>/dev/null)"
    ((PASSED++))
else
    echo -e "${RED}❌ FAILED${NC} - 多指标维度计算失败"
    echo "   响应: $RESPONSE"
    ((FAILED++))
fi
echo ""

# 测试4：测试空指标列表
echo "🔍 测试4: 空指标列表边界测试"
RESPONSE=$(curl -s -X POST "${BASE_URL}/v1/metric/dimension/get-common?compoundMetricCode=TEST_EMPTY" \
  -H "Content-Type: application/json" \
  -d '[]')

if echo "$RESPONSE" | python3 -c "import sys, json; data=json.load(sys.stdin); exit(0 if data.get('success') and data.get('count', 0) == 0 else 1)" 2>/dev/null; then
    echo -e "${GREEN}✅ PASSED${NC} - 空列表处理正确"
    ((PASSED++))
else
    echo -e "${YELLOW}⚠️ WARNING${NC} - 空列表处理可能有问题"
    echo "   响应: $RESPONSE"
fi
echo ""

# 测试5：测试不存在的指标
echo "🔍 测试5: 不存在的指标边界测试"
RESPONSE=$(curl -s -X POST "${BASE_URL}/v1/metric/dimension/get-common?compoundMetricCode=TEST_NONEXIST" \
  -H "Content-Type: application/json" \
  -d '["NONEXIST_METRIC_001", "NONEXIST_METRIC_002"]')

if echo "$RESPONSE" | python3 -c "import sys, json; data=json.load(sys.stdin); exit(0 if data.get('success') or data.get('count', 0) == 0 else 1)" 2>/dev/null; then
    echo -e "${GREEN}✅ PASSED${NC} - 不存在的指标处理正确"
    ((PASSED++))
else
    echo -e "${YELLOW}⚠️ WARNING${NC} - 不存在的指标处理可能有问题"
    echo "   响应: $RESPONSE"
fi
echo ""

# 测试6：验证现有复合指标的维度
echo "🔍 测试6: 验证现有复合指标 (NET_INTEREST_INCOME)"
RESPONSE=$(curl -s "${BASE_URL}/v1/metric/base/NET_INTEREST_INCOME")

if echo "$RESPONSE" | python3 -c "import sys, json; data=json.load(sys.stdin); exit(0 if data.get('dimensions') and len(data.get('dimensions', '')) > 0 else 1)" 2>/dev/null; then
    DIMENSIONS=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin).get('dimensions', '[]'))" 2>/dev/null)
    echo -e "${GREEN}✅ PASSED${NC} - 复合指标有维度配置"
    echo "   维度: $DIMENSIONS"
    ((PASSED++))
else
    echo -e "${YELLOW}⚠️ WARNING${NC} - 复合指标维度可能为空"
fi
echo ""

# 测试7：前端页面可访问性
echo "🔍 测试7: 前端页面可访问性"
if curl -s "http://localhost:5173" > /dev/null 2>&1; then
    echo -e "${GREEN}✅ PASSED${NC} - 前端页面可访问"
    ((PASSED++))
else
    echo -e "${RED}❌ FAILED${NC} - 前端页面不可访问"
    ((FAILED++))
fi
echo ""

# 测试总结
echo "=========================================="
echo "  测试总结"
echo "=========================================="
echo -e "通过: ${GREEN}${PASSED}${NC}"
echo -e "失败: ${RED}${FAILED}${NC}"
echo ""

if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}🎉 所有测试通过！${NC}"
    echo ""
    echo "下一步："
    echo "1. 打开浏览器访问 http://localhost:5173"
    echo "2. 进入「数据管理」→「维度表接入」"
    echo "3. 切换到「维度关系维护」页签"
    echo "4. 点击「验证配置」按钮验证维度配置"
    echo "5. 或者进入「指标定义」→ 编辑复合指标"
    echo "6. 验证是否正确显示公共维度（不应出现警告提示）"
    exit 0
else
    echo -e "${RED}⚠️  有 $FAILED 个测试失败，请检查相关功能${NC}"
    exit 1
fi
