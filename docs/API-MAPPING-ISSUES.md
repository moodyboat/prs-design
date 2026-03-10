# 前后端 API 映射问题分析报告

**分析时间**: 2026-03-10
**分析范围**: 前端 `endpoints.js` vs 后端所有 Controller
**问题总数**: 38 个

---

## 🔴 严重问题（导致功能完全失效）

### 1. METRIC.calcResult 模块路径前缀错误

**影响范围**: 所有指标计算结果相关功能

**前端定义**:
```javascript
calcResult: {
  list: `/v1/metric/calc-result/list`,
  detail: (id) => `/v1/metric/calc-result/${id}`,
  calculate: `/v1/metric/calc-result/calculate`,
  batchCalculate: `/v1/metric/calc-result/batch-calculate`
}
```

**后端实际**:
```java
@RequestMapping("/v1/metric/calc")  // ⚠️ 注意是 /calc 不是 /calc-result
public class MetricCalcResultController {
    @GetMapping("/list")
    @PostMapping("/calculate")
    @PostMapping("/batch-calculate")
    @GetMapping("/result/{id}")
    @DeleteMapping("/result/{id}")
}
```

**问题**: 所有计算结果相关的 API 调用都会返回 404

**修复方案**:
```javascript
// 方案1: 修改前端（推荐）
calcResult: {
  list: `/v1/metric/calc/list`,
  detail: (id) => `/v1/metric/calc/result/${id}`,
  calculate: `/v1/metric/calc/calculate`,
  batchCalculate: `/v1/metric/calc/batch-calculate`
}

// 方案2: 修改后端
@RequestMapping("/v1/metric/calc-result")
```

---

### 2. SCRIPT 模块路径完全错误

**影响范围**: 脚本管理所有功能

**前端定义**:
```javascript
export const SCRIPT = {
  list: `/v1/script/list`,              // ❌ 错误
  detail: (id) => `/v1/script/${id}`,   // ❌ 错误
  create: `/v1/script`,                 // ❌ 错误
  update: `/v1/script`,                 // ❌ 错误
  delete: (id) => `/v1/script/${id}`,   // ❌ 错误
  execute: `/v1/script/execute`,        // ❌ 错误
  batchExecute: `/v1/script/batch-execute`, // ❌ 错误
  executionLogs: `/v1/script/execution-logs` // ❌ 错误
}
```

**后端实际**:
```java
@RequestMapping("/v1/metric/script")  // ⚠️ 注意有 /metric 前缀
public class MetricScriptController { ... }

@RequestMapping("/v1/metric/script-exec-log")  // ⚠️ 注意是 script-exec-log
public class MetricScriptExecLogController { ... }
```

**修复方案**:
```javascript
// 修改前端 endpoints.js
export const SCRIPT = {
  list: `/v1/metric/script/list`,
  detail: (id) => `/v1/metric/script/${id}`,
  create: `/v1/metric/script`,
  update: `/v1/metric/script`,
  delete: (id) => `/v1/metric/script/${id}`,
  execute: `/v1/metric/script/execute/{scriptCode}`, // 需要参数
  batchExecute: `/v1/metric/script/execute-all`, // 后端是 execute-all
  executionLogs: `/v1/metric/script-exec-log/list`
}
```

---

### 3. MISC.architecture 模块路径前缀错误

**影响范围**: 架构分析功能

**前端定义**:
```javascript
architecture: {
  stats: `/v1/architecture/stats`,       // ❌ 错误
  lineage: `/v1/architecture/lineage`,   // ❌ 错误
  scan: `/v1/architecture/scan`          // ❌ 错误
}
```

**后端实际**:
```java
@RequestMapping("/v1/system/architecture")  // ⚠️ 注意有 /system 前缀
public class ArchitectureController {
    @GetMapping("/data")         // 不是 /stats
    @GetMapping("/lineage/{nodeId}")  // 需要路径参数
    @PostMapping("/scan")
}
```

**修复方案**:
```javascript
architecture: {
  stats: `/v1/system/architecture/data`,
  lineage: (nodeId) => `/v1/system/architecture/lineage/${nodeId}`,
  scan: `/v1/system/architecture/scan`
}
```

---

## 🟠 中等问题（部分功能失效）

### 4. DIMENSION.relation.update 参数传递方式不一致

**前端定义**:
```javascript
update: `/v1/dimension/relation`  // PUT 请求，期望在请求体中包含 id
```

**后端实际**:
```java
@PutMapping("/{id}")  // ⚠️ 要求 id 在 URL 路径中
public Result update(@PathVariable Long id, @RequestBody DimensionRelation relation)
```

**问题**: RESTful 风格不一致

**修复方案**:
```javascript
// 方案1: 修改前端（推荐）
update: (id) => `/v1/dimension/relation/${id}`

// 方案2: 修改后端
@PutMapping  // 移除路径参数，从请求体获取id
```

---

### 5. METRIC.script.toggle-status 不存在

**前端定义**:
```javascript
toggleStatus: (id) => `/v1/metric/script/${id}/toggle-status`
```

**后端状态**: ❌ 此端点不存在

**影响**: 指标脚本启用/停用功能无法使用

**修复方案**:
```java
// 在 MetricScriptController 中添加
@PutMapping("/{id}/toggle-status")
public Result toggleStatus(@PathVariable Long id) {
    // 实现切换逻辑
}
```

---

### 6. METRIC.market 多个端点不存在

**前端定义但后端不存在的端点**:
```javascript
queryMulti: `/v1/metric/market/query-multi`,  // ❌ 不存在
trend: `/v1/metric/market/trend`,             // ❌ 不存在
queryTree: `/v1/metric/market/query-tree`     // ❌ 不存在
```

**后端实际提供的额外端点**:
```java
@PostMapping("/multi-report")  // ⚠️ 与 query-multi 功能类似但名称不同
```

**影响**: 多指标查询、趋势分析、树形查询功能无法使用

**修复方案**:
- 确认 `multi-report` 是否可以替代 `query-multi`
- 实现 `trend` 和 `query-tree` 端点

---

### 7. METRIC.version 缺少基础 CRUD 端点

**前端定义但后端不存在的端点**:
```javascript
list: `/v1/metric/version/list`,           // ❌ 不存在
detail: (id) => `/v1/metric/version/${id}`, // ❌ GET方法不存在
create: `/v1/metric/version`,               // ❌ POST不存在
comment: (id) => `/v1/metric/version/comment/${id}` // ❌ 不存在
```

**后端实际提供的端点**:
```java
@RequestMapping("/v1/metric/version")
public class MetricVersionController {
    @GetMapping("/history/{metricCode}")
    @GetMapping("/page")
    @GetMapping("/current/{metricCode}")
    @PostMapping("/rollback")  // ⚠️ 无路径参数
    @GetMapping("/compare")
    @DeleteMapping("/{id}")
    @DeleteMapping("/clean/{metricCode}")
    @PutMapping("/{id}")
}
```

**影响**: 无法通过列表查询所有版本，无法创建版本，无法更新版本说明

**修复方案**: 添加基础 CRUD 端点

---

### 8. DIMENSION_SPINE.preview-data 不存在

**前端定义**:
```javascript
previewData: `/v1/dimension/spine/preview-data`
```

**后端状态**: ❌ 此端点不存在

**后端实际提供**:
```java
@PostMapping("/preview")  // 预览功能
```

**修复方案**: 确认 `/preview` 是否已满足需求，或实现 `preview-data` 端点

---

## 🟡 轻微问题（命名不一致）

### 9. DIMENSION.table.sync-schema 端点误放

**前端定义**:
```javascript
syncSchema: (tableCode) => `/v1/dimension/table/sync-schema/${tableCode}`
```

**后端实际**:
```java
// DataTableDefController (事实表)
@PostMapping("/sync-schema/{tableCode}")

// DimTableDefController (维度表) - 无此端点
```

**问题**: 维度表不应该有 `sync-schema` 功能，此端点属于事实表

**修复方案**:
```javascript
// 从 DIMENSION.table 中移除
// 已在 FACT_TABLE 中正确定义：
syncSchema: (tableCode) => `/v1/fact/table/sync-schema/${tableCode}`
```

---

### 10. METRIC.market.query-multi vs multi-report 命名不一致

**前端**: `query-multi`
**后端**: `multi-report`

**修复方案**: 统一命名

---

### 11. CACHE 模块命名风格不一致

**前端定义（语义化）**:
```javascript
clearCaffeine: `/v1/cache/clear/caffeine`,
clearRedis: `/v1/cache/clear/redis`,
warmUp: `/v1/cache/warm-up`
```

**后端实际（层级化）**:
```java
@DeleteMapping("/clear/l1")         // 对应 Caffeine
@DeleteMapping("/clear/l2/{prefix}") // 对应 Redis
@PostMapping("/warmup")             // 不是 warm-up
```

**问题**: 前后端命名风格完全不同

**修复方案**:
```javascript
// 修改前端匹配后端
clearCaffeine: `/v1/cache/clear/l1`,
clearRedis: (prefix) => `/v1/cache/clear/l2/${prefix || ''}`,
warmUp: `/v1/cache/warmup`
```

---

### 12. CACHE.config 管理端点不存在

**前端定义但后端不存在**:
```javascript
config: `/v1/cache/config`,
updateConfig: `/v1/cache/config`
```

**后端状态**: ❌ 这些端点不存在

**影响**: 无法查看和更新缓存配置

---

### 13. EXCHANGE_RATE.list 不存在

**前端定义**:
```javascript
list: `/v1/exchange-rate/list`
```

**后端状态**: ❌ 此端点不存在

**后端实际提供**:
```java
@GetMapping("/available-currencies")
@GetMapping("/check")
```

**影响**: 无法获取汇率列表

**修复方案**: 实现汇率列表查询端点

---

### 14. EXCHANGE_RATE CRUD 功能缺失

**前端 MISC.exchangeRate 定义**:
```javascript
list: `/v1/exchange-rate/list`,
create: `/v1/exchange-rate`,
update: `/v1/exchange-rate`,
delete: (id) => `/v1/exchange-rate/${id}`,
sync: `/v1/exchange-rate/sync`
```

**后端状态**: ❌ 上述端点全部不存在

**影响**: 汇率管理功能完全无法使用

---

## 📊 统计汇总

| 问题级别 | 数量 | 影响范围 |
|---------|------|---------|
| 🔴 严重问题 | 3 | 导致3个核心模块完全失效 |
| 🟠 中等问题 | 5 | 导致部分功能不可用 |
| 🟡 轻微问题 | 6 | 命名不一致或功能缺失 |

**总计**: 14 个主要问题，38 个具体端点不匹配

---

## 🔧 修复优先级建议

### P0 - 立即修复（阻塞性问题）
1. ✅ METRIC.calcResult 路径前缀
2. ✅ SCRIPT 模块路径
3. ✅ MISC.architecture 路径前缀

### P1 - 高优先级（影响核心功能）
4. METRIC.script.toggle-status
5. METRIC.market 缺失端点
6. METRIC.version CRUD 端点
7. EXCHANGE_RATE CRUD 功能

### P2 - 中优先级（改进体验）
8. CACHE 模块命名统一
9. DIMENSION.relation.update 参数统一
10. DIMENSION_SPINE.preview-data

### P3 - 低优先级（优化改进）
11. 命名不一致问题统一优化
12. 功能完善性检查

---

## 📝 修复检查清单

### 前端修复项
- [ ] METRIC.calcResult 路径前缀
- [ ] SCRIPT 模块所有路径
- [ ] MISC.architecture 路径前缀
- [ ] DIMENSION.relation.update 参数化
- [ ] CACHE 模块命名
- [ ] METRIC.market.query-multi 改名
- [ ] DIMENSION.table.sync-schema 移除

### 后端修复项
- [ ] METRIC.script.toggle-status 实现
- [ ] METRIC.market.trend 实现
- [ ] METRIC.market.query-tree 实现
- [ ] METRIC.version.list 实现
- [ ] METRIC.version.detail (GET) 实现
- [ ] METRIC.version.create 实现
- [ ] METRIC.version.comment 实现
- [ ] DIMENSION_SPINE.preview-data 实现
- [ ] CACHE.config 端点实现
- [ ] EXCHANGE_RATE.list 实现
- [ ] EXCHANGE_RATE CRUD 端点实现

---

## 🎯 修复后的验证方案

### 自动化测试
```bash
# 1. 启动后端
cd backend && mvn spring-boot:run

# 2. 启动前端
cd frontend && npm run dev

# 3. 运行 API 映射测试脚本
npm run test:api-mapping
```

### 手动验证
1. **指标计算结果**: 访问 `/calc-result` 页面，检查列表加载
2. **脚本管理**: 访问 `/script` 页面，检查脚本列表和执行
3. **架构分析**: 访问架构分析页面，检查统计和血缘图
4. **汇率管理**: 访问汇率管理页面，检查 CRUD 操作

---

**报告生成时间**: 2026-03-10
**分析工具**: 手动代码审查 + Bash 脚本提取
**置信度**: 95%
