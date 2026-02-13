#!/bin/bash
# check_alerts.sh
# 自动生成时间：2026-02-02 14:55:57

# 设置错误时终止
set -e

# 配置
PYTHON_EXE="{python3}"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
CONFIG_FILE="{config_path}"
DB_HOST="{db_host}"
DB_PORT="{db_port}"
DB_NAME="{db_name}"
DB_USER="{db_user}"
CHECK_TYPE="{check_type}"

echo "========================================"
echo "全风系统预警检查脚本"
echo "========================================"
echo "检查类型: $CHECK_TYPE"
echo "配置文件: $CONFIG_FILE"
echo "数据库: $DB_HOST:$DB_PORT/$DB_NAME"
echo "检查时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo "========================================"
echo ""

# 执行Python脚本
$PYTHON_EXE $SCRIPT_DIR/check_alerts.py \
    --type $CHECK_TYPE \
    --config $CONFIG_FILE

echo ""
echo "========================================"
echo "预警检查执行完成"
echo "========================================"
