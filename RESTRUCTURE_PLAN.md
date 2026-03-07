# 目录结构重组方案

**目标**: 减少根目录目录数量，合并过程性文档

---

## 📊 当前结构（8个目录）

```
prs-design/
├── backend/    # 代码
├── frontend/   # 代码
├── sql/        # 数据库脚本
├── scripts/    # 脚本（45个文件，需要清理）
├── tests/      # 测试（50+个文件，需要清理）
├── docs/       # 文档（18个文件）
└── archive/    # 归档（大量历史文件）
```

## 🎯 建议结构（4个目录）

```
prs-design/
├── backend/           # 后端代码
├── frontend/          # 前端代码
├── docs/              # 所有文档和资源
│   ├── design/        # 设计文档
│   ├── development/   # 开发文档
│   ├── guides/        # 指南文档
│   ├── scripts/       # 脚本（合并）
│   ├── tests/         # 测试（合并）
│   ├── reports/       # 报告（合并）
│   ├── archive/       # 归档（合并）
│   └── sql/           # SQL脚本（合并）
└── .git/              # Git仓库
```

---

## 📁 整合计划

### Phase 1: 合并到 docs/

#### 1.1 sql/ → docs/sql/
```bash
mv sql docs/sql
```

#### 1.2 scripts/ → docs/scripts/
```bash
# 先清理，再合并
mv scripts docs/scripts
```

#### 1.3 tests/ → docs/tests/
```bash
# 先清理，再合并
mv tests docs/tests
```

#### 1.4 archive/ → docs/archive/
```bash
mv archive docs/archive
```

### Phase 2: 清理过程性文件

#### 2.1 清理 tests/reports/
```bash
# 只保留最新的测试报告
# 其他全部删除（不是归档，是删除）
find docs/tests/reports -name "20260306_*" -type d -exec rm -rf {} +
find docs/tests/reports -name "stress-test-*" -type d -exec rm -rf {} +
find docs/tests/reports -name "frontend-test-*" -type d -exec rm -rf {} +
find docs/tests/reports -name "final-comprehensive-*" -type d -exec rm -rf {} +
```

#### 2.2 清理 scripts/ 重复脚本
```bash
# 删除15个重复的测试脚本
rm docs/scripts/run-all-tests.sh
rm docs/scripts/test-complete-flow.sh
rm docs/scripts/test-compound-metric-complete.sh
rm docs/scripts/test-metric-script-generation.sh
rm docs/scripts/test-dimension-association.sh
rm docs/scripts/quick-test-compound-sql.sh
rm docs/scripts/configure-compound-metric.sh
rm docs/scripts/test-field-mapping.sh
rm docs/scripts/health-check.sh
rm docs/scripts/stress-test.sh
rm docs/scripts/boundary-test.sh
rm docs/scripts/test-frontend.sh
rm docs/scripts/comprehensive-test.sh
rm docs/scripts/test-all-apis.sh
# ... (共15个)
```

#### 2.3 删除过期demo
```bash
rm -rf docs/scripts/loan-metric-demo
rm -rf docs/scripts/api-based-demo
rm -rf docs/scripts/tools/architecture-scanner
rm -rf docs/scripts/archive
rm -rf docs/scripts/tests
```

#### 2.4 清理 sql/ 临时脚本
```bash
# 删除10个临时测试脚本
rm docs/sql/fix-*.sql
rm docs/sql/create-*.sql
rm docs/sql/test-*.sql
rm docs/sql/check-*.sql
rm docs/sql/insert-test-data.sql
```

#### 2.5 清理 archive/ 中文目录和过程文档
```bash
# 重命名中文目录
mv "docs/archive/过程文档" docs/archive/process-docs

# 删除大量过程性文件
rm -rf docs/archive/process-docs/测试文件/architecture-scan-results
rm -rf docs/archive/process-docs/临时脚本
rm -rf docs/archive/process-docs/清理报告
rm docs/archive/process-docs/测试文件/REAL_SCAN_REPORT.txt
rm docs/archive/process-docs/测试文件/test-pages.html
rm docs/archive/process-docs/临时脚本/system-architecture-visualization.html
```

#### 2.6 清理 .DS_Store
```bash
find . -name ".DS_Store" -type f -delete
```

---

## 📊 清理效果预估

| 项目 | 清理前 | 清理后 | 说明 |
|------|--------|--------|------|
| 根目录数 | 8个 | 4个 | ⬇️ 50% |
| scripts/ | 45个 | ~13个 | ⬇️ 71% |
| tests/ | 50+个 | ~2个 | ⬇️ 96% |
| docs/ | 18个 | 11个 | ⬇️ 39% |
| sql/ | 23个 | ~13个 | ⬇️ 43% |
| archive/ | 40+个 | ~10个 | ⬇️ 75% |
| **总计** | **~176个** | **~49个** | **⬇️ 72%** |

---

## ✅ 最终结构

```
prs-design/
├── README.md              # 项目说明
├── CLAUDE.md              # 开发指南
├── QUICK_START.md         # 快速启动
├── TODO.md                # 任务清单
├── quick-start.sh         # 启动脚本
│
├── backend/               # 后端代码
├── frontend/              # 前端代码
│
└── docs/                  # 📚 所有文档和资源
    ├── INDEX.md           # 文档索引
    ├── PROJECT_STRUCTURE.md  # 目录结构
    │
    ├── design/            # 设计文档
    │   ├── metric-definition-design.md
    │   └── SYSTEM_DESIGN_DOC_v3.0.md
    │
    ├── development/       # 开发文档
    │   ├── PROGRESS.md
    │   ├── README.md
    │   └── QUICK_START.md
    │
    ├── guides/            # 指南文档
    │   ├── QUICK_FIX_GUIDE.md
    │   ├── DATABASE_SCHEMA_FIX_GUIDE.md
    │   └── DIMENSION_FIELD_MAPPING_FIX_PLAN.md
    │
    ├── reports/           # 报告文档
    │   ├── code-review/
    │   │   └── CODE_REVIEW_REPORT_FINAL.md
    │   ├── test/
    │   │   └── COMPREHENSIVE_TEST_REPORT_2026-03-07.md
    │   └── fix/
    │       └── ULTIMATE_FIX_COMPLETION_REPORT.md
    │
    ├── features/          # 功能文档
    │   └── COMPOUND_METRIC_ALIAS_FEATURE.md
    │
    ├── scripts/           # 脚本（~13个）
    │   ├── test/
    │   │   ├── test-system.sh
    │   │   └── auto-loop.sh
    │   └── setup/
    │       ├── start-system.sh
    │       └── reorganize-project.sh
    │
    ├── tests/             # 测试（~2个）
    │   └── cases/
    │       └── test-cases-full-flow.md
    │
    ├── sql/               # SQL脚本（~13个）
    │   ├── schema/
    │   │   ├── init-database.sql
    │   │   └── init-database-simple.sql
    │   ├── migrations/
    │   │   ├── 20260217-drop-deprecated-tables.sql
    │   │   ├── 20260219-merge-metric-tables.sql
    │   │   └── 20260219-migrate-script-architecture.sql
    │   └── test-data/
    │       └── banking-test-data.sql
    │
    └── archive/           # 归档（~10个）
        ├── process-docs/  # 过程文档
        ├── fixes/         # 修复报告
        └── database/       # 数据库文档
```

---

## 🚀 执行步骤

### Step 1: 备份（重要！）
```bash
git add .
git commit -m "重组前的完整备份"
```

### Step 2: 合并目录
```bash
mv sql docs/sql
mv scripts docs/scripts
mv tests docs/tests
mv archive docs/archive
```

### Step 3: 清理文件（见上面详细命令）
### Step 4: 更新文档链接
### Step 5: 验证和测试

---

**预计耗时**: 30分钟
**风险**: 低（有git备份）
**收益**: 根目录更清晰，减少50%目录数
