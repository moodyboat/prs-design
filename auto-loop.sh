#!/bin/bash
# ========================================
# Claude 自动循环执行器 (基于 Ralph 技术)
# ========================================
# 原理：使用 claude -c 继续会话 + 循环检测
# 参考：https://github.com/frankbria/ralph-claude-code
# ========================================

set -e

TODO_FILE="todo.md"
CHANGELOG_FILE="changelog.md"
ERROR_LOG="error.log"
LOG_DIR=".claude_logs"

# 创建日志目录
mkdir -p "$LOG_DIR"

# 颜色
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m'

# 显示进度
show_progress() {
    local total=$(grep -cE "^\- \[" "$TODO_FILE" 2>/dev/null || echo 0)
    local done=$(grep -cE "^\- \[x\]" "$TODO_FILE" 2>/dev/null || echo 0)
    local todo=$(grep -cE "^\- \[ \]" "$TODO_FILE" 2>/dev/null || echo 0)

    [ "$total" -eq 0 ] && return

    local percent=$((done * 100 / total))

    echo ""
    echo -e "${CYAN}📊 进度${NC}"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "  总数: $total"
    echo "  ✅ 完成: $done ($percent%)"
    echo "  ⏳ 待办: $todo"
    echo ""
}

# 主循环
echo -e "${CYAN}╔═══════════════════════════════════════════╗${NC}"
echo -e "${CYAN}║   Claude 自动循环执行器                   ║${NC}"
echo -e "${CYAN}║   基于 Ralph 技术                         ║${NC}"
echo -e "${CYAN}╚═══════════════════════════════════════════╝${NC}"
echo ""

show_progress

# 创建初始任务prompt
cat > .loop_prompt.md << 'EOF'
# 自动开发循环

你的任务是持续执行 todo.md 中的所有待办任务。

## 工作流程

1. **读取 todo.md**
2. **找到第一个 [ ] 任务**
3. **执行任务**:
   - 分析需求
   - 编写代码
   - 测试验证
4. **标记完成**: 修改 [ ] 为 [x]
5. **继续下一个任务**

## 重要规则

- ✅ **一次只做一个任务**
- ✅ **完成后必须更新 todo.md**
- ✅ **测试验证功能**
- ✅ **做完一个立即做下一个**

## 退出条件

只有在以下情况才停止:
- 所有 [ ] 任务都变成 [x]
- 遇到无法解决的错误

---

现在开始执行。从第一个 [ ] 任务开始，连续完成所有任务。
EOF

echo -e "${BLUE}📄 Prompt: .loop_prompt.md${NC}"
echo ""

# 检查是否已有会话
if [ -d ".claude" ]; then
    echo -e "${YELLOW}⚠️  检测到已有Claude会话${NC}"
    echo -e "${YELLOW}   将继续上次会话 (使用 -c 参数)${NC}"
    echo ""
fi

# 循环计数器
loop_count=0

# 主循环
while true; do
    loop_count=$((loop_count + 1))

    # 获取当前待办数
    todo_count=$(grep -cE "^\- \[ \]" "$TODO_FILE" 2>/dev/null || echo 0)

    if [ "$todo_count" -eq 0 ]; then
        echo -e "${GREEN}🎉 所有任务完成！${NC}"
        show_progress
        break
    fi

    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo -e "${BLUE}🔄 循环 #$loop_count (剩余 $todo_count 个任务)${NC}"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""

    # 日志文件
    LOG_FILE="$LOG_DIR/loop_${loop_count}_$(date +%Y%m%d_%H%M%S).log"

    # 使用 --dangerously-skip-permissions 跳过权限确认
    # 使用 -c 继续会话（如果已存在）
    # 使用 -p 非交互模式
    if [ "$loop_count" -eq 1 ]; then
        # 第一次：创建新会话
        echo -e "${BLUE}🚀 启动新会话...${NC}"
        claude --dangerously-skip-permissions \
               -p "$(cat .loop_prompt.md)" \
               2>&1 | tee "$LOG_FILE"
    else
        # 后续：继续会话
        echo -e "${BLUE}🔄 继续会话...${NC}"
        claude --dangerously-skip-permissions \
               -c \
               -p "继续执行todo.md中的剩余任务。完成一个任务后立即开始下一个。" \
               2>&1 | tee "$LOG_FILE"
    fi

    exit_code=$?

    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

    if [ $exit_code -eq 0 ]; then
        echo -e "${GREEN}✓ Claude完成 (Exit code: 0)${NC}"
    else
        echo -e "${YELLOW}⚠️  Claude退出 (Exit code: $exit_code)${NC}"
    fi

    # 显示进度
    show_progress

    # 检查是否有进展
    new_todo_count=$(grep -cE "^\- \[ \]" "$TODO_FILE" 2>/dev/null || echo 0)

    if [ "$new_todo_count" -eq "$todo_count" ]; then
        echo -e "${YELLOW}⚠️  未检测到进展 (待办数未变化)${NC}"
        echo ""

        read -p "是否继续尝试? (y=继续/n=停止/m=手动干预) " -n 1 -r
        echo

        case $REPLY in
            [Mm])
                echo -e "${YELLOW}手动干预模式${NC}"
                echo "请手动处理任务，完成后按回车继续..."
                read
                ;;
            [Nn])
                echo -e "${RED}❌ 停止执行${NC}"
                break
                ;;
            *)
                echo -e "${BLUE}继续尝试...${NC}"
                ;;
        esac
    fi

    # 短暂休息，避免API限流
    echo -e "${BLUE}⏳ 等待3秒...${NC}"
    sleep 3
done

echo ""
echo -e "${GREEN}╔═══════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║  执行完成                                 ║${NC}"
echo -e "${GREEN}║  共执行 $loop_count 次循环                         ║${NC}"
echo -e "${GREEN}╚═══════════════════════════════════════════╝${NC}"

# 清理
rm -f .loop_prompt.md
