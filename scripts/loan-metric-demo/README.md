# 贷款指标定义完整流程演示

## 📋 概述

本演示展示了PRS指标定义系统的完整7步工作流，从数据准备到复合指标计算：

1. **数据源接入** → 配置数据库连接
2. **维度定义** → 定义客户、币种、日期维度
3. **事实表接入** → 接入贷款明细表并配置字段映射
4. **基础指标定义(L0)** → 创建贷款余额指标
5. **复合指标定义(L1)** → 基于L0创建环比增长率指标
6. **脚本管理** → 自动生成SQL脚本
7. **指标超市** → 执行脚本并验证结果

## 🎯 业务场景

计算贷款余额的**环比增长率**，按客户和币种维度分组：

```
环比增长率 = 当期贷款余额 / 上期贷款余额
```

### 测试数据

- **时间范围**: 2024年1月 + 2024年2月（用于环比计算）
- **客户**: 4个（2个个人 + 2个企业）
- **币种**: CNY、USD
- **记录数**: 10条（1月5条 + 2月5条）

## 🚀 快速开始

### 方式一：一键执行（推荐）

```bash
cd scripts/loan-metric-demo
./run-all.sh
```

### 方式二：分步执行

```bash
# Step 1: 创建维度表和事实表
mysql -u root -p900110 ads < step1-create-tables.sql

# Step 2: 配置元数据
mysql -u root -p900110 ads < step2-insert-metadata.sql

# Step 3: 创建L0基础指标
mysql -u root -p900110 ads < step3-create-base-metric.sql

# Step 4: 执行L0指标计算
mysql -u root -p900110 ads < step4-execute-base-metric.sql

# Step 5: 创建L1复合指标
mysql -u root -p900110 ads < step5-create-compound-metric.sql

# Step 6: 执行L1指标计算
mysql -u root -p900110 ads < step6-execute-compound-metric.sql
```

## 📊 预期结果

### L0 基础指标 - 贷款余额

2024年1月数据（5条记录）：

| 客户ID | 币种 | 贷款余额（元） |
|--------|------|----------------|
| 1001   | CNY  | 199,800        |
| 1002   | CNY  | 149,500        |
| 1003   | CNY  | 4,950,000      |
| 1003   | USD  | 995,000        |
| 1004   | CNY  | 7,950,000      |

2024年2月数据（5条记录）：

| 客户ID | 币种 | 贷款余额（元） |
|--------|------|----------------|
| 1001   | CNY  | 199,600        |
| 1002   | CNY  | 149,000        |
| 1003   | CNY  | 5,445,000      |
| 1003   | USD  | 1,094,500      |
| 1004   | CNY  | 8,450,000      |

### L1 复合指标 - 环比增长率

2024年2月环比增长率（5条记录）：

| 客户ID | 币种 | 环比增长率 |
|--------|------|-----------|
| 1001   | CNY  | 99.90%    |
| 1002   | CNY  | 99.67%    |
| 1003   | CNY  | 110.00%   |
| 1003   | USD  | 110.00%   |
| 1004   | CNY  | 106.29%   |

## ✅ 验证查询

### 查看L0基础指标数据

```sql
SELECT
    metric_code,
    data_date,
    JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
    JSON_EXTRACT(dimension_values, '$.currency') as currency,
    metric_value
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE'
ORDER BY data_date, customer_id, currency;
```

### 查看L1复合指标数据

```sql
SELECT
    metric_code,
    data_date,
    JSON_EXTRACT(dimension_values, '$.customer_id') as customer_id,
    JSON_EXTRACT(dimension_values, '$.currency') as currency,
    ROUND(metric_value * 100, 2) as growth_rate_percent
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE_GROWTH'
ORDER BY customer_id, currency;
```

### 统计数据量

```sql
SELECT
    metric_level as layer,
    metric_code,
    data_date,
    COUNT(*) as record_count
FROM metric_calc_result
WHERE metric_code IN ('M_LOAN_BALANCE', 'M_LOAN_BALANCE_GROWTH')
  AND is_deleted = 0
GROUP BY metric_level, metric_code, data_date
ORDER BY layer, data_date, metric_code;
```

**预期输出**:
```
L0 | M_LOAN_BALANCE        | 2024-01-15 | 5
L0 | M_LOAN_BALANCE        | 2024-02-15 | 5
L1 | M_LOAN_BALANCE_GROWTH | 2024-02-15 | 5
```

## 🔧 关键技术点

### 1. 字段映射（field_code → column_name）

系统使用 `field_code` 作为内部标识，通过缓存映射到实际数据库列名：

```
fact_loan_balance → balance
fact_loan_customer → customer_id
fact_loan_currency → currency
```

### 2. 维度关联配置

在 `dimension_relation` 表中配置JOIN关系：

```json
{
  "fact_field": "customer_id",
  "dim_field": "customer_id"
}
```

### 3. 复合指标时间偏移

组件配置中的 `time_shift_type` 控制时间偏移：

- `CURRENT_MONTH` - 当期（2024-02-15）
- `PREVIOUS_MONTH` - 上期（2024-01-15）
- `SAME_MONTH_LAST_YEAR` - 同比（2023-02-15）

### 4. 维度Spine（确保数据完整性）

复合指标计算时，使用维度Spine确保所有维度组合都有结果：

```sql
SELECT DISTINCT customer_id, currency
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE'
```

## 📁 文件说明

| 文件 | 说明 |
|------|------|
| `step1-create-tables.sql` | 创建维度表和事实表，插入测试数据 |
| `step2-insert-metadata.sql` | 配置数据源、维度表、事实表元数据 |
| `step3-create-base-metric.sql` | 创建L0基础指标（贷款余额） |
| `step4-execute-base-metric.sql` | 执行L0指标计算（1月+2月） |
| `step5-create-compound-metric.sql` | 创建L1复合指标（环比增长率） |
| `step6-execute-compound-metric.sql` | 执行L1指标计算 |
| `run-all.sh` | 一键执行所有步骤 |

## 🐛 常见问题

### Q1: SQL生成返回空

**原因**: 字段映射缓存未加载

**解决**: 重启后端服务

```bash
# 重启后端
cd backend/gdgp-metric/gdgp-metric-provider
mvn spring-boot:run
```

### Q2: 维度关联查询失败

**原因**: `dimension_relation` 表JSON格式错误

**解决**: 确保使用双引号

```sql
-- ❌ 错误
INSERT INTO dimension_relation VALUES (..., '{"fact_field":''customer_id''}');

-- ✅ 正确
INSERT INTO dimension_relation VALUES (..., '{"fact_field":"customer_id"}');
```

### Q3: 复合指标结果为NULL

**原因**: 上期数据不存在或维度值不匹配

**解决**: 确保 `dimension_values` JSON完全一致

```sql
-- 检查维度值
SELECT DISTINCT dimension_values
FROM metric_calc_result
WHERE metric_code = 'M_LOAN_BALANCE';
```

### Q4: 指标结果重复

**原因**: GROUP BY字段不完整

**解决**: 确保SELECT中所有非聚合字段都在GROUP BY中

```sql
-- ✅ 正确的GROUP BY
SELECT customer_id, currency, SUM(balance)
FROM fact_loan_detail
GROUP BY customer_id, currency
```

## 📚 扩展阅读

- [指标定义系统设计文档](../../docs/metric-definition-design.md)
- [系统架构说明](../../CLAUDE.md)
- [快速启动指南](../../QUICK_START.md)

## 🎉 下一步

完成演示后，您可以：

1. 通过后端API生成SQL：`GET /v1/metric/base/generate-sql/M_LOAN_BALANCE`
2. 在前端查看指标：访问 `http://localhost:5173/metric/market`
3. 创建更多复合指标：如同比增长率、累计值等
4. 配置预警规则：基于指标结果设置告警

## 📧 技术支持

如遇到问题，请检查：

1. MySQL和Redis服务是否正常
2. 后端服务是否启动（端口21050）
3. 数据库连接配置是否正确
4. 字段映射缓存是否加载（重启后端）

---

**版本**: v1.0.0
**更新日期**: 2024-02-19
