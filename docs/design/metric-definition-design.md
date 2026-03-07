# PRS指标定义模块设计文档（完整流程版）

## 文档信息

| 项目 | 内容 |
|------|------|
| 文档版本 | v2.10.0 |
| 创建日期 | 2026-02-12 |
| 最后更新 | 2026-02-13 |
| 产品经理 | 产品组 |
| 开发负责人 | 后端组 |
| 目标上线日期 | 2026-03-31 |


---

## 文档阅读指南

本文档按照**7步完整流程**组织设计内容：

1. **数据源接入** - 配置数据库连接信息
2. **维度定义** - 维度表接入与关联维度配置
3. **事实表接入** - 事实表字段配置与维度绑定
4. **基础指标定义** - L0指标定义与SQL生成
5. **复合指标定义** - L1+指标定义与SQL生成
6. **脚本管理** - SQL脚本统一管理与调度执行
7. **指标超市** - 单指标分析与多指标报表

---

## 业务流程清单（完整版）

本系统共包含 **16个完整的业务流程**，分为9个主流程和7个辅助流程。

### 主流程（9个）

| 序号 | 流程名称 | 输入数据 | 输出数据 | 涉及表 | 状态 |
|------|----------|---------|---------|--------|------|
| 1 | 数据源接入配置 | 连接信息 | data_source_config记录 | data_source_config | ✅ 完整 |
| 2 | 维度表定义 | table_name、字段配置 | dim_table_def + dim_field_def | dim_table_def, dim_field_def | ✅ 完整 |
| 3 | 维度关联关系配置 | 维度表关联关系 | dimension_relation记录 | dimension_relation | ✅ 完整 |
| 4 | 事实表接入配置 | table_name、字段用途配置 | data_table_def + data_field_def | data_table_def, data_field_def | ✅ 完整 |
| 5 | 基础指标定义 | 事实表、度量字段、聚合函数、维度 | metric_base_info + metric_dimension | metric_base_info, metric_dimension | ✅ 完整 |
| 6 | 复合指标定义 | 子指标、公式、时间偏移 | metric_base_info + metric_component + metric_dimension | metric_base_info, metric_component, metric_dimension | ✅ 完整 |
| 7 | 维度脊柱生成 | dimension_relation配置 | dimension_spine数据 | dimension_relation, 维度脊柱DIM | ✅ 完整 |
| 8 | SQL脚本生成 | 指标定义 | metric_script | metric_script | ✅ 完整 |
| 9 | 指标计算执行 | 脚本、ETL日期 | metric_calc_result + 执行日志 | metric_script, metric_calc_result, metric_script_exec_log | ✅ 完整 |
| 10 | 指标超市查询 | 指标编码、筛选条件 | 查询结果JSON | metric_calc_result | ✅ 完整 |
| 11 | 版本管理 | 指标定义变更 | metric_version | metric_version | ✅ 完整 |

### 辅助流程（7个）

| 序号 | 流程名称 | 触发条件 | 涉及表 | 说明 |
|------|----------|---------|--------|------|
| 1 | 字段映射（全局） | 所有SQL生成时 | dim_field_def, data_field_def | field_code → column_name映射 |
| 2 | 维度脊柱生成 | 指标SQL生成前 | dimension_relation, dim_table_def, dim_field_def | 基于关联配置生成维度组合 |
| 3 | 维度交集计算 | 复合指标定义 | metric_dimension, dim_field_def | 计算子指标维度交集 |
| 4 | 循环依赖检测 | 复合指标定义 | metric_component | 检测指标循环依赖 |
| 5 | 公式语法校验 | 复合指标定义 | - | 校验公式语法正确性 |
| 6 | 并发控制 | 脚本执行 | metric_script | 防止脚本并发执行 |
| 7 | 权限验证 | 所有API调用 | - | 验证用户权限 |

### 流程关系图

```
[数据源接入] → [维度表定义] → [维度关联关系配置]
                                           ↓
                                   [事实表接入] → [基础指标定义]
                                                      ↓
                                              [复合指标定义 → 动态生成 维度脊柱DIM 子查询]
                                                      ↓
                                              [SQL脚本生成]
                                                      ↓
                                              [指标计算执行]
                                                      ↓
                                              [指标超市查询]
                                                       ├→ [动态生成 维度脊柱DIM 子查询]
                                                       └→ [多指标报表]

[版本管理] ← 横跨所有指标定义和修改操作
[字段映射] ← 横跨所有SQL生成流程
[权限验证] ← 横跨所有API调用
```

**关键说明**：
- 所有流程的完整信息流向图请参考文档附录《业务流程信息流向图详解》
- 每个流程的API接口定义请参考第10章《API接口清单与血缘关系》
- 所有流程的参数传递均需遵循《前后端参数传递规范》

---

## 核心概念说明

在使用本设计文档前，请务必理解以下核心概念，这直接影响SQL生成的正确性：

### 1. table_code vs table_name

| 概念 | 说明 | 示例 | 用途 |
|------|------|------|------|
| **table_code** | 系统内部编码，固定不变 | `dim01`, `fact01` | 用于系统内部关联和查询 |
| **table_name** | 实际业务表名，可变 | `dim_customer`, `fact_balance` | 存储在数据源中的真实表名 |

**关键规则**：
- `table_code`是系统编码，由用户定义或系统自动生成，一旦确定不应修改
- `table_name`是实际表名，可能因数据源不同而变化
- **SQL生成时必须使用`table_name`**，通过`table_code`映射查询获取

**映射查询示例**：
```sql
-- 获取实际表名
SELECT table_name FROM dim_table_def WHERE table_code = 'dim01';
-- 结果：dim_customer

-- SQL生成时
SELECT * FROM dim_customer actual_customer  -- 使用table_name
-- 而非：SELECT * FROM dim01 actual_customer  -- 错误！
```

**注意**：为简化示例，本文档部分示例直接使用实际表名作为table_code。实际开发时，应严格按照上述规范，通过`table_code`查询`table_name`后再生成SQL。

---

### 2. field_code vs column_name

| 概念 | 说明 | 示例 | 用途 |
|------|------|------|------|
| **field_code** | 系统内部编码，固定不变 | `dim01_custno`, `fact01_balance` | 用于系统内部关联和查询 |
| **column_name** | 实际表的列名，可变 | `customer_no`, `balance_amount` | 存储在数据源中的真实列名 |

**关键规则**：
- `field_code`是系统编码，全局唯一
- `column_name`是实际列名，与实际表结构对应
- **SQL生成时必须使用`column_name`**，通过`field_code`映射查询获取

**映射查询示例**：
```sql
-- 获取实际列名
SELECT column_name FROM dim_field_def WHERE field_code = 'dim01_custno';
-- 结果：customer_no

-- SQL生成时
SELECT actual_customer.customer_no  -- 使用column_name
-- 而非：actual_customer.dim01_custno  -- 错误！
```

**数据流**：
```
用户配置 → field_code (系统内部)
    ↓
SQL生成 → 查询dim_field_def获取column_name
    ↓
SQL执行 → 使用column_name
```

---

### 3. 配置表 vs 数据表

| 类型 | 说明 | 示例 | 特点 |
|------|------|------|------|
| **配置表** | 系统元数据表，存储在配置库 | `dim_table_def`, `metric_base_info` | 表结构固定，预定义 |
| **数据表** | 业务数据表，存储在业务数据源 | `dim_customer`, `fact_balance` | 表名可变，用户定义 |

**关键理解**：
- 配置表（xxx_def）管理数据表的元数据
- 通过配置表可以动态生成访问数据表的SQL
- 系统不直接访问数据表，而是通过配置表映射

**示例流程**：
```sql
-- 步骤1：查询配置表，获取数据表信息
SELECT dt.table_name, df.column_name
FROM data_table_def dt
INNER JOIN data_field_def df ON df.table_code = dt.table_code
WHERE dt.table_code = 'fact01'
  AND df.field_code = 'fact01_balance';

-- 步骤2：使用查询结果生成SQL
SELECT fact_balance.balance_amount  -- 使用真实的table_name和column_name
FROM fact_balance
WHERE data_date = '${etl_date}';
```

---

### 4. 禁止硬编码

**❌ 错误做法**：
```java
// 硬编码字段编码
.anyMatch(code -> code.equals("dim02_date"))
```

**✅ 正确做法**：
```java
// 从配置表动态查询
String dateFieldCode = dimFieldDefMapper.getDateDimensionFieldCode();
.anyMatch(code -> code.equals(dateFieldCode))
```

**原则**：所有表名、字段名、枚举值都应从配置表动态查询，不硬编码。

---

### 5. 前后端参数传递规范（重要）

**规范目的**：明确前后端交互时的参数传递规则，避免歧义。

**核心原则**：
1. **前端传递系统内部编码**：`field_code`、`table_code`
2. **后端查询配置表获取实际表名列名**：`column_name`、`table_name`
3. **SQL生成时使用实际表名列名**：`column_name`、`table_name`
4. **存储到数据库时使用系统内部编码**：`field_code`、`table_code`

**参数传递规则表**：

| 参数类型 | 前端传递 | 后端处理 | SQL生成时使用 | 存储到数据库 |
|---------|---------|---------|--------------|-------------|
| 表名 | `table_code` | 查询data_table_def获取`table_name` | `table_name` | `table_code` |
| 字段名 | `field_code` | 查询data_field_def/dim_field_def获取`column_name` | `column_name` | `field_code` |
| 维度名 | `field_code` | 查询dim_field_def获取`column_name`和`table_name` | `column_name` | `field_code` |

**API请求参数示例**：

```json
{
  "factTableCode": "fact_balance",      // 前端传递table_code
  "metricFieldCode": "balance_amount",  // 前端传递field_code
  "dimensions": ["dim01_custno", "dim02_date"]  // 前端传递field_code数组
}
```

**后端处理流程**：

```java
// 1. 接收参数（前端传递的是field_code和table_code）
String factTableCode = request.getFactTableCode();      // "fact_balance"
String metricFieldCode = request.getMetricFieldCode();  // "balance_amount"
List<String> dimensionFieldCodes = request.getDimensions(); // ["dim01_custno", "dim02_date"]

// 2. 查询配置表获取实际表名列名
String actualTableName = dataFieldDefMapper.getTableName(factTableCode);
String actualColumnName = dataFieldDefMapper.getColumnName(metricFieldCode);

// 3. 查询维度配置表获取实际列名和表名
List<DimensionMapping> dimensions = dimFieldDefMapper.getDimensionMappings(dimensionFieldCodes);
// 返回: [{fieldCode: "dim01_custno", columnName: "customer_no", tableName: "dim_customer"}, ...]

// 4. 生成SQL（使用table_name和column_name）
String sql = "SELECT " + actualColumnName + " FROM " + actualTableName;

// 5. 存储到数据库（使用field_code和table_code）
metricBaseInfo.setFactTableCode(factTableCode);
metricBaseInfo.setMetricFieldCode(metricFieldCode);
```

**SQL生成时的映射查询**：

```sql
-- 获取实际表名
SELECT table_name FROM data_table_def WHERE table_code = 'fact_balance';
-- 结果：fact_balance

-- 获取实际列名
SELECT column_name FROM data_field_def WHERE field_code = 'balance_amount';
-- 结果：balance_amount

-- 获取维度映射（包含column_name和table_name）
SELECT
  dfd.field_code,
  dfd.column_name,
  dtd.table_name
FROM dim_field_def dfd
LEFT JOIN dim_table_def dtd ON dtd.table_code = dfd.table_code
WHERE dfd.field_code IN ('dim01_custno', 'dim02_date');
-- 结果：
-- | field_code    | column_name  | table_name   |
-- |---------------|--------------|--------------|
-- | dim01_custno  | customer_no  | dim_customer |
-- | dim02_date    | data_date    | dim_date     |
```

**常见错误及纠正**：

| 错误场景 | 错误做法 | 正确做法 |
|---------|---------|---------|
| 前端传递字段 | 传递`column_name` | 传递`field_code` |
| SQL生成 | 直接使用`field_code` | 查询获取`column_name`后使用 |
| 数据库存储 | 混用`field_code`和`column_name` | 统一使用`field_code` |

---

### 6. 字段映射算法

**问题场景**：SQL生成时，系统只知道`field_code`，但需要使用`column_name`生成SQL。

**映射关系**：

```
用户配置 → field_code (系统内部)
    ↓
配置表映射 → dim_field_def, data_field_def
    ↓
查询结果 → column_name (实际列名)
    ↓
SQL生成 → 使用column_name
```

**维度字段映射算法**：

```java
/**
 * 获取维度字段的实际列名
 * @param fieldCode 维度字段编码（系统内部）
 * @return 实际列名
 */
public String getDimensionColumnName(String fieldCode) {
    // 查询dim_field_def表
    // SELECT column_name FROM dim_field_def WHERE field_code = #{fieldCode}
    return dimFieldDefMapper.getColumnName(fieldCode);
}

/**
 * 批量获取维度字段的实际列名
 * @param fieldCodes 维度字段编码列表
 * @return Map<field_code, column_name>
 */
public Map<String, String> batchGetDimensionColumnNames(List<String> fieldCodes) {
    // 查询dim_field_def表
    // SELECT field_code, column_name FROM dim_field_def WHERE field_code IN (...)
    List<DimField> fields = dimFieldDefMapper.selectByFieldCodes(fieldCodes);

    return fieldDIM.stream()
        .collect(CollectorDIM.toMap(
            DimField::getFieldCode,
            DimField::getColumnName
        ));
}
```

**事实表字段映射算法**：

```java
/**
 * 获取事实表字段的完整信息
 * @param tableCode 事实表编码
 * @return 字段信息列表
 */
public List<FactFieldInfo> getFactFieldInfos(String tableCode) {
    // 查询data_field_def表，关联dim_field_def获取维度信息
    // SELECT
    //   df.field_name,
    //   df.field_alias,
    //   df.field_usage_type,
    //   df.dimension_field_code,
    //   df2.column_name as dimension_column_name  -- 维度表的实际列名
    // FROM data_field_def df
    // LEFT JOIN dim_field_def df2 ON df2.field_code = df.dimension_field_code
    // WHERE df.table_code = #{tableCode}
    //   AND df.is_enable = 1
    // ORDER BY df.display_order
    return dataFieldDefMapper.selectByTableCode(tableCode);
}

/**
 * 获取度量字段的实际列名
 * @param tableCode 事实表编码
 * @return 度量字段的column_name列表
 */
public List<String> getMetricFieldColumnNames(String tableCode) {
    // SELECT field_name FROM data_field_def
    // WHERE table_code = #{tableCode} AND field_usage_type = 'METRIC'
    return dataFieldDefMapper.selectMetricFieldNames(tableCode);
}
```

**SQL生成时的完整映射流程**：

```java
/**
 * 生成基础指标SQL的完整流程
 */
public String generateBaseMetricSQL(Long metricId) {
    // 1. 查询指标基础信息
    MetricBaseInfo metric = metricBaseInfoMapper.selectById(metricId);

    // 2. 查询事实表信息
    String tableCode = metric.getFactTableCode();
    DataTableDef dataTable = dataTableDefMapper.selectByTableCode(tableCode);
    String actualTableName = dataTable.getTableName();  // ← 使用table_name

    // 3. 查询度量字段信息
    List<String> metricFieldCodes = metric.getMetricFieldCodes();  // ["fact01_balance"]
    List<String> metricColumnNames = new ArrayList<>();
    for (String fieldCode : metricFieldCodes) {
        // 映射：fact01_balance → balance_amount
        String columnName = dataFieldDefMapper.getColumnName(fieldCode);
        metricColumnNameDIM.add(columnName);
    }

    // 4. 查询指标维度信息
    List<MetricDimension> dimensions = metricDimensionMapper.selectByMetricId(metricId);
    List<String> dimensionColumnNames = new ArrayList<>();
    for (MetricDimension dim : dimensions) {
        // 映射：dim01_custno → customer_no
        String columnName = dimFieldDefMapper.getColumnName(dim.getDimFieldCode());
        dimensionColumnNameDIM.add(columnName);

        // 同时获取维度表的table_name
        String dimTableCode = dimFieldDefMapper.getTableCode(dim.getDimFieldCode());
        String dimTableName = dimTableDefMapper.getTableName(dimTableCode);
    }

    // 5. 生成SELECT子句（使用column_name）
    StringBuilder selectClause = new StringBuilder();
    for (String colName : dimensionColumnNames) {
        selectClause.append("D.").append(colName).append(", ");
    }
    for (String colName : metricColumnNames) {
        selectClause.append(getAggregationFunction()).append("(F.").append(colName).append("), ");
    }

    // 6. 生成FROM子句（使用table_name）
    StringBuilder fromClause = new StringBuilder();
    fromClause.append("FROM ").append(actualTableName).append(" F\n");

    // 7. 生成JOIN子句（使用维度表的table_name和column_name）
    StringBuilder joinClause = new StringBuilder();
    for (MetricDimension dim : dimensions) {
        String dimTableName = ...;  // 从配置表查询
        String dimColumnName = ...;  // 从配置表查询
        joinClause.append("LEFT JOIN ").append(dimTableName)
            .append(" D ON D.").append(dimColumnName)
            .append(" = F.").append(dimColumnName).append("\n");
    }

    // 8. 组装完整SQL
    return "SELECT " + selectClause + fromClause + joinClause + whereClause;
}
```

**关键映射查询汇总**：

| 目的 | 查询表 | 查询字段 | 返回字段 |
|------|--------|---------|---------|
| 获取维度表名 | dim_table_def | table_code → table_name | table_name |
| 获取事实表名 | data_table_def | table_code → table_name | table_name |
| 获取维度列名 | dim_field_def | field_code → column_name | column_name |
| 获取事实表列名 | data_field_def | field_code → field_name | field_name |
| 获取维度表名 | dim_field_def | field_code → table_code → table_name | table_name |

**缓存策略和失效机制**：

```java
/**
 * 字段映射缓存服务
 * 使用本地缓存（Caffeine）减少数据库查询
 */
@Service
public class FieldMappingCacheService {

    @Autowired
    private DimFieldDefMapper dimFieldDefMapper;

    @Autowired
    private DimTableDefMapper dimTableDefMapper;

    @Autowired
    private DataFieldDefMapper dataFieldDefMapper;

    @Autowired
    private DataTableDefMapper dataTableDefMapper;

    // 缓存配置：5分钟过期，最大1000条记录
    private final Cache<String, String> columnNameCache = Caffeine.newBuilder()
        .expireAfterWrite(5, TimeUnit.MINUTES)
        .maximumSize(1000)
        .build();

    private final Cache<String, String> tableNameCache = Caffeine.newBuilder()
        .expireAfterWrite(5, TimeUnit.MINUTES)
        .maximumSize(100)
        .build();

    private final Cache<String, Map<String, String>> batchMappingCache = Caffeine.newBuilder()
        .expireAfterWrite(5, TimeUnit.MINUTES)
        .maximumSize(100)
        .build();

    /**
     * 获取维度字段的实际列名（带缓存）
     */
    public String getDimensionColumnName(String fieldCode) {
        String cacheKey = "dim_column:" + fieldCode;
        return columnNameCache.get(cacheKey, key -> {
            // 缓存未命中，查询数据库
            return dimFieldDefMapper.getColumnName(fieldCode);
        });
    }

    /**
     * 批量获取维度字段的实际列名（带缓存）
     */
    public Map<String, String> batchGetDimensionColumnNames(List<String> fieldCodes) {
        // 生成缓存键
        String cacheKey = "batch_dim_columns:" + String.join(",", fieldCodes);

        return batchMappingCache.get(cacheKey, key -> {
            // 缓存未命中，查询数据库
            List<DimField> fields = dimFieldDefMapper.selectByFieldCodes(fieldCodes);

            return fieldDIM.stream()
                .collect(CollectorDIM.toMap(
                    DimField::getFieldCode,
                    DimField::getColumnName
                ));
        });
    }

    /**
     * 获取维度表的table_name（带缓存）
     */
    public String getDimensionTableName(String tableCode) {
        String cacheKey = "dim_table:" + tableCode;
        return tableNameCache.get(cacheKey, key -> {
            return dimTableDefMapper.getTableName(tableCode);
        });
    }

    /**
     * 获取事实表的table_name（带缓存）
     */
    public String getFactTableName(String tableCode) {
        String cacheKey = "fact_table:" + tableCode;
        return tableNameCache.get(cacheKey, key -> {
            return dataTableDefMapper.getTableName(tableCode);
        });
    }

    /**
     * 缓存失效机制
     * 当配置表变更时，主动清除相关缓存
     */
    public void invalidateFieldMapping(String fieldCode) {
        // 清除单个字段映射缓存
        columnNameCache.invalidate("dim_column:" + fieldCode);
        columnNameCache.invalidate("fact_column:" + fieldCode);

        // 清除批量缓存（使用invalidateAll）
        batchMappingCache.invalidateAll();
    }

    /**
     * 缓存失效机制 - 表级
     * 当表配置变更时，清除该表相关的所有缓存
     */
    public void invalidateTableMapping(String tableCode) {
        // 清除表名缓存
        tableNameCache.invalidate("dim_table:" + tableCode);
        tableNameCache.invalidate("fact_table:" + tableCode);

        // 清除批量缓存
        batchMappingCache.invalidateAll();
    }

    /**
     * 缓存失效机制 - 全局
     * 当进行批量配置变更时，清除所有缓存
     */
    public void invalidateAllCache() {
        columnNameCache.invalidateAll();
        tableNameCache.invalidateAll();
        batchMappingCache.invalidateAll();
    }
}
```

**批量映射查询的SQL实现**：

```xml
<!-- DimFieldDefMapper.xml -->
<!-- 批量查询维度字段的column_name -->
<select id="selectByFieldCodes" resultType="DimField">
    SELECT
        field_code,
        column_name,
        table_code,
        field_name,
        data_type
    FROM dim_field_def
    WHERE field_code IN
    <foreach collection="fieldCodes" item="code" open="(" separator="," close=")">
        #{code}
    </foreach>
    AND is_enable = 1
</select>

<!-- DataFieldDefMapper.xml -->
<!-- 查询事实表字段信息，关联维度表字段 -->
<select id="selectByTableCodeWithDimension" resultType="FactFieldInfo">
    SELECT
        df.field_code,
        df.field_name as column_name,
        df.field_alias,
        df.field_usage_type,
        df.dimension_field_code,
        df2.column_name as dimension_column_name,
        df2.table_code as dimension_table_code
    FROM data_field_def df
    LEFT JOIN dim_field_def df2 ON df2.field_code = df.dimension_field_code
    WHERE df.table_code = #{tableCode}
      AND df.is_enable = 1
    ORDER BY df.display_order
</select>
```

**性能优化建议**：

1. **缓存映射关系**：
   - 配置表的映射关系很少变化，可以缓存到内存
   - 使用Redis或本地缓存，减少数据库查询
   - 配置变更时主动清除缓存

2. **批量查询**：
   - 一次查询获取所有需要的映射关系
   - 避免N+1查询问题

3. **延迟加载**：
   - 只在需要时查询映射关系
   - 避免不必要的数据预加载

---

### 5. 日期字段命名规范

| 字段名 | 用途 | 使用场景 | 示例 |
|--------|------|---------|------|
| **data_date** | 业务日期 | 事实表、维度表、计算结果表 | 存储业务数据的实际日期 |
| **etl_date** | ETL跑批日期 | 脚本参数、执行日志 | 标识ETL任务执行的日期 |
| **exec_date** | 执行日期 | 执行日志表 | 标识实际执行SQL的日期 |
| **created_time** | 创建时间 | 配置表 | 记录数据创建时间 |
| **updated_time** | 更新时间 | 配置表 | 记录数据最后更新时间 |

**关键规则**：

1. **data_date**：存储业务数据的实际日期
   - 用于WHERE子句筛选数据范围
   - 用于维度脊柱生成
   - 用于指标计算结果存储

2. **etl_date**：ETL系统参数
   - 作为SQL脚本参数传入（`${etl_date}`）
   - 标识本次ETL处理的日期
   - 通常等于data_date或T-1

3. **命名规范**：
   - 所有存储业务数据的表统一使用`data_date`
   - 不使用`business_date`、`report_date`等其他名称
   - 时间戳字段使用`created_time`/`updated_time`（DATETIME类型）

**使用示例**：

```sql
-- 正确：使用data_date筛选业务数据
SELECT customer_no, SUM(balance_amount) AS metric_value
FROM fact_balance
WHERE data_date BETWEEN '2024-01-01' AND '2024-01-31'
GROUP BY customer_no;

-- 正确：使用etl_date作为参数
-- 脚本执行时传入：etl_date = '2024-01-31'
SELECT customer_no, SUM(balance_amount) AS metric_value
FROM fact_balance
WHERE data_date = '${etl_date}'
GROUP BY customer_no;

-- 错误：混淆使用
SELECT customer_no, SUM(balance_amount) AS metric_value
FROM fact_balance
WHERE etl_date BETWEEN '2024-01-01' AND '2024-01-31'  -- 错误！事实表没有etl_date字段
GROUP BY customer_no;
```

**数据流说明**：

```
ETL调度系统 → etl_date = '2024-01-31'
    ↓
SQL脚本执行 → 替换${etl_date}参数
    ↓
SQL筛选 → WHERE data_date = '2024-01-31'
    ↓
结果存储 → data_date = '2024-01-31', etl_date = '2024-01-31'
```

---

## 1. 模块概述

### 1.1 功能描述

指标定义模块是PRS（企业集团穿透式监管智能分析平台）的核心基础模块，负责：

- **数据源管理**：支持多种数据库（MySQL、Oracle、PostgreSQL）的接入配置
- **维度管理**：统一管理维度表，支持独立维度和关联维度（如省市区县）
- **事实表管理**：管理事实表字段，区分维度字段和度量字段
- **指标管理**：基础指标（L0）和复合指标（L1+）的定义与SQL生成
- **脚本管理**：按层级统一管理SQL脚本，支持调度和批量执行
- **指标超市**：单指标无限下钻、多指标拖拽生成报表

### 1.2 系统架构流程图

```
┌─────────────────────────────────────────────────────────────────┐
│                        1. 数据源接入                            │
│   配置数据库连接（类型、IP、端口、用户名、密码加密）           │
│   → data_source_config（配置表）                               │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                        2. 维度定义                              │
│   ┌──────────────────────────────────────────────────────────┐  │
│   │ 配置表                                                   │  │
│   │ ├── dim_table_def（维度表定义）                          │  │
│   │ └── dim_field_def（维度字段定义）                        │  │
│   └──────────────────────────────────────────────────────────┘  │
│                             │                                   │
│                             ▼                                   │
│   ┌──────────────────────────────────────────────────────────┐  │
│   │ 数据表                                                   │  │
│   │ dim_table_def.table_name字段存储真实表名                 │  │
│   │ ├── dim_date（日期维度：data_date, year, month, quarter） **系统默认** │  │
│   │ ├── dim_currency（币种维度：currency_code, currency_name） **系统默认** │  │
│   │ ├── dim_customer（客户维度：customer_no, customer_name, customer_type, level） │  │
│   │ ├── dim_geography（地理维度：province, city, district, county）          │  │
│   │ └── dim_product（产品维度：product_code, product_name, product_type）    │  │
│   └──────────────────────────────────────────────────────────┘  │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                        3. 事实表接入                            │
│   ┌──────────────────────────────────────────────────────────┐  │
│   │ 配置表                                                   │  │
│   │ ├── data_table_def（事实表定义）                        │  │
│   │ └── data_field_def（字段定义：维度/度量分类）           │  │
│   └──────────────────────────────────────────────────────────┘  │
│                             │                                   │
│                             ▼                                   │
│   ┌──────────────────────────────────────────────────────────┐  │
│   │ 数据表                                                   │  │
│   │ data_table_def.table_name字段存储真实表名                │  │
│   │ ├── fact_balance（余额明细表：每日客户余额快照）                │  │
│   │ ├── fact_income（收入明细表：每日交易明细）                    │  │
│   │ └── exchange_rate（汇率表：汇率数据）                      │  │
│   │                                                             │
│   │ 接入规则：                                                   │
│   │ • 事实表存储最明细的交易或余额数据（非汇总数据）              │
│   │ • 维度字段：绑定到公共维度（dimension_field_code）          │
│   │ • 度量字段：仅标记为METRIC，聚合函数在基础指标定义时选择    │
│   └──────────────────────────────────────────────────────────┘  │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│              4. 基础指标定义 (L0) + SQL生成                      │
│   选择事实表 → 选择度量字段 → 自动获取维度 → 生成SQL          │
│   → metric_base_info (metric_level=0)                           │
│   → SQL生成规则 → L0脚本                                         │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│              5. 复合指标定义 (L1+) + SQL生成                     │
│   选择子指标 → 配置公式 → 计算公共维度 → 生成SQL              │
│   → metric_base_info (metric_level≥1)                          │
│   → metric_component                                          │
│   → SQL生成规则 → L1/L2/L3脚本                                  │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                    6. 脚本统一管理                             │
│   ┌──────────────────┐    ┌──────────────────┐                 │
│   │ 按层级生成SQL     │    │ 手工批量执行     │                 │
│   │ L0 → L1 → L2 → L3│    │ 选择ETL日期       │                 │
│   └──────────────────┘    │ 执行脚本          │                 │
│                           │ 返回执行结果      │                 │
│   ┌──────────────────┐    └──────────────────┘                 │
│   │ 推送调度平台      │                                         │
│   │ 定时调度          │                                         │
│   └──────────────────┘                                         │
│   → metric_script                                               │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                    7. 指标超市                                 │
│   ┌──────────────────┐    ┌──────────────────┐                 │
│   │ 单指标分析       │    │ 多指标报表       │                 │
│   │ 无限下钻到事实表  │    │ 拖拽生成报表      │                 │
│   │ 明细数据         │    │ 复合指标关联方式  │                 │
│   └──────────────────┘    └──────────────────┘                 │
└─────────────────────────────────────────────────────────────────┘
```

### 1.3 技术选型

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.x | 后端框架 |
| MyBatis | 3.5.x | 持久层框架 |
| MySQL | 8.0 | 元数据库 |
| 字符集 | utf8mb4 | 支持中文和emoji |
| AES-256 | - | 密码加密 |

---

## 2. 数据库设计

### 2.1 表清单

PRS指标定义模块的表分为两类：

#### 2.1.1 知识库表清单（系统配置表）

**说明**：这些是PRS系统必须有的表，用于存储指标定义的配置元数据。表结构和字段名固定，由系统维护。

| 模块 | 表名 | 说明 | 必须字段 |
|------|------|------|----------|
| **1. 数据源接入** | | | |
| | data_source_config | 数据源配置表（密码AES-256加密） | source_code, source_type, host, port, username, password |
| **2. 维度定义** | | | |
| | dim_table_def | 维度表定义表 | table_code, table_name, source_id |
| | dim_field_def | 维度字段定义表 | table_code, field_code, field_name |
| | dimension_relation | 维度关联关系配置表 | relation_code, primary_table_code, related_table_code, join_order, join_strategy |
| **3. 事实表接入** | | | |
| | data_table_def | 事实表定义表 | table_code, table_name, source_id |
| | data_field_def | 事实表字段定义表 | table_code, field_code, field_name, field_usage_type, dimension_field_code |
| **4. 指标管理** | | | |
| | metric_base_info | 指标基础信息表 | metric_code, metric_level, metric_type, aggregation_type, time_range_config |
| | metric_component | 指标组成关系表（复合指标子指标配置） | metric_id, component_metric_id, component_alias, time_offset_type |
| | metric_dimension | 指标维度关系表 | metric_id, dim_field_code, dim_source |
| | metric_calc_result | 指标计算结果表 | metric_id, data_date, dimension_values, metric_value |
| | metric_version | 指标版本管理表 | metric_id, version_no, version_status |
| **5. 脚本管理** | | | |
| | metric_script | 指标计算脚本表（按层级存储SQL） | metric_level, script_content, script_hash |
| | metric_script_exec_log | 脚本执行日志表 | script_id, exec_date, exec_status, affected_rows |
| **6. 系统管理** | | | |
| | sys_user | 用户表 | username, password, is_enable |
| | sys_role | 角色表 | role_code, role_name |

> **📌 说明**：系统管理表（sys_user、sys_role）由PRS系统管理模块提供，不在本指标定义模块设计范围内。本模块仅依赖这些表进行权限验证，表结构定义请参考《PRS系统管理模块设计文档》。

**知识库表特点**：
- ✅ 表结构固定，由系统维护
- ✅ 存储指标定义的元数据和配置
- ✅ 部署在PRS系统的数据库中
- ✅ 通过ETL或API访问客制化表的数据

---

#### 2.1.2 客制化表清单（业务数据表）

**说明**：这些是业务系统的实际数据表，表名和字段名可能因项目而异。通过知识库表（dim_table_def、data_table_def）的配置进行管理，实现灵活接入。

| 分类 | 表名（示意） | 说明 | 配置方式 |
|------|-------------|------|----------|
| **维度表** | | | |
| | dim_date | 日期维度表（**系统默认，禁止删除和停用**） | 系统预配置 |
| | dim_currency | 币种维度表（**系统默认，禁止删除和停用**） | 系统预配置 |
| | dim_customer | 客户维度表（示意） | dim_table_def.table_name配置实际表名 |
| | dim_geography | 地理维度表（示意，省市区县） | dim_table_def.table_name配置实际表名 |
| | dim_product | 产品维度表（示意） | dim_table_def.table_name配置实际表名 |
| **事实表** | | | |
| | fact_balance | 余额明细表（示意，每日余额快照） | data_table_def.table_name配置实际表名 |
| | fact_income | 收入明细表（示意，每日交易明细） | data_table_def.table_name配置实际表名 |
| | fact_transaction | 交易明细表（示意） | data_table_def.table_name配置实际表名 |
| | exchange_rate | 汇率表（示意，存储汇率数据） | data_table_def.table_name配置实际表名 |

**客制化表特点**：
- ⚠️ 表名和字段名因项目而异，仅作示意
- ⚠️ 实际表名存储在`dim_table_def.table_name`和`data_table_def.table_name`中
- ⚠️ 存储在业务数据源中，通过`source_id`指定连接
- ⚠️ 字段映射关系存储在`dim_field_def`和`data_field_def`中
- ✅ **dim_date（日期维度）和 dim_currency（币种维度）为系统默认配置，禁止删除和停用**

**配置示例**：

```sql
-- 知识库表：配置维度表映射
INSERT INTO dim_table_def (table_code, table_name, source_id, ...)
VALUES ('dim01_cust', 'actual_customer_table', 'source_001', ...);

-- 知识库表：配置事实表映射
INSERT INTO data_table_def (table_code, table_name, source_id, ...)
VALUES ('fact_balance', 'prod_daily_balance_snapshot', 'source_001', ...);
```

**说明**：
- `table_code`：系统内部编码（固定，如'dim01_cust'）
- `table_name`：实际业务表名（可变，如'actual_customer_table'）
- `source_id`：数据源ID，指向data_source_config

---

### 2.2 表结构设计

#### 2.2.1 数据源配置表（data_source_config）

**说明**：存储数据库连接信息，密码使用AES-256加密

```sql
CREATE TABLE data_source_config (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    source_name         VARCHAR(100) NOT NULL COMMENT '数据源名称',
    source_code         VARCHAR(50) NOT NULL COMMENT '数据源编码（唯一）',
    source_type         VARCHAR(20) NOT NULL COMMENT '数据源类型：MYSQL/ORACLE/POSTGRESQL/SQLSERVER',
    host                VARCHAR(200) NOT NULL COMMENT '主机地址',
    port                INT         NOT NULL COMMENT '端口号',
    database_name       VARCHAR(100) NOT NULL COMMENT '数据库名',
    schema_name         VARCHAR(100) DEFAULT NULL COMMENT 'Schema名称（Oracle/PostgreSQL）',
    username            VARCHAR(100) NOT NULL COMMENT '用户名',
    password            VARCHAR(500) NOT NULL COMMENT '密码（AES-256加密）',
    connection_params   TEXT DEFAULT NULL COMMENT '连接参数（JSON）',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_source_code (source_code),
    INDEX idx_source_type (source_type),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据源配置表';
```

**字段数据来源**：

| 字段名 | 数据来源 | 说明 |
|--------|----------|------|
| source_name | 用户输入 | 数据源的显示名称，如"生产库-核心业务" |
| source_code | 用户输入/系统生成 | 数据源唯一标识，如`CORE_DB_001` |
| source_type | 用户选择 | 下拉选择：MySQL/Oracle/PostgreSQL/SQLServer |
| host | 用户输入 | IP地址或域名 |
| port | 用户输入 | 端口号，MySQL默认3306，Oracle默认1521 |
| database_name | 用户输入 | 数据库名/服务名 |
| username | 用户输入 | 数据库用户名 |
| password | 用户输入（加密存储） | 使用AES-256加密后存储 |

**密码加密规则**：
- 加密算法：AES-256-CBC
- 密钥：从配置中心获取（不硬编码）
- 存储：`AES_ENCRYPT(明文密码, 密钥)`
- 使用：`AES_DECRYPT(存储密码, 密钥)`

**测试连接API**：
```
POST /api/data-sources/test-connection
{
  "sourceType": "MYSQL",
  "host": "192.168.1.100",
  "port": 3306,
  "databaseName": "metric_db",
  "username": "readonly_user",
  "password": "明文密码"
}
```

---

#### 2.2.2 维度表定义表（dim_table_def）

**说明**：管理维度表的接入配置（元数据表，存储维度表的配置信息）

```sql
CREATE TABLE dim_table_def (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    table_code          VARCHAR(50) NOT NULL COMMENT '维度表编码（唯一，系统内部编码）',
    table_name          VARCHAR(100) NOT NULL COMMENT '维度表名称（存储在数据库中的实际表名）',
    table_name_cn       VARCHAR(100) DEFAULT NULL COMMENT '维度表中文名',
    source_id           BIGINT      NOT NULL COMMENT '数据源ID（关联data_source_config）',
    schema_name         VARCHAR(100) DEFAULT NULL COMMENT 'Schema名称',
    description         VARCHAR(500) DEFAULT NULL COMMENT '描述',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by          VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_table_code (table_code),
    INDEX idx_source_id (source_id),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度表定义表';
```

**字段数据来源**：

| 字段名 | 数据来源 | 说明 |
|--------|----------|------|
| table_code | 用户输入 | 维度表的唯一编码，如`dim_customer`、`dim_date`、`dim_geography` |
| table_name | 系统同步/用户输入 | 实际数据库中的表名，存储在配置表中，如`dim_customer` |
| source_id | 用户选择 | 关联data_source_config.id |

---

#### 2.2.3 维度字段定义表（dim_field_def）

**说明**：定义维度表的字段信息（元数据表）

```sql
CREATE TABLE dim_field_def (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    field_code          VARCHAR(50) NOT NULL COMMENT '维度字段编码（唯一）',
    field_name          VARCHAR(100) NOT NULL COMMENT '维度字段名称',
    table_code          VARCHAR(50) NOT NULL COMMENT '所属维度表编码（关联dim_table_def）',
    column_name         VARCHAR(100) NOT NULL COMMENT '实际表中的列名',
    data_type           VARCHAR(50) DEFAULT NULL COMMENT '数据类型',
    parent_field_code   VARCHAR(50) DEFAULT NULL COMMENT '父级维度字段编码（层级维度使用）',
    is_primary_date_dim TINYINT NOT NULL DEFAULT 0 COMMENT '是否为主日期维度：0-否，1-是（系统只预置一个主日期维度，用于增量过滤）',
    display_order       INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
    description         VARCHAR(500) DEFAULT NULL COMMENT '描述',
    is_enable           TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_field_code (field_code),
    INDEX idx_table_code (table_code),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度字段定义表';
```

**字段说明**：

| 字段名 | 说明 | 示例 |
|--------|------|------|
| parent_field_code | 父级维度编码：用于建立层级关系（如省→市→区） | dim04_province → dim04_city |

**示例数据**：

| table_code | field_code | field_name | column_name | parent_field_code |
|-----------|-----------|-----------|-------------|-------------------|
| **dim_customer** | | | | |
| dim_customer | dim01_custno | 客户号 | customer_no | NULL |
| dim_customer | dim01_custname | 客户名称 | customer_name | dim01_custno |
| dim_customer | dim01_custtype | 客户类型 | customer_type | dim01_custno |
| dim_customer | dim01_custlevel | 客户等级 | customer_level | dim01_custno |
| **dim_date** | | | | |
| dim_date | dim02_date | 业务日期 | data_date | NULL |
| dim_date | dim02_year | 年 | year | dim02_date |
| dim_date | dim02_month | 月 | month | dim02_date |
| dim_date | dim02_quarter | 季度 | quarter | dim02_date |
| **dim_geography** | | | | |
| dim_geography | dim04_province | 省份 | province | dim04_city |
| dim_geography | dim04_city | 城市 | city | dim04_district |
| dim_geography | dim04_district | 区县 | district | dim04_county |
| dim_geography | dim04_county | 县 | county | NULL |
| **dim_product** | | | | |
| dim_product | dim03_prodcode | 产品编码 | product_code | NULL |
| dim_product | dim03_prodname | 产品名称 | product_name | dim03_prodcode |
| dim_product | dim03_prodtype | 产品类型 | product_type | dim03_prodcode |
| **dim_currency** | | | | |
| dim_currency | dim05_currency_code | 币种代码 | currency_code | NULL |
| dim_currency | dim05_currency_name | 币种名称 | currency_name | dim05_currency_code |

**说明**：
- `dim_date`（日期维度）和 `dim_currency`（币种维度）为系统默认配置
- 禁止删除和停用这两个维度表

---

#### 2.2.4 维度关联关系配置表（dimension_relation）

**说明**：存储维度表之间的关联关系配置，用于维度脊柱SQL生成

**核心设计原则**：
1. **维度脊柱作为查询主表**：所有指标查询都应该 `FROM (SELECT ...) 维度脊柱DIM`，然后 `LEFT JOIN` 事实表
   > **重要**：维度脊柱DIM 是动态生成的子查询别名，不是物理表！
2. **JOIN顺序配置**：通过 `join_order` 字段定义JOIN执行顺序
3. **JOIN策略灵活**：支持 INNER_JOIN/LEFT_JOIN/CROSS_JOIN 三种策略

```sql
CREATE TABLE dimension_relation (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    relation_code       VARCHAR(50) NOT NULL COMMENT '关系编码（唯一标识）',
    relation_name       VARCHAR(100) NOT NULL COMMENT '关系名称',

    -- 主维度表（左表）
    primary_table_code   VARCHAR(50) NOT NULL COMMENT '主维度表编码',
    primary_key_field    VARCHAR(100) NOT NULL COMMENT '主维度表的关联字段',

    -- 关联维度表（右表）
    related_table_code   VARCHAR(50) NOT NULL COMMENT '关联维度表编码',
    related_key_field    VARCHAR(100) NOT NULL COMMENT '关联维度表的关联字段',

    -- 关联类型
    relation_type       VARCHAR(20) NOT NULL COMMENT '关联类型：FOREIGN_KEY-外键关联, HIERARCHY-层级关联, CROSS_JOIN-笛卡尔积',
    join_strategy       VARCHAR(20) NOT NULL COMMENT 'Join策略：INNER_JOIN, LEFT_JOIN, CROSS_JOIN',

    -- 维度顺序（核心字段！）
    join_order          INT         NOT NULL COMMENT 'JOIN顺序（从1开始，顺序执行）',

    -- 层级关系字段（如果是层级关联）
    hierarchy_level     INT         DEFAULT NULL COMMENT '层级级别（1,2,3,4...）',
    parent_field_code   VARCHAR(50) DEFAULT NULL COMMENT '父级字段编码（层级关联时使用）',

    -- 描述信息
    description         VARCHAR(500) DEFAULT NULL COMMENT '关联关系说明',
    is_enabled          TINYINT     DEFAULT 1 COMMENT '是否启用：0-禁用 1-启用',

    -- 审计字段
    created_by          VARCHAR(50)  DEFAULT NULL COMMENT '创建人',
    created_time        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by          VARCHAR(50)  DEFAULT NULL COMMENT '更新人',
    updated_time        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted         TINYINT      DEFAULT 0 COMMENT '是否删除：0-否 1-是',

    PRIMARY KEY (id),
    UNIQUE KEY uk_relation_code (relation_code),
    INDEX idx_join_order (join_order),
    INDEX idx_primary_table (primary_table_code),
    INDEX idx_related_table (related_table_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度关联关系配置表';
```

**字段说明**：

| 字段名 | 说明 | 示例 |
|--------|------|------|
| relation_code | 关系唯一编码 | `rel_date_cust`, `rel_cust_geo` |
| primary_table_code | 主维度表编码 | `dim_date`, `dim_customer` |
| related_table_code | 关联维度表编码 | `dim_customer`, `dim_geography` |
| join_order | JOIN执行顺序 | `1`, `2`, `3` |
| join_strategy | JOIN策略 | `CROSS_JOIN`, `INNER_JOIN`, `LEFT_JOIN` |
| relation_type | 关联类型 | `FOREIGN_KEY`, `HIERARCHY`, `CROSS_JOIN` |

**关联类型与JOIN策略说明**：

| 关联类型 (relation_type) | 说明 | JOIN策略 (join_strategy) | 适用场景 |
|------------------------|------|------------------------|---------|
| **CROSS_JOIN** | 笛卡尔积 | CROSS_JOIN | 时间×实体维度（日期×客户） |
| **FOREIGN_KEY** | 外键关联 | INNER_JOIN / LEFT_JOIN | 客户→地理、客户→行业 |
| **HIERARCHY** | 层级关联 | INNER_JOIN | 行业L1→L2→L3、省→市→区 |

**配置示例数据（客户维度主题）**：

```sql
-- 1. 日期 × 客户（CROSS JOIN，产生完整组合）
INSERT INTO dimension_relation (relation_code, relation_name,
    primary_table_code, primary_key_field,
    related_table_code, related_key_field,
    relation_type, join_strategy, join_order, description)
VALUES (
    'spine_date_cust', '日期-客户笛卡尔积',
    'dim_date', 'data_date',
    'dim_customer', 'customer_no',
    'CROSS_JOIN', 'CROSS_JOIN', 1,
    '日期维度与客户维度做笛卡尔积，生成所有日期-客户组合'
);

-- 2. 客户 → 地理（INNER JOIN，客户必须有地理信息）
INSERT INTO dimension_relation (relation_code, relation_name,
    primary_table_code, primary_key_field,
    related_table_code, related_key_field,
    relation_type, join_strategy, join_order, description)
VALUES (
    'spine_cust_geo', '客户-地理内连接',
    'dim_customer', 'geography_key',
    'dim_geography', 'geography_key',
    'FOREIGN_KEY', 'INNER_JOIN', 2,
    '客户维度内连接到地理维度，客户必须有地理信息'
);

-- 3. 客户 → 行业（INNER JOIN，客户必须有行业信息）
INSERT INTO dimension_relation (relation_code, relation_name,
    primary_table_code, primary_key_field,
    related_table_code, related_key_field,
    relation_type, join_strategy, join_order, description)
VALUES (
    'spine_cust_ind', '客户-行业内连接',
    'dim_customer', 'industry_key',
    'dim_industry', 'industry_key',
    'FOREIGN_KEY', 'INNER_JOIN', 3,
    '客户维度内连接到行业维度，客户必须有行业信息'
);
```

> **📌 完整的参数化实现**：维度脊柱SQL生成的完整算法实现请参考**第3.2.1节"维度表配置与数据表关系"**，其中包含：
> - 基于配置表的动态SQL生成算法（generateDimensionSpineSQL方法）
> - 参数化设计原则（避免硬编码）
> - JOIN策略和JOIN顺序的配置化实现
> - 性能优化说明（增量过滤、维度脊柱作为主表的设计原则）

---
 * 根据维度关联关系配置，按join_order顺序生成脊柱SQL
 * 算法完全遵循参数化设计原则
 */
public String generateSpineSql(String etlDate) {
    // 1. 从dimension_relation配置表查询启用的关联关系
    List<DimensionRelation> relations = dimensionRelationMapper.selectEnabledRelations();
    if (relationDIM.isEmpty()) {
        throw new BusinessException("未找到启用的维度关联关系配置");
    }

    // 2. 按join_order排序
    relationDIM.sort(Comparator.comparing(DimensionRelation::getJoinOrder));

    // 3. 检查是否包含时间维度
    String dateFieldCode = getDateDimensionFieldCode();
    boolean hasDateDim = relationDIM.stream()
        .anyMatch(r -> involvesDateField(r, dateFieldCode));
    if (!hasDateDim) {
        throw new BusinessException("维度脊柱必须包含时间维度（" + dateFieldCode + "），用于增量过滤");
    }

    StringBuilder sql = new StringBuilder();
    sql.append("SELECT DISTINCT\n");

    // 4. 获取所有涉及的维度表
    Set<String> involvedTables = new LinkedHashSet<>();
    for (DimensionRelation relation : relations) {
        involvedTableDIM.add(relation.getPrimaryTableCode());
        involvedTableDIM.add(relation.getRelatedTableCode());
    }

    // 5. 生成SELECT子句（通过field_code映射到column_name）
    List<String> selectItems = new ArrayList<>();
    for (String tableCode : involvedTables) {
        // 参数化设计：查询dim_table_def获取实际表名
        String actualTableName = dimTableDefMapper.getActualTableName(tableCode);
        String tableAlias = getTableAlias(tableCode);

        // 参数化设计：从dim_field_def获取该表的所有字段
        List<DimField> fields = dimFieldDefMapper.getEnabledFieldsByTableCode(tableCode);
        for (DimField field : fields) {
            selectItemDIM.add(String.format("  %DIM.%s", tableAlias, field.getColumnName()));
        }
    }
    sql.append(String.join(",\n", selectItems)).append("\n");

    // 6. FROM第一个表（使用table_name，不是table_code！）
    DimensionRelation firstRelation = relationDIM.get(0);
    String firstTableName = dimTableDefMapper.getActualTableName(firstRelation.getPrimaryTableCode());
    String firstAlias = getTableAlias(firstRelation.getPrimaryTableCode());
    sql.append("FROM ").append(firstTableName).append(" ").append(firstAlias).append("\n");

    // 7. 按顺序JOIN其他表（完全参数化）
    for (DimensionRelation relation : relations) {
        String relatedTableName = dimTableDefMapper.getActualTableName(relation.getRelatedTableCode());
        String relatedAlias = getTableAlias(relation.getRelatedTableCode());
        String primaryAlias = getTableAlias(relation.getPrimaryTableCode());

        if ("CROSS_JOIN".equals(relation.getJoinStrategy())) {
            sql.append("CROSS JOIN ")
                .append(relatedTableName).append(" ")
                .append(relatedAlias).append("\n");

        } else if ("INNER_JOIN".equals(relation.getJoinStrategy())) {
            sql.append("INNER JOIN ")
                .append(relatedTableName).append(" ")
                .append(relatedAlias).append("\n");
            sql.append("    ON ")
                .append(primaryAlias).append(".")
                .append(relation.getPrimaryKeyField()).append(" = ")
                .append(relatedAlias).append(".")
                .append(relation.getRelatedKeyField()).append("\n");

        } else if ("LEFT_JOIN".equals(relation.getJoinStrategy())) {
            sql.append("LEFT JOIN ")
                .append(relatedTableName).append(" ")
                .append(relatedAlias).append("\n");
            sql.append("    ON ")
                .append(primaryAlias).append(".")
                .append(relation.getPrimaryKeyField()).append(" = ")
                .append(relatedAlias).append(".")
                .append(relation.getRelatedKeyField()).append("\n");
        }
    }

    // 8. WHERE子句（时间维度增量过滤）
    // 通过dim_field_def查询时间字段的实际表名和列名
    DimField dateField = dimFieldDefMapper.getDateDimensionField();
    String dateTableName = dimTableDefMapper.getActualTableName(dateField.getTableCode());
    String dateTableAlias = getTableAlias(dateField.getTableCode());
    sql.append("WHERE ")
        .append(dateTableAlias).append(".")
        .append(dateField.getColumnName())
        .append(" = '")
        .append(etlDate)
        .append("'\n");

    return sql.toString();
}

/**
 * 判断关联关系是否涉及时间维度字段
 */
private boolean involvesDateField(DimensionRelation relation, String dateFieldCode) {
    // 通过dim_field_def查询该字段属于哪个表
    DimField dateField = dimFieldDefMapper.selectByFieldCode(dateFieldCode);
    return relation.getPrimaryTableCode().equals(dateField.getTableCode())
        || relation.getRelatedTableCode().equals(dateField.getTableCode());
}

/**
 * 获取表别名（可配置化，支持动态表别名）
 */
private String getTableAlias(String tableCode) {
    // 可从配置表读取，或使用动态生成规则
    // 这里使用简单规则：取表编码的第一个字母作为别名
    if (tableCode.startsWith("dim_")) {
        String suffix = tableCode.substring(4);  // 去掉"dim_"前缀
        return suffix.substring(0, 1).toLowerCase();  // 取第一个字母
    }
    return "t";
}

/**
 * 获取日期维度字段（从配置表动态查询，不硬编码）
 */
private String getDateDimensionFieldCode() {
    return dimFieldDefMapper.getDateDimensionFieldCode();
}
```

**关键改进点**：

| 改进点 | 之前 | 现在 |
|---------|-------|------|
| **表名映射** | 直接使用 `table_code` | 通过 `dim_table_def` 查询 `table_name` |
| **字段获取** | 硬编码字段名 | 通过 `dim_field_def` 动态查询所有字段 |
| **表别名** | 硬编码switch | 动态生成规则 |
| **时间字段** | 硬编码 | 通过 `dim_field_def` 动态查询 |

**生成的SQL示例**（假设配置如下）：

```sql
-- 配置：日期(1,CROSS) → 客户(2,INNER) → 地理(3,INNER) → 行业(4,INNER)

SELECT DISTINCT
  d.data_date,
  d.year,
  d.month,
  c.customer_no,
  c.customer_name,
  g.geography_key,
  g.province,
  g.city,
  i.industry_key,
  i.industry_l1,
  i.industry_l2
FROM dim_date d
CROSS JOIN dim_customer c
INNER JOIN dim_geography g
  ON c.geography_key = g.geography_key
INNER JOIN dim_industry i
  ON c.industry_key = i.industry_key
WHERE d.data_date = '2024-01-31'
```

**注意**：上述SQL中的表名（dim_date, dim_customer等）是通过查询 `dim_table_def.table_name` 获取的实际表名，字段名也是通过查询 `dim_field_def.column_name` 获取的实际列名。
```

---

### 维度脊柱DIM 的正确理解（重要！）

**核心概念**：`维度脊柱DIM` 是动态生成的 SQL 子查询片段，**不是物理表**！

#### 正确的使用方式

```sql
-- ✅ 正确：维度脊柱DIM 是动态子查询
SELECT
    DIM.customer_name,
    DIM.province,
    SUM(f.balance_amount) AS total_balance
FROM (
    -- 这个子查询就是 维度脊柱DIM（动态生成！）
    SELECT DISTINCT
        d.data_date,
        c.customer_no,
        c.customer_name,
        g.province,
        g.city
    FROM dim_date d
    CROSS JOIN dim_customer c
    INNER JOIN dim_geography g
        ON c.geography_key = g.geography_key
    WHERE d.data_date = '${etl_date}'
) DIM  -- 维度脊柱

LEFT JOIN fact_balance f
    ON DIMcustomer_no = f.customer_no
    AND DIMdata_date = f.data_date
GROUP BY DIM.customer_name, DIM.province;
```

#### 设计原则

| 原则 | 说明 | 实现方式 |
|--------|------|----------|
| **动态生成** | 每次执行时动态生成，不预存 | 根据dimension_relation配置生成SQL |
| **子查询封装** | 作为FROM子查询使用 | `FROM (SELECT ...) 维度脊柱DIM` |
| **增量过滤** | WHERE条件中包含时间维度 | `WHERE d.data_date = '${etl_date}'` |
| **配置驱动** | JOIN关系由配置表决定 | 从dimension_relation读取并生成 |

#### 生成的伪代码

```java
/**
 * 生成包含维度脊柱的完整SQL
 */
public String generateMetricSQL(String metricId, String etlDate) {
    // 1. 生成dimension_spine子查询（动态生成）
    String spineSql = generateDimensionSpineSQL(metricId, etlDate);

    // 2. 生成完整SQL，spine作为子查询
    StringBuilder fullSql = new StringBuilder();
    fullSql.append("SELECT\n");
    fullSql.append("  DIM.customer_name,\n");
    fullSql.append("  DIM.province,\n");
    fullSql.append("  SUM(f.balance_amount) AS total_balance\n");
    fullSql.append("FROM (\n");
    fullSql.append(spineSql).append("\n) DIM\n");
    fullSql.append("LEFT JOIN fact_balance f\n");
    fullSql.append("  ON DIMcustomer_no = f.customer_no\n");
    fullSql.append("  AND DIMdata_date = f.data_date\n");
    fullSql.append("GROUP BY DIM.customer_name, DIM.province");

    return fullSql.toString();
}

/**
 * 生成维度脊柱子查询
 */
public String generateDimensionSpineSQL(String metricId, String etlDate) {
    // 从dimension_relation配置查询关联关系
    List<DimensionRelation> relations = dimensionRelationMapper.selectByMetric(metricId);

    // 基于配置动态生成JOIN关系
    StringBuilder spineSql = new StringBuilder();
    spineSql.append("SELECT DISTINCT\n");

    // ... 生成SELECT、FROM、JOIN、WHERE子句

    return spineSql.toString();
}
```


✅ **正确**：维度脊柱DIM 是动态SQL片段，每次执行时生成
```sql
-- 正确理解！
FROM (
    SELECT ... FROM dim_date ... WHERE ...
) DIM
```

**关键区别**：
- 物理表：需要预先创建、存储数据、占用存储空间
- 动态子查询：实时生成、无需存储、基于配置灵活变化

---

**生成的SQL示例（基于上述配置）**：

```sql
SELECT
    d.data_date as date_key,
    c.customer_no,
    c.customer_name,
    g.geography_key,
    g.province,
    g.city,
    i.industry_key,
    i.industry_l1,
    i.industry_l2
FROM dim_date d
CROSS JOIN dim_customer c
INNER JOIN dim_geography g ON c.geography_key = g.geography_key
INNER JOIN dim_industry i ON c.industry_key = i.industry_key
```

**执行顺序**：
1. `dim_date × dim_customer CROSS JOIN` → 产生所有日期-客户组合
2. `INNER JOIN dim_geography` → 过滤掉没有地理信息的客户
3. `INNER JOIN dim_industry` → 过滤掉没有行业信息的客户

**维度脊柱作为主表的标准查询模式**：

```sql
-- ✅ 正确：维度脊柱DIM 作为子查询（动态生成）
SELECT
    DIM.customer_name,
    DIM.province,
    DIM.industry_l1,
    SUM(f.balance_amount) AS total_balance
FROM (
    -- 维度脊柱DIM 是这里动态生成的子查询
    SELECT DISTINCT
        d.data_date as date_key,
        c.customer_no,
        c.customer_name,
        g.province,
        g.city,
        i.industry_l1
    FROM dim_date d
    CROSS JOIN dim_customer c
    INNER JOIN dim_geography g
        ON c.geography_key = g.geography_key
    INNER JOIN dim_industry i
        ON c.industry_key = i.industry_key
    WHERE d.data_date = '2026-01-15'
) DIM  -- 维度脊柱

LEFT JOIN fact_balance f
    ON DIM.date_key = f.data_date
    AND DIM.customer_no = f.customer_no
WHERE DIM.province = '广东省'
  AND DIM.industry_l1 = '金融业'
GROUP BY DIM.customer_name, DIM.province, DIM.industry_l1;


```

**原因**：
- 维度脊柱提供所有可能的维度组合（通过子查询动态生成）
- 事实表只是维度上的数据值
- 典型的"先有维度，再有数据"的BI设计模式
- **维度脊柱DIM 不是物理表，是动态生成的子查询**

**关键规则总结**：

| 规则 | 说明 |
|------|------|
| 规则1 | 维度脊柱永远是查询的主表（FROM），事实表是LEFT JOIN的表 |
| 规则2 | join_order决定维度在SQL中的JOIN顺序 |
| 规则3 | CROSS_JOIN用于时间×实体维度，保证完整性 |
| 规则4 | INNER_JOIN用于强关联维度（必须有值） |
| 规则5 | LEFT_JOIN用于弱关联维度（允许缺失） |
| 规则6 | 主维度表（客户/产品）应该在关联维度（地理/行业）之前 |

---
#### 2.2.6 汇率表（exchange_rate）

**说明**：存储不同币种之间的汇率数据，用于币种折算

**系统定位**：
1. **系统预置表**：与`dim_date`、`dim_currency`类似，是系统预置的基础表
2. **不在data_table_def中配置**：不需要在事实表接入模块中配置
3. **独立管理**：有独立的数据更新机制

**表结构**：

```sql
-- 实际表：exchange_rate（存储在业务数据源中）
CREATE TABLE exchange_rate (
    id              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    data_date       DATE        NOT NULL COMMENT '汇率日期',
    source_currency VARCHAR(20) NOT NULL COMMENT '源币种（USD/CNY/EUR等）',
    target_currency VARCHAR(20) NOT NULL COMMENT '目标币种（USD/CNY/EUR等）',
    exchange_rate   DECIMAL(18,6) NOT NULL COMMENT '汇率',
    rate_type       VARCHAR(20) DEFAULT NULL COMMENT '汇率类型：MIDDLE-中间价/BID-买入价/ASK-卖出价',
    data_source     VARCHAR(50) DEFAULT NULL COMMENT '数据来源',
    created_time    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_date_currency (data_date, source_currency, target_currency),
    INDEX idx_data_date (data_date),
    INDEX idx_source_currency (source_currency),
    INDEX idx_target_currency (target_currency)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汇率表';
```

**字段说明**：

| 字段名 | 说明 | 示例值 |
|--------|------|--------|
| data_date | 汇率日期 | `2024-02-15` |
| source_currency | 源币种 | `USD` |
| target_currency | 目标币种 | `CNY` |
| exchange_rate | 汇率（1单位源币种=X单位目标币种） | `7.198000`（1美元=7.198人民币） |
| rate_type | 汇率类型 | `MIDDLE`（中间价） |
| data_source | 数据来源 | `PBOC`（中国人民银行） |

**数据更新机制**：

系统定期从外部汇率数据源（如中国人民银行、外汇管理局）同步汇率数据。

**使用方式**：

在币种折算SQL中JOIN该表获取汇率：

```sql
-- 示例：将各币种净利润折算为USD
SELECT
    M.metric_value / E.exchange_rate AS metric_value_usd,
    E.exchange_rate,
    'USD' AS target_currency
FROM metric_calc_result M
LEFT JOIN exchange_rate E
    ON E.data_date = LAST_DAY(DATE_ADD(M.data_date, INTERVAL -1 MONTH))
    AND E.source_currency = JSON_UNQUOTE(JSON_EXTRACT(M.dimension_values, '$.currency_code'))
    AND E.target_currency = 'USD'
WHERE M.metric_id = #{metricId}
  AND M.data_date = #{etlDate};
```

**配置说明**：

汇率表需要在data_table_def中配置为事实表，相关字段配置为：
- data_date、source_currency、target_currency → 维度类型（DIMENSION）
- exchange_rate → 度量类型（METRIC）

---


---

#### 2.2.7 事实表字段定义表（data_field_def）

**说明**：管理事实表字段的配置（维度/度量分类）

```sql
CREATE TABLE data_field_def (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    table_code              VARCHAR(50) NOT NULL COMMENT '事实表编码',
    field_code              VARCHAR(50)  NOT NULL COMMENT '字段编码（系统内部编码）',
    column_name             VARCHAR(100) NOT NULL COMMENT '实际列名',
    field_alias             VARCHAR(100) DEFAULT NULL COMMENT '字段别名/中文名',
    field_type              VARCHAR(50) NOT NULL COMMENT '字段数据类型',
    field_length            INT DEFAULT NULL COMMENT '字段长度',
    is_nullable             TINYINT NOT NULL DEFAULT 1 COMMENT '是否可空',
    field_usage_type        VARCHAR(20) NOT NULL COMMENT '字段用途：DIMENSION-维度，METRIC-度量',
    -- 维度字段相关配置
    dimension_field_code    VARCHAR(50) DEFAULT NULL COMMENT '维度字段编码（关联dim_field_def）',
    is_dimension_key        TINYINT NOT NULL DEFAULT 0 COMMENT '是否为维度键',
    join_condition          VARCHAR(200) DEFAULT NULL COMMENT 'JOIN条件',
    -- 度量字段相关配置（仅标记，不设置聚合函数）
    field_desc              VARCHAR(500) DEFAULT NULL COMMENT '字段描述',
    display_order           INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
    is_enable               TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    created_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_table_field (table_code, field_code),
    INDEX idx_table_code (table_code),
    INDEX idx_field_usage_type (field_usage_type),
    INDEX idx_dimension_field_code (dimension_field_code),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='事实表字段定义表';
```

**字段说明**：
- `field_code`：系统内部编码（如fact01_balance），用于系统逻辑处理
- `column_name`：实际表的列名（如balance_amount），用于SQL生成
- 设计原则：与dim_field_def表保持一致（field_code + column_name）

**示例数据**：

| table_code | field_code | column_name | field_usage_type | dimension_field_code | 说明 |
|-----------|------------|-------------|------------------|---------------------|------|
| fact_balance | fact01_custno | customer_no | DIMENSION | dim01_custno | 维度字段，绑定到客户维度 |
| fact_balance | fact02_date | data_date | DIMENSION | dim02_date | 维度字段，绑定到日期维度 |
| fact_balance | fact01_balance | balance_amount | METRIC | NULL | 度量字段（聚合函数在基础指标定义时选择） |

**重要说明**：
- **维度字段**：需要绑定到公共维度（`dimension_field_code`）
- **度量字段**：仅标记为METRIC类型，**聚合函数在定义基础指标时选择**

---

#### 2.2.8 指标基础信息表（metric_base_info）

**说明**：存储指标的基础信息，基础指标（L0）包含事实表和度量字段信息

```sql
CREATE TABLE metric_base_info (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    metric_code             VARCHAR(50) NOT NULL COMMENT '指标编码（唯一）',
    metric_name             VARCHAR(100) NOT NULL COMMENT '指标名称',
    metric_level            TINYINT     NOT NULL COMMENT '指标层级：0-L0基础指标，1-L1复合指标，2-L2复合指标，3-L3复合指标',
    metric_type             VARCHAR(20) NOT NULL COMMENT '指标类型：ATOMIC-原子指标，DERIVED-衍生指标',
    -- 基础指标专用字段（metric_level=0时使用）
    fact_table_code         VARCHAR(50) DEFAULT NULL COMMENT '事实表编码（关联data_table_def）',
    metric_field_code       VARCHAR(50) DEFAULT NULL COMMENT '度量字段编码（来自data_field_def.field_code）',
    aggregation_type        VARCHAR(50) DEFAULT NULL COMMENT '聚合函数：SUM/AVG/COUNT/MIN/MAX/SUM_DIV_MONTH_DAYS/SUM_DIV_YEAR_DAYS等',
    aggregation_params      TEXT DEFAULT NULL COMMENT '聚合函数参数（JSON格式，如{"days":7}）',
    aggregation_formula     TEXT DEFAULT NULL COMMENT '自定义聚合公式（SQL片段）',
    time_range_config       TEXT DEFAULT NULL COMMENT '时间范围配置（JSON格式）',
    -- 复合指标专用字段（metric_level≥1时使用）
    formula_expression      TEXT DEFAULT NULL COMMENT '公式表达式',
    -- 通用字段
    metric_unit             VARCHAR(20) DEFAULT NULL COMMENT '指标单位',
    data_date_type          VARCHAR(20) DEFAULT NULL COMMENT '数据日期类型：DAY/MONTH/YEAR',
    description             VARCHAR(500) DEFAULT NULL COMMENT '描述',
    is_enable               TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    created_by              VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by              VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    updated_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_metric_code (metric_code),
    INDEX idx_metric_level (metric_level),
    INDEX idx_fact_table_code (fact_table_code),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标基础信息表';
```

**字段说明**：

| 字段 | 适用层级 | 说明 |
|------|---------|------|
| fact_table_code | L0基础指标 | 关联data_table_def.table_code |
| metric_field_code | L0基础指标 | 事实表中的度量字段名 |
| aggregation_type | L0基础指标 | SUM/AVG/COUNT/MIN/MAX（在定义基础指标时选择） |
| aggregation_params | L0基础指标 | 聚合函数参数（JSON格式），用于SUM_DIV_DAYS等需要参数的函数 |
| aggregation_formula | L0基础指标 | 自定义聚合公式（SQL片段），用于复杂计算场景 |
| time_range_config | L0基础指标 | 时间范围配置（JSON格式），用于筛选数据时间范围 |
| formula_expression | L1+复合指标 | 公式表达式 |

**aggregation_params 使用说明**：

该字段用于存储聚合函数的参数，以JSON格式存储。

**完整聚合函数参数说明表**：

| 聚合函数类型 | 是否需要参数 | 参数字段 | 说明 | 配置示例 |
|------------|------------|---------|------|---------|
| **基础聚合函数** ||||||
| SUM | ❌ 否 | - | 求和 | `null` 或 `{}` |
| AVG | ❌ 否 | - | 平均值 | `null` 或 `{}` |
| COUNT | ❌ 否 | - | 计数 | `null` 或 `{}` |
| MIN | ❌ 否 | - | 最小值 | `null` 或 `{}` |
| MAX | ❌ 否 | - | 最大值 | `null` 或 `{}` |
| **时间窗口聚合函数** ||||||
| SUM_DIV_MONTH_DAYS | ❌ 否 | - | 月日均（自动从etl_date计算当月天数） | `null` 或 `{}` |
| SUM_DIV_YEAR_DAYS | ❌ 否 | - | 年日均（自动从etl_date计算当年天数） | `null` 或 `{}` |
| SUM_DIV_MONTH_BEGIN | ❌ 否 | - | 月初至今日均（自动计算天数） | `null` 或 `{}` |
| SUM_DIV_YEAR_BEGIN | ❌ 否 | - | 年初至今日均（自动计算天数） | `null` 或 `{}` |
| SUM_DIV_DAYS | ✅ 是 | `days` | 按N天平均 | `{"days": 7}` |
| **自定义聚合** ||||||
| CUSTOM | ❌ 否 | - | 使用aggregation_formula字段自定义 | `null` 或 `{}` |

**配置示例**：

```json
// 示例1：SUM_DIV_DAYS（需要参数）
{
  "days": 7
}

// 示例2：SUM（不需要参数）
{}

// 示例3：空值（等同于不需要参数）
null
```

**SQL生成示例**：

```sql
-- 聚合函数：SUM_DIV_DAYS
-- aggregation_params: {"days": 7}
-- 生成的SQL：
SELECT
  ...,
  (SUM(balance_amount) / 7) AS metric_value
FROM fact_balance
WHERE data_date BETWEEN DATE_SUB('${etl_date}', INTERVAL 6 DAY) AND '${etl_date}'
GROUP BY ...;

-- 聚合函数：SUM_DIV_MONTH_DAYS（不需要参数）
-- aggregation_params: {} 或 null
-- 生成的SQL：
SELECT
  ...,
  (SUM(balance_amount) / DAY(LAST_DAY('${etl_date}'))) AS metric_value
FROM fact_balance
WHERE data_date >= DATE_FORMAT('${etl_date}', '%Y-%m-01')
  AND data_date <= LAST_DAY('${etl_date}')
GROUP BY ...;

-- 聚合函数：SUM（不需要参数）
-- aggregation_params: {} 或 null
-- 生成的SQL：
SELECT
  ...,
  SUM(balance_amount) AS metric_value
FROM fact_balance
WHERE data_date = '${etl_date}'
GROUP BY ...;
```

**注意事项**：

1. **参数格式**：必须是有效的JSON格式
2. **参数校验**：系统会根据`aggregation_type`校验`aggregation_params`是否包含必需参数
3. **默认值**：不需要参数的聚合函数，该字段可为`null`或空JSON对象`{}`
4. **参数传递**：SQL生成时会从JSON中提取参数值并拼接到SQL中

**错误示例**：

```json
// ❌ 错误：SUM_DIV_DAYS缺少days参数
{}

// ❌ 错误：JSON格式错误
{days: 7}  // 缺少引号

// ❌ 错误：SUM_DIV_DAYS的days不是数字
{"days": "seven"}
```
FROM fact_balance
WHERE data_date BETWEEN DATE_SUB('${etl_date}', INTERVAL 6 DAY) AND '${etl_date}'
GROUP BY ...;
```

---

**aggregation_formula 使用说明**：

该字段用于存储自定义的聚合公式（SQL片段），适用于复杂计算场景。

**适用场景**：
- 需要多行计算的指标（如移动平均）
- 需要条件判断的聚合（如加权平均）
- 需要窗口函数的场景（如排名、累计求和）
- 其他标准聚合函数无法满足的场景

**配置示例**：

```sql
-- 示例1：3日移动平均
aggregation_formula = "AVG(metric_value) OVER (ORDER BY data_date ROWS BETWEEN 2 PRECEDING AND CURRENT ROW)"

-- 示例2：条件加权平均
aggregation_formula = "SUM(CASE WHEN amount > 0 THEN amount * weight ELSE 0 END) / NULLIF(SUM(CASE WHEN amount > 0 THEN weight ELSE 0 END), 0)"

-- 示例3：累计求和
aggregation_formula = "SUM(metric_value) OVER (ORDER BY data_date ROWS UNBOUNDED PRECEDING)"
```

**SQL生成示例**：

```sql
-- 自定义公式：3日移动平均
-- aggregation_formula: AVG(metric_value) OVER (ORDER BY data_date ROWS BETWEEN 2 PRECEDING AND CURRENT ROW)
-- 生成的SQL：
SELECT
  data_date,
  customer_no,
  AVG(balance_amount) OVER (
    PARTITION BY customer_no
    ORDER BY data_date
    ROWS BETWEEN 2 PRECEDING AND CURRENT ROW
  ) AS metric_value
FROM fact_balance
WHERE data_date BETWEEN DATE_SUB('${etl_date}', INTERVAL 6 DAY) AND '${etl_date}';
```

**注意事项**：
1. 使用 `aggregation_formula` 时，SQL片段会替换默认的聚合函数部分
2. SQL片段中可以使用字段名、常量、函数等
3. 复杂公式建议在预览SQL后验证正确性
4. 窗口函数需要数据库支持（MySQL 8.0+、Oracle、PostgreSQL等）

---

**基础指标时间范围配置说明**：

`time_range_config` 字段用于配置基础指标的数据时间范围，只影响该基础指标的数据筛选。

**配置示例**：

| 指标名称 | time_range_config | 说明 |
|---------|-------------------|------|
| 本年至今营业收入 | `{"range_type": "YEAR_TO_DATE"}` | 统计从年初到当前ETL日期的营业收入 |
| 月日均存款余额 | `{"range_type": "LAST_FULL_MONTH"}` | 统计上月整月的日均存款余额 |
| 7日平均交易额 | `{"range_type": "LAST_N_DAYS", "days": 7}` | 统计最近7天的平均交易额 |

**生成SQL时的影响**：

```sql
-- 指标：本年至今营业收入
-- time_range_config: {"range_type": "YEAR_TO_DATE"}
-- etl_date: '2024-02-15'

-- 生成的WHERE子句：
WHERE data_date >= DATE_FORMAT('2024-02-15', '%Y-01-01')  -- 当年第一天
  AND data_date <= '2024-02-15'                          -- ETL日期

-- 结果：只统计2024-01-01 到 2024-02-15 的营业收入
```

---

**基础指标与复合指标时间配置的关系**：

**重要说明**：基础指标和复合指标的时间配置**完全独立，互不干扰，不叠加**。

**1. 基础指标的时间配置**（`time_range_config`）：

**作用**：定义基础指标本身的数据时间范围

**示例**：
```
基础指标：本年至今营业收入
time_range_config: {"range_type": "YEAR_TO_DATE"}

生成SQL：
SELECT SUM(income_amount) AS 本年至今营业收入
FROM fact_income
WHERE data_date >= DATE_FORMAT('${etl_date}', '%Y-01-01')
  AND data_date <= '${etl_date}'
```

**2. 复合指标的时间偏移**（`metric_component.time_offset_type`）：

**作用**：定义子指标在复合指标中的时间偏移

**示例**：
```
复合指标：营业收入增长率
公式：(本年营业收入 / 上年末营业收入) - 1

子指标1：本年至今营业收入
time_offset_type: CURRENT（使用当前ETL日期）

子指标2：本年至今营业收入
time_offset_type: LAST_YEAR_END（偏移到上年末）

生成SQL：
SELECT
  (M1.本年至今营业收入 / M2.本年至今营业收入 - 1) AS 营业收入增长率
FROM (
  -- 子指标1：当前年份的本年至今营业收入
  SELECT SUM(income_amount) AS 本年至今营业收入
  FROM fact_income
  WHERE data_date >= DATE_FORMAT('${etl_date}', '%Y-01-01')
    AND data_date <= '${etl_date}'
) M1
CROSS JOIN (
  -- 子指标2：上年末的本年至今营业收入（时间偏移）
  SELECT SUM(income_amount) AS 本年至今营业收入
  FROM fact_income
  WHERE data_date >= DATE_FORMAT(DATE_ADD('${etl_date}', INTERVAL -1 YEAR), '%Y-01-01')
    AND data_date <= DATE_FORMAT(DATE_ADD('${etl_date}', INTERVAL -1 YEAR), '%Y-12-31')
) M2
```

**3. 两者关系说明**：

| 配置项 | 所属层级 | 作用范围 | 是否叠加 |
|--------|---------|---------|---------|
| `time_range_config` | 基础指标 | 定义基础指标本身的数据范围 | 否 |
| `time_offset_type` | 复合指标子组件 | 定义子指标在复合公式中的时间偏移 | 否 |

**核心原则**：
- `time_range_config` 定义基础指标**是什么**（如本年至今的数据）
- `time_offset_type` 定义复合指标使用**哪个时间点**的基础指标（如当前、上月、上年末）
- **两者完全不叠加**，各司其职

**4. 常见误区**：

❌ **错误理解**：基础指标配置了"本年至今"，复合指标又配置了"上月"，最终是"本年至今的上月"？

✅ **正确理解**：
- 基础指标A：本年至今营业收入（统计年初到当前）
- 复合指标使用子指标A时选择"上月"偏移：
  - 实际使用的是"上年的本年至今营业收入"
  - 即上一年年初到上一年末的数据

---

**基础指标示例**：

| metric_code | metric_name | metric_level | fact_table_code | metric_field_code | aggregation_type |
|-----------|-----------|-------------|-----------------|-------------------|------------------|
| DAILY_BALANCE_AVG | 日均存款余额 | 0 | fact_balance | balance_amount | SUM |
| INCOME_TOTAL | 总收入 | 0 | fact_income | income_amount | SUM |

---

#### 2.2.9 指标组成关系表（metric_component）

**说明**：存储复合指标的子指标配置（别名、时间偏移、币种折算等）

```sql
CREATE TABLE metric_component (
    id                      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    metric_id               BIGINT      NOT NULL COMMENT '父指标ID（关联metric_base_info）',
    component_metric_id     BIGINT      NOT NULL COMMENT '子指标ID（关联metric_base_info）',
    component_alias         VARCHAR(100) NOT NULL COMMENT '子指标在公式中的显示别名（用户可自定义，默认为子指标的metric_name）',
    -- 时间偏移配置
    time_offset_type        VARCHAR(20) DEFAULT NULL COMMENT '时间偏移类型：CURRENT-当月/LAST_MONTH-上月/LAST_MONTH_END-上月末/LAST_YEAR_END-上年末等',
    time_offset_value       INT NOT NULL DEFAULT 0 COMMENT '时间偏移值（月数）',
    -- 币种折算配置
    currency_conversion     TINYINT NOT NULL DEFAULT 0 COMMENT '是否币种折算：0-不折算，1-折算',
    target_currency         VARCHAR(20) DEFAULT NULL COMMENT '目标币种（USD/CNY/EUR等）',
    exchange_rate_date_type VARCHAR(20) DEFAULT NULL COMMENT '汇率日期类型：CURRENT/LAST_MONTH_END/LAST_YEAR_END',
    component_order         INT         NOT NULL COMMENT '组件顺序',
    created_time            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_metric_id (metric_id),
    INDEX idx_component_metric_id (component_metric_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标组成关系表';
```

**字段说明**：

| 字段名 | 说明 | 示例值 |
|--------|------|--------|
| component_alias | 子指标在公式中的显示别名（用户可自定义） | "存款余额"、"净利润"、"净利润_上月" |
| time_offset_type | 时间偏移类型 | CURRENT、LAST_MONTH、LAST_MONTH_END、LAST_YEAR_END |
| time_offset_value | 时间偏移值（月数） | -1、-3、-12 |
| currency_conversion | 是否进行币种折算 | 0=不折算，1=折算 |
| target_currency | 目标币种 | USD、CNY、EUR |
| exchange_rate_date_type | 汇率日期类型 | LAST_MONTH_END（使用上月末汇率） |

**component_alias 使用说明**：

该字段用于在复合指标的公式表达式中标识子指标。默认值为子指标的`metric_name`，用户可以根据需要自定义别名。

**别名生成规则**：

1. **默认别名**：使用子指标的`metric_name`
2. **时间偏移别名**：如果配置了时间偏移，自动附加时间后缀
   - 示例：`净利润` + `LAST_MONTH` → `净利润_上月`
3. **多次添加同一指标**：使用数字后缀区分
   - 示例：第1次添加 `净利润`，第2次添加 `净利润2`，第3次添加 `净利润3`
4. **优先级**：时间偏移后缀 > 数字后缀

**示例**：

| 场景 | 子指标metric_name | time_offset_type | component_alias | 说明 |
|------|------------------|------------------|-----------------|------|
| 默认 | 净利润 | CURRENT | 净利润 | 使用原名称 |
| 时间偏移 | 净利润 | LAST_MONTH | 净利润_上月 | 自动附加时间后缀 |
| 多次添加 | 净利润 | CURRENT | 净利润 | 第1次 |
| 多次添加 | 净利润 | CURRENT | 净利润2 | 第2次，使用数字后缀 |
| 多次添加 | 净利润 | LAST_MONTH | 净利润_上月2 | 第2次+时间偏移 |

**时间偏移类型说明**：

| time_offset_type | 说明 | SQL示例 |
|------------------|------|---------|
| CURRENT | 当月（当前ETL日期） | `data_date = '${etl_date}'` |
| SAME_MONTH | 当月 | `data_date = '${etl_date}'` |
| LAST_MONTH | 上月 | `data_date = DATE_ADD('${etl_date}', INTERVAL -1 MONTH)` |
| LAST_MONTH_END | 上月末 | `data_date = LAST_DAY(DATE_ADD('${etl_date}', INTERVAL -1 MONTH))` |
| LAST_YEAR_END | 上年末 | `data_date = DATE_FORMAT(DATE_ADD('${etl_date}', INTERVAL -1 YEAR), '%Y-12-31')` |
| MONTH_OFFSET | 按月数偏移 | `data_date = DATE_ADD('${etl_date}', INTERVAL ${time_offset_value} MONTH)` |
| YEAR_BEGIN | 年初 | `data_date = DATE_FORMAT('${etl_date}', '%Y-01-01')` |
| YEAR_END | 年末 | `data_date = DATE_FORMAT('${etl_date}', '%Y-12-31')` |

**示例数据**：

父指标：利润率（PROFIT_RATIO）

| metric_id | component_metric_id | component_alias | time_offset_type | currency_conversion | target_currency |
|-----------|-------------------|-----------------|------------------|-------------------|-----------------|
| 94 | 303 | 净利润 | LAST_MONTH | 1 | USD |
| 94 | 96 | 总收入 | LAST_MONTH | 1 | USD |

**说明**：
- 利润率由净利润和总收入两个子指标组成
- 两个子指标都使用上月数据（LAST_MONTH）
- 两个子指标都折算为USD（currency_conversion=1, target_currency=USD）

---

#### 时间偏移SQL生成算法实现

**生成逻辑伪代码**：

```java
/**
 * 根据时间偏移配置生成WHERE子句
 * @param offsetType 时间偏移类型
 * @param offsetValue 时间偏移值（月数）
 * @param etlDate ETL日期（如'2024-02-15'）
 * @return WHERE子句中的data_date条件
 */
public String generateTimeOffsetWhereClause(String offsetType, Integer offsetValue, String etlDate) {
    if (offsetType == null) {
        offsetType = "CURRENT";
    }

    switch (offsetType) {
        case "CURRENT":
        case "SAME_MONTH":
            // 当月（当前ETL日期）
            return "data_date = '" + etlDate + "'";

        case "LAST_MONTH":
            // 上月同日
            return "data_date = DATE_ADD('" + etlDate + "', INTERVAL -1 MONTH)";

        case "LAST_MONTH_END":
            // 上月末
            return "data_date = LAST_DAY(DATE_ADD('" + etlDate + "', INTERVAL -1 MONTH))";

        case "LAST_YEAR_END":
            // 上年末（去年12月31日）
            // 示例：etl_date='2024-02-15' → '2023-12-31'
            return "data_date = DATE_FORMAT(DATE_ADD('" + etlDate + "', INTERVAL -1 YEAR), '%Y-12-31')";

        case "MONTH_OFFSET":
            // 按月数偏移（使用time_offset_value字段）
            if (offsetValue == null) {
                throw new BusinessException("FORMULA_SYNTAX_ERROR",
                    "MONTH_OFFSET类型必须指定time_offset_value参数");
            }
            // 示例：offsetValue=-12, etl_date='2024-02-15' → '2023-02-15'
            return "data_date = DATE_ADD('" + etlDate + "', INTERVAL " + offsetValue + " MONTH)";

        case "YEAR_BEGIN":
            // 当年年初
            return "data_date = DATE_FORMAT('" + etlDate + "', '%Y-01-01')";

        case "YEAR_END":
            // 当年年末
            return "data_date = DATE_FORMAT('" + etlDate + "', '%Y-12-31')";

        default:
            throw new BusinessException("FORMULA_SYNTAX_ERROR",
                "不支持的时间偏移类型: " + offsetType);
    }
}
```

**完整SQL生成示例**：

假设子指标配置如下：
- 子指标：净利润（metric_id=303）
- time_offset_type: `MONTH_OFFSET`
- time_offset_value: `-12`
- etl_date: `'2024-02-15'`

**生成的SQL**：

```sql
-- 子指标查询（12个月前）
SELECT
  #{metric_id} as metric_id,  -- 示例值：303
  #{metric_code} as metric_code,  -- 示例值：'NET_PROFIT'
  SUM(net_profit_amount) as metric_value,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  MD5(JSON_OBJECT('cust_no', DIM.customer_no)) as dimension_hash
FROM (SELECT customer_no, data_date FROM dim_customer CROSS JOIN dim_date) DIM
LEFT JOIN fact_income FACT
  ON FACT.customer_no = DIM.customer_no
 AND FACT.data_date = DIM.data_date
WHERE FACT.data_date = DATE_ADD('2024-02-15', INTERVAL -12 MONTH)
  -- 结果：'2023-02-15'
GROUP BY DIM.data_date, DIM.customer_no;
```

**复合指标完整SQL示例**：

假设复合指标配置：
- 指标名称：收入同比增加额
- 公式：`总收入_当月 - 总收入_上年同期`

子指标1（当月）：
- metric_id: 96
- component_alias: `总收入_当月`
- time_offset_type: `CURRENT`
- etl_date: `'2024-02-15'`

子指标2（上年同期）：
- metric_id: 96
- component_alias: `总收入_上年同期`
- time_offset_type: `MONTH_OFFSET`
- time_offset_value: `-12`
- etl_date: `'2024-02-15'`

**生成的复合指标SQL**：

```sql
SELECT
  100 as metric_id,  -- 复合指标的ID
  'INCOME_YOY_GROWTH' as metric_code,
  (M1.总收入_当月 - M2.总收入_上年同期) as metric_value,
  '2024-02-15' as data_date,
  JSON_OBJECT('cust_no', M1.customer_no) as dimension_values,
  MD5(JSON_OBJECT('cust_no', M1.customer_no)) as dimension_hash
FROM (
  -- 子指标1：当月收入
  SELECT
    customer_no,
    SUM(income_amount) as 总收入_当月
  FROM fact_income
  WHERE data_date = '2024-02-15'
  GROUP BY customer_no
) M1
JOIN (
  -- 子指标2：12个月前收入（上年同期）
  SELECT
    customer_no,
    SUM(income_amount) as 总收入_上年同期
  FROM fact_income
  WHERE data_date = DATE_ADD('2024-02-15', INTERVAL -12 MONTH)
    -- 结果：'2023-02-15'
  GROUP BY customer_no
) M2
ON M1.customer_no = M2.customer_no;
```

---

#### 时间偏移类型与SQL映射表（完整版）

| time_offset_type | time_offset_value | SQL模板（WHERE子句） | etl_date示例 | 结果日期 |
|------------------|-------------------|-------------------|--------------|---------|
| CURRENT | - | `data_date = '#{etl_date}'` | '2024-02-15' | '2024-02-15' |
| SAME_MONTH | - | `data_date = '#{etl_date}'` | '2024-02-15' | '2024-02-15' |
| LAST_MONTH | - | `data_date = DATE_ADD('#{etl_date}', INTERVAL -1 MONTH)` | '2024-02-15' | '2024-01-15' |
| LAST_MONTH_END | - | `data_date = LAST_DAY(DATE_ADD('#{etl_date}', INTERVAL -1 MONTH))` | '2024-02-15' | '2024-01-31' |
| LAST_YEAR_END | - | `data_date = DATE_FORMAT(DATE_ADD('#{etl_date}', INTERVAL -1 YEAR), '%Y-12-31')` | '2024-02-15' | '2023-12-31' |
| MONTH_OFFSET | `-1` | `data_date = DATE_ADD('#{etl_date}', INTERVAL -1 MONTH)` | '2024-02-15' | '2024-01-15' |
| MONTH_OFFSET | `-3` | `data_date = DATE_ADD('#{etl_date}', INTERVAL -3 MONTH)` | '2024-02-15' | '2023-11-15' |
| MONTH_OFFSET | `-12` | `data_date = DATE_ADD('#{etl_date}', INTERVAL -12 MONTH)` | '2024-02-15' | '2023-02-15' |
| MONTH_OFFSET | `+1` | `data_date = DATE_ADD('#{etl_date}', INTERVAL +1 MONTH)` | '2024-02-15' | '2024-03-15' |
| YEAR_BEGIN | - | `data_date = DATE_FORMAT('#{etl_date}', '%Y-01-01')` | '2024-02-15' | '2024-01-01' |
| YEAR_END | - | `data_date = DATE_FORMAT('#{etl_date}', '%Y-12-31')` | '2024-02-15' | '2024-12-31' |

**注意事项**：
1. `MONTH_OFFSET`类型**必须**指定`time_offset_value`字段
2. `time_offset_value`为负数表示向过去偏移（如-12表示12个月前）
3. `time_offset_value`为正数表示向未来偏移（如+1表示下个月）
4. 部分类型不需要`time_offset_value`（使用`-`表示）

---

#### 2.2.10 指标维度关系表（metric_dimension）

**说明**：存储指标使用的维度信息

**维度定义流程**：

1. **基础指标（L0）**：
   - 事实表通过 `data_field_def.dimension_field_code` 绑定了维度
   - 定义基础指标时，系统自动获取事实表的所有维度
   - 用户从中选择需要的维度，存储到 `metric_dimension`

2. **复合指标（L1+）**：
   - 系统自动计算所有子指标的维度交集
   - 用户从交集中选择需要的维度，存储到 `metric_dimension`

```sql
CREATE TABLE metric_dimension (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    metric_id           BIGINT      NOT NULL COMMENT '指标ID（关联metric_base_info）',
    dim_field_code      VARCHAR(50) NOT NULL COMMENT '维度字段编码（关联dim_field_def.field_code）',
    dim_source          VARCHAR(20) NOT NULL COMMENT '维度来源：MANUAL-手动选择，AUTO-自动计算（交集）',
    display_order       INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_metric_id (metric_id),
    INDEX idx_dim_field_code (dim_field_code)
    -- 注意：允许同一指标关联相同的维度多次（用于不同的时间范围或场景）
    -- 唯一性通过业务逻辑控制，而非数据库约束
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标维度关系表';
```

**字段说明**：

| 字段名 | 说明 | 示例值 |
|--------|------|--------|
| metric_id | 指标ID | 关联 metric_base_info.id |
| dim_field_code | 维度字段编码 | dim01_custno、dim02_date、dim05_currency_code |
| dim_source | 维度来源 | MANUAL=手动选择，AUTO=自动计算（子指标交集） |
| display_order | 显示顺序 | 1、2、3... |

**基础指标维度存储示例**：

假设事实表 `fact_balance` 绑定了以下维度：
- customer_no（客户号）
- data_date（业务日期）
- product_code（产品编码）
- currency（币种）

定义基础指标"日均存款余额"时，用户选择了：customer_no 和 data_date

**存储数据**：

| metric_id | metric_code | dim_field_code | dim_source |
|-----------|-------------|----------------|------------|
| 1 | DAILY_BALANCE_AVG | dim01_custno | MANUAL |
| 1 | DAILY_BALANCE_AVG | dim02_date | MANUAL |

**复合指标维度存储示例**：

假设：
- 子指标1（净利润）的维度：customer_no、data_date、currency
- 子指标2（总收入）的维度：customer_no、data_date、product_type

**系统自动计算维度交集**：{customer_no, data_date}

用户从交集中选择了：customer_no、data_date

**存储数据**：

| metric_id | metric_code | dim_field_code | dim_source |
|-----------|-------------|----------------|------------|
| 100 | PROFIT_RATIO | dim01_custno | AUTO |
| 100 | PROFIT_RATIO | dim02_date | AUTO |

**维度交集计算SQL**（修正版）：

```sql
-- 计算子指标维度的交集（返回field_code、field_name、column_name）
SELECT
  dfd.field_code,
  dfd.field_name,  -- 中文名称
  dfd.column_name, -- 实际列名
  COUNT(*) as cnt
FROM metric_dimension md
INNER JOIN dim_field_def dfd ON dfd.field_code = md.dim_field_code
WHERE md.metric_id IN (${子指标1_id}, ${子指标2_id}, ${子指标3_id})
GROUP BY dfd.field_code, dfd.field_name, dfd.column_name
HAVING cnt = (SELECT COUNT(*) FROM (${子指标列表}) AS sub);
```

**同一指标在不同复合指标中的维度组合**：

同一个基础指标可以在不同的复合指标中使用不同的维度组合：

| metric_id | metric_code | dim_field_code | dim_source | 说明 |
|-----------|-------------|----------------|------------|------|
| 1 | DAILY_BALANCE_AVG | dim01_custno | MANUAL | 基础指标本身的维度 |
| 1 | DAILY_BALANCE_AVG | dim02_date | MANUAL | 基础指标本身的维度 |
| 100 | COMPOSITE_1 | dim01_custno | AUTO | 在复合指标1中使用 |
| 100 | COMPOSITE_1 | dim02_date | AUTO | 在复合指标1中使用 |
| 101 | COMPOSITE_2 | dim02_date | AUTO | 在复合指标2中只使用日期维度 |

**说明**：
- 每个指标（metric_id）有自己的维度组合
- 同一个基础指标在不同复合指标中可以有不同的维度组合
- `dim_source` 标识了维度是手动选择还是自动计算（交集）

---

#### 2.2.11 指标计算脚本表（metric_script）

**说明**：存储按层级生成的指标计算SQL脚本

```sql
CREATE TABLE metric_script (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    script_type         VARCHAR(20) NOT NULL COMMENT '脚本类型：METRIC-指标脚本，ALERT-预警脚本',
    metric_level        TINYINT     NOT NULL COMMENT '指标层级：0-L0，1-L1，2-L2，3-L3',
    script_content      TEXT        NOT NULL COMMENT 'SQL脚本内容',
    script_hash         VARCHAR(64) NOT NULL COMMENT '脚本内容MD5哈希（用于检测变更）',
    generated_time      DATETIME    NOT NULL COMMENT '生成时间',
    is_enable           TINYINT     NOT NULL DEFAULT 1 COMMENT '是否启用：0-停用，1-启用',
    script_status       TINYINT     NOT NULL DEFAULT 1 COMMENT '脚本状态：0-草稿，1-已生成，2-已发布，3-运行中(执行时临时状态)',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_level_type (metric_level, script_type),
    INDEX idx_script_type (script_type),
    INDEX idx_metric_level (metric_level),
    INDEX idx_script_status (script_status),
    INDEX idx_is_enable (is_enable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标计算脚本表';
```

**字段数据来源**：

| 字段名 | 数据来源 | 说明 |
|--------|----------|------|
| script_type | 系统生成 | 固定为`METRIC` |
| metric_level | 系统生成 | 0=L0脚本，1=L1脚本，2=L2脚本，3=L3脚本 |
| script_content | 系统生成 | 基于SQL生成规则自动生成 |
| script_hash | 系统计算 | MD5(script_content) |
| script_status | 系统流转 | 0=草稿，1=已生成，2=已发布 |

---

#### 2.2.10 脚本执行日志表（metric_script_exec_log）

**说明**：记录脚本执行历史和结果

```sql
CREATE TABLE metric_script_exec_log (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    script_id           BIGINT      NOT NULL COMMENT '脚本ID（关联metric_script）',
    exec_date           DATE        NOT NULL COMMENT 'ETL跑批日期',
    exec_type           VARCHAR(20) NOT NULL COMMENT '执行类型：MANUAL-手工，SCHEDULE-调度',
    exec_status         VARCHAR(20) NOT NULL COMMENT '执行状态：RUNNING-运行中，SUCCESS-成功，FAILED-失败',
    exec_start_time     DATETIME DEFAULT NULL COMMENT '执行开始时间',
    exec_end_time       DATETIME DEFAULT NULL COMMENT '执行结束时间',
    exec_duration_ms    BIGINT DEFAULT NULL COMMENT '执行耗时（毫秒）',
    affected_rows       INT DEFAULT NULL COMMENT '影响行数',
    error_message       TEXT DEFAULT NULL COMMENT '错误信息',
    executed_by         VARCHAR(50) DEFAULT NULL COMMENT '执行人',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_script_id (script_id),
    INDEX idx_exec_date (exec_date),
    INDEX idx_exec_status (exec_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='脚本执行日志表';
```

---

#### 2.2.11 指标计算结果表（metric_calc_result）

**说明**：存储指标计算的结果数据，支持多维度组合查询

```sql
CREATE TABLE metric_calc_result (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    metric_id           BIGINT      NOT NULL COMMENT '指标ID（关联metric_base_info）',
    metric_code         VARCHAR(50) NOT NULL COMMENT '指标编码（冗余字段，便于查询）',
    metric_value        DECIMAL(30,6) NOT NULL COMMENT '指标值',
    data_date           DATE        NOT NULL COMMENT '业务日期',
    dimension_values    JSON        NOT NULL COMMENT '维度值（JSON格式）',
    dimension_hash      VARCHAR(64) NOT NULL COMMENT '维度值哈希（用于去重和快速查找）',
    etl_date            DATE        NOT NULL COMMENT 'ETL跑批日期',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_metric_id (metric_id),
    INDEX idx_metric_code (metric_code),
    INDEX idx_data_date (data_date),
    INDEX idx_dimension_hash (dimension_hash),
    INDEX idx_etl_date (etl_date),
    UNIQUE KEY uk_metric_date_dim (metric_id, data_date, dimension_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标计算结果表';
```

**字段说明**：

| 字段名 | 说明 | 示例值 |
|--------|------|--------|
| metric_id | 指标ID | 关联 metric_base_info.id |
| metric_code | 指标编码（冗余） | 'DAILY_AVG_BALANCE' |
| metric_value | 指标值 | 123456.78 |
| data_date | 业务日期 | '2024-01-31' |
| dimension_values | 维度值（JSON） | `{"cust_no":"C001","product":"P101"}` |
| dimension_hash | 维度值哈希（MD5） | 'abc123...' |
| etl_date | ETL跑批日期 | '2024-01-31' |

**dimension_values JSON格式说明**：

**重要**：JSON字段的key使用**实际列名（column_name）**，而非字段编码（field_code）

```json
{
  "customer_no": "C001",
  "data_date": "2024-01-31",
  "product_code": "P101"
}
```

**Key命名规范**：
- Key = `dim_field_def.column_name`（实际列名）
- Value = 维度的实际值

**示例映射关系**：

| field_code | column_name | JSON Key (必须=column_name) | 示例值 |
|------------|-------------|---------------------------|--------|
| dim01_custno | customer_no | customer_no | "C001" |
| dim02_date | data_date | data_date | "2024-01-31" |
| dim03_prodcode | product_code | product_code | "P101" |
| dim05_currency_code | currency_code | currency_code | "CNY" |

**重要规则**：
- ✅ JSON Key = column_name（实际表列名）
- ❌ JSON Key ≠ field_code（系统内部编码）

**dimension_hash生成规则**：

```sql
-- 生成维度值哈希（使用column_name作为key）
MD5(JSON_OBJECT(
  'customer_no', DIM.customer_no,
  'data_date', DIM.data_date,
  'product_code', DIM.product_code
))
```

**唯一性约束说明**：

- `uk_metric_date_dim (metric_id, data_date, dimension_hash)`：确保同一指标、同一日期、同一维度组合只有一条记录
- 通过dimension_hash实现快速去重和查找

**示例数据**：

| metric_id | metric_code | data_date | dimension_values | metric_value |
|-----------|-------------|-----------|------------------|--------------|
| 1 | DAILY_AVG_BALANCE | 2024-01-31 | `{"customer_no":"C001"}` | 100000.00 |
| 1 | DAILY_AVG_BALANCE | 2024-01-31 | `{"customer_no":"C002"}` | 200000.00 |
| 1 | DAILY_AVG_BALANCE | 2024-01-31 | `{"customer_no":"C001","product_code":"P101"}` | 50000.00 |

---

#### 2.2.12 指标版本管理表（metric_version）

**说明**：管理指标的版本历史，支持指标变更追溯

```sql
CREATE TABLE metric_version (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    metric_id           BIGINT      NOT NULL COMMENT '指标ID（关联metric_base_info）',
    version_no          INT         NOT NULL COMMENT '版本号',
    version_status      VARCHAR(20) NOT NULL COMMENT '版本状态：DRAFT-草稿，PUBLISHED-已发布，ARCHIVED-已归档',
    version_name        VARCHAR(100) DEFAULT NULL COMMENT '版本名称',
    version_desc        VARCHAR(500) DEFAULT NULL COMMENT '版本说明',
    -- 快照数据（JSON格式存储完整定义）
    metric_snapshot     TEXT        NOT NULL COMMENT '指标定义快照（JSON格式）',
    component_snapshot  TEXT DEFAULT NULL COMMENT '复合指标子组件快照（JSON格式）',
    dimension_snapshot  TEXT DEFAULT NULL COMMENT '维度快照（JSON格式）',
    -- 变更信息
    change_type         VARCHAR(20) DEFAULT NULL COMMENT '变更类型：CREATE-新建，UPDATE-修改，DELETE-删除',
    change_reason       VARCHAR(500) DEFAULT NULL COMMENT '变更原因',
    created_by          VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    created_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    published_time      DATETIME DEFAULT NULL COMMENT '发布时间',
    PRIMARY KEY (id),
    INDEX idx_metric_id (metric_id),
    INDEX idx_version_no (version_no),
    INDEX idx_version_status (version_status),
    UNIQUE KEY uk_metric_version (metric_id, version_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指标版本管理表';
```

**字段说明**：

| 字段名 | 说明 | 示例值 |
|--------|------|--------|
| metric_id | 指标ID | 关联 metric_base_info.id |
| version_no | 版本号 | 1、2、3... |
| version_status | 版本状态 | DRAFT、PUBLISHED、ARCHIVED |
| metric_snapshot | 指标定义快照 | 完整的指标定义（JSON） |
| component_snapshot | 子组件快照 | 复合指标的子组件配置（JSON） |
| dimension_snapshot | 维度快照 | 维度配置（JSON） |
| change_type | 变更类型 | CREATE、UPDATE、DELETE |
| change_reason | 变更原因 | "优化计算逻辑" |

**版本状态流转**：

```
DRAFT（草稿）
  ↓ 发布
PUBLISHED（已发布）
  ↓ 新版本发布
ARCHIVED（已归档）
```

**使用场景**：

1. **指标变更追溯**：查看指标的历史版本和变更记录
2. **版本对比**：对比不同版本的指标定义差异
3. **回滚**：将指标回滚到历史版本
4. **审计**：记录指标变更的人员、时间、原因

**版本管理流程**：

```
1. 修改指标时 → 创建新版本（version_no = MAX(version_no) + 1）
2. 版本状态 = DRAFT
3. 保存快照数据到snapshot字段
4. 发布时 → 版本状态 = PUBLISHED
5. 旧版本状态 → ARCHIVED
```

**metric_snapshot JSON格式示例**：

```json
{
  "metric_id": 1,
  "metric_code": "DAILY_AVG_BALANCE",
  "metric_name": "日均存款余额",
  "metric_level": 0,
  "fact_table_code": "fact_balance",
  "metric_field_code": "balance_amount",
  "aggregation_type": "SUM",
  "time_range_config": "{\"range_type\":\"CURRENT\"}",
  "dimensions": ["dim01_custno", "dim02_date"]
}
```

#### 2.2.12.1 版本创建时机和触发条件

**自动创建版本的场景**：

| 触发场景 | 创建时机 | 说明 |
|---------|---------|------|
| 指标定义修改 | 保存时 | 修改metric_base_info、metric_component、metric_dimension任一字段 |
| 指标发布 | 发布时 | 从草稿状态变为已发布状态 |
| 指标下线 | 下线时 | is_status从启用变为停用 |

**不创建版本的场景**：

- 查询指标（不涉及修改）
- 执行脚本（不影响定义）
- 临时预览SQL

**版本创建流程**：

```java
// 伪代码示例
public void createVersion(Long metricId, String changeType, String changeReason) {
    // 1. 获取当前最大版本号
    Integer maxVersionNo = metricVersionMapper.getMaxVersionNo(metricId);

    // 2. 创建新版本
    MetricVersion newVersion = new MetricVersion();
    newVersion.setMetricId(metricId);
    newVersion.setVersionNo(maxVersionNo == null ? 1 : maxVersionNo + 1);
    newVersion.setVersionStatus("DRAFT");

    // 3. 保存快照数据
    newVersion.setMetricSnapshot(JSON.toJSONString(metricBaseInfo));
    newVersion.setComponentSnapshot(JSON.toJSONString(getComponentList(metricId)));
    newVersion.setDimensionSnapshot(JSON.toJSONString(getDimensionList(metricId)));

    // 4. 记录变更信息
    newVersion.setChangeType(changeType);  // CREATE、UPDATE、DELETE
    newVersion.setChangeReason(changeReason);
    newVersion.setChangedBy(CurrentUser.getUserId());
    newVersion.setChangedTime(new Date());

    metricVersionMapper.insert(newVersion);
}
```

#### 2.2.12.2 版本号生成规则

**version_no字段规则**：

```sql
-- 版本号生成公式
version_no = COALESCE(MAX(version_no), 0) + 1

-- 按metric_id分组计算
SELECT COALESCE(MAX(version_no), 0) + 1
FROM metric_version
WHERE metric_id = #{metricId};
```

**特性**：
- 每个指标独立维护版本号序列
- 版本号连续递增（1、2、3...）
- 不支持分支版本（线性版本历史）

#### 2.2.12.3 版本状态机

**version_status状态定义**：

| 状态值 | 状态名 | 说明 | 可转换到的状态 |
|--------|-------|------|---------------|
| DRAFT | 草稿 | 新创建的版本，尚未发布 | PUBLISHED、DELETED |
| PUBLISHED | 已发布 | 已正式发布的版本 | ARCHIVED |
| ARCHIVED | 已归档 | 已有新版本发布，当前版本归档 | - |

**状态转换规则**：

```
DRAFT（草稿）
  │
  ├─→ [发布] → PUBLISHED（已发布）
  │                │
  │                └─→ [新版本发布] → ARCHIVED（已归档）
  │
  └─→ [删除] → DELETED（已删除）
```

**状态转换伪代码**：

```java
// 发布版本
public void publishVersion(Long versionId) {
    MetricVersion version = metricVersionMapper.selectById(versionId);

    // 1. 验证状态
    if (!"DRAFT".equals(version.getVersionStatus())) {
        throw new BusinessException("只有草稿状态的版本可以发布");
    }

    // 2. 更新当前版本为PUBLISHED
    version.setVersionStatus("PUBLISHED");
    version.setPublishedTime(new Date());
    metricVersionMapper.updateById(version);

    // 3. 将旧版本归档
    metricVersionMapper.archiveOldVersions(version.getMetricId(), versionId);
}

// 归档旧版本SQL
UPDATE metric_version
SET version_status = 'ARCHIVED'
WHERE metric_id = #{metricId}
  AND id != #{currentVersionId}
  AND version_status = 'PUBLISHED';
```

#### 2.2.12.4 版本回滚实现

**回滚逻辑**：

```java
@Transactional(rollbackFor = Exception.class)
public void rollbackToVersion(Long metricId, Long targetVersionId) {
    // 1. 获取目标版本的快照数据
    MetricVersion targetVersion = metricVersionMapper.selectById(targetVersionId);

    // 2. 解析快照JSON
    MetricBaseInfo metricSnapshot = JSON.parseObject(
        targetVersion.getMetricSnapshot(),
        MetricBaseInfo.class
    );
    List<MetricComponent> componentSnapshot = JSON.parseArray(
        targetVersion.getComponentSnapshot(),
        MetricComponent.class
    );
    List<MetricDimension> dimensionSnapshot = JSON.parseArray(
        targetVersion.getDimensionSnapshot(),
        MetricDimension.class
    );

    // 3. 删除当前数据
    metricComponentMapper.deleteByMetricId(metricId);
    metricDimensionMapper.deleteByMetricId(metricId);

    // 4. 恢复快照数据
    metricBaseInfoMapper.updateById(metricSnapshot);

    for (MetricComponent component : componentSnapshot) {
        component.setId(null);  // 清除ID，重新插入
        metricComponentMapper.insert(component);
    }

    for (MetricDimension dimension : dimensionSnapshot) {
        dimension.setId(null);  // 清除ID，重新插入
        metricDimensionMapper.insert(dimension);
    }

    // 5. 创建回滚版本记录
    createVersion(metricId, "ROLLBACK", "回滚到版本" + targetVersion.getVersionNo());
}
```

**回滚注意事项**：

1. ⚠️ **数据一致性**：回滚操作必须在事务中执行
2. ⚠️ **脚本同步**：回滚后需重新生成计算脚本
3. ⚠️ **计算结果**：历史计算结果不受影响，只影响后续计算
4. ⚠️ **权限控制**：只有管理员或有权限的用户才能执行回滚

#### 2.2.12.5 版本对比查询

**版本对比API**：

```java
/**
 * 对比两个版本的差异
 */
public VersionCompareDTO compareVersions(Long versionId1, Long versionId2) {
    MetricVersion v1 = metricVersionMapper.selectById(versionId1);
    MetricVersion v2 = metricVersionMapper.selectById(versionId2);

    MetricBaseInfo m1 = JSON.parseObject(v1.getMetricSnapshot(), MetricBaseInfo.class);
    MetricBaseInfo m2 = JSON.parseObject(v2.getMetricSnapshot(), MetricBaseInfo.class);

    VersionCompareDTO compare = new VersionCompareDTO();

    // 对比基础信息
    compare.setMetricNameChanged(!m1.getMetricName().equals(m2.getMetricName()));
    compare.setAggregationTypeChanged(!m1.getAggregationType().equals(m2.getAggregationType()));

    // 对比维度配置
    List<MetricDimension> dims1 = JSON.parseArray(v1.getDimensionSnapshot(), MetricDimension.class);
    List<MetricDimension> dims2 = JSON.parseArray(v2.getDimensionSnapshot(), MetricDimension.class);
    compare.setDimensionChanged(compareDimensions(dims1, dims2));

    return compare;
}
```

**版本对比响应格式**：

```json
{
  "success": true,
  "data": {
    "version1": {
      "versionNo": 3,
      "versionName": "优化计算逻辑",
      "publishedTime": "2024-02-10 10:00:00"
    },
    "version2": {
      "versionNo": 4,
      "versionName": "增加币种维度",
      "publishedTime": "2024-02-15 14:30:00"
    },
    "changes": [
      {
        "field": "metricName",
        "oldValue": "日均存款",
        "newValue": "日均存款余额",
        "changeType": "MODIFIED"
      },
      {
        "field": "dimensions",
        "oldValue": "[customer_no, data_date]",
        "newValue": "[customer_no, data_date, currency]",
        "changeType": "ADDED"
      }
    ]
  }
}
```

#### 2.2.12.6 版本管理最佳实践

**建议的使用规范**：

| 场景 | 建议 |
|------|------|
| 版本命名 | 使用语义化的版本名称，如"优化计算逻辑"、"增加币种维度" |
| 变更原因 | 必须填写变更原因，便于追溯 |
| 发布流程 | 草稿 → 审核→ 发布 |
| 回滚策略 | 定期清理旧版本，保留最近10个版本即可 |
| 权限控制 | 回滚操作需要二次确认 |

---

## 3. 7步完整流程设计

### 第1步：数据源接入

#### 3.1.1 数据源配置界面

**数据来源**：data_source_config表

**配置项**：
```typescript
interface DataSourceConfig {
  sourceName: string;      // "生产库-核心业务"
  sourceCode: string;      // "CORE_DB_001"
  sourceType: string;      // "MYSQL" | "ORACLE" | "POSTGRESQL" | "SQLSERVER"
  host: string;            // "192.168.1.100"
  port: number;            // 3306 | 1521 | 5432 | 1433
  databaseName: string;    // "metric_db"
  schemaName?: string;     // "dbo" (SQL Server/Oracle)
  username: string;        // "readonly_user"
  password: string;        // 明文密码（前端输入，后端加密存储）
  connectionParams?: {    // 连接参数（JSON）
    useSSL?: boolean;
    charset?: string;
    timezone?: string;
  };
}
```

**密码加密流程**：
```
1. 前端：用户输入明文密码
2. 后端：AES-256加密后存储
   encrypted_password = AES_ENCRYPT(明文密码, 密钥)
3. 使用时：AES_DECRYPT(encrypted_password, 密钥)
```

**测试连接API**：
```json
POST /api/data-sources/test-connection
Request:
{
  "sourceType": "MYSQL",
  "host": "192.168.1.100",
  "port": 3306,
  "databaseName": "metric_db",
  "username": "readonly_user",
  "password": "明文密码"
}

Response:
{
  "success": true,
  "message": "连接成功",
  "data": {
    "databaseVersion": "8.0.32",
    "connectTime": 150
  }
}
```

---

### 第2步：维度定义

**默认维度说明**：
系统预置了以下默认维度，**禁止删除和停用**：
- **dim_date（日期维度）**：用于所有指标的时间维度
- **dim_currency（币种维度）**：用于币种折算功能

这两个维度在系统初始化时自动创建，用户可以扩展其字段，但不能删除或停用。

#### 3.2.1 维度表配置与数据表关系

**配置表与数据表的关系**：

```
【配置表】
├── dim_table_def           # 维度表配置
│   ├── table_code: "dim_tab_01"        -- 维度表编码（系统内部编码，固定）
│   ├── table_name: "dim_customer"      -- 实际表名（业务表名，可变）
│   ├── source_id: 1                    -- 数据源ID
│   └── ...
│
└── dim_field_def           # 维度字段配置
    ├── field_code: "dim01_custno"
    ├── column_name: "customer_no"      -- 实际表的列名
    └── ...

【数据表】（通过source_id指定的数据源访问）
├── dim_customer
│   ├── customer_no         # 客户号
│   ├── customer_name       # 客户名称
│   ├── customer_type       # 客户类型
│   └── customer_level      # 客户等级
│
├── dim_date
│   ├── data_date           # 业务日期
│   ├── year                # 年
│   ├── month               # 月
│   └── quarter             # 季度
│
├── dim_geography
│   ├── province            # 省
│   ├── city                # 市
│   ├── district            # 区
│   └── county              # 县
│
└── dim_product
    ├── product_code        # 产品编码
    ├── product_name        # 产品名称
    └── product_type        # 产品类型
```

**数据访问流程**：
1. 配置表定义了表名和所在的数据源ID（`source_id`）
2. 系统根据`source_id`从`data_source_config`获取数据库连接信息
3. 建立连接，访问数据表进行数据查询

**维度表CROSS JOIN规则**：

同一张维度表的多个字段，只执行一次CROSS JOIN：

```sql
-- dim_geography包含：province, city, district, county

-- 错误写法（重复JOIN）：
SELECT DISTINCT province, city, district, county
FROM dim_geography G1
CROSS JOIN dim_geography G2
CROSS JOIN dim_geography G3
CROSS JOIN dim_geography G4;
-- 结果：笛卡尔积爆炸！

-- 正确写法（一次JOIN）：
SELECT DISTINCT province, city, district, county
FROM dim_geography;
-- 结果：正确去重
```

**维度脊柱SQL生成算法（基于关联关系配置）**：

```java
/**
 * 生成维度脊柱SQL（基于dimension_relation配置）
 * 规则：
 * 1. 同一张维度表只JOIN一次，使用DISTINCT去重
 * 2. 必须包含时间维度，用于增量过滤
 * 3. 只生成指定日期范围的数据，避免全量CROSS JOIN
 * 4. 基于dimension_relation配置表动态生成JOIN关系
 */
public String generateDimensionSpineSQL(List<String> dimensionCodes, String etlDate) {
    // 1. 检查是否包含时间维度（从配置表动态查询，不硬编码）
    String dateFieldCode = getDateDimensionFieldCode();
    boolean hasDateDim = dimensionCodeDIM.stream()
        .anyMatch(code -> code.equals(dateFieldCode));

    if (!hasDateDim) {
        throw new BusinessException("维度脊柱必须包含时间维度（" + dateFieldCode + "），用于增量过滤");
    }

    // 2. 从dimension_relation配置表查询维度关联关系
    List<DimensionRelation> relations = dimensionRelationMapper.selectEnabledRelations();

    // 3. 按join_order排序（确保JOIN顺序正确）
    relationDIM.sort(Comparator.comparing(DimensionRelation::getJoinOrder));

    // 4. 生成SELECT子句（根据关联关系选择字段）
    StringBuilder selectClause = new StringBuilder("SELECT DISTINCT\n");
    List<String> selectItems = new ArrayList<>();

    // 获取所有涉及的维度表
    Set<String> involvedTables = new LinkedHashSet<>();
    for (DimensionRelation relation : relations) {
        involvedTableDIM.add(relation.getPrimaryTableCode());
        involvedTableDIM.add(relation.getRelatedTableCode());
    }

    // 生成SELECT字段（从每个维度表中选择相关字段）
    for (String tableCode : involvedTables) {
        String actualTableName = getActualTableName(tableCode);
        String tableAlias = getTableAlias(tableCode);

        // 从dim_field_def获取该表的所有启用的字段
        List<DimField> fields = dimFieldDefMapper.getEnabledFieldsByTableCode(tableCode);
        for (DimField field : fields) {
            selectItemDIM.add(String.format("  %DIM.%s", tableAlias, field.getColumnName()));
        }
    }
    selectClause.append(String.join(",\n", selectItems));

    // 5. 生成FROM和JOIN子句（基于关联关系配置）
    StringBuilder joinClause = new StringBuilder("\nFROM\n");

    // 第一个表作为主表（FROM）
    DimensionRelation firstRelation = relationDIM.get(0);
    String firstTable = getActualTableName(firstRelation.getPrimaryTableCode());
    String firstAlias = getTableAlias(firstRelation.getPrimaryTableCode());
    joinClause.append(String.format("  %s %s\n", firstTable, firstAlias));

    // 按join_order顺序JOIN其他表
    for (DimensionRelation relation : relations) {
        String relatedTable = getActualTableName(relation.getRelatedTableCode());
        String relatedAlias = getTableAlias(relation.getRelatedTableCode());

        if ("CROSS_JOIN".equals(relation.getJoinStrategy())) {
            joinClause.append(String.format("  CROSS JOIN %s %s\n", relatedTable, relatedAlias));
        } else if ("INNER_JOIN".equals(relation.getJoinStrategy())) {
            String primaryAlias = getTableAlias(relation.getPrimaryTableCode());
            joinClause.append(String.format("  INNER JOIN %s %s\n", relatedTable, relatedAlias));
            joinClause.append(String.format("    ON %DIM.%s = %DIM.%s\n",
                primaryAlias, relation.getPrimaryKeyField(),
                relatedAlias, relation.getRelatedKeyField()));
        } else if ("LEFT_JOIN".equals(relation.getJoinStrategy())) {
            String primaryAlias = getTableAlias(relation.getPrimaryTableCode());
            joinClause.append(String.format("  LEFT JOIN %s %s\n", relatedTable, relatedAlias));
            joinClause.append(String.format("    ON %DIM.%s = %DIM.%s\n",
                primaryAlias, relation.getPrimaryKeyField(),
                relatedAlias, relation.getRelatedKeyField()));
        }
    }

    // 6. 生成WHERE子句（时间维度过滤）
    StringBuilder whereClause = new StringBuilder("WHERE\n");

    // 找到时间维度的表别名和列名
    DimField dateField = dimensionCodeDIM.stream()
        .filter(code -> code.equals(dateFieldCode))
        .map(code -> getDimFieldDef(code))
        .findFirst()
        .orElseThrow();

    String dateTableAlias = getTableAlias(dateField.getTableCode());
    String dateColumnName = dateField.getColumnName();

    whereClause.append(String.format("  %DIM.%s = '%s'",
        dateTableAlias, dateColumnName, etlDate));

    return selectClause.toString() + joinClause.toString() + whereClause.toString();
}

/**
 * 获取日期维度字段编码（从配置表动态查询，不硬编码）
 */
private String getDateDimensionFieldCode() {
    return dimFieldDefMapper.getDateDimensionFieldCode();
}

/**
 * 获取实际表名（从dim_table_def配置表读取）
 */
private String getActualTableName(String tableCode) {
    return dimTableDefMapper.getActualTableName(tableCode);
}

/**
 * 获取表别名
 */
private String getTableAlias(String tableCode) {
    // 可配置或自动生成
    return tableAliasMap.getOrDefault(tableCode, "t");
}
```

**配置驱动的优势**：

1. **参数化设计**：无需修改代码，通过配置表即可调整维度关联关系
2. **JOIN顺序可控**：通过 `join_order` 字段确保业务逻辑正确
3. **JOIN策略灵活**：支持 INNER_JOIN/LEFT_JOIN/CROSS_JOIN 三种策略
4. **避免硬编码**：所有关系配置存储在数据库中

**基于配置生成的SQL示例**（假设配置如下）：

```sql
-- 配置：日期(1,CROSS) → 客户(2,INNER) → 地理(3,INNER) → 行业(4,INNER)

SELECT DISTINCT
  d.data_date,
  d.year,
  d.month,
  c.customer_no,
  c.customer_name,
  g.geography_key,
  g.province,
  g.city,
  i.industry_key,
  i.industry_l1,
  i.industry_l2
FROM dim_date d
CROSS JOIN dim_customer c
INNER JOIN dim_geography g
  ON c.geography_key = g.geography_key
INNER JOIN dim_industry i
  ON c.industry_key = i.industry_key
WHERE d.data_date = '2024-01-31'
```

**执行顺序**：
1. `dim_date d CROSS JOIN dim_customer c` → 生成所有日期-客户组合
2. `INNER JOIN dim_geography g` → 关联地理信息（INNER_JOIN确保有地理数据的客户）
3. `INNER JOIN dim_industry i` → 关联行业信息（INNER_JOIN确保有行业数据的客户）

**性能优化说明**：

**1. 增量更新机制**：
- 系统采用增量更新方式，每次ETL只处理指定日期的数据
- 通过时间维度（data_date）进行过滤，避免全量CROSS JOIN
- 执行SQL时传入 `${etl_date}` 参数

**2. 维度脊柱作为查询主表的设计原则**：

在所有指标查询中，**维度脊柱必须是FROM主表**，事实表通过LEFT JOIN关联进来：

```sql
-- ✅ 正确：维度脊柱作为主表
SELECT
    DIM.customer_name,
    DIM.province,
    DIM.industry_l1,
    SUM(f.balance_amount) AS total_balance
FROM ({维度脊柱SQL}) DIM              -- 维度脊柱是主表（FROM）
LEFT JOIN fact_balance f            -- 事实表JOIN进来
    ON DIM.date_key = f.data_date
    AND DIM.customer_no = f.customer_no
WHERE DIM.province = '广东省'
  AND DIM.industry_l1 = '金融业'
  AND DIM.date_key = '2026-01-15'
GROUP BY DIM.customer_name, DIM.province, DIM.industry_l1;

-- ❌ 错误：事实表作为主表
SELECT ... FROM fact_balance f LEFT JOIN ({维度脊柱SQL}) s ...
```

**为什么维度脊柱必须是主表？**

| 原因 | 说明 |
|------|------|
| 维度完整性 | 维度脊柱提供所有可能的维度组合（包括没有事实数据的组合） |
| 业务语义 | "先有维度，再有数据"是标准BI设计模式 |
| 缺失数据展示 | 即使某客户某天没有交易，也会显示该行（值为NULL或0） |
| 查询性能 | 以较小的维度表为基础，再JOIN大表事实表 |

**示例**：
场景：查询"2026-01-15广东省所有客户的余额"

维度脊柱提供：
- 客户A + 广东省 + 金融业
- 客户B + 广东省 + 制造业
- 客户C + 广东省 + 零售业

事实数据：
- 客户A有余额数据
- 客户B有余额数据
- 客户C没有余额数据（新客户，尚未产生交易）

结果：显示3行数据，客户C的余额显示为NULL或0

**3. 时间维度过滤示例**：

**输入参数**：
- 维度配置：按dimension_relation配置的关联关系
- ETL日期：`2024-01-31`

**生成的SQL**（基于配置）：
```sql
SELECT DISTINCT
  d.data_date,
  c.customer_no,
  c.customer_name,
  g.province,
  g.city,
  i.industry_l1
FROM dim_date d
CROSS JOIN dim_customer c
INNER JOIN dim_geography g
  ON c.geography_key = g.geography_key
INNER JOIN dim_industry i
  ON c.industry_key = i.industry_key
WHERE d.data_date = '2024-01-31'
```

**执行结果**：
- 不再是 10万 × 365 × 3000 = 1095亿条记录
- 而是 10万 × 1 × 3000 = 3亿条记录（只计算指定日期的数据）
- INNER JOIN过滤掉没有地理/行业信息的客户
- DISTINCT去重后，实际结果集会更小

**4. 配置化JOIN策略的选择**：

| JOIN策略 | 配置值 | 适用场景 | 示例 |
|---------|--------|---------|------|
| CROSS_JOIN | join_strategy='CROSS_JOIN' | 时间×实体维度，保证完整性 | 日期×客户 |
| INNER_JOIN | join_strategy='INNER_JOIN' | 强关联维度，必须有值 | 客户→地理、客户→行业 |
| LEFT_JOIN | join_strategy='LEFT_JOIN' | 弱关联维度，允许缺失 | 客户→扩展属性（可选） |

**5. JOIN顺序的重要性**：

通过 `dimension_relation.join_order` 字段确保JOIN顺序正确：

**正确顺序**（客户为主维度，地理/行业为从属维度）：
```sql
FROM dim_date d
CROSS JOIN dim_customer c      -- 主维度（客户）
INNER JOIN dim_geography g     -- 从属维度1（地理）
  ON c.geography_key = g.geography_key
INNER JOIN dim_industry i      -- 从属维度2（行业）
  ON c.industry_key = i.industry_key
```

**错误顺序**（逻辑混乱）：
```sql
FROM dim_geography g           -- 错误：地理作为主表
LEFT JOIN dim_customer c
  ON g.geography_key = c.geography_key
LEFT JOIN dim_industry i
  ON c.industry_key = i.industry_key
```

**6. 进一步优化方案**：

**方案A：事实表驱动（适用于维度组合过大的场景）**

```sql
-- 先从事实表获取实际存在的维度组合
SELECT DISTINCT
  DIM.customer_no,
  DIM.data_date,
  DIM.province,
  DIM.city
FROM (
  -- 只查询指定日期的事实表数据（通过事实表过滤）
  SELECT DISTINCT customer_no
  FROM fact_balance
  WHERE data_date = '2024-01-31'
) FACT
LEFT JOIN dim_customer c ON c.customer_no = FACT.customer_no
CROSS JOIN dim_date d ON d.data_date = '2024-01-31'
LEFT JOIN dim_geography g ON c.geography_key = g.geography_key
```

**优点**：
- 通过事实表过滤，只计算实际存在的客户
- 避免无效的维度组合

**方案B：分区表**

- 事实表按日期分区
- 维度表按常用字段分区
- 查询时利用分区裁剪

**7. 必须包含时间维度的原因**：

- 支持增量更新，避免全量计算
- 确保每次ETL只处理最新数据
- 便于数据追溯和历史版本管理
- 提升查询性能

**8. 错误处理**：

如果用户定义的指标不包含时间维度，系统应提示：

```
错误：指标必须包含时间维度（data_date）
原因：系统采用增量更新机制，需要时间维度进行数据过滤
建议：在基础指标定义时，确保选择data_date维度
```

---

### 第3步：事实表接入

**数据来源**：data_table_def → data_field_def

**接入流程**：
```
1. 选择数据源（data_source_config）
2. 输入表名或从数据源选择表（自动获取表名）
3. 同步表结构（自动填充data_field_def）
4. 配置字段用途（DIMENSION/METRIC）
5. 维度字段绑定到公共维度（dimension_field_code）
6. 度量字段仅标记为METRIC类型（不设置聚合函数）
```

**重要说明**：
- **维度字段**：必须绑定到已定义的公共维度（`dim_field_def.dimension_field_code`）
- **度量字段**：仅标记类型，**聚合函数在定义基础指标时选择**

**自动同步表结构API**：
```json
POST /api/data-tables/sync-schema
{
  "sourceId": 1,
  "tableName": "fact_balance"
}

→ 自动调用DESCRIBE语句获取表结构
→ 填充data_field_def
→ 返回字段列表供用户配置
```

---

### 第4步：基础指标定义

**数据来源**：metric_base_info + data_field_def + data_table_def

**定义流程**：
```
1. 选择事实表（data_table_def）
2. 选择度量字段（data_field_def.field_usage_type='METRIC'）
3. 选择聚合函数（SUM/AVG/COUNT/MIN/MAX）← 在这一步选择！
4. 自动获取维度列表（data_field_def.field_usage_type='DIMENSION'）
5. 选择需要的维度
6. 配置指标基本信息（编码、名称、描述）
7. 预览生成的SQL
8. 保存 → 写入metric_base_info + metric_dimension
```

**聚合函数类型**：

| 聚合函数 | 说明 | SQL实现 | 适用场景 |
|---------|------|---------|----------|
| **SUM** | 求和 | `SUM(metric_field)` | 总收入、总成本 |
| **AVG** | 平均 | `AVG(metric_field)` | 平均余额、平均单价 |
| **COUNT** | 计数 | `COUNT(metric_field)` | 客户数、产品数 |
| **MIN** | 最小值 | `MIN(metric_field)` | 最低利率、最小余额 |
| **MAX** | 最大值 | `MAX(metric_field)` | 最高利率、最大余额 |
| **SUM_DIV_MONTH_DAYS** | 月日均 | `SUM(metric_field) / DAY(LAST_DAY('${etl_date}'))` | 月日均存款 |
| **SUM_DIV_YEAR_DAYS** | 年日均 | `SUM(metric_field) / DAYOFYEAR('${etl_date}')` | 年日均存款 |
| **SUM_DIV_MONTH_BEGIN** | 月初至今日均 | `SUM(metric_field) / DATEDIFF('${etl_date}', 月初)+1` | 月初至今日均 |
| **SUM_DIV_YEAR_BEGIN** | 年初至今日均 | `SUM(metric_field) / DATEDIFF('${etl_date}', 年初)+1` | 年初至今日均 |
| **SUM_DIV_DAYS** | 按N天平均 | `SUM(metric_field) / ${days}` | 按N天平均 |

**重要说明**：
- **所有指标只有一个时间点参数 `${etl_date}`**
- **其他时间点都通过在WHERE子句中筛选时间范围来实现**
- 日期计算函数（如`LAST_DAY`, `DAYOFYEAR`）使用`${etl_date}`而不是事实表的`data_date`

**示例说明**：
- **事实表**：`fact_balance`存储每个客户每日的余额快照（明细数据）
- **指标**："月日均存款余额"通过SUM聚合当月余额后除以当月天数计算得出
- **区别**：事实表存明细，指标通过聚合函数计算汇总值

**基础指标定义界面**：
```
┌─────────────────────────────────────────────────┐
│ 基础指标定义                                    │
├─────────────────────────────────────────────────┤
│ 事实表：[fact_balance ▼]                  │
│                                                 │
│ 度量字段：[balance_amount ▼]                    │
│                                                 │
│ 聚合函数：[SUM_DIV_MONTH_DAYS ▼]  ← 扩展的聚合函数列表   │
│   常用函数：                                      │
│   ○ SUM        求和                             │
│   ○ AVG        平均                             │
│   ○ COUNT      计数                             │
│   ○ MIN        最小值                           │
│   ○ MAX        最大值                           │
│   ─────────────────────────────────────────      │
│   时间窗口函数：                                  │
│   ○ SUM_DIV_MONTH_DAYS     月日均（当月累加÷当月天数）│
│   ○ SUM_DIV_YEAR_DAYS      年日均（当年累加÷当年天数）│
│   ○ SUM_DIV_MONTH_BEGIN    月初至今日均（月初累加÷天数）│
│   ○ SUM_DIV_YEAR_BEGIN     年初至今日均（年初累加÷天数）│
│   ○ SUM_DIV_DAYS           按N天平均（累加÷指定天数）  │
│                                                 │
│ [高级配置]  ← 展开自定义公式                   │
│                                                 │
│ 维度选择：                                        │
│ ☑ customer_no（客户号）                         │
│ ☑ data_date（业务日期）                         │
│ ☐ product_code（产品编码）                      │
│                                                 │
│ 指标编码：[MONTHLY_AVG_BALANCE    ]             │
│ 指标名称：[月日均存款余额           ]             │
│                                                 │
│ [预览SQL]  [保存]                               │
└─────────────────────────────────────────────────┘
```

**生成的SQL**：
```sql
-- 基础指标：日均存款余额
-- 事实表：fact_balance
-- 度量字段：balance_amount
-- 聚合函数：SUM
-- 维度：customer_no, data_date

INSERT INTO metric_calc_result (
  metric_id,
  metric_code,
  metric_value,
  data_date,
  dimension_values,
  dimension_hash,
  etl_date
)
SELECT
  #{metric_id} as metric_id,  -- 示例值：1
  #{metric_code} as metric_code,  -- 示例值：'DAILY_BALANCE_SUM'
  SUM(balance_amount) as metric_value,  ← 使用选择的聚合函数
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  MD5(JSON_OBJECT('cust_no', DIM.customer_no)) as dimension_hash,
  CAST('${etl_date}' AS DATE) as etl_date
FROM (SELECT customer_no, data_date FROM dim_customer CROSS JOIN dim_date) DIM
LEFT JOIN fact_balance FACT
  ON FACT.customer_no = DIM.customer_no
 AND FACT.data_date = DIM.data_date
GROUP BY DIM.data_date, DIM.customer_no;
```

**自动获取维度的SQL**：
```sql
SELECT field_name, dimension_field_code
FROM data_field_def
WHERE table_code = 'fact_balance'
  AND field_usage_type = 'DIMENSION'
ORDER BY display_order;
```

**存储到metric_base_info**：
```sql
INSERT INTO metric_base_info (
  metric_code,
  metric_name,
  metric_level,
  fact_table_code,
  metric_field_code,
  aggregation_type,  ← 存储聚合函数
  ...
) VALUES (
  'DAILY_BALANCE_SUM',
  '日均存款余额',
  0,  -- L0基础指标
  'fact_balance',
  'balance_amount',
  'SUM',  ← 聚合函数
  ...
);
```

---

#### 4.1 基础指标配置示例

##### 示例1：月日均存款余额

```
指标编码：MONTHLY_AVG_BALANCE
指标名称：月日均存款余额
指标层级：L0

事实表：fact_balance
度量字段：balance_amount
聚合函数：SUM_DIV_MONTH_DAYS
时间范围：当月全月（月初 → 月末）
维度：customer_no, data_date

生成的SQL：
```sql
SELECT
  #{metric_id} as metric_id,  -- 示例值：5
  #{metric_code} as metric_code,  -- 示例值：'MONTHLY_AVG_BALANCE'
  (SUM(balance_amount) / DAY(LAST_DAY('${etl_date}'))) as metric_value,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  MD5(JSON_OBJECT('cust_no', DIM.customer_no)) as dimension_hash,
  CAST('${etl_date}' AS DATE) as etl_date
FROM (SELECT customer_no, data_date FROM dim_customer CROSS JOIN dim_date) DIM
LEFT JOIN fact_balance FACT
  ON FACT.customer_no = DIM.customer_no
 AND FACT.data_date = DIM.data_date
WHERE FACT.data_date >= DATE_FORMAT('${etl_date}', '%Y-%m-01')  -- 当月第一天
  AND FACT.data_date <= LAST_DAY('${etl_date}')                -- 当月最后一天
GROUP BY DIM.data_date, DIM.customer_no;

说明：
- SUM(balance_amount): 当月余额累加
- DAY(LAST_DAY('${etl_date}')): 当月天数（如30天）
  - 如 etl_date = '2024-02-15'
  - DAY(LAST_DAY('2024-02-15')) = 29天（2024年2月有29天）
- WHERE子句筛选：当月第一天 → 当月最后一天
- 结果：月日均存款余额
```

##### 示例2：年日均存款余额

```
指标编码：YEARLY_AVG_BALANCE
指标名称：年日均存款余额
指标层级：L0

事实表：fact_balance
度量字段：balance_amount
聚合函数：SUM_DIV_YEAR_DAYS
时间范围：当年全年（年初 → 年末）
维度：customer_no, data_date

生成的SQL：
```sql
SELECT
  #{metric_id} as metric_id,  -- 示例值：6
  #{metric_code} as metric_code,  -- 示例值：'YEARLY_AVG_BALANCE'
  (SUM(balance_amount) / DAYOFYEAR('${etl_date}')) as metric_value,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  ...
FROM (SELECT customer_no, data_date FROM dim_customer CROSS JOIN dim_date) DIM
LEFT JOIN fact_balance FACT
  ON FACT.customer_no = DIM.customer_no
 AND FACT.data_date = DIM.data_date
WHERE FACT.data_date >= DATE_FORMAT('${etl_date}', '%Y-01-01')  -- 当年第一天
  AND FACT.data_date <= DATE_FORMAT('${etl_date}', '%Y-12-31')  -- 当年最后一天
GROUP BY DIM.data_date, DIM.customer_no;

说明：
- SUM(balance_amount): 当年余额累加
- DAYOFYEAR('${etl_date}'): 当年第几天（如365天）
  - 如 etl_date = '2024-02-15'
  - DAYOFYEAR('2024-02-15') = 46
- WHERE子句筛选：当年第一天 → 当年最后一天
- 结果：年日均存款余额
```

##### 示例3：月初至今日均存款

```
指标编码：MONTH_TO_DATE_AVG
指标名称：月初至今日均存款
指标层级：L0

事实表：fact_balance
度量字段：balance_amount
聚合函数：SUM_DIV_MONTH_BEGIN
时间范围：月初至今（月初 → etl_date）
维度：customer_no, data_date

生成的SQL：
```sql
SELECT
  #{metric_id} as metric_id,  -- 示例值：7
  #{metric_code} as metric_code,  -- 示例值：'MONTH_TO_DATE_AVG'
  (
    SUM(balance_amount) /
    (DATEDIFF('${etl_date}', DATE_FORMAT('${etl_date}', '%Y-%m-01')) + 1)
  ) as metric_value,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  ...
FROM (SELECT customer_no, data_date FROM dim_customer CROSS JOIN dim_date) DIM
LEFT JOIN fact_balance FACT
  ON FACT.customer_no = DIM.customer_no
 AND FACT.data_date = DIM.data_date
WHERE FACT.data_date >= DATE_FORMAT('${etl_date}', '%Y-%m-01')  -- 当月第一天
  AND FACT.data_date <= '${etl_date}'                          -- 跑批日期
GROUP BY DIM.data_date, DIM.customer_no;

说明：
- SUM(balance_amount): 当月累加余额
- DATEDIFF('${etl_date}', DATE_FORMAT('${etl_date}', '%Y-%m-01')) + 1: 从月初到当前的天数
  - 如 etl_date = '2024-02-15'
  - DATEDIFF('2024-02-15', '2024-02-01') + 1 = 15天
- WHERE子句筛选：当月第一天 → etl_date
- 结果：月初至今日均存款（动态天数）

如果当前是2月15日：
- 分母 = 15天（不是30天）
- 计算的是2月1日-2月15日的日均余额
```

##### 示例4：年初至今日均存款

```
指标编码：YEAR_TO_DATE_AVG
指标名称：年初至今日均存款
指标层级：L0

事实表：fact_balance
度量字段：balance_amount
聚合函数：SUM_DIV_YEAR_BEGIN
时间范围：年初至今（年初 → etl_date）
维度：customer_no, data_date

生成的SQL：
```sql
SELECT
  #{metric_id} as metric_id,  -- 示例值：8
  #{metric_code} as metric_code,  -- 示例值：'YEAR_TO_DATE_AVG'
  (
    SUM(balance_amount) /
    (DATEDIFF('${etl_date}', DATE_FORMAT('${etl_date}', '%Y-01-01')) + 1)
  ) as metric_value,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  ...
FROM (SELECT customer_no, data_date FROM dim_customer CROSS JOIN dim_date) DIM
LEFT JOIN fact_balance FACT
  ON FACT.customer_no = DIM.customer_no
 AND FACT.data_date = DIM.data_date
WHERE FACT.data_date >= DATE_FORMAT('${etl_date}', '%Y-01-01')  -- 当年第一天
  AND FACT.data_date <= '${etl_date}'                          -- 跑批日期
GROUP BY DIM.data_date, DIM.customer_no;

说明：
- DATEDIFF('${etl_date}', DATE_FORMAT('${etl_date}', '%Y-01-01')) + 1: 从年初到当前的天数
  - 如 etl_date = '2024-02-15'
  - DATEDIFF('2024-02-15', '2024-01-01') + 1 = 46天
- WHERE子句筛选：当年第一天 → etl_date
- 结果：年初至今日均存款（动态天数）
```

##### 示例5：按N天平均

```
指标编码：AVG_BALANCE_7DAYS
指标名称：7日平均存款余额
指标层级：L0

事实表：fact_balance
度量字段：balance_amount
聚合函数：SUM_DIV_DAYS
参数：days = 7
时间范围：最近7天（etl_date往前推6天 → etl_date）
维度：customer_no, data_date

生成的SQL：
```sql
SELECT
  #{metric_id} as metric_id,  -- 示例值：9
  #{metric_code} as metric_code,  -- 示例值：'AVG_BALANCE_7DAYS'
  (SUM(balance_amount) / #{days}) as metric_value,  -- days参数：7
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  ...
FROM (SELECT customer_no, data_date FROM dim_customer CROSS JOIN dim_date) DIM
LEFT JOIN fact_balance FACT
  ON FACT.customer_no = DIM.customer_no
 AND FACT.data_date = DIM.data_date
WHERE FACT.data_date BETWEEN DATE_SUB('${etl_date}', INTERVAL 6 DAY)
                         AND '${etl_date}'
GROUP BY DIM.data_date, DIM.customer_no;

说明：
- 累加最近7天的余额总和
- 除以7得到7日平均
- 如 etl_date = '2024-02-15'
- 筛选范围：DATE_SUB('2024-02-15', INTERVAL 6 DAY) 到 '2024-02-15'
- 实际范围：2024-02-09 到 2024-02-15（共7天）
```

---

#### 4.2 统一时间偏移量控件设计

**设计原则**：整个系统中所有需要设置时间偏移量的地方（基础指标、复合指标子指标配置、汇率日期等），都使用**统一的时间偏移量控件**。

**控件界面**：
```
┌─────────────────────────────────────────────────────────────────┐
│ 时间范围设置                                              ▼    │
├─────────────────────────────────────────────────────────────────┤
│ ○ 当天                                                          │
│ ○ 本月初至今                                                    │
│ ○ 本年至今                                                      │
│ ○ 最近N天  [7] 天                                               │
│ ○ 上月全月                                                      │
│ ○ 上年同月                                                      │
│ ○ 自定义偏移                                                    │
│     起始偏移：[  当月初  ▼]  [+ 0] [单位:月/天]               │
│     结束偏移：[  当前日  ▼]  [+ 0] [单位:月/天]               │
└─────────────────────────────────────────────────────────────────┘
```

**偏移量类型配置**：

| 偏移量类型 | 起始偏移 | 结束偏移 | WHERE子句示例 | 说明 |
|-----------|---------|---------|--------------|------|
| **当天** | 当前日 | 当前日 | `data_date = '${etl_date}'` | 单日数据 |
| **本月初至今** | 当月初 | 当前日 | `data_date >= DATE_FORMAT('${etl_date}', '%Y-%m-01') AND data_date <= '${etl_date}'` | 月初到当前 |
| **本年至今** | 年初 | 当前日 | `data_date >= DATE_FORMAT('${etl_date}', '%Y-01-01') AND data_date <= '${etl_date}'` | 年初到当前 |
| **最近N天** | 当前日-(N-1)天 | 当前日 | `data_date BETWEEN DATE_SUB('${etl_date}', INTERVAL ${N-1} DAY) AND '${etl_date}'` | N天窗口 |
| **上月全月** | 上月初 | 上月末 | `data_date >= DATE_SUB(DATE_FORMAT('${etl_date}', '%Y-%m-01'), INTERVAL 1 MONTH) AND data_date <= DATE_SUB(DATE_FORMAT('${etl_date}', '%Y-%m-01'), INTERVAL 1 DAY)` | 上月完整月 |
| **上年同月** | 上年同月初 | 上年同月末 | `data_date >= DATE_SUB(DATE_FORMAT('${etl_date}', '%Y-%m-01'), INTERVAL 1 YEAR) AND data_date <= DATE_SUB(DATE_FORMAT('${etl_date}', '%Y-%m-01'), INTERVAL 1 YEAR) + INTERVAL 1 MONTH - INTERVAL 1 DAY` | 去年同期 |
| **自定义偏移** | 用户配置 | 用户配置 | 根据配置生成 | 灵活配置 |

**数据存储**：

在`metric_base_info`表中增加字段存储时间范围配置：

```sql
-- 新增字段到metric_base_info
ALTER TABLE metric_base_info ADD COLUMN time_range_config TEXT COMMENT '时间范围配置（JSON格式）';
```

**time_range_config JSON格式**：

```json
{
  "range_type": "MONTH_TO_DATE"
}
```

**range_type 枚举值**：

| range_type | 说明 | 生成的WHERE子句 |
|-----------|------|----------------|
| CURRENT | 当天 | `data_date = '${etl_date}'` |
| MONTH_TO_DATE | 月初至今 | `data_date >= DATE_FORMAT('${etl_date}', '%Y-%m-01') AND data_date <= '${etl_date}'` |
| YEAR_TO_DATE | 年初至今 | `data_date >= DATE_FORMAT('${etl_date}', '%Y-01-01') AND data_date <= '${etl_date}'` |
| LAST_N_DAYS | 最近N天 | `data_date BETWEEN DATE_SUB('${etl_date}', INTERVAL ${custom_days-1} DAY) AND '${etl_date}'` |
| LAST_FULL_MONTH | 上月全月 | `data_date >= DATE_SUB(DATE_FORMAT('${etl_date}', '%Y-%m-01'), INTERVAL 1 MONTH) AND data_date <= DATE_SUB(DATE_FORMAT('${etl_date}', '%Y-%m-01'), INTERVAL 1 DAY)` |
| LAST_MONTH_TO_DATE | 上月同期 | `data_date >= DATE_FORMAT(DATE_SUB('${etl_date}', INTERVAL 1 MONTH), '%Y-%m-01') AND data_date <= DATE_SUB('${etl_date}', INTERVAL 1 MONTH)` |

**注意**：对于`LAST_N_DAYS`，需要在JSON中添加`custom_days`字段：
```json
{
  "range_type": "LAST_N_DAYS",
  "custom_days": 7
}
```

**使用场景**：

1. **基础指标定义时**：配置事实表数据的时间范围
2. **复合指标子指标配置**：配置子指标的时间偏移
3. **汇率日期配置**：配置汇率查询的日期偏移
4. **预警规则配置**：配置预警对比的时间范围

**SQL生成规则**：

系统根据`time_range_config`自动生成WHERE子句：

```javascript
// 伪代码：根据时间范围配置生成WHERE子句
function generateTimeRangeWhereClause(config, etl_date) {
  const { range_type, custom_days } = JSON.parse(config);

  switch(range_type) {
    case 'CURRENT':
      return `data_date = '${etl_date}'`;

    case 'MONTH_TO_DATE':
      return `data_date >= DATE_FORMAT('${etl_date}', '%Y-%m-01') AND data_date <= '${etl_date}'`;

    case 'YEAR_TO_DATE':
      return `data_date >= DATE_FORMAT('${etl_date}', '%Y-01-01') AND data_date <= '${etl_date}'`;

    case 'LAST_N_DAYS':
      return `data_date BETWEEN DATE_SUB('${etl_date}', INTERVAL ${custom_days - 1} DAY) AND '${etl_date}'`;

    case 'LAST_FULL_MONTH':
      return `data_date >= DATE_SUB(DATE_FORMAT('${etl_date}', '%Y-%m-01'), INTERVAL 1 MONTH)
              AND data_date <= DATE_SUB(DATE_FORMAT('${etl_date}', '%Y-%m-01'), INTERVAL 1 DAY)`;

    case 'LAST_MONTH_TO_DATE':
      return `data_date >= DATE_FORMAT(DATE_SUB('${etl_date}', INTERVAL 1 MONTH), '%Y-%m-01')
              AND data_date <= DATE_SUB('${etl_date}', INTERVAL 1 MONTH)`;

    default:
      throw new Error(`不支持的时间范围类型: ${range_type}`);
  }
}
```

**重要说明**：
- 系统只支持预定义的`range_type`，不支持自定义offset配置
- 如需其他时间范围，请联系系统管理员添加新的`range_type`枚举值

---

### 第5步：复合指标定义

**数据来源**：metric_base_info + metric_component + metric_dimension

**定义流程**：
```
1. 输入指标基本信息（编码、名称）
2. 选择子指标（从已有指标中选择）
3. 配置子指标参数：
     • 中文别名（用于公式展示）
   • 时间偏移量（当月、上月、上月末、上年末、1个月前、12个月前等）
   • 币种折算（如果有币种维度）
4. 编写公式表达式（使用子指标别名）
5. 系统自动计算公共维度（子指标维度取交集）
6. 系统校验：
   ✓ 循环依赖检测
   ✓ 公式语法校验
   ✓ 维度交集校验
7. 预览生成的SQL
8. 保存 → 写入metric_base_info + metric_component + metric_dimension
```

**循环依赖检测**：

在保存复合指标前，系统必须检测是否存在循环依赖：

```java
/**
 * 检测指标循环依赖
 * @param metricId 当前指标ID
 * @param metricCode 当前指标编码
 * @return 是否存在循环依赖
 */
public boolean detectCircularDependency(Long metricId, String metricCode) {
    Set<Long> visited = new HashSet<>();
    Set<Long> recursionStack = new HashSet<>();

    return hasCircularDependency(metricId, visited, recursionStack);
}

/**
 * 递归检测循环依赖
 */
private boolean hasCircularDependency(Long currentMetricId, Set<Long> visited, Set<Long> recursionStack) {
    // 如果当前指标已在递归栈中，说明存在循环
    if (recursionStack.contains(currentMetricId)) {
        return true;  // 检测到循环依赖
    }

    // 如果已访问过且不在递归栈中，说明是正常依赖
    if (visited.contains(currentMetricId)) {
        return false;  // 无循环依赖
    }

    // 标记为已访问，加入递归栈
    visited.add(currentMetricId);
    recursionStack.add(currentMetricId);

    // 查询当前指标的所有子指标
    List<Long> componentIds = metricComponentMapper.selectByParentId(currentMetricId);

    // 递归检查每个子指标
    for (Long componentId : componentIds) {
        if (hasCircularDependency(componentId, visited, recursionStack)) {
            return true;
        }
    }

    // 从递归栈中移除
    recursionStack.remove(currentMetricId);

    return false;
}
```

**循环依赖场景示例**：

| 场景 | 说明 | 结果 |
|------|------|------|
| 指标A引用指标B | A → B | ✅ 正常 |
| 指标A引用指标B，指标B引用指标C | A → B → C | ✅ 正常 |
| 指标A引用指标B，指标B又引用指标A | A → B → A | ❌ 循环依赖 |
| 指标A引用指标B和C，指标B引用D，指标D引用A | A → B → D → A | ❌ 循环依赖 |

**错误处理**：

如果检测到循环依赖，系统应：

```json
{
  "success": false,
  "errorCode": "CIRCULAR_DEPENDENCY_DETECTED",
  "errorMessage": "检测到循环依赖",
  "details": {
    "circularPath": ["PROFIT_RATIO", "NET_PROFIT", "GROSS_PROFIT", "PROFIT_RATIO"],
    "suggestion": "请检查指标依赖关系，确保不形成循环引用"
  }
}
```

**公式语法校验**：

在保存复合指标前，系统必须校验公式表达式的语法正确性：

```java
/**
 * 校验公式语法
 * @param formulaExpression 公式表达式
 * @param componentAliases 子指标别名列表
 * @return 校验结果
 */
public FormulaValidationResult validateFormula(String formulaExpression, List<String> componentAliases) {
    FormulaValidationResult result = new FormulaValidationResult();

    // 1. 校验括号匹配
    int bracketCount = 0;
    for (char c : formulaExpression.toCharArray()) {
        if (c == '(') bracketCount++;
        else if (c == ')') bracketCount--;
        if (bracketCount < 0) {
            result.addError("括号不匹配：')'数量多于'('");
            return result;
        }
    }
    if (bracketCount != 0) {
        result.addError("括号不匹配：'('数量多于')'");
        return result;
    }

    // 2. 校验非法字符
    String allowedChars = "0123456789.+-*/() ";
    String allowedNames = String.join(" ", componentAliases);

    for (int i = 0; i < formulaExpression.length(); i++) {
        char c = formulaExpression.charAt(i);

        // 允许数字和运算符
        if (allowedCharDIM.indexOf(c) >= 0) continue;

        // 允许子指标别名（单词边界匹配）
        boolean isValidAlias = false;
        for (String alias : componentAliases) {
            if (formulaExpression.substring(i).startsWith(alias)) {
                isValidAlias = true;
                i += alias.length() - 1;  // 跳过别名长度
                break;
            }
        }

        if (!isValidAlias) {
            result.addError("非法字符或未定义的标识符: " + c);
            return result;
        }
    }

    // 3. 校验子指标别名是否都使用
    Set<String> usedAliases = extractUsedAliases(formulaExpression, componentAliases);
    Set<String> requiredAliases = new HashSet<>(componentAliases);

    // 允许部分子指标不使用（用户可能分步配置）
    // 但如果使用了不存在的别名，则报错
    for (String usedAlias : usedAliases) {
        if (!componentAliaseDIM.contains(usedAlias)) {
            result.addError("公式中使用了未定义的别名: " + usedAlias);
        }
    }

    // 4. 校验语法规则
    // 不允许连续运算符（如 "A++B", "A*/B"）
    if (formulaExpression.matches(".*[+\\-*/]{2,}.*")) {
        result.addError("公式包含连续运算符");
    }

    // 不允许以运算符开头或结尾
    if (formulaExpression.matches("^[+\\-*/].*|.*[+\\-*/]$")) {
        result.addError("公式不能以运算符开头或结尾");
    }

    return result;
}

/**
 * 从公式中提取使用的别名
 */
private Set<String> extractUsedAliases(String formula, List<String> aliases) {
    Set<String> usedAliases = new HashSet<>();

    for (String alias : aliases) {
        // 使用单词边界匹配
        if (formula.matches(".*\\b" + alias + "\\b.*")) {
            usedAliaseDIM.add(alias);
        }
    }

    return usedAliases;
}
```

**公式语法规则**：

| 规则 | 说明 | 正确示例 | 错误示例 |
|------|------|---------|---------|
| 括号匹配 | '('和')'数量必须相等 | `(A+B)*C` | `((A+B)*C` |
| 运算符 | 支持`+ - * / ( )` | `A+B/C` | `A^B`, `A%B` |
| 连续运算符 | 不允许连续运算符 | `A+B` | `A++B`, `A*/B` |
| 别名引用 | 只能使用已定义的子指标别名 | `净利润+总收入` | `净利润+未定义指标` |
| 运算符位置 | 不能以运算符开头或结尾 | `A+B` | `+A+B`, `A+B+` |

**支持的函数**（可选）：

如果需要支持更多函数，可以在公式语法校验中添加：

| 函数 | 说明 | 示例 |
|------|------|------|
| ABS | 绝对值 | `ABS(净利润)` |
| ROUND | 四舍五入 | `ROUND(利润率, 2)` |
| IFNULL | 空值处理 | `IFNULL(A, 0)` |
| CASE | 条件判断 | `CASE WHEN A>0 THEN A ELSE 0 END` |

**注意**：当前版本仅支持基本运算，如需支持函数，请联系系统管理员扩展。

---

#### 公式语法校验错误提示

**完整的错误响应格式**：

```java
/**
 * 公式校验结果
 */
@Data
public class FormulaValidationResult {
    private boolean valid;           // 是否有效
    private List<String> errors;     // 错误列表
    private List<String> warnings;   // 警告列表
    private List<String> suggestions; // 修正建议
}
```

**常见错误及提示**：

| 错误类型 | 错误码 | 错误消息 | 示例 | 修正建议 |
|---------|-------|---------|------|---------|
| 括号不匹配 | `FORMULA_BRACKET_MISMATCH` | 括号不匹配：')'数量多于'(' | `(A+B)*C` | 检查并补全括号 |
| 连续运算符 | `FORMULA_CONSECUTIVE_OPERATORS` | 公式包含连续运算符 | `A++B`, `A*/B` | 删除多余运算符或添加括号 |
| 非法字符 | `FORMULA_INVALID_CHAR` | 非法字符或未定义的标识符 | `A@B` | 检查公式中的特殊字符 |
| 未定义别名 | `FORMULA_UNDEFINED_ALIAS` | 公式中使用了未定义的别名 | `净利润+未定义指标` | 检查别名是否正确或先添加该子指标 |
| 运算符位置 | `FORMULA_OPERATOR_POSITION` | 公式不能以运算符开头或结尾 | `+A+B` | 移除开头或结尾的运算符 |
| 公式为空 | `FORMULA_EMPTY` | 公式表达式不能为空 | `` | 输入有效的公式表达式 |
| 别名冲突 | `FORMULA_ALIAS_CONFLICT` | 子指标别名冲突 | `净利润`和`净利润2`实际相同 | 修改别名使其唯一 |

**错误响应示例**：

**示例1：括号不匹配**

```json
{
  "success": false,
  "code": 400,
  "errorCode": "FORMULA_BRACKET_MISMATCH",
  "message": "括号不匹配",
  "details": {
    "formula": "(净利润 + 总收入 * 净利润",
    "errorPosition": 23,
    "errorDescription": "括号不匹配：'('数量多于')'，缺少1个')'",
    "suggestion": "请在公式末尾添加')'"
  }
}
```

**示例2：使用未定义的别名**

```json
{
  "success": false,
  "code": 400,
  "errorCode": "FORMULA_UNDEFINED_ALIAS",
  "message": "公式中使用了未定义的别名",
  "details": {
    "formula": "净利润 + 未定义指标",
    "undefinedAliases": ["未定义指标"],
    "definedAliases": ["净利润", "总收入"],
    "suggestion": "请检查'未定义指标'是否拼写错误，或先添加该子指标"
  }
}
```

**示例3：连续运算符**

```json
{
  "success": false,
  "code": 400,
  "errorCode": "FORMULA_CONSECUTIVE_OPERATORS",
  "message": "公式包含连续运算符",
  "details": {
    "formula": "净利润++总收入",
    "errorPosition": 9,
    "errorDescription": "发现连续运算符'++'",
    "suggestion": "请删除多余的运算符或添加括号：'净利润+总收入'"
  }
}
```

**示例4：运算符位置错误**

```json
{
  "success": false,
  "code": 400,
  "errorCode": "FORMULA_OPERATOR_POSITION",
  "message": "公式不能以运算符开头或结尾",
  "details": {
    "formula": "+净利润-总收入*",
    "errorPositions": [0, 10],
    "suggestion": "移除开头的'+'和末尾的'*'，应为：'净利润-总收入'"
  }
}
```

**示例5：公式为空**

```json
{
  "success": false,
  "code": 400,
  "errorCode": "FORMULA_EMPTY",
  "message": "公式表达式不能为空",
  "details": {
    "formula": "",
    "suggestion": "请输入有效的公式表达式，如：'净利润+总收入'"
  }
}
```

**警告提示（非阻塞）**：

```json
{
  "success": true,
  "code": 200,
  "message": "校验通过（含警告）",
  "data": {
    "valid": true,
    "warnings": [
      "部分子指标未使用：您添加了'净利润'和'总收入'，但公式中只使用了'净利润'"
    ],
    "suggestions": [
      "检查是否忘记添加'总收入'到公式中",
      "或删除不需要的子指标配置"
    ]
  }
}
```

**校验通过**：

```json
{
  "success": true,
  "code": 200,
  "message": "公式校验通过",
  "data": {
    "valid": true,
    "parsedFormula": "(净利润 / 总收入) * 100",
    "usedAliases": ["净利润", "总收入"]
  }
}
```

**前端UI提示建议**：

```javascript
// 前端实时校验提示
function showFormulaError(validationResult) {
  if (!validationResult.valid) {
    // 显示错误提示
    errorMessage.innerHTML = `
      <div class="error-icon">⚠️</div>
      <div class="error-details">
        <div class="error-title">${validationResult.errors[0]}</div>
        <div class="error-suggestion">${validationResult.suggestions[0]}</div>
      </div>
    `;
    submitButton.disabled = true;
  } else if (validationResult.warnings.length > 0) {
    // 显示警告提示（但允许提交）
    warningMessage.innerHTML = `
      <div class="warning-icon">💡</div>
      <div class="warning-details">
        <div class="warning-title">提示：${validationResult.warnings[0]}</div>
      </div>
    `;
    submitButton.disabled = false;
  } else {
    // 校验通过
    submitButton.disabled = false;
  }
}
```

---

**复合指标定义界面**：
```
┌─────────────────────────────────────────────────────────────────┐
│ 复合指标定义                                                     │
├─────────────────────────────────────────────────────────────────�
│ 指标编码：[PROFIT_RATIO            ]                             │
│ 指标名称：[利润率                   ]                             │
├─────────────────────────────────────────────────────────────────�
│ 子指标选择：                                                      │
│ ┌─────────────────────────────────────────────────────────────┐│
│ │ 序号 │ 子指标       │ 别名      │ 时间偏移  │ 币种折算      ││
│ ├──────┼──────────────┼───────────┼───────────┼─────────────┤│
│ │  1   │ 日均存款余额  │ 存款余额  │ 当月      │ 不折算      ││
│ │  2   │ 贷款余额      │ 贷款余额  │ 当月      │ 不折算      ││
│ │  3   │ 净利润        │ 净利润    │ 上月      │ 折USD(上月末)││
│ │  4   │ 总收入        │ 总收入    │ 上月      │ 折USD(上月末)││
│ └─────────────────────────────────────────────────────────────┘│
│ [+ 添加子指标]                                                   │
├─────────────────────────────────────────────────────────────────�
│ 公式表达式：                                                     │
│ (净利润 / 总收入) * 100                                          │
│                                                                 │
│ 公式说明：                                                       │
│ • 使用子指标的【别名】进行引用                                   │
│ • 支持基本运算：+ - * / ( )                                    │
│ • 系统自动替换为子指标的实际计算值                               │
├─────────────────────────────────────────────────────────────────�
│ [预览SQL]  [保存]                                               │
└─────────────────────────────────────────────────────────────────┘
```

**子指标配置详情**：

点击"添加子指标"后弹出配置对话框：

```
┌─────────────────────────────────────────────────────────────────┐
│ 子指标配置                                                       │
├─────────────────────────────────────────────────────────────────�
│ 选择子指标：[日均存款余额 ▼]                                    │
│                                                                 │
│ 中文别名：[存款余额               ]  ← 用于公式展示              │
│                                                                 │
│ 时间偏移量：[当月 ▼]                                             │
│   ○ 当月（当前ETL日期）                                         │
│   ○ 上月（ETL日期-1月）                                         │
│   ○ 上月末（上月最后一天）                                      │
│   ○ 上年末（去年最后一天）                                      │
│   ○ 1个月前（ETL日期-1月）                                      │
│   ○ 3个月前（ETL日期-3月）                                      │
│   ○ 12个月前（ETL日期-12月，去年同期）                          │
│   ○ 年初（当前年第一天）                                        │
│   ○ 年末（当前年最后一天）                                      │
│                                                                 │
│ 币种折算（如果指标包含币种维度）：                               │
│ ○ 不折算                                                        │
│ ● 折算为币种：[USD ▼]                                          │
│   汇率日期：[上月末 ▼]  ← 使用上月末的汇率进行折算              │
│                                                                 │
│ [确定]  [取消]                                                  │
└─────────────────────────────────────────────────────────────────┘
```

**时间偏移量配置说明**：

| 时间偏移 | 说明 | SQL实现 |
|---------|------|---------|
| 当月 | 使用当前ETL日期 | `data_date = '${etl_date}'` |
| 上月 | ETL日期往前推1个月 | `data_date = DATE_ADD('${etl_date}', INTERVAL -1 MONTH)` |
| 上月末 | 上月的最后一天 | `data_date = LAST_DAY(DATE_ADD('${etl_date}', INTERVAL -1 MONTH))` |
| 上年末 | 去年的最后一天 | `data_date = DATE_ADD('${etl_date}', INTERVAL -1 YEAR)` 然后取年末 |
| 1个月前 | ETL日期往前推1个月（同上月） | `data_date = DATE_ADD('${etl_date}', INTERVAL -1 MONTH)` |
| 12个月前 | ETL日期往前推12个月（同比） | `data_date = DATE_ADD('${etl_date}', INTERVAL -12 MONTH)` |
| 年初 | 当前年的第一天 | `data_date = DATE_FORMAT('${etl_date}', '%Y-01-01')` |
| 年末 | 当前年的最后一天 | `data_date = DATE_FORMAT('${etl_date}', '%Y-12-31')` |

**币种折算配置说明**：

当子指标包含币种维度（如currency）时，可以配置币种折算：

| 配置项 | 说明 | 示例 |
|-------|------|------|
| 不折算 | 保持原始币种 | 各币种分别计算 |
| 折USD | 折算为美元 | 所有币种折算为USD后汇总 |
| 折CNY | 折算为人民币 | 所有币种折算为CNY后汇总 |
| 汇率日期 | 使用哪天的汇率 | 上月末、上年末、当月等 |

**示例**：

子指标"净利润"配置：
- 时间偏移：上月
- 币种折算：折USD
- 汇率日期：上月末

**说明**：
- 假设净利润指标已包含币种维度（currency），计算结果存储在metric_calc_result中
- 需要将不同币种的净利润折算为USD

生成的SQL：
```sql
LEFT JOIN (
  /* 净利润：上月数据，按币种折算为USD */
  SELECT
    data_date,
    customer_no,
    SUM(CASE WHEN currency_code = 'USD' THEN metric_value
             WHEN currency_code = 'CNY' THEN metric_value / exchange_rate
             WHEN currency_code = 'EUR' THEN metric_value / exchange_rate
             ELSE metric_value / exchange_rate
             END) AS 净利润
  FROM (
    /* 基础指标：净利润 (ID: 303) - 上月数据 */
    SELECT
      M.data_date,
      JSON_UNQUOTE(JSON_EXTRACT(M.dimension_values, '$.customer_no')) AS customer_no,
      JSON_UNQUOTE(JSON_EXTRACT(M.dimension_values, '$.currency_code')) AS currency_code,
      M.metric_value
    FROM metric_calc_result M
    WHERE M.metric_id = 303
      AND M.data_date = DATE_ADD('${etl_date}', INTERVAL -1 MONTH)
  ) BASE_DATA
  LEFT JOIN (
    /* 获取上月末各币种对USD的汇率 */
    SELECT
      source_currency,
      exchange_rate
    FROM exchange_rate
    WHERE data_date = LAST_DAY(DATE_ADD('${etl_date}', INTERVAL -1 MONTH))
      AND target_currency = 'USD'
  ) E ON E.source_currency = BASE_DATA.currency_code
  GROUP BY data_date, customer_no
) M1 ON M1.data_date = DIM.data_date
   AND M1.customer_no = DIM.customer_no
```

**metric_component表结构**：

参见第2.2.8节"指标组成关系表"中的表结构定义。

**公共维度计算和存储规则**：

**1. 维度交集计算流程**：

当用户定义复合指标时：
1. 系统获取所有子指标的维度列表（从 metric_dimension 表查询）
2. 计算所有子指标维度的交集
3. 将交集展示给用户
4. 用户从交集中选择需要的维度
5. 保存到 metric_dimension 表，dim_source = 'AUTO'

**2. 维度交集计算SQL**：

参见第2.2.10节"指标维度关系表"中的**维度交集计算SQL**及说明。

**交集计算说明**：
- 统计每个维度在所有子指标中出现的次数
- 只保留出现次数等于子指标总数的维度（即所有子指标都有的维度）
- 这就是维度交集

**3. 示例**：

假设：
- 子指标1（净利润）的维度：customer_no、data_date、currency
- 子指标2（总收入）的维度：customer_no、data_date、product_type

**交集计算结果**：customer_no、data_date

**用户选择**：customer_no、data_date

**存储到 metric_dimension**：

| metric_id | dim_field_code | dim_source | 说明 |
|-----------|----------------|------------|------|
| 100 | dim01_custno | AUTO | 自动计算的交集维度 |
| 100 | dim02_date | AUTO | 自动计算的交集维度 |

**4. 基础指标维度选择流程**：

当用户定义基础指标时：
1. 系统从事实表字段配置中获取所有维度（data_field_def WHERE field_usage_type='DIMENSION'）
2. 将可用维度展示给用户
3. 用户选择需要的维度
4. 保存到 metric_dimension 表，dim_source = 'MANUAL'

---

#### 5.1 复合指标配置示例

##### 示例1：利润率（简单复合指标）

```
指标编码：PROFIT_RATIO
指标名称：利润率
指标层级：L1（自动计算，因为两个子指标都是L0）

子指标配置：
1. 净利润（上月，折USD，上月末汇率）
   - metric_id: 303
   - metric_level: 0
   - 别名：净利润_上月
   - time_offset_type: LAST_MONTH
   - currency_conversion: 1
   - target_currency: USD

2. 总收入（上月，折USD，上月末汇率）
   - metric_id: 96
   - metric_level: 0
   - 别名：总收入_上月
   - time_offset_type: LAST_MONTH
   - currency_conversion: 1
   - target_currency: USD

公式：(净利润_上月 / 总收入_上月) * 100

指标层级计算：MAX(0, 0) + 1 = 1
```

---

##### 示例2：存货周转率（复杂复合指标）

```
指标编码：INVENTORY_TURNOVER
指标名称：存货周转率
指标层级：L2（自动计算）

子指标配置：
1. 营业成本（当月，不折算）
   - 这是一个L1复合指标
   - = 业务条线1成本 + 业务条线2成本 + 业务条线3成本
   - 别名：营业成本

2. 存货余额（当月，不折算）
   - 这是一个L0基础指标
   - fact_table: fact_inventory
   - metric_field: inventory_amount
   - aggregation: SUM
   - 别名：存货余额

公式：(营业成本 / 存货余额) * 100

指标层级计算：MAX(1, 0) + 1 = 2

说明：复合指标引用了另一个复合指标，自动升级为L2
```

---

##### 示例3：收入同比增加额（同指标多次使用）

```
指标编码：INCOME_YOY_GROWTH
指标名称：收入同比增加额
指标层级：L1

子指标配置：
1. 总收入（当月，不折算）
   - metric_id: 96
   - 别名：总收入_当月
   - time_offset_type: CURRENT

2. 总收入（12个月前，不折算）
   - metric_id: 96（同一个指标）
   - 别名：总收入_上年同期
   - time_offset_type: MONTH_OFFSET
   - time_offset_value: -12

公式：总收入_当月 - 总收入_上年同期

说明：
- 同一个指标"总收入"添加了2次
- 使用不同时间偏移（当月 vs 12个月前）
- 别名自动添加后缀区分
- 计算同比增加额
```

---

##### 示例4：环比增长率（同指标多次使用）

```
指标编码：MONTH_OVER_MONTH_GROWTH
指标名称：环比增长率
指标层级：L1

子指标配置：
1. 净利润（当月，不折算）
   - 别名：净利润_当月

2. 净利润（上月，不折算）
   - 别名：净利润_上月

公式：(净利润_当月 - 净利润_上月) / 净利润_上月 * 100

说明：
- 计算环比增长率
- 公式：((本月 - 上月) / 上月) * 100
```

---

##### 示例5：季度平均净利润（多时间点平均）

```
指标编码：QUARTER_AVG_PROFIT
指标名称：季度平均净利润
指标层级：L1

子指标配置：
1. 净利润（当月，不折算）
   - 别名：净利润_当月
   - time_offset: CURRENT

2. 净利润（1个月前，不折算）
   - 别名：净利润_上月
   - time_offset: LAST_MONTH

3. 净利润（2个月前，不折算）
   - 别名：净利润_2个月前
   - time_offset: MONTH_OFFSET
   - time_offset_value: -2

公式：(净利润_当月 + 净利润_上月 + 净利润_2个月前) / 3

说明：
- 同一个指标"净利润"添加了3次
- 分别使用当月、上月、2个月前的数据
- 计算3个月的平均值（季度平均）
```

---

#### 5.2 复合指标核心功能说明

##### 5.2.1 指标层级自动计算

系统自动计算新指标的层级：
```
metric_level = MAX(子指标.metric_level) + 1
```

**示例**：
- 子指标都是L0（基础指标）→ 新指标为L1
- 子指标包含L1和L0 → 新指标为L2
- 子指标包含L2、L1、L0 → 新指标为L3

**实现SQL**：
```sql
-- 保存复合指标时自动计算层级
UPDATE metric_base_info
SET metric_level = (
  SELECT COALESCE(MAX(metric_level), 0) + 1
  FROM metric_component mc
  INNER JOIN metric_base_info mbi ON mc.component_metric_id = mbi.id
  WHERE mc.metric_id = #{metricId}
)
WHERE id = #{metricId};
```

---

##### 5.2.2 同一指标多次添加

**功能**：允许选择同一个指标多次，每次添加自动生成不同别名

**别名规则**：
```
第1次：净利润
第2次：净利润2
第3次：净利润3
...
```

**应用场景**：计算同比、环比等需要同一指标不同时间的数据

**实现逻辑**：
```javascript
// 检测同一指标添加次数
function getNextAliasNumber(metricId) {
  const count = SELECT COUNT(*)
  FROM metric_component
  WHERE component_metric_id = metricId;

  if (count === 0) return '';  // 第1次，不加后缀
  return count + 1;  // 第2次返回2，第3次返回3
}
```

---

##### 5.2.3 时间偏移自动调整别名

**功能**：点选时间偏移量时，自动调整别名格式

**别名规则**：
```
格式：{指标名称}_{偏移量中文描述}

时间偏移 → 别名后缀
当月 → （空，不加后缀）
上月 → _上月
上月末 → _上月末
上年末 → _上年末
1个月前 → _上月
3个月前 → _3个月前
12个月前 → _上年同期
年初 → _年初
年末 → _年末
```

**示例**：

选择子指标"净利润"，配置时间偏移：
```
当月 → 净利润
上月 → 净利润_上月
上月末 → 净利润_上月末
上年末 → 净利润_上年末
12个月前 → 净利润_上年同期
```

**公式同步调整**：
```
配置前公式：(净利润 / 总收入) * 100

选择"上月"偏移后，公式自动更新为：
(净利润_上月 / 总收入) * 100
```

---

##### 5.2.4 基于中文别名的公式生成

**规则**：
- 公式使用子指标的**中文别名**进行编写
- 系统自动将别名替换为SQL中的实际字段引用
- 支持基本运算符：`+`、`-`、`*`、`/`、`(`、`)`

**示例**：
```
配置的子指标：
├── 净利润_上月（metric_id: 303, time_offset: LAST_MONTH）
├── 总收入_上月（metric_id: 96, time_offset: LAST_MONTH）
└── 净利润_上年同期（metric_id: 303, time_offset: LAST_YEAR_END）

编写的公式：
(净利润_上月 / 总收入_上月) * 100

生成的SQL片段：
((M1.净利润_上月 / M2.总收入_上月) * 100)
```

**SQL生成逻辑**：

```java
/**
 * 将基于中文别名的公式转换为SQL
 *
 * 重要：必须使用单词边界匹配，避免误替换
 * 例如：别名"净利润"不应替换"净利润_上月"中的"净利润"部分
 */
public String convertFormulaToSQL(String formula, List<MetricComponent> components) {
    String sql = formula;

    // 按别名长度降序排序，避免短别名误替换长别名的一部分
    // 例如：先替换"净利润_上月"，再替换"净利润"
    components.sort((a, b) -> b.getComponentAlias().length() - a.getComponentAlias().length());

    for (MetricComponent component : components) {
        String alias = component.getComponentAlias();
        String tableRef = "M" + component.getComponentOrder();

        // 使用单词边界正则表达式精确替换别名
        // \\b表示单词边界，确保只替换完整的别名
        String pattern = "\\b" + alias + "\\b";
        String replacement = tableRef + "." + alias;

        sql = sql.replaceAll(pattern, replacement);
    }

    return sql;
}
```

**替换逻辑说明**：

| 原公式 | 替换后 | 说明 |
|--------|--------|------|
| `(净利润 / 总收入) * 100` | `(M1.净利润 / M2.总收入) * 100` | 简单别名 |
| `(净利润_上月 / 总收入_上月) * 100` | `(M1.净利润_上月 / M2.总收入_上月) * 100` | 带后缀的别名 |
| `净利润1 + 净利润2` | `M1.净利润1 + M2.净利润2` | 带数字后缀 |

**错误示例（避免）**：

```java
// ❌ 错误做法：使用简单的replaceAll
sql = sql.replaceAll("净利润", "M1.净利润");

// 问题：会将"净利润_上月"错误替换为"M1.净利润_上月"
// 结果：M1.M1.净利润_上月  // 错误！双重替换
```

**正确做法**：

```java
// ✅ 正确做法：使用单词边界匹配
sql = sql.replaceAll("\\b净利润\\b", "M1.净利润");

// 结果："净利润_上月"不会被替换，因为不是完整的单词
// "净利润_上月"需要单独匹配"\\b净利润_上月\\b"
```

**按长度排序的重要性**：

假设子指标别名列表：`["净利润", "净利润_上月", "总收入"]`

| 排序方式 | 替换顺序 | 结果 |
|---------|---------|------|
| ❌ 不排序 | 净利润 → 总收入 → 净利润_上月 | "净利润_上月"被部分替换为"M1.净利润_上月" |
| ✅ 按长度降序 | 净利润_上月 → 净利润 → 总收入 | 每个别名都被正确替换 |

**别名冲突处理**：

如果存在别名冲突（如"净利润"和"净利润2"），系统应：

```java
// 检测别名冲突
Set<String> aliases = new HashSet<>();
for (MetricComponent component : components) {
    String alias = component.getComponentAlias();

    // 检查是否是其他别名的子串
    for (String existingAlias : aliases) {
        if (aliaDIM.contains(existingAlias) || existingAliaDIM.contains(alias)) {
            throw new BusinessException("别名存在冲突：" + existingAlias + " vs " + alias);
        }
    }

    aliases.add(alias);
}
```

---

#### 5.3 日期计算函数参考

| 函数 | 说明 | 示例（etl_date='2024-02-15'） | 结果 |
|------|------|------|------|
| `DATE_FORMAT(date, '%Y-%m-01')` | 当月第一天 | DATE_FORMAT('2024-02-15', '%Y-%m-01') | '2024-02-01' |
| `DATE_FORMAT(date, '%Y-01-01')` | 当年第一天 | DATE_FORMAT('2024-02-15', '%Y-01-01') | '2024-01-01' |
| `LAST_DAY(date)` | 当月最后一天 | LAST_DAY('2024-02-15') | '2024-02-29' |
| `DAY(LAST_DAY(date))` | 当月天数 | DAY(LAST_DAY('2024-02-15')) | 29 |
| `DAYOFYEAR(date)` | 当年第几天 | DAYOFYEAR('2024-02-15') | 46 |
| `DATEDIFF(date1, date2)` | 日期天数差 | DATEDIFF('2024-02-15', '2024-02-01') | 14 |
| `DATE_ADD(date, INTERVAL n MONTH)` | 往后推n月 | DATE_ADD('2024-02-15', INTERVAL -1 MONTH) | '2024-01-15' |
| `DATE_SUB(date, INTERVAL n DAY)` | 往前推n天 | DATE_SUB('2024-02-15', INTERVAL 7 DAY) | '2024-02-08' |

---

### 第6章：脚本管理

#### 6.1 按层级生成脚本

**数据来源**：metric_script表

**生成规则**：
- **L0脚本**：所有基础指标（metric_level=0）的INSERT SQL
- **L1脚本**：所有依赖L0的复合指标（metric_level=1）的INSERT SQL
- **L2脚本**：所有依赖L1的复合指标（metric_level=2）的INSERT SQL
- **L3脚本**：所有依赖L2的复合指标（metric_level=3）的INSERT SQL

**脚本结构**：
```sql
-- ============================================
-- 指标计算脚本 - L0层级（基础指标）
-- 生成时间：2024-01-31 10:00:00
-- ============================================

SET @etl_date = '2024-01-31';
SET @delete_count = 0;

-- 基础指标1：日均存款余额
DELETE FROM metric_calc_result
WHERE metric_id = 1 AND data_date = CAST(@etl_date AS DATE);
SET @delete_count = @delete_count + ROW_COUNT();

INSERT INTO metric_calc_result (...)
SELECT ... FROM fact_balance ...;

-- 基础指标2：总收入
DELETE FROM metric_calc_result
WHERE metric_id = 2 AND data_date = CAST(@etl_date AS DATE);
SET @delete_count = @delete_count + ROW_COUNT();

INSERT INTO metric_calc_result (...)
SELECT ... FROM fact_income ...;

SELECT CONCAT('L0脚本执行完成，删除', @delete_count, '条旧数据') AS result;
```

**生成脚本API**：
```json
POST /api/metric/scripts/generate
{
  "metricLevel": 0
}

Response:
{
  "success": true,
  "data": {
    "scriptContent": "-- L0层级脚本\nDELETE FROM...",
    "scriptId": 10,
    "scriptHash": "abc123..."
  }
}
```

#### 3.6.2 手工批量执行

**执行流程**：
```
1. 选择脚本层级（L0/L1/L2/L3）
2. 选择ETL日期
3. 点击"执行"按钮
4. 系统执行脚本并返回结果
5. 记录执行日志到metric_script_exec_log
```

**执行脚本API**：
```json
POST /api/metric/scripts/execute
{
  "scriptId": 10,
  "etlDate": "2024-01-31",
  "execType": "MANUAL"
}

Response:
{
  "success": true,
  "execLogId": 1001,
  "result": {
    "execStatus": "SUCCESS",
    "affectedRows": 50000,
    "execDurationMs": 15000
  }
}
```

#### 3.6.3 推送调度平台

**支持的平台**：
- Apache DolphinScheduler
- Apache Airflow
- 自研调度平台

**推送配置**：
```json
{
  "platform": "DOLPHINSCHEDULER",
  "apiUrl": "http://scheduler:12345/dolphinscheduler",
  "token": "xxx",
  "workflowName": "metric_calc_l0",
  "cronExpression": "0 2 * * * ?",
  "scriptContent": "-- L0脚本\n..."
}
```

**推送API**：
```json
POST /api/metric/scripts/push-to-scheduler
{
  "scriptId": 10,
  "platform": "DOLPHINSCHEDULER",
  "cronExpression": "0 2 * * * ?"
}
```

---

### 第7步：指标超市

#### 3.7.0 指标查询

**功能描述**：从`metric_calc_result`表查询指标数据，支持多维度组合查询和筛选

**查询API**：
```
POST /api/metric/market/query
```

**请求参数示例**：
```json
{
  "metricCodes": ["DAILY_AVG_BALANCE", "MONTHLY_INCOME"],
  "dimensions": {
    "data_date": {
      "start": "2024-01-01",
      "end": "2024-01-31"
    },
    "customer_no": "CUST001",
    "product_code": "PROD101"
  },
  "page": 1,
  "pageSize": 100
}
```

**查询SQL生成逻辑**：

```java
/**
 * 生成指标查询SQL
 * @param metricCodes 指标编码列表
 * @param dimensions 维度筛选条件
 * @param etlDate ETL日期
 * @return 动态生成的SQL
 */
public String generateMetricQuerySQL(List<String> metricCodes, Map<String, Object> dimensions, String etlDate) {
    StringBuilder sql = new StringBuilder();

    // 1. 生成SELECT子句（解析JSON字段）
    sql.append("SELECT\n");
    sql.append("  M.data_date,\n");
    sql.append("  M.metric_code,\n");

    // 解析dimension_values JSON，提取所有维度字段
    List<String> dimensionFields = extractDimensionFields(metricCodes);
    for (String field : dimensionFields) {
        sql.append("  JSON_UNQUOTE(JSON_EXTRACT(M.dimension_values, '$.").append(field).append("')) AS ").append(field).append(",\n");
    }
    sql.append("  M.metric_value\n");

    // 2. 生成FROM子句
    sql.append("FROM metric_calc_result M\n");

    // 3. 生成WHERE子句
    sql.append("WHERE M.metric_code IN (").append(String.join("', '", metricCodes)).append("')\n");

    // 时间范围筛选
    if (dimensions.containsKey("data_date")) {
        Map<String, String> dateRange = (Map<String, String>) dimensions.get("data_date");
        sql.append("  AND M.data_date BETWEEN '").append(dateRange.get("start")).append("' AND '").append(dateRange.get("end")).append("'\n");
    }

    // 维度值筛选（使用JSON函数）
    dimensions.forEach((key, value) -> {
        if (!key.equals("data_date")) {
            sql.append("  AND JSON_UNQUOTE(JSON_EXTRACT(M.dimension_values, '$.").append(key).append("')) = '").append(value).append("'\n");
        }
    });

    // 4. 生成ORDER BY子句
    sql.append("ORDER BY M.data_date DESC");

    return sql.toString();
}

/**
 * 从指标的维度配置中提取所有维度字段
 */
private List<String> extractDimensionFields(List<String> metricCodes) {
    // SELECT DISTINCT df.column_name
    // FROM metric_dimension md
    // INNER JOIN dim_field_def df ON df.field_code = md.dim_field_code
    // INNER JOIN metric_base_info mb ON mb.metric_code = md.metric_code
    // WHERE mb.metric_code IN (metricCodes)
    // ORDER BY df.display_order

    return dimFieldDefMapper.getDimensionFieldsByMetricCodes(metricCodes);
}
```

**生成的SQL示例**：

```sql
-- 查询日均存款余额指标，按客户和产品筛选
SELECT
  M.data_date,
  M.metric_code,
  JSON_UNQUOTE(JSON_EXTRACT(M.dimension_values, '$.customer_no')) AS customer_no,
  JSON_UNQUOTE(JSON_EXTRACT(M.dimension_values, '$.product_code')) AS product_code,
  JSON_UNQUOTE(JSON_EXTRACT(M.dimension_values, '$.data_date')) AS data_date,
  M.metric_value
FROM metric_calc_result M
WHERE M.metric_code IN ('DAILY_AVG_BALANCE')
  AND M.data_date BETWEEN '2024-01-01' AND '2024-01-31'
  AND JSON_UNQUOTE(JSON_EXTRACT(M.dimension_values, '$.customer_no')) = 'CUST001'
  AND JSON_UNQUOTE(JSON_EXTRACT(M.dimension_values, '$.product_code')) = 'PROD101'
ORDER BY M.data_date DESC;
```

**性能优化说明**：

1. **索引优化**：metric_calc_result表已创建以下索引
   - `idx_metric_code (metric_code)`：加速按指标编码查询
   - `idx_data_date (data_date)`：加速按日期范围查询
   - `idx_dimension_hash (dimension_hash)`：用于精确匹配特定维度组合
   - `uk_metric_date_dim (metric_id, data_date, dimension_hash)`：唯一索引，加速查询

2. **查询优化建议**：
   - 必须包含时间范围筛选（data_date），避免全表扫描
   - 优先使用metric_code而非metric_id（更直观）
   - 对于大量维度组合查询，考虑使用dimension_hash进行精确匹配

3. **JSON字段查询优化**：
   - MySQL 5.7+支持JSON函数，但性能略低于普通字段
   - 对于高频查询的维度，建议考虑冗余存储为普通字段
   - 使用生成列（Generated Column）提升查询性能

**dimension_hash使用说明**：

```java
/**
 * 使用dimension_hash进行精确匹配查询
 * 适用于：查询特定的维度组合（已知所有维度值）
 */
public String queryByDimensionHash(Long metricId, Map<String, String> dimensionValues, String dataDate) {
    // 1. 生成dimension_hash
    String dimensionJson = JSON.toJSONString(dimensionValues);
    String dimensionHash = DigestUtilDIM.md5Hex(dimensionJson);

    // 2. 使用hash查询
    return "SELECT * FROM metric_calc_result " +
           "WHERE metric_id = " + metricId +
           "  AND data_date = '" + dataDate + "'" +
           "  AND dimension_hash = '" + dimensionHash + "'";
}
```

**响应格式示例**：

```json
{
  "success": true,
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "data_date": "2024-01-31",
        "metric_code": "DAILY_AVG_BALANCE",
        "metric_name": "日均存款余额",
        "customer_no": "CUST001",
        "product_code": "PROD101",
        "metric_value": 1234567.89
      },
      {
        "data_date": "2024-01-30",
        "metric_code": "DAILY_AVG_BALANCE",
        "metric_name": "日均存款余额",
        "customer_no": "CUST001",
        "product_code": "PROD101",
        "metric_value": 1234000.00
      }
    ],
    "total": 2,
    "current": 1,
    "size": 100
  }
}
```

**多指标组合查询**：

当查询多个指标时，使用UNION ALL合并结果：

```sql
-- 查询日均存款余额和月日均收入
SELECT
  M.data_date,
  M.metric_code,
  JSON_UNQUOTE(JSON_EXTRACT(M.dimension_values, '$.customer_no')) AS customer_no,
  M.metric_value
FROM metric_calc_result M
WHERE M.metric_code = 'DAILY_AVG_BALANCE'
  AND M.data_date BETWEEN '2024-01-01' AND '2024-01-31'

UNION ALL

SELECT
  M.data_date,
  M.metric_code,
  JSON_UNQUOTE(JSON_EXTRACT(M.dimension_values, '$.customer_no')) AS customer_no,
  M.metric_value
FROM metric_calc_result M
WHERE M.metric_code = 'MONTHLY_INCOME'
  AND M.data_date BETWEEN '2024-01-01' AND '2024-01-31'
ORDER BY data_date DESC, metric_code;
```

---

#### 3.7.1 单指标无限下钻

**功能描述**：从复合指标逐级下钻到基础指标，最后到事实表明细数据

**下钻路径**：
```
L3复合指标（利润率）
  ↓ 下钻
L2复合指标（净利润）
  ↓ 下钻
L1复合指标（业务条线净利润）
  ↓ 下钻
L0基础指标（日均净利润）
  ↓ 下钻
事实表明细（fact_balance明细数据）
```

**无限下钻实现**：
1. 从当前指标的metric_dimension获取可用维度
2. 用户选择下钻维度和维度值
3. 调用`/api/metric/market/execute-drill`执行下钻
4. 递归执行直到L0或事实表明细

**下钻SQL生成规则**：

**重要说明**：
- 下钻时返回哪些字段是**参数化**的，根据以下两个因素确定：
  1. **指标本身支持的维度**：从metric_dimension表中查询该指标支持哪些维度
  2. **用户选择的维度**：前端用户勾选或取消某些维度

**下钻到L0基础指标**：

```sql
-- 下钻到L0基础指标（参数化字段返回）
SELECT
  DIM.customer_no,           -- 如果customer_no在metric_dimension中且用户未取消
  DIM.data_date,             -- 如果data_date在metric_dimension中且用户未取消
  DIM.product_code,          -- 如果product_code在metric_dimension中且用户未取消
  M1.metric_value
FROM (
  -- 维度脊柱：根据用户选择的维度动态生成
  SELECT customer_no, data_date, product_code
  FROM dim_customer
  CROSS JOIN dim_date
  CROSS JOIN dim_product
) DIM
LEFT JOIN (
  SELECT data_date,
         JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.customer_no')) AS customer_no,
         JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.product_code')) AS product_code,
         SUM(metric_value) AS metric_value
  FROM metric_calc_result
  WHERE metric_id = 1  -- L0基础指标ID
    AND etl_date = '${etl_date}'
  GROUP BY data_date,
            JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.customer_no')),
            JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.product_code'))
) M1 ON M1.data_date = DIM.data_date
    AND M1.customer_no = DIM.customer_no
    AND M1.product_code = DIM.product_code
WHERE DIM.customer_no = '${选中的客户值}'
  AND DIM.data_date >= '${选中的日期范围}';
```

**下钻到事实表明细**：

```sql
-- 下钻到事实表明细（参数化字段返回）
-- 返回字段由用户在前端选择的维度决定
SELECT
  customer_no,              -- 如果用户选择
  data_date,                -- 如果用户选择
  product_code,             -- 如果用户选择
  currency,                 -- 如果用户选择
  balance_amount            -- 度量字段，始终返回
FROM fact_balance
WHERE customer_no = '${选中的客户值}'
  AND data_date >= '${选中的日期范围}'
  -- 其他维度根据用户选择添加
;
```

**字段参数化实现逻辑**：

```java
/**
 * 生成下钻SQL
 * @param metricId 指标ID
 * @param userSelectedDimensions 用户选择的维度列表
 * @return 动态生成的SQL
 */
public String generateDrillDownSQL(Long metricId, List<String> userSelectedDimensions) {
    // 1. 查询指标支持的维度
    List<String> supportedDimensions = getMetricDimensions(metricId);

    // 2. 计算实际返回的维度（交集）
    List<String> actualDimensions = supportedDimensions.stream()
        .filter(userSelectedDimensions::contains)
        .collect(CollectorDIM.toList());

    // 3. 动态生成SELECT子句和WHERE子句
    StringBuilder selectClause = new StringBuilder();
    for (String dimension : actualDimensions) {
        selectClause.append(dimension).append(", ");
    }

    // 4. 生成完整SQL
    return buildSQL(selectClause, metricId);
}
```

**说明**：
- 跑批脚本生成时：根据metric_dimension表生成SQL
- 指标超市查询时：根据用户在前端勾选的维度生成SQL
- 确保返回的字段与用户期望一致

#### 3.7.2 多指标拖拽生成报表

**功能描述**：类似复合指标的关联方式，拼接多指标报表

**实现方式**：
```
1. 用户从指标超市拖拽多个指标到报表画布
2. 配置指标间的关联关系（类似复合指标的components）
3. 选择公共维度
4. 系统自动生成报表SQL
5. 预览/导出报表
```

**报表SQL生成规则**：
- 与复合指标SQL生成规则相同
- 使用LEFT JOIN关联多个指标子查询
- 按公共维度GROUP BY
- 支持时间偏移
- **中文字段名作为SQL别名，不存储在数据库中**

**中文字段名处理说明**：

- SQL中的中文字段名（如"日均存款余额"）仅作为查询结果的列别名
- 实际数据库存储的是metric_code（如"DAILY_AVG_BALANCE"）和metric_value
- 查询结果返回给前端时，使用metric_name作为显示名称
- 前端展示时使用中文名称，便于用户理解

**示例**：
```
拖拽指标：[日均存款余额, 月日均存款, 存款增长率, 净利润, 收入]

生成SQL：
SELECT
  DIM.customer_no,
  DIM.data_date,
  M1.日均存款余额,
  M2.月日均存款,
  (M2.月日均存款 / M1.日均存款余额) * 100 AS 存款增长率,
  M3.净利润,
  M4.收入,
  (M3.净利润 / M4.收入) * 100 AS 利润率
FROM (SELECT customer_no, data_date FROM dim_customer CROSS JOIN dim_date) DIM
LEFT JOIN (...) M1 ON ... -- 日均存款余额
LEFT JOIN (...) M2 ON ... -- 月日均存款（timeOffset=-1）
LEFT JOIN (...) M3 ON ... -- 净利润
LEFT JOIN (...) M4 ON ... -- 收入
WHERE DIM.data_date BETWEEN '${startDate}' AND '${endDate}';
```

---

## 4. ER图

```


【1. 数据源接入】
data_source_config (数据源配置)
    │
    ├─── 1:N ── dim_table_def (维度表定义)
    │                  │
    │                  └─── 1:N ── dim_field_def (维度字段定义)
    │                                      │
    │                                      └── parent_field_code: 父级维度
    │
    └─── 1:N ── data_table_def (事实表定义)
                       │
                       └─── 1:N ── data_field_def (事实表字段定义)
                                           │
                                           ├─── field_usage_type='DIMENSION' → 维度字段
                                           │                                       │
                                           │                                       └── N:1 ── dim_field_def
                                           │
                                           └─── field_usage_type='METRIC' → 度量字段

【2. 指标管理】
metric_base_info (指标基础信息)
    │
    ├─── 1:N ── metric_component (指标组成关系)
    │                   │
    │                   └── N:1 ── metric_base_info (子指标)
    │
    ├─── 1:N ── metric_dimension (指标维度关系)
    │                   │
    │                   ├── N:1 ── dim_field_def (维度字段)
    │                   └── dim_source: 维度来源（MANUAL/AUTO）
    │
    ├─── 1:N ── metric_calc_result (指标计算结果)
    │
    ├─── 1:N ── metric_script (指标计算脚本)
    │
    └─── 1:N ── metric_version (版本管理)

【3. 脚本执行】
metric_script (指标脚本)
    │
    └─── 1:N ── metric_script_exec_log (执行日志)


数据表通过source_id指定的数据源访问：

dim_table_def.table_name → dim_customer (客户维度表)
dim_table_def.table_name → dim_date (日期维度表)
dim_table_def.table_name → dim_geography (地理维度表)
dim_table_def.table_name → dim_product (产品维度表)

data_table_def.table_name → fact_balance (余额明细表)
data_table_def.table_name → fact_income (收入明细表)

【数据流转】
1. 配置数据源 → data_source_config
2. 配置维度表 → dim_table_def
   → 指定source_id和数据源中的表名（如dim_customer）
   → 配置维度字段 → dim_field_def
   → 配置层级关系（parent_field_code）
3. 配置事实表 → data_table_def
   → 指定source_id和数据源中的表名（如fact_balance）
   → 同步字段 → data_field_def
   → 维度字段绑定 → dim_field_def
4. 创建基础指标 → metric_base_info
   → 从事实表字段获取可用维度（data_field_def WHERE field_usage_type='DIMENSION'）
   → 用户手动选择维度 → metric_dimension (dim_source='MANUAL')
5. 创建复合指标 → metric_base_info
   → 获取所有子指标的维度列表
   → 计算维度交集
   → 用户从交集中选择维度 → metric_dimension (dim_source='AUTO')
6. 生成脚本 → metric_script
   → 执行脚本 → metric_script_exec_log
7. 指标超市 → 查询metric_calc_result
   → 无限下钻 → 多指标报表
```

---

## 5. 附录

### 5.1 关键SQL生成规则汇总

#### 5.1.1 维度表CROSS JOIN规则

**详细算法**：参见第2.2.4节"维度关联关系配置表（dimension_relation）"和第3.2.1节"维度表配置与数据表关系"

**核心规则**：
- 同一张维度表只JOIN一次，使用DISTINCT去重
- 必须包含时间维度（data_date），用于增量过滤
- 只生成指定日期的数据，避免全量CROSS JOIN
- **基于 `dimension_relation` 配置表动态生成JOIN关系**
- **通过 `join_order` 控制JOIN执行顺序**
- **支持 INNER_JOIN/LEFT_JOIN/CROSS_JOIN 三种JOIN策略**

**数据来源**：
- `dimension_relation`: 维度关联关系配置（primary_table_code, related_table_code, join_order, join_strategy）
- `dim_field_def`: 维度字段配置（column_name, table_code）
- `dim_table_def`: 维度表配置（table_name存储真实表名）

**基于配置的JOIN策略选择**：

| 场景 | 关联类型 | JOIN策略 | 配置示例 |
|------|----------|----------|----------|
| 时间×客户 | CROSS_JOIN | CROSS_JOIN | `dim_date` → `dim_customer` |
| 客户→地理 | FOREIGN_KEY | INNER_JOIN | `dim_customer.geography_key` = `dim_geography.geography_key` |
| 客户→行业 | FOREIGN_KEY | INNER_JOIN | `dim_customer.industry_key` = `dim_industry.industry_key` |
| 允许缺失的属性 | FOREIGN_KEY | LEFT_JOIN | `dim_customer.ext_key` = `dim_ext.ext_key` |

**快速参考**：

| 步骤 | 说明 |
|------|------|
| 1. 获取关联关系配置 | 从dimension_relation查询is_enabled=1的关系 |
| 2. 按join_order排序 | 确保JOIN顺序正确 |
| 3. 生成SELECT子句 | 从所有关联表中选择字段 |
| 4. 生成FROM子句 | 第一个表作为主表 |
| 5. 按顺序JOIN其他表 | 根据join_strategy生成JOIN |
| 6. 生成WHERE子句 | 时间维度过滤（data_date = etl_date） |

**步骤1**：查询dimension_relation，获取关联关系配置
```sql
SELECT relation_code, primary_table_code, primary_key_field,
       related_table_code, related_key_field,
       relation_type, join_strategy, join_order
FROM dimension_relation
WHERE is_enabled = 1
  AND is_deleted = 0
ORDER BY join_order ASC;
```

**结果示例**：
| relation_code | primary_table_code | related_table_code | join_strategy | join_order |
|--------------|-------------------|-------------------|----------------|-------------|
| spine_date_cust | dim_date | dim_customer | CROSS_JOIN | 1 |
| spine_cust_geo | dim_customer | dim_geography | INNER_JOIN | 2 |
| spine_cust_ind | dim_customer | dim_industry | INNER_JOIN | 3 |

**步骤2**：根据配置生成SQL
```sql
SELECT DISTINCT
  d.data_date,
  c.customer_no,
  c.customer_name,
  g.geography_key,
  g.province,
  g.city,
  i.industry_key,
  i.industry_l1,
  i.industry_l2
FROM dim_date d
CROSS JOIN dim_customer c
INNER JOIN dim_geography g
  ON c.geography_key = g.geography_key
INNER JOIN dim_industry i
  ON c.industry_key = i.industry_key
WHERE d.data_date = '${etl_date}';
```

**配置化优势**：
1. **无需修改代码**：通过配置表调整维度关联关系
2. **JOIN顺序可控**：通过 `join_order` 确保业务逻辑正确
3. **JOIN策略灵活**：支持多种JOIN类型
4. **避免硬编码**：所有关系存储在数据库中

#### 5.1.2 检测同一张表的多个维度

```sql
-- 检测同一张表的多个维度字段
SELECT table_code, COUNT(*) as field_count
FROM dim_field_def
WHERE field_code IN (${选择的维度列表})
GROUP BY table_code
HAVING field_count > 1;

-- 如果field_count > 1，说明该表有多个维度
-- 需要使用SELECT DISTINCT和单次JOIN
```

---

## 6. 配置界面设计说明

### 6.1 界面设计原则

由于系统采用配置化设计，界面设计遵循以下原则：

1. **向导式配置**：按照7步流程引导用户完成配置
2. **所见即所得**：配置过程中实时预览生成的SQL
3. **智能提示**：根据用户输入提供智能建议和校验
4. **错误友好**：清晰的错误提示和修复建议

### 6.2 核心界面说明

当前文档中的ASCII示意图已经清晰表达了界面的核心元素和交互逻辑，包括：
- 数据源配置界面（第3.1.1节）
- 维度定义界面（第3.2.1节）
- 基础指标定义界面（第4.1节）
- 复合指标定义界面（第5.1节）

**完整的UI设计建议**：
1. 使用响应式布局，支持1920x1080及以上分辨率
2. 主色调：企业蓝 #1890ff
3. 字体：苹方/微软雅黑
4. 组件库：Element Plus（Vue 3）或 Ant Design（React）

---

## 7. 端到端完整示例

### 7.1 场景：构建"存款增长率"指标并查询

**业务目标**：
- 计算各客户的存款环比增长率
- 支持按地区、产品等维度下钻分析
- 最终在指标超市中查询和导出

**完整流程**：

#### 步骤1：配置数据源

```json
POST /api/data-sources
{
  "sourceName": "核心业务库",
  "sourceCode": "CORE_DB_001",
  "sourceType": "MYSQL",
  "host": "192.168.1.100",
  "port": 3306,
  "databaseName": "business_db",
  "username": "readonly_user",
  "password": "encrypted_password"
}

Response:
{
  "success": true,
  "data": {
    "sourceId": 1
  }
}
```

#### 步骤2：配置维度表（系统已预置）

```sql
-- 系统预置，无需手动配置
-- dim_date: 日期维度（2024-01-01 ~ 2024-12-31）
-- dim_currency: 币种维度（CNY, USD, EUR）
```

#### 步骤3：配置事实表

```json
POST /api/data-tables/sync-schema
{
  "sourceId": 1,
  "tableName": "fact_balance"
}

→ 自动同步表结构到 data_field_def
```

**配置字段用途**：

| field_name | field_usage_type | dimension_field_code |
|-----------|------------------|---------------------|
| customer_no | DIMENSION | dim01_custno |
| data_date | DIMENSION | dim02_date |
| product_code | DIMENSION | dim03_prodcode |
| balance_amount | METRIC | NULL |

#### 步骤4：定义基础指标

**指标1：日均存款余额**

```json
POST /api/metric-base-info
{
  "metricCode": "DAILY_AVG_BALANCE",
  "metricName": "日均存款余额",
  "factTableCode": "fact_balance",
  "metricFieldCode": "balance_amount",
  "aggregationType": "SUM",
  "timeRangeConfig": {
    "rangeType": "CURRENT"
  },
  "dimensions": ["dim01_custno", "dim02_date", "dim03_prodcode"]
}

→ 生成L0脚本
→ 存储到 metric_base_info (metric_level=0)
→ 存储到 metric_dimension (dim_source='MANUAL')
```

**生成的SQL**：
```sql
INSERT INTO metric_calc_result (...)
SELECT
  #{metric_id} as metric_id,  -- 示例值：1
  #{metric_code} as metric_code,  -- 示例值：'DAILY_AVG_BALANCE'
  SUM(balance_amount) as metric_value,
  DIM.data_date,
  JSON_OBJECT('cust_no', DIM.customer_no, 'product', DIM.product_code) as dimension_values,
  ...
FROM (SELECT customer_no, data_date, product_code FROM dim_customer CROSS JOIN dim_date CROSS JOIN dim_product) DIM
LEFT JOIN fact_balance FACT
  ON FACT.customer_no = DIM.customer_no
 AND FACT.data_date = DIM.data_date
 AND FACT.product_code = DIM.product_code
WHERE FACT.data_date = '${etl_date}'
GROUP BY DIM.data_date, DIM.customer_no, DIM.product_code;
```

#### 步骤5：定义复合指标

**指标2：存款增长率**

```json
POST /api/metric-compound-info
{
  "metricCode": "BALANCE_GROWTH_RATE",
  "metricName": "存款增长率",
  "formulaExpression": "(日均存款余额_当月 / 日均存款余额_上月 - 1) * 100",
  "components": [
    {
      "componentMetricId": 1,
      "componentAlias": "日均存款余额_当月",
      "timeOffsetType": "CURRENT"
    },
    {
      "componentMetricId": 1,
      "componentAlias": "日均存款余额_上月",
      "timeOffsetType": "LAST_MONTH"
    }
  ]
}

→ 自动计算 metric_level = MAX(0) + 1 = 1
→ 计算维度交集 = {customer_no, data_date, product_code}
→ 存储到 metric_base_info (metric_level=1)
→ 存储到 metric_component
→ 存储到 metric_dimension (dim_source='AUTO')
→ 生成L1脚本
```

**生成的SQL**：
```sql
SELECT
  DIM.data_date,
  DIM.customer_no,
  DIM.product_code,
  ((M1.日均存款余额_当月 / M1.日均存款余额_上月) - 1) * 100 AS metric_value
FROM (SELECT customer_no, data_date, product_code FROM dim_customer CROSS JOIN dim_date CROSS JOIN dim_product) DIM
LEFT JOIN (
  /* 子指标1：日均存款余额 - 当月 */
  SELECT data_date,
         JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.customer_no')) AS customer_no,
         JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.product_code')) AS product_code,
         SUM(metric_value) AS 日均存款余额_当月
  FROM metric_calc_result
  WHERE metric_id = 1 AND data_date = '${etl_date}'
  GROUP BY data_date,
            JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.customer_no')),
            JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.product_code'))
) M1 ON M1.data_date = DIM.data_date
    AND M1.customer_no = DIM.customer_no
    AND M1.product_code = DIM.product_code
LEFT JOIN (
  /* 子指标2：日均存款余额 - 上月 */
  SELECT data_date,
         JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.customer_no')) AS customer_no,
         JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.product_code')) AS product_code,
         SUM(metric_value) AS 日均存款余额_上月
  FROM metric_calc_result
  WHERE metric_id = 1
    AND data_date = DATE_ADD('${etl_date}', INTERVAL -1 MONTH)
  GROUP BY data_date,
            JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.customer_no')),
            JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.product_code'))
) M2 ON M2.data_date = DIM.data_date
    AND M2.customer_no = DIM.customer_no
    AND M2.product_code = DIM.product_code
WHERE DIM.data_date = '${etl_date}';
```

#### 步骤6：执行脚本

```json
POST /api/metric/scripts/execute
{
  "scriptId": 2,
  "etlDate": "2024-01-31",
  "execType": "MANUAL"
}

Response:
{
  "success": true,
  "execLogId": 1001,
  "result": {
    "execStatus": "SUCCESS",
    "affectedRows": 50000,
    "execDurationMs": 15000
  }
}

→ 数据写入 metric_calc_result
→ 记录执行日志到 metric_script_exec_log
```

#### 步骤7：指标超市查询

```json
POST /api/metric/market/query
{
  "metricCodes": ["BALANCE_GROWTH_RATE"],
  "dimensions": {
    "data_date": {
      "start": "2024-01-01",
      "end": "2024-01-31"
    },
    "customer_no": "CUST001"
  }
}

Response:
{
  "success": true,
  "data": [
    {
      "data_date": "2024-01-31",
      "customer_no": "CUST001",
      "metric_value": 15.8
    }
  ]
}
```

---

## 8. 错误处理和异常场景

### 8.1 数据源连接失败

**场景**：用户配置数据源后测试连接失败

**错误码**：`DB_CONNECTION_FAILED`

**错误响应**：
```json
{
  "success": false,
  "errorCode": "DB_CONNECTION_FAILED",
  "errorMessage": "数据库连接失败",
  "details": {
    "reason": "Access denied for user 'readonly_user'@'192.168.1.100'",
    "suggestion": "请检查用户名和密码是否正确，或联系数据库管理员确认权限"
  }
}
```

**处理建议**：
1. 检查数据库服务是否启动
2. 验证用户名密码是否正确
3. 确认网络连接是否正常
4. 检查数据库用户权限

---

### 8.2 维度不存在

**场景**：事实表字段配置时绑定了不存在的维度

**错误码**：`DIMENSION_NOT_FOUND`

**错误响应**：
```json
{
  "success": false,
  "errorCode": "DIMENSION_NOT_FOUND",
  "errorMessage": "维度不存在",
  "details": {
    "dimensionCode": "dim99_invalid",
    "suggestion": "请先在维度定义中创建该维度，或选择已有维度"
  }
}
```

**处理建议**：
1. 先在维度定义中创建所需维度
2. 从下拉列表中选择已有维度，避免手动输入
3. 系统应提供维度列表查询接口供前端使用

---

### 8.3 指标计算失败

**场景**：脚本执行时SQL错误

**错误码**：`METRIC_CALC_FAILED`

**错误响应**：
```json
{
  "success": false,
  "errorCode": "METRIC_CALC_FAILED",
  "errorMessage": "指标计算失败",
  "details": {
    "scriptId": 10,
    "sql": "SELECT ...",
    "reason": "Unknown column 'invalid_field' in 'field list'",
    "suggestion": "请检查指标定义中的字段配置是否正确"
  }
}
```

**处理建议**：
1. 检查事实表字段配置是否与实际表结构一致
2. 验证维度字段绑定是否正确
3. 使用预览SQL功能在执行前验证SQL正确性
4. 查看详细错误日志定位问题

---

### 8.4 维度脊柱必须包含时间维度

**场景**：用户定义指标时未选择时间维度，或维度关联配置中未包含时间维度

**错误码**：`DATE_DIMENSION_REQUIRED`

**错误响应**：
```json
{
  "success": false,
  "errorCode": "DATE_DIMENSION_REQUIRED",
  "errorMessage": "维度脊柱必须包含时间维度",
  "details": {
    "requiredDimension": "dim02_date (data_date)",
    "reason": "系统采用增量更新机制，需要时间维度进行数据过滤。请检查dimension_relation配置中是否包含时间维度表",
    "suggestion": "请在维度关联配置中确保时间维度（dim_date）包含在JOIN关系中"
  }
}
```

**处理建议**：
1. 确保在定义指标时选择data_date维度
2. 检查 `dimension_relation` 配置表中是否包含时间维度的关联关系
3. 确保 `dimension_relation` 配置中，时间维度表（如 `dim_date`）的 `join_order` 为1（最先JOIN）
4. 如果事实表没有data_date字段，需要先添加

**配置检查SQL**：
```sql
-- 检查dimension_relation中是否包含时间维度
SELECT COUNT(*) as has_date_dim
FROM dimension_relation
WHERE (primary_table_code = 'dim_date' OR related_table_code = 'dim_date')
  AND is_enabled = 1
  AND is_deleted = 0;
-- 如果结果为0，说明未配置时间维度关联
```

---

### 8.5 复合指标维度交集为空

**场景**：子指标之间没有公共维度

**错误码**：`DIMENSION_INTERSECTION_EMPTY`

**错误响应**：
```json
{
  "success": false,
  "errorCode": "DIMENSION_INTERSECTION_EMPTY",
  "errorMessage": "子指标维度交集为空",
  "details": {
    "subMetrics": [
      {"metricId": 1, "dimensions": ["customer_no", "data_date"]},
      {"metricId": 2, "dimensions": ["product_code", "data_date"]}
    ],
    "intersection": ["data_date"],
    "suggestion": "请调整子指标的维度选择，确保至少有一个公共维度"
  }
}
```

**处理建议**：
1. 检查子指标的维度定义
2. 确保子指标之间至少有一个公共维度
3. 重新定义基础指标时确保包含必要的维度

---

### 8.6 数据源查询超时

**场景**：从数据源查询表结构或数据时超时

**错误码**：`DB_QUERY_TIMEOUT`

**错误响应**：
```json
{
  "success": false,
  "errorCode": "DB_QUERY_TIMEOUT",
  "errorMessage": "数据库查询超时",
  "details": {
    "query": "SHOW TABLES",
    "timeoutSeconds": 30,
    "suggestion": "查询超时30秒，请检查网络连接或数据库负载，或增加超时时间"
  }
}
```

**处理建议**：
1. 检查数据库服务器负载
2. 优化查询SQL（如添加索引）
3. 增加查询超时时间配置
4. 分批查询大量数据

---

### 8.7 维度字段类型不匹配

**场景**：维度字段数据类型与事实表字段不一致

**错误码**：`FIELD_TYPE_MISMATCH`

**错误响应**：
```json
{
  "success": false,
  "errorCode": "FIELD_TYPE_MISMATCH",
  "errorMessage": "字段类型不匹配",
  "details": {
    "dimensionField": "customer_no (VARCHAR)",
    "factField": "customer_no (INT)",
    "suggestion": "请确保维度字段与事实表字段的数据类型一致，或使用类型转换函数"
  }
}
```

**处理建议**：
1. 检查维度表和事实表字段类型定义
2. 使用CAST函数进行类型转换
3. 修改表结构使字段类型一致

---

### 8.8 脚本执行超时

**场景**：指标计算脚本执行时间过长

**错误码**：`SCRIPT_EXEC_TIMEOUT`

**错误响应**：
```json
{
  "success": false,
  "errorCode": "SCRIPT_EXEC_TIMEOUT",
  "errorMessage": "脚本执行超时",
  "details": {
    "scriptId": 10,
    "execTimeSeconds": 301,
    "timeoutSeconds": 300,
    "suggestion": "脚本执行超过5分钟，请优化SQL性能或增加超时配置"
  }
}
```

**处理建议**：
1. 优化SQL查询（添加索引、优化JOIN顺序）
2. 增加事务超时时间配置
3. 分批计算大数据量指标
4. 检查数据库锁等待情况

---

### 8.9 除零错误

**场景**：复合指标计算时分母为0

**错误码**：`DIVISION_BY_ZERO`

**错误响应**：
```json
{
  "success": false,
  "errorCode": "DIVISION_BY_ZERO",
  "errorMessage": "计算公式存在除零错误",
  "details": {
    "formula": "净利润 / 营业收入 * 100",
    "reason": "指标'营业收入'的值为0",
    "suggestion": "请使用CASE WHEN处理分母为0的情况：CASE WHEN 分母>0 THEN 分子/分母 ELSE 0 END"
  }
}
```

**处理建议**：
1. 在公式中使用CASE WHEN处理除零
2. 设置默认值（如NULL或0）
3. 提示用户检查数据质量

---

### 8.10 数据质量问题：数据缺失

**场景**：事实表数据不完整或缺失

**错误码**：`DATA_INCOMPLETE`

**错误响应**：
```json
{
  "success": false,
  "errorCode": "DATA_INCOMPLETE",
  "errorMessage": "数据缺失",
  "details": {
    "factTable": "fact_balance",
    "dataDate": "2024-02-10",
    "reason": "事实表2024-02-10的数据不存在",
    "suggestion": "请检查ETL任务是否正常执行，或确认该日期是否有业务数据"
  }
}
```

**处理建议**：
1. 检查ETL任务执行状态
2. 确认源系统是否有该日期数据
3. 允许查询空结果（不报错，仅记录日志）

---

### 8.11 循环依赖检测

**场景**：复合指标存在循环依赖

**错误码**：`CIRCULAR_DEPENDENCY`

**错误响应**：
```json
{
  "success": false,
  "errorCode": "CIRCULAR_DEPENDENCY",
  "errorMessage": "指标存在循环依赖",
  "details": {
    "dependencyChain": "指标A → 指标B → 指标C → 指标A",
    "suggestion": "请修改指标公式，消除循环依赖关系"
  }
}
```

**处理建议**：
1. 检查指标依赖关系图
2. 重新设计指标计算逻辑
3. 拆分复杂指标为多个简单指标

---

### 8.12 并发执行冲突

**场景**：同一脚本被多个用户同时执行

**错误码**：`SCRIPT_ALREADY_RUNNING`

**错误响应**：
```json
{
  "success": false,
  "errorCode": "SCRIPT_ALREADY_RUNNING",
  "errorMessage": "脚本正在执行中",
  "details": {
    "scriptId": 10,
    "startedBy": "user1",
    "startTime": "2024-02-15 10:30:00",
    "suggestion": "该脚本正在被user1执行，请稍后再试"
  }
}
```

**处理建议**：
1. 使用MySQL GET_LOCK机制控制并发
2. 提供脚本执行状态查询
3. 支持强制终止执行

---

### 8.13 错误码分类体系

#### 8.13.1 错误码命名规范

**格式**：`{模块}_{具体错误}`

**模块前缀**：

| 模块 | 前缀 | 说明 |
|------|------|------|
| 数据源 | `DB_` | 数据源相关错误 |
| 维度 | `DIM_` | 维度相关错误 |
| 指标 | `METRIC_` | 指标相关错误 |
| 脚本 | `SCRIPT_` | 脚本相关错误 |
| 公式 | `FORMULA_` | 公式相关错误 |
| 数据质量 | `DATA_` | 数据质量相关错误 |
| 系统 | `SYSTEM_` | 系统级错误 |
| 权限 | `AUTH_` | 权限相关错误 |

#### 8.13.2 HTTP状态码映射

| 错误类型 | HTTP状态码 | 说明 |
|---------|-----------|------|
| 参数校验失败 | 400 | 请求参数不合法 |
| 未认证 | 401 | 用户未登录 |
| 无权限 | 403 | 用户无权限访问 |
| 资源不存在 | 404 | 请求的资源不存在 |
| 业务逻辑错误 | 422 | 业务规则校验失败 |
| 服务器内部错误 | 500 | 系统内部错误 |
| 服务不可用 | 503 | 服务维护或过载 |

#### 8.13.3 完整错误码列表

| 错误码 | HTTP状态 | 错误描述 | 用户提示 |
|--------|---------|---------|---------|
| `DB_CONNECTION_FAILED` | 500 | 数据库连接失败 | "数据库连接失败，请检查网络或联系管理员" |
| `DB_QUERY_TIMEOUT` | 504 | 数据库查询超时 | "查询超时，请稍后重试" |
| `DB_QUERY_ERROR` | 500 | 数据库查询错误 | "数据库查询出错，请联系管理员" |
| `DIMENSION_NOT_FOUND` | 404 | 维度不存在 | "维度不存在，请先创建该维度" |
| `DIMENSION_FIELD_MISSING` | 400 | 维度字段缺失 | "维度字段配置不完整" |
| `FIELD_TYPE_MISMATCH` | 400 | 字段类型不匹配 | "字段类型不匹配，请检查表结构" |
| `DIMENSION_INTERSECTION_EMPTY` | 400 | 维度交集为空 | "子指标没有公共维度" |
| `DATE_DIMENSION_REQUIRED` | 400 | 缺少时间维度 | "指标必须包含时间维度" |
| `METRIC_NOT_FOUND` | 404 | 指标不存在 | "指标不存在" |
| `METRIC_CODE_DUPLICATE` | 400 | 指标编码重复 | "指标编码已存在" |
| `METRIC_CALC_FAILED` | 500 | 指标计算失败 | "指标计算失败，请检查配置" |
| `SCRIPT_ALREADY_RUNNING` | 409 | 脚本正在执行 | "脚本正在执行中，请稍后重试" |
| `SCRIPT_EXEC_TIMEOUT` | 504 | 脚本执行超时 | "脚本执行超时，请优化性能" |
| `SCRIPT_GENERATION_FAILED` | 500 | 脚本生成失败 | "脚本生成失败，请检查指标配置" |
| `FORMULA_SYNTAX_ERROR` | 400 | 公式语法错误 | "公式语法错误，请检查格式" |
| `FORMULA_CIRCULAR_DEPENDENCY` | 400 | 公式循环依赖 | "公式存在循环依赖，请重新设计" |
| `DIVISION_BY_ZERO` | 400 | 除零错误 | "计算公式存在除零错误" |
| `DATA_INCOMPLETE` | 400 | 数据不完整 | "数据缺失，请检查ETL任务" |
| `DATA_QUALITY_ERROR` | 400 | 数据质量异常 | "数据质量异常，请联系数据管理员" |
| `SYSTEM_ERROR` | 500 | 系统内部错误 | "系统内部错误，请联系管理员" |
| `AUTH_UNAUTHORIZED` | 401 | 未认证 | "请先登录" |
| `AUTH_FORBIDDEN` | 403 | 无权限 | "您没有权限执行此操作" |

---

### 8.14 错误处理流程

#### 8.14.1 统一异常处理

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 业务异常
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException e) {
        log.warn("业务异常: errorCode={}, message={}", e.getErrorCode(), e.getMessage());
        ErrorResponse response = ErrorResponse.builder()
            .success(false)
            .errorCode(e.getErrorCode())
            .errorMessage(e.getMessage())
            .details(e.getDetails())
            .timestamp(LocalDateTime.now())
            .build();
        return new ResponseEntity<>(response, HttpStatuDIM.BAD_REQUEST);
    }

    // 系统异常
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception e) {
        log.error("系统异常: ", e);
        ErrorResponse response = ErrorResponse.builder()
            .success(false)
            .errorCode("SYSTEM_ERROR")
            .errorMessage("系统内部错误")
            .details("请联系管理员")
            .timestamp(LocalDateTime.now())
            .build();
        return new ResponseEntity<>(response, HttpStatuDIM.INTERNAL_SERVER_ERROR);
    }
}
```

#### 8.14.2 错误处理流程图

```
用户请求
  ↓
参数校验
  ↓ 校验失败 → 返回 400 错误
业务逻辑处理
  ↓ 业务异常 → 返回 4xx 错误
数据库操作
  ↓ 数据库异常 → 返回 500 错误
返回成功响应
```

#### 8.14.3 错误恢复策略

| 错误类型 | 恢复策略 | 说明 |
|---------|---------|------|
| 连接失败 | 自动重试 | 最多重试3次，间隔指数递增 |
| 查询超时 | 增加超时 | 提示用户增加超时配置 |
| 并发冲突 | 排队等待 | 提示用户稍后重试 |
| 数据缺失 | 跳过处理 | 记录日志，继续处理其他数据 |
| 脚本错误 | 回滚事务 | 删除已插入数据，保证一致性 |

---

### 8.15 日志记录规范

#### 8.15.1 日志级别定义

| 级别 | 使用场景 | 示例 |
|------|---------|------|
| ERROR | 系统错误、异常 | 数据库连接失败、脚本执行异常 |
| WARN | 业务异常、可恢复错误 | 维度不存在、数据缺失 |
| INFO | 关键业务操作 | 指标创建、脚本执行开始 |
| DEBUG | 调试信息 | SQL生成详情、字段映射查询 |

#### 8.15.2 日志格式规范

**格式**：`[时间] [级别] [线程] [类名] - 日志内容 [关键参数]`

**示例**：
```
2024-02-15 10:30:00.123 ERROR [http-nio-8080-exec-1] [MetricServiceImpl] - 指标计算失败 [metricId=10, etlDate=2024-02-15, reason=Unknown column 'invalid_field']
```

#### 8.15.3 关键操作日志

| 操作 | 日志级别 | 记录内容 |
|------|---------|---------|
| 指标创建 | INFO | 指标ID、指标编码、创建人 |
| 指标修改 | INFO | 指标ID、修改内容、修改人 |
| 脚本执行开始 | INFO | 脚本ID、ETL日期、执行人 |
| 脚本执行成功 | INFO | 脚本ID、影响行数、执行时间 |
| 脚本执行失败 | ERROR | 脚本ID、错误原因、SQL语句 |
| 数据同步 | INFO | 表名、同步行数、同步时间 |
| 数据查询 | DEBUG | SQL语句、参数、执行时间 |
| 异常捕获 | ERROR | 异常类型、异常消息、堆栈信息 |

#### 8.15.4 敏感信息脱敏

**需要脱敏的信息**：
- 数据库密码：`password=******`
- 用户身份证号：`idCard=330102********1234`
- 手机号：`phone=138****1234`

**示例**：
```java
log.info("创建数据源: dbType={}, host={}, port={}, user={}, password={}",
    dbType, host, port, username, "******");
```

---

## 9. 权限控制

### 9.1 用户角色定义

| 角色 | 说明 | 权限范围 |
|------|------|---------|
| **系统管理员** | 系统最高权限 | 所有功能的完整权限 |
| **数据管理员** | 负责数据源、维度表、事实表配置 | 数据源管理、维度定义、事实表接入 |
| **指标分析师** | 负责指标定义和分析 | 基础指标定义、复合指标定义、指标查询 |
| **业务用户** | 指标消费者 | 指标超市查询、报表查看、数据导出 |
| **只读用户** | 只读访问 | 仅查看权限，无编辑权限 |

### 9.2 功能权限矩阵

| 功能模块 | 系统管理员 | 数据管理员 | 指标分析师 | 业务用户 | 只读用户 |
|---------|-----------|-----------|-----------|---------|---------|
| **数据源管理** |
| - 新增数据源 | ✅ | ✅ | ❌ | ❌ | ❌ |
| - 编辑数据源 | ✅ | ✅ | ❌ | ❌ | ❌ |
| - 删除数据源 | ✅ | ✅ | ❌ | ❌ | ❌ |
| - 测试连接 | ✅ | ✅ | ❌ | ❌ | ❌ |
| **维度定义** |
| - 新增维度表 | ✅ | ✅ | ❌ | ❌ | ❌ |
| - 编辑维度表 | ✅ | ✅ | ❌ | ❌ | ❌ |
| - 删除维度表 | ✅ | ✅ | ❌ | ❌ | ❌ |
| - 修改默认维度 | ✅ | ❌ | ❌ | ❌ | ❌ |
| **事实表接入** |
| - 新增事实表 | ✅ | ✅ | ❌ | ❌ | ❌ |
| - 编辑事实表 | ✅ | ✅ | ❌ | ❌ | ❌ |
| - 删除事实表 | ✅ | ✅ | ❌ | ❌ | ❌ |
| - 同步表结构 | ✅ | ✅ | ❌ | ❌ | ❌ |
| **指标管理** |
| - 新增基础指标 | ✅ | ❌ | ✅ | ❌ | ❌ |
| - 编辑基础指标 | ✅ | ❌ | ✅ | ❌ | ❌ |
| - 删除基础指标 | ✅ | ❌ | ✅ | ❌ | ❌ |
| - 新增复合指标 | ✅ | ❌ | ✅ | ❌ | ❌ |
| - 编辑复合指标 | ✅ | ❌ | ✅ | ❌ | ❌ |
| - 删除复合指标 | ✅ | ❌ | ✅ | ❌ | ❌ |
| **脚本管理** |
| - 生成脚本 | ✅ | ❌ | ✅ | ❌ | ❌ |
| - 执行脚本 | ✅ | ❌ | ✅ | ❌ | ❌ |
| - 推送调度 | ✅ | ❌ | ❌ | ❌ | ❌ |
| **指标超市** |
| - 查询指标 | ✅ | ✅ | ✅ | ✅ | ✅ |
| - 无限下钻 | ✅ | ✅ | ✅ | ✅ | ❌ |
| - 多指标报表 | ✅ | ✅ | ✅ | ✅ | ❌ |
| - 数据导出 | ✅ | ✅ | ✅ | ✅ | ❌ |

### 9.3 数据权限控制

**数据源级权限**：
- 不同用户角色只能访问被授权的数据源
- 通过数据源配置表中的`allowed_roles`字段控制

**指标级权限**：
- 可以为指标设置访问权限（公开/私有/指定角色）
- 通过指标基础信息表中的`visibility`字段控制

**维度级权限**：
- 敏感维度（如客户名称）可以设置访问权限
- 通过维度字段定义表中的`access_level`字段控制

### 9.4 操作审计

所有关键操作都需要记录审计日志：

| 操作类型 | 记录内容 |
|---------|---------|
| 数据源配置 | 操作人、操作时间、配置内容 |
| 维度定义 | 操作人、操作时间、修改前后对比 |
| 指标定义 | 操作人、操作时间、指标定义版本 |
| 脚本执行 | 执行人、执行时间、影响行数、执行结果 |
| 数据导出 | 导出人、导出时间、导出数据量 |

---

## 10. API接口清单与血缘关系

### 10.1 API接口完整清单

#### 10.1.1 数据源管理

| 序号 | API路径 | HTTP方法 | 功能说明 | 涉及表 |
|------|---------|----------|----------|--------|
| 1 | /api/data-sources | POST | 创建数据源 | data_source_config |
| 2 | /api/data-sources | GET | 查询数据源列表 | data_source_config |
| 3 | /api/data-sources/{id} | GET | 查询数据源详情 | data_source_config |
| 4 | /api/data-sources/{id} | PUT | 修改数据源 | data_source_config |
| 5 | /api/data-sources/{id} | DELETE | 删除数据源 | data_source_config |
| 6 | /api/data-sources/test-connection | POST | 测试数据源连接 | - |

#### 10.1.2 维度定义

| 序号 | API路径 | HTTP方法 | 功能说明 | 涉及表 |
|------|---------|----------|----------|--------|
| 7 | /api/dim-tables | POST | 创建维度表 | dim_table_def, dim_field_def |
| 8 | /api/dim-tables | GET | 查询维度表列表 | dim_table_def, dim_field_def |
| 9 | /api/dim-tables/{id} | GET | 查询维度表详情 | dim_table_def, dim_field_def |
| 10 | /api/dim-tables/{id} | PUT | 修改维度表 | dim_table_def, dim_field_def |
| 11 | /api/dim-tables/{id} | DELETE | 删除维度表 | dim_table_def, dim_field_def |
| 12 | /api/dim-fields | POST | 创建维度字段 | dim_field_def |
| 13 | /api/dim-fields | GET | 查询维度字段列表 | dim_field_def |
| 14 | /api/dim-fields/{id} | PUT | 修改维度字段 | dim_field_def |
| 15 | /api/dim-fields/{id} | DELETE | 删除维度字段 | dim_field_def |

##### 10.1.2.1 维度关联关系管理

| 序号 | API路径 | HTTP方法 | 功能说明 | 涉及表 |
|------|---------|----------|----------|--------|
| 16 | /api/dimension/relations | POST | 创建维度关联关系 | dimension_relation |
| 17 | /api/dimension/relations | GET | 查询关联关系列表 | dimension_relation |
| 18 | /api/dimension/relations/{id} | GET | 查询关联关系详情 | dimension_relation |
| 19 | /api/dimension/relations/{id} | PUT | 修改关联关系 | dimension_relation |
| 20 | /api/dimension/relations/{id} | DELETE | 删除关联关系 | dimension_relation |
| 21 | /api/dimension/relations/{id}/toggle-status | PUT | 启用/停用关联关系 | dimension_relation |
| 22 | /api/dimension/relations/batch-update-order | PUT | 批量更新JOIN顺序 | dimension_relation |
| 23 | /api/dimension/spine/sql-preview | POST | 预览脊柱生成SQL | - |
| 24 | /api/dimension/spine/generate | POST | 预览并返回SQL（用于指标计算） | - |
| 25 | /api/dimension/spine/sql-validate | POST | 验证生成的SQL语法 | - |

**维度关联关系API详细说明**：

> **重要说明**：维度脊柱DIM 是动态生成的SQL子查询片段，不是物理表！以下API都是针对SQL生成和验证，不涉及数据存储。

**23. 预览脊柱生成SQL**
```json
POST /api/dimension/spine/sql-preview
Request:
{
  "metricId": 123,
  "etlDate": "2024-01-31"
}

Response:
{
  "success": true,
  "data": {
    "sql": "SELECT DISTINCT ... FROM dim_date d ...",
    "estimatedRecords": 1000000,
    "relations": [
      {
        "joinOrder": 1,
        "primaryTable": "dim_date",
        "relatedTable": "dim_customer",
        "joinStrategy": "CROSS_JOIN"
      },
      {
        "joinOrder": 2,
        "primaryTable": "dim_customer",
        "relatedTable": "dim_geography",
        "joinStrategy": "INNER_JOIN"
      }
    ]
  }
}
#### 10.1.3 事实表管理

| 序号 | API路径 | HTTP方法 | 功能说明 | 涉及表 |
|------|---------|----------|----------|--------|
| 26 | /api/data-tables | POST | 创建事实表 | data_table_def, data_field_def |
| 27 | /api/data-tables | GET | 查询事实表列表 | data_table_def, data_field_def |
| 28 | /api/data-tables/{id} | GET | 查询事实表详情 | data_table_def, data_field_def |
| 29 | /api/data-tables/{id} | PUT | 修改事实表 | data_table_def, data_field_def |
| 30 | /api/data-tables/{id} | DELETE | 删除事实表 | data_table_def, data_field_def |
| 31 | /api/data-tables/sync-schema | POST | 同步表结构 | data_field_def |
| 32 | /api/data-fields | POST | 创建事实表字段 | data_field_def |
| 33 | /api/data-fields | GET | 查询事实表字段列表 | data_field_def |
| 34 | /api/data-fields/{id} | PUT | 修改事实表字段 | data_field_def |
| 35 | /api/data-fields/{id} | DELETE | 删除事实表字段 | data_field_def |
| 36 | /api/data-fields/{id}/usage-type | PUT | 更新字段用途类型 | data_field_def |
| 37 | /api/data-fields/{id}/dimension-binding | PUT | 绑定维度字段 | data_field_def |
| 38 | /api/data-fields/batch-update | POST | 批量更新字段配置 | data_field_def |

#### 10.1.4 基础指标管理

| 序号 | API路径 | HTTP方法 | 功能说明 | 涉及表 |
|------|---------|----------|----------|--------|
| 39 | /api/metric-base-info | POST | 创建基础指标 | metric_base_info, metric_dimension |
| 40 | /api/metric-base-info | GET | 查询指标列表 | metric_base_info |
| 41 | /api/metric-base-info/{id} | GET | 查询指标详情 | metric_base_info, metric_dimension |
| 42 | /api/metric-base-info/{id} | PUT | 修改指标 | metric_base_info, metric_dimension |
| 43 | /api/metric-base-info/{id} | DELETE | 删除指标 | metric_base_info, metric_dimension |
| 44 | /api/metric-base-info/{id}/dimensions | GET | 查询指标维度 | metric_dimension |
| 45 | /api/metric-base-info/{id}/preview-sql | GET | 预览生成SQL | - |
| 46 | /api/metric-base-info/available-dimensions | GET | 查询可用维度 | data_field_def, dim_field_def |

#### 10.1.5 复合指标管理

| 序号 | API路径 | HTTP方法 | 功能说明 | 涉及表 |
|------|---------|----------|----------|--------|
| 47 | /api/metric-compound-info | POST | 创建复合指标 | metric_base_info, metric_component, metric_dimension |
| 48 | /api/metric-compound-info/{id}/components | POST | 添加子指标 | metric_component |
| 49 | /api/metric-compound-info/{id}/components | GET | 查询子指标列表 | metric_component, metric_base_info |
| 50 | /api/metric-compound-info/intersection-dimensions | POST | 查询维度交集 | metric_dimension |
| 51 | /api/metric-compound-info/validate-formula | POST | 校验公式语法 | - |
| 52 | /api/metric-compound-info/{id}/preview-sql | GET | 预览生成SQL | - |

#### 10.1.6 脚本管理

| 序号 | API路径 | HTTP方法 | 功能说明 | 涉及表 |
|------|---------|----------|----------|--------|
| 53 | /api/metric/scripts/generate | POST | 生成脚本 | metric_script, metric_base_info |
| 54 | /api/metric/scripts | GET | 查询脚本列表 | metric_script |
| 55 | /api/metric/scripts/{id} | GET | 查询脚本详情 | metric_script |
| 56 | /api/metric/scripts/{id} | PUT | 修改脚本 | metric_script |
| 57 | /api/metric/scripts/{id}/execute | POST | 执行脚本 | metric_script, metric_script_exec_log, metric_calc_result |
| 58 | /api/metric/scripts/{id}/push-to-scheduler | POST | 推送到调度平台 | metric_script |
| 59 | /api/metric/scripts/exec-logs | GET | 查询执行日志 | metric_script_exec_log |

#### 10.1.7 指标超市

| 序号 | API路径 | HTTP方法 | 功能说明 | 涉及表 |
|------|---------|----------|----------|--------|
| 60 | /api/metric/market/query | POST | 查询指标数据 | metric_calc_result, metric_base_info, metric_dimension |
| 61 | /api/metric/market/drill-down | POST | 下钻分析 | metric_calc_result, metric_dimension, data_table_def |
| 62 | /api/metric/market/report/generate | POST | 生成报表SQL | - |
| 63 | /api/metric/market/export | POST | 导出数据 | metric_calc_result |

#### 10.1.8 版本管理

| 序号 | API路径 | HTTP方法 | 功能说明 | 涉及表 |
|------|---------|----------|----------|--------|
| 64 | /api/metric-versions | GET | 查询版本历史 | metric_version |
| 65 | /api/metric-versions/{id} | GET | 查询版本详情 | metric_version |
| 66 | /api/metric-versions/{id}/rollback | POST | 回滚到指定版本 | metric_version, metric_base_info, metric_component, metric_dimension |

---

#### 10.1.9 核心API详细定义

本节为核心API提供完整的请求参数、响应格式和错误码定义。

##### 1. 创建基础指标

**API路径**：`POST /api/metric-base-info`

**功能说明**：创建一个新的基础指标（L0指标）

**请求参数**：

```json
{
  "metricCode": "MONTHLY_AVG_BALANCE",
  "metricName": "月日均存款余额",
  "metricType": "BASE",
  "factTableCode": "fact_balance",
  "metricFieldCode": "BALANCE_AMOUNT",
  "aggregationType": "SUM_DIV_MONTH_DAYS",
  "aggregationParams": "{}",
  "timeRangeConfig": "{\"range_type\":\"LAST_FULL_MONTH\"}",
  "dimensions": ["dim01_custno", "dim02_date"],
  "currencyConversion": 0,
  "description": "统计每月客户日均存款余额"
}
```

**📌 命名规范说明**：

**API层（前端传递）**：
- 使用驼峰命名法（camelCase）：`timeRangeConfig`, `aggregationParams`

**JSON字段内容**：
- 使用下划线命名法（snake_case）：`range_type`, `range_value`, `days` 等

**示例**：
```json
{
  "timeRangeConfig": "{\"range_type\":\"LAST_FULL_MONTH\"}",  // ← 外层驼峰，内层下划线
  "aggregationParams": "{\"days\":7}"                        // ← 外层驼峰，内层下划线
}
```

**参数说明**：

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| metricCode | String | 是 | 指标编码（全局唯一） | `MONTHLY_AVG_BALANCE` |
| metricName | String | 是 | 指标名称 | `月日均存款余额` |
| metricType | String | 是 | 指标类型（固定值：BASE） | `BASE` |
| factTableCode | String | 是 | 事实表编码 | `fact_balance` |
| metricFieldCode | String | 是 | 度量字段编码 | `BALANCE_AMOUNT` |
| aggregationType | String | 是 | 聚合函数类型 | `SUM_DIV_MONTH_DAYS` |
| aggregationParams | String | 否 | 聚合函数参数（JSON格式） | `{"days":7}` |
| timeRangeConfig | String | 是 | 时间范围配置（JSON格式） | `{"range_type":"LAST_FULL_MONTH"}` |
| dimensions | Array | 是 | 维度编码数组 | `["dim01_custno", "dim02_date"]` |
| currencyConversion | Integer | 否 | 是否币种折算（0否1是） | `0` |
| description | String | 否 | 指标说明 | `统计每月客户日均存款余额` |

**成功响应**：

```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 5,
    "metricCode": "MONTHLY_AVG_BALANCE",
    "metricName": "月日均存款余额",
    "metricLevel": 0,
    "factTableCode": "fact_balance",
    "aggregationType": "SUM_DIV_MONTH_DAYS",
    "createdTime": "2024-02-15 10:30:00"
  }
}
```

**错误响应示例**：

```json
{
  "success": false,
  "code": 400,
  "errorCode": "METRIC_CODE_DUPLICATE",
  "message": "指标编码已存在",
  "details": "指标编码【MONTHLY_AVG_BALANCE】已存在，请使用其他编码"
}
```

**可能错误码**：

| 错误码 | HTTP状态 | 说明 |
|--------|---------|------|
| `METRIC_CODE_DUPLICATE` | 400 | 指标编码已存在 |
| `FACT_TABLE_NOT_FOUND` | 404 | 事实表不存在 |
| `METRIC_FIELD_NOT_FOUND` | 404 | 度量字段不存在 |
| `DIMENSION_NOT_FOUND` | 404 | 维度不存在 |
| `DATE_DIMENSION_REQUIRED` | 400 | 缺少时间维度 |
| `AGGREGATION_TYPE_INVALID` | 400 | 聚合函数类型无效 |

---

##### 2. 创建复合指标

**API路径**：`POST /api/metric-compound-info`

**功能说明**：创建一个新的复合指标（L1/L2/L3指标）

**请求参数**：

```json
{
  "metricCode": "BALANCE_GROWTH_RATE",
  "metricName": "存款增长率",
  "metricType": "COMPOUND",
  "formulaExpression": "(日均存款余额_当月 / 日均存款余额_上月 - 1) * 100",
  "components": [
    {
      "componentMetricId": 5,
      "componentAlias": "日均存款余额_当月",
      "timeOffsetType": "CURRENT",
      "currencyConversion": 0,
      "componentOrder": 1
    },
    {
      "componentMetricId": 5,
      "componentAlias": "日均存款余额_上月",
      "timeOffsetType": "LAST_MONTH",
      "currencyConversion": 0,
      "componentOrder": 2
    }
  ],
  "description": "计算存款环比增长率"
}
```

**参数说明**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| metricCode | String | 是 | 指标编码（全局唯一） |
| metricName | String | 是 | 指标名称 |
| metricType | String | 是 | 指标类型（固定值：COMPOUND） |
| formulaExpression | String | 是 | 公式表达式（使用中文别名） |
| components | Array | 是 | 子指标配置数组 |
| components[].componentMetricId | Long | 是 | 子指标ID |
| components[].componentAlias | String | 是 | 子指标别名（用于公式） |
| components[].timeOffsetType | String | 否 | 时间偏移类型（CURRENT/LAST_MONTH等） |
| components[].timeOffsetValue | Integer | 否 | 时间偏移值（月数） |
| components[].currencyConversion | Integer | 否 | 是否币种折算 |
| components[].targetCurrency | String | 否 | 目标币种 |
| components[].exchangeRateDateType | String | 否 | 汇率日期类型 |
| components[].componentOrder | Integer | 是 | 组件顺序 |
| description | String | 否 | 指标说明 |

**成功响应**：

```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 94,
    "metricCode": "BALANCE_GROWTH_RATE",
    "metricName": "存款增长率",
    "metricLevel": 1,
    "formulaExpression": "(日均存款余额_当月 / 日均存款余额_上月 - 1) * 100",
    "componentCount": 2,
    "createdTime": "2024-02-15 14:30:00"
  }
}
```

**错误响应示例**：

```json
{
  "success": false,
  "code": 400,
  "errorCode": "DIMENSION_INTERSECTION_EMPTY",
  "message": "子指标维度交集为空",
  "details": {
    "subMetrics": [
      {"metricId": 5, "dimensions": ["customer_no", "data_date"]},
      {"metricId": 6, "dimensions": ["product_code", "data_date"]}
    ],
    "intersection": ["data_date"],
    "suggestion": "请调整子指标的维度选择，确保至少有一个公共维度"
  }
}
```

**可能错误码**：

| 错误码 | HTTP状态 | 说明 |
|--------|---------|------|
| `METRIC_CODE_DUPLICATE` | 400 | 指标编码已存在 |
| `FORMULA_SYNTAX_ERROR` | 400 | 公式语法错误 |
| `FORMULA_CIRCULAR_DEPENDENCY` | 400 | 公式循环依赖 |
| `DIMENSION_INTERSECTION_EMPTY` | 400 | 子指标维度交集为空 |
| `SUB_METRIC_NOT_FOUND` | 404 | 子指标不存在 |

---

##### 2-1. 查询维度交集

**API路径**：`POST /api/metric-compound-info/intersection-dimensions`

**功能说明**：计算多个子指标的维度交集（所有子指标共有的维度）

**请求参数**：

```json
{
  "componentMetricIds": [5, 96]
}
```

**参数说明**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| componentMetricIds | Array | 是 | 子指标ID数组（至少2个） |

**成功响应**：

```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "fieldCode": "dim01_custno",
      "fieldName": "客户号",
      "columnName": "customer_no"
    },
    {
      "fieldCode": "dim02_date",
      "fieldName": "业务日期",
      "columnName": "data_date"
    }
  ]
}
```

**响应字段说明**：

| 字段名 | 说明 |
|--------|------|
| fieldCode | 维度字段编码 |
| fieldName | 维度字段中文名称 |
| columnName | 实际表列名 |

**错误码**：

| 错误码 | HTTP状态码 | 说明 |
|--------|-----------|------|
| `INVALID_COMPONENT_IDS` | 400 | 子指标ID数组无效 |
| `COMPONENT_METRIC_NOT_FOUND` | 404 | 子指标不存在 |
| `DIMENSION_INTERSECTION_EMPTY` | 400 | 子指标维度交集为空 |

**调用时机**：
- 用户添加第2个子指标后，前端自动调用此API
- 用户添加第3个或更多子指标后，重新调用此API更新交集
- 返回的交集维度默认全选，用户可以取消部分维度

---

##### 2-2. 校验公式语法

**API路径**：`POST /api/metric-compound-info/validate-formula`

**功能说明**：校验复合指标公式语法的正确性（实时校验）

**请求参数**：

```json
{
  "formula": "(日均存款余额_上月 / 日均存款余额_当月 - 1) * 100",
  "components": [
    {
      "componentAlias": "日均存款余额_上月"
    },
    {
      "componentAlias": "日均存款余额_当月"
    }
  ]
}
```

**参数说明**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| formula | String | 是 | 公式表达式（使用中文别名） |
| components | Array | 是 | 子指标别名数组 |
| components[].componentAlias | String | 是 | 子指标别名 |

**成功响应**：

```json
{
  "success": true,
  "code": 200,
  "message": "公式语法正确",
  "data": {
    "valid": true,
    "errors": [],
    "warnings": [],
    "suggestions": []
  }
}
```

**校验失败响应**：

```json
{
  "success": false,
  "code": 400,
  "message": "公式语法错误",
  "data": {
    "valid": false,
    "errors": [
      {
        "type": "BRACKET_MISMATCH",
        "message": "括号不匹配：缺少右括号",
        "position": 25
      }
    ],
    "warnings": [],
    "suggestions": [
      "建议添加括号明确运算优先级"
    ]
  }
}
```

**响应字段说明**：

| 字段名 | 说明 |
|--------|------|
| valid | 校验是否通过（true/false） |
| errors | 错误列表（阻塞式问题） |
| errors[].type | 错误类型（BRACKET_MISMATCH, INVALID_CHAR, ALIAS_NOT_FOUND等） |
| errors[].message | 错误描述 |
| errors[].position | 错误位置（字符索引） |
| warnings | 警告列表（非阻塞式问题） |
| suggestions | 优化建议 |

**错误类型说明**：

| 错误类型 | 说明 | 示例 |
|---------|------|------|
| BRACKET_MISMATCH | 括号不匹配 | `(A + B` 缺少右括号 |
| INVALID_CHAR | 非法字符 | 包含 `@`, `#`, `$` 等非法字符 |
| ALIAS_NOT_FOUND | 别名不存在 | 公式中使用了未定义的别名 |
| INVALID_SYNTAX | 语法错误 | 连续运算符 `A++B` |
| EMPTY_FORMULA | 公式为空 | 公式表达式为空 |

**调用时机**：
- 用户每次修改公式后自动调用（实时校验）
- 用户点击"保存"前必须通过校验

---

##### 3. 执行脚本

**API路径**：`POST /api/metric/scripts/{id}/execute`

**功能说明**：执行指标计算脚本，计算指标数据

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 脚本ID |

**请求参数**：

```json
{
  "etlDate": "2024-02-15",
  "async": false
}
```

**参数说明**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| etlDate | String | 是 | ETL日期（格式：yyyy-MM-dd） |
| async | Boolean | 否 | 是否异步执行（默认false） |

**成功响应**（同步执行）：

```json
{
  "success": true,
  "code": 200,
  "message": "脚本执行成功",
  "data": {
    "scriptId": 10,
    "etlDate": "2024-02-15",
    "execStatus": "SUCCESS",
    "affectedRows": 1500,
    "execDurationMs": 5230,
    "startTime": "2024-02-15 10:30:00",
    "endTime": "2024-02-15 10:30:05"
  }
}
```

**成功响应**（异步执行）：

```json
{
  "success": true,
  "code": 202,
  "message": "脚本已提交，正在后台执行",
  "data": {
    "taskId": "task_123456",
    "scriptId": 10,
    "etlDate": "2024-02-15",
    "statusUrl": "/api/metric/scripts/tasks/task_123456"
  }
}
```

**错误响应示例**：

```json
{
  "success": false,
  "code": 409,
  "errorCode": "SCRIPT_ALREADY_RUNNING",
  "message": "脚本正在执行中",
  "details": {
    "scriptId": 10,
    "startedBy": "user1",
    "startTime": "2024-02-15 10:25:00",
    "suggestion": "该脚本正在被user1执行，请稍后再试"
  }
}
```

**可能错误码**：

| 错误码 | HTTP状态 | 说明 |
|--------|---------|------|
| `SCRIPT_NOT_FOUND` | 404 | 脚本不存在 |
| `SCRIPT_ALREADY_RUNNING` | 409 | 脚本正在执行中 |
| `METRIC_CALC_FAILED` | 500 | 指标计算失败 |
| `SCRIPT_EXEC_TIMEOUT` | 504 | 脚本执行超时 |
| `INVALID_ETL_DATE` | 400 | ETL日期格式无效 |

---

##### 4. 查询指标数据（指标超市）

**API路径**：`POST /api/metric/market/query`

**功能说明**：从指标计算结果表查询指标数据

**请求参数**：

```json
{
  "metricCodes": ["MONTHLY_AVG_BALANCE", "DAILY_BALANCE_SUM"],
  "dataDateStart": "2024-01-01",
  "dataDateEnd": "2024-02-15",
  "dimensions": {
    "customer_no": "C001",
    "product_code": "P101"
  },
  "isPageQuery": true,
  "currentPage": 1,
  "pageSize": 10
}
```

**参数说明**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| metricCodes | Array | 是 | 指标编码数组 |
| dataDateStart | String | 否 | 开始日期（yyyy-MM-dd） |
| dataDateEnd | String | 否 | 结束日期（yyyy-MM-dd） |
| dimensions | Object | 否 | 维度筛选条件（key:value） |
| isPageQuery | Boolean | 否 | 是否分页查询（默认true） |
| currentPage | Integer | 否 | 当前页码（默认1） |
| pageSize | Integer | 否 | 每页大小（默认10） |

**成功响应**：

```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "metricCode": "MONTHLY_AVG_BALANCE",
        "metricName": "月日均存款余额",
        "dataDate": "2024-02-15",
        "metricValue": 50000.00,
        "dimensions": {
          "customer_no": "C001",
          "data_date": "2024-02-15"
        }
      }
    ],
    "total": 150,
    "current": 1,
    "size": 10
  }
}
```

**错误响应示例**：

```json
{
  "success": false,
  "code": 400,
  "errorCode": "DIMENSION_VALUE_INVALID",
  "message": "维度值无效",
  "details": {
    "dimension": "customer_no",
    "value": "INVALID",
    "suggestion": "客户号【INVALID】不存在"
  }
}
```

**可能错误码**：

| 错误码 | HTTP状态 | 说明 |
|--------|---------|------|
| `METRIC_NOT_FOUND` | 404 | 指标不存在 |
| `DIMENSION_VALUE_INVALID` | 400 | 维度值无效 |
| `QUERY_TIMEOUT` | 504 | 查询超时 |

---

### 10.2 页面-功能-API-库表血缘关系示例

#### 10.2.1 基础指标定义完整数据流

**页面**：基础指标定义页面
**路径**：`/metric/base-info/create`

**完整数据流**：

```
用户操作：选择事实表
  ↓
前端调用：GET /api/data-tables
  ↓
后端查询：SELECT * FROM data_table_def WHERE is_enable = 1
  ↓
返回事实表列表供用户选择
  ↓
用户操作：点击"同步表结构"
  ↓
前端调用：POST /api/data-tables/sync-schema
  ↓
后端执行：
  1. 连接数据源（从data_source_config获取连接信息）
  2. 执行DESCRIBE table_name
  3. 解析表结构
  4. 写入data_field_def表
  ↓
用户操作：选择度量字段
  ↓
前端调用：GET /api/metric-base-info/available-dimensions?tableCode=xxx
  ↓
后端查询：
  SELECT
    ddf.field_name,
    ddf.field_alias,
    ddf.dimension_field_code,
    dff.field_code as dim_field_code,
    dff.field_name as dim_field_name
  FROM data_field_def ddf
  LEFT JOIN dim_field_def dff ON dff.field_code = ddf.dimension_field_code
  WHERE ddf.table_code = 'xxx'
    AND ddf.field_usage_type = 'DIMENSION'
  ↓
返回可用维度列表供用户选择
  ↓
用户操作：选择维度、配置参数、点击"保存"
  ↓
前端调用：POST /api/metric-base-info
  ↓
后端执行事务：
  BEGIN
    INSERT INTO metric_base_info (...) VALUES (...);
    INSERT INTO metric_dimension (...，dim_source='MANUAL') VALUES (...);
  COMMIT
  ↓
返回保存成功
```

**涉及表**：
- 输入：`data_table_def`, `data_field_def`, `dim_field_def`
- 输出：`metric_base_info`, `metric_dimension`

---

#### 10.2.2 复合指标维度交集计算流程

**用户操作**：添加子指标后查看维度交集
**前端调用**：`POST /api/metric-compound-info/intersection-dimensions`

**请求参数**：
```json
{
  "componentMetricIds": [5, 96]
}
```

**后端执行SQL**：

```sql
-- 获取所有子指标的维度交集
SELECT
  dfd.field_code,
  dfd.field_name,
  dfd.column_name,
  COUNT(*) as occurrence_count
FROM metric_dimension md
INNER JOIN dim_field_def dfd ON dfd.field_code = md.dim_field_code
WHERE md.metric_id IN (5, 96)  -- 从请求参数获取
GROUP BY dfd.field_code, dfd.field_name, dfd.column_name
HAVING occurrence_count = 2;  -- 子指标数量
```

**响应格式**：
```json
{
  "success": true,
  "data": [
    {
      "fieldCode": "dim01_custno",
      "fieldName": "客户号",
      "columnName": "customer_no"
    },
    {
      "fieldCode": "dim02_date",
      "fieldName": "业务日期",
      "columnName": "data_date"
    }
  ]
}
```

**涉及表**：
- 输入：`metric_component`, `metric_dimension`
- 输出：交集维度列表（field_code, field_name, column_name）

---

#### 10.2.3 脚本执行数据流

**用户操作**：点击"执行脚本"
**前端调用**：`POST /api/metric/scripts/{id}/execute`

**后端执行流程**：

```java
// 1. 读取脚本
MetricScript script = metricScriptMapper.selectById(scriptId);

// 2. 替换ETL日期
String sql = script.getScriptContent()
    .replace("${etl_date}", etlDate);

// 3. 执行SQL（事务）
SqlSession session = sqlSessionFactory.openSession(ExecutorType.BATCH, false);
long startTime = System.currentTimeMillis();
int affectedRows = 0;
boolean hasError = false;
String errorMessage = null;

try {
    // 3.1 开启事务
    // 注意：MyBatis的sqlSessionFactory.openSession(autoCommit=false)已关闭自动提交

    // 3.2 删除旧数据（同一天同一指标的历史数据）
    int deletedRows = session.update(
        "DELETE FROM metric_calc_result " +
        "WHERE metric_id = #{metricId} AND data_date = #{etlDate}",
        Map.of("metricId", script.getMetricId(), "etlDate", etlDate)
    );
    log.info("删除旧数据：{} 条", deletedRows);

    // 3.3 执行计算脚本（可能是多条SQL语句，按分号分割）
    String[] sqlStatements = sql.split(";");
    for (int i = 0; i < sqlStatementDIM.length; i++) {
        String statement = sqlStatements[i].trim();
        if (statement.isEmpty()) continue;

        int rows = session.update(statement);
        affectedRows += rows;
        log.info("执行第{}个SQL语句，影响行数：{}", i + 1, rows);
    }

    // 3.4 记录执行日志
    long execDurationMs = System.currentTimeMillis() - startTime;
    Map<String, Object> logParams = Map.of(
        "scriptId", script.getId(),
        "scriptContent", script.getScriptContent(),
        "execDate", etlDate,
        "execStatus", "SUCCESS",
        "affectedRows", affectedRows,
        "execDurationMs", execDurationMs,
        "startTime", startTime,
        "endTime", System.currentTimeMillis()
    );
    session.insert("insertMetricScriptExecLog", logParams);

    // 3.5 提交事务
    session.commit();

    log.info("脚本执行成功：scriptId={}, affectedRows={}, duration={}ms",
        script.getId(), affectedRows, execDurationMs);

} catch (Exception e) {
    // 3.6 回滚事务
    hasError = true;
    errorMessage = e.getMessage();
    session.rollback();

    log.error("脚本执行失败：scriptId={}, error={}", script.getId(), errorMessage, e);

    // 3.7 记录失败日志
    long execDurationMs = System.currentTimeMillis() - startTime;
    try {
        Map<String, Object> logParams = Map.of(
            "scriptId", script.getId(),
            "scriptContent", script.getScriptContent(),
            "execDate", etlDate,
            "execStatus", "FAILED",
            "affectedRows", 0,
            "execDurationMs", execDurationMs,
            "errorMessage", errorMessage,
            "startTime", startTime,
            "endTime", System.currentTimeMillis()
        );
        session.insert("insertMetricScriptExecLog", logParams);
        session.commit();  // 独立提交日志
    } catch (Exception logException) {
        log.error("记录失败日志时出错：{}", logException.getMessage());
        session.rollback();
    }

    // 3.8 重新抛出异常
    throw new BusinessException("脚本执行失败：" + errorMessage, e);
} finally {
    // 3.9 关闭会话
    session.close();
}

// 4. 返回结果
return new ExecResult(affectedRows, System.currentTimeMillis() - startTime, !hasError, errorMessage);
```

**事务处理关键点**：

1. **原子性保证**：
   - 删除旧数据和插入新数据必须在同一事务中
   - 任何步骤失败都会回滚所有操作
   - 确保不会出现"旧数据已删除，新数据插入失败"的不一致状态

2. **错误恢复**：
   - 如果脚本执行失败，旧数据不会被删除（因为事务回滚）
   - 用户可以修复脚本后重新执行
   - 数据一致性得到保证

3. **日志记录**：
   - 成功和失败都需要记录日志
   - 日志记录使用独立事务（commit），不受主事务回滚影响
   - 便于追踪执行历史和排查问题

4. **性能监控**：
   - 记录执行时间（execDurationMs）
   - 记录影响行数（affectedRows）
   - 便于性能优化和异常检测

**并发控制**：

为防止同一脚本被多个用户/进程同时执行，采用MySQL GET_LOCK机制实现并发控制。

**方案特点**：
- ✅ 数据库级别的锁，可靠性高
- ✅ 自动释放（连接断开时）
- ✅ 支持超时设置
- ✅ 无需额外依赖

**实现代码**：

```java
/**
 * 执行脚本（带并发控制）
 */
public void executeScriptWithLock(Long scriptId, String etlDate) {
    String lockKey = "metric_script_" + scriptId + "_" + etlDate;
    int lockTimeoutSeconds = 0;  // 0表示无限等待，或设置为300（5分钟）
    int maxRetries = 3;
    int retryDelayMs = 1000;

    for (int attempt = 1; attempt <= maxRetries; attempt++) {
        try {
            // 1. 获取锁
            Integer lockResult = session.selectOne(
                "SELECT GET_LOCK('" + lockKey + "', " + lockTimeoutSeconds + ")"
            );

            if (lockResult == null || lockResult != 1) {
                // 获取锁失败
                if (attempt < maxRetries) {
                    log.warn("获取锁失败，第{}次重试... (lockKey={})", attempt, lockKey);
                    Thread.sleep(retryDelayMs);
                    continue;
                } else {
                    throw new BusinessException("SCRIPT_ALREADY_RUNNING",
                        "脚本正在执行中，请稍后重试");
                }
            }

            // 2. 执行脚本（在事务中）
            try {
                executeScript(scriptId, etlDate);
                session.commit();
            } finally {
                // 3. 释放锁（无论成功或失败）
                session.update("SELECT RELEASE_LOCK('" + lockKey + "')");
            }

            // 成功执行，退出重试循环
            break;

        } catch (SQLException e) {
            log.error("并发控制异常: ", e);
            throw new BusinessException("SYSTEM_ERROR", "系统内部错误");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("SYSTEM_ERROR", "操作被中断");
        }
    }
}

/**
 * 执行脚本核心逻辑
 */
@Transactional(rollbackFor = Exception.class)
public void executeScript(Long scriptId, String etlDate) {
    // 1. 查询脚本
    MetricScript script = metricScriptMapper.selectById(scriptId);

    // 2. 二次验证：检查执行状态
    if (2 == script.getScriptStatus()) {
        throw new BusinessException("SCRIPT_ALREADY_RUNNING", "脚本正在执行中");
    }
    // script_status: 0-草稿，1-已生成，2-已发布，3-运行中（执行时临时状态）

    // 3. 更新状态为RUNNING
    metricScriptMapper.updateStatus(scriptId, "RUNNING");

    try {
        // 4. 替换ETL日期参数
        String sql = script.getScriptContent()
            .replace("${etl_date}", etlDate);

        // 5. 删除旧数据（统一使用预编译参数）
        String deleteSql = "DELETE FROM metric_calc_result " +
            "WHERE metric_id = #{metricId} AND data_date = #{etlDate}";
        session.update(deleteSql, Map.of("metricId", script.getMetricId(), "etlDate", etlDate));

        // 6. 执行计算脚本
        String[] statements = sql.split(";");
        int affectedRows = 0;
        for (String stmt : statements) {
            if (StringUtilDIM.isNotBlank(stmt)) {
                affectedRows += session.update(stmt);
            }
        }

        // 7. 记录执行日志
        MetricScriptExecLog log = new MetricScriptExecLog();
        log.setScriptId(scriptId);
        log.setExecDate(etlDate);
        log.setExecStatus("SUCCESS");
        log.setAffectedRows(affectedRows);
        metricScriptExecLogMapper.insert(log);

    } catch (Exception e) {
        // 8. 异常处理：回滚事务
        metricScriptMapper.updateStatus(scriptId, "FAILED");
        throw new BusinessException("METRIC_CALC_FAILED",
            "脚本执行失败: " + e.getMessage());
    } finally {
        // 9. 恢复状态
        metricScriptMapper.updateStatus(scriptId, "IDLE");
    }
}
```

**参数说明**：

| 参数 | 推荐值 | 说明 |
|------|-------|------|
| lockTimeoutSeconds | 0 或 300 | 0=无限等待，300=等待5分钟后超时 |
| maxRetries | 3 | 最多重试3次 |
| retryDelayMs | 1000 | 每次重试间隔1秒 |

> **说明**：如需支持微服务架构的分布式部署场景，可改用Redis分布式锁方案替代GET_LOCK。

---

### 10.3 数据库表关系总结

#### 10.3.1 核心表关联关系

```
data_source_config (数据源)
  ├─ 1:N ─> dim_table_def (维度表定义)
  │             └─ 1:N ─> dim_field_def (维度字段)
  │
  └─ 1:N ─> data_table_def (事实表定义)
                └─ 1:N ─> data_field_def (事实表字段)
                          ├─ N:1 ─> dim_field_def (维度绑定)

metric_base_info (指标基础信息)
  ├─ 1:N ─> metric_component (子指标关系)
  │             └─ N:1 ─> metric_base_info (自关联)
  │
  ├─ 1:N ─> metric_dimension (维度关系)
  │             └─ N:1 ─> dim_field_def
  │
  ├─ 1:N ─> metric_calc_result (计算结果)
  │
  ├─ 1:N ─> metric_script (脚本)
  │             └─ 1:N ─> metric_script_exec_log (执行日志)
  │
  └─ 1:N ─> metric_version (版本管理)
```

---

## 附录：业务流程信息流向图详解

本附录提供3个核心业务流程的完整信息流向图，展示每个环节的数据输入、处理逻辑和输出结果。

### 附1：基础指标定义完整信息流向图

```
┌─────────────────────────────────────────────────────────────────┐
│                    基础指标定义完整信息流向图                      │
└─────────────────────────────────────────────────────────────────┘

前端界面
  │
  ├─ 【步骤1】用户选择事实表
  │     ↓
  │  GET /api/data-tables
  │     ↓
  │  后端: SELECT * FROM data_table_def WHERE is_enable = 1
  │     ↓
  │  返回: [{tableCode: "fact_balance", tableName: "余额明细表"}]
  │     ↓
  │  前端: 下拉展示（显示tableName，传递tableCode）
  │
  ├─ 【步骤2】用户点击"同步表结构"
  │     ↓
  │  POST /api/data-tables/sync-schema
  │  参数: {sourceId: 1, tableName: "fact_balance"}
  │     ↓
  │  后端执行:
  │  1. 查询data_source_config获取连接信息
  │  2. 解密密码（AES-256）
  │  3. 连接数据源
  │  4. 执行DESCRIBE table_name
  │  5. 解析字段信息
  │  6. 启发式判断字段用途类型（DIMENSION/METRIC）
  │  7. 生成field_code（使用字段名）
  │  8. 删除旧字段定义
  │  9. 插入新字段定义到data_field_def
  │     ↓
  │  返回: 字段列表（包含field_code和column_name）
  │
  ├─ 【步骤3】用户配置字段用途
  │     ↓
  │  前端: 字段列表，每个字段有下拉选择【维度/度量】
  │     ↓
  │  【断点A】如果选择"维度"
  │     ↓
  │  GET /api/dim-fields?usageType=DIMENSION
  │     ↓
  │  后端: SELECT * FROM dim_field_def WHERE is_enable = 1
  │     ↓
  │  返回: [{fieldCode: "dim01_custno", fieldName: "客户号"}, ...]
  │     ↓
  │  前端: 下拉展示，用户选择
  │     ↓
  │  存储: dimension_field_code = "dim01_custno"
  │
  ├─ 【步骤4】用户填写基础指标表单
  │     ↓
  │  表单数据:
  │  {
  │    metricCode: "MONTHLY_AVG_BALANCE",
  │    metricName: "月日均存款余额",
  │    factTableCode: "fact_balance",  // ← 传递table_code
  │    metricFieldCode: "balance_amount",  // ← 传递field_code
  │    aggregationType: "SUM_DIV_MONTH_DAYS",
  │    timeRangeConfig: "{\"range_type\":\"LAST_FULL_MONTH\"}",  // ← 使用下划线
  │    dimensions: ["dim01_custno", "dim02_date"]  // ← 传递field_code数组
  │  }
  │     ↓
  │  POST /api/metric-base-info
  │     ↓
  │  【步骤5】后端处理流程
  │     ↓
  │  5.1 参数验证
  │     ↓
  │  5.2 查询配置表获取实际表名列名
  │      ↓
  │      SELECT table_name FROM data_table_def WHERE table_code = 'fact_balance'
  │      → 返回: "fact_balance"
  │      ↓
  │      SELECT column_name FROM data_field_def WHERE field_code = 'balance_amount'
  │      → 返回: "balance_amount"
  │      ↓
  │      SELECT dfd.column_name, dfd.table_name, dtd.table_name
  │      FROM dim_field_def dfd
  │      LEFT JOIN dim_table_def dtd ON dtd.table_code = dfd.table_code
  │      WHERE dfd.field_code IN ('dim01_custno', 'dim02_date')
  │      → 返回: [{column_name: "customer_no", table_name: "dim_customer"}, ...]
  │     ↓
  │  5.3 生成维度脊柱SQL
  │      ↓
  │      SELECT DISTINCT
  │        actual_customer.customer_no,
  │        actual_date.data_date
  │      FROM dim_customer actual_customer
  │      CROSS JOIN dim_date actual_date
  │      WHERE actual_date.data_date = '${etl_date}'  ← 增量过滤
  │     ↓
  │  5.4 生成完整SQL
  │      ↓
  │      INSERT INTO metric_calc_result (
  │        metric_id, metric_code, metric_value, data_date, dimension_values, ...
  │      )
  │      SELECT
  │        #{metric_id} as metric_id,
  │        #{metric_code} as metric_code,
  │        (SUM(balance_amount) / DAY(LAST_DAY('${etl_date}'))) as metric_value,
  │        DIM.data_date,
  │        JSON_OBJECT('cust_no', DIM.customer_no) as dimension_values,
  │        ...
  │      FROM ({维度脊柱SQL}) DIM
  │      LEFT JOIN fact_balance FACT
  │        ON FACT.customer_no = DIM.customer_no
  │       AND FACT.data_date = DIM.data_date
  │      WHERE FACT.data_date >= DATE_FORMAT('${etl_date}', '%Y-%m-01')
  │        AND FACT.data_date <= LAST_DAY('${etl_date}')
  │      GROUP BY DIM.data_date, DIM.customer_no
  │     ↓
  │  5.5 保存到数据库
  │      ↓
  │      BEGIN TRANSACTION
  │        INSERT INTO metric_base_info (
  │          metric_code, metric_name, metric_level, fact_table_code,
  │          metric_field_code, aggregation_type, time_range_config, ...
  │        ) VALUES (
  │          'MONTHLY_AVG_BALANCE', '月日均存款余额', 0, 'fact_balance',
  │          'balance_amount', 'SUM_DIV_MONTH_DAYS', '{"range_type":"LAST_FULL_MONTH"}', ...
  │        );
  │
  │        INSERT INTO metric_dimension (
  │          metric_id, dim_field_code, dim_source, display_order
  │        ) VALUES
  │          (#{metric_id}, 'dim01_custno', 'MANUAL', 1),
  │          (#{metric_id}, 'dim02_date', 'MANUAL', 2);
  │      COMMIT TRANSACTION
  │     ↓
  │  【步骤6】返回成功响应
  │     ↓
  │  返回: {
  │    success: true,
  │    data: {
  │      id: 5,
  │      metricCode: "MONTHLY_AVG_BALANCE",
  │      metricLevel: 0,
  │      previewSql: "{生成的SQL}"
  │    }
  │  }
```

**关键断点说明**：
- **断点A**：维度字段绑定需要调用`GET /api/dim-fields` API获取可用维度列表
- **参数传递**：前端统一传递`field_code`和`table_code`，后端查询配置表获取`column_name`和`table_name`

---

### 附2：复合指标定义完整信息流向图

```
┌─────────────────────────────────────────────────────────────────┐
│                   复合指标定义完整信息流向图                      │
└─────────────────────────────────────────────────────────────────┘

前端界面
  │
  ├─ 【步骤1】用户添加子指标1
  │     ↓
  │  GET /api/metric-base-info?level=0
  │     ↓
  │  返回: 所有L0指标列表
  │     ↓
  │  用户选择: "日均存款余额"
  │     ↓
  │  【步骤2】配置子指标参数
  │     ↓
  │  配置数据:
  │  {
  │    componentMetricId: 5,  // metric_base_info.id
  │    componentAlias: "存款余额_当月",  // 用户输入或自动生成
  │    timeOffsetType: "CURRENT",  // 从下拉选择
  │    timeOffsetValue: null,  // CURRENT不需要
  │    currencyConversion: 0,  // 不折算
  │    targetCurrency: null,
  │    exchangeRateDateType: null
  │  }
  │     ↓
  │  【步骤3】前端自动计算维度交集（预览）
  │     ↓
  │  POST /api/metric-compound-info/intersection-dimensions
  │  参数: {componentMetricIds: [5, 96]}
  │     ↓
  │  后端计算交集（修正版SQL）:
  │  SELECT
  │    dfd.field_code,
  │    dfd.field_name,  ← 新增JOIN
  │    dfd.column_name,
  │    COUNT(*) as cnt
  │  FROM metric_dimension md
  │  INNER JOIN dim_field_def dfd ON dfd.field_code = md.dim_field_code
  │  WHERE md.metric_id IN (5, 96)
  │  GROUP BY dfd.field_code, dfd.field_name, dfd.column_name
  │  HAVING cnt = (SELECT COUNT(*) FROM (5, 96) AS sub)
  │     ↓
  │  返回: [
  │    {fieldCode: "dim01_custno", fieldName: "客户号", columnName: "customer_no"},
  │    {fieldCode: "dim02_date", fieldName: "业务日期", columnName: "data_date"}
  │  ]
  │     ↓
  │  前端: 展示交集维度列表
  │     ↓
  │  用户勾选: [customer_no, data_date]
  │
  ├─ 【步骤4】用户添加子指标2（同上）
  │
  ├─ 【步骤5】用户编写公式
  │     ↓
  │  公式: (存款余额_当月 / 存款余额_上月) * 100
  │     ↓
  │  【步骤6】公式实时校验
  │     ↓
  │  POST /api/metric-compound-info/validate-formula
  │  参数: {
  │    formula: "(存款余额_当月 / 存款余额_上月) * 100",
  │    components: [
  │      {componentAlias: "存款余额_当月"},
  │      {componentAlias: "存款余额_上月"}
  │    ]
  │  }
  │     ↓
  │  后端校验:
  │  1. 括号匹配检查
  │  2. 非法字符检查
  │  3. 别名是否存在检查
  │  4. 语法规则检查（不允许连续运算符等）
  │     ↓
  │  返回: {valid: true, errors: [], warnings: []}
  │     ↓
  │  前端: 显示校验结果
  │
  ├─ 【步骤7】用户点击"保存"
  │     ↓
  │  POST /api/metric-compound-info
  │  参数: {
  │    metricCode: "BALANCE_GROWTH_RATE",
  │    metricName: "存款增长率",
  │    formulaExpression: "(存款余额_当月 / 存款余额_上月) * 100",
  │    components: [
  │      {
  │        componentMetricId: 5,
  │        componentAlias: "存款余额_当月",
  │        timeOffsetType: "CURRENT",
  │        ...
  │      },
  │      {
  │        componentMetricId: 5,
  │        componentAlias: "存款余额_上月",
  │        timeOffsetType: "LAST_MONTH",
  │        ...
  │      }
  │    ],
  │    dimensions: ["dim01_custno", "dim02_date"]  // field_code数组
  │  }
  │     ↓
  │  【步骤8】后端处理流程
  │     ↓
  │  8.1 校验公式语法
  │     ↓
  │  8.2 检测循环依赖
  │      ↓
  │      递归检查:
  │      - 当前指标 → 子指标1
  │      - 当前指标 → 子指标2
  │      - 如果子指标1 → 子指标2 → 当前指标，则报错
  │     ↓
  │  8.3 计算metric_level
  │      ↓
  │      SELECT COALESCE(MAX(metric_level), 0) + 1
  │      FROM metric_base_info mb
  │      INNER JOIN metric_component mc ON mc.component_metric_id = mb.id
  │      WHERE mc.metric_id = #{当前指标ID}
  │      → MAX(0, 0) + 1 = 1
  │     ↓
  │  8.4 生成复合指标SQL
  │      ↓
  │      SELECT
  │        DIM.data_date,
  │        DIM.customer_no,
  │        ((M1.存款余额_当月 / M2.存款余额_上月) - 1) * 100 AS metric_value
  │      FROM ({维度脊柱SQL}) DIM
  │      LEFT JOIN (
  │        /* 子指标1：存款余额 - 当月 */
  │        SELECT data_date,
  │               JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.customer_no')) AS customer_no,
  │               SUM(metric_value) AS 存款余额_当月
  │        FROM metric_calc_result
  │        WHERE metric_id = 5 AND data_date = '${etl_date}'
  │        GROUP BY data_date,
  │                  JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.customer_no'))
  │      ) M1 ON M1.data_date = DIM.data_date AND M1.customer_no = DIM.customer_no
  │      LEFT JOIN (
  │        /* 子指标2：存款余额 - 上月 */
  │        SELECT data_date,
  │               JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.customer_no')) AS customer_no,
  │               SUM(metric_value) AS 存款余额_上月
  │        FROM metric_calc_result
  │        WHERE metric_id = 5
  │          AND data_date = DATE_ADD('${etl_date}', INTERVAL -1 MONTH)
  │        GROUP BY data_date,
  │                  JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.customer_no'))
  │      ) M2 ON M2.data_date = DIM.data_date AND M2.customer_no = DIM.customer_no
  │      WHERE DIM.data_date = '${etl_date}'
  │     ↓
  │  8.5 保存到数据库
  │      ↓
  │      BEGIN TRANSACTION
  │        INSERT INTO metric_base_info (
  │          metric_code, metric_name, metric_level, formula_expression, ...
  │        ) VALUES (
  │          'BALANCE_GROWTH_RATE', '存款增长率', 1,
  │          '(存款余额_当月 / 存款余额_上月) * 100', ...
  │        );
  │
  │        INSERT INTO metric_component (
  │          metric_id, component_metric_id, component_alias,
  │          time_offset_type, time_offset_value, component_order, ...
  │        ) VALUES
  │          (#{metric_id}, 5, '存款余额_当月', 'CURRENT', NULL, 1, ...),
  │          (#{metric_id}, 5, '存款余额_上月', 'LAST_MONTH', NULL, 2, ...);
  │
  │        INSERT INTO metric_dimension (
  │          metric_id, dim_field_code, dim_source, display_order
  │        ) VALUES
  │          (#{metric_id}, 'dim01_custno', 'AUTO', 1),
  │          (#{metric_id}, 'dim02_date', 'AUTO', 2);
  │      COMMIT TRANSACTION
  │     ↓
  │  【步骤9】返回成功响应
  │     ↓
  │  返回: {
  │    success: true,
  │    data: {
  │      id: 94,
  │      metricCode: "BALANCE_GROWTH_RATE",
  │      metricLevel: 1,
  │      previewSql: "{生成的SQL}"
  │    }
  │  }
```

**关键断点说明**：
- **步骤3**：维度交集计算SQL已修正，包含JOIN dim_field_def表，返回field_code、field_name、column_name
- **步骤6**：公式校验需要调用专门的API：`POST /api/metric-compound-info/validate-formula`
- **步骤8.2**：循环依赖检测应在保存时一次性检测，而非添加子指标时逐个检测

---

### 附3：脚本执行完整信息流向图

```
┌─────────────────────────────────────────────────────────────────┐
│                    脚本执行完整信息流向图                         │
└─────────────────────────────────────────────────────────────────┘

用户操作
  │
  ├─ 【步骤1】用户选择脚本和ETL日期
  │     ↓
  │  GET /api/metric/scripts?metricLevel=0
  │     ↓
  │  返回: L0脚本列表
  │     ↓
  │  用户选择: 脚本ID=10, ETL日期=2024-02-15
  │
  ├─ 【步骤2】用户点击"执行脚本"
  │     ↓
  │  POST /api/metric/scripts/10/execute
  │  参数: {etlDate: "2024-02-15", async: false}
  │     ↓
  │  【步骤3】后端处理流程
  │     ↓
  │  3.1 并发控制检查
  │      ↓
  │      SELECT GET_LOCK('metric_script_10_2024-02-15', 0)
  │      → 如果返回1，获取锁成功
  │      → 如果返回0或NULL，锁已被占用，返回错误
  │     ↓
  │  3.2 读取脚本内容
  │      ↓
  │      SELECT * FROM metric_script WHERE id = 10
  │      → 返回: {
  │           id: 10,
  │           script_content: "-- L0层级脚本\nSET @etl_date = '${etl_date}';\n...",
  │           script_status: 1  // 1-已生成，2-已发布
  │         }
  │     ↓
  │  3.3 更新脚本状态为运行中
  │      ↓
  │      UPDATE metric_script
  │      SET script_status = 3  // 3-运行中（临时状态）
  │      WHERE id = 10
  │     ↓
  │  3.4 替换etl_date参数
  │      ↓
  │      原脚本: SET @etl_date = '${etl_date}';
  │      替换后: SET @etl_date = '2024-02-15';
  │      ↓
  │      注意：脚本中所有${etl_date}都替换为'2024-02-15'
  │     ↓
  │  3.5 开启事务（BATCH模式）
  │      ↓
  │      SqlSession session = sqlSessionFactory.openSession(ExecutorType.BATCH, false);
  │      long startTime = System.currentTimeMillis();
  │      int affectedRows = 0;
  │     ↓
  │  3.6 删除旧数据（统一使用预编译参数）
  │      ↓
  │      -- 注意：删除条件使用预编译参数，字段名统一为data_date
  │      DELETE FROM metric_calc_result
  │      WHERE metric_id = #{metricId}  -- 从脚本中解析metric_id列表
  │        AND data_date = #{etlDate}  -- 预编译参数
  │      → 删除旧数据
  │     ↓
  │  3.7 执行计算SQL
  │      ↓
  │      -- 按分号分割SQL
  │      String[] sqlStatements = scriptContent.split(";");
  │      for (String sql : sqlStatements) {
  │        if (StringUtilDIM.isNotBlank(sql)) {
  │          int rows = session.update(sql);
  │          affectedRows += rows;
  │        }
  │      }
  │     ↓
  │  3.8 记录执行日志（独立事务）
  │      ↓
  │      INSERT INTO metric_script_exec_log (
  │        script_id, exec_date, exec_status, affected_rows,
  │        exec_duration_ms, start_time, end_time
  │      ) VALUES (
  │        10, '2024-02-15', 'SUCCESS', #{affectedRows},
  │        #{execDurationMs}, #{startTime}, NOW()
  │      )
  │      → 使用独立事务（REQUIRES_NEW）提交，不受主事务影响
  │     ↓
  │  3.9 提交事务
  │      ↓
  │      session.commit();
  │     ↓
  │  3.10 恢复脚本状态
  │       ↓
  │       UPDATE metric_script
  │       SET script_status = 1  // 恢复为"已生成"状态
  │       WHERE id = 10
  │     ↓
  │  3.11 释放锁
  │      ↓
  │      SELECT RELEASE_LOCK('metric_script_10_2024-02-15')
  │     ↓
  │  【步骤4】返回成功响应
  │     ↓
  │  返回: {
  │    success: true,
  │    code: 200,
  │    message: "脚本执行成功",
  │    data: {
  │      scriptId: 10,
  │      etlDate: "2024-02-15",
  │      execStatus: "SUCCESS",
  │      affectedRows: 50000,
  │      execDurationMs: 15000,
  │      startTime: "2024-02-15 10:30:00",
  │      endTime: "2024-02-15 10:30:15"
  │    }
  │  }
  │
  └─ 【异常处理】
     ↓
     如果执行失败：
  │     ↓
  │  session.rollback();  -- 回滚主事务
  │     ↓
  │  -- 记录失败日志（独立事务）
  │  INSERT INTO metric_script_exec_log (
  │    script_id, exec_date, exec_status, affected_rows,
  │    exec_duration_ms, error_message, start_time, end_time
  │  ) VALUES (
  │    10, '2024-02-15', 'FAILED', 0,
  │    #{execDurationMs}, #{errorMessage}, #{startTime}, NOW()
  │  )
  │  → 独立事务提交
  │     ↓
  │  -- 恢复脚本状态
  │  UPDATE metric_script
  │  SET script_status = 1  // 恢复为"已生成"状态
  │  WHERE id = 10
  │     ↓
  │  -- 释放锁
  │  SELECT RELEASE_LOCK('metric_script_10_2024-02-15')
  │     ↓
  │  返回错误响应: {
  │    success: false,
  │    errorCode: "METRIC_CALC_FAILED",
  │    errorMessage: "脚本执行失败: #{errorMessage}"
  │  }
```

**关键断点说明**：
- **步骤3.2**：script_status字段：0-草稿，1-已生成，2-已发布，3-运行中（执行时临时状态）
- **步骤3.6**：删除旧数据统一使用预编译参数，字段名统一为data_date（不是etl_date）
- **步骤3.8**：执行日志使用独立事务提交，不受主事务回滚影响
- **并发控制**：使用MySQL GET_LOCK机制实现脚本并发控制

---

**文档变更记录**

| 版本 | 日期 | 变更内容 | 变更人 |
|------|------|---------|--------|

