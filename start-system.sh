#!/bin/bash
# PRS系统 - 快速启动脚本

echo "🚀 启动 PRS 指标定义系统..."
echo ""

# 检查MySQL
if ! mysql -u root -p900110 -e "SELECT 1" &>/dev/null; then
    echo "❌ MySQL未运行，请先启动MySQL"
    exit 1
fi
echo "✅ MySQL 正常"

# 检查后端
BACKEND_PID=$(lsof -ti:21050)
if [ -z "$BACKEND_PID" ]; then
    echo "🔄 启动后端..."
    cd backend/gdgp-metric/gdgp-metric-provider
    mvn spring-boot:run > /tmp/backend.log 2>&1 &
    cd ../..
    sleep 10
    echo "✅ 后端已启动"
else
    echo "✅ 后端已运行 (PID: $BACKEND_PID)"
fi

# 检查前端
FRONTEND_PID=$(lsof -ti:5173)
if [ -z "$FRONTEND_PID" ]; then
    echo "🔄 启动前端..."
    cd frontend/metric-app
    npm run dev > /tmp/frontend.log 2>&1 &
    cd ../..
    sleep 5
    echo "✅ 前端已启动"
else
    echo "✅ 前端已运行 (PID: $FRONTEND_PID)"
fi

echo ""
echo "=================================="
echo "   系统启动完成！"
echo "=================================="
echo ""
echo "访问地址:"
echo "  前端: http://localhost:5173"
echo "  后端: http://localhost:21050"
echo ""
echo "停止服务:"
echo "  后端: kill \$(lsof -ti:21050)"
echo "  前端: kill \$(lsof -ti:5173)"
echo ""
