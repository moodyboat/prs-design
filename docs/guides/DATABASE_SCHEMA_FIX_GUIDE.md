# 🔧 数据库Schema修复指南

## 问题诊断

### 发现
通过检查测试数据文件 `/sql/test-data/banking-test-data.sql`，发现：

```sql
CREATE TABLE IF NOT EXISTS fact_daily_balance (
    balance_date DATE COMMENT '余额日期',  ✅ 存在
    customer_id BIGINT,
    ...
    avg_balance DECIMAL(18,2)
)
```

**结论：** 表定义是**正确的**，包含`balance_date`列！

### 问题原因

当前数据库中的`fact_daily_balance`表结构可能：
1. 使用的是旧的schema（只有data_date）
2. 与测试数据文件中的定义不一致
3. metadata定义与物理表结构不同步

---

## 修复步骤

### Step 1: 连接数据库
```bash
mysql -u root -p900110 ads
```

### Step 2: 检查当前表结构
```sql
USE ads;
DESC fact_daily_balance;
```

**预期看到的列：**
- balance_date
- customer_id
- avg_balance
- 等等...

**如果只有data_date没有balance_date，说明需要修复。**

### Step 3: 执行修复脚本
```bash
mysql -u root -p900110 ads < fix-fact-daily-balance-schema.sql
```

或者直接在MySQL中执行：
```sql
ALTER TABLE fact_daily_balance ADD COLUMN balance_date DATE COMMENT '余额日期' AFTER id;
ALTER TABLE fact_daily_balance ADD INDEX idx_balance_date (balance_date);
```

### Step 4: 验证修复
```sql
DESC fact_daily_balance;
SHOW COLUMNS FROM fact_daily_balance LIKE '%date%';
```

**预期结果：**
```
Field          Type        Null    Key    Default Extra
balance_date    date        YES            NULL
```

### Step 5: 测试指标计算
```bash
curl -X POST "http://localhost:21050/v1/metric/calc/calculate" \
  -d "metricCode=test_daily_balance&etl_date=2024-01-15" \
  -H "Content-Type: application/x-www-form-urlencoded"
```

**预期结果：** 成功执行（不再报"Unknown column"错误）

---

## 快速修复命令

### 选项A: 添加列并更新数据
```sql
USE ads;

-- 添加列
ALTER TABLE fact_daily_balance ADD COLUMN balance_date DATE COMMENT '余额日期';

-- 添加索引
ALTER TABLE fact_daily_balance ADD INDEX idx_balance_date (balance_date);

-- 复制data_date到balance_date（如果需要）
UPDATE fact_daily_balance SET balance_date = data_date WHERE balance_date IS NULL;

-- 验证
DESC fact_daily_balance;
```

### 选项B: 重建表（如果数据不重要）
```sql
-- 注意：这会删除现有数据
DROP TABLE IF EXISTS fact_daily_balance;

-- 重新创建（使用测试数据文件中的定义）
CREATE TABLE fact_daily_balance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    balance_date DATE COMMENT '余额日期',
    customer_id BIGINT COMMENT '客户ID',
    org_id INT COMMENT '机构ID',
    product_id INT COMMENT '产品ID',
    account_type VARCHAR(20) COMMENT '账户类型',
    balance DECIMAL(18,2) COMMENT '余额',
    avg_balance DECIMAL(18,2) COMMENT '日均余额',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_date (balance_date),
    INDEX idx_customer (customer_id),
    INDEX idx_org (org_id),
    INDEX idx_product (product_id)
) COMMENT='日余额事实表';
```

---

## 验证清单

修复后，验证以下功能：

- [ ] `DESC fact_daily_balance`显示balance_date列
- [ ] SQL生成器使用balance_date列
- [ ] 指标计算API执行成功
- [ ] 查询结果包含balance_date数据

---

## 预防措施

### 1. Schema版本控制
```sql
CREATE TABLE schema_version (
    component_name VARCHAR(100),
    version VARCHAR(20),
    updated_time DATETIME,
    PRIMARY KEY (component_name, version)
);

INSERT INTO schema_version VALUES ('fact_daily_balance', 'v1.0', NOW());
```

### 2. Schema验证脚本
定期运行check脚本验证metadata与物理表一致性。

### 3. 自动化迁移
实现Flyway或Liquibase等数据库迁移工具。

---

**创建时间：** 2026-03-07
**创建目的：** 修复fact_daily_balance表结构问题
**影响范围：** 指标计算功能
**优先级：** 🔴 P0（最高）
