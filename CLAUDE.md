# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

---

## ⚡ Quick Start

```bash
# 1. Initialize database (first time only)
mysql -u root -p900110 ads < backend/gdgp-metric/gdgp-metric-provider/src/main/resources/sql/schema/init-database.sql

# 2. Start backend (port 21050)
cd backend/gdgp-metric/gdgp-metric-provider && mvn spring-boot:run

# 3. Start frontend (port 5173) - in new terminal
cd frontend/metric-app && npm run dev

# 4. Verify services
curl http://localhost:21050/v1/dimension/table/list  # Backend health
redis-cli ping                                         # Redis
mysql -u root -p900110 -e "SELECT 1"                  # MySQL
open http://localhost:21050/doc.html                  # Swagger API documentation
```

---

## 🏗️ Architecture Overview (Updated 2026-03-10)

### Project Structure

```
prs-design/
├── backend/gdgp-metric/gdgp-metric-provider/  # Spring Boot后端（单模块）
│   ├── src/main/java/com/gdgp/metric/
│   │   ├── controller/    # 23个REST控制器
│   │   ├── service/       # 业务逻辑层
│   │   │   ├── BaseService.java (通用基类)
│   │   │   └── impl/        # 24个Service实现
│   │   ├── entity/        # JPA实体（全部继承BaseEntity）
│   │   ├── mapper/        # MyBatis-Plus mappers
│   │   ├── dto/           # 请求/响应DTO
│   │   ├── vo/           # 视图对象
│   │   ├── config/       # Spring配置
│   │   ├── util/         # 工具类
│   │   └── constants/   # 常量定义
│   └── src/main/resources/
│       ├── application.yml
│       └── sql/schema/  # 数据库脚本
│
└── frontend/metric-app/   # Vue 3前端
    ├── src/
    │   ├── api/          # API层（统一配置）
    │   │   └── endpoints.js  # ⭐ 统一API端点配置
    │   ├── components/   # 可复用组件
    │   │   └── common/     # ⭐ 通用组件库（StatusTag等）
    │   ├── views/        # 页面组件
    │   ├── stores/       # Pinia状态管理
    │   ├── router/       # Vue Router配置
    │   ├── utils/        # 工具函数
    │   └── constants/    # 前端常量
    └── docs/            # 前端文档
```

### Key Architectural Patterns

**1. 配置驱动的SQL生成引擎**
- 前端配置 → 保存到配置表 → 后端读取配置 → 动态生成SQL
- 核心配置表：`dimension_relation`, `dim_table_def`, `dim_field_def`, `metric_base_info`
- 维度脊（Dimension Spine）是动态生成的SQL子查询，不是物理表

**2. 统一API架构**
- 所有API通过 `src/api/endpoints.js` 集中管理
- 支持参数化URL生成：`detail: (id) => \`/v1/resource/${id}\``
- 通过 `metricType` 参数区分基础指标和复合指标

**3. 字段用途类型系统（2026-03-10重构）**
```java
// 字段用途类型（String类型）
field_usage_type:
  - "维度" - 作为分析维度使用，必须有dimension_name
  - "属性" - 作为属性字段使用，dimension_name为null
  - null - 未选择状态

// 数据一致性规则
if ("维度".equals(fieldUsageType)) {
    // dimensionName 必须有值
} else {
    // dimensionName 必须为null
}
```

**4. Service层继承模式**
- CRUD型Service：继承 `BaseService<Mapper, Entity>`
- 工具型Service：可以不继承（如CacheStatsServiceImpl）
- BaseService提供：自动填充、DTO转换、软删除过滤

---

---

## ⚠️ Critical Warnings - READ THIS FIRST

### 1. ServiceImpl Infinite Recursion (Most Critical)
**Symptom:** API 500 error, `StackOverflowError` in logs

**Never override IService methods and call `this.method()`:**
```java
// ❌ WRONG - Infinite recursion
@Override
public IPage<Entity> page(Page<Entity> page, LambdaQueryWrapper<Entity> wrapper) {
    return this.page(page, wrapper);  // Calls itself!
}

// ✅ CORRECT - Use super or don't override
@Override
public IPage<Entity> page(Page<Entity> page, LambdaQueryWrapper<Entity> wrapper) {
    return super.page(page, wrapper);  // OR just don't override
}
```

**Rule:** Applies to `page()`, `list()`, `getById()`, and all inherited IService methods.

### 4. API Endpoint Configuration (CRITICAL - Updated 2026-03-10)
**Symptom:** JavaScript error `TypeError: METRIC.version.rollback is not a function`

**Always use function form for endpoints with parameters:**
```javascript
// ❌ WRONG - String form (cannot accept parameters)
export const METRIC = {
  version: {
    rollback: `${API_VERSION}/metric/version/rollback`,
    // This will fail when called as METRIC.version.rollback('${id}')
  }
}

// ✅ CORRECT - Function form (accepts parameters)
export const METRIC = {
  version: {
    rollback: (id) => `${API_VERSION}/metric/version/rollback/${id}`,
    // Now METRIC.version.rollback('${id}') works correctly
  }
}
```

**Pattern:**
- Static URLs (no parameters): `create: '/v1/resource'`
- Dynamic URLs (with parameters): `detail: (id) => '/v1/resource/${id}'`

---

### 2. MyBatis-Plus Conditional Filters with Null
**Symptom:** Query returns empty results even though database has records

```java
// ❌ WRONG - Returns no results!
wrapper.like(Entity::getName, null);

// ✅ CORRECT - Always check null/empty first
if (name != null && !name.isEmpty()) {
    wrapper.like(Entity::getName, name);
}
```

### 3. Entity Timestamp Fields Required (Updated 2026-03-10)
**Symptom:** API 500 error, MyBatis-Plus mapping failure

**All entities must extend BaseEntity (v2.0.0架构):**
```java
@TableName("table_name")
public class EntityName extends BaseEntity {  // ✅ 继承BaseEntity
    // ... business fields ...
    // 不需要手动定义：createdTime, updatedTime, createdBy, updatedBy, isDeleted
    // 这些字段已由BaseEntity提供
}
```

**BaseEntity提供的公共字段：**
```java
public abstract class BaseEntity {
    @TableId(type = IdType.AUTO)
    protected Long id;

    @TableField(fill = FieldFill.INSERT)  // 自动填充
    protected String createdBy;

    @TableField(fill = FieldFill.INSERT)  // 自动填充
    protected LocalDateTime createdTime;

    @TableField(fill = FieldFill.UPDATE)  // 自动填充
    protected String updatedBy;

    @TableField(fill = FieldFill.UPDATE)  // 自动填充
    protected LocalDateTime updatedTime;

    @TableLogic  // 逻辑删除
    protected Integer isDeleted;
}
```

**Service层自动填充机制：**
```java
// ✅ 正确：继承BaseService，自动填充字段
public class SomeServiceImpl extends BaseService<SomeMapper, SomeEntity> {

    public boolean save(SomeEntity entity) {
        // BaseService会自动填充：
        // - createdBy = UserContext.getCurrentUsername()
        // - createdTime = LocalDateTime.now()
        // - isDeleted = 0
        return super.save(entity);  // 自动填充生效
    }

    public boolean updateById(SomeEntity entity) {
        // BaseService会自动填充：
        // - updatedBy = UserContext.getCurrentUsername()
        // - updatedTime = LocalDateTime.now()
        return super.updateById(entity);  // 自动填充生效
    }
}

// ❌ 错误：手动设置字段
public boolean save(SomeEntity entity) {
    entity.setCreatedBy("admin");  // 不要手动设置！
    entity.setCreatedTime(LocalDateTime.now());  // 不要手动设置！
    return baseMapper.insert(entity);
}
```

**关键改进（v2.0.0）：**
- ✅ 所有Entity继承BaseEntity
- ✅ 所有Service继承BaseService
- ✅ 自动填充createdBy/updatedBy/createdTime/updatedTime
- ✅ 移除了22处硬编码setCreatedBy/setUpdatedBy
- ✅ 移除了4处@Lazy循环依赖

### 4. 🔥 NEVER Modify Unused Code (IRON RULE)
**Symptom:** "Fixed" code has no effect, problem still exists

**Real Incident (2026-03-06):**
```javascript
// ❌ WRONG - Modified Form.vue (NOT USED BY ROUTING)
// Routing actually uses FormEnhanced.vue!
// Result: 2 hours wasted, user complained "still not fixed"

// ✅ CORRECT WORKFLOW:
// Step 1: Check router config FIRST
cat frontend/metric-app/src/router/index.js | grep -i "form"
// Output: component: () => import('@/views/Metric/Compound/FormEnhanced.vue')

// Step 2: Search component references
grep -r "import.*Form" frontend/metric-app/src/

// Step 3: Only modify ACTUAL used file
edit FormEnhanced.vue

// Step 4: Verify with browser DevTools
console.log('[TEST] FormEnhanced mounted')
// Check browser console for output
```

### 5. 🏷️ 字段用途类型 (CRITICAL - Updated 2026-03-09)
**Symptom:** Field type logic fails, dimension names not cleared properly

**Background:** Dimension field management was refactored from `is_dimension` (Integer: 1/0/null) to `field_usage_type` (String: "维度"/"属性"/null)

**Critical Rules:**
```java
// ❌ WRONG: Old is_dimension field (DO NOT USE)
if (entity.getIsDimension() == 1) { ... }

// ✅ CORRECT: New field_usage_type field
if ("维度".equals(entity.getFieldUsageType())) { ... }
```

**Data Consistency Rule:**
- When `field_usage_type = "维度"` → `dimension_name` MUST have value
- When `field_usage_type = "属性"` or `null` → `dimension_name` MUST be null

**Frontend-Backend Alignment:**
```javascript
// Frontend: Use Chinese strings
<el-select v-model="row.fieldUsageType">
  <el-option label="维度" value="维度" />
  <el-option label="属性" value="属性" />
</el-select>

// Backend: Handle Chinese values
if ("维度".equals(fieldUsageType)) {
    updateWrapper.set(DimFieldDef::getDimensionName, dimensionName);
} else {
    updateWrapper.set(DimFieldDef::getDimensionName, null);
}
```

**MANDATORY Pre-Modification Checklist:**

**Frontend Component Changes:**
```bash
# ✅ ALWAYS execute BEFORE modifying any .vue file:
# 1. Check router config
grep -r "ComponentName" frontend/metric-app/src/router/

# 2. Search imports/references
grep -r "ComponentName" frontend/metric-app/src/ --include="*.vue" --include="*.js"

# 3. List similar files (to avoid wrong file)
find frontend/metric-app/src/views -name "*ComponentName*"

# 4. AFTER modification: Verify runtime
# Add console.log, refresh browser, check console output
```

**Backend Service Changes:**
```bash
# 1. Check Controller → Service mapping
grep -r "ServiceName" backend/*/controller/

# 2. Check @Autowired injections
grep -r "Autowired.*ServiceName" backend/

# 3. Check inheritance (extends/implements)
grep -A 5 "class ServiceNameImpl" backend/*/service/impl/

# 4. AFTER modification: Restart backend, call API, check logs
```

---

## 🏗️ Core Architecture: Dimension-Driven SQL Generation Engine

**System Philosophy (CRITICAL):**

This is a **configuration-driven SQL generation engine**. The core principle is:

```
Frontend Configuration → Save to Config Tables → Backend Reads Config → Generates SQL
```

### Understanding the Engine

1. **Configuration Tables** (The "Source of Truth"):
   - `dimension_relation`: Dimension JOIN relationships (JOIN type, order, conditions)
   - `dim_table_def`: Dimension table definitions
   - `dim_field_def`: Dimension field definitions
   - `metric_dimension`: Metric-dimension bindings

2. **Dimension Spine Generation** (The Core):
   - The "dimension spine DIM" is a **dynamically generated SQL subquery**, NOT a physical table
   - Generated as: `SELECT DISTINCT dim1.field, dim2.field FROM dim1 CROSS JOIN dim2`
   - Used as the FROM clause in all metric queries
   - Ensures dimension completeness (shows all dimension combinations, even if no data)

3. **SQL Generation Patterns**:

   **For Compound Metrics (DELETE + INSERT):**
   ```sql
   DELETE FROM metric_calc_result WHERE metric_code = 'COMPOUND_1';
   INSERT INTO metric_calc_result (...)
   SELECT
     (M1.metric_value / M2.metric_value) * 100 AS metric_value
   FROM ({dimension spine SQL}) DIM
   LEFT JOIN (subquery for M1) ON ...
   LEFT JOIN (subquery for M2) ON ...;
   ```

   **For Metric Market Queries (SELECT only):**
   ```sql
   SELECT
     DIM.customer_no,
     M1.metric_value AS METRIC_1,
     M2.metric_value AS METRIC_2
   FROM ({dimension spine SQL}) DIM
   LEFT JOIN (subquery for M1) ON ...
   LEFT JOIN (subquery for M2) ON ...;
   ```

**Key Components:**

| Component | Location | Purpose |
|-----------|----------|---------|
| `DimensionSelector.vue` | `frontend/.../components/Dimension/` | Universal dimension selector (single/multiple mode) |
| `SpinePreview.vue` | `frontend/.../components/Dimension/` | SQL preview with data preview and execution plan |
| `MetricSelector.vue` | `frontend/.../components/Metric/` | Universal metric selector (single/multiple mode) |
| `DimensionSpineService` | `backend/.../service/` | Generates dimension spine SQL from config |
| `DimensionSpineController` | `backend/.../controller/` | API endpoints for spine generation |
| `CompoundMetricSqlGenerator` | `backend/.../service/impl/` | Uses DimensionSpineService for compound metrics |

**Critical Rules:**

1. **NEVER hardcode dimension tables** - Always read from `dimension_relation`
2. **NEVER hardcode field mappings** - Always use `field_code → column_name` from cache
3. **ALWAYS use dimension spine as FROM** - Never start FROM fact tables
4. **ALWAYS generate SQL dynamically** - Never store generated SQL as physical tables

**Common Anti-Patterns to Avoid:**

❌ **WRONG**: Hardcoding dimension spine
```java
String spine = "SELECT customer_no, data_date FROM dim_customer CROSS JOIN dim_date";
```

✅ **CORRECT**: Generate from configuration
```java
String spine = dimensionSpineService.generateSpineSql(
    Arrays.asList("customer_no", "data_date"),
    filters
);
```

❌ **WRONG**: Assuming metric_id field exists
```java
sql.append("WHERE metric_id = ").append(metricId);
```

✅ **CORRECT**: Use metric_code
```java
sql.append("WHERE metric_code = '").append(metricCode).append("'");
```

---

## 🔑 Unified API Architecture (CRITICAL)

### ⚠️ Important: Unified Metric API

**This system uses a unified API architecture for all metric types.**

### API Endpoint

```
POST /v1/metric/base/list
```

### Request Parameters

```json
{
  "current": 1,
  "size": 10,
  "metricCode": "OPTIONAL_FILTER",
  "metricName": "OPTIONAL_FILTER",
  "metricType": "BASE | COMPOUND | DERIVED | [empty for all]",
  "metricLevel": 0,
  "factTableCode": "OPTIONAL_FILTER"
}
```

### Metric Types

| Type | Code | Description | Count |
|------|------|-------------|-------|
| 基础指标 | `BASE` | L0层，直接从事实表聚合 | 12条 |
| 复合指标 | `COMPOUND` | L1+层，基于其他指标计算 | 13条 |
| 衍生指标 | `DERIVED` | 高级衍生计算 | 0条 |

### Frontend Usage Examples

```javascript
import { listMetricBase, createMetricBase, updateMetricBase } from '@/api/metric-base'

// ✅ Query all metrics
const allMetrics = await listMetricBase({ current: 1, size: 10 })

// ✅ Query only base metrics
const baseMetrics = await listMetricBase({
  metricType: 'BASE',
  current: 1,
  size: 10
})

// ✅ Query only compound metrics
const compoundMetrics = await listMetricBase({
  metricType: 'COMPOUND',
  current: 1,
  size: 10
})
```

### Deprecated APIs (DO NOT USE)

The following routes have been **deprecated** and may return 404:

- ❌ `/v1/metric/compound/list` (use `/v1/metric/base/list` with `metricType: 'COMPOUND'`)
- ❌ `metric-compound.js` (use `metric-base.js` instead)

---

## 🔗 指标维度继承机制（核心设计）

> **规范等级**: 🔴 CRITICAL - 核心设计原理
> **设计原则**: 维度自动继承，无需手动配置

### 📋 核心概念

**维度继承是系统的核心自动化机制**，确保指标在各个层级都能正确关联维度数据。

**关键原则：**
- ✅ **自动继承** - 维度通过交集计算自动继承，无需手动配置
- ✅ **向上追溯** - 从 L0 → L1 → L2 → L3+ 逐层自动计算
- ✅ **交集算法** - 公共维度 = Dimension1 ∩ Dimension2 ∩ ... ∩ DimensionN
- ❌ **禁止硬编码** - 不要在代码中硬编码维度关系

### 🏷️ 字段用途类型 (field_usage_type)

**重要更新 (2026-03-09)**: 维度字段管理已重构为更语义化的设计

**字段定义**:
- `field_usage_type` (VARCHAR): 字段用途类型
  - `"维度"` - 作为分析维度使用，必须有 `dimension_name`
  - `"属性"` - 作为属性字段使用，`dimension_name` 为 null
  - `null` - 未选择（默认状态）

**数据规则**:
```java
// ✅ CORRECT: 维度字段必须有维度名称
if ("维度".equals(fieldUsageType)) {
    // dimensionName 不能为空
    updateWrapper.set(DimFieldDef::getDimensionName, dimensionName);
} else {
    // 属性或未选择：强制清空维度名称
    updateWrapper.set(DimFieldDef::getDimensionName, null);
}
```

**前端处理**:
```javascript
// el-select 使用字符串值
<el-select v-model="row.fieldUsageType">
  <el-option label="维度" value="维度" />
  <el-option label="属性" value="属性" />
</el-select>

// 条件渲染
<el-input v-if="row.fieldUsageType === '维度'" v-model="row.dimensionName" />
```

### 🎯 维度继承链

```
┌─────────────────────────────────────────────────────────────┐
│  Fact Table (事实表)                                         │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ fact_daily_balance                                   │   │
│  │ Dimensions: {customer_no, data_date, product_id}    │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                          ↓ 继承全部维度
┌─────────────────────────────────────────────────────────────┐
│  L0 Base Metric (基础指标)                                  │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ TOTAL_LOAN_BAL (贷款总余额)                          │   │
│  │ Dimensions: {customer_no, data_date}                 │   │
│  │ 说明: 从事实表继承（配置时选择使用的维度）            │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│  L1 Compound Metric (复合指标)                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ NET_INTEREST_INCOME (净利息收入)                     │   │
│  │ Child Metrics:                                       │   │
│  │   - INTEREST_INCOME (L0): {customer_no, data_date}   │   │
│  │   - INTEREST_EXPENSE (L0): {customer_no, data_date}  │   │
│  │ Intersection: {customer_no, data_date} ∩ {customer_no, data_date} │
│  │ Result: {customer_no, data_date}                     │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### 🔄 自动继承机制

#### L0 基础指标维度继承

**来源：事实表接入配置**

```sql
-- 1. 事实表接入时配置维度字段
INSERT INTO data_field_def (table_code, field_code, column_name, ...)
VALUES ('fact01', 'customer_no', 'customer_id', ...);

-- 2. 创建基础指标时选择使用的维度
INSERT INTO metric_dimension (metric_code, dim_field_code, priority, ...)
VALUES ('TOTAL_LOAN_BAL', 'customer_no', 1, ...);

-- 3. 维度自动保存到 metric_base_info.dimensions 字段
UPDATE metric_base_info
SET dimensions = '[{"dim_source":"USER","dim_field_code":"customer_no",...}]'
WHERE metric_code = 'TOTAL_LOAN_BAL';
```

#### L1+ 复合指标维度继承

**来源：子指标维度交集自动计算**

**API 调用：**
```bash
# 计算复合指标的维度交集（自动保存）
POST /v1/metric/dimension/calculate-common?compoundMetricCode=L2_INTEREST_RATIO
Content-Type: application/json

["NET_INTEREST_INCOME", "TOTAL_LOAN_BAL"]
```

**后端处理流程：**
```java
// 1. 获取所有子指标的维度
List<String> childMetricCodes = Arrays.asList("NET_INTEREST_INCOME", "TOTAL_LOAN_BAL");
Map<String, Set<String>> allDimensions = new HashMap<>();

for (String code : childMetricCodes) {
    MetricBaseInfo metric = getByCode(code);
    Set<String> dims = parseDimensions(metric.getDimensions()); // {customer_no, data_date}
    allDimensions.put(code, dims);
}

// 2. 计算交集
Set<String> intersection = calculateIntersection(allDimensions.values());
// Result: {customer_no, data_date}

// 3. 保存到 metric_base_info.dimensions
metric.setDimensions(formatToJson(intersection));
updateById(metric);
```

---

## 🛠️ Build, Test, and Development Commands

### Backend (Spring Boot)

```bash
cd backend/gdgp-metric/gdgp-metric-provider

# Run development server
mvn spring-boot:run

# Compile check (fast)
mvn compile

# Package JAR
mvn clean package -DskipTests

# Run tests
mvn test

# Run specific test class
mvn test -Dtest=MetricMarketControllerTest

# Run specific test method
mvn test -Dtest=MetricMarketControllerTest#testListMetrics_NoFilters
```

### Frontend (Vue 3)

```bash
cd frontend/metric-app

# Install dependencies
npm install

# Run development server (port 5173)
npm run dev

# Production build
npm run build

# Preview production build
npm run preview
```

### Database

```bash
# Connect to MySQL
mysql -u root -p900110 ads

# Full initialization
mysql -u root -p900110 ads < backend/gdgp-metric/gdgp-metric-provider/src/main/resources/sql/schema/init-database.sql

# Verify schema
DESCRIBE dim_table_def;
DESCRIBE metric_base_info;
```

---

## 📁 Project Structure

```
prs-design/
├── README.md                    # ⭐ Project overview
├── CLAUDE.md                    # ⭐ Development guide (this file)
├── TODO.md                      # ⭐ Task list
├── DEPRECATED.md                # ⭐ Deprecated code tracking
│
├── backend/                     # Backend (Spring Boot 2.7.17, Java 1.8)
│   └── gdgp-metric/
│       ├── gdgp-metric-provider/ # ⭐ Main implementation
│       │   └── src/main/java/com/gdgp/metric/
│       │       ├── controller/    # REST endpoints (24 controllers)
│       │       ├── service/       # Business logic (30 services)
│       │       ├── service/impl/  # Service implementations
│       │       ├── mapper/        # MyBatis-Plus mappers
│       │       ├── entity/        # JPA entities (no BaseEntity!)
│       │       ├── util/          # Utilities (encryption, cache)
│       │       ├── config/        # Spring configuration
│       │       └── dto/           # Request/Response DTOs
│       └── gdgp-metric-api/       # API module (not activated)
│
├── frontend/                    # Frontend (Vue 3.3.4, Vite 4.4.9)
│   └── metric-app/
│       └── src/
│           ├── views/           # Page components (30+)
│           ├── api/             # API wrappers
│           ├── router/          # Routes configuration
│           ├── components/      # Reusable components
│           ├── constants/       # Constants (pagination, metric types, etc.)
│           └── composables/      # Vue composables (usePagination)
│
└── docs/                        # 📚 Organized documentation
    ├── README.md                # Documentation index
    ├── 设计文档/                # Design documents
    ├── 代码审查/                # Code review reports
    ├── 实施记录/                # Implementation records
    └── 归档/                    # Archived documents
```

---

## 🔒 Backend Architecture Pattern (Updated 2026-03-10)

**Standard Layered Architecture:** Entity → Mapper → Service → Controller

**Entity Pattern (v2.0.0重构):**
- ✅ All entities extend `BaseEntity` class
- ✅ BaseEntity contains: id, createdBy, createdTime, updatedBy, updatedTime, isDeleted
- ✅ Uses MyBatis-Plus `@TableLogic` for soft delete
- ✅ Uses `@FieldFill` for auto-fill
- ✅ No need to manually define audit fields in each entity

**Example Entity:**
```java
@TableName("metric_base_info")
public class MetricBaseInfo extends BaseEntity {  // ✅ 继承BaseEntity
    private String metricCode;
    private String metricName;
    // 业务字段...
    // createdTime, updatedTime等已由BaseEntity提供
}
```

**Service Pattern (v2.0.0重构):**
- ✅ ServiceImpl extends `BaseService<Mapper, Entity>` implements Service
- ✅ BaseService auto-fills: createdBy, updatedBy, createdTime, updatedTime
- ✅ Supports Entity ↔ DTO ↔ VO conversion
- ⚠️ **CRITICAL**: Never override inherited methods and call `this.method()` (infinite recursion)
- ⚠️ **CRITICAL**: Call `super.save()` and `super.updateById()` to enable auto-fill

**Service Inheritance Example:**
```java
// ✅ 正确的Service实现
@Service
public class MetricBaseInfoServiceImpl extends BaseService<MetricBaseInfoMapper, MetricBaseInfo>
        implements MetricBaseInfoService {

    // 不需要重写save()，BaseService会自动填充字段
    // 如果需要自定义逻辑，调用super.save()
    public boolean createWithValidation(MetricBaseInfo entity) {
        validate(entity);
        return super.save(entity);  // 自动填充createdBy/createdTime
    }
}
```

**Query Wrapper Pattern (v2.0.0重构):**
```java
// ✅ 推荐：使用QueryBuilder（自动处理null值）
import com.gdgp.metric.util.QueryBuilder;

LambdaQueryWrapper<Entity> wrapper = QueryBuilder.of()
    .like(Entity::getName, name)  // 自动判断null
    .eq(Entity::getType, type)    // 自动判断null
    .eq(Entity::getIsDeleted, 0)
    .orderByDesc(Entity::getCreatedTime)
    .build();  // 代码减少42%

// ❌ 不推荐：手动判断null值（代码重复）
LambdaQueryWrapper<Entity> wrapper = new LambdaQueryWrapper<>();
if (StringUtils.hasText(name)) {
    wrapper.like(Entity::getName, name);
}
if (type != null) {
    wrapper.eq(Entity::getType, type);
}
wrapper.eq(Entity::getIsDeleted, 0);
wrapper.orderByDesc(Entity::getCreatedTime);
```

**DTO Pattern:**
- Request DTOs: Validate and encapsulate API input parameters
- Response DTOs: Structure API responses with proper field naming
- Located in `dto/` package

**Event-Driven Pattern (v2.0.10新增):**
- Service之间使用Spring Events解耦
- 消除循环依赖（移除了4处@Lazy）
- 事件类：`MetricCreatedEvent`, `MetricUpdatedEvent`, `MetricDeletedEvent`
- 监听器：`MetricEventListener`

**Example Event-Driven:**
```java
// ✅ 发布事件（解耦）
@Service
public class MetricBaseInfoServiceImpl extends BaseService<...> {
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    public boolean save(MetricBaseInfo entity) {
        super.save(entity);
        // 发布事件，不直接依赖MetricScriptService
        eventPublisher.publishEvent(new MetricCreatedEvent(this, entity.getMetricCode()));
        return true;
    }
}

// ✅ 监听事件（解耦）
@Component
public class MetricEventListener {
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMetricCreated(MetricCreatedEvent event) {
        // 自动生成SQL脚本
        scriptService.generate(event.getMetricCode());
    }
}
```

---

## 🎨 Frontend Architecture Pattern

**Vue 3 Composition API + Element Plus**

**State Management:**
- Pinia stores for shared state
- Component-local `ref()` and `reactive()` for local state

**API Layer:**
- All API calls in `src/api/*.js` files
- Axios instance created in `src/utils/request.js`
- Unified request/response interceptors

**Routing:**
- Vue Router 4 in `src/router/index.js`
- Lazy-loaded components for code splitting

**Reusable Patterns:**
- `usePagination.js` composable for pagination logic
- `constants/pagination.js` for pagination settings
- `StatusTag.vue` and `ActionButtons.vue` for common UI elements
- `UniversalTableForm/index.vue` - Shared form for dimension/fact table definitions
  - Accepts `tableType` prop ('dimension' or 'fact')
  - Handles data source selection and table listing
  - Auto-fills table metadata from database schema
  - Used in both dimension and fact table management
- `DimensionRelation/index.vue` - Embedded dimension relationship manager
  - Self-contained component with CRUD operations
  - Supports table/visual view toggle
  - Validation for JOIN configuration
  - Used as embedded tab in dimension table management

**Tab-Based Interface Pattern:**
- Use `el-tabs` to consolidate related functionality in single page
- Each tab contains independent content with `v-show`
- Components are imported and embedded in tab panes
- Enables contextual access without separate routes
- Examples: Dimension table management (tables + relations in tabs)

**Component Communication Pattern:**
- Props down, events up (standard Vue pattern)
- `v-model` for two-way binding with form components
- `@save`, `@cancel` events for form actions
- Reactive refs for dialog visibility control

---

## 🔄 Metric Calculation Flow & SQL Generation

**End-to-End Flow:**

```
1. API Call: POST /v1/metric/calc/calculate?metricCode=X&etl_date=YYYY-MM-DD
   ↓
2. MetricCalcResultServiceImpl.calculate()
   - Fetches metric definition
   - Generates SQL via ScriptGenerationService
   ↓
3. ScriptGenerationService.generateMetricSql()
   - Routes to MetricBaseInfoServiceImpl (BASE metrics)
   - Or CompoundMetricSqlGenerator (COMPOUND metrics)
   ↓
4. MetricBaseInfoServiceImpl.generateMetricSql() [L0 BASE metrics]
   - Loads field mappings from cache
   - Detects date field dynamically (balance_date > biz_date > trans_date > ...)
   - Generates DELETE + INSERT SQL
   ↓
5. MetricCalcResultServiceImpl (execution)
   - Replaces ${etl_date} placeholders
   - Splits SQL by semicolons
   - Executes DELETE statement
   - Executes INSERT statement
   ↓
6. Result saved to metric_calc_result table
```

**Critical Implementation Details:**

### 1. SQL Statement Splitting
```java
// SQL is split by semicolons into multiple statements
String[] sqlStatements = sql.split(";");

// First N-1 statements: DELETE (use execute())
for (int i = 0; i < sqlStatements.length - 1; i++) {
    stmt.execute(sqlStatements[i].trim());
}

// Last statement: INSERT (use executeUpdate)
if (lastSql.startsWith("INSERT")) {
    stmt.executeUpdate(lastSql);  // ✅ CORRECT
}
```

### 2. Transaction Management
```java
// ❌ WRONG - @Transactional conflicts with manual JDBC
@Transactional
public boolean calculate(String metricCode, String etlDate) {
    conn.setAutoCommit(false);
    conn.commit();  // Spring may roll this back!
}

// ✅ CORRECT - Manual transaction without @Transactional
public boolean calculate(String metricCode, String etlDate) {
    conn.setAutoCommit(false);
    try {
        // Execute SQL
        conn.commit();
    } catch (Exception e) {
        conn.rollback();
        throw e;
    }
}
```

### 3. Required Fields in Generated SQL
```sql
-- ❌ WRONG - Missing is_deleted
INSERT INTO metric_calc_result (metric_code, metric_name, metric_value)
SELECT 'METRIC_1', 'Name', SUM(amount) FROM fact_table;

-- ✅ CORRECT - Include is_deleted=0
INSERT INTO metric_calc_result (metric_code, metric_name, metric_value, is_deleted)
SELECT 'METRIC_1', 'Name', SUM(amount), 0 FROM fact_table;
```

### 4. Date Field Detection Priority
The system automatically detects date fields:
1. `balance_date` (highest priority)
2. `biz_date`
3. `trans_date`
4. `data_date`
5. `etl_date`
6. `date` (lowest priority)

### 5. Field Mapping Cache Flow
```
1. FieldMappingCacheService.getFieldMappings(table_code)
   - Checks Caffeine (local) cache first
   - Falls back to Redis cache
   - Falls back to database query
   ↓
2. Returns Map<field_code, column_name>
   Example: {"balance_date" → "balance_date", "customer_id" → "customer_id"}
   ↓
3. Used in SQL generation:
   String columnName = fieldMappings.getOrDefault(fieldCode, fieldCode);
```

---

## 🔧 Configuration and Data Integrity Rules

### ⚠️ Core Principles

**1. Configuration-Driven, No Hardcoding**
- All field mappings through configuration tables
- SQL generation reads from field mapping cache
- Use configuration APIs to fix issues, never hardcode

**2. Data Integrity Dependencies**
```
Dimension Data → Fact Table Data → Metric Calculation Results
```

**3. Configuration Validation Checklist**
Before modifying or debugging:
- [ ] Dimension tables have data (dim_date, dim_customer, etc.)
- [ ] Field mappings correct (data_date → balance_date)
- [ ] Fact table structure complete
- [ ] Fact table has data

### 🔧 Forbidden Fix Approaches

**❌ Never:**
1. Create temporary fix APIs to hardcode table structures
2. Modify database skipping configuration tables
3. Hardcode field mappings in SQL generation
4. Bypass field mapping cache

**✅ Always:**
1. Use configuration APIs: `POST /v1/data-table/field`
2. Update configuration tables: `data_field_def`, `dim_field_def`
3. Clear cache: `fieldMappingCacheService.invalidateAll()`
4. Verify with: `POST /api/v1/temp/test-field-mapping`

### 📊 Data Initialization Order

**Complete initialization sequence:**
```
1. Create tables (schema)
   ↓
2. Define dimension fields (dim_field_def)
   ↓
3. Populate dimension data (insert records)
   ↓
4. Configure fact table field mappings (data_field_def)
   ↓
5. Populate fact table data
   ↓
6. Execute metric calculation
```

---

## 🐛 Common Issues and Solutions

### Backend Won't Start
```bash
# Check services
mysql -u root -p900110 -e "SELECT 1"
redis-cli ping

# Check port availability
lsof -i:21050

# Check compilation
cd backend && mvn compile
```

### API Returns 500
1. Check logs for `StackOverflowError` (infinite recursion in ServiceImpl)
2. Verify entity has ALL database fields: `createdTime`, `updatedTime`, `isDeleted`
3. Test query directly in MySQL
4. Check "Metric Calculation Flow" section for SQL generation issues

### API Returns Empty Results
1. Check Network tab for API response
2. Verify query params aren't null
3. Add null checks before `.like()` calls
4. Test with curl
5. Verify `is_deleted=0` in INSERT statements

### Frontend Can't Reach Backend
1. Confirm backend running: `curl http://localhost:21050/v1/dimension/table/list`
2. Check vite.config.js proxy settings
3. Verify API calls start with `/api`
4. Check browser console (F12)

### Changes Don't Take Effect
```bash
# Restart backend
Ctrl+C then mvn spring-boot:run

# Clear caches
redis-cli FLUSHDB  # Clear Redis
# Restart backend to rebuild Caffeine cache

# Clear browser cache or use incognito
```

---

## 🧭 Navigation & Menu Structure (Updated 2026-03-08)

### Main Menu Hierarchy

The system uses a consolidated menu structure to organize related functionality:

```
数据管理 (Data Management) [Collapsed Menu]
├── 数据源接入 (DataSource) - /datasource
├── 维度表接入 (Dimension Tables) - /dimension/table
└── 事实表接入 (Fact Tables) - /fact-table

指标定义 (Metric Definition) [Direct Link]
└── /metric (unified entry for base + compound metrics)

脚本管理 (Script Management) [Collapsed Menu]
├── 批量执行 - /script/batch-execution
├── 脚本列表 - /script
└── 执行日志 - /script/execution

指标查询 (Metric Query) [Collapsed Menu]
├── 指标超市 - /metric-market
└── 计算结果 - /calc-result

版本管理 (Version Management) [Collapsed Menu]
└── 版本历史 - /version
```

### Key Navigation Changes

**Removed Menu Items:**
- ❌ "数据源管理" top-level menu (merged into "数据管理")
- ❌ "维度管理" top-level menu (merged into "数据管理")
- ❌ "事实表管理" top-level menu (merged into "数据管理")
- ❌ "维度字段定义" (access only via "管理字段" button)
- ❌ "维度关联关系" (integrated into dimension table page with tabs)

**Access Patterns:**
- **Dimension Fields**: Use "管理字段" button in `/dimension/table` → NOT a separate menu item
- **Dimension List Query**: Use "维度列表查询" tab in `/dimension/table` → NOT a separate route
- **Fact Table Fields**: Use "字段列表" link in `/fact-table` → NOT a separate menu item

### Tab-Based Interfaces

The system uses tabs to consolidate related functionality:

**1. Dimension Table Management (`/dimension/table`)**
```
Tab 1: 维度表管理 (Dimension Table Management)
  - List dimension tables
  - Add/Edit/Delete tables
  - Preview table data
  - Manage fields (navigate to field list)

Tab 2: 维度列表查询 (Dimension List Query) ⭐ 新增功能
  - View all defined dimensions grouped by table
  - See attributes for each dimension
  - Statistics: total tables, dimensions, attributes
  - Field details: enum count, field type, comments
```

**Component Reusability Pattern:**
- `DimensionRelation/index.vue` - Embedded component for dimension relationships
- `UniversalTableForm/index.vue` - Shared form component for table definitions
- Both can be used in multiple contexts (standalone pages or embedded in tabs)

---

## 📖 Related Documentation

| Document | Purpose | Location |
|----------|---------|----------|
| **README.md** | Project overview and quick start | Root |
| **TODO.md** | Task list and priorities | Root |
| **DEPRECATED.md** | Deprecated code tracking | Root |
| **docs/README.md** | Documentation index | docs/ |

**Design Documents:**
- [完整系统设计](./docs/设计文档/完整系统设计.md) - 7-step workflow design
- [系统设计文档](./docs/设计文档/系统设计文档.md) - Technical architecture
- [统一API架构说明](./docs/设计文档/统一API架构说明.md) - API design patterns

**Code Review Reports:**
- [代码审查问题复核报告](./docs/代码审查/代码审查问题复核报告_2026-03-07.md)
- [前端专项审查报告](./docs/代码审查/前端专项审查报告_2026-03-07.md)

---

## 🎯 The 7-Step Workflow (Core Business Logic)

1. **数据源接入** → Configure database connections
2. **维度定义** → Define dimension tables, fields, and relationships
3. **事实表接入** → Connect fact tables with field mappings
4. **基础指标定义 (L0)** → Create base metrics (auto-generates SQL)
5. **复合指标定义 (L1+)** → Create compound metrics using formulas
6. **脚本管理** → Manage and execute SQL scripts
7. **指标超市** → Query, analyze, and export metric data

**Route Mapping:**
- `/datasource` - Step 1 (under "数据管理" menu)
- `/dimension/table` - Step 2 (under "数据管理" menu)
  - Tab 1: 维度表管理
  - Tab 2: 维度列表查询 (NEW - view all dimensions and attributes)
  - "管理字段" button → `/dimension/field` (no menu entry)
- `/fact-table` - Step 3 (under "数据管理" menu)
- `/metric` - Steps 4 & 5 (unified entry: base + compound)
- `/script` - Step 6 (with sub-items: batch execution, list, execution logs)
- `/metric-market` - Step 7 (under "指标查询" menu)
- `/calc-result` - View calculation results (under "指标查询" menu)
- `/version` - Version history management

---

<!-- gitnexus:start -->
# GitNexus MCP

This project is indexed by GitNexus as **prs-design** (3414 symbols, 7427 relationships, 181 execution flows).

## Always Start Here

1. **Read `gitnexus://repo/{name}/context`** — codebase overview + check index freshness
2. **Match your task to a skill below** and **read that skill file**
3. **Follow the skill's workflow and checklist**

> If step 1 warns the index is stale, run `npx gitnexus analyze` in the terminal first.

## Skills

| Task | Read this skill file |
|------|---------------------|
| Understand architecture / "How does X work?" | `.claude/skills/gitnexus/gitnexus-exploring/SKILL.md` |
| Blast radius / "What breaks if I change X?" | `.claude/skills/gitnexus/gitnexus-impact-analysis/SKILL.md` |
| Trace bugs / "Why is X failing?" | `.claude/skills/gitnexus/gitnexus-debugging/SKILL.md` |
| Rename / extract / split / refactor | `.claude/skills/gitnexus/gitnexus-refactoring/SKILL.md` |
| Tools, resources, schema reference | `.claude/skills/gitnexus/gitnexus-guide/SKILL.md` |
| Index, status, clean, wiki CLI commands | `.claude/skills/gitnexus/gitnexus-cli/SKILL.md` |

<!-- gitnexus:end -->

**Last Updated**: 2026-03-09
**Project Status**: 96% Complete (26/26 features - Dimension List Query completed)
**Tech Stack**: Spring Boot 2.7.17, Vue 3.3.4, MySQL 8.0+, Redis 6.0+

---

## 🔥 Recent Critical Updates (2026-03-09)

### Dimension Field Management Refactoring
- **Schema Change**: `is_dimension` INTEGER → `field_usage_type` VARCHAR(20)
- **Value Format**: Numeric (1/0/null) → Chinese ("维度"/"属性"/null)
- **Logic Enhancement**: Auto-clear `dimension_name` when field is not a dimension
- **Sorting**: Fields now sorted by `enum_count` DESC (most unique values first)

### Navigation Updates
- **Removed**: "维度关系维护" tab (functionality deprecated)
- **Added**: "维度列表查询" tab (view all dimensions and attributes by table)
- **API**: New endpoint `GET /v1/dimension/table/dimension-list`

### Breaking Changes for Future Development
- **Backend**: Always use `getFieldUsageType()` / `setFieldUsageType()`
- **Frontend**: Use Chinese string values for field type selection
- **Database**: `field_usage_type` is now VARCHAR with Chinese values
- **Logic**: Non-dimension fields MUST have `dimension_name = null`
