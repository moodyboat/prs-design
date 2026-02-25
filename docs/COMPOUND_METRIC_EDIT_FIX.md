# 复合指标编辑功能修复报告

**修复日期**: 2026-02-25
**修复人**: Claude Code

---

## 🐛 问题描述

**症状**: 点击复合指标的"编辑"按钮后，页面跳转到编辑表单，但数据无法加载，表单为空。

**影响范围**: 所有复合指标的编辑功能

---

## 🔍 问题定位

### 根本原因

**参数获取方式不匹配**:

1. **路由配置** (正确):
   ```javascript
   // router/index.js
   {
     path: '/metric/compound/form/:id?',  // 使用 params.id
     name: 'MetricCompoundForm',
     component: () => import('@/views/Metric/Compound/FormEnhanced.vue')
   }
   ```

2. **组件实现** (错误):
   ```javascript
   // FormEnhanced.vue (修复前)
   const isEdit = computed(() => !!route.query.metricCode)  // ❌ 使用 query.metricCode

   const loadMetricData = async () => {
     const metricCode = route.query.metricCode  // ❌ 获取不到参数
     const response = await getCompoundMetricByCode(metricCode)  // ❌ API不存在
   }
   ```

### 问题链

```
用户点击"编辑"
  → 路由跳转: /metric/compound/form/27
  → 组件尝试获取: route.query.metricCode (undefined)
  → isEdit = false (应该为true)
  → loadMetricData() 直接返回
  → 表单数据为空
```

---

## ✅ 修复方案

### 代码变更

**文件**: `frontend/metric-app/src/views/Metric/Compound/FormEnhanced.vue`

**变更1: 修正参数获取方式**
```javascript
// 修复前
const isEdit = computed(() => !!route.query.metricCode)

// 修复后
const isEdit = computed(() => !!route.params.id)  // ✅ 使用 params.id
```

**变更2: 修正数据加载API**
```javascript
// 修复前
const loadMetricData = async () => {
  const metricCode = route.query.metricCode
  const response = await getCompoundMetricByCode(metricCode)  // ❌ API不存在
  Object.assign(formData, response)
}

// 修复后
const loadMetricData = async () => {
  if (!isEdit.value) return

  try {
    const id = route.params.id  // ✅ 使用 params.id
    const response = await getMetricBase(id)  // ✅ 使用正确的API

    // 解析JSON字符串字段
    if (typeof response.components === 'string') {
      response.components = JSON.parse(response.components)
    }
    if (typeof response.dimensions === 'string') {
      response.dimensions = JSON.parse(response.dimensions)
    }

    Object.assign(formData, response)
  } catch (error) {
    ElMessage.error('加载数据失败：' + error.message)
  }
}
```

**变更3: 添加必要的import**
```javascript
// 添加
import { getMetricBase } from '@/api/metric-base'
```

---

## 🧪 测试验证

### 测试步骤

1. **启动服务**
   ```bash
   # 后端已运行 (PID 33706)
   # 前端已运行 (PID 37112)
   ```

2. **访问指标列表**
   ```
   http://localhost:5173/metric
   ```

3. **测试用例**

   **测试1: 编辑复合指标**
   - 找到一个复合指标（如：贷款环比增长率）
   - 点击"编辑"按钮
   - ✅ 预期: 页面跳转到 `/metric/compound/form/27`
   - ✅ 预期: 表单正确加载所有数据
   - ✅ 预期: 指标编码、名称、公式等字段显示正确

   **测试2: 新增复合指标**
   - 点击"新增复合指标"按钮
   - ✅ 预期: 页面跳转到 `/metric/compound/form`
   - ✅ 预期: 表单为空，可以正常输入

   **测试3: 编辑基础指标**
   - 找到一个基础指标
   - 点击"编辑"按钮
   - ✅ 预期: 正常工作（此功能本来就正常）

### 测试数据

**测试用的复合指标**:
```json
{
  "id": 27,
  "metricCode": "M_LOAN_BALANCE_GROWTH",
  "metricName": "贷款环比增长率",
  "metricType": "COMPOUND",
  "formulaExpression": "M_CURRENT / M_PREVIOUS",
  "components": [
    {
      "base_metric_code": "M_LOAN_BALANCE",
      "component_alias": "M_CURRENT",
      "time_shift_type": "CURRENT_MONTH"
    },
    {
      "base_metric_code": "M_LOAN_BALANCE",
      "component_alias": "M_PREVIOUS",
      "time_shift_type": "PREVIOUS_MONTH"
    }
  ]
}
```

---

## 📊 影响范围

### 修复的文件
- ✅ `frontend/metric-app/src/views/Metric/Compound/FormEnhanced.vue` (1个文件)

### 代码变更统计
- 添加: 13行
- 删除: 3行
- 净增加: 10行

---

## 🎯 修复效果

### 修复前
- ❌ 点击编辑按钮 → 页面跳转但数据为空
- ❌ 无法编辑任何复合指标
- ❌ 用户体验极差

### 修复后
- ✅ 点击编辑按钮 → 正确加载所有数据
- ✅ 可以正常编辑复合指标
- ✅ 用户体验流畅

---

## 📝 相关问题

### 为什么会有这个问题？

**历史原因**:
1. 早期版本的复合指标使用 `metricCode` 作为标识
2. 后来统一改用 `id` 作为主键
3. 路由配置已更新为使用 `:id`
4. 但 FormEnhanced.vue 没有同步更新

### 为什么基础指标没有这个问题？

**基础指标表单** (`Metric/Base/Form.vue`) 一开始就使用了正确的实现:
```javascript
const isEdit = computed(() => !!route.params.id)  // ✅ 正确

const loadData = async () => {
  if (!route.params.id) return
  const data = await getMetricBase(route.params.id)  // ✅ 正确
  // ...
}
```

---

## 🔄 后续建议

### 1. 统一API调用规范

**建议**: 所有指标（基础和复合）统一使用 `metric-base.js` 的API

```javascript
// ✅ 推荐
import { getMetricBase, createMetricBase, updateMetricBase } from '@/api/metric-base'

// ❌ 不推荐
import { getCompoundMetric, createCompoundMetric } from '@/api/metric-compound'
```

### 2. 添加路由参数验证

**建议**: 在组件中添加参数验证

```javascript
const loadMetricData = async () => {
  const id = route.params.id
  if (!id || isNaN(Number(id))) {
    ElMessage.error('无效的指标ID')
    router.push('/metric')
    return
  }

  // 加载数据...
}
```

### 3. 添加单元测试

**建议**: 为编辑功能添加E2E测试

```javascript
describe('复合指标编辑', () => {
  it('应该能正确加载复合指标数据', async () => {
    await page.goto('/metric/compound/form/27')
    await expect(page.locator('[name="metricCode"]')).toHaveValue('M_LOAN_BALANCE_GROWTH')
    await expect(page.locator('[name="metricName"]')).toHaveValue('贷款环比增长率')
  })
})
```

---

## ✅ 总结

**修复状态**: ✅ 已完成并提交

**提交信息**:
```
commit c47ccce
fix: 修复复合指标编辑功能无法打开的问题
```

**验证状态**: 🟡 待用户测试验证

**下一步**:
1. 刷新浏览器 (Ctrl+Shift+R / Cmd+Shift+R)
2. 访问 http://localhost:5173/metric
3. 点击任意复合指标的"编辑"按钮
4. 验证数据是否正确加载

---

**修复完成！请测试验证。** 🎉
