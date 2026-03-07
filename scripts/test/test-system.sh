#!/bin/bash

# PRS指标定义系统 - 系统健康检查脚本
# 生成时间: 2026-02-25

echo "======================================"
echo "PRS 指标定义系统 - 健康检查"
echo "======================================"
echo ""

# 检查MySQL
echo "1. 检查 MySQL..."
if mysql -u root -p900110 -e "SELECT 1" &>/dev/null; then
    echo "   ✅ MySQL 正常运行"
else
    echo "   ❌ MySQL 未运行或无法连接"
fi

# 检查后端
echo ""
echo "2. 检查后端服务 (port 21050)..."
BACKEND_PID=$(lsof -ti:21050)
if [ -n "$BACKEND_PID" ]; then
    echo "   ✅ 后端运行中 (PID: $BACKEND_PID)"

    # 测试后端API
    echo "   测试后端API..."
    RESPONSE=$(curl -s -X POST "http://localhost:21050/v1/dimension/table/list?current=1&size=1")
    if echo "$RESPONSE" | grep -q "records"; then
        echo "   ✅ 维度表API正常"
    else
        echo "   ❌ 维度表API异常"
    fi

    RESPONSE=$(curl -s -X POST "http://localhost:21050/v1/datasource/list?current=1&size=1")
    if echo "$RESPONSE" | grep -q "records"; then
        echo "   ✅ 数据源API正常"
    else
        echo "   ❌ 数据源API异常"
    fi

    RESPONSE=$(curl -s -X POST "http://localhost:21050/v1/fact/table/list" -H "Content-Type: application/json" -d '{"current":1,"size":1}')
    if echo "$RESPONSE" | grep -q "records"; then
        echo "   ✅ 事实表API正常"
    else
        echo "   ❌ 事实表API异常"
    fi
else
    echo "   ❌ 后端未运行"
fi

# 检查前端
echo ""
echo "3. 检查前端服务 (port 5173)..."
FRONTEND_PID=$(lsof -ti:5173)
if [ -n "$FRONTEND_PID" ]; then
    echo "   ✅ 前端运行中 (PID: $FRONTEND_PID)"

    # 测试前端
    RESPONSE=$(curl -s http://localhost:5173/)
    if echo "$RESPONSE" | grep -q "PRS指标定义模块"; then
        echo "   ✅ 前端页面正常"
    else
        echo "   ❌ 前端页面异常"
    fi

    # 测试代理
    RESPONSE=$(curl -s -X POST "http://localhost:5173/api/v1/dimension/table/list?current=1&size=1")
    if echo "$RESPONSE" | grep -q "records"; then
        echo "   ✅ API代理正常"
    else
        echo "   ❌ API代理异常"
    fi
else
    echo "   ❌ 前端未运行"
fi

# 检查Redis
echo ""
echo "4. 检查 Redis..."
if command -v redis-cli &>/dev/null; then
    if redis-cli ping 2>&1 | grep -q "PONG"; then
        echo "   ✅ Redis 正常运行"
    else
        echo "   ⚠️  Redis 未运行 (可选，用于字段映射缓存)"
    fi
else
    echo "   ⚠️  Redis 未安装 (可选，用于字段映射缓存)"
fi

echo ""
echo "======================================"
echo "检查完成"
echo "======================================"
echo ""
echo "访问地址:"
echo "  前端: http://localhost:5173"
echo "  后端: http://localhost:21050"
echo ""
