#!/bin/bash
# PRS Design 项目依赖安装脚本
# 适用于 macOS (Intel & Apple Silicon)

set -e  # 遇到错误立即退出

echo "=========================================="
echo "PRS Design 项目依赖安装"
echo "=========================================="
echo ""

# 颜色定义
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# 检查是否有管理员权限
if [ "$EUID" -ne 0 ]; then
    echo -e "${YELLOW}注意: 某些操作可能需要管理员权限${NC}"
    echo "如果提示输入密码，请输入你的 macOS 用户密码"
    echo ""
fi

# ============================================
# 1. 安装 Homebrew (如果还没有)
# ============================================
echo -e "${GREEN}[1/6] 检查 Homebrew...${NC}"
if ! command -v brew &> /dev/null; then
    echo "Homebrew 未安装，正在安装..."
    /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"

    # 配置 Homebrew 环境变量
    if [[ $(uname -m) == 'arm64' ]]; then
        # Apple Silicon
        echo 'eval "$(/opt/homebrew/bin/brew shellenv)"' >> ~/.zshrc
        eval "$(/opt/homebrew/bin/brew shellenv)"
    else
        # Intel
        echo 'eval "$(/usr/local/bin/brew shellenv)"' >> ~/.zshrc
        eval "$(/usr/local/bin/brew shellenv)"
    fi

    echo -e "${GREEN}✓ Homebrew 安装完成${NC}"
else
    echo -e "${GREEN}✓ Homebrew 已安装: $(brew --version)${NC}"
fi
echo ""

# ============================================
# 2. 安装 Java (OpenJDK 17)
# ============================================
echo -e "${GREEN}[2/6] 安装 Java...${NC}"
if ! command -v java &> /dev/null; then
    brew install openjdk@17

    # 配置 JAVA_HOME
    if [[ $(uname -m) == 'arm64' ]]; then
        echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 17)' >> ~/.zshrc
        echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.zshrc
    else
        echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 17)' >> ~/.zshrc
        echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.zshrc
    fi

    # 立即生效
    export JAVA_HOME=$(/usr/libexec/java_home -v 17)
    export PATH=$JAVA_HOME/bin:$PATH

    echo -e "${GREEN}✓ Java 安装完成${NC}"
else
    echo -e "${GREEN}✓ Java 已安装: $(java -version 2>&1 | head -1)${NC}"
fi
echo ""

# ============================================
# 3. 安装 Maven
# ============================================
echo -e "${GREEN}[3/6] 安装 Maven...${NC}"
if ! command -v mvn &> /dev/null; then
    brew install maven
    echo -e "${GREEN}✓ Maven 安装完成${NC}"
else
    echo -e "${GREEN}✓ Maven 已安装: $(mvn -version | head -1)${NC}"
fi
echo ""

# ============================================
# 4. 安装 MySQL
# ============================================
echo -e "${GREEN}[4/6] 安装 MySQL...${NC}"
if ! command -v mysql &> /dev/null; then
    brew install mysql

    # 启动 MySQL 服务
    brew services start mysql

    echo -e "${YELLOW}等待 MySQL 启动...${NC}"
    sleep 5

    echo -e "${GREEN}✓ MySQL 安装完成${NC}"
    echo -e "${YELLOW}请手动执行以下命令设置 root 密码:${NC}"
    echo "  mysql_secure_installation"
else
    echo -e "${GREEN}✓ MySQL 已安装${NC}"
    # 确保 MySQL 正在运行
    brew services start mysql || true
fi
echo ""

# ============================================
# 5. 安装 Redis
# ============================================
echo -e "${GREEN}[5/6] 安装 Redis...${NC}"
if ! command -v redis-cli &> /dev/null; then
    brew install redis

    # 启动 Redis 服务
    brew services start redis

    echo -e "${GREEN}✓ Redis 安装完成${NC}"
else
    echo -e "${GREEN}✓ Redis 已安装${NC}"
    # 确保 Redis 正在运行
    brew services start redis || true
fi
echo ""

# ============================================
# 6. 验证安装
# ============================================
echo -e "${GREEN}[6/6] 验证安装...${NC}"
echo ""

echo "Java 版本:"
java -version 2>&1 | head -1 || echo "  ❌ Java 未正确安装"
echo ""

echo "Maven 版本:"
mvn -version | head -1 || echo "  ❌ Maven 未正确安装"
echo ""

echo "MySQL 状态:"
brew services list | grep mysql || echo "  ⚠️  MySQL 服务状态未知"
echo ""

echo "Redis 状态:"
brew services list | grep redis || echo "  ⚠️  Redis 服务状态未知"
echo ""

# ============================================
# 7. 初始化数据库
# ============================================
echo -e "${GREEN}==========================================${NC}"
echo -e "${GREEN}安装完成！${NC}"
echo -e "${GREEN}==========================================${NC}"
echo ""
echo -e "${YELLOW}下一步操作:${NC}"
echo ""
echo "1. 重新加载 shell 配置:"
echo "   source ~/.zshrc"
echo ""
echo "2. 设置 MySQL root 密码:"
echo "   mysql_secure_installation"
echo "   然后创建数据库:"
echo "   mysql -u root -p"
echo "   CREATE DATABASE ads;"
echo ""
echo "3. 初始化项目数据库:"
echo "   cd $(pwd)"
echo "   mysql -u root -p ads < backend/gdgp-metric/gdgp-metric-provider/src/main/resources/sql/schema/init-database.sql"
echo ""
echo "4. 启动后端服务:"
echo "   cd backend/gdgp-metric/gdgp-metric-provider && mvn spring-boot:run"
echo ""
echo "5. 前端已在运行: http://localhost:5173/"
echo ""
echo -e "${GREEN}==========================================${NC}"
