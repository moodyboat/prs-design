#!/bin/bash
# ========================================
# 简化版API测试 - 仅测试核心功能
# ========================================

API_BASE="http://localhost:21050/v1"
HEADERS="Content-Type: application/json"

echo "=========================================="
echo "简化版API测试"
echo "=========================================="

# Test 1: 查询现有指标
echo ""
echo "Test 1: 查询现有指标列表"
curl -s -X POST "${API_BASE}/metric/base/list" \
-H "${HEADERS}" \
-d '{"current":1,"size":10}' | python3 -m json.tool 2>/dev/null | head -50

echo ""
echo "=========================================="
echo "Test 2: 生成L0基础指标SQL"
echo "=========================================="
curl -s "${API_BASE}/metric/base/generate-sql/M_LOAN_BALANCE" 2>&1 | head -50

echo ""
echo "=========================================="
echo "Test 3: 生成L1复合指标SQL"
echo "=========================================="
curl -s "${API_BASE}/metric/base/generate-sql/M_LOAN_BALANCE_GROWTH" 2>&1 | head -50

echo ""
echo "=========================================="
echo "✅ 核心API测试完成"
echo "=========================================="
