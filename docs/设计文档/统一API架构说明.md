# 统一API架构说明文档

**版本**: v1.0.0
**创建日期**: 2026-03-07
**适用范围**: PRS指标定义系统

---

## 📋 文档目的

本文档说明PRS指标定义系统所采用的**统一API架构**，避免开发人员和测试人员因使用废弃的API路径而误判功能缺失。

---

## 🎯 核心概念

### 什么是统一API架构？

统一API架构是指使用**单个API端点**来管理多种相似类型的资源，通过**请求参数**来区分资源类型，而不是为每种类型创建独立的端点。

**传统架构**（已废弃）：
```
GET  /v1/metric/base/list       → 基础指标
GET  /v1/metric/compound/list   → 复合指标
GET  /v1/metric/derived/list    → 衍生指标
```

**统一API架构**（当前使用）：
```
POST /v1/metric/base/list
Body: { "metricType": "BASE" | "COMPOUND" | "DERIVED" | [empty] }
```

---

## 📊 API端点映射

### 指标管理API

| 功能 | 端点 | 方法 | 说明 |
|-----|------|------|------|
| 查询指标列表 | `/v1/metric/base/list` | POST | **统一入口**，通过metricType筛选 |
| 查询指标详情 | `/v1/metric/base/{id}` | GET | 根据ID查询（所有类型通用） |
| 创建指标 | `/v1/metric/base` | POST | 根据metricType字段判断类型 |
| 更新指标 | `/v1/metric/base` | POST | Upsert模式，有ID则更新 |
| 删除指标 | `/v1/metric/base/{id}` | DELETE | 根据ID删除（所有类型通用） |
| 生成SQL | `/v1/metric/base/generate-sql/{code}` | GET | 根据metricCode自动识别类型 |

### 废弃的API路径

| 废弃路径 | 替代方案 | 说明 |
|---------|---------|------|
| `/v1/metric/compound/list` | `POST /v1/metric/base/list` + `{"metricType": "COMPOUND"}` | 复合指标查询 |
| `/v1/metric/base/list` (GET方法) | `POST /v1/metric/base/list` | 统一使用POST |
| `metric-compound.js` | `metric-base.js` | 前端API文件 |

---

## 🔧 使用指南

### 后端使用

#### 查询所有指标

```java
@RestController
@RequestMapping("/v1/metric/base")
public class MetricBaseInfoController {

    @PostMapping("/list")
    public IPage<MetricBaseInfo> list(@RequestBody MetricBaseInfo query) {
        // 不指定metricType → 返回所有指标
        return metricBaseInfoService.page(page, wrapper);
    }
}
```

**请求示例**：
```bash
curl -X POST http://localhost:21050/v1/metric/base/list \
  -H "Content-Type: application/json" \
  -d '{
    "current": 1,
    "size": 10
  }'
```

**响应**：返回所有类型的基础指标+复合指标

#### 查询特定类型指标

```java
@PostMapping("/list")
public IPage<MetricBaseInfo> list(@RequestBody MetricBaseInfo query) {
    // 通过metricType参数筛选
    if (StringUtils.hasText(query.getMetricType())) {
        wrapper.eq(MetricBaseInfo::getMetricType, query.getMetricType());
    }
    return metricBaseInfoService.page(page, wrapper);
}
```

**请求示例**：
```bash
# 查询复合指标
curl -X POST http://localhost:21050/v1/metric/base/list \
  -H "Content-Type: application/json" \
  -d '{
    "metricType": "COMPOUND",
    "current": 1,
    "size": 10
  }'

# 查询基础指标
curl -X POST http://localhost:21050/v1/metric/base/list \
  -H "Content-Type: application/json" \
  -d '{
    "metricType": "BASE",
    "current": 1,
    "size": 10
  }'
```

### 前端使用

#### 导入正确的API文件

```javascript
// ✅ 正确 - 使用统一API
import { listMetricBase, createMetricBase } from '@/api/metric-base'

// ❌ 错误 - 使用废弃的API
import { listMetricCompound } from '@/api/metric-compound'
```

#### 查询复合指标

```javascript
import { listMetricBase } from '@/api/metric-base'

// 方式1: 直接传参
const compoundMetrics = await listMetricBase({
  metricType: 'COMPOUND',
  current: 1,
  size: 10
})

// 方式2: 使用别名方法（内部调用统一API）
import { listCompoundMetrics } from '@/api/metric-base'
const compoundMetrics = await listCompoundMetrics({ current: 1, size: 10 })
```

#### 创建复合指标

```javascript
import { createMetricBase } from '@/api/metric-base'

const newMetric = await createMetricBase({
  metricCode: 'PROFIT_MARGIN',
  metricName: '利润率',
  metricType: 'COMPOUND',      // 关键：指定类型
  metricLevel: 1,
  formulaExpression: '(净利润 / 营业收入) * 100',
  components: JSON.stringify([
    { baseMetricCode: 'NET_PROFIT', componentAlias: '净利润' },
    { baseMetricCode: 'OPERATING_REVENUE', componentAlias: '营业收入' }
  ])
})
```

---

## 📋 指标类型说明

### metricType 枚举值

| 值 | 说明 | 层级 | 数量 |
|---|------|------|------|
| `BASE` | 基础指标 | L0 | 22条 |
| `COMPOUND` | 复合指标 | L1+ | 10条 |
| `DERIVED` | 衍生指标 | L2+ | 0条 |

### 后端枚举定义

```java
package com.gdgp.metric.enums;

public enum MetricType {
    BASE("BASE", "基础指标"),
    COMPOUND("COMPOUND", "复合指标"),
    DERIVED("DERIVED", "衍生指标");

    private final String code;
    private final String description;

    // Getters and methods
    public String getCode() { return code; }
    public String getDescription() { return description; }
}
```

### 前端常量定义

```javascript
// frontend/metric-app/src/constants/metric.js
export const MetricTypes = {
  BASE: 'BASE',
  COMPOUND: 'COMPOUND',
  DERIVED: 'DERIVED'
}

export const MetricTypeLabels = {
  BASE: '基础指标',
  COMPOUND: '复合指标',
  DERIVED: '衍生指标'
}
```

---

## 🐛 常见错误与解决方案

### 错误1: 404 Not Found

**症状**：
```bash
curl -X POST http://localhost:21050/v1/metric/compound/list
# 返回: 404 Not Found
```

**原因**：使用了废弃的API路径

**解决方案**：
```bash
# ✅ 正确
curl -X POST http://localhost:21050/v1/metric/base/list \
  -H "Content-Type: application/json" \
  -d '{"metricType": "COMPOUND", "current": 1, "size": 10}'
```

### 错误2: 返回所有类型而非特定类型

**症状**：期望只返回复合指标，但返回了所有指标

**原因**：请求体中缺少 `metricType` 参数

**解决方案**：
```javascript
// ❌ 错误 - 缺少metricType
const metrics = await listMetricBase({ current: 1, size: 10 })

// ✅ 正确 - 添加metricType筛选
const metrics = await listMetricBase({
  metricType: 'COMPOUND',
  current: 1,
  size: 10
})
```

### 错误3: 类型不匹配

**症状**：创建指标后，查询时发现类型不对

**原因**：创建时未指定 `metricType` 或指定了错误的值

**解决方案**：
```javascript
// ✅ 正确 - 明确指定metricType
await createMetricBase({
  metricCode: 'TEST_METRIC',
  metricName: '测试指标',
  metricType: 'COMPOUND',  // 必须明确指定
  // ... 其他字段
})
```

---

## 📊 数据验证

### 验证复合指标存在

```bash
# 方法1: 通过API验证
curl -X POST http://localhost:21050/v1/metric/base/list \
  -H "Content-Type: application/json" \
  -d '{"metricType": "COMPOUND", "current": 1, "size": 10}' \
  | python3 -m json.tool | grep '"total"'

# 预期输出: "total": 10

# 方法2: 通过数据库验证
mysql -u root -p900110 ads -e "
SELECT COUNT(*) as count
FROM metric_base_info
WHERE metric_type = 'COMPOUND' AND is_deleted = 0;
"

# 预期输出: +-------+
#           | count |
#           +-------+
#           |    10 |
#           +-------+
```

### 验证字段类型

```sql
-- 查看指标类型分布
SELECT metric_type, COUNT(*) as count
FROM metric_base_info
WHERE is_deleted = 0
GROUP BY metric_type;

-- 预期输出:
-- +-----------+-------+
-- |metric_type| count |
-- +-----------+-------+
-- |BASE       |     22|
-- |COMPOUND   |     10|
-- +-----------+-------+
```

---

## ✅ 测试检查清单

测试指标功能时，请按以下清单检查：

- [ ] 确认使用的是 `/v1/metric/base/list` 而非 `/v1/metric/compound/list`
- [ ] 请求方法使用的是 `POST` 而非 `GET`
- [ ] 请求体中包含 `metricType` 参数（如需筛选特定类型）
- [ ] 前端导入的是 `metric-base.js` 而非 `metric-compound.js`
- [ ] 响应中的 `metricType` 字段值符合预期
- [ ] 数据库查询验证数据存在

---

## 📖 参考资源

### 相关文档

- [CLAUDE.md](../../CLAUDE.md) - 开发指南和API规范
- [README.md](../../README.md) - 项目说明
- [后端Controller代码](../../backend/gdgp-metric/gdgp-metric-provider/src/main/java/com/gdgp/metric/controller/MetricBaseInfoController.java)
- [前端API代码](../../frontend/metric-app/src/api/metric-base.js)

### 相关代码文件

**后端**：
- `MetricBaseInfoController.java` - 统一API控制器
- `MetricBaseInfoService.java` - 业务逻辑
- `MetricType.java` - 类型枚举

**前端**：
- `metric-base.js` - 统一API封装
- `metric-compound.js` - 废弃API（向后兼容）
- `views/Metric/List.vue` - 指标列表页面
- `views/Metric/Compound/FormEnhanced.vue` - 复合指标表单

---

## 🎓 最佳实践

### 推荐做法

1. **始终使用统一API**
   ```javascript
   // ✅ 推荐
   import { listMetricBase } from '@/api/metric-base'

   // ❌ 不推荐
   import { listMetricCompound } from '@/api/metric-compound'
   ```

2. **明确指定metricType**
   ```javascript
   // ✅ 推荐 - 明确指定
   listMetricBase({ metricType: 'COMPOUND', current: 1, size: 10 })

   // ⚠️  谨慎使用 - 返回所有类型
   listMetricBase({ current: 1, size: 10 })
   ```

3. **使用枚举常量而非字符串**
   ```javascript
   // ✅ 推荐
   import { MetricTypes } from '@/constants/metric'
   listMetricBase({ metricType: MetricTypes.COMPOUND })

   // ❌ 不推荐
   listMetricBase({ metricType: 'COMPOUND' })
   ```

4. **错误处理**
   ```javascript
   try {
     const result = await listMetricBase({
       metricType: 'COMPOUND',
       current: 1,
       size: 10
     })
     // 验证返回的数据类型
     console.log('返回条数:', result.total)
   } catch (error) {
     if (error.response?.status === 404) {
       console.error('API路径错误，请检查是否使用统一API')
     }
   }
   ```

---

## 📝 变更日志

| 版本 | 日期 | 变更内容 |
|-----|------|---------|
| v1.0.0 | 2026-03-07 | 初始版本，统一API架构说明 |

---

**文档维护**: 本文档应随系统架构演进而更新
**问题反馈**: 如发现本文档与实际代码不符，请及时更新
