# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

---

## ⚡ Quick Start

```bash
# 1. Initialize database (first time only)
mysql -u root -p900110 ads < sql/schema/init-database.sql

# 2. Start backend (port 21050)
cd backend/gdgp-metric/gdgp-metric-provider && mvn spring-boot:run

# 3. Start frontend (port 5173) - in new terminal
cd frontend/metric-app && npm run dev

# 4. Verify services
curl http://localhost:21050/v1/dimension/table/list  # Backend health
redis-cli ping                                         # Redis
mysql -u root -p900110 -e "SELECT 1"                  # MySQL
open http://localhost:21050/doc.html                  # Swagger API documentation

# 5. Run automated API tests (optional)
bash scripts/test/test-all-apis.sh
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
- `metric-definition-design.md` - Full system design document
- `docs/INDEX.md` - Documentation navigation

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

> **重组日期**: 2026-03-07
> **根目录**: 仅保留3个核心文件（README.md、CLAUDE.md、QUICK_START.md）

### 完整目录结构

```
prs-design/
├── README.md                    # ⭐ 项目说明
├── CLAUDE.md                    # ⭐ 开发指南（本文档）
├── QUICK_START.md               # ⭐ 快速启动
│
├── backend/                     # 后端代码
├── frontend/                    # 前端代码
├── sql/                         # 数据库脚本
│
├── docs/                        # 📚 项目文档
│   ├── INDEX.md                 # 文档导航索引
│   ├── PROJECT_STRUCTURE.md     # 目录结构详细说明
│   ├── design/                  # 设计文档
│   ├── development/             # 开发文档
│   ├── reports/                 # 各类报告
│   ├── features/                # 功能文档
│   └── guides/                  # 操作指南
│
├── scripts/                     # 🛠️ 执行脚本
│   ├── test/                    # 测试脚本
│   └── setup/                   # 安装配置脚本
│
├── tests/                       # 🧪 测试相关
│   ├── reports/                 # 测试报告
│   └── cases/                   # 测试用例
│
└── archive/                     # 📦 归档文件（非项目）
    ├── references/              # 参考资料
    ├── screenshots/             # 截图文件
    └── 过程文档/                # 历史文档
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

```
sql/
├── schema/                      # Database schema files
│   ├── init-database.sql        # Complete initialization
│   ├── init-database-simple.sql # Simplified version
│   └── architecture-tables.sql  # Architecture scanner tables
├── migrations/                  # Migration scripts
└── test-data/                   # Test datasets
```

### Key Configuration

- **Backend**: `backend/.../application.yml` (port 21050, MySQL, Redis, Neo4j)
- **Frontend**: `frontend/metric-app/vite.config.js` (port 5173, API proxy)

### 📖 重要文档位置

| 文档类型 | 位置 | 说明 |
|---------|------|------|
| 项目说明 | `README.md` | 项目概述 |
| 快速启动 | `QUICK_START.md` | 启动步骤 |
| 文档索引 | `docs/INDEX.md` | 完整文档导航 |
| 目录结构 | `docs/PROJECT_STRUCTURE.md` | 详细目录说明 |
| 系统设计 | `docs/design/` | 设计文档 |
| 项目进度 | `docs/development/PROGRESS.md` | 进度跟踪 |
| 代码审查 | `docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md` | 42个问题 |
| 测试脚本 | `scripts/test/` | 自动化测试 |
| 归档文件 | `archive/` | 非项目文件（可删除） |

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
- `/metric/base` - Step 4
- `/metric/compound` - Step 5
- `/script` - Step 6
- `/metric-market` - Step 7
- `/system/architecture` - Architecture visualization (@antv/g6)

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

## 📖 API Documentation & Testing

**Swagger/Knife4j API Documentation:**
- Access at: http://localhost:21050/doc.html
- Provides interactive API documentation for all REST endpoints
- Supports online testing of API endpoints
- Auto-generated from controller annotations

**Automated API Testing:**
```bash
# Comprehensive API health check script
bash scripts/test/test-all-apis.sh
```

The test script checks:
- Module 1: Data Source Management
- Module 2: Dimension Table Management
- Module 3: Dimension Field Management
- Module 4: Dimension Relations
- Module 5: Fact Table Management
- Module 6: Fact Field Management
- Module 7: Metric Management (Base/Compound)
- Module 8: Script Management
- Module 9: Metric Market
- Module 10: Architecture Scanner
- Module 11: Configuration Management
- Module 12: Exchange Rate Management
- Module 13: Metric Dimension Management

**Backend Unit Tests:**
- Located in: `backend/gdgp-metric/gdgp-metric-provider/src/test/java/`
- Test examples:
  - `MetricMarketControllerTest.java` - Controller integration tests
  - `MetricDimensionControllerTest.java` - Dimension API tests
  - `MetricBaseInfoServiceTest.java` - Service layer tests

**Test Command Pattern:**
```bash
# Run all tests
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
mysql -u root -p900110 ads < sql/schema/init-database.sql

# Architecture scanner tables
mysql -u root -p900110 ads < sql/schema/architecture-tables.sql

# Run demo scenario
cd scripts/loan-metric-demo && ./run-all.sh
```

**Testing:**
```bash
# Quick health check (basic service verification)
bash scripts/test/test-system.sh

# Comprehensive API health check (all modules)
bash scripts/test/test-all-apis.sh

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

### 📚 Documentation Storage Rules (CRITICAL)

> **重组日期**: 2026-03-07
> **目的**: 避免文档乱放，保持项目目录清晰

#### 🎯 Core Principles

**Root Directory** - Only 3 files:
1. `README.md` - Project overview
2. `CLAUDE.md` - Development guide (this file)
3. `QUICK_START.md` - Quick start guide

**All other documents MUST go to `docs/` directory**

#### 📁 Document Classification

| Type | Location | Examples |
|------|----------|----------|
| **Design Docs** | `docs/design/` | System design, architecture |
| **Development** | `docs/development/` | Progress, tasks, guides |
| **Reports** | `docs/reports/{category}/` | Code review, test, fix |
| **Features** | `docs/features/` | Feature documentation |
| **Guides** | `docs/guides/` | How-to guides |
| **Archive** | `archive/` | Historical docs (can delete) |

#### 🚫 Never Put These in Root

- ❌ Test reports
- ❌ Fix reports
- ❌ Process documents
- ❌ Screenshots
- ❌ Backup files
- ❌ Temporary files

#### ✅ Document Creation Workflow

**When creating a new document**:

1. **Determine the type** (design/guide/report/feature)
2. **Choose the right subdirectory**
3. **Use standard naming**:
   - Design: `{feature}-design.md`
   - Report: `{TYPE}_REPORT_{DATE}.md`
   - Guide: `{TOPIC}_GUIDE.md`
4. **Update docs/INDEX.md** (if it's an important document)

**Examples**:
```bash
# ✅ CORRECT
docs/design/metric-definition-design.md
docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md
docs/guides/QUICK_FIX_GUIDE.md

# ❌ WRONG - Don't put in root
test-report.md
fix-summary.md
temporary-notes.md
```

#### 📖 Document Maintenance

**Weekly**:
- [ ] Check `docs/INDEX.md` needs update
- [ ] New documents in correct location
- [ ] Archive/ needs cleanup

**Monthly**:
- [ ] Archive old test reports
- [ ] Archive process documents
- [ ] Archive screenshots

**Release**:
- [ ] Update design documents
- [ ] Archive old version docs
- [ ] Update version numbers

#### 🔍 Quick Reference

**Where to put...**

| Want to add... | Put it in... |
|---------------|-------------|
| System design | `docs/design/` |
| Test report | `docs/reports/test/` |
| Code review | `docs/reports/code-review/` |
| Bug fix guide | `docs/guides/` or `docs/reports/fix/` |
| Feature spec | `docs/features/` |
| Progress update | `docs/development/PROGRESS.md` |
| TODO list | `TODO.md` (root) - Exception for active tasks |
| Old reports | `archive/` |

**See also**:
- [docs/PROJECT_STRUCTURE.md](./docs/PROJECT_STRUCTURE.md) - Complete directory structure
- [docs/INDEX.md](./docs/INDEX.md) - Document navigation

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

**Quick System Health Check:**
```bash
# Run basic health verification
bash scripts/test/test-system.sh

# This checks:
# - Backend service (port 21050)
# - MySQL database connection
# - Redis cache (optional)
# - Frontend service (port 5173)
# - Key API endpoints (datasource, metrics, metric-market)
```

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
# 1. Initialize tables
mysql -u root -p900110 ads < sql/schema/architecture-tables.sql

# 2. Start services
mvn spring-boot:run  # Backend
npm run dev          # Frontend

# 3. Access visualization
open http://localhost:5173/system/architecture
```

**API Endpoints:**
- `POST /api/v1/system/architecture/scan` - Trigger scan
- `GET /api/v1/system/architecture/data` - Get architecture data
- `GET /api/v1/system/architecture/lineage/{nodeId}` - Get node lineage

---

## 📚 Related Documentation

> **目录重组日期**: 2026-03-07
> 所有文档已按类型分类到 `docs/` 目录

### 根目录核心文档

| Document | Purpose | Location |
|----------|---------|----------|
| **README.md** | 项目概述和快速导航 | `./README.md` |
| **CLAUDE.md** | 开发指南（本文档） | `./CLAUDE.md` |
| **QUICK_START.md** | 快速启动和测试步骤 | `./QUICK_START.md` |

### 📚 完整文档索引

查看 [docs/INDEX.md](./docs/INDEX.md) 获取完整文档导航。

### 📁 目录结构说明

查看 [docs/PROJECT_STRUCTURE.md](./docs/PROJECT_STRUCTURE.md) 了解详细的目录组织。

### 核心设计文档

| Document | Purpose | Location |
|----------|---------|----------|
| **完整系统设计** | 7步完整流程设计（v2.10.0） | [docs/design/metric-definition-design.md](./docs/design/metric-definition-design.md) |
| **系统设计v3.0** | 基于代码扫描的设计文档 | [docs/design/SYSTEM_DESIGN_DOC_v3.0.md](./docs/design/SYSTEM_DESIGN_DOC_v3.0.md) |

### 开发文档

| Document | Purpose | Location |
|----------|---------|----------|
| **项目进度** | 功能实现进度跟踪 | [docs/development/PROGRESS.md](./docs/development/PROGRESS.md) |
| **任务清单** | 待办事项和优先级 | [docs/development/TODO.md](./docs/development/TODO.md) |

### 代码质量

| Document | Purpose | Location |
|----------|---------|----------|
| **代码审查报告** | 42个已验证问题及改进方案 | [docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md](./docs/reports/code-review/CODE_REVIEW_REPORT_FINAL.md) |

---

## 📊 Implementation Status (2026-03-07)

**Overall Completion: 83% (48/58 features)**

- **Backend**: ✅ 100% (17 controllers)
- **Frontend**: 🚧 83% (48/58 features)
- **Database**: ✅ 100%
- **Architecture Scanner**: ✅ 100%
- **Testing Infrastructure**: ✅ 70%
  - ✅ Automated API testing script (`scripts/test/test-all-apis.sh`)
  - ✅ Controller integration tests (3 test classes)
  - ✅ Swagger/Knife4j API documentation
  - 🚧 Unit test coverage (needs expansion)

**Completed Modules:** M1-M8 (DataSource → MetricMarket), System Architecture

**Remaining Tasks:**
- **P0-1**: Dimension Configuration & SQL Generation Engine (3 person-days) ⭐ **NEXT PRIORITY**
- **P0-2**: Core Features - Metric Market Query, Drill-down, Multi-metric Reports (14 person-days)
- **P1**: Important Features - Version Management, Data Export (6 person-days)
- **P2+P3**: Enhancement Features - Data Quality, Cache Stats (4 person-days)

**Recent Bug Fixes (2026-03-06):**
- ✅ Fixed batch execution SQL generation (removed non-existent `metric_id` field)
- ✅ Fixed compound metric editing (field name mapping: snake_case → camelCase)

**See `TODO.md` for complete task breakdown and `PROGRESS.md` for detailed tracking.**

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
