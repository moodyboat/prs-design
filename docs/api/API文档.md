# PRS指标定义系统 API文档

**版本**: 2.0.0（重构版本）
**更新时间**: 2026-03-10
**访问地址**: http://localhost:21050/doc.html

---

## 📋 目录

- [系统概述](#系统概述)
- [架构说明](#架构说明)
- [认证方式](#认证方式)
- [响应格式](#响应格式)
- [API端点列表](#api端点列表)
  - [指标管理](#指标管理)
  - [维度表管理](#维度表管理)
  - [维度字段管理](#维度字段管理)
  - [事实表管理](#事实表管理)
  - [数据源管理](#数据源管理)
  - [脚本管理](#脚本管理)
  - [缓存管理](#缓存管理)
- [数据模型](#数据模型)
- [错误码说明](#错误码说明)

---

## 系统概述

PRS（Product Reporting System）指标定义系统提供完整的指标管理功能：

- **基础指标（L0）**：从事实表直接聚合计算
- **复合指标（L1+）**：基于其他指标组合计算
- **维度管理**：支持时间、机构、客户等多维度分析
- **SQL自动生成**：根据指标定义自动生成查询SQL

---

## 架构说明

### 2026-03-10 重构架构

```
前端请求
    ↓
Controller层（使用DTO接收请求，返回VO响应，统一Result包装）
    ↓
Service层（继承BaseService自动填充字段，消除代码重复）
    ↓
数据访问层（MyBatis-Plus）
    ↓
数据库
```

### 三层分离设计

**Entity → DTO → VO 转换流程**：

1. **Entity（数据库实体）**
   - 直接映射数据库表
   - 包含所有字段（包括敏感字段）

2. **DTO（数据传输对象）**
   - 用于Controller接收请求参数
   - 数据验证注解（@Valid, @NotNull等）

3. **VO（视图对象）**
   - 用于Controller返回响应数据
   - 包含格式化字段（如statusName、metricTypeName）
   - 不暴露敏感信息

---

## 认证方式

**当前版本**：暂未启用认证，所有接口可直接访问

**计划支持**：API Key认证（预留）

---

## 响应格式

### 统一响应结构

所有接口统一返回以下格式：

```json
{
  "code": 0,
  "message": "操作成功",
  "data": {
    // 具体数据
  },
  "timestamp": 1699000000000,
  "success": true
}
```

### 响应示例

**成功响应**：
```json
{
  "code": 0,
  "message": "查询成功",
  "data": {
    "records": [...],
    "total": 26,
    "current": 1,
    "size": 10
  },
  "timestamp": 1773073341028,
  "success": true
}
```

**失败响应**：
```json
{
  "code": -1,
  "message": "指标不存在",
  "data": null,
  "timestamp": 1773073341028,
  "success": false
}
```

---

## API端点列表

### 指标管理

#### 1. 查询指标列表（分页）
```
POST /v1/metric/base/list
```

**请求参数**（MetricQueryRequest）：
```json
{
  "current": 1,
  "size": 10,
  "metricCode": "LOAN",
  "metricName": "贷款",
  "metricType": "BASE",
  "metricLevel": 0,
  "factTableCode": "fact_daily_balance"
}
```

**响应**：
```json
{
  "code": 0,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 262,
        "metricCode": "INTEREST_INCOME",
        "metricName": "利息收入",
        "metricType": "BASE",
        "metricTypeName": "基础指标",
        "metricLevel": 0,
        "metricLevelName": "L0",
        "status": "ACTIVE",
        "statusName": "启用"
      }
    ],
    "total": 26
  }
}
```

---

#### 2. 查询指标详情
```
GET /v1/metric/base/{id}
```

**路径参数**：
- `id`: 指标ID（必填）

**响应**：
```json
{
  "code": 0,
  "data": {
    "id": 262,
    "metricCode": "INTEREST_INCOME",
    "metricName": "利息收入",
    "factTableCode": "fact_daily_balance",
    "aggregationFunction": "SUM",
    "metricTypeName": "基础指标",
    "statusName": "启用"
  }
}
```

---

#### 3. 创建指标
```
POST /v1/metric/base
```

**请求参数**（MetricCreateRequest）：
```json
{
  "metricCode": "NEW_METRIC",
  "metricName": "新指标",
  "metricType": "BASE",
  "metricLevel": 0,
  "factTableCode": "fact_daily_balance",
  "aggregationFunction": "SUM",
  "metricFieldCode": "balance",
  "dataDateType": "DAY"
}
```

---

#### 4. 更新指标
```
PUT /v1/metric/base/{id}
```

---

#### 5. 删除指标
```
DELETE /v1/metric/base/{id}
```

---

#### 6. 生成指标SQL
```
GET /v1/metric/base/generate-sql/{metricCode}
```

**路径参数**：
- `metricCode`: 指标编码

**响应**：
```sql
DELETE FROM metric_calc_result
WHERE metric_code = 'INTEREST_INCOME' AND etl_date = CAST('${etl_date}' AS DATE);

INSERT INTO metric_calc_result (...)
SELECT ...
```

---

### 维度表管理

#### 1. 查询维度表列表
```
POST /v1/dimension/table/list
```

#### 2. 创建维度表
```
POST /v1/dimension/table
```

#### 3. 更新维度表
```
PUT /v1/dimension/table/{id}
```

#### 4. 删除维度表
```
DELETE /v1/dimension/table/{id}
```

---

### 维度字段管理

#### 1. 查询维度字段列表
```
POST /v1/dimension/field/list
```

#### 2. 新增维度字段
```
POST /v1/dimension/field
```

#### 3. 更新维度字段
```
PUT /v1/dimension/field/{id}
```

---

### 事实表管理

#### 1. 查询事实表列表
```
POST /v1/fact-table/list
```

#### 2. 新增事实表
```
POST /v1/fact-table
```

---

### 脚本管理

#### 1. 查询脚本列表
```
GET /v1/script/list
```

#### 2. 执行脚本
```
POST /v1/script/execute
```

---

### 缓存管理

#### 1. 获取缓存统计
```
GET /v1/cache/stats
```

**响应**：
```json
{
  "code": 0,
  "data": {
    "L1_Caffeine": {
      "hitCount": 1250,
      "missCount": 50,
      "hitRate": "96.15%"
    }
  }
}
```

#### 2. 清除缓存
```
DELETE /v1/cache/clear/{cacheName}
```

---

## 数据模型

### MetricBaseInfoVO（指标视图对象）

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| `id` | Long | 指标ID | 262 |
| `metricCode` | String | 指标编码 | INTEREST_INCOME |
| `metricName` | String | 指标名称 | 利息收入 |
| `metricType` | String | 指标类型 | BASE/COMPOUND/DERIVED |
| `metricTypeName` | String | 指标类型名称 | 基础指标/复合指标 |
| `metricLevel` | Integer | 指标层级 | 0/1/2/3... |
| `metricLevelName` | String | 层级名称 | L0/L1/L2... |
| `status` | String | 状态码 | ACTIVE/INACTIVE/DRAFT |
| `statusName` | String | 状态名称 | 启用/禁用 |
| `factTableCode` | String | 事实表编码 | fact_daily_balance |
| `aggregationFunction` | String | 聚合函数 | SUM/COUNT/AVG |
| `hasFormula` | Boolean | 是否有公式 | true/false |

---

## 错误码说明

| 错误码 | 说明 | 示例 |
|--------|------|------|
| `0` | 成功 | 操作成功完成 |
| `-1` | 业务错误 | 参数错误、数据不存在等 |
| `400` | 请求参数错误 | 必填参数缺失 |
| `500` | 服务器内部错误 | 系统异常 |

---

## 使用示例

### 示例1：查询基础指标列表

```bash
curl -X POST "http://localhost:21050/v1/metric/base/list" \
  -H "Content-Type: application/json" \
  -d '{
    "current": 1,
    "size": 10,
    "metricType": "BASE"
  }'
```

### 示例2：创建新指标

```bash
curl -X POST "http://localhost:21050/v1/metric/base" \
  -H "Content-Type: application/json" \
  -d '{
    "metricCode": "NEW_METRIC",
    "metricName": "新指标",
    "metricType": "BASE",
    "metricLevel": 0,
    "factTableCode": "fact_daily_balance",
    "aggregationFunction": "SUM",
    "metricFieldCode": "balance"
  }'
```

### 示例3：生成指标SQL

```bash
curl -X GET "http://localhost:21050/v1/metric/base/generate-sql/INTEREST_INCOME"
```

---

## 变更日志

### v2.0.0 (2026-03-10)
**重大重构版本**

#### 新增特性：
- ✅ Controller使用DTO/VO三层分离
- ✅ 统一Result响应格式
- ✅ Service继承BaseService自动填充字段
- ✅ 新增通用工具类（QueryBuilder、ResultBuilder、ValidationUtils）
- ✅ 完善Swagger API文档注解

#### 变更内容：
- 🔄 MetricBaseInfoController完全重构
- 🔄 请求参数改为MetricQueryRequest DTO
- 🔄 响应数据改为MetricBaseInfoVO
- 🔄 删除重复的CacheStatsController
- 🔄 标记废弃的MetricDimensionController

#### API变更：
- **POST /v1/metric/base/list** 请求参数改为DTO
- 响应新增格式化字段：metricTypeName, statusName, metricLevelName
- 新增工具类包：util包下的3个工具类

---

## 联系方式

- **技术支持**：PRS开发团队
- **项目地址**：/prs-design
- **Swagger UI**：http://localhost:21050/doc.html

---

**文档生成时间**：2026-03-10
**文档版本**：2.0.0
