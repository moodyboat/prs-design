# 前端 isActive 字段修复清单

**创建时间**: 2026-03-10
**用户决策**: "is_active 字段没有用，用is_delete已经实现了同样的功能"
**待修复**: 20+ 处前端使用

---

## 📋 修复优先级分类

### 🔴 高优先级（立即修复）

#### 1. 列表页状态显示（5处）

| 文件 | 行号 | 当前代码 | 修复方案 |
|------|------|----------|----------|
| `FactTable/List.vue` | 30-31 | `row.isActive === 1` | ✅ 改为 `!row.isDeleted` |
| `Metric/Base/List.vue` | 88-89 | `row.isActive === 1` | ✅ 改为 `!row.isDeleted` |
| `Metric/Compound/List.vue` | 64-65 | `row.isActive === 1` | ✅ 改为 `!row.isDeleted` |
| `Script/List.vue` | 85-86 | `row.isActive === 1` | ✅ 改为 `!row.isDeleted` |
| `Dimension/Table/List.vue` | 311-312 | `previewData.isActive === 1` | ✅ 改为 `!previewData.isDeleted` |

**修复示例**:
```vue
<!-- ❌ 修改前 -->
<el-tag :type="row.isActive === 1 ? 'success' : 'danger'">
  {{ row.isActive === 1 ? '启用' : '停用' }}
</el-tag>

<!-- ✅ 修改后 -->
<el-tag :type="!row.isDeleted ? 'success' : 'danger'">
  {{ !row.isDeleted ? '启用' : '停用' }}
</el-tag>
```

#### 2. 表单字段（3处）

| 文件 | 行号 | 当前代码 | 修复方案 |
|------|------|----------|----------|
| `UniversalTableForm/index.vue` | 76-77 | `v-model="formData.isActive"` | ❌ 删除整个表单项 |
| `Metric/Base/Form.vue` | 82-83 | `v-model="formData.isActive"` | ❌ 删除整个表单项 |
| `Metric/Compound/FormEnhanced.vue` | 64-65 | `v-model="formData.isActive"` | ❌ 删除整个表单项 |

**说明**: 新增/编辑时不应允许用户手动修改状态，状态通过删除按钮控制

#### 3. 表单默认值（4处）

| 文件 | 行号 | 当前代码 | 修复方案 |
|------|------|----------|----------|
| `UniversalTableForm/index.vue` | 128, 275 | `isActive: 1` | ❌ 删除 |
| `Metric/Base/Form.vue` | 373 | `isActive: 1` | ❌ 删除 |
| `Metric/Compound/FormEnhanced.vue` | 304 | `isActive: 1,` | ❌ 删除 |
| `FactTable/components/FactTableForm.vue` | 37, 53, 61 | `isActive: 1` | ❌ 删除 |

---

### 🟡 中优先级（建议修复）

#### 4. 过滤逻辑（2处）

| 文件 | 行号 | 当前代码 | 修复方案 |
|------|------|----------|----------|
| `FactFieldForm.vue` | 287 | `dim.isActive === 1` | ✅ 改为 `!dim.isDeleted` |
| `stores/dimension.js` | - | `isActive === 1` | ✅ 改为 `!isDeleted` |

---

## 🎯 统一修复方案

### 方案 A: 使用逻辑非运算符（推荐）

```vue
<!-- 状态显示 -->
<el-tag :type="!row.isDeleted ? 'success' : 'info'">
  {{ !row.isDeleted ? '正常' : '已删除' }}
</el-tag>

<!-- 过滤列表 -->
const activeItems = items.filter(item => !item.isDeleted)
```

**优点**:
- 代码简洁
- 逻辑清晰（!isDeleted = 正常）
- 无需修改后端

### 方案 B: 使用 statusName 字段（如果有）

```vue
<el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">
  {{ row.statusName || '未知状态' }}
</el-tag>
```

**优点**:
- 更语义化
- 支持国际化
- 后端统一处理

**缺点**:
- 需要后端 VO 提供 statusName 字段

---

## 📝 修复步骤

### 第一步：修改状态显示（5个文件，10分钟）

```bash
# 1. FactTable/List.vue
# 2. Metric/Base/List.vue
# 3. Metric/Compound/List.vue
# 4. Script/List.vue
# 5. Dimension/Table/List.vue
```

### 第二步：删除表单字段（3个文件，5分钟）

```bash
# 删除表单中的 isActive 输入框
# 删除 formData 中的 isActive 默认值
```

### 第三步：修改过滤逻辑（2个文件，5分钟）

```bash
# 1. FactFieldForm.vue
# 2. stores/dimension.js
```

### 第四步：验证功能（10分钟）

```bash
# 1. 列表页：确认"启用"状态正确显示
# 2. 编辑页：确认没有 isActive 输入框
# 3. 删除功能：确认删除后记录不再显示
```

---

## ⚠️ 注意事项

### 不需要修改的地方

1. **后端 Entity**: 等待用户确认 isActive 重构方案
2. **API 响应**: 如果后端返回 `statusName`，优先使用
3. **删除按钮**: 已经使用 `isDeleted`，无需修改

### 需要确认的问题

1. ❓ "启用" vs "停用" vs "正常" vs "已删除" - 统一用词
2. ❓ 是否需要保留"软删除"功能（isDeleted=1 的记录可恢复）
3. ❓ 列表查询是否需要显示"已删除"记录（建议不显示）

---

## ✅ 验证清单

修复完成后，请验证：

- [ ] 所有列表页状态正确显示（未删除=启用）
- [ ] 所有表单没有 isActive 输入框
- [ ] 删除操作正确设置 isDeleted=1
- [ ] 列表查询过滤掉 isDeleted=1 的记录
- [ ] 控制台无错误信息

---

**预计工作量**: 30 分钟
**影响范围**: 20+ 个前端文件
**风险等级**: 低（前端修改，后端不变）

**需要用户确认**: 是否立即开始修复？
