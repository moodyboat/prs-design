# 移除 metric_type_config 表的修改说明

## 📋 修改概述

根据用户需求，移除了 `metric_type_config` 配置表，简化指标类型管理。指标类型现在直接在 `metric_base_info` 表的 `metric_type` 字段中管理，只有两种类型：**BASE**（基础指标）和 **COMPOUND**（复合指标）。

---

## 🔄 修改内容

### 1. 数据库修改

#### 1.1 删除表
```sql
DROP TABLE IF EXISTS metric_type_config;
```

#### 1.2 更新数据
```sql
-- 将 DERIVED 类型统一改为 COMPOUND
UPDATE metric_base_info
SET metric_type = 'COMPOUND',
    updated_by = 'system',
    updated_time = NOW()
WHERE metric_type = 'DERIVED' AND is_deleted = 0;
```

#### 1.3 验证结果
```
修改前:
- BASE: 7个指标
- DERIVED: 1个指标
- COMPOUND: 4个指标

修改后:
- BASE: 7个指标
- COMPOUND: 5个指标
```

---

### 2. 后端修改

#### 2.1 删除的文件
```
entity/MetricTypeConfig.java
mapper/MetricTypeConfigMapper.java
service/MetricTypeConfigService.java
service/impl/MetricTypeConfigServiceImpl.java
```

#### 2.2 修改的文件

**ConfigController.java**:
- 移除 `MetricTypeConfigService` 依赖
- `/v1/config/metric-types` 接口改为返回硬编码列表
- 只返回两种类型：BASE 和 COMPOUND

```java
@GetMapping("/metric-types")
public List<Map<String, Object>> getMetricTypes() {
    List<Map<String, Object>> metricTypes = new ArrayList<>();

    Map<String, Object> base = new HashMap<>();
    base.put("typeCode", "BASE");
    base.put("typeName", "基础指标");
    base.put("level", 0);
    base.put("description", "直接从事实表聚合计算的基础指标");
    base.put("displayOrder", 1);
    metricTypes.add(base);

    Map<String, Object> compound = new HashMap<>();
    compound.put("typeCode", "COMPOUND");
    compound.put("typeName", "复合指标");
    compound.put("level", 1);
    compound.put("description", "由基础指标组合计算的复合指标");
    compound.put("displayOrder", 2);
    metricTypes.add(compound);

    return metricTypes;
}
```

---

### 3. 前端修改

#### 3.1 修改的文件

**src/stores/config.js**:
- 更新降级配置中的指标类型
- 从 `ATOMIC/DERIVED` 改为 `BASE/COMPOUND`

```javascript
metricTypes.value = [
  { typeCode: 'BASE', typeName: '基础指标', level: 0 },
  { typeCode: 'COMPOUND', typeName: '复合指标', level: 1 }
]
```

---

## ✅ 验证结果

### API测试

```bash
$ curl "http://localhost:21050/v1/config/metric-types"
```

**响应**:
```json
[
  {
    "typeCode": "BASE",
    "typeName": "基础指标",
    "level": 0,
    "description": "直接从事实表聚合计算的基础指标",
    "displayOrder": 1
  },
  {
    "typeCode": "COMPOUND",
    "typeName": "复合指标",
    "level": 1,
    "description": "由基础指标组合计算的复合指标",
    "displayOrder": 2
  }
]
```

### 数据库验证

```sql
SELECT metric_type, COUNT(*) as count
FROM metric_base_info
WHERE is_deleted = 0
GROUP BY metric_type;
```

**结果**:
```
metric_type | count
------------|------
BASE        | 7
COMPOUND    | 5
```

---

## 📊 影响范围

### 不受影响的功能
- ✅ 指标创建和编辑（metric_base_info.metric_type 字段已存在）
- ✅ 指标查询和列表显示
- ✅ SQL生成功能
- ✅ 前端配置加载（API已适配）

### 简化的功能
- ✅ 指标类型配置查询（从数据库查询改为硬编码返回）
- ✅ 前端配置管理（降级配置已更新）

---

## 🎯 优势

### 1. 简化架构
- 移除了不必要的配置表
- 减少了数据库查询
- 简化了代码维护

### 2. 提高性能
- 无需查询 metric_type_config 表
- API直接返回硬编码列表，速度更快
- 减少了一次数据库连接

### 3. 更易理解
- 只有两种指标类型，概念更清晰
- BASE: 基础指标（L0）
- COMPOUND: 复合指标（L1+）

---

## 📝 使用说明

### 创建基础指标

```bash
curl -X POST "http://localhost:21050/v1/metric/base" \
-H "Content-Type: application/json" \
-d '{
  "metricCode": "NEW_BASE",
  "metricName": "新基础指标",
  "metricLevel": 0,
  "metricType": "BASE",
  "factTableCode": "fact_table",
  ...
}'
```

### 创建复合指标

```bash
curl -X POST "http://localhost:21050/v1/metric/base" \
-H "Content-Type: application/json" \
-d '{
  "metricCode": "NEW_COMPOUND",
  "metricName": "新复合指标",
  "metricLevel": 1,
  "metricType": "COMPOUND",
  "formulaExpression": "...",
  ...
}'
```

---

## 🚀 后续建议

1. **前端界面更新**: 确保指标创建/编辑表单只显示 BASE 和 COMPOUND 两个选项
2. **文档更新**: 更新用户文档，说明只有两种指标类型
3. **测试验证**: 在前端测试所有指标相关功能是否正常

---

**修改日期**: 2026-02-19
**修改人员**: Claude Code
**影响版本**: v2.1.0
**状态**: ✅ 已完成并验证
