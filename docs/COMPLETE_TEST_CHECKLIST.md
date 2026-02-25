# PRS指标定义系统 - 完整测试清单

**版本**: v1.0.0
**创建日期**: 2026-02-25
**测试类型**: 前端到数据库的完整数据流测试

---

## 📋 测试概述

本文档包含所有功能模块的测试用例，确保前端所有对数据库的调用都能正确获取数据。

**测试原则**:
1. ✅ 每个API端点必须测试
2. ✅ 每个页面必须打开验证
3. ✅ 每个CRUD操作必须执行
4. ✅ 每个数据展示必须验证

---

## 🧪 测试环境检查

### 前置条件
```bash
# 1. 检查MySQL
mysql -u root -p900110 -e "SELECT 1"
✅ 预期: 返回结果 1

# 2. 检查Redis (可选)
redis-cli ping
⚠️ 预期: PONG (未安装可跳过)

# 3. 检查后端
lsof -ti:21050
✅ 预期: 返回进程ID

# 4. 检查前端
lsof -ti:5173
✅ 预期: 返回进程ID

# 5. 测试后端健康
curl -X POST "http://localhost:21050/v1/dimension/table/list?current=1&size=1"
✅ 预期: 返回JSON数据，包含records数组
```

---

## 模块1: 数据源管理 (DataSource)

### 访问路径
```
http://localhost:5173/datasource
```

### API测试

#### 1.1 查询数据源列表
```bash
# API调用
curl -X POST "http://localhost:21050/v1/datasource/list?current=1&size=10"

# 验证点
✅ 返回状态码: 200
✅ 返回数据包含: records数组
✅ records中每个对象包含: id, sourceName, sourceType, host, port, databaseName
✅ total字段显示总数

# 前端验证
✅ 页面显示数据源列表
✅ 分页组件正常
✅ 搜索功能正常
```

#### 1.2 查询数据源详情
```bash
# API调用
curl "http://localhost:21050/v1/datasource/1"

# 验证点
✅ 返回完整的数据源对象
✅ 包含所有必要字段

# 前端验证
✅ 点击编辑按钮，表单显示完整数据
```

#### 1.3 创建数据源
```bash
# API调用
curl -X POST "http://localhost:21050/v1/datasource" \
  -H "Content-Type: application/json" \
  -d '{
    "sourceName": "测试数据源",
    "sourceType": "MySQL",
    "host": "localhost",
    "port": 3306,
    "databaseName": "test_db",
    "username": "root",
    "passwordEncrypted": "加密密码"
  }'

# 验证点
✅ 返回状态码: 200
✅ 返回新建记录的ID

# 前端验证
✅ 点击"新增数据源"
✅ 填写表单
✅ 保存成功
✅ 列表中显示新记录
```

#### 1.4 测试连接
```bash
# API调用
curl -X POST "http://localhost:21050/v1/datasource/test/1"

# 验证点
✅ 返回连接状态
✅ 成功时返回: {"success": true}
✅ 失败时返回错误信息

# 前端验证
✅ 点击"测试连接"按钮
✅ 显示连接成功/失败提示
```

#### 1.5 更新数据源
```bash
# API调用
curl -X PUT "http://localhost:21050/v1/datasource" \
  -H "Content-Type: application/json" \
  -d '{
    "id": 1,
    "sourceName": "更新后的名称",
    ...
  }'

# 验证点
✅ 返回状态码: 200
✅ 返回更新成功标识

# 前端验证
✅ 编辑数据源
✅ 修改字段
✅ 保存成功
✅ 列表显示更新后的数据
```

#### 1.6 删除数据源
```bash
# API调用
curl -X DELETE "http://localhost:21050/v1/datasource/999"

# 验证点
✅ 返回删除成功标识

# 前端验证
✅ 点击删除按钮
✅ 确认删除
✅ 记录从列表消失
```

---

## 模块2: 维度表管理 (Dimension Table)

### 访问路径
```
http://localhost:5173/dimension/table
```

### API测试

#### 2.1 查询维度表列表
```bash
# API调用
curl -X POST "http://localhost:21050/v1/dimension/table/list?current=1&size=10"

# 验证点
✅ 返回records数组
✅ 每个对象包含: id, tableCode, tableName, tableType, tableComment, sourceId
✅ total字段正确

# 前端验证
✅ 显示维度表列表
✅ 支持分页
✅ 支持搜索
```

#### 2.2 查询维度表详情
```bash
# API调用
curl "http://localhost:21050/v1/dimension/table/1"

# 验证点
✅ 返回完整的维度表对象

# 前端验证
✅ 编辑时表单显示完整数据
```

#### 2.3 创建维度表
```bash
# API调用
curl -X POST "http://localhost:21050/v1/dimension/table" \
  -H "Content-Type: application/json" \
  -d '{
    "tableCode": "dim_test",
    "tableName": "dim_test",
    "tableType": "custom",
    "tableComment": "测试维度表",
    "sourceId": 1
  }'

# 验证点
✅ 创建成功

# 前端验证
✅ 新增维度表成功
✅ 列表显示新记录
```

#### 2.4 更新维度表
```bash
# API调用
curl -X PUT "http://localhost:21050/v1/dimension/table" \
  -H "Content-Type: application/json" \
  -d '{"id": 1, "tableComment": "更新后的注释"}'

# 验证点
✅ 更新成功

# 前端验证
✅ 编辑并保存成功
```

#### 2.5 删除维度表
```bash
# API调用
curl -X DELETE "http://localhost:21050/v1/dimension/table/999"

# 验证点
✅ 删除成功

# 前端验证
✅ 删除确认后记录消失
```

---

## 模块3: 维度字段管理 (Dimension Field)

### 访问路径
```
http://localhost:5173/dimension/field
```

### API测试

#### 3.1 查询维度字段列表
```bash
# API调用
curl "http://localhost:21050/v1/dimension/field/list?current=1&size=10"

# 验证点
✅ 返回records数组
✅ 每个对象包含: id, tableCode, fieldCode, fieldName, columnName, dataType
✅ 支持按tableCode过滤

# 前端验证
✅ 显示字段列表
✅ 可以按表过滤
✅ 显示字段类型和用途
```

#### 3.2 查询字段详情
```bash
# API调用
curl "http://localhost:21050/v1/dimension/field/1"

# 验证点
✅ 返回完整字段信息

# 前端验证
✅ 编辑时数据完整显示
```

#### 3.3 创建字段
```bash
# API调用
curl -X POST "http://localhost:21050/v1/dimension/field" \
  -H "Content-Type: application/json" \
  -d '{
    "tableCode": "dim_test",
    "fieldCode": "field_001",
    "fieldName": "测试字段",
    "columnName": "test_field",
    "dataType": "VARCHAR",
    "fieldUsage": "DIMENSION"
  }'

# 验证点
✅ 创建成功

# 前端验证
✅ 新增字段成功
```

#### 3.4 批量保存字段
```bash
# API调用
curl -X POST "http://localhost:21050/v1/dimension/field/batch" \
  -H "Content-Type: application/json" \
  -d '[
    {"tableCode": "dim_test", "fieldCode": "f1", ...},
    {"tableCode": "dim_test", "fieldCode": "f2", ...}
  ]'

# 验证点
✅ 批量创建成功

# 前端验证
✅ 批量导入字段成功
```

---

## 模块4: 维度关联关系 (Dimension Relation)

### 访问路径
```
http://localhost:5173/dimension/relation
```

### API测试

#### 4.1 查询关联关系列表
```bash
# API调用
curl "http://localhost:21050/v1/dimension/relation/list"

# 验证点
✅ 返回关联关系列表
✅ 包含: 主维度表、从维度表、关联字段

# 前端验证
✅ 显示关联关系图
✅ 显示关联详情
```

#### 4.2 创建关联关系
```bash
# API调用
curl -X POST "http://localhost:21050/v1/dimension/relation" \
  -H "Content-Type: application/json" \
  -d '{
    "masterTableCode": "dim_org",
    "slaveTableCode": "dim_dept",
    "relationType": "ONE_TO_MANY"
  }'

# 验证点
✅ 创建成功

# 前端验证
✅ 新建关联关系成功
✅ 图形化显示正确
```

---

## 模块5: 事实表管理 (Fact Table)

### 访问路径
```
http://localhost:5173/fact-table
```

### API测试

#### 5.1 查询事实表列表
```bash
# API调用
curl -X POST "http://localhost:21050/v1/fact/table/list" \
  -H "Content-Type: application/json" \
  -d '{"current": 1, "size": 10}'

# 验证点
✅ 返回records数组
✅ 每个对象包含: id, tableCode, tableName, tableComment, sourceId

# 前端验证
✅ 显示事实表列表
✅ 支持分页和搜索
```

#### 5.2 查询事实表详情
```bash
# API调用
curl "http://localhost:21050/v1/fact/table/1"

# 验证点
✅ 返回完整的事实表信息

# 前端验证
✅ 编辑时数据完整
```

#### 5.3 同步表结构
```bash
# API调用
curl -X POST "http://localhost:21050/v1/fact/table/sync-schema/fact_test"

# 验证点
✅ 返回同步结果
✅ 包含新增字段数、更新字段数

# 前端验证
✅ 点击"同步结构"
✅ 显示同步结果
✅ 字段列表更新
```

#### 5.4 查看事实表字段
```bash
# API调用
curl -X POST "http://localhost:21050/v1/data-table/field/list" \
  -H "Content-Type: application/json" \
  -d '{"tableCode": "fact_test", "current": 1, "size": 20}'

# 验证点
✅ 返回字段列表
✅ 包含字段编码、名称、类型、用途

# 前端验证
✅ 访问 /fact-table/field/fact_test
✅ 显示字段列表
✅ 可以编辑字段用途
```

---

## 模块6: 指标管理 (Metric Base)

### 访问路径
```
http://localhost:5173/metric
```

### API测试

#### 6.1 查询指标列表（统一API）
```bash
# API调用
curl -X POST "http://localhost:21050/v1/metric/base/list" \
  -H "Content-Type: application/json" \
  -d '{
    "current": 1,
    "size": 10,
    "metricType": "",  // 空查询所有，BASE/COMPOUND/DERIVED
    "metricLevel": null // 空查询所有，0/1/2/3
  }'

# 验证点
✅ 返回records数组
✅ 包含基础指标和复合指标
✅ 每个对象包含: id, metricCode, metricName, metricType, metricLevel, formulaExpression
✅ total字段正确

# 前端验证
✅ 显示指标列表
✅ 可以按类型过滤
✅ 可以按层级过滤
✅ 显示指标编码、名称、类型、层级、公式
```

#### 6.2 查询基础指标详情
```bash
# API调用
curl "http://localhost:21050/v1/metric/base/1"

# 验证点
✅ 返回完整的指标对象
✅ 基础指标包含: factTableCode, aggregationType, dimensions
✅ 复合指标包含: formulaExpression, components

# 前端验证 - 基础指标
✅ 访问 /metric/base/form/1
✅ 显示指标编码、名称
✅ 显示事实表和度量字段
✅ 显示聚合函数
✅ 显示绑定维度
```

#### 6.3 查询复合指标详情
```bash
# API调用
curl "http://localhost:21050/v1/metric/base/27"

# 验证点
✅ 返回复合指标对象
✅ 包含: formulaExpression, components (JSON字符串)
✅ components可以解析为数组

# 前端验证 - 复合指标
✅ 访问 /metric/compound/form/27
✅ 显示指标编码、名称
✅ 显示公式表达式
✅ 显示子指标列表（至少2个）
✅ 每个子指标显示: 编码、别名、时间偏移
✅ 点击"添加子指标"可以打开选择器
```

#### 6.4 创建基础指标
```bash
# API调用
curl -X POST "http://localhost:21050/v1/metric/base" \
  -H "Content-Type: application/json" \
  -d '{
    "metricCode": "M_TEST_001",
    "metricName": "测试指标",
    "metricType": "BASE",
    "metricLevel": 0,
    "factTableCode": "fact_test",
    "aggregationType": "SUM",
    "metricFieldCode": "amount",
    "dimensions": "[]",
    "isActive": 1
  }'

# 验证点
✅ 创建成功
✅ 返回新指标ID

# 前端验证
✅ 点击"新增基础指标"
✅ 填写表单
✅ 选择事实表和字段
✅ 选择聚合函数
✅ 绑定维度
✅ 保存成功
✅ 列表显示新指标
```

#### 6.5 创建复合指标
```bash
# API调用
curl -X POST "http://localhost:21050/v1/metric/base" \
  -H "Content-Type: application/json" \
  -d '{
    "metricCode": "M_COMPOUND_TEST",
    "metricName": "复合指标测试",
    "metricType": "COMPOUND",
    "metricLevel": 1,
    "formulaExpression": "A + B",
    "components": [
      {
        "baseMetricCode": "M_LOAN_BALANCE",
        "componentAlias": "A",
        "timeShiftType": "CURRENT_MONTH"
      },
      {
        "baseMetricCode": "M_DEPOSIT_BALANCE",
        "componentAlias": "B",
        "timeShiftType": "CURRENT_MONTH"
      }
    ],
    "isActive": 1
  }'

# 验证点
✅ 创建成功

# 前端验证
✅ 点击"新增复合指标"
✅ 添加子指标
✅ 配置别名和时间偏移
✅ 输入公式
✅ 保存成功
```

#### 6.6 生成指标SQL
```bash
# API调用
curl "http://localhost:21050/v1/metric/base/generate-sql/M_LOAN_BALANCE"

# 验证点
✅ 返回生成的SQL语句
✅ SQL语法正确

# 前端验证
✅ 点击"SQL预览"按钮
✅ 弹窗显示生成的SQL
✅ 可以复制SQL
```

---

## 模块7: 脚本管理 (Script)

### 访问路径
```
http://localhost:5173/script
```

### API测试

#### 7.1 查询脚本列表
```bash
# API调用
curl -X POST "http://localhost:21050/v1/metric/script/list?current=1&size=10"

# 验证点
✅ 返回records数组
✅ 每个对象包含: id, scriptCode, scriptName, scriptType, metricCode
✅ total字段正确

# 前端验证
✅ 显示脚本列表
✅ 支持分页
✅ 显示脚本编码、名称、类型、关联指标
```

#### 7.2 查询脚本详情
```bash
# API调用
curl "http://localhost:21050/v1/metric/script/1"

# 验证点
✅ 返回完整的脚本对象
✅ 包含scriptContent字段（SQL内容）

# 前端验证
✅ 点击脚本查看详情
✅ 显示SQL内容
✅ 可以编辑SQL
```

#### 7.3 自动生成脚本
```bash
# API调用
curl -X POST "http://localhost:21050/v1/metric/script/auto-generate/M_LOAN_BALANCE"

# 验证点
✅ 返回生成的脚本
✅ 包含scriptCode, scriptContent

# 前端验证
✅ 在指标列表点击"生成脚本"
✅ 自动生成并显示
```

#### 7.4 执行脚本
```bash
# API调用
curl -X POST "http://localhost:21050/v1/metric/script/execute/SCRIPT_001"

# 验证点
✅ 返回执行状态
✅ 成功时返回影响行数
✅ 失败时返回错误信息

# 前端验证
✅ 点击"执行"按钮
✅ 显示执行进度
✅ 显示执行结果
```

#### 7.5 查询执行日志
```bash
# API调用
curl -X POST "http://localhost:21050/v1/metric/script-exec-log/list?current=1&size=10"

# 验证点
✅ 返回日志列表
✅ 包含: scriptCode, execStatus, execTime, rowCount

# 前端验证
✅ 访问 /script/execution
✅ 显示执行日志列表
✅ 可以查看详情
```

---

## 模块8: 指标超市 (Metric Market)

### 访问路径
```
http://localhost:5173/metric-market
```

### API测试

#### 8.1 查询指标列表（选择器）
```bash
# API调用
curl -X POST "http://localhost:21050/v1/metric/market/list" \
  -H "Content-Type: application/json" \
  -d '{"current": 1, "size": 100}'

# 验证点
✅ 返回所有可用指标
✅ 包含指标编码、名称、层级

# 前端验证
✅ 指标选择器显示指标列表
✅ 支持搜索
✅ 可以选择指标
```

#### 8.2 查询单指标数据（下钻）
```bash
# API调用
curl -X POST "http://localhost:21050/v1/metric/market/query-single" \
  -H "Content-Type: application/json" \
  -d '{
    "metricCode": "M_LOAN_BALANCE",
    "dimensionPath": [
      {"dimTableCode": "dim_customer", "dimFieldCode": "customer_id"},
      {"dimTableCode": "dim_currency", "dimFieldCode": "currency_code"}
    ],
    "startDate": "2024-01-01",
    "endDate": "2024-12-31"
  }'

# 验证点
✅ 返回数据数组
✅ 包含维度字段和度量值
✅ 数据按维度分组

# 前端验证
✅ 选择指标
✅ 配置维度下钻路径
✅ 选择时间范围
✅ 点击查询
✅ 显示数据表格
✅ 显示趋势图表（ECharts）
```

#### 8.3 查询多指标宽表
```bash
# API调用
curl -X POST "http://localhost:21050/v1/metric/market/query-wide" \
  -H "Content-Type: application/json" \
  -d '{
    "metricCodes": ["M_LOAN_BALANCE", "M_DEPOSIT_BALANCE"],
    "commonDimensions": [
      {"dimTableCode": "dim_customer", "dimFieldCode": "customer_id"}
    ],
    "startDate": "2024-01-01",
    "endDate": "2024-12-31"
  }'

# 验证点
✅ 返回宽表数据
✅ 每行包含多个指标值
✅ 按公共维度分组

# 前端验证
✅ 选择多个指标
✅ 配置公共维度
✅ 生成宽表
✅ 显示数据表格
```

#### 8.4 查询指标支持的维度
```bash
# API调用
curl "http://localhost:21050/v1/metric/market/dimensions/M_LOAN_BALANCE"

# 验证点
✅ 返回维度列表
✅ 每个维度包含: dimTableCode, dimFieldCode, dimFieldName

# 前端验证
✅ 选择指标后自动加载维度列表
✅ 维度下拉框显示正确
```

#### 8.5 导出查询结果
```bash
# API调用
curl -X POST "http://localhost:21050/v1/metric/market/export" \
  -H "Content-Type: application/json" \
  -d '{...查询参数...}'

# 验证点
✅ 返回Excel文件
✅ 文件包含查询结果数据

# 前端验证
✅ 点击"导出"按钮
✅ 下载Excel文件
✅ 文件内容正确
```

---

## 模块9: 架构扫描 (Architecture)

### 访问路径
```
http://localhost:5173/system/architecture
```

### API测试

#### 9.1 触发架构扫描
```bash
# API调用
curl -X POST "http://localhost:21050/v1/system/architecture/scan"

# 验证点
✅ 返回扫描任务ID
✅ 后台开始扫描

# 前端验证
✅ 点击"开始扫描"按钮
✅ 显示扫描进度
✅ 扫描完成提示
```

#### 9.2 获取架构数据
```bash
# API调用
curl "http://localhost:21050/v1/system/architecture/data"

# 验证点
✅ 返回节点列表和边列表
✅ 节点包含: id, label, type, group
✅ 边包含: source, target, label

# 前端验证
✅ 显示架构图谱（@antv/g6）
✅ 节点可以拖拽
✅ 可以缩放和平移
```

#### 9.3 获取节点血缘关系
```bash
# API调用
curl "http://localhost:21050/v1/system/architecture/lineage/node_001"

# 验证点
✅ 返回上游和下游节点列表
✅ 包含血缘关系路径

# 前端验证
✅ 点击节点
✅ 显示血缘关系
✅ 高亮上下游节点
```

---

## 模块10: 配置管理 (Config)

### API测试

#### 10.1 获取所有配置（推荐）
```bash
# API调用
curl "http://localhost:21050/v1/config/all"

# 验证点
✅ 返回对象包含: aggregationFunctions, dataTypes, fieldUsages, metricTypes
✅ 每个配置项包含: code, name, description

# 前端验证
✅ 页面加载时调用此API
✅ 下拉框显示配置项
✅ 控制台无错误
```

#### 10.2 获取聚合函数配置
```bash
# API调用
curl "http://localhost:21050/v1/config/aggregation-functions"

# 验证点
✅ 返回聚合函数列表
✅ 包含: SUM, COUNT, AVG, MAX, MIN等

# 前端验证
✅ 基础指标表单中聚合函数下拉框显示10个选项
```

#### 10.3 获取数据类型配置
```bash
# API调用
curl "http://localhost:21050/v1/config/data-types"

# 验证点
✅ 返回数据类型列表
✅ 包含: VARCHAR, INT, DECIMAL, DATE等

# 前端验证
✅ 字段配置中数据类型下拉框正确显示
```

---

## 模块11: 汇率管理 (Exchange Rate)

### API测试

#### 11.1 获取可用币种
```bash
# API调用
curl "http://localhost:21050/v1/exchange-rate/available-currencies"

# 验证点
✅ 返回币种列表
✅ 包含: CNY, USD, EUR等

# 前端验证
✅ 复合指标配置中币种下拉框显示正确
```

#### 11.2 检查汇率是否存在
```bash
# API调用
curl "http://localhost:21050/v1/exchange-rate/check?fromCurrency=USD&toCurrency=CNY&date=2024-01-01"

# 验证点
✅ 返回布尔值表示是否存在

# 前端验证
✅ 配置币种折算时验证汇率
```

---

## 模块12: 指标维度管理 (Metric Dimension)

### API测试

#### 12.1 计算公共维度
```bash
# API调用
curl -X POST "http://localhost:21050/v1/metric/dimension/calculate-common" \
  -H "Content-Type: application/json" \
  -d '{
    "metricCodes": ["M_LOAN_BALANCE", "M_DEPOSIT_BALANCE"]
  }'

# 验证点
✅ 返回公共维度列表（交集）
✅ 包含维度表编码和字段编码

# 前端验证
✅ 在复合指标表单中选择多个子指标
✅ 自动计算并显示公共维度
```

#### 12.2 获取指标维度列表
```bash
# API调用
curl "http://localhost:21050/v1/metric/dimension/list?metricCode=M_LOAN_BALANCE"

# 验证点
✅ 返回指标绑定的维度列表

# 前端验证
✅ 编辑指标时显示已绑定维度
```

---

## 🎯 完整测试执行清单

### 阶段1: 环境验证 (5分钟)
- [ ] MySQL连接正常
- [ ] Redis连接正常（可选）
- [ ] 后端服务运行
- [ ] 前端服务运行
- [ ] 后端API健康检查通过

### 阶段2: 基础数据准备 (10分钟)
- [ ] 创建测试数据源
- [ ] 测试数据源连接
- [ ] 创建测试维度表
- [ ] 创建测试维度字段
- [ ] 创建测试事实表
- [ ] 同步事实表字段

### 阶段3: 核心功能测试 (30分钟)
- [ ] 模块1: 数据源管理（6个测试点）
- [ ] 模块2: 维度表管理（5个测试点）
- [ ] 模块3: 维度字段管理（4个测试点）
- [ ] 模块4: 维度关联关系（2个测试点）
- [ ] 模块5: 事实表管理（5个测试点）
- [ ] 模块6: 指标管理（6个测试点）
- [ ] 模块7: 脚本管理（5个测试点）
- [ ] 模块8: 指标超市（5个测试点）
- [ ] 模块9: 架构扫描（3个测试点）
- [ ] 模块10: 配置管理（3个测试点）

### 阶段4: 数据流验证 (15分钟)
- [ ] 创建基础指标并生成SQL
- [ ] 执行脚本并查看日志
- [ ] 在指标超市查询指标数据
- [ ] 导出查询结果为Excel
- [ ] 验证数据完整性

### 阶段5: 复合指标测试 (10分钟)
- [ ] 创建复合指标
- [ ] 添加多个子指标
- [ ] 配置时间偏移
- [ ] 输入公式表达式
- [ ] 保存并验证
- [ ] 编辑复合指标
- [ ] 验证数据加载

### 阶段6: 端到端测试 (20分钟)
- [ ] 完整流程: 数据源 → 维度 → 事实表 → 基础指标 → 复合指标 → 脚本 → 查询
- [ ] 验证每个环节的数据正确性
- [ ] 检查控制台无错误
- [ ] 检查网络请求全部成功

---

## 📊 测试数据准备SQL

```sql
-- 1. 创建测试数据源
INSERT INTO data_source_config (source_name, source_type, host, port, database_name, username, password_encrypted, is_active)
VALUES ('测试数据源', 'MySQL', 'localhost', 3306, 'ads', 'root', 'YI+uFyLi7jhihYBsLgyv5Q==', 1);

-- 2. 创建测试维度表
INSERT INTO dim_table_def (table_code, table_name, table_type, table_comment, source_id, is_active)
VALUES ('dim_test', 'dim_test', 'custom', '测试维度表', 1, 1);

-- 3. 创建测试维度字段
INSERT INTO dim_field_def (table_code, field_code, field_name, column_name, data_type, field_usage, is_active)
VALUES
('dim_test', 'test_id', '测试ID', 'test_id', 'VARCHAR', 'PRIMARY_KEY', 1),
('dim_test', 'test_name', '测试名称', 'test_name', 'VARCHAR', 'DIMENSION', 1);

-- 4. 创建测试事实表
INSERT INTO data_table_def (table_code, table_name, table_comment, source_id, is_active)
VALUES ('fact_test', 'fact_test', '测试事实表', 1, 1);

-- 5. 创建测试事实字段
INSERT INTO data_field_def (table_code, field_code, field_name, column_name, data_type, field_usage, is_active)
VALUES
('fact_test', 'amt', '金额', 'amt', 'DECIMAL', 'MEASURE', 1),
('fact_test', 'cnt', '数量', 'cnt', 'INT', 'MEASURE', 1),
('fact_test', 'test_id', '测试ID', 'test_id', 'VARCHAR', 'DIMENSION', 1);

-- 6. 创建测试基础指标
INSERT INTO metric_base_info (metric_code, metric_name, metric_type, metric_level, fact_table_code, aggregation_type, metric_field_code, is_active)
VALUES ('M_TEST_AMT', '测试金额总和', 'BASE', 0, 'fact_test', 'SUM', 'amt', 1);

-- 7. 验证数据
SELECT * FROM data_source_config WHERE source_name = '测试数据源';
SELECT * FROM dim_table_def WHERE table_code = 'dim_test';
SELECT * FROM data_table_def WHERE table_code = 'fact_test';
SELECT * FROM metric_base_info WHERE metric_code = 'M_TEST_AMT';
```

---

## 🐛 常见问题排查

### 问题1: API返回空数据
```bash
# 检查数据库是否有数据
mysql -u root -p900110 ads -e "SELECT COUNT(*) FROM dim_table_def WHERE is_deleted = 0"

# 检查API是否正确
curl -X POST "http://localhost:21050/v1/dimension/table/list?current=1&size=10"
```

### 问题2: 前端显示空白
```bash
# 检查控制台错误
F12 → Console

# 检查网络请求
F12 → Network

# 检查API响应
查看Response内容
```

### 问题3: 数据不完整
```bash
# 检查字段映射
SELECT * FROM data_field_def WHERE table_code = 'fact_test';

# 检查JSON解析
在代码中添加 console.log(response)
```

---

## ✅ 测试通过标准

### 每个API必须满足:
- ✅ 返回状态码 200
- ✅ 返回数据格式正确（JSON）
- ✅ 包含预期的字段
- ✅ 无错误信息

### 每个页面必须满足:
- ✅ 页面正常加载
- ✅ 数据正确显示
- ✅ 交互功能正常
- ✅ 无控制台错误
- ✅ 无网络请求失败

### 数据流必须满足:
- ✅ 创建操作成功
- ✅ 查询操作返回数据
- ✅ 更新操作生效
- ✅ 删除操作成功
- ✅ 数据一致性保持

---

**测试完成标志**: 所有模块的测试点全部通过 ✅

**文档版本**: v1.0.0
**最后更新**: 2026-02-25
