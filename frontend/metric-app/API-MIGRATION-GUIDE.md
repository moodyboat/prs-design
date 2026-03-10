# 前端 API 统一配置 - 迁移指南

**文档版本**: 1.0
**更新时间**: 2026-03-10
**状态**: 初稿

---

## 📋 概述

### 目标
- ✅ 统一管理所有 API 端点 URL
- ✅ 消除 URL 硬编码（150+ 处）
- ✅ 减少重复代码约 600 行
- ✅ 提高可维护性和一致性

### 核心
- **endpoints.js**: 集中管理所有 API 端点 URL
- **api-factory.js**: 提供 API 工厂函数
- **迁移模式**: 从硬编码 URL → 统一配置

---

## 🎯 迁移步骤

### Step 1：了解新的 API 结构

#### 1.1 端点配置文件（endpoints.js）

```javascript
// 旧方式：URL 硬编码
export const listDimTables = (params) => {
  return baseInstance({
    url: '/v1/dimension/table/list',  // ❌ 硬编码
    method: 'get',
    params
  })
}

// 新方式：从配置读取
import { DIMENSION } from './endpoints'
import { createCrudApi } from '@/utils/api-factory'

export const dimTableApi = createCrudApi(DIMENSION.table.create)
// ✅ URL 集中在 endpoints.js
```

#### 1.2 工厂函数（api-factory.js）

提供 5 个核心函数：
1. `createCrudApi(url)` - 自动生成 CRUD 方法
2. `createPostListApi(url)` - POST 列表查询
3. `createGetListApi(url)` - GET 列表查询
4. `createApi(url, method)` - 自定义 API
5. `createPathApi(template, method)` - 带路径参数的 API

---

### Step 2：迁移标准 CRUD API

#### 2.1 旧代码示例

**文件**: `src/api/dimension.js`（旧版）

```javascript
import { baseInstance } from '@/utils/request'

// ❌ 50 行代码，大量重复
export const listDimTables = (params) => {
  return baseInstance({
    url: '/v1/dimension/table/list',
    method: 'get',
    params
  })
}

export const getDimTable = (id) => {
  return baseInstance({
    url: `/v1/dimension/table/${id}`,
    method: 'get'
  })
}

export const createDimTable = (data) => {
  return baseInstance({
    url: '/v1/dimension/table',
    method: 'post',
    data
  })
}

export const updateDimTable = (data) => {
  return baseInstance({
    url: '/v1/dimension/table',
    method: 'put',
    data
  })
}

export const deleteDimTable = (id) => {
  return baseInstance({
    url: `/v1/dimension/table/${id}`,
    method: 'delete'
  })
}
```

#### 2.2 新代码示例

**文件**: `src/api/dimension-new.js`（新版）

```javascript
import { DIMENSION } from './endpoints'
import { createCrudApi, createPathApi } from '@/utils/api-factory'

// ✅ 只需 10 行，代码减少 80%
export const dimTableApi = createCrudApi(DIMENSION.table.create)

// 添加自定义方法
dimTableApi.syncSchema = createPathApi(
  DIMENSION.table.syncSchema('${tableCode}'),
  'post'
)

dimTableApi.preview = createPathApi(
  DIMENSION.table.preview('${id}'),
  'get'
)

// 导出兼容旧代码的函数
export const listDimTables = (params) => dimTableApi.list(params)
export const getDimTable = (id) => dimTableApi.get(id)
// ... 其他兼容函数
```

**对比**:
- 旧代码：50 行
- 新代码：10 行
- 减少：**80%** ✅

---

### Step 3：迁移复杂 API

#### 3.1 旧代码示例（多指标查询）

```javascript
// ❌ 硬编码 URL
export const queryWideMetric = (metricCodes, filters, page) => {
  return baseInstance({
    url: '/v1/metric/market/query-wide',
    method: 'post',
    data: { metricCodes, dimensionFilters: filters, ...page }
  })
}
```

#### 3.2 新代码示例

```javascript
import { METRIC } from './endpoints'
import { createApi } from '@/utils/api-factory'

// ✅ 使用统一配置
export const metricMarketApi = {
  queryWide: createApi(METRIC.market.queryWide, 'post'),
  queryMulti: createApi(METRIC.market.queryMulti, 'post'),
  export: createApi(METRIC.market.export, 'post')
}
```

---

### Step 4：迁移带路径参数的 API

#### 4.1 旧代码示例

```javascript
// ❌ URL 模板拼接
export const syncSchema = (tableCode) => {
  return baseInstance({
    url: `/v1/dimension/table/sync-schema/${tableCode}`,
    method: 'post'
  })
}

export const previewTable = (id) => {
  return baseInstance({
    url: `/v1/dimension/table/preview/${id}`,
    method: 'get'
  })
}
```

#### 4.2 新代码示例

```javascript
import { DIMENSION } from './endpoints'
import { createPathApi } from '@/utils/api-factory'

// ✅ 使用路径参数模板
export const dimTableApi = createCrudApi(DIMENSION.table.create)

dimTableApi.syncSchema = createPathApi(
  DIMENSION.table.syncSchema('${tableCode}'),
  'post'
)

dimTableApi.preview = createPathApi(
  DIMENSION.table.preview('${id}'),
  'get'
)
```

**说明**:
- `${tableCode}` 是路径参数模板
- 调用时传入对象：`{ tableCode: 'xxx' }`
- 自动替换模板中的变量

---

## 🔄 迁移检查清单

### 单个 API 文件迁移

- [ ] 导入 `endpoints.js` 和 `api-factory.js`
- [ ] 使用 `createCrudApi` 替代标准 CRUD
- [ ] 使用 `createApi` 替代自定义方法
- [ ] 使用 `createPathApi` 替代带路径参数的方法
- [ ] 导出兼容旧代码的函数（可选）
- [ ] 测试所有 API 调用

### 全局迁移

- [ ] 迁移所有 18 个 API 文件
- [ ] 更新组件中的 import 语句
- [ ] 全面测试
- [ ] 删除旧的 API 文件
- [ ] 更新文档

---

## 📊 迁移进度

### 已完成示例

| 文件 | 状态 | 代码减少 |
|------|------|----------|
| dimension.js | ✅ 示例完成 | 80% |
| metric-base.js | ✅ 示例完成 | 70% |

### 待迁移文件（16个）

| 优先级 | 文件 | 预计减少 |
|--------|------|----------|
| P1 | factTable.js | 75% |
| P1 | script.js | 70% |
| P1 | calcResult.js | 65% |
| P2 | datasource.js | 75% |
| P2 | dimField.js | 80% |
| P2 | dimensionRelation.js | 75% |
| P2 | metric-market.js | 60% |
| P2 | metric-version.js | 70% |
| P3 | dimension-spine.js | 65% |
| P3 | cache.js | 70% |
| P3 | 其他（6个） | 65% |

**总预计减少**: 约 **600 行代码**

---

## 💡 最佳实践

### 1. 命名规范

```javascript
// ✅ 推荐：使用 Api 后缀
export const dimTableApi = createCrudApi(...)
export const metricBaseApi = createCrudApi(...)

// ❌ 不推荐：使用动词
export const listDimTables = ...
export const getDimTable = ...
```

### 2. 分组导出

```javascript
// ✅ 推荐：按功能分组
export default {
  // 维度管理
  dimTableApi,
  dimFieldApi,
  dimensionRelationApi,

  // 指标管理
  metricBaseApi,
  metricScriptApi,

  // 其他
  ...
}
```

### 3. 兼容旧代码

```javascript
// ✅ 保留兼容函数
export const listDimTables = (params) => dimTableApi.list(params)

// ❌ 不要直接删除旧函数
// (除非你确定没有地方在使用)
```

---

## 🧪 测试验证

### 单元测试示例

```javascript
// 测试新的 API 配置
import { dimTableApi } from '@/api/dimension'

describe('Dimension API', () => {
  it('should list dimension tables', async () => {
    const result = await dimTableApi.list({ current: 1, size: 10 })
    expect(result.data).toBeDefined()
  })

  it('should get dimension table by id', async () => {
    const result = await dimTableApi.get(1)
    expect(result.data).toBeDefined()
  })
})
```

### 集成测试

- [ ] 测试所有 CRUD 操作
- [ ] 测试自定义方法
- [ ] 测试错误处理
- [ ] 测试路径参数替换

---

## ❓ 常见问题

### Q1: 如何添加新的 API 端点？

**A**: 在 `endpoints.js` 中添加：

```javascript
export const NEW_FEATURE = {
  list: `${API_VERSION}/new-feature/list`,
  detail: (id) => `${API_VERSION}/new-feature/${id}`,
  // ...
}
```

### Q2: 如何处理动态 URL？

**A**: 使用 `createPathApi`：

```javascript
const api = createPathApi('/v1/entity/${id}/action', 'post')
api({ id: 123, data: { ... } })
```

### Q3: 如何保持向后兼容？

**A**: 导出兼容函数：

```javascript
// 新 API
export const dimTableApi = createCrudApi(...)

// 兼容旧代码
export const listDimTables = (params) => dimTableApi.list(params)
```

### Q4: 迁移后如何更新组件？

**A**: 修改 import 语句：

```javascript
// ❌ 旧方式
import { listDimTables, getDimTable } from '@/api/dimension'

// ✅ 新方式
import { dimTableApi } from '@/api/dimension'

// 使用
const result = await dimTableApi.list({ current: 1, size: 10 })
```

---

## 📚 参考资源

### 相关文件
1. **endpoints.js**: `/src/api/endpoints.js`
2. **api-factory.js**: `/src/utils/api-factory.js`
3. **示例文件**: `/src/api/dimension-new.js`
4. **示例文件**: `/src/api/metric-base-new.js`

### 相关文档
- [前端架构设计](../设计文档/前端架构设计.md)
- [API 规范](../开发规范/API规范.md)

---

**文档维护**: Claude Code
**最后更新**: 2026-03-10
**版本**: 1.0
