# 🚀 立即行动指南

**创建时间：** 2026-03-07
**目的：** 快速执行数据库Schema修复，解除系统阻塞

---

## ⚡ 5分钟快速修复

### Step 1: 修复数据库Schema（2分钟）

```bash
# 1. 连接数据库
mysql -u root -p900110 ads

# 2. 在MySQL中执行以下SQL
USE ads;

-- 检查当前表结构
DESC fact_daily_balance;

-- 添加balance_date列（如果不存在）
ALTER TABLE fact_daily_balance ADD COLUMN balance_date DATE COMMENT '余额日期';

-- 添加索引
ALTER TABLE fact_daily_balance ADD INDEX idx_balance_date (balance_date);

-- 验证修复
SHOW COLUMNS FROM fact_daily_balance LIKE '%date%';

-- 退出MySQL
exit;
```

**预期结果：**
```
Field           Type     Null    Key    Default    Extra
balance_date    date     YES            NULL
data_date       date     YES            NULL
```

### Step 2: 重启后端服务（1分钟）

```bash
# 1. 停止后端（如果正在运行）
# 按 Ctrl+C 停止当前后端进程

# 2. 重新启动后端
cd backend/gdgp-metric/gdgp-metric-provider
mvn spring-boot:run

# 等待启动完成（看到 "Started MetricApplication" 消息）
```

### Step 3: 测试指标计算（2分钟）

```bash
# 使用curl测试指标计算API
curl -X POST "http://localhost:21050/v1/metric/calc/calculate" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "metricCode=M_LOAN_BALANCE&etlDate=2024-01-15"
```

**预期结果：**
```json
{
  "success": true,
  "message": "指标计算成功"
}
```

如果看到上面的成功消息，恭喜！修复成功！

### Step 4: 验证计算结果（可选）

```bash
# 查询计算结果
curl -s -X POST "http://localhost:21050/v1/metric/calc/list" \
  -H "Content-Type: application/json" \
  -d '{"current":1,"size":5,"metricCode":"M_LOAN_BALANCE"}' | jq
```

---

## 🔍 如果仍然失败

### 情况1: "Unknown column 'balance_date'"

**原因：** ALTER TABLE命令未成功执行

**解决方案：**
```sql
-- 检查表是否真的有balance_date列
SHOW COLUMNS FROM fact_daily_balance;

-- 如果没有，重新执行添加列的命令
ALTER TABLE fact_daily_balance ADD COLUMN balance_date DATE COMMENT '余额日期';

-- 再次验证
DESC fact_daily_balance;
```

### 情况2: "未找到日期字段"

**原因：** 字段映射配置中缺少日期字段映射

**解决方案：**
1. 登录前端页面：http://localhost:5173/#/fact-table/field/edit
2. 找到fact_daily_balance表的字段配置
3. 确保balance_date字段已配置
4. 设置字段用途为"维度"（DIMENSION）

### 情况3: "指标不存在"

**原因：** 数据库中没有M_LOAN_BALANCE指标

**解决方案：**
```sql
-- 检查指标是否存在
SELECT metric_code, metric_name FROM metric_base_info
WHERE metric_code = 'M_LOAN_BALANCE';

-- 如果不存在，创建一个测试指标
INSERT INTO metric_base_info (
    metric_code, metric_name, metric_type,
    fact_table_code, measure_field_code,
    aggregation_type, created_time, updated_time, is_deleted
) VALUES (
    'M_LOAN_BALANCE',
    '贷款余额',
    'BASE',
    'fact_loan_detail',
    'loan_balance',
    'SUM',
    NOW(),
    NOW(),
    0
);
```

---

## 📋 修复检查清单

完成以下检查，确认系统状态：

- [ ] fact_daily_balance表包含balance_date列
- [ ] balance_date列有索引（idx_balance_date）
- [ ] 后端服务重启成功
- [ ] 指标计算API返回成功
- [ ] 计算结果保存到metric_calc_result表

**全部完成？恭喜！系统已完全修复！** 🎉

---

## 🎯 修复后测试建议

### 1. 基础功能测试
```bash
# 测试数据源列表
curl -s http://localhost:21050/v1/datasource/list | jq '.total'

# 测试维度表列表
curl -s http://localhost:21050/v1/dimension/table/list | jq '.total'

# 测试指标列表
curl -s -X POST http://localhost:21050/v1/metric/base/list \
  -H "Content-Type: application/json" \
  -d '{"current":1,"size":10}' | jq '.total'
```

### 2. 前端页面测试
打开浏览器访问以下页面，确认无报错：

- http://localhost:5173/#/datasource - 数据源管理
- http://localhost:5173/#/dimension/table/list - 维度表列表
- http://localhost:5173/#/metric/base/list - 基础指标列表
- http://localhost:5173/#/metric/compound/create - 复合指标创建
- http://localhost:5173/#/metric-market/query - 指标超市查询

### 3. 复合指标别名功能测试

**测试步骤：**
1. 访问：http://localhost:5173/#/metric/compound/create
2. 点击"添加子指标"按钮
3. 选择任意指标（如"贷款余额"）
4. 观察别名是否自动生成（应为"贷款余额"）
5. 再次选择同一个指标
6. 观察别名是否自动编号（应为"贷款余额2"）
7. 修改时间偏移为"上月"
8. 观察别名是否更新（应为"贷款余额2_上月"）

---

## 📞 需要帮助？

如果遇到问题，请检查以下文件获取详细信息：

1. **COMPREHENSIVE_TEST_REPORT_2026-03-07.md** - 完整测试报告
2. **DATABASE_SCHEMA_FIX_GUIDE.md** - Schema修复详细指南
3. **sql/fix-fact-daily-balance-schema.sql** - 完整修复脚本
4. **DEEP_TEST_REPORT_2026-03-06.md** - API测试详情

---

## 💡 下一步建议

数据库Schema修复后，建议按以下顺序进行：

1. **验证核心功能**（已在上文列出）
2. **配置示例事实表** - 导入测试数据，完整测试流程
3. **前端功能测试** - 手动测试所有前端页面
4. **用户验收测试** - 邀请用户进行UAT测试

---

**最后更新：** 2026-03-07
**预计修复时间：** 5分钟
**难度：** ⭐ 简单（只需执行SQL）

**祝修复顺利！** 🚀
