#!/bin/bash
# PRS指标定义系统 - 目录重组脚本
# 版本: v1.0
# 日期: 2026-03-07
# 说明: 重组项目目录结构，移动文档、脚本、测试文件到合适位置

set -e  # 遇到错误立即退出

echo "=========================================="
echo "  PRS指标定义系统 - 目录重组脚本"
echo "=========================================="
echo ""

# 颜览将要执行的操作
echo "📋 执行计划预览："
echo "  1. 创建新的目录结构"
echo "  2. 移动 28 个Markdown文档"
echo "  3. 移动 3 个Shell脚本"
echo "  4. 移动测试目录"
echo "  5. 删除 12+ 个备份文件"
echo "  6. 创建文档索引"
echo ""
read -p "是否继续执行？(y/n): " confirm

if [ "$confirm" != "y" ]; then
    echo "❌ 操作已取消"
    exit 0
fi

echo ""
echo "🚀 开始执行目录重组..."
echo ""

# ============================================================================
# Step 1: 创建新目录
# ============================================================================
echo "📁 [1/6] 创建新目录结构..."

# 创建文档目录结构
mkdir -p docs/design
mkdir -p docs/development
mkdir -p docs/reports/code-review
mkdir -p docs/reports/test
mkdir -p docs/reports/fix
mkdir -p docs/features
mkdir -p docs/guides

# 创建脚本目录
mkdir -p scripts/test
mkdir -p scripts/setup

# 创建测试目录
mkdir -p tests/reports
mkdir -p tests/cases

# 创建归档目录
mkdir -p archive/old

echo "   ✅ 新目录创建完成"

# ============================================================================
# Step 2: 移动设计文档
# ============================================================================
echo ""
echo "📁 [2/6] 移动设计文档..."

# 移动设计文档（如果存在）
[ -f "metric-definition-design.md" ] && mv metric-definition-design.md docs/design/ && echo "   ✅ metric-definition-design.md → docs/design/"
[ -f "SYSTEM_DESIGN_DOC_v3.0.md" ] && mv SYSTEM_DESIGN_DOC_v3.0.md docs/design/ && echo "   ✅ SYSTEM_DESIGN_DOC_v3.0.md → docs/design/"

# ============================================================================
# Step 3: 移动开发文档
# ============================================================================
echo ""
echo "📁 [3/6] 移动开发文档..."

# 复制README到docs/（保留原位置）
[ -f "README.md" ] && cp README.md docs/development/ && echo "   ✅ README.md → docs/development/ (副本)"

# 移动其他开发文档
[ -f "QUICK_START.md" ] && mv QUICK_START.md docs/development/ && echo "   ✅ QUICK_START.md → docs/development/"
[ -f "PROGRESS.md" ] && mv PROGRESS.md docs/development/ && echo "   ✅ PROGRESS.md → docs/development/"
[ -f "TODO.md" ] && mv TODO.md docs/development/ && echo "   ✅ TODO.md → docs/development/"
[ -f "AGENTS.md" ] && mv AGENTS.md docs/development/ 2>/dev/null || true

# ============================================================================
# Step 4: 移动报告文档
# ============================================================================
echo ""
echo "📁 [4/6] 移动报告文档..."

# 代码审查报告
[ -f "CODE_REVIEW_REPORT.md" ] && mv CODE_REVIEW_REPORT.md docs/reports/code-review/CODE_REVIEW_REPORT_V1.md && echo "   ✅ CODE_REVIEW_REPORT.md → docs/reports/code-review/"
[ -f "CODE_REVIEW_REPORT_v2.0.md" ] && cp CODE_REVIEW_REPORT_v2.0.md docs/reports/code-review/CODE_REVIEW_REPORT.md && echo "   ✅ CODE_REVIEW_REPORT_v2.0.md → docs/reports/code-review/"

# 测试报告
[ -f "DEEP_TEST_REPORT_2026-03-06.md" ] && mv DEEP_TEST_REPORT_2026-03-06.md docs/reports/test/ 2>/dev/null || true
[ -f "DEEP_TEST_REPORT.md" ] && mv DEEP_TEST_REPORT.md docs/reports/test/ 2>/dev/null || echo "   ⚠️  DEEP_TEST_REPORT.md 不存在或已移动"
[ -f "COMPREHENSIVE_TEST_REPORT_2026-03-07.md" ] && mv COMPREHENSIVE_TEST_REPORT_2026-03-07.md docs/reports/test/ 2>/dev/null || true
[ -f "FINAL_COMPREHENSIVE_TEST_REPORT.md" ] && mv FINAL_COMPREHENSIVE_TEST_REPORT.md docs/reports/test/FINAL_COMPREHENSIVE_TEST_REPORT_OLD.md 2>/dev/null || true
[ -f "FRONTEND_TEST_REPORT.md" ] && mv FRONTEND_TEST_REPORT.md docs/reports/test/ 2>/dev/null || true
[ -f "FULL_TEST_REPORT_2026-03-06.md" ] && mv FULL_TEST_REPORT_2026-03-06.md docs/reports/test/ 2>/dev/null || true
[ -f "TEST_COMPLETION_SUMMARY.md" ] && mv TEST_COMPLETION_SUMMARY.md docs/reports/test/ 2>/dev/null || true
[ -f "TEST_REPORT_Metric_Calculation_2026-03-06.md" ] && mv TEST_REPORT_Metric_Calculation_2026-03-06.md docs/reports/test/ 2>/dev/null || true
[ -f "TEST_SUMMARY_2026-03-06.md" ] && mv TEST_SUMMARY_2026-03-06.md docs/reports/test/ 2>/dev/null || true
[ -f "PROJECT_ACCEPTANCE_REPORT.md" ] && mv PROJECT_ACCEPTANCE_REPORT.md docs/reports/test/ 2>/dev/null || true

# 修复报告
[ -f "SQL_GENERATOR_FIX_SUMMARY.md" ] && mv SQL_GENERATOR_FIX_SUMMARY.md docs/reports/fix/ 2>/dev/null || true
[ -f "FINAL_FIX_SUMMARY.md" ] && mv FINAL_FIX_SUMMARY.md docs/reports/fix/ 2>/dev/null || true
[ -f "FIX_PROGRESS_REPORT.md" ] && mv FIX_PROGRESS_REPORT.md docs/reports/fix/ 2>/dev/null || true
[ -f "ULTIMATE_FIX_COMPLETION_REPORT.md" ] && mv ULTIMATE_FIX_COMPLETION_REPORT.md docs/reports/fix/ 2>/dev/null || true

# 进度报告（重新命名）
[ -f "FINAL_PROGRESS_REPORT.md" ] && mv FINAL_PROGRESS_REPORT.md docs/reports/PROGRESS_FINAL.md 2>/dev/null || true
[ -f "FINAL_TEST_SUMMARY.md" ] && mv FINAL_TEST_SUMMARY.md docs/reports/test/FINAL_TEST_SUMMARY.md 2>/dev/null || true

# 数据库和维度指南
[ -f "DATABASE_SCHEMA_FIX_GUIDE.md" ] && mv DATABASE_SCHEMA_FIX_GUIDE.md docs/guides/ 2>/dev/null || true
[ -f "DIMENSION_FIELD_MAPPING_FIX_PLAN.md" ] && mv DIMENSION_FIELD_MAPPING_FIX_PLAN.md docs/guides/ 2>/dev/null || true

# ============================================================================
# Step 5: 移动功能文档
# ============================================================================
echo ""
echo "📁 [5/6] 移动功能和指南文档..."

# 功能文档
[ -f "COMPOUND_METRIC_ALIAS_FEATURE.md" ] && mv COMPOUND_METRIC_ALIAS_FEATURE.md docs/features/ 2>/dev/null || true

# 指南文档
[ -f "QUICK_FIX_GUIDE.md" ] && mv QUICK_FIX_GUIDE.md docs/guides/ 2>/dev/null || true
[ -f "QUICK_TEST_REFERENCE.md" ] && mv QUICK_TEST_REFERENCE.md docs/guides/ 2>/dev/null || true

echo "   ✅ 功能和指南文档移动完成"

# ============================================================================
# Step 6: 移动脚本
# ============================================================================
echo ""
echo "📁 [6/6] 移动脚本..."

# 移动测试脚本
[ -f "test-system.sh" ] && mv test-system.sh scripts/test/ && echo "   ✅ test-system.sh → scripts/test/"
[ -f "auto-loop.sh" ] && mv auto-loop.sh scripts/test/ && echo "   ✅ auto-loop.sh → scripts/test/"
[ -f "start-system.sh" ] && mv start-system.sh scripts/setup/ && echo "   ✅ start-system.sh → scripts/setup/"

# 移动其他脚本（如果存在）
[ -f "test-all-apis.sh" ] && [ -d "scripts" ] && mv test-all-apis.sh scripts/ 2>/dev/null || true

echo "   ✅ 脚本移动完成"

# ============================================================================
# Step 7: 移动测试文件
# ============================================================================
echo ""
echo "📁 移动测试文件..."

# 移动测试报告目录
if [ -d "test-reports" ]; then
    mv test-reports/* tests/reports/ 2>/dev/null || true
    rmdir test-reports 2>/dev/null || true
    echo "   ✅ test-reports/ → tests/reports/"
fi

# 移动测试用例文档
[ -f "test-cases-full-flow.md" ] && mv test-cases-full-flow.md tests/cases/ 2>/dev/null || true

# ============================================================================
# Step 8: 清理备份文件
# ============================================================================
echo ""
echo "🗑️  清理备份文件..."

# 计数并删除.bak文件
bak_count=$(find . -name "*.bak*" -type f 2>/dev/null | wc -l | tr -d ' ')
if [ "$bak_count" -gt 0 ]; then
    find . -name "*.bak*" -type f -delete
    echo "   ✅ 删除了 $bak_count 个备份文件"
else
    echo "   ℹ️  未找到.bak文件"
fi

# ============================================================================
# Step 9: 清理loop临时文件
# ============================================================================
if [ -f ".loop_prompt.md" ]; then
    mv .loop_prompt.md archive/ 2>/dev/null || echo "   ⚠️  .loop_prompt.md 已归档"
fi

# ============================================================================
# Step 10: 创建文档索引
# ============================================================================
echo ""
echo "📄 创建文档索引..."

cat > docs/INDEX.md << 'EOF'
# PRS指标定义系统 - 文档索引

> **最后更新**: 2026-03-07
> **文档版本**: v2.0

---

## 🚀 快速导航

### 📖 项目文档
- [项目概述](../README.md) - 项目介绍和快速开始
- [开发指南](../CLAUDE.md) - 开发规范和最佳实践

---

## 📚 文档分类

### 🎯 设计文档

完整系统设计和架构说明：

- **[完整系统设计](design/metric-definition-design.md)** - v2.10.0，7步完整流程设计
- **[系统设计文档v3.0](design/SYSTEM_DESIGN_DOC_v3.0.md)** - 基于代码扫描的设计文档

### 🛠️ 开发文档

快速开始和项目进度：

- **[快速开始](development/QUICK_START.md)** - 环境配置和启动步骤
- **[项目进度](development/PROGRESS.md)** - 功能实现进度
- **[任务清单](development/TODO.md)** - 待办事项和优先级

### 📊 报告文档

#### 代码审查
- **[代码审查报告v2.0](reports/code-review/CODE_REVIEW_REPORT.md)** ⭐ - 完整的代码质量审查报告
- **[执行摘要](../REVIEW_EXECUTIVE_SUMMARY.md)** - 快速概览和行动计划

#### 测试报告
- **[深度测试报告](reports/test/DEEP_TEST_REPORT.md)**
- **[前端测试报告](reports/test/FRONTEND_TEST_REPORT.md)**
- **[项目验收报告](reports/test/PROJECT_ACCEPTANCE_REPORT.md)**

#### 修复报告
- **[SQL生成器修复总结](reports/fix/SQL_GENERATOR_FIX_SUMMARY.md)**
- **[最终修复总结](reports/fix/FINAL_FIX_SUMMARY.md)**

### ✨ 功能文档

- **[复合指标别名功能](features/COMPOUND_METRIC_ALIAS_FEATURE.md)**

### 📖 指南文档

- **[快速修复指南](guides/QUICK_FIX_GUIDE.md)**
- **[数据库架构修复指南](guides/DATABASE_SCHEMA_FIX_GUIDE.md)**
- **[维度字段映射修复计划](guides/DIMENSION_FIELD_MAPPING_FIX_PLAN.md)**

---

## 🎯 按主题查找

### 架构与设计
- [系统设计文档v3.0](design/SYSTEM_DESIGN_DOC_v3.0.md)
- [完整系统设计](design/metric-definition-design.md)

### 开发指南
- [开发指南](../CLAUDE.md)
- [快速开始](development/QUICK_START.md)

### 问题排查
- [快速修复指南](guides/QUICK_FIX_GUIDE.md)
- [代码审查报告](reports/code-review/CODE_REVIEW_REPORT.md)

### 测试相关
- [深度测试报告](reports/test/DEEP_TEST_REPORT.md)
- [项目验收报告](reports/test/PROJECT_ACCEPTANCE_REPORT.md)

---

## 📝 文档维护

### 文档更新规范

1. **设计文档** - 功能变更时更新
2. **开发文档** - 每周更新进度
3. **测试报告** - 测试完成后归档
4. **修复报告** - 问题修复后归档

### 文档命名规范

- 使用英文文件名（避免中文路径问题）
- 使用连字符分隔单词（MY_DOCUMENT.md）
- 报告类文档包含日期（REPORT_YYYY-MM-DD.md）
- 版本号使用vX.Y.Z格式（v1.0.0.md）

---

**文档维护**: 开发团队
**最后更新**: 2026-03-07
EOF

echo "   ✅ 文档索引创建完成: docs/INDEX.md"

# ============================================================================
# Step 11: 更新.gitignore
# ============================================================================
echo ""
echo "📝 更新.gitignore..."

# 添加到.gitignore（如果不存在）
if ! grep -q "\.bak\*" .gitignore 2>/dev/null; then
    echo "" >> .gitignore
    echo "# 备份文件" >> .gitignore
    echo "*.bak*" >> .gitignore
    echo "*_old" >> .gitignore
    echo "*_backup*" >> .gitignore
    echo "编译和临时文件" >> .gitignore
fi

echo "   ✅ .gitignore已更新"

# ============================================================================
# 完成
# ============================================================================
echo ""
echo "=========================================="
echo "  ✅ 目录重组完成！"
echo "=========================================="
echo ""
echo "📊 重组结果："
echo "  - 文档已整理到 docs/ 目录"
echo "  - 脚本已整理到 scripts/ 目录"
echo "  - 测试文件已整理到 tests/ 目录"
echo "  - 备份文件已删除"
echo "  - 文档索引已创建"
echo ""
echo "📖 下一步："
echo "  1. 查看文档索引: cat docs/INDEX.md"
echo "  2. 阅读审查报告: cat docs/reports/code-review/CODE_REVIEW_REPORT.md"
echo "  3. 查看执行摘要: cat REVIEW_EXECUTIVE_SUMMARY.md"
echo ""
echo "🔗 快速链接："
echo "  - 文档首页: docs/INDEX.md"
echo "  - 设计文档: docs/design/"
echo "  - 开发指南: docs/development/"
echo "  - 测试报告: docs/reports/test/"
echo ""
