#!/bin/bash
# 架构扫描系统快速启动脚本

set -e

echo "==================================="
echo "架构扫描系统 - 快速启动"
echo "==================================="
echo ""

# 颜色定义
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# 项目根目录
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

echo "项目根目录: $PROJECT_ROOT"
echo ""

# 检查Python环境
echo -e "${YELLOW}步骤 1: 检查Python环境...${NC}"
if ! command -v python3 &> /dev/null; then
    echo -e "${RED}错误: 未找到python3，请先安装Python 3.7+${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Python版本: $(python3 --version)${NC}"

# 安装Python依赖
echo ""
echo -e "${YELLOW}步骤 2: 安装Python依赖...${NC}"
pip3 install -r "$PROJECT_ROOT/scripts/architecture-scanner/requirements.txt"
echo -e "${GREEN}✓ Python依赖安装完成${NC}"

# 检查MySQL
echo ""
echo -e "${YELLOW}步骤 3: 检查MySQL连接...${NC}"
if mysql -u root -p900110 -e "USE ads;" &> /dev/null; then
    echo -e "${GREEN}✓ MySQL连接正常${NC}"
else
    echo -e "${YELLOW}MySQL连接失败，尝试创建表...${NC}"
    mysql -u root -p900110 ads < "$PROJECT_ROOT/sql/architecture-tables.sql"
    echo -e "${GREEN}✓ 数据库表创建完成${NC}"
fi

# 检查后端
echo ""
echo -e "${YELLOW}步骤 4: 检查后端服务...${NC}"
BACKEND_DIR="$PROJECT_ROOT/backend/gdgp-metric/gdgp-metric-provider"
if [ ! -d "$BACKEND_DIR" ]; then
    echo -e "${RED}错误: 后端目录不存在${NC}"
    exit 1
fi
echo -e "${GREEN}✓ 后端目录存在${NC}"

# 检查前端
echo ""
echo -e "${YELLOW}步骤 5: 检查前端应用...${NC}"
FRONTEND_DIR="$PROJECT_ROOT/frontend/metric-app"
if [ ! -d "$FRONTEND_DIR" ]; then
    echo -e "${RED}错误: 前端目录不存在${NC}"
    exit 1
fi
echo -e "${GREEN}✓ 前端目录存在${NC}"

# 检查并安装G6
echo ""
echo -e "${YELLOW}步骤 6: 检查前端依赖（包括@antv/g6）...${NC}"
cd "$FRONTEND_DIR"
if ! npm list @antv/g6 &> /dev/null; then
    echo -e "${YELLOW}安装@antv/g6...${NC}"
    npm install @antv/g6
fi
echo -e "${GREEN}✓ 前端依赖完整${NC}"

# 返回项目根目录
cd "$PROJECT_ROOT"

echo ""
echo -e "${GREEN}==================================="
echo "✓ 环境检查完成！"
echo "===================================${NC}"
echo ""
echo "启动步骤："
echo ""
echo "1. 启动后端服务:"
echo "   cd $BACKEND_DIR"
echo "   mvn spring-boot:run"
echo ""
echo "2. 启动前端应用（新终端）:"
echo "   cd $FRONTEND_DIR"
echo "   npm run dev"
echo ""
echo "3. 访问架构页面:"
echo "   http://localhost:5173/system/architecture"
echo ""
echo "4. 点击'触发扫描'按钮开始扫描"
echo ""
echo -e "${GREEN}准备就绪！${NC}"
