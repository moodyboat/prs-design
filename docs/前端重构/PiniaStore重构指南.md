# 前端组件解耦重构指南

## 概述

本文档说明如何使用Pinia Store对前端组件进行解耦，减少props传递和重复的数据获取逻辑。

---

## 📊 问题分析

### 改进前的问题

1. **Props传递链过长**
   ```vue
   <!-- 父组件 -->
   <template>
     <ChildA :metrics="metrics" :dimensions="dimensions" />
   </template>

   <!-- 子组件A -->
   <template>
     <ChildB :metrics="metrics" :dimensions="dimensions" />
   </template>

   <!-- 子组件B -->
   <template>
     <ChildC :metrics="metrics" />
   </template>
   ```

2. **重复的数据获取**
   ```javascript
   // 每个组件都重复获取相同数据
   const metrics = ref([])
   onMounted(async () => {
     const response = await listMetricBase()
     metrics.value = response.records
   })
   ```

3. **状态分散**
   - loading状态分散在各组件
   - 错误处理逻辑重复
   - 难以实现全局状态管理

---

## ✅ 改进方案

### 使用Pinia Store

```vue
<!-- 改进后 - 直接使用Store -->
<script setup>
import { useMetrics } from '@/composables/useStores'

const { metricList, loading, error } = useMetrics()

// 自动加载，无需手动请求
onMounted(() => {
  useMetrics().loadMetricList()
})
</script>

<template>
  <div>
    <!-- 直接使用，无需props -->
    <div v-if="loading">加载中...</div>
    <div v-for="metric in metricList" :key="metric.id">
      {{ metric.metricName }}
    </div>
  </div>
</template>
```

---

## 🏗️ Store架构

### Store模块划分

```
stores/
├── config.js        # 系统配置（聚合函数、数据类型等）
├── styleConfig.js   # 样式配置
├── user.js          # 用户状态
├── metric.js        # 指标数据缓存
├── dimension.js     # 维度数据缓存
├── app.js           # 应用全局状态
└── index.js         # 统一导出
```

### Store职责划分

| Store | 职责 | 缓存策略 |
|-------|------|----------|
| **config** | 系统配置数据 | 静态配置，降级策略 |
| **styleConfig** | 动态样式配置 | 带降级，失败使用默认 |
| **user** | 当前用户信息 | 无缓存，实时 |
| **metric** | 指标列表和详情 | 5分钟缓存 |
| **dimension** | 维度表和字段 | 5分钟缓存 |
| **app** | UI状态（loading等） | 无缓存 |

---

## 📖 使用指南

### 1. 在组件中使用Store

#### 方式A: 直接使用Store（推荐）

```vue
<script setup>
import { useMetricStore } from '@/stores/metric'

const metricStore = useMetricStore()
const { metricList, loading } = storeToRefs(metricStore)

// 加载数据
await metricStore.loadMetricList()
</script>
```

#### 方式B: 使用Composable（简化）

```vue
<script setup>
import { useMetrics } from '@/composables/useStores'

const { metricList, loading, loadMetricList } = useMetrics()

// 加载数据
await loadMetricList()
</script>
```

### 2. 常用Store方法

#### useMetrics - 指标数据

```javascript
const {
  metricList,      // 指标列表
  baseMetrics,     // 基础指标
  compoundMetrics, // 复合指标
  loading,         // 加载状态
  loadMetricList,  // 加载列表（带缓存）
  getMetricByCodeWithCache,  // 获取详情（带缓存）
  generateSqlWithCache,      // 生成SQL（带缓存）
  clearCache       // 清除缓存
} = useMetrics()
```

#### useDimensions - 维度数据

```javascript
const {
  dimensionTables,  // 维度表列表
  activeTables,     // 启用的维度表
  loading,
  loadDimensionTables,
  getDimensionTableByCodeWithCache,
  getDimensionFieldsWithCache,
  clearCache
} = useDimensions()
```

#### useAppState - 应用状态

```javascript
const {
  isLoading,       // 页面loading
  globalLoading,   // 全局loading
  sidebarCollapsed,// 侧边栏状态
  breadcrumb,      // 面包屑
  pageTitle,       // 页面标题
  setGlobalLoading,
  setPageTitle,
  toggleSidebar
} = useAppState()
```

#### useUser - 用户信息

```javascript
const {
  username,        // 用户名
  displayName,     // 显示名称
  isAuthenticated,  // 是否已登录
  hasPermission,   // 权限检查
  logout
} = useUser()
```

---

## 🔄 组件重构示例

### 场景1: 指标列表组件重构

#### 改进前 ❌

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { listMetricBase } from '@/api/metric-base'

const metrics = ref([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const response = await listMetricBase({ current: 1, size: 10 })
    metrics.value = response.records
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div>
    <div v-if="loading">加载中...</div>
    <div v-for="metric in metrics" :key="metric.id">
      {{ metric.metricName }}
    </div>
  </div>
</template>
```

#### 改进后 ✅

```vue
<script setup>
import { onMounted } from 'vue'
import { useMetrics } from '@/composables/useStores'

const { metricList, loading, loadMetricList } = useMetrics()

onMounted(async () => {
  await loadMetricList()
})
</script>

<template>
  <div>
    <div v-if="loading">加载中...</div>
    <div v-for="metric in metricList" :key="metric.id">
      {{ metric.metricName }}
    </div>
  </div>
</template>
```

**改进点**:
- ✅ 移除本地状态管理
- ✅ 自动缓存，5分钟内不重复请求
- ✅ 错误处理统一在Store中
- ✅ 减少代码量

---

### 场景2: 跨组件状态共享

#### 改进前 ❌

```vue
<!-- 父组件 -->
<script setup>
import { ref } from 'vue'

const selectedMetrics = ref([])
const updateSelection = (metrics) => {
  selectedMetrics.value = metrics
}
</script>

<template>
  <MetricSelector @update="updateSelection" />
  <MetricComparison :metrics="selectedMetrics" />
</template>
```

#### 改进后 ✅

```vue
<!-- 父组件 -->
<template>
  <MetricSelector />
  <MetricComparison />
</template>

<!-- MetricSelector.vue -->
<script setup>
import { useMetrics } from '@/composables/useStores'

const { selectedMetrics } = useMetrics()
</script>

<!-- MetricComparison.vue -->
<script setup>
import { useMetrics } from '@/composables/useStores'

const { selectedMetrics } = useMetrics()
</script>
```

**改进点**:
- ✅ 无需props传递
- ✅ 状态自动同步
- ✅ 组件解耦，可独立使用

---

## 🎯 最佳实践

### 1. 数据获取时机

```javascript
// ✅ 推荐：在App.vue或路由守卫中预加载
// router/index.js
router.beforeEach(async (to) => {
  const configStore = useConfigStore()
  await configStore.loadConfigs()
})

// ✅ 或在组件onMounted中按需加载
onMounted(async () => {
  await loadMetricList()
})

// ❌ 避免：在setup中直接await（阻塞渲染）
const data = await loadData() // 阻塞组件渲染
```

### 2. 缓存管理

```javascript
// ✅ 主动刷新
await metricStore.refresh()

// ✅ 清除缓存
metricStore.clearCache()

// ✅ 清除特定缓存
metricStore.clearSqlCache('METRIC_CODE')

// ❌ 避免频繁清除缓存
```

### 3. 错误处理

```javascript
// ✅ Store中统一处理
try {
  await loadMetricList()
} catch (err) {
  // Store已处理错误，组件无需关心
  ElMessage.error('加载失败')
}

// ❌ 避免在每个组件中重复处理错误
```

---

## 📋 重构检查清单

在重构组件时，确认以下检查项：

### 组件级别
- [ ] 移除本地数据状态（用Store替代）
- [ ] 移除重复的API调用
- [ ] 使用Composable简化Store访问
- [ ] 移除不必要的props传递

### 性能优化
- [ ] 利用Store缓存，减少重复请求
- [ ] 使用computed缓存计算结果
- [ ] 避免在模板中直接调用Store方法

### 代码质量
- [ ] 组件代码减少20%以上
- [ ] Props传递减少50%以上
- [ ] 状态管理逻辑集中到Store

---

## 🔧 常见问题

### Q1: Store缓存导致数据不同步？

**A**: 在数据更新后清除缓存

```javascript
// 更新指标后
await updateMetric(data)
metricStore.clearCache() // 清除缓存
metricStore.refresh()   // 重新加载
```

### Q2: 如何在组件外部使用Store？

**A**: 直接导入Store

```javascript
// utils/some-util.js
import { useMetricStore } from '@/stores/metric'

export async function getMetricName(code) {
  const store = useMetricStore()
  const metric = await store.getMetricByCodeWithCache(code)
  return metric.metricName
}
```

### Q3: Store数据丢失怎么办？

**A**: Store已实现降级策略

```javascript
// configStore有降级配置
// API失败时使用默认配置
```

---

## 📚 相关资源

- [Pinia官方文档](https://pinia.vuejs.org/)
- [Vue 3 Composition API](https://vuejs.org/api/composition-api-setup.html)
- [现有Store示例](../stores/)

---

**最后更新**: 2026-03-09
**维护人**: 开发团队
