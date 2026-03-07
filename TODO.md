# 代码改进任务清单

> **来源**: 代码审查报告（2026-03-07）
> **确认问题数**: 42个

---

## 📚 相关文档

| 文档 | 说明 | 位置 |
|------|------|------|
| **代码审查报告** | 42个问题的详细说明和改进方案 | [docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md) |
| **开发指南** | 开发规范、配置管理、最佳实践 | [CLAUDE.md](./CLAUDE.md) |
| **配置文件说明** | application.yml详细配置 | [CLAUDE.md#配置说明](./CLAUDE.md) |
| **系统设计文档** | 完整系统架构和设计 | [docs/design/SYSTEM_DESIGN_DOC_v3.0.md](./docs/design/SYSTEM_DESIGN_DOC_v3.0.md) |

---

## 🔴 P0 紧急任务

### 配置安全问题

- [ ] **HC-001: 移除数据库密码硬编码**
  - 位置: `backend/gdgp-metric/gdgp-metric-provider/src/main/resources/application.yml`
  - 问题: Line 17, 56 使用明文密码
  - 改进: 使用环境变量 `${DB_PASSWORD}`, `${REDIS_PASSWORD}`
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#hc-001)
  - 📖 [配置管理规范](./CLAUDE.md#配置说明)

- [ ] **HC-009: 移除Redis缓存配置硬编码**
  - 位置: `application.yml`
  - 改进: 使用环境变量配置host, port, password, timeout
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#hc-009)

- [ ] **HC-010: 移除文件路径硬编码**
  - 改进: 使用配置文件或环境变量定义路径
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#hc-010)

### 代码质量

- [ ] **LOG-001: 清理所有System.out.println**
  - 搜索: `grep -rn "System.out.println" backend/`
  - 改进: 使用Logger和logger.info/debug/error
  - 示例: 见CLAUDE.md Critical Warnings章节
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#log-001)

- [ ] **DEP-001: 清理未使用的依赖**
  - 后端: `mvn dependency:analyze`
  - 前端: `npm prune`
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#dep-001)

### 架构问题

- [ ] **FC-003: 解决Caffeine和Redis缓存策略冲突**
  - 问题: 两级缓存配置可能冲突
  - 改进:
    - 明确两级缓存的使用场景
    - 统一缓存失效策略
    - 添加缓存监控
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#fc-003)
  - 📖 [缓存设计](./CLAUDE.md#核心架构)

### 清理任务

- [x] **UC-001: 清理备份文件**
  - 状态: ✅ 已完成（2026-03-07）

- [x] **DS-001: 文档目录重组**
  - 状态: ✅ 已完成（2026-03-07）
  - 📖 [目录结构说明](./docs/PROJECT_STRUCTURE.md)

---

## 🟡 P1 重要任务

### 硬编码问题（8个）

- [ ] **HC-002: 移除服务端口和地址硬编码**
  - 改进: `${SERVER_PORT:21050}`
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#hc-002)

- [ ] **HC-003: 指标类型改用枚举**
  - 位置: `ConfigController.java:92-105`
  - 改进: 创建`MetricType`枚举（BASE, COMPOUND, DERIVED）
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#hc-003)
  - 📖 [Java枚举规范](./CLAUDE.md#development-conventions)

- [ ] **HC-004: 聚合函数列表抽取为常量**
  - 位置: 前端多个组件
  - 改进: 创建`constants/aggregation.js`
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#hc-004)

- [ ] **HC-006: 提取魔法数字为常量**
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#hc-006)

- [ ] **HC-013: API版本号改用配置文件管理**
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#hc-013)

- [ ] **HC-015: HTTP状态码改用枚举**
  - 改进: `HttpStatus.OK`
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#hc-015)

- [ ] **HC-016: 时间单位改用常量**
  - 改进: `TimeUnit.SECONDS`
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#hc-016)

- [ ] **HC-017: 数据库类型改用枚举或配置**
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#hc-017)

### 代码复用问题（8个）

- [ ] **RE-001: 创建BaseController抽取分页查询逻辑**
  - 问题: 12处重复的分页代码
  - 改进: 创建`BaseController`抽取公共方法
  - 示例: 见CLAUDE.md Adding a Backend Feature
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#re-001)

- [ ] **RE-002: 创建通用查询构建器**
  - 问题: 47处LambdaQueryWrapper使用
  - 改进: 考虑创建通用查询构建器（低优先级）
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#re-002)

- [ ] **RE-004: 统一参数校验**
  - 问题: 15+处相同的参数校验逻辑
  - 改进: 使用`@Valid`和自定义校验注解
  - 示例: 见CLAUDE.md DTO Pattern
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#re-004)

- [ ] **RE-005: 统一Entity ↔ DTO转换**
  - 改进: 使用MapStruct或BeanUtils
  - 示例: 见CLAUDE.md DTO Pattern
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#re-005)

- [ ] **RE-007: 创建CacheTemplate工具类**
  - 问题: 多处相同的缓存put/get/delete代码
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#re-007)
  - 📖 [缓存设计](./CLAUDE.md#核心架构)

- [ ] **RE-008: 统一事务管理**
  - 问题: 相同的事务处理模式重复
  - 改进: 统一使用`@Transactional`注解
  - ⚠️ 注意: 见CLAUDE.md Metric Calculation Flow
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#re-008)

- [ ] **RE-009: 创建DateUtil工具类**
  - 问题: 日期格式化、转换代码重复
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#re-009)

- [ ] **RE-011: 统一JSON处理配置**
  - 问题: JSON序列化/反序列化代码重复
  - 改进: 统一使用Jackson配置
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#re-011)

### 死代码清理（8个）

- [ ] **UC-003: 删除未使用的方法**
  - 搜索: Service中未使用的私有方法
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#uc-003)

- [ ] **UC-004: 删除注释的代码**
  - 原则: Git有历史记录，不需要保留
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#uc-004)

- [ ] **UC-007: 删除废弃的API**
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#uc-007)

- [ ] **UC-008: 处理或删除TODO注释**
  - 搜索: `grep -rn "TODO" backend/ frontend/`
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#uc-008)

- [ ] **UC-009: 修复或删除FIXME注释**
  - 搜索: `grep -rn "FIXME" backend/ frontend/`
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#uc-009)

- [ ] **UC-010: 清理调试代码**
  - 搜索: `System.out.println`, `console.log`
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#uc-010)

- [ ] **UC-011: 清理测试数据**
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#uc-011)

- [ ] **UC-012: 更新或删除过时的示例代码**
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#uc-012)

---

## 🟢 P2 一般任务

### 文档规范（6个）

- [ ] **DS-002: 统一文档命名规范**
  - 改进: 英文小写+连字符
  - 📖 [文档存储规范](./CLAUDE.md#文档存储规范)
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#ds-002)

- [ ] **DS-003: SQL脚本统一到sql/目录**
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#ds-003)

- [ ] **DS-004: 补充单元测试**
  - 目标: 覆盖率 > 70%
  - 指南: 见CLAUDE.md Testing Best Practices
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#ds-004)

- [ ] **DS-005: 使用Spring Profile统一配置管理**
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#ds-005)

- [ ] **DS-006: 统一日志配置**
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#ds-006)

### API优化（3个）

- [ ] **API-003: 统一API参数命名**
  - 改进: 统一使用驼峰命名
  - 指南: 见CLAUDE.md API Pattern
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#api-003)

- [ ] **API-004: 确保所有API使用统一响应格式**
  - 标准: Result包装
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#api-004)

- [ ] **API-005: 制定API版本管理策略**
  - 问题: URL中v1/v2混用
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#api-005)

### 功能优化（2个）

- [ ] **FC-001: 统一指标类型判断**
  - 问题: "COMPOUND"/"DERIVED"判断分散
  - 改进: 使用MetricType枚举
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#fc-001)

- [ ] **OPT-001: 性能优化**
  - 问题: 部分查询存在N+1问题
  - 改进:
    - 优化查询语句
    - 添加索引
    - 使用JOIN代替多次查询
  - 📖 [详细说明](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md#opt-001)
  - 📖 [性能优化指南](./CLAUDE.md#性能优化)

---

## ✅ 完成标准

### 代码质量

- [ ] 代码重复率 < 5%
- [ ] 硬编码数量 < 10处
- [ ] 无System.out.println
- [ ] 无.bak备份文件
- [ ] 所有配置外部化

### 测试覆盖

- [ ] 单元测试覆盖率 > 70%
- [ ] 关键业务逻辑有测试
- [ ] API有集成测试

### 文档完整

- [ ] 所有API有文档注释
- [ ] 复杂逻辑有说明注释
- [ ] 配置文件有说明

---

## 📊 进度跟踪

- 🔴 P0: 2/8 (25%)
- 🟡 P1: 0/24 (0%)
- 🟢 P2: 0/10 (0%)
- **总体**: 2/42 (4.8%)

---

## 🔧 快速参考

### 常用命令

```bash
# 搜索硬编码
grep -rn "System.out.println" backend/
grep -rn "TODO" backend/ frontend/
grep -rn "FIXME" backend/ frontend/

# 清理备份文件
find . -name "*.bak*" -type f -delete

# 分析依赖
mvn dependency:analyze
npm prune

# 运行测试
mvn test
npm test
```

### 查看详细说明

每个任务都有对应的详细说明链接：
- 📖 = 详细问题描述
- 📖 = 相关开发规范
- 📖 = 设计文档
- ⚠️ = 注意事项

点击链接即可查看完整信息。

---

**最后更新**: 2026-03-07
**相关资源**:
- [完整代码审查报告](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md)
- [开发指南](./CLAUDE.md)
- [项目进度](./docs/development/PROGRESS.md)
