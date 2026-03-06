# PRS指标定义系统 - 文档索引

**最后更新**: 2026-03-06

---

## 📚 核心文档

### 新手入门
- **[项目概述](../README.md)** - 项目介绍、功能概览、快速导航
- **[快速开始](../QUICK_START.md)** - 5分钟快速上手指南
- **[开发进度](../PROGRESS.md)** - 当前开发状态和完成情况

### 设计文档
- **[完整设计文档](../metric-definition-design.md)** - 系统设计文档（7938行）
  - 7步完整流程设计
  - 数据库设计
  - API接口清单
  - 业务流程说明

- **[设计文档与实现对比分析](../设计文档与实现对比分析报告-2026-03-06.md)** - 功能缺失分析
  - 总体完成度：83%
  - 10个缺失功能清单
  - 优先级建议

### 开发指南
- **[Claude Code指南](../CLAUDE.md)** - Claude Code使用指南
  - 快速开始命令
  - 项目结构说明
  - 开发约定规范

### 测试文档
- **[测试用例](../test-cases-full-flow.md)** - 完整测试用例（274行）
  - 端到端测试流程
  - 验收标准

---

## 🏗️ 系统文档

### 架构设计
- **[目录结构说明](./DIRECTORY_STRUCTURE.md)** - 项目目录结构

### 实施指南
- **[数据库设计](./database-design.md)** - 数据库表设计
- **[后端API指南](./backend-api-guide.md)** - 后端API文档

### 测试文档
- **[测试执行摘要](./test-execution-summary.md)** - 测试执行总结
- **[测试清单](./COMPLETE_TEST_CHECKLIST.md)** - 测试检查清单

---

## 📊 功能模块文档

### 已实现模块
1. [数据源接入](../docs/guides/data-source.md) - 配置数据库连接
2. [维度定义](../docs/guides/dimension.md) - 维度表管理
3. [事实表接入](../docs/guides/fact-table.md) - 事实表管理
4. [基础指标定义](../docs/guides/metric-base.md) - L0指标
5. [复合指标定义](../docs/guides/metric-compound.md) - L1+指标
6. [脚本管理](../docs/guides/script.md) - SQL脚本管理
7. [指标超市](../docs/guides/metric-market.md) - 指标查询（部分实现）

### 待实现模块
- 版本管理 - 仅33%完成
- 指标下钻分析 - 未实现
- 多指标报表生成 - 未实现

---

## 📈 历史文档归档

### 报告归档
- [2026年3月报告](../archive/reports/2026-03/) - 3月份测试和修复报告
- [2026年2月报告](../archive/reports/2026-02/) - 2月份开发报告

### 测试报告
- [测试归档](../archive/tests/) - 历史测试执行报告

### 修复报告
- [问题修复归档](../archive/fixes/) - 历史问题修复记录

### 前端验证
- [前端验证归档](../archive/frontend/) - 前端功能验证报告

---

## 🔍 快速查找

### 按主题查找

**我想了解...**

| 主题 | 文档 |
|------|------|
| 如何开始使用项目 | [快速开始](../QUICK_START.md) |
| 系统如何设计 | [完整设计文档](../metric-definition-design.md) |
| 当前开发进度 | [开发进度](../PROGRESS.md) |
| 有哪些功能缺失 | [设计文档与实现对比分析](../设计文档与实现对比分析报告-2026-03-06.md) |
| 如何运行测试 | [测试用例](../test-cases-full-flow.md) |
| 前端如何开发 | [Claude Code指南](../CLAUDE.md) |

### 按角色查找

**产品经理**
- [项目概述](../README.md)
- [完整设计文档](../metric-definition-design.md)
- [开发进度](../PROGRESS.md)

**后端开发**
- [完整设计文档](../metric-definition-design.md)
- [Claude Code指南](../CLAUDE.md)
- [目录结构说明](./DIRECTORY_STRUCTURE.md)

**前端开发**
- [Claude Code指南](../CLAUDE.md)
- [前端实现状态](./frontend-implementation-status.md)

**测试工程师**
- [测试用例](../test-cases-full-flow.md)
- [测试清单](./COMPLETE_TEST_CHECKLIST.md)

---

## 📝 文档维护

### 文档更新记录

| 日期 | 更新内容 | 更新人 |
|------|---------|--------|
| 2026-03-06 | 创建文档索引，整理项目文档 | Claude Sonnet 4.6 |
| 2026-03-06 | 添加设计文档与实现对比分析 | Claude Sonnet 4.6 |
| 2026-02-25 | 更新开发进度 | 开发团队 |

### 文档规范

1. **文档命名**
   - 核心文档：简洁清晰（如 `README.md`）
   - 过程文档：包含日期（如 `xxx-2026-03-06.md`）
   - 归档文档：移至 `archive/` 目录

2. **文档格式**
   - 使用Markdown格式
   - 包含目录结构
   - 添加更新日期

3. **文档位置**
   - 核心文档：根目录
   - 系统文档：docs/目录
   - 历史文档：archive/目录

---

## 🔗 外部资源

### 相关工具
- [Chrome DevTools MCP](https://github.com/ChromeDevTools/) - 浏览器自动化
- [Element Plus](https://element-plus.org/) - UI组件库
- [Spring Boot](https://spring.io/projects/spring-boot) - 后端框架
- [Vue 3](https://vuejs.org/) - 前端框架

### 内部资源
- [GitLab仓库](http://gitlab.oracle.jeremychen.top:280/prs/prs-design) - 代码仓库
- [Swagger API文档](http://localhost:21050/doc.html) - API文档（需启动后端）

---

**文档维护**: 开发团队
**最后审核**: 2026-03-06
**版本**: v1.0
