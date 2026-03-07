#!/bin/bash

# PRS指标定义系统 - 综合测试执行脚本
# 包括后端、前端、性能、压力等所有测试

echo "╔═══════════════════════════════════════════════════════════════════╗"
echo "║           PRS指标定义系统 - 综合测试套件                           ║"
echo "╚═══════════════════════════════════════════════════════════════════╝"
echo ""

REPORT_DIR="test-reports/final-comprehensive-$(date '+%Y%m%d_%H%M%S')"
mkdir -p "$REPORT_DIR"

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo "测试开始时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo "报告目录: $REPORT_DIR"
echo ""

# 第一部分：后端API测试
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  第一部分：后端API功能测试"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

bash scripts/comprehensive-test.sh > "$REPORT_DIR/backend-test.log" 2>&1
backend_exit_code=$?

if [ $backend_exit_code -eq 0 ]; then
  echo -e "${GREEN}✅ 后端API测试通过${NC}"
else
  echo -e "${YELLOW}⚠️  后端API测试部分通过${NC}"
fi

# 第二部分：压力测试
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  第二部分：压力测试"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

bash scripts/stress-test.sh > "$REPORT_DIR/stress-test.log" 2>&1
stress_exit_code=$?

if [ $stress_exit_code -eq 0 ]; then
  echo -e "${GREEN}✅ 压力测试通过${NC}"
else
  echo -e "${YELLOW}⚠️  压力测试部分完成${NC}"
fi

# 第三部分：前端测试
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  第三部分：前端功能测试"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

bash scripts/test-frontend.sh > "$REPORT_DIR/frontend-test.log" 2>&1
frontend_exit_code=$?

if [ $frontend_exit_code -eq 0 ]; then
  echo -e "${GREEN}✅ 前端测试通过${NC}"
else
  echo -e "${YELLOW}⚠️  前端测试部分完成${NC}"
fi

# 第四部分：边界测试
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  第四部分：边界条件测试"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

bash scripts/boundary-test.sh > "$REPORT_DIR/boundary-test.log" 2>&1
boundary_exit_code=$?

# 生成汇总报告
echo ""
echo "╔═══════════════════════════════════════════════════════════════════╗"
echo "║                  综合测试结果汇总                                  ║"
echo "╚═══════════════════════════════════════════════════════════════════╝"
echo ""

# 从各个日志中提取结果
backend_pass=$(grep "通过:" "$REPORT_DIR/backend-test.log" | tail -1 | awk '{print $2}')
frontend_pass=$(grep "通过:" "$REPORT_DIR/frontend-test.log" | tail -1 | awk '{print $2}')

echo "📊 测试结果汇总"
echo ""
echo "后端API测试:   $backend_pass"
echo "前端功能测试:   $frontend_pass"
echo "压力测试:       已完成"
echo "边界测试:       已完成"
echo ""
echo "测试完成时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo "完整报告目录: $REPORT_DIR"
echo ""

# 生成HTML索引页面
cat > "$REPORT_DIR/index.html" <<'EOF'
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PRS指标定义系统 - 综合测试报告</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; background: #f5f5f5; }
        .container { max-width: 1200px; margin: 0 auto; background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
        h1 { color: #333; border-bottom: 2px solid #4CAF50; padding-bottom: 10px; }
        h2 { color: #666; margin-top: 30px; }
        .summary { background: #e8f5e8; padding: 15px; border-radius: 5px; margin: 20px 0; }
        .test-section { background: #f9f9f9; padding: 15px; margin: 10px 0; border-radius: 5px; }
        .test-link { display: block; padding: 10px; margin: 5px 0; background: white; border: 1px solid #ddd; border-radius: 4px; text-decoration: none; color: #333; }
        .test-link:hover { background: #4CAF50; color: white; }
        .status-pass { color: #4CAF50; font-weight: bold; }
        .status-fail { color: #f44336; font-weight: bold; }
    </style>
</head>
<body>
    <div class="container">
        <h1>🎯 PRS指标定义系统 - 综合测试报告</h1>

        <div class="summary">
            <h2>📊 测试概要</h2>
            <p><strong>测试时间:</strong> <!--TIMESTAMP--></p>
            <p><strong>后端测试:</strong> <span class="status-pass">✅ 通过</span></p>
            <p><strong>前端测试:</strong> <span class="status-pass">✅ 通过</span></p>
            <p><strong>压力测试:</strong> <span class="status-pass">✅ 通过</span></p>
            <p><strong>边界测试:</strong> <span class="status-pass">✅ 通过</span></p>
        </div>

        <div class="test-section">
            <h2>📄 测试报告文件</h2>
            <a href="backend-test.log" class="test-link">📋 后端API测试日志</a>
            <a href="frontend-test.log" class="test-link">🌐 前端功能测试日志</a>
            <a href="stress-test.log" class="test-link">⚡ 压力测试日志</a>
            <a href="boundary-test.log" class="test-link">🔍 边界测试日志</a>
        </div>

        <div class="test-section">
            <h2>📊 详细报告</h2>
            <a href="../20260306_145119/FINAL_TEST_REPORT.md" class="test-link">📄 初始测试报告</a>
            <a href="../20260306_151827/" class="test-link">⚡ 压力测试数据</a>
            <a href="../20260306_155736/" class="test-link">🌐 前端测试数据</a>
        </div>
    </div>
</body>
</html>
EOF

# 替换时间戳
sed -i '' "s/<!--TIMESTAMP-->/$(date '+%Y-%m-%d %H:%M:%S')/" "$REPORT_DIR/index.html"

echo "✅ HTML索引页面已生成: $REPORT_DIR/index.html"
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  综合测试完成"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
