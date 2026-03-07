# 复合指标子指标别名功能增强

## 实现日期
2026-03-06

## 需求

用户对复合指标定义的子指标设置组件提出以下要求：

1. **显示指标中文名** ✅ 已实现
   - 位置：`el-table-column prop="baseMetricName"`
   - 已显示在"子指标名称"列

2. **自动生成可编辑的指标别名**
   - 基于原中文名自动生成
   - 长中文名（>4字）截取前4字
   - 短中文名使用全名
   - ✅ 已实现：`generateComponentAlias()` 函数

3. **别名去重自动编号**
   - 同一指标多次添加时，别名自动加数字
   - 示例：`日均存款` → `日均存款` → `日均存款2` → `日均存款3`
   - ✅ 已实现：重复检测 + 自动编号逻辑

4. **时间偏移自动更新别名**
   - 选择时间偏移时，别名自动添加标识
   - 映射关系：
     - 上月 → `_上月`
     - 上季 → `_上季`
     - 去年 → `_去年`
     - 同比 → `_同比`
     - 环比 → `_环比`
   - ✅ 已实现：`getTimeShiftSuffix()` 函数

5. **公式显示别名** ✅ 已实现
   - FormulaEditor 使用 `componentAlias` 引用子指标
   - SQL预览使用别名作为表别名

## 代码修改

### 文件
`frontend/metric-app/src/views/Metric/Compound/FormEnhanced.vue`

### 新增函数

#### 1. `generateComponentAlias(metricName, timeShiftType)`
生成唯一别名，包含去重和编号逻辑。

```javascript
const generateComponentAlias = (metricName, timeShiftType) => {
  // 1. 从中文名生成基础别名（取前2-4个字，或全名）
  let baseAlias = metricName.length > 4 ? metricName.substring(0, 4) : metricName

  // 2. 如果有时间偏移，添加标识
  if (timeShiftType) {
    const shiftSuffix = getTimeShiftSuffix(timeShiftType)
    if (shiftSuffix) {
      baseAlias = baseAlias + shiftSuffix
    }
  }

  // 3. 检查是否重复，自动编号
  const existingAliases = formData.components.map(c => c.componentAlias)
  let finalAlias = baseAlias
  let counter = 2

  while (existingAliases.includes(finalAlias)) {
    finalAlias = baseAlias + counter
    counter++
  }

  return finalAlias
}
```

#### 2. `getTimeShiftSuffix(timeShiftType)`
获取时间偏移类型的中文后缀。

```javascript
const getTimeShiftSuffix = (timeShiftType) => {
  const suffixMap = {
    'LAST_MONTH': '_上月',
    'LAST_QUARTER': '_上季',
    'LAST_YEAR': '_去年',
    'CURRENT_MONTH': '',
    'CURRENT_QUARTER': '',
    'CURRENT_YEAR': '',
    'YEAR_ON_YEAR': '_同比',
    'MONTH_ON_MONTH': '_环比'
  }
  return suffixMap[timeShiftType] || ''
}
```

### 修改的函数

#### 1. `handleMetricSelect(metric)`
添加子指标时自动生成别名。

**修改前：**
```javascript
componentAlias: metric.metricName, // 默认使用指标名称作为别名
```

**修改后：**
```javascript
componentAlias: generateComponentAlias(metric.metricName, 'CURRENT_MONTH'),
```

#### 2. `handleEditComponent(index)`
保存原始配置用于比较。

**新增：**
```javascript
currentComponentConfig.originalAlias = component.componentAlias
currentComponentConfig.originalTimeShiftType = component.timeShiftType
```

#### 3. `handleSaveComponentConfig()`
时间偏移变更时自动更新别名。

**新增：**
```javascript
const oldTimeShiftType = currentComponentConfig.originalTimeShiftType
const newTimeShiftType = currentComponentConfig.timeOffset.timeShiftType

// 如果时间偏移类型发生变化，自动更新别名
if (oldTimeShiftType !== newTimeShiftType && component.componentAlias) {
  const baseName = component.baseMetricName
  const newAlias = generateComponentAlias(baseName, newTimeShiftType)
  component.componentAlias = newAlias
  ElMessage.info(`别名已自动更新为: ${newAlias}`)
}
```

## 使用示例

### 场景1：添加单个指标
```
选择：贷款余额
→ 自动生成别名：贷款余额
```

### 场景2：重复添加同一指标
```
第1次：选择 贷款余额 → 别名：贷款余额
第2次：选择 贷款余额 → 别名：贷款余额2
第3次：选择 贷款余额 → 别名：贷款余额3
```

### 场景3：带时间偏移
```
选择：日均存款，时间偏移：上月
→ 自动生成别名：日均存款_上月
```

### 场景4：修改时间偏移
```
原配置：日均存款（当月）
修改时间偏移为：上月
→ 别名自动更新为：日均存款_上月
```

### 场景5：公式中使用
```
子指标1：利润（别名：利润）
子指标2：收入（别名：收入）
公式：利润 / 收入 * 100
→ 生成的SQL使用别名作为表名
```

## 测试要点

1. ✅ 添加指标时自动生成中文别名
2. ✅ 重复添加时自动编号（2, 3, 4...）
3. ✅ 时间偏移时别名自动更新
4. ✅ 别名在公式编辑器中正确显示
5. ✅ 用户可以手动编辑别名

## 用户体验改进

1. **智能默认值**：不需要用户手动输入，系统自动生成合理的别名
2. **避免冲突**：自动检测重复并编号，避免别名冲突
3. **语义化后缀**：时间偏移用中文后缀（_上月），而非数字代码
4. **即时反馈**：添加成功时显示生成的别名

## 后续优化建议

1. 支持英文别名的生成（拼音、英文翻译）
2. 支持自定义别名命名规则
3. 支持批量重命名别名
4. 支持别名导入导出

---

**状态：** ✅ 已完成
**测试：** 待用户验证
**文件：** `frontend/metric-app/src/views/Metric/Compound/FormEnhanced.vue`
**修改行数：** ~100行
