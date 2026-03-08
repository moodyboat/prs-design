# 废弃代码清单

> **文档用途**: 跟踪系统中的废弃代码、迁移计划和移除时间表
>
> **最后更新**: 2026-03-09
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

| 类型 | 不可删除 | 计划删除 | 保留兼容 | 合计 |
|------|----------|----------|----------|------|
| 后端类 | 2个 | 0个 | - | 2个 |
| 后端方法 | 0个 | 2个 | - | 2个 |
| 前端API | - | - | 1个文件 | 1个 |
| 前端方法 | - | - | 10个方法 | 10个 |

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

### 🔒 保留用于兼容 (v1.0.0 - v1.1.0)

#### metric-compound.js (废弃API兼容层)

**位置**: `frontend/metric-app/src/api/metric-compound.js`

**废弃标记**: 文件头部注释

**废弃原因**:
- 系统已采用统一API架构 (`/v1/metric/base/list`)
- 所有方法都转发到 `metric-base.js`

**依赖组件**:
```javascript
// 依赖的组件（需迁移）
- Form.vue (复合指标表单)
- List.vue (复合指标列表)
```

**迁移指南**:
```javascript
// ❌ 旧方法 (废弃)
import { listCompoundMetrics } from '@/api/metric-compound'
const data = await listCompoundMetrics({ current: 1, size: 10 })

// ✅ 新方法 (推荐)
import { listMetricBase } from '@/api/metric-base'
const data = await listMetricBase({
  metricType: 'COMPOUND',
  current: 1,
  size: 10
})
```

**移除计划**: v1.1.0版本（当所有组件完成迁移后）

**迁移任务**:
- [ ] Form.vue 迁移到新API
- [ ] List.vue 迁移到新API
- [ ] 删除 metric-compound.js

---

#### 其他未使用的API方法

**位置**: `frontend/metric-app/src/api/`

**未使用方法**:

1. **script.js** (5个方法):
   - `executeScript()`
   - `getExecutionLogs()`
   - `deleteScript()`
   - `saveScript()`
   - `getScriptById()`

2. **factTable.js** (3个方法):
   - `listFactTables()`
   - `getFactTable()`
   - `updateFactTable()`

3. **metric-version.js** (2个方法):
   - `listVersions()`
   - `getVersion()`
   - `rollbackVersion()`

**废弃原因**: 前端已使用统一API，这些方法是冗余的

**迁移状态**: ✅ **可以删除**
- **原因**: 无任何组件依赖
- **建议**: 清理时一并删除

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

### 2026-03-09
- ✅ 创建废弃代码清单
- ✅ 确认MetricComponentService和MetricDimensionService仍在使用
- ✅ 标记ArchitectureController的两个方法为计划删除
- ✅ 记录前端废弃API兼容层
- ✅ 整理TODO待实现功能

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
