# 废弃代码清单

> **文档用途**: 跟踪系统中的废弃代码、迁移计划和移除时间表
>
> **最后更新**: 2026-03-09
> **更新内容**: 删除前端10个废弃API方法，修复DataQuality组件
>
> **维护原则**:
> - ✅ 向后兼容优先
> - ✅ 渐进式迁移
> - ✅ 充分的测试覆盖
> - ✅ 明确的迁移指南

---

## 🚨 重要说明

**废弃代码处理原则**:
1. **不可删除**: 仍在使用的代码（即使已标记@Deprecated）
2. **计划删除**: 已有完整替代方案的代码
3. **保留兼容**: 前端API兼容层（支持v1.1.0之前版本）

---

## 📊 废弃代码统计

| 类型 | 不可删除 | 计划删除 | 已删除 | 合计 |
|------|----------|----------|--------|------|
| 后端类 | 2个 | 0个 | 0个 | 2个 |
| 后端方法 | 0个 | 2个 | 0个 | 2个 |
| 前端API文件 | 0个 | 0个 | 1个文件 | 1个 |
| 前端组件 | 0个 | 0个 | 1个组件 | 1个 |
| 前端API方法 | 0个 | 0个 | 10个方法 | 10个 |

---

## 🔧 后端废弃代码

### ⚠️ 不可删除 (仍在使用)

#### MetricComponentService 及相关

**位置**: `backend/gdgp-metric/gdgp-metric-provider/src/main/java/com/gdgp/metric/service/`

**文件**:
- `MetricComponentService.java` (接口)
- `MetricComponentServiceImpl.java` (实现)

**废弃标记**: 无@Deprecated注解

**废弃原因**:
- 原计划迁移到JSON字段存储
- 但实际上仍被多个服务依赖

**依赖组件**:
```java
// 直接依赖
- TempInitController (构造函数注入)
- CompoundMetricSqlGenerator (Autowired注入)
- MetricDependencyServiceImpl (Autowired注入)
- MetricComponentServiceImpl (自身实现)
```

**迁移状态**: ❌ **暂不迁移**
- **原因**: 重构工作量太大，收益不明确
- **建议**: 保留现状，等待统一架构重构

---

#### MetricDimensionService 及相关

**位置**: `backend/gdgp-metric/gdgp-metric-provider/src/main/java/com/gdgp/metric/service/`

**文件**:
- `MetricDimensionService.java` (接口)
- `MetricDimensionServiceImpl.java` (实现)

**废弃标记**: 无@Deprecated注解

**废弃原因**:
- 原计划迁移到JSON字段存储
- 但实际上仍被多个服务依赖

**依赖组件**:
```java
// 直接依赖
- MetricDimensionController (Autowired注入)
- TempInitController (构造函数注入)
- MetricBaseInfoServiceImpl (Autowired注入)
- CompoundMetricSqlGenerator (Autowired注入)
- MetricDimensionServiceImpl (自身实现)
```

**迁移状态**: ❌ **暂不迁移**
- **原因**: 重构工作量太大，收益不明确
- **建议**: 保留现状，等待统一架构重构

---

### 📅 计划删除 (v1.1.0)

#### ArchitectureController.getArchitectureData()

**位置**: `backend/gdgp-metric/gdgp-metric-provider/src/main/java/com/gdgp/metric/controller/ArchitectureController.java`

**废弃标记**:
```java
@Deprecated(since = "1.0.0", forRemoval = true)
```

**废弃原因**:
- Neo4j直接查询性能更好
- 新端点 `/graph` 功能更强大

**替代方案**: `GET /graph`

**依赖组件**: 无 (Swagger文档访问)

**移除计划**: v1.1.0版本

---

#### ArchitectureController.getNodeLineage()

**位置**: `backend/gdgp-metric/gdgp-metric-provider/src/main/java/com/gdgp/metric/controller/ArchitectureController.java`

**废弃标记**:
```java
@Deprecated(since = "1.0.0", forRemoval = true)
```

**废弃原因**:
- 新端点 `/graph/lineage/{nodeId}` 支持深度控制
- 功能更强大

**替代方案**: `GET /graph/lineage/{nodeId}`

**依赖组件**: 无 (Swagger文档访问)

**移除计划**: v1.1.0版本

---

## 🌐 前端废弃代码

### ✅ 已删除 (2026-03-09)

#### metric-compound.js (废弃API兼容层)
- ✅ **已删除**: 文件已移除
- ✅ **Git提交**: 64e35de
- ✅ **删除原因**: List.vue 已迁移到统一API
- ✅ **功能验证**: API测试通过，无功能回归

**迁移详情**:
```javascript
// ✅ List.vue 已完成迁移 (2026-03-09)
// 旧API → 新API
listMetricCompound() → listMetricBase({ metricType: 'COMPOUND' })
deleteMetricCompound() → deleteMetricBase()
```

#### Metric/Compound/Form.vue (未使用组件)
- ✅ **已删除**: 文件已移除
- ✅ **Git提交**: 64e35de
- ✅ **原因**: 路由使用 FormEnhanced.vue
- ✅ **无影响**: 无其他组件引用

---

#### metric-compound.js (废弃API兼容层)
- ✅ **已删除**: 文件已移除
- ✅ **Git提交**: 6e6119a
- ✅ **删除原因**: List.vue 已迁移到统一API
- ✅ **功能验证**: API测试通过，无功能回归

**迁移详情**:
```javascript
// ✅ List.vue 已完成迁移 (2026-03-09)
// 旧API → 新API
listMetricCompound() → listMetricBase({ metricType: 'COMPOUND' })
deleteMetricCompound() → deleteMetricBase()
```

---

#### script.js (5个废弃API方法)
- ✅ **已删除**: 2026-03-09
- ✅ **删除方法**:
  - `getScript()` - 查询脚本详情
  - `createScript()` - 新增脚本
  - `updateScript()` - 更新脚本
  - `autoGenerateScript()` - 自动生成脚本
  - `getScriptExecLog()` - 查询执行日志详情
- ✅ **原因**: 当前未使用，保留用于完整的CRUD API
- ✅ **验证**: 无任何组件引用

---

#### factTable.js (3个废弃API方法)
- ✅ **已删除**: 2026-03-09
- ✅ **删除方法**:
  - `getFactTable()` - 查询事实表详情
  - `getFactField()` - 查询字段详情
  - `listFieldUsage()` - 查询字段用途列表
- ✅ **原因**: 当前未使用，保留用于完整的CRUD API
- ✅ **验证**: 无任何组件引用

---

#### metric-version.js (2个废弃API方法)
- ✅ **已删除**: 2026-03-09
- ✅ **删除方法**:
  - `updateVersion()` - 更新版本信息
  - `cleanHistoryVersions()` - 清理历史版本
- ✅ **原因**: 当前未使用，保留用于API完整性
- ✅ **验证**: 无任何组件引用

---

#### DataQuality/Check.vue (API调用修复)
- ✅ **已修复**: 2026-03-09
- ✅ **修改内容**:
  - `listMetrics()` → `listMetricBase()`
  - 修复响应数据访问: `res.data.records` → `res.records`
- ✅ **原因**: listMetrics方法不存在
- ✅ **影响**: 修复后构建通过（除top-level await配置问题）

---

### 📅 计划删除 (v1.1.0)

#### ArchitectureController 方法

---

## 📋 待实现功能 (TODO)

### 🔴 高优先级

| 位置 | TODO内容 | 建议 |
|------|---------|------|
| `PermissionAspect.java:26` | 权限验证逻辑 | 实现基础权限检查 |
| `DimensionSpineServiceImpl.java:154` | 从配置表生成SQL | 核心功能，需实现 |

### 🟡 中优先级

| 位置 | TODO内容 | 建议 |
|------|---------|------|
| `MetricCalcResultController.java:29` | 按metricCode查询 | 添加过滤条件 |
| `MetricMarketServiceImpl.java` | 多指标查询/导出 | 分阶段实现 |

### 🟢 低优先级

| 位置 | TODO内容 | 建议 |
|------|---------|------|
| `StyleConfigServiceImpl.java:482-503` | 配置快照功能 | 功能增强 |
| `DataSourceConfigServiceImpl.java:199-200` | 级联检查 | 数据完整性 |

---

## 🔄 迁移检查清单

### 后端迁移准备

- [ ] 确认所有废弃API的依赖方
- [ ] 编写迁移指南文档
- [ ] 实施单元测试覆盖
- [ ] 执行集成测试验证

### 前端迁移准备

- [ ] 更新所有组件的API调用
- [ ] 测试所有使用废弃API的功能
- [ ] 更新API文档和注释
- [ ] 清理未使用的import语句

### 测试验证

- [ ] 后端编译通过: `mvn clean compile`
- [ ] 后端测试通过: `mvn test`
- [ ] 前端构建成功: `npm run build`
- [ ] 功能回归测试: 关键功能验证

---

## 📝 变更日志

### 2026-03-09 (下午)
- ✅ 删除script.js中5个废弃API方法
- ✅ 删除factTable.js中3个废弃API方法
- ✅ 删除metric-version.js中2个废弃API方法
- ✅ 修复DataQuality/Check.vue的API调用错误
- ✅ 更新废弃代码统计（新增"前端API方法"类别）
- ✅ 验证无组件引用这些方法

### 2026-03-09 (上午)
- ✅ 创建废弃代码清单
- ✅ 确认MetricComponentService和MetricDimensionService仍在使用
- ✅ 标记ArchitectureController的两个方法为计划删除
- ✅ 记录前端废弃API兼容层
- ✅ 整理TODO待实现功能
- ✅ 删除metric-compound.js废弃API文件
- ✅ 删除Metric/Compound/Form.vue未使用组件

### 2026-03-08
- ✅ 文档重组和归档
- ✅ 创建docs/README.md文档索引

---

## 🔗 相关文档

- [CLAUDE.md](../CLAUDE.md) - 开发指南和最佳实践
- [TODO.md](../TODO.md) - 任务清单和进度跟踪
- [docs/README.md](./README.md) - 文档索引

---

**维护建议**:
1. 每月检查一次废弃代码状态
2. 每季度评估一次迁移进度
3. 重大版本发布前清理废弃代码
4. 保持此文档与代码同步更新
