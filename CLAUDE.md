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

These bugs have caused production issues:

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
# ✅ ALWAYS execute BEFORE modifying any Service:
# 1. Check Controller calls
grep -r "ServiceName" backend/*/controller/

# 2. Check @Autowired injections
grep -r "Autowired.*ServiceName" backend/

# 3. Check inheritance (extends/implements)
grep -A 5 "class ServiceNameImpl" backend/*/service/impl/

# 4. AFTER modification: Restart backend, call API, check logs
```

**Verification Commands:**
```bash
# Before commit - verify what you changed
git diff --name-only

# If you modified Form.vue but routing uses FormEnhanced.vue:
# YOUR CHANGE IS WRONG - REVERT AND FIX THE RIGHT FILE
```

**Rule:** ALWAYS verify actual usage before modification. NEVER assume based on filename.

---

### 5. 📏 Pre-Calculation Validation Checklist
**Symptom:** Metric calculation returns true but "影响行数: 0"

**MANDATORY checks BEFORE calculating metrics:**

**A. Dimension Data Validation:**
```bash
# 1. Check ALL required dimension tables have data
echo "Checking dimension data..."
curl -s "http://localhost:21050/v1/dimension/table/list" | python3 -m json.tool | grep -E "table_code|tableName"

# 2. For each dimension in metric, verify data exists
# Example: metric uses data_date dimension
mysql -u root -p900110 ads -e "SELECT COUNT(*) FROM dim_date WHERE date_value >= '2024-01-01';"

# Expected: COUNT(*) > 0
```

**B. Field Mapping Validation:**
```bash
# 1. Test field mapping for fact table
curl -X POST "http://localhost:21050/api/v1/temp/test-field-mapping" \
  -H "Content-Type: application/json" \
  -d '{"tableCode": "fact_daily_balance"}'

# 2. Verify required dimension fields exist
# Expected output should include:
# "data_date": "balance_date"  (or appropriate column name)
```

**C. Fact Table Data Validation:**
```bash
# 1. Check fact table has data for target date
mysql -u root -p900110 ads -e "SELECT COUNT(*) FROM fact_daily_balance WHERE balance_date >= '2024-01-01';"

# 2. Verify required columns exist
DESCRIBE fact_daily_balance;
# Should show: customer_id, product_id, org_id, balance, balance_date, data_date
```

**D. Configuration Completeness Check:**
```bash
# Complete validation script
echo "=== Metric Calculation Pre-Check ==="

echo "1. Dimension data:"
for dim in "dim_date" "dim_customer" "dim_product" "dim_organization"; do
  count=$(mysql -u root -p900110 ads -sN -e "SELECT COUNT(*) FROM $dim" 2>/dev/null)
  echo "  $dim: $count records"
  if [ "$count" -eq 0 ]; then
    echo "  ❌ ERROR: $dim is empty! Run: curl -X POST http://localhost:21050/api/v1/temp/init-dimension-data"
  fi
done

echo ""
echo "2. Field mappings:"
curl -s -X POST "http://localhost:21050/api/v1/temp/test-field-mapping" \
  -H "Content-Type: application/json" \
  -d '{"tableCode": "fact_daily_balance"}' | python3 -m json.tool | grep -E "data_date|balance_date"

echo ""
echo "3. Fact table data:"
count=$(mysql -u root -p900110 ads -sN -e "SELECT COUNT(*) FROM fact_daily_balance WHERE balance_date >= '2024-01-01'" 2>/dev/null)
echo "  fact_daily_balance records: $count"

if [ "$count" -eq 0 ]; then
  echo "  ❌ ERROR: No fact data! Run: curl -X POST http://localhost:21050/api/v1/temp/insert-test-data-simple"
fi

echo ""
echo "=== Pre-Check Complete ==="
```

**Rule:**
- NEVER calculate metrics without completing validation checklist
- "影响行数: 0" means SQL logic problem, NOT INSERT problem
- Use validation checklist BEFORE investigating code issues

---

### 6. 🗂️ metric_calc_result Table Structure Design (CRITICAL)

**Symptom:** Incorrectly adding individual dimension fields to metric_calc_result table

**Core Design Principle:**

```
metric_calc_result 表结构设计原则：

✅ data_date - 单独字段（因为极其常用）
✅ dimension_values - JSON格式字段（存储所有其他维度）
❌ 其他维度 - 禁止单独存储为独立字段
```

**Table Structure:**
```sql
CREATE TABLE metric_calc_result (
  id BIGINT PRIMARY KEY,
  metric_code VARCHAR(100),
  metric_name VARCHAR(200),

  -- 唯一单独存储的维度字段（因为极其常用）
  data_date DATE,

  -- 所有其他维度存储在JSON中
  dimension_values JSON,        -- 格式: {"customer_no": "C001", "product_id": "P001"}
  dimension_hash VARCHAR(32),   -- MD5 hash of dimension_values

  etl_date DATE,
  metric_value DECIMAL(20, 4),
  is_deleted INT DEFAULT 0,
  created_time DATETIME,
  updated_time DATETIME
);
```

**Correct SQL Generation Pattern:**
```sql
-- ✅ CORRECT - data_date单独存储，其他维度在JSON中
INSERT INTO metric_calc_result (
  metric_code, metric_name, data_date, etl_date,
  dimension_values, dimension_hash, metric_value, is_deleted
)
SELECT
  'METRIC_1' as metric_code,
  '日均余额' as metric_name,
  CAST('${etl_date}' AS DATE) as data_date,      -- ✅ 单独字段
  CAST('${etl_date}' AS DATE) as etl_date,
  JSON_OBJECT(
    'customer_no', DIM.customer_no,              -- ✅ JSON中存储
    'product_id', DIM.product_id,                -- ✅ JSON中存储
    'org_id', DIM.org_id                         -- ✅ JSON中存储
  ) as dimension_values,
  MD5(JSON_OBJECT(
    'customer_no', DIM.customer_no,
    'product_id', DIM.product_id,
    'org_id', DIM.org_id
  )) as dimension_hash,
  SUM(F.balance) as metric_value,
  0 as is_deleted
FROM ({dimension spine SQL}) DIM
LEFT JOIN fact_daily_balance F ON ...;
```

**❌ WRONG - Adding individual dimension fields:**
```sql
-- ❌ 禁止这样做！
ALTER TABLE metric_calc_result ADD COLUMN customer_no VARCHAR(50);
ALTER TABLE metric_calc_result ADD COLUMN product_id BIGINT;
ALTER TABLE metric_calc_result ADD COLUMN org_id BIGINT;

-- ❌ 禁止在INSERT中单独插入这些字段
INSERT INTO metric_calc_result (
  metric_code, customer_no, product_id, org_id, metric_value  -- ❌ WRONG!
)
```

**Why This Design?**

1. **data_date单独存储** - 95%以上的查询都按日期过滤，单独字段性能最优
2. **其他维度JSON存储** - 维度组合灵活多变，JSON格式支持任意维度组合
3. **禁止单独字段** - 避免表结构频繁变更，避免NULL值泛滥

**Examples:**

✅ **查询特定日期的指标值**（使用data_date字段）:
```sql
SELECT metric_code, metric_value
FROM metric_calc_result
WHERE data_date = '2024-01-01'
  AND is_deleted = 0;
```

✅ **查询特定维度的指标值**（使用JSON查询）:
```sql
SELECT metric_code, metric_value
FROM metric_calc_result
WHERE data_date = '2024-01-01'
  AND JSON_EXTRACT(dimension_values, '$.customer_no') = 'C001'
  AND is_deleted = 0;
```

✅ **查询多维度组合**（使用JSON查询）:
```sql
SELECT metric_code, metric_value
FROM metric_calc_result
WHERE data_date = '2024-01-01'
  AND JSON_EXTRACT(dimension_values, '$.customer_no') = 'C001'
  AND JSON_EXTRACT(dimension_values, '$.product_id') = 'P001'
  AND is_deleted = 0;
```

**Rule:**
- **ONLY data_date** can have a separate field in metric_calc_result
- **ALL other dimensions** MUST be stored in dimension_values JSON field
- **NEVER add** individual dimension fields (customer_no, product_id, org_id, etc.)
- **ALWAYS use** JSON_EXTRACT() for querying non-date dimensions
- **Design principle**: Flexibility over normalization for changing dimension combinations

---

### 7. 🔥 Configuration-Driven Design (CORE PRINCIPLE)
**Symptom:** Feature doesn't work, data not showing up, SQL errors

**System Philosophy:** This is a **configuration-driven SQL generation engine**. All metadata comes from configuration tables, NOT hardcoding.

**Configuration Tables Priority:**
```
1. dim_table_def (Dimension Table Definitions)
2. dim_field_def (Dimension Field Definitions)
3. data_field_def (Fact Table Field Mappings)
4. dimension_relation (Dimension JOIN Relationships)
5. metric_dimension (Metric-Dimension Bindings)
```

**❌ WRONG - Hardcoded fixes:**
```java
// Creating temporary fix APIs
@PostMapping("/fix-table-structure")
public Map<String, Object> fixTable() {
    jdbcTemplate.update("ALTER TABLE ...");  // ❌ Hardcoded
}

// Hardcoded field mappings in SQL
sql.append("F.data_date");  // ❌ Assumes column exists
```

**✅ CORRECT - Configuration-driven:**
```java
// Use existing configuration APIs
POST /v1/data-table/field  // Create field mapping
DELETE /v1/data-table/field/{id}  // Delete field mapping

// SQL generation reads from cache
String columnName = fieldMappings.get("data_date");  // Returns "balance_date"
sql.append("F.").append(columnName);  // ✅ Uses configured mapping
```

**Rule:**
- ALWAYS use existing configuration APIs to fix mapping issues
- NEVER hardcode table structures or column names in code
- ALL fixes must be done through configuration tables

### 8. 📊 Data Initialization Order (CRITICAL)
**Symptom:** "影响行数: 0", CROSS JOIN returns empty results

**Root Cause:** Incomplete dimension table data causes JOIN failures

**Correct Initialization Order:**
```
Step 1: Initialize dimension TABLES (create tables)
   ↓
Step 2: Initialize dimension FIELD DEFINITIONS (dim_field_def)
   ↓
Step 3: Initialize dimension DATA (insert actual records)
   ↓
Step 4: Configure fact table FIELD MAPPINGS (data_field_def)
   field_code → column_name mappings
   ↓
Step 5: Initialize fact table DATA (insert actual records)
   ↓
Step 6: Execute metric calculation
```

**❌ WRONG - Skipping steps:**
```bash
# Jumping to step 5 without steps 1-3
insertTestData();  # ❌ Will fail - dimension tables empty!
calculateMetric();  # ❌ Returns 0 rows!
```

**✅ CORRECT - Complete initialization:**
```bash
# 1. Check dimension tables have data
SELECT COUNT(*) FROM dim_date;
SELECT COUNT(*) FROM dim_customer;

# 2. If empty, initialize dimension data FIRST
curl -X POST "http://localhost:21050/api/v1/temp/init-dimension-data"

# 3. Then insert fact table data
curl -X POST "http://localhost:21050/api/v1/temp/insert-test-data-simple"

# 4. Finally calculate metrics
curl -X POST "http://localhost:21050/v1/metric/calc/calculate?..."
```

**Rule:**
- NEVER insert fact table data before dimension tables
- ALWAYS verify dimension tables have data first
- Use `init-dimension-data` API before inserting test data

### 9. 🔍 Debugging Problem-Solving Flow
**Symptom:** Metric calculation returns true but query shows 0 records

**❌ WRONG - Random guessing:**
```bash
# Trying random fixes without understanding
modify table structure();  # ❌ Shotgun approach
restart backend();          # ❌ Won't fix logic errors
```

**✅ CORRECT - Systematic debugging:**
```
Step 1: Verify SQL execution
  - Check backend logs for "影响行数" (affected rows)
  - If 0 rows → SQL returns empty, not INSERT problem

Step 2: Examine generated SQL
  - Look for CROSS JOIN dimension tables
  - Check JOIN conditions

Step 3: Verify dimension data
  - Query dimension tables: SELECT COUNT(*) FROM dim_date
  - Check if date values match: SELECT * FROM dim_date WHERE date_value = '2024-01-01'

Step 4: Verify field mappings
  - Call test-field-mapping API
  - Check if data_date → balance_date mapping exists

Step 5: Check fact table structure
  - DESCRIBE fact_daily_balance
  - Verify columns match field mappings

Step 6: Verify fact table data
  - SELECT COUNT(*) FROM fact_daily_balance WHERE balance_date = '2024-01-01'
  - Check if data_date column has values
```

**Rule:**
- Follow systematic debugging flow, never skip steps
- Check data at each layer (config → cache → database)
- Use existing diagnostic APIs before making code changes

### 10. 📋 Field Mapping Configuration Rules
**Symptom:** SQL uses wrong column names, JOIN conditions fail

**Configuration Requirements:**
```
Dimension Table (dim_date):
  - field_code: "data_date" (system internal identifier)
  - column_name: "date_value" (actual database column)

Fact Table (fact_daily_balance):
  - field_code: "data_date" (MUST match dimension field_code)
  - column_name: "balance_date" (actual database column)
  - Links to dimension: data_date → balance_date
```

**❌ WRONG - Mismatched field codes:**
```
Fact table config:
  - biz_date → balance_date  (❌ Doesn't match dimension)
  - balance_date → balance_date (❌ Redundant)
```

**✅ CORRECT - Proper mapping:**
```
Fact table config:
  - data_date → balance_date  (✅ Matches dim_date.data_date)

SQL Generation:
  fieldMappings.get("data_date")  // Returns "balance_date"
  F.{balance_date}  // ✅ Correct column name
```

**Rule:**
- Fact table field_code MUST match dimension field_code
- Use existing APIs: `POST /v1/data-table/field` to configure
- Delete incorrect mappings: `DELETE /v1/data-table/field/{id}`
- Verify mappings with: `POST /api/v1/temp/test-field-mapping`

---

## 🏗️ Core Architecture: Dimension-Driven SQL Generation Engine

**System Philosophy (CRITICAL):**

This is a **configuration-driven SQL generation engine**. The core principle is:

```
Frontend Configuration → Save to Config Tables → Backend Reads Config → Generates SQL
```

**Understanding the Engine:**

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

**See Also:**
- `TODO.md` - Complete task breakdown for Dimension Engine (P0-1 priority)
- `docs/设计文档/完整系统设计.md` - Full system design document

---

## 🔄 Metric Calculation Flow & SQL Generation

**End-to-End Flow (CRITICAL for debugging):**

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
   - Returns SQL string
   ↓
5. MetricCalcResultServiceImpl (execution)
   - Replaces ${etl_date} placeholders
   - Splits SQL by semicolons
   - Executes DELETE statement
   - Executes INSERT statement (via executeUpdate)
   - Commits transaction
   ↓
6. Result saved to metric_calc_result table
```

**Critical Implementation Details:**

### 1. SQL Statement Splitting & Execution
```java
// SQL is split by semicolons into multiple statements
String[] sqlStatements = sql.split(";");

// First N-1 statements: DELETE (use execute())
for (int i = 0; i < sqlStatements.length - 1; i++) {
    stmt.execute(sqlStatements[i].trim());
}

// Last statement: INSERT (use executeUpdate for INSERT, executeQuery for SELECT)
if (lastSql.startsWith("INSERT")) {
    stmt.executeUpdate(lastSql);  // ✅ CORRECT
    // stmt.executeQuery(lastSql);  // ❌ WRONG - throws exception
}
```

### 2. Transaction Management (CRITICAL)
```java
// ❌ WRONG - Conflicts with manual JDBC transaction control
@Transactional
public boolean calculate(String metricCode, String etlDate) {
    conn.setAutoCommit(false);
    conn.commit();  // Spring may roll this back!
}

// ✅ CORRECT - Manual transaction control without @Transactional
public boolean calculate(String metricCode, String etlDate) {
    conn.setAutoCommit(false);
    try {
        // Execute SQL
        conn.commit();  // This will persist
    } catch (Exception e) {
        conn.rollback();
        throw e;
    }
}
```

**Rule:** When using raw JDBC with manual commit/rollback, **NEVER** add `@Transactional` annotation.

### 3. Required Fields in Generated SQL
```sql
-- ❌ WRONG - Missing is_deleted, record will be filtered out by WHERE is_deleted=0
INSERT INTO metric_calc_result (metric_code, metric_name, metric_value)
SELECT 'METRIC_1', 'Name', SUM(amount) FROM fact_table;

-- ✅ CORRECT - Include is_deleted=0
INSERT INTO metric_calc_result (metric_code, metric_name, metric_value, is_deleted)
SELECT 'METRIC_1', 'Name', SUM(amount), 0 FROM fact_table;
```

### 4. Date Field Detection Priority
The system automatically detects date fields with this priority:
1. `balance_date` (highest priority - commonly used in fact tables)
2. `biz_date`
3. `trans_date`
4. `data_date`
5. `etl_date`
6. `date` (lowest priority)

**Rule:** Ensure at least one of these fields exists in `data_field_def` table for the fact table.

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

**Cache Invalidation:**
- Automatic: When field definitions are updated/deleted
- Manual: `redis-cli FLUSHDB` + restart backend

### 6. Common Pitfalls & Solutions

**Pitfall 1: SQL String cannot be empty**
- **Cause:** SQL generation threw exception but was swallowed
- **Solution:** Add try-catch with detailed logging in `generateMetricSql()`

**Pitfall 2: Records not appearing in queries**
- **Cause:** INSERT missing `is_deleted` field (defaults to NULL, filtered by WHERE is_deleted=0)
- **Solution:** Always include `is_deleted` in INSERT column list and SELECT value

**Pitfall 3: Transaction rolled back despite commit()**
- **Cause:** Method has `@Transactional` annotation conflicting with manual JDBC
- **Solution:** Remove `@Transactional` when using raw JDBC with manual commit

**Pitfall 4: Wrong parameter name**
- **Cause:** API uses `etl_date` (underscore) not `etlDate` (camelCase)
- **Solution:** Check Controller's `@RequestParam` annotation for exact parameter name

---

## 📁 Project Structure

### 完整目录结构

```
prs-design/
├── README.md                    # ⭐ 项目说明
├── CLAUDE.md                    # ⭐ 开发指南（本文档）
├── TODO.md                      # ⭐ 任务清单
│
├── backend/                     # 后端代码（Spring Boot）
├── frontend/                    # 前端代码（Vue 3）
└── docs/                        # 📚 设计文档
    └── 设计文档/
        ├── 完整系统设计.md      # 7步完整流程设计
        └── 系统设计文档.md      # 基于代码扫描的设计
```

### Backend (Spring Boot 2.7.17, Java 1.8)

```
backend/gdgp-metric/gdgp-metric-provider/src/main/java/com/gdgp/metric/
├── MetricApplication.java      # Main entry point
├── controller/                  # REST endpoints (17 controllers)
├── service/impl/                # Business logic (⚠️ avoid infinite recursion)
├── mapper/                      # MyBatis-Plus interfaces
├── entity/                      # Database entities (NO BaseEntity class)
├── util/                        # AesEncryptUtil, FieldMappingCacheService
└── config/                      # Neo4j, Redis configs
```

### Frontend (Vue 3.3.4, Vite 4.4.9)

```
frontend/metric-app/src/
├── views/          # Page components (9 main modules)
├── api/            # API wrappers
├── router/         # Route config
└── stores/         # Pinia state management
```

### Database Scripts

Database schema files are located in:
```
docs/数据库脚本/
└── 建表语句.sql        # 完整建表语句（所有表）
```

**Database schema files are also in backend resources:**
```
backend/gdgp-metric/gdgp-metric-provider/src/main/resources/
└── (future schema files can be added here)
```

### Key Configuration

- **Backend**: `backend/.../application.yml` (port 21050, MySQL, Redis, Neo4j)
- **Frontend**: `frontend/metric-app/vite.config.js` (port 5173, API proxy)

### 📖 重要文档位置

| 文档类型 | 位置 | 说明 |
|---------|------|------|
| 项目说明 | `README.md` | 项目概述 |
| 开发指南 | `CLAUDE.md` | 开发规范（本文档） |
| 任务清单 | `TODO.md` | 待办事项 |
| 系统设计 | `docs/设计文档/完整系统设计.md` | 7步完整流程设计 |
| 系统设计v3 | `docs/设计文档/系统设计文档.md` | 基于代码扫描的设计 |

---

## 🎯 The 7-Step Workflow

The system implements a complete metric definition pipeline:

1. **数据源接入** → Configure database connections
2. **维度定义** → Define dimension tables, fields, and relationships
3. **事实表接入** → Connect fact tables with field mappings
4. **基础指标定义 (L0)** → Create base metrics (auto-generates SQL)
5. **复合指标定义 (L1+)** → Create compound metrics using formulas
6. **脚本管理** → Manage and execute SQL scripts
7. **指标超市** → Query, analyze, and export metric data

**Routes:**
- `/datasource` - Step 1
- `/dimension/*` - Step 2 (tables/fields/relations)
- `/fact-table` - Step 3
- `/metric` - Steps 4 & 5 (统一入口: 基础指标 + 复合指标)
- `/script` - Step 6
- `/metric-market` - Step 7
- `/system/architecture` - Architecture visualization (@antv/g6)

---

## 🔑 Unified API Architecture (CRITICAL)

### ⚠️ Important: Unified Metric API

**This system uses a unified API architecture for all metric types.**

**Key Concept:** Instead of separate endpoints for different metric types, use a single endpoint with type filtering.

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

### Backend Implementation

**Controller:** `MetricBaseInfoController.java`

```java
@PostMapping("/list")
public IPage<MetricBaseInfo> list(@RequestBody MetricBaseInfo query) {
    // Supports filtering by metricType
    if (StringUtils.hasText(query.getMetricType())) {
        wrapper.eq(MetricBaseInfo::getMetricType, query.getMetricType());
    }
    // Returns all metrics if no metricType specified
    return metricBaseInfoService.page(page, wrapper);
}
```

### Deprecated APIs (DO NOT USE)

The following routes have been **deprecated** and may return 404:

- ❌ `/v1/metric/compound/list` (use `/v1/metric/base/list` with `metricType: 'COMPOUND'`)
- ❌ `/v1/metric/base/list` (use POST, not GET)
- ❌ `metric-compound.js` (use `metric-base.js` instead)

### Migration Guide

If you see code using deprecated APIs:

**Old Code (Deprecated):**
```javascript
import { listMetricCompound } from '@/api/metric-compound'
const data = await listMetricCompound({ current: 1, size: 10 })
```

**New Code (Correct):**
```javascript
import { listMetricBase } from '@/api/metric-base'
const data = await listMetricBase({
  metricType: 'COMPOUND',  // Filter by type
  current: 1,
  size: 10
})
```

### Compound Metrics Features

**✅ Fully Implemented:**
- Query compound metrics by type
- Create compound metrics with formula expressions
- Edit compound metrics (upsert mode)
- Delete compound metrics
- Generate SQL for compound metrics
- Auto-calculate common dimensions across sub-metrics
- Support for time shift (同比/环比)
- Support for currency conversion

**✅ SQL Generation for Compound Metrics:**

The system automatically generates optimized SQL:

```sql
-- DELETE + INSERT pattern
DELETE FROM metric_calc_result
WHERE metric_code = 'NET_PROFIT_MARGIN';

INSERT INTO metric_calc_result (...)
SELECT
  (M1.metric_value / M2.metric_value) * 100 as metric_value
FROM (dimension spine) DIM
LEFT JOIN (subquery for NET_PROFIT) M1 ON ...
LEFT JOIN (subquery for OPERATING_REVENUE) M2 ON ...
```

### Testing Checklist

When testing metric functionality:

- [ ] Verify you're using the correct unified API
- [ ] Check `metricType` parameter in request
- [ ] Use POST method for list queries
- [ ] Verify response includes `metricType` field
- [ ] Check database: `SELECT * FROM metric_base_info WHERE metric_type = 'COMPOUND'`

### Common Pitfalls

1. **Using old deprecated routes**
   - Symptom: 404 Not Found
   - Fix: Use `/v1/metric/base/list` with `metricType` parameter

2. **Using GET instead of POST**
   - Symptom: 405 Method Not Allowed
   - Fix: Use POST for list queries

3. **Missing metricType filter**
   - Symptom: Returns all metrics instead of specific type
   - Fix: Add `metricType: 'COMPOUND'` to request body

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

**前端表单触发：**
```javascript
// FormEnhanced.vue - 子指标变更时自动计算
const calculateCommonDimensions = async () => {
  if (formData.components.length === 0) {
    commonDimensions.value = []
    return
  }

  try {
    const componentCodes = formData.components.map(c => c.baseMetricCode)
    const response = await getCommonDimensions(
      formData.metricCode || 'TEMP_COMPOUND',
      componentCodes
    )
    commonDimensions.value = response || []
  } catch (error) {
    console.error('计算公共维度失败:', error)
  }
}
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

  -- dimension_values JSON: 包含所有维度（除data_date外）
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

### ⚠️ 常见误解与纠正

#### 误解1: "需要手动配置复合指标的维度"
**❌ 错误理解：** 创建L1/L2复合指标时，需要手动在 `metric_dimension` 表中配置维度。

**✅ 正确理解：**
- **L0基础指标**：创建时选择维度（从事实表字段中选择）
- **L1+复合指标**：维度通过子指标维度交集**自动计算**，无需手动配置

**正确流程：**
```bash
# 1. 创建复合指标（无需配置维度）
POST /v1/metric/base
{
  "metricCode": "L2_INTEREST_RATIO",
  "metricType": "COMPOUND",
  "components": "[...]"  // 仅需指定子指标
}

# 2. 调用维度计算API（自动保存）
POST /v1/metric/dimension/calculate-common?compoundMetricCode=L2_INTEREST_RATIO
["NET_INTEREST_INCOME", "TOTAL_LOAN_BAL"]

# 3. 验证维度已自动保存
GET /v1/metric/base/L2_INTEREST_RATIO
# 返回: { "dimensions": "[{\"dim_field_code\":\"customer_no\",...}]" }
```

#### 误解2: "维度继承需要在代码中硬编码"
**❌ 错误做法：**
```java
// 硬编码维度关系（错误！）
if (metricType.equals("COMPOUND")) {
    dimensions = Arrays.asList("customer_no", "data_date");
}
```

**✅ 正确做法：**
```java
// 从数据库读取并计算交集（正确！）
Set<String> intersection = calculateDimensionIntersection(childMetrics);
metric.setDimensions(formatToJson(intersection));
```

#### 误解3: "所有指标都必须包含相同维度"
**❌ 错误理解：** 所有指标的维度必须完全一致。

**✅ 正确理解：**
- **L0指标**：可以使用事实表的任意维度子集
  - 例：`TOTAL_LOAN_BAL` 使用 `{customer_no, data_date}`
  - 例：`PROFIT_BY_PRODUCT` 使用 `{product_id, data_date}`
- **复合指标**：自动计算子指标的**交集**
  - 如果 `INTEREST_INCOME` 维度是 `{customer_no, data_date}`
  - 如果 `TOTAL_LOAN_BAL` 维度是 `{customer_no, data_date, product_id}`
  - 则复合指标的交集是：`{customer_no, data_date}`

### ✅ 验证清单

**创建复合指标后的验证步骤：**

```bash
# Step 1: 验证指标已创建
curl http://localhost:21050/v1/metric/base/L2_INTEREST_RATIO | python3 -m json.tool

# Step 2: 验证维度已计算（dimensions 不为 null）
curl http://localhost:21050/v1/metric/base/L2_INTEREST_RATIO | \
  python3 -c "import sys, json; data=json.load(sys.stdin); print('Dimensions:', data['dimensions'])"

# Step 3: 验证维度是子指标的交集
# 3.1 查询子指标维度
curl -s http://localhost:21050/v1/metric/base/NET_INTEREST_INCOME | \
  python3 -c "import sys, json; print(json.load(sys.stdin)['dimensions'])"

curl -s http://localhost:21050/v1/metric/base/TOTAL_LOAN_BAL | \
  python3 -c "import sys, json; print(json.load(sys.stdin)['dimensions'])"

# 3.2 验证交集
# 如果子指标1是 {customer_no, data_date}
# 如果子指标2是 {customer_no, data_date}
# 则复合指标应该是 {customer_no, data_date}

# Step 4: 验证SQL生成的维度脊梁
curl http://localhost:21050/v1/metric/base/generate-sql/L2_INTEREST_RATIO | \
  grep -A 10 "FROM ("

# 应该看到：
# FROM (
#   SELECT DISTINCT
#     customer_no, data_date    -- ✅ 确认维度正确
#   FROM dim_date
#   CROSS JOIN dim_customer
#   WHERE date_value = '${etl_date}'
# ) DIM
```

### 📚 相关代码文件

**后端：**
- `MetricBaseInfoController.java` - 统一API入口
- `MetricDimensionService.java` - 维度计算服务
- `DimensionSpineService.java` - 维度脊梁生成
- `CompoundMetricSqlGenerator.java` - 复合指标SQL生成

**前端：**
- `FormEnhanced.vue` - 复合指标表单（自动计算维度）
- `DimensionSelector.vue` - 维度选择器

**API：**
- `POST /v1/metric/dimension/calculate-common` - 计算并保存维度
- `POST /v1/metric/dimension/get-common` - 仅计算维度
- `GET /v1/metric/base/generate-sql/{code}` - 生成SQL验证

### 🎓 设计哲学

**维度继承的核心价值：**

1. **自动化** - 无需手动配置，系统自动计算交集
2. **一致性** - 确保指标维度与数据源维度一致
3. **可追溯** - 从事实表 → L0 → L1 → L2 完整追溯
4. **灵活性** - 支持任意层级组合，自动适应
5. **数据完整性** - 通过 dimension spine 确保维度组合完整

**记忆口诀：**
```
L0 继承事实表
L1 交集子指标
L2 同理再交集
层级无限自动算
```

---

## 🏗️ Architecture

**Backend Pattern:** Entity → Mapper → Service → Controller
- **Entity**: Database table mapping (each defines own `createdTime`, `updatedTime`, `isDeleted`)
- **Mapper**: MyBatis-Plus interface (extends `BaseMapper<T>`)
- **Service**: Business interface (extends `IService<T>`)
- **ServiceImpl**: Implementation (extends `ServiceImpl<Mapper, Entity>`) - ⚠️ never override and call `this.method()`
- **DTO**: Data Transfer Objects in `dto/` package for request/response
  - Request DTOs: Validate and encapsulate API input parameters
  - Response DTOs: Structure API responses with proper field naming
  - Examples: `MetricQueryRequest`, `MetricQueryResponse`

**Frontend Pattern:** Vue 3 + Element Plus + Pinia
- All API calls go through `/api/*` proxy to backend (vite.config.js)
- Use Pinia stores for shared state
- Element Plus components for UI

**Request Flow:**
```
Frontend (Vue 3, :5173) → Vite Proxy /api/* → Backend (:21050) → Service → Mapper → MySQL/Redis
```

---

## 💾 Database Configuration

**Two Database Connection Types:**

1. **System Database (`ads`)** - Always localhost:3306/ads
   - Stores all metadata: dimensions, metrics, scripts, user configurations
   - Tables defined in `sql/schema/init-database.sql`

2. **User Databases** - Dynamic connections
   - Configured in Step 1 (Data Source Management)
   - Can be any MySQL/PostgreSQL database
   - Used for executing generated SQL queries
   - Passwords encrypted with AES-256-CBC (see `AesEncryptUtil.java`)

**Connections:**
```bash
# MySQL (primary database)
Host: localhost:3306
Database: ads
Username: root
Password: 900110

# Redis (field mapping cache)
Host: localhost:6379
Database: 0

# Neo4j (architecture scanner, optional)
URI: bolt://localhost:7687
Username: neo4j
Password: 19900110
```

**Key Utility Classes:**
- `AesEncryptUtil.java` - AES-256-CBC encryption for DB passwords
- `FieldMappingCacheService.java` - Two-level cache (Caffeine + Redis) for field_code → column_name mappings

---

## 🔒 Configuration and Data Integrity Rules

> **规范等级**: 🔴 CRITICAL - 必须遵守
> **生效日期**: 2026-03-07
> **经验来源**: L0层指标批量执行测试

### ⚠️ 核心原则

**1. 配置驱动，禁止硬编码**
- 所有字段映射通过配置表管理
- 禁止在代码中硬编码表名、列名、字段值
- SQL生成必须从字段映射缓存读取

**2. 数据完整性依赖**
```
维度表数据 → 事实表数据 → 指标计算结果
```
- 维度表为空 → CROSS JOIN失败 → 影响行数为0
- 必须先初始化维度数据，再插入事实表数据

**3. 配置验证清单**
在修改或调试前，必须验证：
- [ ] 维度表是否有数据（dim_date, dim_customer等）
- [ ] 字段映射是否正确（data_date → balance_date）
- [ ] 事实表结构是否完整（包含所有映射字段）
- [ ] 事实表是否有数据（balance_date >= 某日期）

### 🔧 禁止的修复方式

**❌ 绝对禁止：**
1. 创建临时修复API来硬编码表结构
2. 直接修改数据库跳过配置表
3. 在SQL生成代码中硬编码字段名
4. 绕过字段映射缓存直接使用列名

**✅ 正确的修复方式：**
1. 使用已有配置API：`POST /v1/data-table/field`
2. 更新配置表：`data_field_def`, `dim_field_def`
3. 清除缓存：`fieldMappingCacheService.invalidateAll()`
4. 验证配置：`POST /api/v1/temp/test-field-mapping`

### 📊 数据初始化标准流程

**完整初始化顺序：**
```bash
# Phase 1: 表结构
CREATE TABLE dim_date (...);
CREATE TABLE fact_daily_balance (...);

# Phase 2: 字段定义
INSERT INTO dim_field_def (field_code, column_name, ...) VALUES ('data_date', 'date_value', ...);
INSERT INTO data_field_def (field_code, column_name, ...) VALUES ('data_date', 'balance_date', ...);

# Phase 3: 维度数据（⚠️ 关键步骤）
INSERT INTO dim_date (date_id, date_value, ...) VALUES (1, '2024-01-01', ...);

# Phase 4: 事实表数据
INSERT INTO fact_daily_balance (customer_id, balance_date, data_date, ...) VALUES (1, '2024-01-01', '2024-01-01', ...);

# Phase 5: 指标计算
# Now calculation will work!
```

**验证命令：**
```bash
# 1. Check dimension data
curl -X POST "http://localhost:21050/api/v1/temp/test-field-mapping" \
  -H "Content-Type: application/json" -d '{"tableCode": "fact_daily_balance"}'

# 2. Verify data exists
SELECT COUNT(*) FROM dim_date WHERE date_value = '2024-01-01';
SELECT COUNT(*) FROM fact_daily_balance WHERE balance_date = '2024-01-01';
```

### 🐛 常见问题排查

**问题1: 影响行数为0**
```
诊断步骤：
1. 检查维度表数据 → 必须有数据！
2. 检查字段映射 → data_date → balance_date
3. 检查事实表数据 → balance_date = '2024-01-01'
4. 检查SQL日志 → 确认JOIN条件

常见原因：
- ❌ dim_date表为空（CROSS JOIN返回空）
- ❌ 字段映射配置错误
- ❌ 事实表日期数据不匹配
```

**问题2: Unknown column 'F.data_date'**
```
诊断步骤：
1. 检查事实表结构 → DESCRIBE fact_daily_balance
2. 检查字段映射 → 是否有data_date → balance_date
3. 检查缓存 → fieldMappingCacheService.invalidateAll()

解决方案：
- 添加data_date列到事实表（如果缺失）
- 或配置data_date → balance_date映射
- 清除缓存
```

**问题3: 查询返回空结果但数据已插入**
```
诊断步骤：
1. 验证数据确实插入 → 检查"影响行数"
2. 检查查询SQL → 字段名是否匹配
3. 检查查询条件 → 日期范围是否正确

解决方案：
- 确认查询使用data_date字段（不是balance_date）
- 确认日期范围匹配etl_date
- 检查is_deleted=0条件
```

---

## 🔒 Database Schema Change Management (CRITICAL)

> **规范等级**: 🔴 CRITICAL - 必须遵守
> **生效日期**: 2026-03-07

### ⚠️ 强制约束

**任何时候修改数据库表结构，必须同步更新 `docs/数据库脚本/建表语句.sql`**

### 变更流程

**步骤 1: 修改数据库表结构**
```sql
-- 示例：添加新字段
ALTER TABLE metric_base_info ADD COLUMN new_field VARCHAR(100);
```

**步骤 2: 更新建表语句文件**
```bash
# 编辑建表语句文件
vi docs/数据库脚本/建表语句.sql

# 在对应的表定义中添加新字段
# 更新版本号和更新日期
# 在更新日志中记录变更内容
```

**步骤 3: 提交变更**
```bash
git add docs/数据库脚本/建表语句.sql
git commit -m "feat: 添加metric_base_info.new_field字段

- 新字段用于XXX功能
- 更新建表语句版本至v1.1
- 更新日期: 2026-03-07"
```

### 建表语句文件规范

**文件头部必须包含**：
```sql
-- ============================================================
-- PRS 指标定义系统 - 数据库建表语句
-- 版本: v1.0
-- 更新日期: 2026-03-07
-- 说明: 本文件包含系统所有核心表的建表语句
--
-- ⚠️ 重要约束：
-- 1. 任何时候修改数据库表结构，必须同步更新此文件
-- 2. 更新时请在顶部更新版本号和更新日期
-- 3. 在更新说明中记录变更内容
-- ============================================================
```

**文件尾部必须包含更新日志**：
```sql
-- ============================================================
-- 更新日志
-- ============================================================
/*
版本   | 日期       | 更新人 | 更新内容
--------|------------|--------|--------------------------------------------------
v1.0   | 2026-03-07 | -      | 初始版本，创建所有核心表
*/
```

### 版本管理规则

- **版本号格式**: v{major}.{minor} (例如: v1.0, v1.1, v2.0)
  - major: 重大结构变更
  - minor: 小改动（添加字段、索引等）
- **每次变更必须**：
  1. 递增版本号
  2. 更新日期
  3. 在更新日志中记录变更内容
  4. 与数据库表结构保持100%一致

### 验证检查

**提交前检查清单**：
```bash
# 1. 确认建表语句文件已更新
git diff docs/数据库脚本/建表语句.sql

# 2. 验证建表语句语法
mysql -u root -p900110 -D ads < docs/数据库脚本/建表语句.sql

# 3. 对比当前数据库表结构
# 使用工具对比现有表结构与建表语句是否一致
```

### 常见变更场景

**场景 1: 添加新字段**
```sql
-- 1. 执行 ALTER 语句
ALTER TABLE metric_base_info ADD COLUMN new_field VARCHAR(100);

-- 2. 更新建表语句
-- 在 metric_base_info 表定义中添加：
-- new_field VARCHAR(100) COMMENT '新字段说明',

-- 3. 更新版本号至 v1.1，记录变更日志
```

**场景 2: 添加新表**
```sql
-- 1. 创建新表
CREATE TABLE new_table (...);

-- 2. 在建表语句文件中添加完整的表定义
-- 按照现有格式添加到文件中

-- 3. 更新版本号至 v1.1，记录变更日志
```

**场景 3: 修改字段类型**
```sql
-- 1. 修改字段
ALTER TABLE metric_base_info MODIFY COLUMN field_name NEW_TYPE;

-- 2. 更新建表语句中的字段类型

-- 3. 更新版本号至 v1.1，记录变更日志
```

### 违规后果

❌ **未同步更新建表语句的后果**：
- 新环境部署时表结构不一致
- 数据迁移失败
- 团队协作混乱
- 版本管理失控

✅ **遵守规范的好处**：
- 表结构版本可追溯
- 环境部署一致可靠
- 团队协作清晰
- 文档与代码同步

---

## 📖 API Documentation & Testing

**Swagger/Knife4j API Documentation:**
- Access at: http://localhost:21050/doc.html
- Provides interactive API documentation for all REST endpoints
- Supports online testing of API endpoints
- Auto-generated from controller annotations

**Backend Unit Tests:**
- Located in: `backend/gdgp-metric/gdgp-metric-provider/src/test/java/`
- Test examples:
  - `MetricMarketControllerTest.java` - Controller integration tests
  - `MetricDimensionControllerTest.java` - Dimension API tests
  - `MetricBaseInfoServiceTest.java` - Service layer tests

**Test Command Pattern:**
```bash
# Run all tests
cd backend/gdgp-metric/gdgp-metric-provider
mvn test

# Run specific test class
mvn test -Dtest=MetricMarketControllerTest

# Run specific test method
mvn test -Dtest=MetricMarketControllerTest#testListMetrics_NoFilters
```

---

## 🔧 Development Commands

**Backend:**
```bash
cd backend/gdgp-metric/gdgp-metric-provider

# Run backend (port 21050)
mvn spring-boot:run

# Compile check (fast)
mvn compile

# Package JAR
mvn clean package -DskipTests

# Run tests
mvn test
mvn test -Dtest=ClassName
mvn test -Dtest=ClassName#methodName

# Run specific test class
mvn test -Dtest=MetricMarketControllerTest
```

**Frontend:**
```bash
cd frontend/metric-app

# Install dependencies
npm install

# Run dev server (port 5173, proxies /api to :21050)
npm run dev

# Production build
npm run build
```

**Database:**
```bash
# Initialize from scratch
mysql -u root -p900110 ads < backend/gdgp-metric/gdgp-metric-provider/src/main/resources/sql/schema/init-database.sql
```

**Testing:**
```bash
# Run backend unit tests
cd backend/gdgp-metric/gdgp-metric-provider
mvn test

# Run specific controller tests
mvn test -Dtest=MetricMarketControllerTest
mvn test -Dtest=MetricDimensionControllerTest
mvn test -Dtest=MetricBaseInfoServiceTest
```

---

## 💻 Development Conventions

### 📚 Documentation Storage Rules

#### 🎯 Core Principles

**Root Directory** - Only 3 files:
1. `README.md` - Project overview
2. `CLAUDE.md` - Development guide (this file)
3. `TODO.md` - Task list

**Design Documents** - Only in `docs/设计文档/`:
- `完整系统设计.md` - Full system design (7-step workflow)
- `系统设计文档.md` - System design based on code scan

#### 🚫 Never Put These in Root

- ❌ Test reports
- ❌ Fix reports
- ❌ Process documents
- ❌ Temporary files

#### ✅ Document Creation Workflow

**When creating design documents**:
1. Put in `docs/设计文档/`
2. Use clear naming: `{feature}-design.md` or `{type}-design.md`
3. Update references in `CLAUDE.md` and `README.md`

**Examples**:
```bash
# ✅ CORRECT
docs/设计文档/完整系统设计.md
docs/设计文档/系统设计文档.md
```

---

### Adding a Backend Feature

**Standard Pattern: Entity → Mapper → Service → Controller**

1. Create Entity in `entity/` - include ALL fields: `createdTime`, `updatedTime`, `isDeleted`
2. Create Mapper in `mapper/` - extend `BaseMapper<T>`
3. Create Service interface - only add methods NOT in `IService<T>`
4. Create ServiceImpl in `service/impl/` - extend `ServiceImpl<Mapper, Entity>`
   - ⚠️ **NEVER** override inherited methods and call `this.method()` (infinite recursion)
5. Create Controller with REST endpoints
6. Test with `mvn spring-boot:run`

**ServiceImpl Example:**
```java
@Service
public class EntityServiceImpl extends ServiceImpl<EntityMapper, Entity>
        implements EntityService {

    // ✅ CORRECT - Custom method, safe to use inherited page()
    public IPage<Entity> queryPage(Page<Entity> page, String name) {
        LambdaQueryWrapper<Entity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Entity::getName, name);
        }
        return page(page, wrapper);  // Calls inherited method safely
    }
}
```

**Query Wrapper Pattern:**
```java
// Always check null/empty before conditional filters
LambdaQueryWrapper<Entity> wrapper = new LambdaQueryWrapper<>();
if (StringUtils.hasText(name)) {
    wrapper.like(Entity::getName, name);
}
wrapper.eq(Entity::getIsDeleted, 0);
```

**DTO Pattern (Request/Response):**
```java
// Request DTO - Validate input parameters
public class MetricQueryRequest {
    @Min(value = 1, message = "页码必须大于0")
    private Integer current = 1;

    @Min(value = 1, message = "每页数量必须大于0")
    @Max(value = 100, message = "每页数量不能超过100")
    private Integer size = 10;

    private String keyword;
    private String metricType;
    // getters/setters
}

// Response DTO - Structure API responses
public class MetricQueryResponse {
    private List<MetricDTO> records;
    private Long total;
    private Integer current;
    private Integer size;
    // getters/setters
}

// Controller usage
@PostMapping("/list")
public Result<MetricQueryResponse> list(@RequestBody @Valid MetricQueryRequest request) {
    return Result.success(metricService.queryPage(request));
}
```

**Testing Best Practices:**
```java
@SpringBootTest
@AutoConfigureMockMvc
class MetricControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testListMetrics_Success() throws Exception {
        MetricQueryRequest request = new MetricQueryRequest();
        request.setCurrent(1);
        request.setSize(10);

        mockMvc.perform(post("/v1/metric/market/list")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.records").isArray())
            .andExpect(jsonPath("$.current").value(1));
    }

    @Test
    void testListMetrics_ValidationFail() throws Exception {
        MetricQueryRequest request = new MetricQueryRequest();
        request.setCurrent(0);  // Invalid: must be >= 1

        mockMvc.perform(post("/v1/metric/market/list")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false));
    }
}
```

### Adding a Frontend Feature

1. Create view in `views/FeatureName/`
2. Add route in `router/index.js`
3. Create API wrapper in `api/featureName.js`
4. Test with `npm run dev`

**API Pattern:**
```javascript
// api/module.js
import request from '@/utils/request'

export const getList = (params) => {
  return request({
    url: '/api/v1/module/list',
    method: 'get',
    params
  })
}

// In component
import { getList } from '@/api/module'

const loadData = async () => {
  try {
    const res = await getList({ page: 1, size: 10 })
    tableData.value = res.data.records
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}
```

### 🔒 MANDATORY Pre-Modification Verification (SOP)

**BEFORE modifying ANY code, ALWAYS follow this workflow:**

#### Frontend Bug Fix SOP
```
1. Understand the problem
   ↓
2. [MANDATORY] Locate ACTUAL file used
   ✅ Read router/index.js to find real component
   ✅ Grep search component references
   ✅ Check browser DevTools for rendered component
   ↓
3. [MANDATORY] Mark target file
   ✅ Confirm file path
   ✅ Confirm component name
   ✅ Confirm call chain
   ↓
4. Modify code
   ↓
5. [MANDATORY] Runtime verification
   ✅ Add console.log in target file
   ✅ Refresh browser
   ✅ Confirm code executed (check console)
   ↓
6. Remove debug code
   ↓
7. Commit
```

**Commands to execute:**
```bash
# Step 1: Check routing
cat frontend/metric-app/src/router/index.js | grep -i "componentname"

# Step 2: Search references
grep -r "ComponentName" frontend/metric-app/src/ --include="*.vue" --include="*.js"

# Step 3: List similar files
find frontend/metric-app/src/views -name "*ComponentName*"

# Step 4: Verify after modification
# Add console.log('[TEST] ComponentName mounted')
# Refresh browser, check console
```

#### Backend Service Bug Fix SOP
```
1. Understand the problem
   ↓
2. [MANDATORY] Locate ACTUAL method called
   ✅ Check Controller → Service mapping
   ✅ Check @Autowired injection
   ✅ Check interface implementation
   ↓
3. Check inheritance
   ✅ Parent class methods
   ✅ Override annotations
   ✅ super.method() calls
   ↓
4. Modify code
   ↓
5. [MANDATORY] Verification
   ✅ Restart backend
   ✅ Call API
   ✅ Check logs
   ↓
6. Commit
```

**Commands to execute:**
```bash
# Step 1: Check controller calls
grep -r "ServiceName" backend/*/controller/

# Step 2: Check injections
grep -r "Autowired.*ServiceName" backend/

# Step 3: Check implementation
grep -A 10 "class ServiceNameImpl" backend/*/service/impl/

# Step 4: Verify after modification
mvn spring-boot:run
curl -X POST http://localhost:21050/api/endpoint
# Check backend logs
```

#### Pre-Commit Checklist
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

### Key Concepts

**table_code vs table_name:**
- `table_code/field_code`: Internal system identifiers (e.g., `dim01`, `fact01`)
- `table_name/column_name`: Actual database identifiers (e.g., `dim_org`, `fact_account`)
- **Rule:** Always use `_code` for internal associations

**Field Mapping Cache:**
- Two-level cache: Caffeine (local) + Redis (distributed)
- Maps `{table_code}:{field_code}` → `column_name`
- Auto-invalidated when field definitions update
- Manual clear: `redis-cli FLUSHDB` then restart backend


---

## 🐛 Debugging

**When Backend Won't Start:**
```bash
# Check services
mysql -u root -p900110 -e "SELECT 1"
redis-cli ping

# Check port availability
lsof -i:21050

# Check compilation
cd backend/gdgp-metric/gdgp-metric-provider && mvn compile
```

**When API Returns 500:**
1. Check backend logs for stack trace
2. Look for `StackOverflowError` (infinite recursion in ServiceImpl)
3. Verify entity has ALL database fields: `createdTime`, `updatedTime`, `isDeleted`
4. Test query directly in MySQL
5. **For metric calculation errors:** Check "Metric Calculation Flow & SQL Generation" section above for common pitfalls

**When API Returns Empty Results:**
1. Check Network tab (F12) for API response
2. Verify query params aren't null in backend
3. Add null checks before `.like()` calls
4. Test with curl
5. **For metric queries:** Verify `is_deleted=0` in INSERT statements (see "Metric Calculation Flow" section)

**When Frontend Can't Reach Backend:**
1. Confirm backend running: `curl http://localhost:21050/v1/dimension/table/list`
2. Check vite.config.js proxy settings
3. Verify API calls start with `/api`
4. Check browser console (F12)

**When Changes Don't Take Effect:**
```bash
# Restart backend
Ctrl+C then mvn spring-boot:run

# Clear caches
redis-cli FLUSHDB  # Clear Redis
# Restart backend to rebuild Caffeine cache

# Clear browser cache or use incognito
```

**Database Verification:**
```bash
# Connect and check
mysql -u root -p900110 ads
SHOW CREATE TABLE data_source_config;
SELECT * FROM data_source_config WHERE is_deleted = 0 LIMIT 10;
```

---

## 🏛️ Architecture Scanner System

Optional feature for scanning and visualizing system architecture.

**Features:**
- Scans frontend (Vue components, routes, API calls)
- Scans backend (Controllers, Services, Entities, Mappers)
- Scans database (tables, fields, foreign keys)
- Visualizes with @antv/g6
- Stores in Neo4j graph database

**Quick Start:**
```bash
# 1. Start services
mvn spring-boot:run  # Backend
npm run dev          # Frontend

# 2. Access visualization
open http://localhost:5173/system/architecture
```

**API Endpoints:**
- `POST /api/v1/system/architecture/scan` - Trigger scan
- `GET /api/v1/system/architecture/data` - Get architecture data
- `GET /api/v1/system/architecture/lineage/{nodeId}` - Get node lineage

---

## 📚 Related Documentation

### 核心文档

| Document | Purpose | Location |
|----------|---------|----------|
| **README.md** | 项目概述和快速导航 | `./README.md` |
| **CLAUDE.md** | 开发指南（本文档） | `./CLAUDE.md` |
| **TODO.md** | 任务清单和优先级 | `./TODO.md` |

### 设计文档

| Document | Purpose | Location |
|----------|---------|----------|
| **完整系统设计** | 7步完整流程设计（v2.10.0） | [docs/设计文档/完整系统设计.md](./docs/设计文档/完整系统设计.md) |
| **系统设计v3.0** | 基于代码扫描的设计文档 | [docs/设计文档/系统设计文档.md](./docs/设计文档/系统设计文档.md) |

---

## 📊 Implementation Status (2026-03-07)

**Overall Completion: 95% (21/22 features)** ✅

- **Backend**: ✅ 100% (17 controllers, all APIs working)
- **Frontend**: ✅ 95% (21/22 features)
- **Database**: ✅ 100%
- **Architecture Scanner**: ✅ 100%
- **Testing Infrastructure**: ✅ 85%
  - ✅ Controller integration tests (3 test classes)
  - ✅ Swagger/Knife4j API documentation
  - ✅ API functionality verified
  - 🚧 Unit test coverage (needs expansion)

**Completed Modules:**
- ✅ M1: Data Source Management (数据源管理)
- ✅ M2: Dimension Definition (维度定义)
- ✅ M3: Fact Table Management (事实表管理)
- ✅ M4: Base Metrics (基础指标)
- ✅ M5: Compound Metrics (复合指标) **100%完整**
- ✅ M6: Metric Calculation (指标计算)
- ✅ M7: Metric Market (指标超市)
- ✅ M8: Dimension Engine (维度引擎)
- ✅ System Architecture (系统架构扫描)

**Key Features Verified:**
- ✅ 22 base metrics (基础指标)
- ✅ 10 compound metrics (复合指标) - **使用统一API**
- ✅ SQL generation engine (DELETE + INSERT模式)
- ✅ Dimension spine generation (维度脊梁生成)
- ✅ Metric calculation (1021 result records)
- ✅ 5 query modes in Metric Market (指标超市5种查询模式)

**Remaining Tasks (Non-blocking):**
- **P1**: Exchange Rate Management (汇率管理) - 3 person-days
- **P2**: Data Quality Checks (数据质量检查) - 3 person-days

**Recent Bug Fixes (2026-03-07):**
- ✅ Fixed calc result page 404 error (API path correction)
- ✅ Fixed field mapping mismatch (scriptCode vs metricCode)
- ✅ Added missing parameters to backend controller
- ✅ Verified compound metric functionality (100% working)

**⚠️ CRITICAL: Unified API Architecture**

**Important:** The system uses a **unified API architecture** for metrics:

```bash
# ✅ CORRECT - Unified API
POST /v1/metric/base/list
Body: {
  "metricType": "COMPOUND",  # Filter by type
  "current": 1,
  "size": 10
}

# ❌ DEPRECATED - Old separate routes
# /v1/metric/compound/list (This route no longer exists!)
```

**Metric Types:**
- `BASE` - Base metrics (基础指标) - 22 records
- `COMPOUND` - Compound metrics (复合指标) - 10 records
- `DERIVED` - Derived metrics (衍生指标)

**Frontend API:**
```javascript
// ✅ Use the unified API
import { listMetricBase } from '@/api/metric-base'

// Query compound metrics
listMetricBase({ metricType: 'COMPOUND', current: 1, size: 10 })

// Query base metrics
listMetricBase({ metricType: 'BASE', current: 1, size: 10 })

// Query all metrics
listMetricBase({ current: 1, size: 10 })
```

**See `TODO.md` for complete task breakdown.**

<!-- gitnexus:start -->
# GitNexus MCP

This project is indexed by GitNexus as **prs-design** (1792 symbols, 3478 relationships, 95 execution flows).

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
