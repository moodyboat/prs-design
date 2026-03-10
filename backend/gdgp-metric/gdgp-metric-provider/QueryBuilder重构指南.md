# QueryBuilder重构指南

## 📊 重构统计

```
总体进度:
├── Controller层: 29处待重构
├── Service层: 84处待重构
├── 已完成: 9处
│   ├── ✅ MetricBaseInfoController.buildWrapper (56%减少)
│   ├── ✅ DimTableDefServiceImpl (58%减少)
│   ├── ✅ DataSourceConfigServiceImpl (50%减少)
│   ├── ✅ StyleConfigServiceImpl (6处重构)
│   ├── ✅ DataFieldDefServiceImpl (1处重构)
│   └── ✅ DimensionSpineServiceImpl (2处重构)
└── 剩余: ~104处
```

## 🎯 重构示例

### ❌ 重构前（27行代码）

```java
private LambdaQueryWrapper<MetricBaseInfo> buildWrapper(MetricQueryRequest request) {
    LambdaQueryWrapper<MetricBaseInfo> wrapper = new LambdaQueryWrapper<>();

    // 模糊查询
    if (StringUtils.hasText(request.getMetricCode())) {
        wrapper.like(MetricBaseInfo::getMetricCode, request.getMetricCode());
    }
    if (StringUtils.hasText(request.getMetricName())) {
        wrapper.like(MetricBaseInfo::getMetricName, request.getMetricName());
    }

    // 精确查询
    if (StringUtils.hasText(request.getFactTableCode())) {
        wrapper.eq(MetricBaseInfo::getFactTableCode, request.getFactTableCode());
    }
    if (StringUtils.hasText(request.getMetricType())) {
        wrapper.eq(MetricBaseInfo::getMetricType, request.getMetricType());
    }
    if (request.getMetricLevel() != null) {
        wrapper.eq(MetricBaseInfo::getMetricLevel, request.getMetricLevel());
    }

    wrapper.orderByDesc(MetricBaseInfo::getCreatedTime);

    return wrapper;
}
```

### ✅ 重构后（12行代码，减少56%）

```java
private LambdaQueryWrapper<MetricBaseInfo> buildWrapper(MetricQueryRequest request) {
    return QueryBuilder.<MetricBaseInfo>of()
            .like(MetricBaseInfo::getMetricCode, request.getMetricCode())
            .like(MetricBaseInfo::getMetricName, request.getMetricName())
            .eq(MetricBaseInfo::getFactTableCode, request.getFactTableCode())
            .eq(MetricBaseInfo::getMetricType, request.getMetricType())
            .eq(MetricBaseInfo::getMetricLevel, request.getMetricLevel())
            .orderByDesc(MetricBaseInfo::getCreatedTime)
            .build();
}
```

## 🔄 重构步骤

### Step 1: 添加导入

```java
import com.gdgp.metric.util.QueryBuilder;
```

### Step 2: 查找LambdaQueryWrapper使用

搜索模式：
```bash
# Controller层
grep -r "LambdaQueryWrapper" controller/

# Service层
grep -r "LambdaQueryWrapper" service/impl/
```

### Step 3: 重构模式

**模式1: 简单条件**
```java
// ❌ 重构前
LambdaQueryWrapper<Entity> wrapper = new LambdaQueryWrapper<>();
if (StringUtils.hasText(name)) {
    wrapper.like(Entity::getName, name);
}
if (type != null) {
    wrapper.eq(Entity::getType, type);
}

// ✅ 重构后
LambdaQueryWrapper<Entity> wrapper = QueryBuilder.of()
    .like(Entity::getName, name)
    .eq(Entity::getType, type)
    .build();
```

**模式2: 复杂条件**
```java
// ❌ 重构前
LambdaQueryWrapper<Entity> wrapper = new LambdaQueryWrapper<>();
if (StringUtils.hasText(code)) {
    wrapper.like(Entity::getCode, code);
}
wrapper.eq(Entity::getIsDeleted, 0);
if (startDate != null && endDate != null) {
    wrapper.between(Entity::getCreateTime, startDate, endDate);
}
wrapper.orderByDesc(Entity::getCreatedTime);

// ✅ 重构后
LambdaQueryWrapper<Entity> wrapper = QueryBuilder.of()
    .like(Entity::getCode, code)
    .eq(Entity::getIsDeleted, 0)
    .between(Entity::getCreateTime, startDate, endDate)
    .orderByDesc(Entity::getCreatedTime)
    .build();
```

**模式3: 嵌套条件**
```java
// ❌ 重构前
LambdaQueryWrapper<Entity> wrapper = new LambdaQueryWrapper<>();
if (StringUtils.hasText(keyword)) {
    wrapper.and(w -> w
        .like(Entity::getCode, keyword)
        .or()
        .like(Entity::getName, keyword)
    );
}

// ✅ 重构后（使用原生API，QueryBuilder不支持嵌套）
LambdaQueryWrapper<Entity> wrapper = QueryBuilder.of()
    .build();
if (StringUtils.hasText(keyword)) {
    wrapper.and(w -> w
        .like(Entity::getCode, keyword)
        .or()
        .like(Entity::getName, keyword)
    );
}
```

## 📋 待重构文件清单

### Controller层（29处）

```
已完成:
✅ MetricBaseInfoController.java

待重构:
- MetricScriptController.java (2处)
- DataFieldDefController.java (2处)
- BaseController.java (4处)
- DataTableDefController.java (2处)
- MetricLayerScriptController.java (2处)
- DimensionRelationController.java (2处)
- DimFieldDefController.java (8处)
- ... (共29处)
```

### Service层（84处）

```
待重构:
- MetricDimensionServiceImpl.java (6处)
- MetricLayerScriptServiceImpl.java (3处)
- MetricCalcResultServiceImpl.java (2处)
- DataFieldDefServiceImpl.java (3处)
- MetricBaseInfoServiceImpl.java (5处)
- MetricComponentServiceImpl.java (4处)
- MetricMarketServiceImpl.java (2处)
- ... (共84处)
```

## ⚡ QueryBuilder API参考

```java
QueryBuilder.<T>of()
    // 模糊查询
    .like(Entity::getField, value)
    .likeLeft(Entity::getField, value)
    .likeRight(Entity::getField, value)

    // 精确查询
    .eq(Entity::getField, value)
    .ne(Entity::getField, value)
    .in(Entity::getField, values)

    // 范围查询
    .gt(Entity::getField, value)
    .ge(Entity::getField, value)
    .lt(Entity::getField, value)
    .le(Entity::getField, value)
    .between(Entity::getField, start, end)

    // 排序
    .orderByAsc(Entity::getField)
    .orderByDesc(Entity::getField)

    // 自定义SQL（如LIMIT）
    .last("LIMIT 1")

    // 构建
    .build();
```

### last() 方法使用示例

**示例：添加LIMIT限制**
```java
// ❌ 重构前
LambdaQueryWrapper<DimFieldDef> wrapper = new LambdaQueryWrapper<>();
wrapper.eq(DimFieldDef::getFieldCode, fieldCode);
wrapper.last("LIMIT 1");

// ✅ 重构后
LambdaQueryWrapper<DimFieldDef> wrapper = QueryBuilder.<DimFieldDef>of()
    .eq(DimFieldDef::getFieldCode, fieldCode)
    .last("LIMIT 1")
    .build();
```

**支持的SQL片段**：
- `LIMIT n` - 限制返回行数
- `IGNORE INDEX (index_name)` - 忽略索引
- 其他MyBatis-Plus支持的last()参数

## ✅ 重构验收标准

1. **功能一致**: 重构前后查询逻辑完全相同
2. **代码简洁**: 代码行数减少30%以上
3. **自动null判断**: 不再需要手动if判断
4. **链式调用**: 使用流畅的链式API
5. **编译通过**: mvn compile成功
6. **测试通过**: 单元测试全部通过

## 🚀 快速开始

选择一个文件开始重构：
```bash
# 示例：重构MetricScriptController
vim MetricScriptController.java
# 搜索LambdaQueryWrapper
# 按照重构模式替换
# 保存并编译验证
```

---

**生成时间**: 2026-03-10
**版本**: 1.0.0
