# PRS指标定义系统 - 全流程测试用例

**测试日期**: 2026-03-06
**测试范围**: 维度表接入 → 事实表接入 → 指标定义 → 脚本生成 → 跑批验证 → 指标查询

---

## 测试环境准备

### 前置条件
- 前端服务: http://localhost:5173
- 后端服务: http://localhost:21050
- 数据库: MySQL (localhost:3306/ads)
- Redis: localhost:6379

### 测试数据清理
```sql
-- 清理测试数据（可选）
DELETE FROM dimension_table_def WHERE table_code LIKE 'TEST_%';
DELETE FROM data_field_def WHERE table_code LIKE 'TEST_%';
DELETE FROM fact_table_def WHERE table_code LIKE 'TEST_%';
DELETE FROM metric_base_info WHERE metric_code LIKE 'TEST_%';
DELETE FROM metric_calc_result WHERE metric_code LIKE 'TEST_%';
DELETE FROM metric_base_info WHERE metric_code LIKE 'test_%';
```

---

## 测试用例

## 模块1: 维度表接入（Step 2）

### TC-DIM-001: 创建维度表

| 项目 | 内容 |
|------|------|
| **用例名称** | 创建测试维度表-机构 |
| **前置条件** | 数据源已配置 |
| **测试步骤** | 1. 导航到"维度管理" → "维度表管理"<br>2. 点击"新增维度表"<br>3. 填写表单：<br>   - 表编码: TEST_ORG<br>   - 表名称: dim_org<br>   - 数据库: ads<br>   - 描述: 测试机构维度表<br>4. 点击"确定"<br>5. 验证：列表中显示TEST_ORG |
| **预期结果** | 维度表创建成功，可在列表中查看 |
| **验证点** | 数据库表dim_table_def中有记录 |

### TC-DIM-002: 创建维度字段

| 项目 | 内容 |
|------|------|
| **用例名称** | 创建维度字段-机构编码 |
| **测试步骤** | 1. 在TEST_ORG表中点击"维度字段"<br>2. 点击"新增维度字段"<br>3. 填写表单：<br>   - 字段编码: org_id<br>   - 字段名称: organization_id<br>   - 数据类型: VARCHAR<br>   - 长度: 50<br>   - 描述: 机构ID<br>4. 点击"确定" |
| **预期结果** | 维度字段创建成功 |
| **验证点** | data_field_def表中有对应记录 |

---

## 模块2: 事实表接入（Step 3）

### TC-FACT-001: 创建事实表

| 项目 | 内容 |
|------|------|
| **用例名称** | 创建测试事实表-日余额 |
| **测试步骤** | 1. 导航到"事实表管理"<br>2. 点击"新增事实表"<br>3. 填写表单：<br>   - 表编码: TEST_BALANCE<br>   - 表名称: fact_daily_balance<br>   - 数据源: 自动化测试数据源<br>   - 描述: 测试日余额表<br>4. 点击"确定" |
| **预期结果** | 事实表创建成功 |

### TC-FACT-002: 事实表字段配置

| 项目 | 内容 |
|------|------|
| **用例名称** | 添加事实表字段并配置维度关联 |
| **测试步骤** | 1. 在TEST_BALANCE表中点击"事实表字段"<br>2. 添加字段：<br>   - data_date (DATE, 数据日期)<br>   - org_id (VARCHAR, 机构ID)<br>   - balance (DECIMAL, 余额)<br>3. 配置维度关联：<br>   - data_date → dim_date.data_date<br>   - org_id → TEST_ORG.org_id |
| **预期结果** | 字段添加成功，维度关联配置成功 |
| **验证点** | data_field_def表有记录，field_mapping缓存有映射 |

### TC-FACT-003: 插入测试数据

| 项目 | 内容 |
|------|------|
| **用例名称** | 插入事实表测试数据 |
| **测试步骤** | 执行SQL插入2个月数据<br>```sql<br>INSERT INTO fact_daily_balance VALUES<br>('2026-02-06', 'ORG001', 100000.00),<br>('2026-03-06', 'ORG001', 120000.00);<br>``` |
| **预期结果** | 数据插入成功 |
| **验证点** | SELECT COUNT(*) FROM fact_daily_balance > 0 |

---

## 模块3: 基础指标定义（Step 4）

### TC-BASE-001: 创建基础指标

| 项目 | 内容 |
|------|------|
| **用例名称** | 创建日均余额基础指标 |
| **测试步骤** | 1. 导航到"指标定义"<br>2. 点击"新增基础指标"<br>3. 填写表单：<br>   - 指标编码: TEST_DAILY_BALANCE<br>   - 指标名称: 日均余额<br>   - 指标层级: 0<br>   - 事实表: TEST_BALANCE<br>   - 度量字段: balance<br>   - 聚合函数: AVG<br>   - 单位: 元<br>4. 点击"确定" |
| **预期结果** | 基础指标创建成功 |
| **验证点** | metric_base_info表中有记录 |

### TC-BASE-002: 自动生成基础指标SQL

| 项目 | 内容 |
|------|------|
| **用例名称** | 生成基础指标SQL脚本 |
| **测试步骤** | 1. 在指标列表找到TEST_DAILY_BALANCE<br>2. 点击"SQL预览"<br>3. 验证SQL内容 |
| **预期结果** | SQL预览对话框显示：<br>```sql<br>DELETE FROM metric_calc_result WHERE metric_code='TEST_DAILY_BALANCE'...;<br>INSERT INTO metric_calc_result<br>SELECT AVG(balance) FROM fact_daily_balance<br>WHERE data_date='${etl_date}'<br>GROUP BY data_date;<br>``` |
| **验证点** | SQL包含DELETE和INSERT，使用AVG聚合 |

### TC-BASE-003: 执行基础指标跑批

| 项目 | 内容 |
|------|------|
| **用例名称** | 基础指标计算并验证结果 |
| **测试步骤** | 1. 导航到"脚本管理" → "脚本列表"<br>2. 找到TEST_DAILY_BALANCE的脚本<br>3. 点击"执行"<br>4. 输入etl_date参数: 2026-03-06<br>5. 点击确定执行<br>6. 验证执行结果 |
| **预期结果** | 脚本执行成功，结果写入metric_calc_result |
| **验证点** | ```sql<br>SELECT metric_value FROM metric_calc_result<br>WHERE metric_code='TEST_DAILY_BALANCE'<br>AND data_date='2026-03-06';<br>-- 预期: 120000.00<br>``` |

---

## 模块4: 复合指标定义（L1）

### TC-CMP-001: 创建L1复合指标

| 项目 | 内容 |
|------|------|
| **用例名称** | 创建余额增长率复合指标 |
| **测试步骤** | 1. 导航到"指标定义"<br>2. 点击"新增复合指标"<br>3. 填写表单：<br>   - 指标编码: TEST_BALANCE_GROWTH<br>   - 指标名称: 余额增长率<br>   - 指标层级: 1<br>   - 公式: ((M1 - M2) / M2) * 100<br>   - 单位: %<br>4. 配置组件：<br>   - M1: TEST_DAILY_BALANCE (当月)<br>   - M2: TEST_DAILY_BALANCE (上月, 时间偏移-1 MONTH)<br>5. 配置公共维度: data_date<br>6. 点击"确定" |
| **预期结果** | 复合指标创建成功，components和dimensions字段有JSON数据 |
| **验证点** | metric_base_info.components字段不为空 |

### TC-CMP-002: 生成L1复合指标SQL

| 项目 | 内容 |
|------|------|
| **用例名称** | 生成L1复合指标SQL脚本 |
| **测试步骤** | 1. 在指标列表找到TEST_BALANCE_GROWTH<br>2. 点击"SQL预览"<br>3. 验证SQL结构 |
| **预期结果** | SQL包含：<br>- DELETE清理旧数据<br>- FROM (SELECT dim_date.data_date FROM dim_date) DIM 维度脊柱<br>- LEFT JOIN两个子查询<br>- 从metric_calc_result查询<br>- SUM(metric_value)聚合<br>- DATE_ADD时间偏移<br>- JSON_OBJECT和MD5<br>- 公式: ((M1-M2)/M2)*100 |
| **验证点** | 对比参考SQL，12个特征全部符合 |

### TC-CMP-003: 执行L1复合指标跑批

| 项目 | 内容 |
|------|------|
| **用例名称** | L1复合指标计算验证 |
| **测试步骤** | 1. 导航到"脚本管理" → "脚本列表"<br>2. 找到TEST_BALANCE_GROWTH的脚本<br>3. 点击"执行"，输入etl_date: 2026-03-06<br>4. 验证执行结果 |
| **预期结果** | 计算成功，结果为20%<br>公式: ((120000 - 100000) / 100000) * 100 = 20% |
| **验证点** | ```sql<br>SELECT metric_value FROM metric_calc_result<br>WHERE metric_code='TEST_BALANCE_GROWTH'<br>AND data_date='2026-03-06';<br>-- 预期: 20.00<br>``` |

---

## 模块5: L2复合指标定义

### TC-L2-001: 创建L2复合指标

| 项目 | 内容 |
|------|------|
| **用例名称** | 创建收入增长率L2指标 |
| **测试步骤** | 1. 创建3个L1指标：<br>   - L1_A: 当月收入<br>   - L1_B: 去年同期收入<br>   - L1_C: 季度初收入<br>2. 创建L2指标：<br>   - 编码: TEST_L2_GROWTH<br>   - 公式: ((L1_A - L1_B) / L1_B) * 100<br>   - 组件: L1_A, L1_B, L1_C<br>3. 验证SQL生成 |
| **预期结果** | L2指标生成成功，SQL包含3个子查询的LEFT JOIN |
| **验证点** | SQL结构正确，包含3个LEFT JOIN |

### TC-L2-002: L2指标计算验证

| 项目 | 内容 |
|------|------|
| **用例名称** | L2多层级计算验证 |
| **测试步骤** | 1. 先执行L1_A, L1_B, L1_C的脚本<br>2. 再执行L2脚本<br>3. 验证计算结果 |
| **预期结果** | L2指标正确聚合L1数据 |
| **验证点** | 计算结果符合数学公式 |

---

## 模块6: 指标超市查询（Step 7）

### TC-QUERY-001: 单指标查询

| 项目 | 内容 |
|------|------|
| **用例名称** | 查询单个指标数据 |
| **测试步骤** | 1. 导航到"指标查询"<br>2. 选择指标: TEST_BALANCE_GROWTH<br>3. 设置查询条件：<br>   - 日期: 2026-03-06<br>4. 点击"查询"<br>5. 验证查询结果 |
| **预期结果 | 显示查询结果表格<br>- data_date: 2026-03-06<br>- metric_value: 20.00 |
| **验证点** | 结果数据与数据库一致 |

### TC-QUERY-002: 单指标下钻

| 项目 | 内容 |
|------|------|
| **用例名称** | 指标下钻到明细数据 |
| **测试步骤** | 1. 在指标查询结果中<br>2. 点击某一行数据的"下钻"按钮<br>3. 验证下钻数据源<br>4. 验证数据正确性 |
| **预期结果** | 显示该指标的明细数据（从fact_daily_balance）<br>可以根据机构、日期等维度过滤 |
| **验证点** | 明细数据与汇总数据一致 |

### TC-QUERY-003: 多指标拖拽

| 项目 | 内容 |
|------|------|
| **用例名称** | 拖拽多个指标到分析区 |
| **测试步骤** | 1. 选择指标1: TEST_DAILY_BALANCE<br>2. 点击"添加到分析区"<br>3. 选择指标2: TEST_BALANCE_GROWTH<br>4. 点击"添加到分析区"<br>5. 验证分析区显示<br>6. 设置查询条件并查询<br>7. 验证结果 |
| **预期结果** | 分析区显示2个指标的数据<br>- 可以对比分析<br>- 数据正确 |
| **验证点** | 多指标数据一致性 |

### TC-QUERY-004: 多指标拖拽结果验证

| 项目 | 内容 |
|------|------|
| **用例名称** | 验证多指标查询结果正确性 |
| **测试步骤** | 1. 拖拽2个指标到分析区<br>2. 执行查询<br>3. 对比每个指标的SQL结果<br>4. 验证数据一致性 |
| **预期结果** | - TEST_DAILY_BALANCE: 120000<br>- TEST_BALANCE_GROWTH: 20.00<br>- 两个指标的数据维度一致 |
| **验证点** | 与数据库直接查询结果一致 |

---

## 模块7: 端到端流程验证

### TC-E2E-001: 完整流程验证

| 项目 | 内容 |
|------|------|
| **用例名称** | 从维度到查询的完整流程 |
| **测试步骤** | 1. 创建维度表 (TEST_ORG)<br>2. 创建事实表 (TEST_BALANCE)<br>3. 配置事实表字段和维度关联<br>4. 插入测试数据<br>5. 创建基础指标 (TEST_DAILY_BALANCE)<br>6. 执行基础指标跑批<br>7. 创建复合指标 (TEST_BALANCE_GROWTH)<br>8. 执行复合指标跑批<br>9. 指标超市查询验证 |
| **预期结果** | 所有步骤成功，数据流转正确 |
| **验证点** | 最终查询结果: 20.00%增长率 |

---

## 自动化测试脚本

### 执行方式

```bash
# 完整流程自动化测试
cd /Users/gonghang/Desktop/产品/prs-design
bash scripts/test-full-flow-automation.sh
```

### 测试报告

测试完成后生成报告：
- `/Users/gonghang/Desktop/产品/prs-design/test-execution-report-[timestamp].md`

---

## 验证标准

### 通过标准

- 所有功能模块测试用例通过率 >= 95%
- 数据计算准确度误差 < 0.01%
- SQL执行成功率 = 100%
- 前端页面响应时间 < 3秒

### 失败标准

- 任何关键流程测试失败
- 数据计算结果不正确
- SQL执行报错
- 前端功能不可用

---

## 测试数据清理

```sql
-- 测试完成后清理
DELETE FROM dimension_table_def WHERE table_code LIKE 'TEST_%';
DELETE FROM data_field_def WHERE table_code LIKE 'TEST_%';
DELETE FROM fact_table_def WHERE table_code LIKE 'TEST_%';
DELETE FROM metric_base_info WHERE metric_code LIKE 'TEST_%';
DROP TABLE IF EXISTS fact_daily_balance;
DROP TABLE IF EXISTS dim_org;
DELETE FROM metric_calc_result WHERE metric_code LIKE 'TEST_%';
```

---

**测试用例版本**: v1.0
**创建日期**: 2026-03-06
**覆盖范围**: 模块1-7，共20个测试用例
