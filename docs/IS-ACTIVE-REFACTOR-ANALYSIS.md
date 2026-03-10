# isActive 字段重构分析报告

**分析时间**: 2026-03-10
**用户反馈**: "is_active 字段没有用，用is_delete已经实现了同样的功能"
**分析范围**: 前端 Vue 组件 + 后端 Entity 类
**发现问题**: 32 个位置使用了 isActive 字段

---

## 📋 核心发现

### 数据库现状

根据 `src/test/resources/schema.sql` 分析，数据库表中**同时存在**两个字段：

```sql
CREATE TABLE metric_base_info (
    ...
    is_active INT DEFAULT 1,      -- 启用状态：1=启用，0=停用
    ...
    is_deleted INT DEFAULT 0      -- 逻辑删除：0=正常，1=已删除
);
```

### 功能重复性分析

| 场景 | is_active | is_deleted |
|------|-----------|------------|
| **记录可见** | is_active = 1 | is_deleted = 0 |
| **记录不可见** | is_active = 0 | is_deleted = 1 |
| **功能语义** | 业务启用/停用 | 逻辑删除标记 |
| **MyBatis-Plus支持** | 需手动过滤 | @TableLogic 自动过滤 |

**结论**: 用户反馈正确 - `is_deleted` 已实现 `is_active` 的功能，且 MyBatis-Plus 原生支持 `@TableLogic`，无需维护两个状态字段。

---

## 🔍 详细问题清单

### 后端 Entity 类（12 个文件）

所有这些 Entity 都有 `isActive` 字段：

| 文件 | 行号 | 字段定义 | 建议 |
|------|------|----------|------|
| `MetricBaseInfo.java` | 25 | `private Integer isActive;` | ❌ 删除，使用 BaseEntity.isDeleted |
| `DataSourceConfig.java` | 42 | `private Integer isActive;` | ❌ 删除，使用 BaseEntity.isDeleted |
| `DataTableDef.java` | - | `private Integer isActive;` | ❌ 删除，使用 BaseEntity.isDeleted |
| `DataFieldDef.java` | - | `private Integer isActive;` | ❌ 删除，使用 BaseEntity.isDeleted |
| `MetricScript.java` | - | `private Integer isActive;` | ❌ 删除，使用 BaseEntity.isDeleted |
| `MetricLayerScript.java` | - | `private Integer isActive;` | ❌ 删除，使用 BaseEntity.isDeleted |
| `MetricDimension.java` | - | `private Integer isActive;` | ❌ 删除，使用 BaseEntity.isDeleted |
| `AggregationFunctionConfig.java` | - | `private Integer isActive;` | ❌ 删除，使用 BaseEntity.isDeleted |
| `DataTypeConfig.java` | - | `private Integer isActive;` | ❌ 删除，使用 BaseEntity.isDeleted |
| `FieldUsageConfig.java` | - | `private Integer isActive;` | ❌ 删除，使用 BaseEntity.isDeleted |
| `StyleConfigGroup.java` | - | `private Integer isActive;` | ❌ 删除，使用 BaseEntity.isDeleted |
| `StyleConfigValue.java` | - | `private Integer isActive;` | ❌ 删除，使用 BaseEntity.isDeleted |

**修改方案**:
```java
// ❌ 删除这些行
private Integer isActive;
public Integer getIsActive() { return isActive; }
public void setIsActive(Integer isActive) { this.isActive = isActive; }

// ✅ 使用 BaseEntity 提供的 isDeleted 字段（已继承）
// 无需添加任何代码，直接使用:
// entity.getIsDeleted() == 0  // 表示"启用"/"激活"
// entity.setIsDeleted(1)       // 表示"停用"/"删除"
```

---

### 前端 Vue 组件（20+ 处使用）

#### 1. **状态显示组件（需修改逻辑）**

| 文件 | 行号 | 当前代码 | 修改方案 |
|------|------|----------|----------|
| `FactTable/List.vue` | 30-31 | `row.isActive === 1 ? '启用' : '停用'` | ✅ 改为 `row.isDeleted === 0 ? '启用' : '停用'` |
| `Metric/Base/List.vue` | 88-89 | `row.isActive === 1 ? '启用' : '停用'` | ✅ 改为 `row.isDeleted === 0 ? '启用' : '停用'` |
| `Metric/Compound/List.vue` | 64-65 | `row.isActive === 1 ? '启用' : '停用'` | ✅ 改为 `row.isDeleted === 0 ? '启用' : '停用'` |
| `Script/List.vue` | 85-86 | `row.isActive === 1 ? '启用' : '停用'` | ✅ 改为 `row.isDeleted === 0 ? '启用' : '停用'` |
| `Dimension/Table/List.vue` | 311-312 | `previewData.isActive === 1` | ✅ 改为 `previewData.isDeleted === 0` |

#### 2. **表单字段（需删除或改为 isDeleted）**

| 文件 | 行号 | 当前代码 | 修改方案 |
|------|------|----------|----------|
| `UniversalTableForm/index.vue` | 76-77 | `<el-radio-group v-model="formData.isActive">` | ❌ 删除整个表单项 |
| `Metric/Base/Form.vue` | 82-83 | `<el-radio-group v-model="formData.isActive">` | ❌ 删除整个表单项 |
| `Metric/Compound/FormEnhanced.vue` | 64-65 | `<el-radio-group v-model="formData.isActive">` | ❌ 删除整个表单项 |

**原因**: 新增/编辑时不应允许用户修改状态，状态应通过"启用/停用"按钮控制。

#### 3. **表单默认值（需删除）**

| 文件 | 行号 | 当前代码 | 修改方案 |
|------|------|----------|----------|
| `UniversalTableForm/index.vue` | 128, 275 | `isActive: 1` | ❌ 删除此行 |
| `Metric/Base/Form.vue` | 373 | `isActive: 1` | ❌ 删除此行 |
| `Metric/Compound/FormEnhanced.vue` | 304 | `isActive: 1,` | ❌ 删除此行 |
| `FactTable/components/FactTableForm.vue` | 37, 53, 61 | `isActive: 1` | ❌ 删除此行 |

#### 4. **过滤逻辑（需反转条件）**

| 文件 | 行号 | 当前代码 | 修改方案 |
|------|------|----------|----------|
| `FactFieldForm.vue` | 287 | `dim.isActive === 1` | ✅ 改为 `dim.isDeleted === 0` |
| `stores/dimension.js` | - | `isActive === 1` | ✅ 改为 `isDeleted === 0` |

---

## 🎯 重构方案

### 方案概述

**原则**: 以 `is_deleted` 为唯一状态字段，删除所有 `isActive` 相关代码

**逻辑映射**:
```
原逻辑: isActive = 1  → 记录可见
新逻辑: isDeleted = 0 → 记录可见

原逻辑: isActive = 0  → 记录不可见
新逻辑: isDeleted = 1 → 记录不可见
```

### 后端修改步骤

#### Step 1: 删除 Entity 中的 isActive 字段

示例：`MetricBaseInfo.java`

```java
// ❌ 删除
private Integer isActive;

public Integer getIsActive() { return isActive; }
public void setIsActive(Integer isActive) { this.isActive = isActive; }

// ✅ 无需添加，BaseEntity 已提供 isDeleted 字段
```

#### Step 2: 修改 Converter（如果有映射 isActive）

示例：`MetricBaseInfoVoConverter.java`

```java
// ❌ 删除
vo.setIsActive(entity.getIsActive());

// ✅ 改为（如果 VO 需要状态字段）
vo.setIsDeleted(entity.getIsDeleted());

// 或者如果 VO 需要 "ACTIVE"/"INACTIVE" 字符串
vo.setStatus(entity.getIsDeleted() == 0 ? "ACTIVE" : "INACTIVE");
```

#### Step 3: 修改 Service 层查询条件

```java
// ❌ 删除所有
wrapper.eq(Entity::getIsActive, 1);

// ✅ 改为（其实不需要，@TableLogic 会自动过滤 is_deleted=1 的记录）
// MyBatis-Plus 的 @TableLogic 注解会自动添加 WHERE is_deleted = 0

// 如果需要手动添加：
wrapper.eq(Entity::getIsDeleted, 0);
```

#### Step 4: 确认 BaseEntity 有 @TableLogic

```java
// BaseEntity.java（应该已经有了）
@TableLogic
protected Integer isDeleted;
```

### 前端修改步骤

#### Step 1: 修改状态显示逻辑

```vue
<!-- ❌ 删除 -->
<el-tag :type="row.isActive === 1 ? 'success' : 'danger'">
  {{ row.isActive === 1 ? '启用' : '停用' }}
</el-tag>

<!-- ✅ 改为 -->
<el-tag :type="row.isDeleted === 0 ? 'success' : 'danger'">
  {{ row.isDeleted === 0 ? '启用' : '停用' }}
</el-tag>

<!-- 或者更简洁（假设有 statusName 字段） -->
<el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">
  {{ row.statusName || '启用' }}
</el-tag>
```

#### Step 2: 删除表单中的 isActive 字段

```vue
<!-- ❌ 删除整个表单项 -->
<el-form-item label="状态" prop="isActive">
  <el-radio-group v-model="formData.isActive">
    <el-radio :label="1">启用</el-radio>
    <el-radio :label="0">停用</el-radio>
  </el-radio-group>
</el-form-item>

<!-- ✅ 无需替换，状态通过"启用/停用"按钮控制 -->
```

#### Step 3: 删除 formData 中的 isActive 默认值

```javascript
// ❌ 删除
const formData = reactive({
  // ... 其他字段
  isActive: 1  // 删除这一行
})

// ✅ 新增时不需要设置状态，默认 is_deleted=0
// 编辑时也不需要传递状态
```

#### Step 4: 修改过滤和查询逻辑

```javascript
// ❌ 删除
const activeItems = items.filter(item => item.isActive === 1)

// ✅ 改为
const activeItems = items.filter(item => item.isDeleted === 0)

// 或者更语义化
const visibleItems = items.filter(item => !item.isDeleted)
```

---

## 🗄️ 数据库迁移（可选）

如果希望彻底移除 `is_active` 字段（可选，不是必需的）：

```sql
-- 备份数据
CREATE TABLE metric_base_info_backup AS SELECT * FROM metric_base_info;

-- 迁移数据（将 is_active = 0 的记录标记为已删除）
UPDATE metric_base_info SET is_deleted = 1 WHERE is_active = 0;

-- 删除 is_active 列（需要先删除所有相关 Entity 字段和代码）
ALTER TABLE metric_base_info DROP COLUMN is_active;
```

**注意**: 建议先完成代码修改，确认系统运行正常后，再执行数据库迁移。

---

## ✅ 验证清单

### 修改后验证

**后端验证**:
- [ ] 所有 Entity 不再有 `isActive` 字段
- [ ] 所有 Converter 不再映射 `isActive`
- [ ] 所有 Service 查询不再使用 `wrapper.eq(getIsActive, 1)`
- [ ] `BaseEntity.isDeleted` 字段有 `@TableLogic` 注解
- [ ] MyBatis-Plus 自动过滤 `is_deleted=1` 的记录

**前端验证**:
- [ ] 所有列表页显示状态时使用 `isDeleted === 0`
- [ ] 所有表单不再有 `isActive` 输入框
- [ ] 所有 `formData` 初始值不再包含 `isActive: 1`
- [ ] 所有过滤逻辑改为 `isDeleted === 0`

**功能验证**:
- [ ] 新增记录后，`is_deleted` 默认为 0
- [ ] 删除记录后，`is_deleted` 被设置为 1
- [ ] 列表查询不显示已删除的记录（`is_deleted=1`）
- [ ] 启用/停用按钮正常工作（如果有的话）

---

## 🚨 风险提示

### 高风险点

1. **数据库兼容性**
   - 如果生产数据库某些表的 `is_active` 字段有实际数据（不只是 0/1），需要先迁移数据
   - 建议先在测试环境验证

2. **API 响应变化**
   - 如果前端某些组件依赖 `isActive` 字段，删除后会导致错误
   - 需要全面搜索前端代码，确保所有引用都已修改

3. **Converter 逻辑**
   - 某些 VO 可能有 `status` 字段，需要确认是映射 `isActive` 还是 `isDeleted`
   - 检查所有 `*VoConverter.java` 文件

### 降低风险的措施

1. **渐进式重构**
   - 第一步：只修改前端显示逻辑（`isActive === 1` → `isDeleted === 0`）
   - 第二步：删除表单中的 `isActive` 字段
   - 第三步：删除后端 Entity 的 `isActive` 字段
   - 第四步：数据库迁移（可选）

2. **充分测试**
   - 每修改一个模块，立即测试相关功能
   - 重点测试：列表查询、新增、编辑、删除

3. **保留回滚方案**
   - 保留 `isActive` 字段的数据库迁移脚本（添加回来）
   - Git 提交前打 tag，便于回滚

---

## 📊 影响范围统计

| 层级 | 文件数 | 修改类型 | 预计工作量 |
|------|--------|----------|------------|
| **后端 Entity** | 12 | 删除字段 | 1 小时 |
| **后端 Converter** | 5+ | 修改映射 | 30 分钟 |
| **后端 Service** | 10+ | 修改查询条件 | 30 分钟 |
| **前端组件** | 20+ | 修改逻辑 | 2 小时 |
| **前端表单** | 4 | 删除字段 | 30 分钟 |
| **数据库迁移** | 12+ 表 | 删除列（可选） | 1 小时 |
| **测试验证** | - | 功能测试 | 2 小时 |
| **总计** | **50+ 文件** | **综合重构** | **约 8 小时** |

---

## 🎯 推荐执行顺序

### 阶段 1：前端逻辑修改（2.5 小时，低风险）

1. 修改所有状态显示：`isActive === 1` → `isDeleted === 0`
2. 删除表单中的 `isActive` 输入框
3. 删除 `formData` 中的 `isActive: 1` 默认值
4. 修改过滤逻辑

**优点**: 不影响后端，可以立即验证

### 阶段 2：后端 Entity 修改（2 小时，中风险）

1. 删除所有 Entity 的 `isActive` 字段
2. 修改 Converter 映射逻辑
3. 修改 Service 查询条件
4. 重启后端验证

**优点**: 统一数据模型，避免字段冗余

### 阶段 3：数据库迁移（1 小时，高风险，可选）

1. 数据迁移：`is_active = 0` → `is_deleted = 1`
2. 删除 `is_active` 列
3. 验证查询性能

**优点**: 彻底清理冗余字段

---

**最后更新**: 2026-03-10
**状态**: 待用户确认后执行
**预计完成时间**: 1 个工作日（分 3 个阶段，逐步验证）
