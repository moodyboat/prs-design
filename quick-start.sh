#!/bin/bash
# PRS指标定义系统 - 快速启动脚本
# 版本: v1.0
# 日期: 2026-03-07

set -e  # 遇到错误立即退出

echo "=========================================="
echo "  PRS指标定义系统 - 一键启动"
echo "=========================================="
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# ============================================================================
# 检查环境
# ============================================================================

echo "🔍 [1/6] 检查环境依赖..."

# 检查MySQL
if ! command -v mysql &> /dev/null; then
    echo -e "${RED}❌ MySQL未安装${NC}"
    exit 1
fi
echo -e "${GREEN}✅${NC} MySQL"

# 检查Java
if ! command -v java &> /dev/null; then
    echo -e "${RED}❌ Java未安装${NC}"
    exit 1
fi
echo -e "${GREEN}✅${NC} Java $(java -version 2>&1 | head -n 1)"

# 检查Maven
if ! command -v mvn &> /dev/null; then
    echo -e "${RED}❌ Maven未安装${NC}"
    exit 1
fi
echo -e "${GREEN}✅${NC} Maven"

# 检查Node.js
if ! command -v node &> /dev/null; then
    echo -e "${RED}❌ Node.js未安装${NC}"
    exit 1
fi
echo -e "${GREEN}✅${NC} Node.js $(node -v)"

# 检查npm
if ! command -v npm &> /dev/null; then
    echo -e "${RED}❌ npm未安装${NC}"
    exit 1
fi
echo -e "${GREEN}✅${NC} npm $(npm -v)"

# 检查Redis（可选）
if command -v redis-cli &> /dev/null; then
    if redis-cli ping &> /dev/null; then
        echo -e "${GREEN}✅${NC} Redis (运行中)"
    else
        echo -e "${YELLOW}⚠️  Redis未运行（可选）${NC}"
    fi
else
    echo -e "${YELLOW}⚠️  Redis未安装（可选）${NC}"
fi

echo ""

# ============================================================================
# 初始化数据库
# ============================================================================

echo "📊 [2/6] 初始化数据库..."

read -p "是否初始化数据库？（首次运行需要）[y/N]: " init_db

if [ "$init_db" = "y" ] || [ "$init_db" = "Y" ]; then
    echo "正在初始化数据库..."

    # 检查数据库连接
    if mysql -u root -p900110 -e "USE ads;" &> /dev/null; then
        echo "数据库连接成功"
    else
        echo "创建数据库..."
        mysql -u root -p900110 -e "CREATE DATABASE IF NOT EXISTS ads CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
    fi

    # 初始化表结构
    if [ -f "sql/schema/init-database.sql" ]; then
        mysql -u root -p900110 ads < sql/schema/init-database.sql
        echo -e "${GREEN}✅${NC} 数据库初始化完成"
    else
        echo -e "${YELLOW}⚠️  未找到数据库初始化脚本${NC}"
    fi
else
    echo "跳过数据库初始化"
fi

echo ""

# ============================================================================
# 启动后端
# ============================================================================

echo "🚀 [3/6] 启动后端服务..."

# 检查后端目录
if [ ! -d "backend/gdgp-metric/gdgp-metric-provider" ]; then
    echo -e "${RED}❌ 后端目录不存在${NC}"
    exit 1
fi

cd backend/gdgp-metric/gdgp-metric-provider

# 检查端口占用
if lsof -Pi :21050 -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo -e "${YELLOW}⚠️  端口21050已被占用${NC}"
    read -p "是否停止现有进程并重启？[y/N]: " restart_backend
    if [ "$restart_backend" = "y" ] || [ "$restart_backend" = "Y" ]; then
        # 查找并停止Java进程
        PID=$(lsof -ti:21050)
        if [ -n "$PID" ]; then
            kill -9 $PID
            echo "已停止进程 $PID"
            sleep 2
        fi
    else
        echo "跳过后端启动"
        cd ../../..
        echo ""
    fi
fi

# 启动后端（后台运行）
echo "启动后端服务（端口21050）..."
nohup mvn spring-boot:run > /tmp/prs-backend.log 2>&1 &
BACKEND_PID=$!

cd ../../..
echo -e "${GREEN}✅${NC} 后端启动中 (PID: $BACKEND_PID)"
echo "   日志文件: /tmp/prs-backend.log"

# 等待后端启动
echo "等待后端服务启动..."
for i in {1..30}; do
    if curl -s http://localhost:21050/actuator/health >/dev/null 2>&1 || \
       curl -s http://localhost:21050/v1/dimension/table/list >/dev/null 2>&1; then
        echo -e "${GREEN}✅${NC} 后端服务启动成功"
        break
    fi
    if [ $i -eq 30 ]; then
        echo -e "${YELLOW}⚠️  后端服务启动超时，请检查日志${NC}"
    fi
    sleep 2
done

echo ""

# ============================================================================
# 启动前端
# ============================================================================

echo "🎨 [4/6] 启动前端服务..."

# 检查前端目录
if [ ! -d "frontend/metric-app" ]; then
    echo -e "${RED}❌ 前端目录不存在${NC}"
    exit 1
fi

cd frontend/metric-app

# 安装依赖（如果需要）
if [ ! -d "node_modules" ]; then
    echo "安装前端依赖..."
    npm install
fi

# 检查端口占用
if lsof -Pi :5173 -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo -e "${YELLOW}⚠️  端口5173已被占用${NC}"
    read -p "是否停止现有进程并重启？[y/N]: " restart_frontend
    if [ "$restart_frontend" = "y" ] || [ "$restart_frontend" = "Y" ]; then
        # 查找并停止Node进程
        PID=$(lsof -ti:5173)
        if [ -n "$PID" ]; then
            kill -9 $PID
            echo "已停止进程 $PID"
            sleep 2
        fi
    else
        echo "跳过前端启动"
        cd ../..
        echo ""
    fi
fi

# 启动前端（后台运行）
echo "启动前端服务（端口5173）..."
nohup npm run dev > /tmp/prs-frontend.log 2>&1 &
FRONTEND_PID=$!

cd ../..
echo -e "${GREEN}✅${NC} 前端启动中 (PID: $FRONTEND_PID)"
echo "   日志文件: /tmp/prs-frontend.log"

# 等待前端启动
echo "等待前端服务启动..."
for i in {1..20}; do
    if curl -s http://localhost:5173 >/dev/null 2>&1; then
        echo -e "${GREEN}✅${NC} 前端服务启动成功"
        break
    fi
    if [ $i -eq 20 ]; then
        echo -e "${YELLOW}⚠️  前端服务启动超时，请检查日志${NC}"
    fi
    sleep 2
done

echo ""

# ============================================================================
# 服务验证
# ============================================================================

echo "🔍 [5/6] 服务验证..."

# 检查后端
if curl -s http://localhost:21050/v1/dimension/table/list >/dev/null 2>&1; then
    echo -e "${GREEN}✅${NC} 后端服务正常 (http://localhost:21050)"
else
    echo -e "${RED}❌ 后端服务异常${NC}"
fi

# 检查前端
if curl -s http://localhost:5173 >/dev/null 2>&1; then
    echo -e "${GREEN}✅${NC} 前端服务正常 (http://localhost:5173)"
else
    echo -e "${RED}❌ 前端服务异常${NC}"
fi

# 检查数据库
if mysql -u root -p900110 -e "SELECT 1" >/dev/null 2>&1; then
    echo -e "${GREEN}✅${NC} 数据库连接正常"
else
    echo -e "${RED}❌ 数据库连接失败${NC}"
fi

# 检查Redis（可选）
if command -v redis-cli &> /dev/null; then
    if redis-cli ping 2>/dev/null | grep -q "PONG"; then
        echo -e "${GREEN}✅${NC} Redis服务正常"
    fi
fi

echo ""

# ============================================================================
# 访问信息
# ============================================================================

echo "=========================================="
echo "  🎉 系统启动完成！"
echo "=========================================="
echo ""
echo "📱 访问地址："
echo "   前端应用: http://localhost:5173"
echo "   后端API:  http://localhost:21050"
echo "   API文档:  http://localhost:21050/doc.html"
echo ""
echo "📋 进程信息："
echo "   后端PID: $BACKEND_PID"
echo "   前端PID: $FRONTEND_PID"
echo ""
echo "📄 日志文件："
echo "   后端日志: tail -f /tmp/prs-backend.log"
echo "   前端日志: tail -f /tmp/prs-frontend.log"
echo ""
echo "🛑 停止服务："
echo "   kill $BACKEND_PID  # 停止后端"
echo "   kill $FRONTEND_PID # 停止前端"
echo ""
echo "=========================================="
