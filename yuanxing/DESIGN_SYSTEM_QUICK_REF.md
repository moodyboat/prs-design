# 设计系统快速参考

## 颜色变量速查

```scss
// 主色
$color-primary: #409eff

// 文字色
$text-color-primary: #303133    // 主要文字
$text-color-regular: #606266    // 常规文字
$text-color-secondary: #909399  // 次要文字

// 功能色
$color-success: #67c23a
$color-warning: #e6a23c
$color-danger: #f56c6c

// 渐变（8种）
gradient-blue    // 蓝紫渐变
gradient-purple  // 紫粉渐变
gradient-pink    // 粉黄渐变
gradient-orange  // 橙粉渐变
gradient-cyan    // 青蓝渐变
gradient-green   // 绿青渐变
gradient-yellow  // 黄橙渐变
gradient-red     // 红橙渐变
```

## 字体大小

```scss
$font-size-extra-large: 24px  // 页面主标题、统计数值
$font-size-large: 20px        // 卡片标题
$font-size-medium: 18px       // 子标题
$font-size-base: 14px         // 正文、按钮
$font-size-small: 13px        // 辅助信息
$font-size-extra-small: 12px  // 提示文字
```

## 间距系统

```scss
$space-1: 4px
$space-2: 8px
$space-3: 12px
$space-4: 16px
$space-5: 20px
$space-6: 24px
```

## 响应式断点

```scss
$breakpoint-xs: 480px   // 超小屏手机
$breakpoint-sm: 576px   // 小屏手机
$breakpoint-md: 768px   // 平板
$breakpoint-lg: 992px   // 小屏桌面
$breakpoint-xl: 1200px  // 桌面

// Mixin
@include respond-to($breakpoint-md) { ... }
@include respond-from($breakpoint-lg) { ... }
```

## 常用组件类

### 统计卡片
```vue
<el-card class="stat-card">
  <div class="stat-content">
    <div class="stat-icon gradient-blue">
      <el-icon><IconName /></el-icon>
    </div>
    <div class="stat-info">
      <div class="stat-value">数值</div>
      <div class="stat-label">标签</div>
    </div>
  </div>
</el-card>

<!-- 网格布局 -->
<div class="stat-grid grid-4">
  <el-card class="stat-card">...</el-card>
</div>
```

### 工具栏
```vue
<div class="toolbar">
  <div class="toolbar-left">...</div>
  <div class="toolbar-right">...</div>
</div>

<!-- 搜索栏 -->
<div class="search-bar">
  <div class="search-item">...</div>
  <div class="search-actions">...</div>
</div>
```

### 表格
```vue
<div class="table-container">
  <div class="table-wrapper">
    <el-table>...</el-table>
  </div>
  <div class="table-pagination">...</div>
</div>
```

### 卡片
```vue
<div class="content-card">
  <div class="card-header">...</div>
  <div class="card-body">...</div>
  <div class="card-footer">...</div>
</div>

<div class="card-grid grid-3">
  <div class="content-card">...</div>
</div>
```

## 工具类速查

### 布局
```
flex, flex-center, flex-between, flex-start, flex-end
flex-1, flex-col, flex-wrap
grid, grid-cols-1, grid-cols-2, grid-cols-3, grid-cols-4
```

### 间距
```
m-0 到 m-10, mt-4, mb-4, mx-4, my-4
p-0 到 p-10, pt-4, pb-4, px-4, py-4
gap-1 到 gap-6
```

### 文字
```
text-left, text-center, text-right
text-primary, text-secondary, text-success, text-warning, text-danger
text-xs, text-sm, text-base, text-lg, text-xl
font-normal, font-medium, font-semibold, font-bold
ellipsis, ellipsis-2, ellipsis-3
```

### 颜色
```
bg-white, bg-primary, bg-success, bg-warning, bg-danger
text-white, text-primary, text-secondary
```

### 尺寸
```
w-full, h-full
w-screen, h-screen
```

### 圆角
```
rounded, rounded-sm, rounded-lg, rounded-xl, rounded-full
```

### 阴影
```
shadow, shadow-lg, shadow-light
```

### 其他
```
hidden, visible
relative, absolute, fixed
overflow-hidden, overflow-auto
cursor-pointer
transition, transition-fast
custom-scrollbar
```

## Mixins速查

```scss
// 响应式
@include respond-to($breakpoint-md) { ... }
@include respond-from($breakpoint-lg) { ... }
@include respond-between(768px, 1200px) { ... }

// Flex
@include flex-center
@include flex-between
@include flex-column

// 文字省略
@include text-ellipsis
@include text-ellipsis-multi(2)

// 滚动条
@include custom-scrollbar(6px, #f1f1f1, #c1c1c1)

// 卡片
@include card-base
@include card-hover-lift

// 清除浮动
@include clearfix
```

## 迁移步骤

1. 移除内联样式 `:style`
2. 替换颜色为 `$color-*`
3. 替换字体为 `$font-size-*`
4. 替换间距为 `$space-*`
5. 使用预定义组件类
6. 使用工具类
7. 使用响应式Mixin
8. 测试各断点

## 常用模式

### 统计卡片网格
```vue
<div class="stat-grid grid-4 gap-5">
  <el-card class="stat-card">
    <div class="stat-content">
      <div class="stat-icon gradient-blue">
        <el-icon><OfficeBuilding /></el-icon>
      </div>
      <div class="stat-info">
        <div class="stat-value">234</div>
        <div class="stat-label">监管企业</div>
      </div>
    </div>
  </el-card>
</div>
```

### 搜索工具栏
```vue
<div class="search-bar">
  <div class="search-item">
    <span class="search-label">关键词</span>
    <el-input v-model="keyword" />
  </div>
  <div class="search-actions">
    <el-button type="primary">查询</el-button>
    <el-button>重置</el-button>
  </div>
</div>
```

### 表格容器
```vue
<div class="table-container">
  <div class="table-wrapper">
    <el-table :data="tableData">...</el-table>
  </div>
  <div class="table-pagination">
    <el-pagination ... />
  </div>
</div>
```

### 工具类布局
```vue
<div class="flex justify-between items-center py-5 mb-5">
  <h2 class="text-xl font-semibold text-primary">标题</h2>
  <div class="flex gap-3">
    <el-button>按钮1</el-button>
    <el-button>按钮2</el-button>
  </div>
</div>
```
