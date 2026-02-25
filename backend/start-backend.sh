#!/bin/bash

# PRS指标定义模块 - 后端启动脚本

# 设置环境变量
export M2_HOME=/opt/homebrew/Cellar/maven/3.9.12
export M2=$M2_HOME/bin/mvn
export JAVA_VERSION=1.8
export PROJECT_DIR="/Users/gonghang/Desktop/产品/prs-design/backend/gdgp-metric"
export PROVIDER_DIR="$PROJECT_DIR/gdgp-metric/gdgp-metric-provider"

POM_FILE="$PROJECT_DIR/pom.xml"

# 切换到项目目录
cd "$PROJECT_DIR" || exit 1

echo "========================================="
echo "  项目目录: $PROJECT_DIR"
echo " Provider目录: $PROVIDER_DIR"
echo "==========================================="
echo ""
echo "正在启动Spring Boot应用..."
echo ""

# 检查pom.xml是否存在
if [ ! -f "$POM_FILE" ]; then
    echo "❌ 错误: pom.xml 不存在，请先构建项目"
    exit 1
fi

# 使用Maven的spring-boot:run命令启动
cd "$PROVIDER_DIR" || exit 1
mvn spring-boot:run
echo ""
echo "==========================================="
echo "启动成功！后端运行在 http://localhost:21050"
echo ""