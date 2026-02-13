# 穿透式监管平台前端 - 设计系统迁移指南

## 目录

1. [设计系统概述](#设计系统概述)
2. [文件结构](#文件结构)
3. [设计Token使用](#设计token使用)
4. [组件样式迁移](#组件样式迁移)
5. [迁移示例](#迁移示例)
6. [最佳实践](#最佳实践)
7. [常见问题](#常见问题)

---

## 设计系统概述

设计系统提供了一套统一的设计规范和可复用的样式组件，包括：

- **设计Token**：统一的颜色、字体、间距、圆角等变量
- **组件样式**：预定义的统计卡片、工具栏、表格、图表等组件样式
- **工具类**：原子化的CSS工具类，快速构建布局
- **响应式系统**：统一的断点和响应式Mixin

---

## 文件结构

```
src/assets/styles/
├── design-system/
│   ├── _variables.scss      # 设计Token变量
│   ├── _mixins.scss          # 通用Mixins
│   └── _animations.scss      # 动画效果
│
├── components/
│   ├── _stat-card.scss       # 统计卡片样式
│   ├── _card.scss            # 卡片样式
│   ├── _toolbar.scss         # 工具栏样式
│   ├── _table.scss           # 表格样式
│   └── _chart.scss           # 图表样式
│
├── element-plus/
│   └── theme.scss            # Element Plus主题定制
│
├── main.scss                  # 原有全局样式（保留）
└── design-system.scss         # 设计系统入口（新增）
```

---

## 设计Token使用

### 颜色变量

```scss
// 主色
$color-primary: #409eff;

// 中性色
$color-white: #ffffff;
$color-gray-1: #f5f7fa;
$color-gray-2: #e4e7ed;
$color-gray-6: #909399;
$color-gray-8: #303133;

// 文字颜色
$text-color-primary: #303133;
$text-color-regular: #606266;
$text-color-secondary: #909399;

// 功能色
$color-success: #67c23a;
$color-warning: #e6a23c;
$color-danger: #f56c6c;

// 渐变色
$gradient-blue: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
$gradient-cyan: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
$gradient-green: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
// ... 等8种渐变
```

### 字体变量

```scss
$font-size-extra-large: 24px;  // 页面主标题、统计数值
$font-size-large: 20px;        // 卡片标题
$font-size-medium: 18px;       // 子标题
$font-size-base: 14px;         // 正文、按钮
$font-size-small: 13px;        // 辅助信息
$font-size-extra-small: 12px;  // 提示文字
```

### 间距变量

```scss
$space-1: 4px;
$space-2: 8px;
$space-3: 12px;
$space-4: 16px;
$space-5: 20px;
$space-6: 24px;
```

### 响应式断点

```scss
$breakpoint-xs: 480px;   // 超小屏手机
$breakpoint-sm: 576px;   // 小屏手机
$breakpoint-md: 768px;   // 平板
$breakpoint-lg: 992px;   // 小屏桌面
$breakpoint-xl: 1200px;  // 桌面
```

---

## 组件样式迁移

### 1. 统计卡片 (Stat Card)

#### 使用预定义类

```vue
<template>
  <el-card class="stat-card" shadow="hover">
    <div class="stat-content">
      <div class="stat-icon gradient-blue">
        <el-icon :size="24"><OfficeBuilding /></el-icon>
      </div>
      <div class="stat-info">
        <div class="stat-value">234</div>
        <div class="stat-label">监管企业</div>
      </div>
    </div>
  </el-card>
</template>

<style scoped lang="scss">
@use '@/styles/design-system' as *;
// 无需额外样式，直接使用预定义类
</style>
```

#### 可用的渐变类

- `gradient-blue`
- `gradient-purple`
- `gradient-pink`
- `gradient-orange`
- `gradient-cyan`
- `gradient-green`
- `gradient-yellow`
- `gradient-red`

#### 响应式网格布局

```vue
<template>
  <div class="stat-grid grid-4">
    <el-card class="stat-card">...</el-card>
    <el-card class="stat-card">...</el-card>
    <el-card class="stat-card">...</el-card>
    <el-card class="stat-card">...</el-card>
  </div>
</template>
```

**可用网格类：**
- `stat-grid grid-2` - 2列网格
- `stat-grid grid-3` - 3列网格
- `stat-grid grid-4` - 4列网格
- `stat-grid grid-auto` - 自适应网格

### 2. 工具栏 (Toolbar)

#### 基础工具栏

```vue
<template>
  <div class="toolbar">
    <div class="toolbar-left">
      <h3 class="toolbar-title">数据管理</h3>
    </div>
    <div class="toolbar-right">
      <el-input v-model="searchText" placeholder="搜索" />
      <el-button type="primary">查询</el-button>
      <el-button>重置</el-button>
    </div>
  </div>
</template>
```

#### 搜索栏（带筛选器）

```vue
<template>
  <div class="search-bar">
    <div class="search-item">
      <span class="search-label">企业名称</span>
      <el-input v-model="queryParams.companyName" placeholder="请输入企业名称" />
    </div>
    <div class="search-item">
      <span class="search-label">状态</span>
      <el-select v-model="queryParams.status" placeholder="请选择状态">
        <el-option label="全部" value="" />
        <el-option label="正常" value="normal" />
        <el-option label="异常" value="abnormal" />
      </el-select>
    </div>
    <div class="search-item">
      <span class="search-label">日期范围</span>
      <el-date-picker v-model="queryParams.dateRange" type="daterange" />
    </div>
    <div class="search-actions">
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>
  </div>
</template>
```

### 3. 表格 (Table)

#### 表格容器

```vue
<template>
  <div class="table-container">
    <div class="table-wrapper">
      <el-table :data="tableData">
        <el-table-column prop="name" label="企业名称" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <span class="table-status-badge" :class="`status-${row.statusClass}`">
              <span class="status-dot"></span>
              {{ row.status }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <div class="table-actions-cell">
              <span class="action-button primary" @click="handleView(row)">查看</span>
              <span class="action-button warning" @click="handleEdit(row)">编辑</span>
              <span class="action-button danger" @click="handleDelete(row)">删除</span>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="table-pagination">
      <div class="pagination-info">共 {{ total }} 条数据</div>
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
      />
    </div>
  </div>
</template>
```

#### 状态徽章类

- `status-success` - 成功状态（绿色）
- `status-warning` - 警告状态（橙色）
- `status-danger` - 危险状态（红色）
- `status-info` - 信息状态（灰色）
- `status-primary` - 主要状态（蓝色）

### 4. 卡片 (Card)

#### 内容卡片

```vue
<template>
  <div class="content-card">
    <div class="card-header">
      <h3 class="card-title">卡片标题</h3>
      <div class="card-actions">
        <el-button link>刷新</el-button>
        <el-button link>更多</el-button>
      </div>
    </div>
    <div class="card-body">
      <!-- 卡片内容 -->
    </div>
    <div class="card-footer">
      <span>更新时间: 2024-01-01</span>
      <el-button link>查看详情</el-button>
    </div>
  </div>
</template>
```

#### 图标卡片

```vue
<template>
  <div class="icon-card gradient-blue">
    <div class="icon-card-icon">
      <el-icon :size="36"><Document /></el-icon>
    </div>
    <div class="icon-card-title">文档管理</div>
    <div class="icon-card-description">管理和查看所有文档</div>
  </div>
</template>
```

### 5. 图表 (Chart)

#### 图表卡片

```vue
<template>
  <div class="chart-card">
    <div class="chart-card-header">
      <h3 class="chart-card-title">数据趋势</h3>
      <div class="chart-card-actions">
        <el-button link>导出</el-button>
      </div>
    </div>
    <div class="chart-card-body">
      <div ref="chartRef" style="width: 100%; height: 100%;"></div>
    </div>
  </div>
</template>
```

---

## 迁移示例

### 示例1：统计卡片迁移

#### 迁移前（内联样式）

```vue
<template>
  <el-card shadow="hover">
    <div class="stat-item">
      <div class="stat-icon" :style="{ background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' }">
        <el-icon :size="24" color="#fff"><OfficeBuilding /></el-icon>
      </div>
      <div class="stat-info">
        <div class="stat-value" :style="{ fontSize: '24px', fontWeight: 'bold', color: '#333' }">
          234
        </div>
        <div class="stat-title" :style="{ fontSize: '14px', color: '#909399' }">
          监管企业
        </div>
      </div>
    </div>
  </el-card>
</template>

<style scoped lang="scss">
.stat-item {
  display: flex;
  align-items: center;

  .stat-icon {
    width: 60px;
    height: 60px;
    border-radius: 8px;
    margin-right: 16px;
  }

  .stat-value {
    margin-bottom: 8px;
  }
}
</style>
```

#### 迁移后（使用设计系统）

```vue
<template>
  <el-card class="stat-card" shadow="hover">
    <div class="stat-content">
      <div class="stat-icon gradient-blue">
        <el-icon :size="24" color="#fff"><OfficeBuilding /></el-icon>
      </div>
      <div class="stat-info">
        <div class="stat-value">234</div>
        <div class="stat-label">监管企业</div>
      </div>
    </div>
  </el-card>
</template>

<style scoped lang="scss">
@use '@/styles/design-system' as *;
// 使用预定义的 stat-card 类，无需额外样式
</style>
```

**改进点：**
1. ✅ 移除了所有内联样式
2. ✅ 使用统一的 `stat-card` 类
3. ✅ 使用 `gradient-blue` 类替代内联渐变
4. ✅ 移除了自定义样式代码
5. ✅ 自动响应式支持

### 示例2：工具栏迁移

#### 迁移前

```vue
<template>
  <div class="search-box">
    <el-input v-model="searchKey" placeholder="请输入关键词" style="width: 200px; margin-right: 12px;" />
    <el-select v-model="status" placeholder="状态" style="width: 160px; margin-right: 12px;">
      <el-option label="全部" value="" />
      <el-option label="正常" value="1" />
    </el-select>
    <el-button type="primary" style="margin-right: 8px;">查询</el-button>
    <el-button>重置</el-button>
  </div>
</template>

<style scoped lang="scss">
.search-box {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
}
</style>
```

#### 迁移后

```vue
<template>
  <div class="search-bar">
    <div class="search-item">
      <span class="search-label">关键词</span>
      <el-input v-model="searchKey" placeholder="请输入关键词" />
    </div>
    <div class="search-item">
      <span class="search-label">状态</span>
      <el-select v-model="status" placeholder="状态">
        <el-option label="全部" value="" />
        <el-option label="正常" value="1" />
      </el-select>
    </div>
    <div class="search-actions">
      <el-button type="primary">查询</el-button>
      <el-button>重置</el-button>
    </div>
  </div>
</template>

<style scoped lang="scss">
@use '@/styles/design-system' as *;
// 使用预定义的 search-bar 类
</style>
```

### 示例3：工具类使用

#### 迁移前

```vue
<template>
  <div class="header">
    <h2 style="font-size: 24px; font-weight: bold; color: #303133;">页面标题</h2>
    <div style="display: flex; align-items: center; gap: 16px;">
      <el-button>按钮1</el-button>
      <el-button>按钮2</el-button>
    </div>
  </div>
</template>

<style scoped lang="scss">
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  margin-bottom: 20px;
}
</style>
```

#### 迁移后

```vue
<template>
  <div class="flex justify-between items-center py-5 mb-5">
    <h2 class="text-xl font-semibold text-primary">页面标题</h2>
    <div class="flex items-center gap-4">
      <el-button>按钮1</el-button>
      <el-button>按钮2</el-button>
    </div>
  </div>
</template>

<style scoped lang="scss">
@use '@/styles/design-system' as *;
// 使用工具类，无需自定义样式
</style>
```

---

## 最佳实践

### 1. 导入设计系统

在组件的 `<style>` 块中导入设计系统：

```scss
<style scoped lang="scss">
@use '@/styles/design-system' as *;

// 现在可以使用所有变量和Mixin
.my-component {
  padding: $space-4;
  color: $text-color-primary;
  font-size: $font-size-base;

  @include respond-to($breakpoint-md) {
    padding: $space-3;
  }
}
</style>
```

### 2. 使用工具类优先

对于简单的样式，优先使用工具类而不是编写自定义CSS：

```vue
<!-- 好的做法：使用工具类 -->
<div class="flex items-center gap-4 p-4 bg-white rounded-lg shadow">
  内容
</div>

<!-- 避免：自定义样式 -->
<div class="custom-container">
  内容
</div>

<style scoped lang="scss">
.custom-container {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}
</style>
```

### 3. 响应式设计

使用响应式Mixin而不是硬编码媒体查询：

```scss
// 好的做法
.container {
  @include respond-to($breakpoint-md) {
    flex-direction: column;
  }
}

// 避免
.container {
  @media (max-width: 768px) {
    flex-direction: column;
  }
}
```

### 4. 渐变色使用

使用预定义的渐变类而不是内联样式：

```vue
<!-- 好的做法 -->
<div class="stat-icon gradient-blue">
  <el-icon><User /></el-icon>
</div>

<!-- 避免 -->
<div class="stat-icon" :style="{ background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' }">
  <el-icon><User /></el-icon>
</div>
```

### 5. 组件组合

组合使用预定义组件样式：

```vue
<template>
  <!-- 统计卡片网格 -->
  <div class="stat-grid grid-4 gap-5">
    <el-card class="stat-card">
      <div class="stat-content">
        <div class="stat-icon gradient-blue">...</div>
        <div class="stat-info">...</div>
      </div>
    </el-card>
  </div>

  <!-- 卡片网格 -->
  <div class="card-grid grid-3 gap-5">
    <div class="content-card">...</div>
    <div class="content-card">...</div>
    <div class="content-card">...</div>
  </div>
</template>
```

---

## 常见问题

### Q1: 如何覆盖预定义的样式？

使用 `@use` 导入后，可以覆盖变量：

```scss
<style scoped lang="scss">
@use '@/styles/design-system' as *;

.stat-card {
  // 自定义间距
  padding: $space-6;

  // 自定义背景
  background: linear-gradient(135deg, #custom1 0%, #custom2 100%);
}
</style>
```

### Q2: 响应式断点何时使用？

```scss
// 移动端优先
.container {
  // 默认样式（移动端）
  padding: $space-3;

  // 平板及以上
  @include respond-from($breakpoint-md) {
    padding: $space-5;
  }
}

// 桌面端优先
.container {
  // 默认样式（桌面端）
  display: grid;
  grid-template-columns: repeat(4, 1fr);

  // 平板及以下
  @include respond-to($breakpoint-md) {
    grid-template-columns: repeat(2, 1fr);
  }

  // 手机
  @include respond-to($breakpoint-sm) {
    grid-template-columns: 1fr;
  }
}
```

### Q3: 如何添加新的渐变色？

在 `_variables.scss` 中添加：

```scss
$gradient-custom: linear-gradient(135deg, #color1 0%, #color2 100%);
```

在组件中就可以使用：

```vue
<div class="gradient-custom">...</div>
```

或者在 `_stat-card.scss` 中添加对应的类。

### Q4: 工具类不够用怎么办？

可以扩展工具类或编写自定义样式：

```vue
<template>
  <div class="custom-layout">
    内容
  </div>
</template>

<style scoped lang="scss">
@use '@/styles/design-system' as *;

.custom-layout {
  @include flex-between;
  padding: $space-5;
  background: $color-white;
  border-radius: $border-radius-large;

  // 添加自定义样式
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
</style>
```

### Q5: 如何保证迁移后的样式一致性？

1. **使用预定义类**：优先使用 `stat-card`、`toolbar`、`search-bar` 等预定义类
2. **使用变量**：颜色、字体、间距必须使用变量
3. **使用工具类**：简单的布局使用工具类
4. **响应式**：使用统一的断点Mixin
5. **测试**：在每个断点测试页面效果

---

## 迁移检查清单

迁移每个页面时，确保完成以下任务：

- [ ] 移除所有内联 `:style` 绑定
- [ ] 替换硬编码颜色为 `$color-*` 变量
- [ ] 替换硬编码字体为 `$font-size-*` 变量
- [ ] 替换硬编码间距为 `$space-*` 变量
- [ ] 使用预定义组件类（`stat-card`、`toolbar` 等）
- [ ] 使用工具类替代简单的自定义样式
- [ ] 使用响应式Mixin替代硬编码媒体查询
- [ ] 测试桌面端（1920x1080）
- [ ] 测试平板（768x1024）
- [ ] 测试手机（375x667）
- [ ] 验证所有交互功能正常

---

## 下一步

1. **阶段一**：设计系统基础文件 ✅ 已完成
2. **阶段二**：迁移核心页面（Layout、Dashboard、Login等）
3. **阶段三**：迁移高优先级页面
4. **阶段四**：迁移剩余页面

开始迁移前，请确保：
- 已阅读本文档
- 理解设计Token的使用
- 熟悉预定义组件类
- 准备好测试环境

祝迁移顺利！🎉
