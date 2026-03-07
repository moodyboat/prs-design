# PRS 指标定义系统 (PRS Metric Definition System)

**版本**: v1.0.0
**状态**: 🚧 开发中 (83% 完成)
**最后更新**: 2026-03-07

---

## 📋 项目概述

PRS 指标定义系统是一个企业级的数据分析和指标管理平台，提供完整的7步指标定义流程，从数据源接入到指标超市的全流程管理。

### 核心功能

- 📦 **数据源接入** - 配置和管理多种数据库连接
- 📐 **维度定义** - 定义维度表、字段和关联关系
- 📊 **事实表接入** - 管理事实表和字段映射
- 🎯 **基础指标定义** - 创建L0基础指标，自动生成SQL
- 📈 **复合指标定义** - 基于公式创建L1+复合指标
- 📜 **脚本管理** - 管理和执行SQL脚本
- 🛒 **指标超市** - 查询和分析指标数据

### 技术亮点

- ✅ 自动SQL生成（基础指标和复合指标）
- ✅ 维度血缘追踪
- ✅ 字段映射缓存（Caffeine + Redis）
- ✅ 架构扫描和可视化（Neo4j + @antv/g6）
- ✅ AES-256-CBC 数据库密码加密
- ✅ 完整的审计日志

---

## 🚀 快速开始

### 环境要求

| 组件 | 版本 | 用途 |
|------|------|------|
| Java | 1.8 | 后端运行环境 |
| Maven | 3.6+ | 后端构建工具 |
| MySQL | 8.0+ | 主数据库 |
| Redis | 6.0+ | 分布式缓存 |
| Neo4j | 4.4+ | 架构图谱（可选） |
| Node.js | 16+ | 前端运行环境 |

### 一键启动

**方式1: 使用启动脚本（推荐）**

```bash
# 赋予执行权限（首次运行）
chmod +x quick-start.sh

# 一键启动所有服务
./quick-start.sh
```

脚本会自动：
- 检查环境依赖（Java, Maven, Node.js, MySQL, Redis）
- 初始化数据库（可选）
- 启动后端服务（端口21050）
- 启动前端服务（端口5173）
- 验证服务状态

**方式2: 手动启动**

```bash
# 1. 初始化数据库
mysql -u root -p900110 ads < sql/schema/init-database.sql

# 2. 启动后端
cd backend/gdgp-metric/gdgp-metric-provider
mvn spring-boot:run

# 3. 启动前端
cd frontend/metric-app
npm install && npm run dev
```

访问系统: **http://localhost:5173**

📖 详细启动指南请查看 [QUICK_START.md](./QUICK_START.md)

---

## 📊 项目进度

### 总体进度

| 模块 | 进度 | 状态 |
|------|------|------|
| **后端** | 100% | ✅ 完成 (17/17 控制器) |
| **前端** | 83% | 🚧 进行中 (48/58 功能点) |
| **数据库** | 100% | ✅ 完成 |
| **架构扫描** | 100% | ✅ 完成 |
| **Bug修复** | 100% | ✅ 批量执行、复合指标编辑已修复 |

**整体完成度**: 约 **83%** (较设计文档对比分析)

### 已完成模块

✅ 后端：17个REST控制器全部完成
✅ 前端：M1-M8 + 系统架构（9个核心模块）
✅ 测试：Swagger API文档、自动化测试脚本、Controller集成测试
✅ Bug修复：批量执行SQL生成、复合指标编辑显示
🚧 待开发：10个功能点（指标市场查询、下钻分析、多指标报表等）

📊 详细进度请查看 [docs/development/PROGRESS.md](./docs/development/PROGRESS.md)

---

## 🏗️ 系统架构

### 技术栈

**后端**:
- Spring Boot 2.7.17
- MyBatis-Plus 3.5.1
- Caffeine 3.1.8 + Redis（缓存）
- Neo4j 4.4+（图谱存储）

**前端**:
- Vue 3.3.4
- Element Plus 2.3.14
- @antv/g6 5.0.51
- ECharts 5.4.3
- Vite 4.4.9

**数据库**:
- MySQL 8.0+（主数据库）
- Redis（分布式缓存）
- Neo4j（架构图谱，可选）

### 架构图

```
┌─────────────────────────────────────────────────┐
│             前端应用 (Vue 3)                     │
│         http://localhost:5173                   │
└────────────────┬────────────────────────────────┘
                 │ REST API
                 ▼
┌─────────────────────────────────────────────────┐
│         后端服务 (Spring Boot)                   │
│         http://localhost:21050                  │
│                                                 │
│  Controller → Service → Mapper → Entity        │
└────────┬────────────────────────┬───────────────┘
         │                        │
         ▼                        ▼
┌────────────────┐      ┌─────────────────┐
│  MySQL 8.0+    │      │  Redis Cache    │
│  (数据持久化)   │      │  (字段映射缓存)  │
└────────────────┘      └─────────────────┘
         │
         ▼
┌────────────────┐
│  Neo4j 4.4+    │
│  (架构图谱)     │
└────────────────┘
```

---

## 📂 目录结构

```
prs-design/
├── README.md                    # ⭐ 项目说明（本文档）
├── CLAUDE.md                    # ⭐ 开发指南和规范
├── QUICK_START.md               # ⭐ 快速启动指南
│
├── backend/                     # 后端代码（Spring Boot）
│   └── gdgp-metric/
│       ├── gdgp-metric-api/     # API接口定义（未激活）
│       └── gdgp-metric-provider/# ⭐ 实现层
│           ├── src/main/java/com/gdgp/metric/
│           │   ├── controller/  # REST控制器（17个）
│           │   ├── service/     # 业务逻辑
│           │   ├── mapper/      # 数据访问
│           │   ├── entity/      # 数据实体
│           │   └── util/        # 工具类
│           └── src/main/resources/
│               ├── application.yml  # 配置文件
│               └── mapper/          # MyBatis XML
│
├── frontend/                    # 前端代码（Vue 3）
│   └── metric-app/
│       └── src/
│           ├── views/           # 页面组件（20+）
│           ├── api/             # API封装（15+）
│           ├── router/          # 路由配置
│           └── components/      # 公共组件
│
├── sql/                         # 数据库脚本
│   ├── schema/                  # 数据库表结构
│   │   ├── init-database.sql    # 完整初始化
│   │   ├── init-database-simple.sql
│   │   └── architecture-tables.sql
│   ├── migrations/              # 迁移脚本
│   └── test-data/               # 测试数据
│
├── docs/                        # 📚 项目文档
│   ├── INDEX.md                 # 文档导航索引
│   ├── PROJECT_STRUCTURE.md     # 目录结构说明
│   ├── design/                  # 设计文档
│   │   ├── metric-definition-design.md  # 完整系统设计（v2.10.0）
│   │   └── SYSTEM_DESIGN_DOC_v3.0.md    # 基于代码扫描的设计
│   ├── development/             # 开发文档
│   │   ├── QUICK_START.md       # 快速开始（副本）
│   │   ├── PROGRESS.md          # 项目进度
│   │   └── TODO.md              # 任务清单
│   ├── reports/                 # 各类报告
│   │   ├── code-review/         # 代码审查报告
│   │   ├── test/                # 测试报告
│   │   └── fix/                 # 修复报告
│   ├── features/                # 功能文档
│   └── guides/                  # 操作指南
│
├── scripts/                     # 🛠️ 执行脚本
│   ├── test/                    # 测试脚本
│   │   ├── test-system.sh
│   │   └── auto-loop.sh
│   └── setup/                   # 安装配置脚本
│       ├── start-system.sh
│       └── reorganize-project.sh
│
├── tests/                       # 🧪 测试相关
│   ├── reports/                 # 测试报告
│   └── cases/                   # 测试用例
│
└── archive/                     # 📦 归档文件（非项目文件）
    ├── references/              # 参考资料
    ├── screenshots/             # 截图文件
    └── 过程文档/                # 历史过程文档
```

**目录说明**:
- **根目录**: 仅保留3个核心文件（README、CLAUDE、QUICK_START）
- **项目代码**: backend/、frontend/、sql/
- **项目文档**: docs/、scripts/、tests/
- **归档文件**: archive/（可随时删除）

---

## 📖 文档导航

### 根目录核心文档

| 文档 | 说明 | 适用对象 |
|------|------|---------|
| [README.md](./README.md) | 项目说明和快速概览 | 所有人 |
| [CLAUDE.md](./CLAUDE.md) | 开发指南和最佳实践 | 开发者 |
| [QUICK_START.md](./QUICK_START.md) | 快速启动和测试 | 所有用户 |
| [TODO.md](./TODO.md) | 代码改进任务清单 | 开发者 |
| [quick-start.sh](./quick-start.sh) | 一键启动脚本 | 所有用户 |

### 📚 完整文档索引

查看 [docs/INDEX.md](./docs/INDEX.md) 获取完整的文档导航。

### 📁 目录结构说明

查看 [docs/PROJECT_STRUCTURE.md](./docs/PROJECT_STRUCTURE.md) 了解详细的目录组织。

### 核心设计文档

| 文档 | 说明 | 位置 |
|------|------|------|
| 完整系统设计 | 7步完整流程设计（v2.10.0） | [docs/design/metric-definition-design.md](./docs/design/metric-definition-design.md) |
| 系统设计v3.0 | 基于代码扫描的设计文档 | [docs/design/SYSTEM_DESIGN_DOC_v3.0.md](./docs/design/SYSTEM_DESIGN_DOC_v3.0.md) |

### 开发文档

| 文档 | 说明 | 位置 |
|------|------|------|
| 项目进度 | 功能实现进度跟踪 | [docs/development/PROGRESS.md](./docs/development/PROGRESS.md) |
| 任务清单 | 待办事项和优先级 | [docs/development/TODO.md](./docs/development/TODO.md) |

### 代码质量

| 文档 | 说明 | 位置 |
|------|------|------|
| 代码审查报告 | 42个已验证问题及改进方案 | [docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md) |

---

## 🛠️ 开发指南

### 后端开发

```bash
# 进入后端目录
cd backend/gdgp-metric/gdgp-metric-provider

# 运行开发服务器
mvn spring-boot:run

# 打包（跳过测试）
mvn clean package -DskipTests

# 运行测试
mvn test

# 运行特定测试类
mvn test -Dtest=MetricMarketControllerTest
```

**API文档**: http://localhost:21050/doc.html (Swagger/Knife4j)

### 前端开发

```bash
# 进入前端目录
cd frontend/metric-app

# 安装依赖
npm install

# 运行开发服务器
npm run dev

# 生产构建
npm run build
```

**开发服务器**: http://localhost:5173

### 数据库管理

```bash
# 连接数据库
mysql -u root -p900110 ads

# 完整初始化
mysql -u root -p900110 ads < sql/schema/init-database.sql

# 简化初始化
mysql -u root -p900110 ads < sql/schema/init-database-simple.sql
```

### 自动化测试

```bash
# 快速健康检查（基础服务验证）
bash scripts/test/test-system.sh

# 综合API测试（所有模块）
bash scripts/test/test-all-apis.sh

# 后端单元测试
cd backend/gdgp-metric/gdgp-metric-provider
mvn test
```

---

## 🔧 配置说明

### 数据库配置

**MySQL**:
- Host: `localhost:3306`
- Database: `ads`
- Username: `root`
- Password: `900110`

**Redis**:
- Host: `localhost`
- Port: `6379`
- Database: `0`

**Neo4j** (可选):
- URI: `bolt://localhost:7687`
- Username: `neo4j`
- Password: `19900110`

### 配置文件位置

| 配置 | 位置 |
|------|------|
| 后端主配置 | `backend/gdgp-metric/gdgp-metric-provider/src/main/resources/application.yml` |
| 前端代理配置 | `frontend/metric-app/vite.config.js` |
| Git忽略文件 | `.gitignore` |

---

## 🎯 核心功能演示

### 7步工作流程

1. **数据源接入** - 配置数据库连接
2. **维度定义** - 定义维度表、字段和关系
3. **事实表接入** - 配置事实表和字段映射
4. **基础指标定义（L0）** - 自动生成SQL
5. **复合指标定义（L1+）** - 基于公式计算
6. **脚本管理** - 执行SQL脚本
7. **指标超市** - 查询分析数据

### 技术特性

**维度驱动SQL生成引擎**（核心设计）:
```
管理员配置 → 配置表(受信任) → SQL生成引擎 → 生成SQL → 执行
```

**两级缓存**:
- Caffeine（本地缓存）
- Redis（分布式缓存）

**字段映射**:
- `table_code` → `table_name`
- `field_code` → `column_name`

---

## 🧪 测试

### API文档和测试

- **Swagger文档**: http://localhost:21050/doc.html
- **自动化测试**: `bash scripts/test/test-all-apis.sh`

### 单元测试

```bash
# 后端单元测试
cd backend/gdgp-metric/gdgp-metric-provider
mvn test

# 运行特定测试
mvn test -Dtest=MetricMarketControllerTest
```

### 前后端联调

1. 启动后端（port 21050）
2. 启动前端（port 5173）
3. 浏览器测试
4. 检查控制台无错误
5. 验证数据存储

---

## 📰 最新更新（2026-03-07）

### 目录重组
- ✅ 完成项目目录结构重组
- ✅ 根目录从41个文件精简到2个文件
- ✅ 创建清晰的文档分类体系
- ✅ 归档历史过程文档

### 代码审查
- ✅ 完成深度代码审查（42个已验证问题）
- ✅ 生成详细的改进方案
- ✅ 清理12个备份文件

### Bug修复（2026-03-06）
- ✅ 修复批量执行SQL生成错误
- ✅ 修复复合指标编辑显示问题

---

## 📞 支持与反馈

### 常见问题

1. **后端启动失败** - 检查MySQL和Redis服务是否运行
2. **前端无法访问API** - 检查后端是否启动在21050端口
3. **数据库连接失败** - 检查数据库配置和密码

### 获取帮助

- 📖 [开发指南](./CLAUDE.md) - 完整开发规范
- 🚀 [快速开始](./QUICK_START.md) - 启动步骤
- 📊 [项目进度](./docs/development/PROGRESS.md) - 模块完成情况
- 🔍 [代码审查](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md) - 问题清单

---

## 🗓️ 发布计划

- **v0.9.0** (2026-03-01) - 完成所有P0模块
- **v1.0.0** (2026-03-15) - 完成所有P0-P1模块，生产环境部署
- **v1.1.0** (2026-04-01) - 完成所有P2-P3模块，性能优化

---

## 👥 贡献者

- **开发**: Claude Code
- **设计**: [待填写]
- **管理**: [待填写]

---

**最后更新**: 2026-03-07
**项目地址**: `/Users/gonghang/Desktop/产品/prs-design`
