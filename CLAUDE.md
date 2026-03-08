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

### 3. Entity Timestamp Fields Required
**Symptom:** API 500 error, MyBatis-Plus mapping failure

**All entities must include timestamp fields (no BaseEntity class):**
```java
@TableName("table_name")
public class EntityName {
    // ... business fields ...
    private LocalDateTime createdTime;  // ✅ Required
    private LocalDateTime updatedTime;  // ✅ Required
    private Integer isDeleted;          // ✅ Required (logic delete)
}
```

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

**Pre-Commit Checklist:**
```bash
# Review what you changed
git diff --name-only

# If you see suspicious changes:
git diff path/to/suspicious/file

# Ask yourself:
# - Did I modify the RIGHT file?
# - Is this file actually USED?
# - Did I VERIFY it works?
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
| 基础指标 | `BASE` | L0层，直接从事实表聚合 | 22条 |
| 复合指标 | `COMPOUND` | L1+层，基于其他指标计算 | 10条 |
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

// ✅ Create a compound metric
const newMetric = await createMetricBase({
  metricCode: 'NET_PROFIT_MARGIN',
  metricName: '净利润率',
  metricType: 'COMPOUND',
  metricLevel: 1,
  formulaExpression: '(净利润 / 营业收入) * 100',
  components: JSON.stringify([
    { baseMetricCode: 'NET_PROFIT', componentAlias: '净利润' },
    { baseMetricCode: 'OPERATING_REVENUE', componentAlias: '营业收入' }
  ])
})
```

### Deprecated APIs (DO NOT USE)

The following routes have been **deprecated** and may return 404:

- ❌ `/v1/metric/compound/list` (use `/v1/metric/base/list` with `metricType: 'COMPOUND'`)
- ❌ `/v1/metric/base/list` (use POST, not GET)
- ❌ `metric-compound.js` (use `metric-base.js` instead)

---

## 🔗 指标维度继承机制（核心设计）

> **规范等级**: 🔴 CRITICAL - 核心设计原理
> **更新日期**: 2026-03-07
> **设计原则**: 维度自动继承，无需手动配置

### 📋 核心概念

**维度继承是系统的核心自动化机制**，确保指标在各个层级都能正确关联维度数据。

**关键原则：**
- ✅ **自动继承** - 维度通过交集计算自动继承，无需手动配置
- ✅ **向上追溯** - 从 L0 → L1 → L2 → L3+ 逐层自动计算
- ✅ **交集算法** - 公共维度 = Dimension1 ∩ Dimension2 ∩ ... ∩ DimensionN
- ❌ **禁止硬编码** - 不要在代码中硬编码维度关系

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
                          ↓
┌─────────────────────────────────────────────────────────────┐
│  L2 Compound Metric (二级复合指标)                          │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ L2_INTEREST_RATIO (L2利息比率)                       │   │
│  │ Child Metrics:                                       │   │
│  │   - NET_INTEREST_INCOME (L1): {customer_no, data_date}│   │
│  │   - TOTAL_LOAN_BAL (L0): {customer_no, data_date}    │   │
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
INSERT INTO data_field_def (table_code, field_code, column_name, ...)
VALUES ('fact01', 'data_date', 'balance_date', ...);

-- 2. 创建基础指标时选择使用的维度
INSERT INTO metric_dimension (metric_code, dim_field_code, priority, ...)
VALUES ('TOTAL_LOAN_BAL', 'customer_no', 1, ...);
INSERT INTO metric_dimension (metric_code, dim_field_code, priority, ...)
VALUES ('TOTAL_LOAN_BAL', 'data_date', 2, ...);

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

### 📊 SQL生成中的维度作用

**维度核心作用：生成 dimension spine（维度脊梁）**

```sql
-- L2 复合指标 SQL 示例
DELETE FROM metric_calc_result WHERE metric_code = 'L2_INTEREST_RATIO';

INSERT INTO metric_calc_result (
  metric_code, metric_name, data_date, etl_date,
  dimension_values, dimension_hash, metric_value
)
SELECT
  'L2_INTEREST_RATIO' as metric_code,
  'L2利息比率' as metric_name,
  CAST('${etl_date}' AS DATE) as data_date,
  CAST('${etl_date}' AS DATE) as etl_date,

  -- dimension_values JSON: 包含所有其他维度（除data_date外）
  JSON_OBJECT(
    'customer_no', DIM.customer_no    -- 从维度脊梁获取
  ) as dimension_values,

  MD5(JSON_OBJECT('customer_no', DIM.customer_no)) as dimension_hash,

  -- 公式计算
  (M1.metric_value / M2.metric_value) * 100 as metric_value

-- ============================================================
-- 维度脊梁 (Dimension Spine): 确保维度完整性
-- ============================================================
FROM (
  SELECT DISTINCT
    customer_no, data_date
  FROM dim_date
  CROSS JOIN dim_customer
  WHERE date_value = '${etl_date}'
) DIM

-- ============================================================
-- L1 子指标: NET_INTEREST_INCOME
-- ============================================================
LEFT JOIN (
  SELECT
    customer_no,
    data_date,
    SUM(metric_value) as metric_value
  FROM metric_calc_result
  WHERE metric_code = 'NET_INTEREST_INCOME'
    AND data_date = '${etl_date}'
  GROUP BY customer_no, data_date
) M1 ON M1.customer_no = DIM.customer_no
    AND M1.data_date = DIM.data_date

-- ============================================================
-- L0 子指标: TOTAL_LOAN_BAL
-- ============================================================
LEFT JOIN (
  SELECT
    customer_no,
    data_date,
    SUM(metric_value) as metric_value
  FROM metric_calc_result
  WHERE metric_code = 'TOTAL_LOAN_BAL'
    AND data_date = '${etl_date}'
  GROUP BY customer_no, data_date
) M2 ON M2.customer_no = DIM.customer_no
    AND M2.data_date = DIM.data_date;
```

**关键要点：**
1. **dimension spine** 从 `dimension_relation` 配置生成
2. 包含所有公共维度：`{customer_no, data_date}`
3. 确保维度完整性（即使某个子指标没有数据，维度组合也保留）
4. 子指标通过 `LEFT JOIN` 关联，使用相同维度键

### 🔧 常见API操作

#### 1. 查询指标的维度
```bash
# GET 方式
GET /v1/metric/base/{metricCode}
# 返回: { ..., "dimensions": "[{\"dim_field_code\":\"customer_no\",...}]" }

# POST 方式（批量）
POST /v1/metric/base/list
{
  "metricCode": "L2_INTEREST_RATIO"
}
```

#### 2. 计算维度交集（不保存）
```bash
# 仅计算，不保存到数据库
POST /v1/metric/dimension/get-common?compoundMetricCode=TEMP_METRIC
Content-Type: application/json

["NET_INTEREST_INCOME", "TOTAL_LOAN_BAL"]

# 返回
{
  "success": true,
  "count": 2,
  "dimensions": ["customer_no", "data_date"]
}
```

#### 3. 计算维度交集（保存）
```bash
# 计算并保存到 metric_base_info.dimensions
POST /v1/metric/dimension/calculate-common?compoundMetricCode=L2_INTEREST_RATIO
Content-Type: application/json

["NET_INTEREST_INCOME", "TOTAL_LOAN_BAL"]

# 返回
{
  "success": true,
  "message": "维度计算完成",
  "dimensions": ["customer_no", "data_date"]
}
```

#### 4. 生成SQL（验证维度配置）
```bash
# 生成SQL查看维度脊梁是否正确
GET /v1/metric/base/generate-sql/L2_INTEREST_RATIO

# 检查生成的SQL中：
# 1. FROM 子句的 dimension spine 包含哪些维度
# 2. LEFT JOIN 条件是否使用相同维度
# 3. dimension_values JSON 包含哪些维度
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
│
├── backend/                     # Backend (Spring Boot 2.7.17, Java 1.8)
│   └── gdgp-metric/
│       ├── gdgp-metric-provider/ # ⭐ Main implementation
│       │   └── src/main/java/com/gdgp/metric/
│       │       ├── controller/    # REST endpoints (20 controllers)
│       │       ├── service/       # Business logic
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
│           ├── views/           # Page components (20+)
│           ├── api/             # API wrappers
│           ├── router/          # Routes configuration
│           ├── components/      # Reusable components
│           ├── constants/       # Constants (pagination, metric types, etc.)
│           └── composables/      # Vue composables (usePagination)
│
└── docs/                        # 📚 Design documents
    └── 设计文档/
        ├── 完整系统设计.md      # 7-step workflow design
        └── 系统设计文档.md      # System design from code scan
```

---

## 🔒 Backend Architecture Pattern

**Standard Layered Architecture:** Entity → Mapper → Service → Controller

**Entity Pattern:**
- Each entity defines its own `createdTime`, `updatedTime`, `isDeleted` fields
- NO inheritance from BaseEntity class (causes issues)
- Use `@TableName` annotation for table mapping

**Service Pattern:**
- Service interface extends `IService<T>`
- ServiceImpl extends `ServiceImpl<Mapper, Entity>` implements Service
- ⚠️ **CRITICAL**: Never override inherited methods and call `this.method()` (infinite recursion)
- Only add custom methods in Service interface

**Query Wrapper Pattern:**
```java
// Always check null/empty before conditional filters
LambdaQueryWrapper<Entity> wrapper = new LambdaQueryWrapper<>();
if (StringUtils.hasText(name)) {
    wrapper.like(Entity::getName, name);
}
wrapper.eq(Entity::getIsDeleted, 0);
```

**DTO Pattern:**
- Request DTOs: Validate and encapsulate API input parameters
- Response DTOs: Structure API responses with proper field naming
- Located in `dto/` package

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
- `DimensionSelector.vue` - Universal dimension selection component
- `MetricSelector.vue` - Universal metric selection component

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
- **Dimension Relations**: Use "维度关系维护" tab in `/dimension/table` → NOT a separate route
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

Tab 2: 维度关系维护 (Dimension Relation Management)
  - View/edit dimension JOIN relationships
  - Configure JOIN conditions
  - Validate configuration
  - Table/Visual view toggle

Tab 3: 维度列表查询 (Dimension List Query) ⭐ 预留功能
  - Status: 功能开发中，敬请期待
  - Purpose: 未来扩展维度查询和统计分析功能
  - Current: 显示空状态提示，提供返回按钮
```

**Component Reusability Pattern:**
- `DimensionRelation/index.vue` - Embedded component for dimension relationships
- `UniversalTableForm/index.vue` - Shared form component for table definitions
- Both can be used in multiple contexts (standalone pages or embedded in tabs)

---

## 🔧 Recent Feature Enhancements (2026-03-08)

### 1. Dimension Table Preview

**Feature**: Preview dimension table data and metadata

**Backend Implementation**:
- Endpoint: `GET /v1/dimension/table/preview/{id}`
- Returns: Table definition, configured fields, record count, sample data (first 10 rows)
- Uses: JDBC direct queries for actual table data

**Frontend Usage**:
```javascript
import { previewDimTable } from '@/api/dimension.js'

// In table operations column
<el-button link type="primary" @click="handlePreview(row)">预览</el-button>

const handlePreview = async (row) => {
  const res = await previewDimTable(row.id)
  // Display: tableDef, fields, sampleData
}
```

**Preview Dialog Shows**:
- Table metadata (code, name, comment, source)
- Configured fields from `dim_field_def`
- Actual record count from database
- Sample data (first 10 rows with column names)

### 2. Data Source Name Display

**Feature**: Display data source names instead of IDs throughout the system

**Backend Pattern**:
```java
// Entity: Add transient field
@TableName("dim_table_def")
public class DimTableDef {
    private Long sourceId;        // Database field
    private transient String sourceName;  // Non-persistent

    // Getters/Setters
}

// Service: Auto-populate from related table
@Override
public IPage<DimTableDef> page(Page<DimTableDef> page, LambdaQueryWrapper<DimTableDef> wrapper) {
    IPage<DimTableDef> result = page(page, wrapper);
    result.getRecords().forEach(table -> {
        if (table.getSourceId() != null) {
            DataSourceConfig config = dataSourceConfigService.getById(table.getSourceId());
            if (config != null) {
                table.setSourceName(config.getSourceName());
            }
        }
    });
    return result;
}
```

**Frontend Display**:
```vue
<!-- Dimension table list -->
<el-table-column prop="sourceName" label="数据源" width="150" />

<!-- Fact table list -->
<el-table-column prop="sourceName" label="数据源" width="150" />

<!-- Preview dialog -->
<el-descriptions-item label="数据源">
  {{ previewData.sourceName || '-' }}
</el-descriptions-item>
```

### 3. Table Comment Filter

**Feature**: Search dimension tables by Chinese name (tableComment)

**Backend Query**:
```java
// In DimTableDefServiceImpl.queryPage()
if (StringUtils.hasText(dto.getTableComment())) {
    wrapper.like(DimTableDef::getTableComment, dto.getTableComment());
}
```

**Frontend Filter**:
```vue
<el-form-item label="表中文名">
  <el-input
    v-model="filterForm.tableComment"
    placeholder="请输入表中文名"
    clearable
    @keyup.enter="handleSearch"
  />
</el-form-item>
```

### 4. Dimension Relation Integration

**Feature**: Dimension relationship management as embedded tab component

**Component**: `DimensionRelation/index.vue`
- Props: None (self-contained)
- Features: Table/Visual view toggle, CRUD operations, validation
- API: Uses `/v1/dimension/relation/*` endpoints

**Usage Pattern**:
```vue
<template>
  <el-tabs v-model="activeTab">
    <el-tab-pane label="维度表管理" name="table">
      <!-- Dimension table content -->
    </el-tab-pane>
    <el-tab-pane label="维度关系维护" name="relation">
      <DimensionRelation />
    </el-tab-pane>
  </el-tabs>
</template>

<script setup>
import DimensionRelation from '@/components/DimensionRelation/index.vue'
const activeTab = ref('table')
</script>
```

**Validation Features**:
- Check for required time dimension (dim_date)
- Validate JOIN condition syntax
- Verify JOIN order sequence continuity
- Error reporting with specific line numbers

---

## 📖 Related Documentation

| Document | Purpose | Location |
|----------|---------|----------|
| **README.md** | Project overview | `./README.md` |
| **TODO.md** | Task list and priorities | `./TODO.md` |
| **完整系统设计** | 7-step workflow design | [docs/设计文档/完整系统设计.md](./docs/设计文档/完整系统设计.md) |
| **系统设计v3.0** | Design from code scan | [docs/设计文档/系统设计文档.md](./docs/设计文档/系统设计文档.md) |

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
  - Tab 2: 维度关系维护
  - "管理字段" button → `/dimension/field` (no menu entry)
- `/fact-table` - Step 3 (under "数据管理" menu)
- `/metric` - Steps 4 & 5 (unified entry: base + compound)
- `/script` - Step 6 (with sub-items: batch execution, list, execution logs)
- `/metric-market` - Step 7 (under "指标查询" menu)
- `/calc-result` - View calculation results (under "指标查询" menu)
- `/version` - Version history management

---

**Last Updated**: 2026-03-08
**Project Status**: 95% Complete (21/22 features)
**Tech Stack**: Spring Boot 2.7.17, Vue 3.3.4, MySQL 8.0+, Redis 6.0+
