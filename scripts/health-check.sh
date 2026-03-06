#!/bin/bash

# PRS指标定义系统 - 快速健康检查脚本
# 用于日常验证系统基本功能

BASE_URL="http://localhost:21050"
PASS=0
FAIL=0

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m'

echo "======================================"
echo "  PRS系统健康检查"
echo "======================================"
echo ""

# 检查后端
echo -n "1. 后端服务 ... "
if curl -s -f "$BASE_URL/v1/datasource/1" > /dev/null 2>&1; then
    echo -e "${GREEN}✅ 运行中${NC}"
    PASS=$((PASS + 1))
else
    echo -e "${RED}❌ 未响应${NC}"
    FAIL=$((FAIL + 1))
fi

# 检查数据库
echo -n "2. MySQL数据库 ... "
if mysql -u root -p900110 -e "SELECT 1" > /dev/null 2>&1; then
    echo -e "${GREEN}✅ 连接正常${NC}"
    PASS=$((PASS + 1))
else
    echo -e "${RED}❌ 连接失败${NC}"
    FAIL=$((FAIL + 1))
fi

# 检查Redis (可选)
echo -n "3. Redis缓存 ... "
if command -v redis-cli > /dev/null 2>&1 && redis-cli ping 2>&1 | grep -q "PONG"; then
    echo -e "${GREEN}✅ 运行中${NC}"
    PASS=$((PASS + 1))
else
    echo -e "${YELLOW}⚠️  未启动 (可选)${NC}"
    # Redis是可选的，不计入失败
fi

# 检查前端
echo -n "4. 前端服务 ... "
if curl -s -f http://localhost:5173 > /dev/null 2>&1; then
    echo -e "${GREEN}✅ 运行中${NC}"
    PASS=$((PASS + 1))
else
    echo -e "${RED}❌ 未响应${NC}"
    FAIL=$((FAIL + 1))
fi

# 检查关键API
echo -n "5. 数据源API ... "
if curl -s -f -X POST "$BASE_URL/v1/datasource/list?current=1&size=1" > /dev/null 2>&1; then
    echo -e "${GREEN}✅ 正常${NC}"
    PASS=$((PASS + 1))
else
    echo -e "${RED}❌ 异常${NC}"
    FAIL=$((FAIL + 1))
fi

echo -n "6. 指标API ... "
if curl -s -f -X POST "$BASE_URL/v1/metric/base/list" -H "Content-Type: application/json" -d '{"current":1,"size":1}' > /dev/null 2>&1; then
    echo -e "${GREEN}✅ 正常${NC}"
    PASS=$((PASS + 1))
else
    echo -e "${RED}❌ 异常${NC}"
    FAIL=$((FAIL + 1))
fi

echo -n "7. 指标超市API ... "
if curl -s -f -X POST "$BASE_URL/v1/metric/market/list" -H "Content-Type: application/json" -d '{"current":1,"size":1}' > /dev/null 2>&1; then
    echo -e "${GREEN}✅ 正常${NC}"
    PASS=$((PASS + 1))
else
    echo -e "${RED}❌ 异常${NC}"
    FAIL=$((FAIL + 1))
fi

echo ""
echo "======================================"
echo "  检查结果"
echo "======================================"
echo -e "通过: ${GREEN}$PASS${NC}"
echo -e "失败: ${RED}$FAIL${NC}"
echo ""

if [ $FAIL -eq 0 ]; then
    echo -e "${GREEN}✅ 系统健康状态良好${NC}"
    exit 0
else
    echo -e "${RED}❌ 系统存在问题，请检查${NC}"
    exit 1
fi
