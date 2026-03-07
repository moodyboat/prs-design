# 🎯 维度字段映射问题诊断与解决方案

**问题发现时间：** 2026-03-07
**影响范围：** 带维度的指标计算功能
**根本原因：** 字段码命名规范不统一，导致SQL生成器映射错误

---

## 🔍 问题诊断

### 错误现象

```
Unknown column 'd1.customer_id' in 'field list'
Unknown column 'd3.date_value' in 'field list'
SQL String cannot be empty
```

### 根本原因

**字段码命名不统一：**

1. **维度表字段码** - 使用 `dim_` 前缀
   - `dim_customer_id` -> `customer_id`
   - `dim_currency_code` -> `currency_code`
   - `dim_date_date` -> `date_value`

2. **事实表字段码** - 使用 `fact_` 前缀或不使用前缀
   - `fact_loan_customer` -> `customer_id`
   - `fact_loan_currency` -> `currency`
   - `biz_date` -> `loan_date`

3. **重复映射** - 同一个列有多个字段码
   - `customer_id` -> `customer_id`
   - `dim_customer_id` -> `customer_id`

### SQL生成器问题

**当前逻辑：**
```java
// 加载事实表的字段映射
Map<String, String> fieldMappings = cacheService.getFieldMappings("fact_loan_detail");

// 尝试用事实表映射查找维度表列名（错误！）
String dimColumnName = fieldMappings.getOrDefault("dim_customer_id", "dim_customer_id");
```

**期望逻辑：**
```java
// 加载维度表的字段映射
Map<String, String> dimFieldMappings = cacheService.getFieldMappings("dim_customer");

// 使用维度表映射查找列名
String dimColumnName = dimFieldMappings.getOrDefault("customer_id", "customer_id");
```

---

## 💡 解决方案

### 方案A：统一字段码命名规范（推荐）⭐

**原则：**
- 维度表和事实表使用**相同的字段码**
- 字段码 = 数据库列名（驼峰命名）
- 去除所有前缀（dim_, fact_）

**执行步骤：**

#### Step 1: 统一维度表字段码

```sql
-- dim_customer
UPDATE dim_field_def SET field_code = 'customer_id'
WHERE table_code = 'dim_customer' AND column_name = 'customer_id';

UPDATE dim_field_def SET field_code = 'customer_name'
WHERE table_code = 'dim_customer' AND column_name = 'customer_name';

-- dim_currency
UPDATE dim_field_def SET field_code = 'currency_code'
WHERE table_code = 'dim_currency' AND column_name = 'currency_code';

UPDATE dim_field_def SET field_code = 'currency_name'
WHERE table_code = 'dim_currency' AND column_name = 'currency_name';

-- dim_date
UPDATE dim_field_def SET field_code = 'date_value'
WHERE table_code = 'dim_date' AND column_name = 'date_value';

UPDATE dim_field_def SET field_code = 'year'
WHERE table_code = 'dim_date' AND column_name = 'year';
```

#### Step 2: 统一事实表字段码

```sql
-- fact_loan_detail
UPDATE data_field_def SET field_code = 'customer_id'
WHERE table_code = 'fact_loan_detail' AND column_name = 'customer_id';

UPDATE data_field_def SET field_code = 'currency'
WHERE table_code = 'fact_loan_detail' AND column_name = 'currency';

UPDATE data_field_def SET field_code = 'loan_date'
WHERE table_code = 'fact_loan_detail' AND column_name = 'loan_date';

-- 删除重复的字段码
DELETE FROM data_field_def
WHERE table_code = 'fact_loan_detail'
AND field_code IN ('dim_customer_id', 'dim_currency_code', 'biz_date', 'fact_loan_customer', 'fact_loan_currency', 'fact_loan_date');
```

#### Step 3: 更新维度绑定配置

```sql
UPDATE metric_base_info
SET dimensions = JSON_ARRAY(
  JSON_OBJECT('priority', 1, 'dim_field_code', 'customer_id', 'dim_table_code', 'dim_customer', 'dimension_type', 'NORMAL'),
  JSON_OBJECT('priority', 2, 'dim_field_code', 'currency', 'dim_table_code', 'dim_currency', 'dimension_type', 'NORMAL'),
  JSON_OBJECT('priority', 3, 'dim_field_code', 'loan_date', 'dim_table_code', 'dim_date', 'dimension_type', 'TIME')
)
WHERE metric_code = 'M_LOAN_BALANCE';
```

#### Step 4: 修复SQL生成器

**MetricBaseInfoServiceImpl.java** - 第354行：

```java
// 加载维度表的字段映射
Map<String, String> dimFieldMappings = cacheService.getFieldMappings(dimTableCode);
String dimColumnName = dimFieldMappings != null ?
    dimFieldMappings.getOrDefault(dimFieldCode, dimFieldCode) : dimFieldCode;

// 生成CROSS JOIN
sql.append("  CROSS JOIN (\n");
sql.append("    SELECT DISTINCT ").append(dimColumnName).append(" as ").append(dimFieldCode).append("\n");
sql.append("    FROM ").append(dimTableCode).append("\n");
sql.append("  ) d").append(i + 1).append("\n");
```

#### Step 5: 清除缓存并测试

```bash
curl -X POST "http://localhost:21050/v1/cache/clear/all"
curl -X POST "http://localhost:21050/v1/metric/calc/calculate" \
  -d "metricCode=M_LOAN_BALANCE&etlDate=2024-01-15"
```

---

### 方案B：完善SQL生成器逻辑（备选）

**不改变字段码，在SQL生成器中添加转换逻辑**

#### 优点：
- 不需要修改数据库数据
- 向后兼容

#### 缺点：
- 增加代码复杂度
- 维护成本高
- 容易出错

---

## 📊 预期效果

### 修复后的SQL示例

```sql
-- 维度CROSS JOIN
SELECT DISTINCT
  d1.customer_id,
  d2.currency,
  d3.date_value
FROM (
  SELECT DISTINCT customer_id FROM dim_customer
) d1
CROSS JOIN (
  SELECT DISTINCT currency_code as currency FROM dim_currency
) d2
CROSS JOIN (
  SELECT DISTINCT date_value FROM dim_date
) d3
```

### LEFT JOIN条件

```sql
LEFT JOIN fact_loan_detail F
  ON d1.customer_id = F.customer_id
  AND d2.currency = F.currency
  AND d3.date_value = F.loan_date
```

---

## 🎯 执行建议

### 优先级P0（立即执行）

1. **执行字段码统一脚本**（方案A）
   - 预计时间：30分钟
   - 影响范围：字段定义表、指标配置表

2. **测试验证**
   - 测试无维度指标
   - 测试单维度指标
   - 测试多维度指标

### 优先级P1（本周完成）

1. **文档化字段码规范**
2. **添加字段码验证API**
3. **前端字段码选择器优化**

---

## 📝 修复检查清单

- [ ] 统一维度表字段码（dim_customer, dim_currency, dim_date）
- [ ] 统一事实表字段码（fact_loan_detail）
- [ ] 删除重复字段码
- [ ] 更新指标维度绑定配置
- [ ] 修复SQL生成器（加载维度表字段映射）
- [ ] 清除缓存
- [ ] 测试无维度指标
- [ ] 测试单维度指标
- [ ] 测试多维度指标
- [ ] 验证计算结果正确性

---

## 🚀 快速修复脚本

```bash
# 1. 执行字段码统一
mysql -u root -p900110 ads < scripts/fix-field-codes.sql

# 2. 清除缓存
curl -X POST "http://localhost:21050/v1/cache/clear/all"

# 3. 重启后端
kill -9 $(lsof -ti:21050)
mvn spring-boot:run &

# 4. 测试
curl -X POST "http://localhost:21050/v1/metric/calc/calculate" \
  -d "metricCode=M_LOAN_BALANCE&etlDate=2024-01-15"
```

---

## 📈 后续优化建议

1. **字段码生成器**
   - 自动生成字段码（基于列名）
   - 统一命名规范

2. **字段码验证器**
   - 检查重复字段码
   - 检查字段码与列名一致性

3. **字段码迁移工具**
   - 批量更新字段码
   - 自动更新关联配置

---

**创建时间：** 2026-03-07
**预计修复时间：** 1小时
**建议方案：** 方案A（统一字段码命名）
**优先级：** 🔴 P0（阻塞核心功能）
