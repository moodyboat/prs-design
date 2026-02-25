#!/bin/bash
# 测试架构扫描脚本

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
BATCH_ID="TEST_$(date +%s)"

echo "==================================="
echo "测试架构扫描"
echo "==================================="
echo ""
echo "批次ID: $BATCH_ID"
echo "项目根目录: $PROJECT_ROOT"
echo ""

# 执行扫描
echo "开始执行扫描..."
python3 "$PROJECT_ROOT/scripts/architecture-scanner/scanner.py" \
    --batch-id "$BATCH_ID" \
    --scan-type all \
    --project-root "$PROJECT_ROOT"

# 检查结果
RESULT_DIR="$PROJECT_ROOT/architecture-scan-results/$BATCH_ID"

echo ""
echo "==================================="
echo "扫描结果"
echo "==================================="

if [ -d "$RESULT_DIR" ]; then
    echo "✓ 结果目录: $RESULT_DIR"
    echo ""
    echo "文件列表:"
    ls -lh "$RESULT_DIR"
    echo ""

    if [ -f "$RESULT_DIR/summary.json" ]; then
        echo "摘要信息:"
        cat "$RESULT_DIR/summary.json" | python3 -m json.tool
    fi

    echo ""
    echo -e "\033[0;32m✓ 扫描成功！\033[0m"
    echo ""
    echo "节点数据: $RESULT_DIR/nodes.json"
    echo "边数据: $RESULT_DIR/edges.json"
    echo "摘要信息: $RESULT_DIR/summary.json"
else
    echo -e "\033[0;31m✗ 扫描失败，结果目录不存在\033[0m"
    exit 1
fi
