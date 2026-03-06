# PRS 指标定义系统 (PRS Metric Definition System)

**版本**: v1.0.0
**状态**: 🚧 开发中 (83% 完成)
**最后更新**: 2026-03-06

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

```bash
# 1. 初始化数据库
mysql -u root -p900110 ads < sql/init-database.sql

# 2. 查看完整示例（贷款指标定义流程）
cd scripts/loan-metric-demo
./run-all.sh  # 或按README.md中的分步执行
mysql -u root -p900110 ads < sql/init-database.sql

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

📊 详细进度请查看 [PROGRESS.md](./PROGRESS.md)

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
├── backend/gdgp-metric/         # 后端模块
│   ├── gdgp-metric-api/         # API接口定义（未激活）
│   └── gdgp-metric-provider/    # ⭐ 实现层（使用此目录）
│       ├── src/main/java/
│       │   └── com/gdgp/metric/
│       │       ├── controller/  # REST控制器（14个）
│       │       ├── service/     # 业务逻辑
│       │       ├── mapper/      # 数据访问
│       │       ├── entity/      # 数据实体
│       │       └── util/        # 工具类
│       └── src/main/resources/
│           ├── application.yml  # 配置文件
│           └── mapper/          # MyBatis XML
├── frontend/metric-app/         # 前端应用
│   └── src/
│       ├── views/               # 页面组件（18+）
│       ├── api/                 # API封装（11+）
│       ├── router/              # 路由配置
│       └── components/          # 公共组件
├── sql/                         # 数据库脚本
│   ├── init-database.sql        # 完整初始化
│   ├── init-database-simple.sql # 简化初始化
│   └── architecture-tables.sql  # 架构扫描表
├── scripts/                     # 工具脚本
│   └── architecture-scanner/    # 架构扫描器
├── CLAUDE.md                    # 开发指南
├── README.md                    # 本文件
├── QUICK_START.md               # 快速开始
├── PROGRESS.md                  # 项目进度
└── metric-definition-design.md  # 设计文档
```

---

## 📰 最新更新（2026-03-06）

### Bug修复
- ✅ 修复批量执行SQL生成错误（移除不存在的metric_id字段）
- ✅ 修复复合指标编辑时子指标列表显示空（字段名映射问题）

### 功能增强
- ✅ 新增3个后端控制器（指标维度、汇率管理、配置管理）
- ✅ 完成Swagger/Knife4j API文档配置
- ✅ 完成自动化API测试脚本（覆盖13个模块）

### 文档改进
- ✅ 完成设计文档与实现对比分析报告（83%完成度）
- ✅ 重组项目文档结构（归档89个过程文档）
- ✅ 创建文档索引（docs/INDEX.md）

### Git提交
- 所有修复已提交到远程仓库
- 提交记录：7d5dd2e, f566e29, ea22bc8等

---

## 📖 文档导航

### 核心文档

| 文档 | 说明 | 适用对象 |
|------|------|---------|
| [CLAUDE.md](./CLAUDE.md) | 开发指南和最佳实践 | 开发者 |
| [QUICK_START.md](./QUICK_START.md) | 快速启动和测试 | 所有用户 |
| [PROGRESS.md](./PROGRESS.md) | 项目进度跟踪 | 项目管理 |
| [metric-definition-design.md](./metric-definition-design.md) | 完整系统设计 | 架构师/产品 |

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
```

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

### 数据库管理

```bash
# 连接数据库
mysql -u root -p900110 ads

# 完整初始化
mysql -u root -p900110 ads < sql/init-database.sql

# 简化初始化
mysql -u root -p900110 ads < sql/init-database-simple.sql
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

### 后端配置文件

`backend/gdgp-metric/gdgp-metric-provider/src/main/resources/application.yml`

### 前端配置文件

`frontend/metric-app/vite.config.js`

---

## 🎯 核心功能演示

### 1. 数据源管理

- 配置数据库连接（支持MySQL、PostgreSQL等）
- 连接测试
- AES加密存储密码

### 2. 维度和事实表

- 维度表和字段定义
- 维度关系配置
- 事实表字段映射
- 自动生成字段映射缓存

### 3. 指标定义

**基础指标（L0）**:
- 选择事实表和度量字段
- 配置聚合函数（SUM、COUNT、AVG等10种）
- 绑定维度
- 自动生成SQL

**复合指标（L1+）**:
- 基于其他指标计算
- 公式编辑器
- 时间偏移配置
- 自动层级计算

### 4. 脚本管理

- SQL脚本查看和编辑
- 单脚本执行
- 批量执行
- 执行日志查看

### 5. 指标超市

- 单指标下钻分析
- 多指标宽表生成
- 数据可视化（ECharts）
- Excel导出

### 6. 架构扫描

- 扫描前端、后端、数据库
- 生成架构图谱（@antv/g6）
- 血缘关系追踪
- Neo4j图谱存储

---

## 🧪 测试

### 前后端联调测试

每个模块完成后必须进行联调测试：

1. 启动后端（port 21050）
2. 启动前端（port 5173）
3. 浏览器测试
4. 检查控制台无错误
5. 验证数据存储

详细测试指南请查看 [QUICK_START.md](./QUICK_START.md)

---

## 📞 支持与反馈

### 常见问题

1. **后端启动失败** - 检查MySQL和Redis服务是否运行
2. **前端无法访问API** - 检查后端是否启动在21050端口
3. **数据库连接失败** - 检查数据库配置和密码

### 获取帮助

- 查看 [CLAUDE.md](./CLAUDE.md) - 完整开发指南
- 查看 [QUICK_START.md](./QUICK_START.md) - 快速启动步骤
- 查看 [PROGRESS.md](./PROGRESS.md) - 模块完成情况

---

## 🗓️ 发布计划

- **v0.9.0** (2026-03-01) - 完成所有P0模块
- **v1.0.0** (2026-03-15) - 完成所有P0-P1模块，生产环境部署
- **v1.1.0** (2026-04-01) - 完成所有P2-P3模块，性能优化

---

## 📄 许可证

[待定]

---

## 👥 贡献者

- **开发**: Claude Code
- **设计**: [待填写]
- **管理**: [待填写]

---

**最后更新**: 2026-02-17
**项目地址**: `/Users/gonghang/Desktop/产品/prs-design`
