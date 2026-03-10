# Seed 文件说明

本目录包含数据库初始化数据和测试数据（DML）。

## 📁 文件组织

```
seed/
├── README.md                 # 本说明文件
├── 00-master-data.sql        # 主数据（配置表初始化）
├── 01-dimension-data.sql     # 维度表数据
├── 02-fact-data.sql          # 事实表示例数据
└── test/                     # 测试数据
    ├── sample-metrics.sql    # 示例指标定义
    └── test-results.sql      # 测试用计算结果
```

## 🌱 数据类型说明

### 1. 主数据 (Master Data)

**文件**: `00-master-data.sql`

系统运行必需的配置数据，包括：

- **数据类型配置** (`data_type_config`)
  - VARCHAR, INT, DECIMAL, DATE, DATETIME, TEXT, BIGINT

- **聚合函数配置** (`aggregation_function_config`)
  - SUM, COUNT, AVG, MIN, MAX

- **字段用途配置** (`field_usage_config`)
  - 维度, 属性

**示例**:
```sql
-- 数据类型配置
INSERT INTO data_type_config (data_type, display_name, db_mapping) VALUES
('VARCHAR', '字符串', 'VARCHAR(255)'),
('INT', '整数', 'INT(11)'),
('DECIMAL', '小数', 'DECIMAL(20,4)')
ON DUPLICATE KEY UPDATE display_name=VALUES(display_name);
```

### 2. 维度数据 (Dimension Data)

**文件**: `01-dimension-data.sql`

维度表的初始化数据，如：

- **日期维度** (`dim_date`)
  - 日期范围：2020-01-01 至 2030-12-31
  - 包含年、月、日、季度、星期等属性

- **客户维度** (`dim_customer`)
  - 客户编号、客户名称、客户类型等

- **产品维度** (`dim_product`)
  - 产品编号、产品名称、产品类别等

**示例**:
```sql
-- 日期维度（生成10年数据）
INSERT INTO dim_date (data_date, year_no, month_no, day_no, quarter_no, week_no)
SELECT
    DATE_ADD('2020-01-01', INTERVAL t.n DAY) AS data_date,
    YEAR(DATE_ADD('2020-01-01', INTERVAL t.n DAY)) AS year_no,
    MONTH(DATE_ADD('2020-01-01', INTERVAL t.n DAY)) AS month_no,
    DAY(DATE_ADD('2020-01-01', INTERVAL t.n DAY)) AS day_no,
    QUARTER(DATE_ADD('2020-01-01', INTERVAL t.n DAY)) AS quarter_no,
    WEEK(DATE_ADD('2020-01-01', INTERVAL t.n DAY)) AS week_no
FROM (
    SELECT a.n + b.n * 10 AS n
    FROM
        (SELECT 0 AS n UNION SELECT 1 UNION ... UNION SELECT 9) a,
        (SELECT 0 AS n UNION SELECT 1 UNION ... UNION SELECT 364) b
    WHERE a.n + b.n * 10 < 3653  -- 10年
) t;
```

### 3. 事实数据 (Fact Data)

**文件**: `02-fact-data.sql`

事实表的示例数据，用于测试指标计算。

- **事实余额表** (`fact_daily_balance`)
- **交易流水表** (`fact_transaction`)
- **客户行为表** (`fact_customer_behavior`)

**示例**:
```sql
-- 事实余额表（模拟100个客户，365天的数据）
INSERT INTO fact_daily_balance (customer_no, balance_date, loan_balance, deposit_balance)
SELECT
    CONCAT('C', LPAD(t.n, 4, '0')) AS customer_no,
    DATE_ADD('2026-01-01', INTERVAL d.n DAY) AS balance_date,
    ROUND(RAND() * 1000000, 2) AS loan_balance,
    ROUND(RAND() * 500000, 2) AS deposit_balance
FROM
    (SELECT 1 AS n UNION SELECT 2 UNION ... UNION SELECT 100) t,
    (SELECT 0 AS n UNION SELECT 1 UNION ... UNION SELECT 364) d;
```

### 4. 测试数据 (Test Data)

**目录**: `test/`

用于功能测试和演示的示例数据。

- **示例指标定义** (`sample-metrics.sql`)
  - L0基础指标：贷款总余额、存款总余额
  - L1复合指标：存贷比、净利息收入

- **测试计算结果** (`test-results.sql`)
  - 预期的计算结果（用于断言验证）

## 🚀 使用方式

### 完整初始化流程

```bash
# 1. 创建数据库（如果还没有）
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS ads CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"

# 2. 执行建表脚本
mysql -u root -p ads < ../schema/init-database.sql

# 3. 导入主数据
mysql -u root -p ads < seed/00-master-data.sql

# 4. 导入维度数据
mysql -u root -p ads < seed/01-dimension-data.sql

# 5. 导入事实数据（可选，仅测试环境）
mysql -u root -p ads < seed/02-fact-data.sql

# 6. 导入测试数据（可选）
mysql -u root -p ads < seed/test/sample-metrics.sql
```

### 分步导入

```bash
# 只导入主数据
mysql -u root -p ads < seed/00-master-data.sql

# 只导入日期维度
mysql -u root -p ads < seed/01-dimension-data.sql
```

### 清空并重新导入

```bash
# ⚠️ 警告：会删除所有数据
mysql -u root -p ads -e "
SET FOREIGN_KEY_CHECKS=0;
TRUNCATE TABLE metric_calc_result;
TRUNCATE TABLE data_type_config;
TRUNCATE TABLE aggregation_function_config;
-- ... 其他表 ...
SET FOREIGN_KEY_CHECKS=1;
"

# 重新导入
mysql -u root -p ads < seed/00-master-data.sql
```

## 🛡️ 数据完整性

### 使用 INSERT IGNORE

```sql
-- 如果数据已存在，跳过插入（不报错）
INSERT IGNORE INTO data_type_config (data_type, display_name)
VALUES ('VARCHAR', '字符串');
```

### 使用 ON DUPLICATE KEY UPDATE

```sql
-- 如果主键冲突，更新现有记录
INSERT INTO data_type_config (id, data_type, display_name)
VALUES (1, 'VARCHAR', '字符串')
ON DUPLICATE KEY UPDATE
    display_name = VALUES(display_name);
```

### 事务控制

```sql
-- 使用事务确保数据一致性
START TRANSACTION;

INSERT INTO dim_date (...) VALUES (...);
INSERT INTO dim_customer (...) VALUES (...);

-- 如果任一语句失败，全部回滚
COMMIT;
-- 或 ROLLBACK;
```

## 📊 数据量建议

### 开发环境

- 日期维度：1年数据（365条）
- 客户维度：100条
- 产品维度：20条
- 事实表：10,000 - 100,000条

### 测试环境

- 日期维度：3年数据（1,095条）
- 客户维度：1,000条
- 产品维度：100条
- 事实表：1,000,000条+

### 生产环境

- 日期维度：10年+数据（3,650+条）
- 客户维度：实际业务量（百万级+）
- 产品维度：实际业务量
- 事实表：实际业务量（千万级+）

## 🔧 数据生成工具

### 使用存储过程生成测试数据

```sql
-- 生成日期维度
DELIMITER $$
CREATE PROCEDURE generate_date_dimension(IN start_date DATE, IN end_date DATE)
BEGIN
    DECLARE cur_date DATE;
    SET cur_date = start_date;

    WHILE cur_date <= end_date DO
        INSERT INTO dim_date (data_date, year_no, month_no, day_no)
        VALUES (cur_date, YEAR(cur_date), MONTH(cur_date), DAY(cur_date));

        SET cur_date = DATE_ADD(cur_date, INTERVAL 1 DAY);
    END WHILE;
END$$
DELIMITER ;

-- 调用存储过程
CALL generate_date_dimension('2026-01-01', '2030-12-31');
```

### 使用脚本生成数据

```python
# Python脚本生成测试数据
import mysql.connector
import random
from datetime import datetime, timedelta

conn = mysql.connector.connect(
    host='localhost',
    user='root',
    password='your_password',
    database='ads'
)

cursor = conn.cursor()

# 生成客户维度数据
for i in range(1, 101):
    customer_no = f'C{i:04d}'
    customer_name = f'客户{i}'
    customer_type = random.choice(['个人', '企业'])
    cursor.execute(
        "INSERT INTO dim_customer (customer_no, customer_name, customer_type) VALUES (%s, %s, %s)",
        (customer_no, customer_name, customer_type)
    )

conn.commit()
conn.close()
```

## 📋 数据验证

### 验证数据导入

```sql
-- 检查各表数据量
SELECT
    'data_type_config' AS table_name, COUNT(*) AS row_count FROM data_type_config
UNION ALL
SELECT 'dim_date', COUNT(*) FROM dim_date
UNION ALL
SELECT 'dim_customer', COUNT(*) FROM dim_customer
UNION ALL
SELECT 'metric_base_info', COUNT(*) FROM metric_base_info;

-- 验证数据完整性
SELECT
    d.data_date,
    COUNT(DISTINCT c.customer_no) AS customer_count
FROM dim_date d
CROSS JOIN dim_customer c
LEFT JOIN fact_daily_balance f ON d.data_date = f.balance_date
GROUP BY d.data_date
HAVING customer_count > 0;
```

## 🔗 相关文档

- [数据库设计概述](../docs/README.md)
- [数据字典](../docs/data-dictionary.md)
- [Schema文件说明](../schema/README.md)

---

**最后更新**: 2026-03-10
**维护人**: 开发团队
