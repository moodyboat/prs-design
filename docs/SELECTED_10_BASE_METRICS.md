# 精选10个基础指标方案

## 设计原则

1. **金融业务代表性** - 覆盖银行核心业务领域
2. **维度多样性** - 确保维度配置有差异
3. **业务相关性** - 指标之间可以组合形成有意义的复合指标

## 精选的10个L0基础指标

### 存款类指标（3个）

| 序号 | 指标编码 | 指标名称 | 事实表 | 聚合函数 | 维度配置 | 业务含义 |
|------|---------|---------|--------|---------|---------|---------|
| 1 | **DAILY_DEPOSIT_BAL** | 日均存款余额 | fact_daily_balance | AVG | data_date | 存款核心指标 |
| 2 | **CURRENT_ACCOUNT_BAL** | 活期存款余额 | fact_daily_balance | SUM | data_date, customer_id | 存款余额（按客户） |
| 3 | **FIXED_DEPOSIT_BAL** | 定期存款余额 | fact_daily_balance | SUM | data_date, product_id | 存款余额（按产品） |

### 贷款类指标（3个）

| 序号 | 指标编码 | 指标名称 | 事实表 | 聚合函数 | 维度配置 | 业务含义 |
|------|---------|---------|--------|---------|---------|---------|
| 4 | **TOTAL_LOAN_BAL** | 贷款总额 | fact_loan_balance | SUM | data_date | 贷款核心指标 |
| 5 | **CORP_LOAN_BAL** | 对公贷款余额 | fact_loan_balance | SUM | data_date, customer_id | 对公贷款（按客户） |
| 6 | **RETAIL_LOAN_BAL** | 零售贷款余额 | fact_loan_balance | SUM | data_date, product_id | 零售贷款（按产品） |

### 收入类指标（2个）

| 序号 | 指标编码 | 指标名称 | 事实表 | 聚合函数 | 维度配置 | 业务含义 |
|------|---------|---------|--------|---------|---------|---------|
| 7 | **INTEREST_INCOME** | 利息收入 | fact_interest_income | SUM | data_date | 利息收入（全行） |
| 8 | **FEE_INCOME** | 手续费收入 | fact_fee_income | SUM | data_date, org_id | 手续费收入（按机构） |

### 支出类指标（1个）

| 序号 | 指标编码 | 指标名称 | 事实表 | 聚合函数 | 维度配置 | 业务含义 |
|------|---------|---------|--------|---------|---------|---------|
| 9 | **INTEREST_EXPENSE** | 利息支出 | fact_interest_expense | SUM | data_date | 利息支出 |

### 风险类指标（1个）

| 序号 | 指标编码 | 指标名称 | 事实表 | 聚合函数 | 维度配置 | 业务含义 |
|------|---------|---------|--------|---------|---------|---------|
| 10 | **NPL_BALANCE** | 不良贷款余额 | fact_npl_balance | SUM | data_date, customer_id | 不良贷款（按客户） |

## 维度配置差异说明

| 指标 | 维度1 | 维度2 | 维度3 | 差异特点 |
|------|------|------|------|---------|
| DAILY_DEPOSIT_BAL | data_date | - | - | 仅时间维度 |
| CURRENT_ACCOUNT_BAL | data_date | customer_id | - | 时间+客户维度 |
| FIXED_DEPOSIT_BAL | data_date | product_id | - | 时间+产品维度 |
| TOTAL_LOAN_BAL | data_date | - | - | 仅时间维度 |
| CORP_LOAN_BAL | data_date | customer_id | - | 时间+客户维度 |
| RETAIL_LOAN_BAL | data_date | product_id | - | 时间+产品维度 |
| INTEREST_INCOME | data_date | - | - | 仅时间维度 |
| FEE_INCOME | data_date | org_id | - | 时间+机构维度 |
| INTEREST_EXPENSE | data_date | - | - | 仅时间维度 |
| NPL_BALANCE | data_date | customer_id | - | 时间+客户维度 |

## 维度覆盖矩阵

| 指标 | data_date | customer_id | product_id | org_id |
|------|-----------|-------------|------------|--------|
| DAILY_DEPOSIT_BAL | ✓ | - | - | - |
| CURRENT_ACCOUNT_BAL | ✓ | ✓ | - | - |
| FIXED_DEPOSIT_BAL | ✓ | - | ✓ | - |
| TOTAL_LOAN_BAL | ✓ | - | - | - |
| CORP_LOAN_BAL | ✓ | ✓ | - | - |
| RETAIL_LOAN_BAL | ✓ | - | ✓ | - |
| INTEREST_INCOME | ✓ | - | - | - |
| FEE_INCOME | ✓ | - | - | ✓ |
| INTEREST_EXPENSE | ✓ | - | - | - |
| NPL_BALANCE | ✓ | ✓ | - | - |

维度统计：
- 仅时间维度: 6个指标
- 时间+客户维度: 3个指标
- 时间+产品维度: 2个指标
- 时间+机构维度: 1个指标
