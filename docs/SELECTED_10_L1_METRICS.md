# 精选10个L1复合指标方案

## 设计原则

1. **业务相关性** - 复合指标有明确的业务含义
2. **可计算性** - 基于L0指标的维度交集进行计算
3. **实用性** - 覆盖银行关键经营分析场景

## 10个L1复合指标

### 存款结构分析类（3个）

| 序号 | 指标编码 | 指标名称 | 组件指标 | 公式 | 公共维度 | 业务含义 |
|------|---------|---------|---------|------|---------|---------|
| 1 | **DEPOSIT_STRUCTURE** | 存款结构比率 | CURRENT_ACCOUNT_BAL, FIXED_DEPOSIT_BAL | (FIXED_DEPOSIT_BAL / CURRENT_ACCOUNT_BAL) * 100 | data_date | 定活比（定期/活期） |
| 2 | **TOTAL_DEPOSIT_BAL** | 存款总余额 | DAILY_DEPOSIT_BAL, CURRENT_ACCOUNT_BAL, FIXED_DEPOSIT_BAL | DAILY_DEPOSIT_BAL + CURRENT_ACCOUNT_BAL + FIXED_DEPOSIT_BAL | data_date | 存款总规模 |
| 3 | **DEPOSIT_GROWTH_RATE** | 存款增长率 | DAILY_DEPOSIT_BAL | (DAILY_DEPOSIT_BAL_D1 - DAILY_DEPOSIT_BAL_D0) / DAILY_DEPOSIT_BAL_D0 * 100 | data_date | 存款环比增长率 |

### 贷款结构分析类（3个）

| 序号 | 指标编码 | 指标名称 | 组件指标 | 公式 | 公共维度 | 业务含义 |
|------|---------|---------|---------|------|---------|---------|
| 4 | **LOAN_STRUCTURE** | 贷款结构比率 | CORP_LOAN_BAL, RETAIL_LOAN_BAL | (CORP_LOAN_BAL / RETAIL_LOAN_BAL) * 100 | data_date | 对公零售比 |
| 5 | **TOTAL_LOAN_BAL** | 贷款总余额 | TOTAL_LOAN_BAL, CORP_LOAN_BAL, RETAIL_LOAN_BAL | TOTAL_LOAN_BAL + CORP_LOAN_BAL + RETAIL_LOAN_BAL | data_date | 贷款总规模 |
| 6 | **LOAN_GROWTH_RATE** | 贷款增长率 | TOTAL_LOAN_BAL | (TOTAL_LOAN_BAL_D1 - TOTAL_LOAN_BAL_D0) / TOTAL_LOAN_BAL_D0 * 100 | data_date | 贷款环比增长率 |

### 盈利能力分析类（2个）

| 序号 | 指标编码 | 指标名称 | 组件指标 | 公式 | 公共维度 | 业务含义 |
|------|---------|---------|---------|------|---------|---------|
| 7 | **NET_INTEREST_MARGIN** | 净利息收入 | INTEREST_INCOME, INTEREST_EXPENSE | INTEREST_INCOME - INTEREST_EXPENSE | data_date | 净利息收入 |
| 8 | **INTEREST_MARGIN_RATIO** | 净利息率 | INTEREST_INCOME, TOTAL_LOAN_BAL | (INTEREST_INCOME / TOTAL_LOAN_BAL) * 100 | data_date | 净利息率（收入/贷款） |

### 业务规模指标（2个）

| 序号 | 指标编码 | 指标名称 | 组件指标 | 公式 | 公共维度 | 业务含义 |
|------|---------|---------|---------|------|---------|---------||
| 9 | **TOTAL_BUSINESS_BAL** | 总资产负债 | TOTAL_DEPOSIT_BAL, TOTAL_LOAN_BAL | TOTAL_DEPOSIT_BAL + TOTAL_LOAN_BAL | data_date | 总资产负债规模 |
| 10 | **BUSINESS_STRUCTURE** | 存贷比 | TOTAL_LOAN_BAL, TOTAL_DEPOSIT_BAL | (TOTAL_LOAN_BAL / TOTAL_DEPOSIT_BAL) * 100 | data_date | 存贷比 |

## 指标详细说明

### 1. DEPOSIT_STRUCTURE - 存款结构比率
```
公式: (FIXED_DEPOSIT_BAL / CURRENT_ACCOUNT_BAL) * 100
别名: 定期存款, 活期存款
公共维度: data_date
说明: 衡量存款结构，定期存款占比越高，资金成本越高
```

### 2. TOTAL_DEPOSIT_BAL - 存款总余额
```
公式: DAILY_DEPOSIT_BAL + CURRENT_ACCOUNT_BAL + FIXED_DEPOSIT_BAL
别名: 日均存款, 活期存款, 定期存款
公共维度: data_date
说明: 衡量存款总规模，包含日均和时点数据
```

### 3. DEPOSIT_GROWTH_RATE - 存款增长率
```
公式: (当月日均存款 - 上月日均存款) / 上月日均存款 * 100
别名: M1 (当月), M2 (上月, 时间偏移-1月)
公共维度: data_date
说明: 存款环比增长率，反映存款增长趋势
```

### 4. LOAN_STRUCTURE - 贷款结构比率
```
公式: (CORP_LOAN_BAL / RETAIL_LOAN_BAL) * 100
别名: 对公贷款, 零售贷款
公共维度: data_date
说明: 衡量贷款结构，对公占比越高，单笔金额越大
```

### 5. TOTAL_LOAN_BAL - 贷款总余额
```
公式: TOTAL_LOAN_BAL + CORP_LOAN_BAL + RETAIL_LOAN_BAL
别名: 贷款总额, 对公贷款, 零售贷款
公共维度: data_date
说明: 衡量贷款总规模
```

### 6. LOAN_GROWTH_RATE - 贷款增长率
```
公式: (当月贷款总额 - 上月贷款总额) / 上月贷款总额 * 100
别名: M1 (当月), M2 (上月, 时间偏移-1月)
公共维度: data_date
说明: 贷款环比增长率
```

### 7. NET_INTEREST_MARGIN - 净利息收入
```
公式: 利息收入 - 利息支出
别名: 利息收入, 利息支出
公共维度: data_date
说明: 净利息收入，反映银行核心盈利能力
```

### 8. INTEREST_MARGIN_RATIO - 净利息率
```
公式: (利息收入 / 贷款总额) * 100
别名: 利息收入, 贷款总额
公共维度: data_date
说明: 净利息率，反映贷款的盈利效率
```

### 9. TOTAL_BUSINESS_BAL - 总资产负债
```
公式: 存款总余额 + 贷款总余额
别名: 存款总额, 贷款总额
公共维度: data_date
说明: 银行总资产负债规模
```

### 10. BUSINESS_STRUCTURE - 存贷比
```
公式: (贷款总余额 / 存款总余额) * 100
别名: 贷款总额, 存款总额
公共维度: data_date
说明: 存贷比，衡量资金运用情况
```

## 组件指标依赖关系

```
L1复合指标 → L0基础指标 → 维度配置
--------------------------------------------------------------
DEPOSIT_STRUCTURE → CURRENT_ACCOUNT_BAL → data_date, customer_id
                  → FIXED_DEPOSIT_BAL → data_date, product_id
                  公共维度: data_date

TOTAL_DEPOSIT_BAL → DAILY_DEPOSIT_BAL → data_date
                  → CURRENT_ACCOUNT_BAL → data_date, customer_id
                  → FIXED_DEPOSIT_BAL → data_date, product_id
                  公共维度: data_date

LOAN_STRUCTURE → CORP_LOAN_BAL → data_date, customer_id
                → RETAIL_LOAN_BAL → data_date, product_id
                公共维度: data_date

NET_INTEREST_MARGIN → INTEREST_INCOME → data_date
                   → INTEREST_EXPENSE → data_date
                   公共维度: data_date
```

## 维度交集说明

| L1指标 | 组件维度 | 交集维度 | 说明 |
|--------|---------|---------|------|
| DEPOSIT_STRUCTURE | data_date,customer_id × data_date,product_id | data_date | 取较小维度交集 |
| TOTAL_DEPOSIT_BAL | data_date × data_date,customer_id × data_date,product_id | data_date | 取最小维度 |
| LOAN_STRUCTURE | data_date,customer_id × data_date,product_id | data_date | 取较小维度交集 |
| NET_INTEREST_MARGIN | data_date × data_date | data_date | 完全相同 |

## 业务场景覆盖

1. **资产负债管理** - TOTAL_DEPOSIT_BAL, TOTAL_LOAN_BAL, TOTAL_BUSINESS_BAL
2. **结构分析** - DEPOSIT_STRUCTURE, LOAN_STRUCTURE, BUSINESS_STRUCTURE
3. **增长趋势** - DEPOSIT_GROWTH_RATE, LOAN_GROWTH_RATE
4. **盈利分析** - NET_INTEREST_MARGIN, INTEREST_MARGIN_RATIO
