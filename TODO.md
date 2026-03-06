# PRS 指标定义系统 - 待办事项清单（重构版）

**创建日期**: 2026-03-06
**最后更新**: 2026-03-06
**基于**: 设计文档与实现对比分析报告
**整体完成度**: 83% (48/58)
**剩余功能**: 10个

---

## 🎯 P0-1: 维度配置与SQL生成引擎（第一优先级）⭐

**核心理念**: 统一的维度配置系统，支撑复合指标、指标超市等多场景
**预计工时**: 3人日
**目标完成**: 2026-03-10（4个工作日）

---

### 📖 系统概述

这是一个**配置驱动的SQL生成引擎**，通过配置表动态生成维度脊柱SQL：

```
前端配置操作 → 保存到配置表 → 后端读取配置 → 生成SQL
```

**涉及的核心配置表**：
- `dimension_relation`: 维度关联关系（JOIN类型、顺序、条件）
- `dim_table_def`: 维度表定义
- `dim_field_def`: 维度字段定义
- `metric_dimension`: 指标维度绑定

**现有实现评估**：
- ✅ 后端维度关联配置API完整（DimensionRelationController）
- ✅ 前端维度关联配置页面存在（Relation/List.vue）
- ✅ 维度脊柱生成逻辑存在（CompoundMetricSqlGenerator.buildDimensionSpine）
- ✅ 指标选择器组件存在（MetricSelectorDialog.vue）

**⚠️ 需要优化的地方**：
1. 维度脊柱生成逻辑为私有方法，无法复用
2. 缺少统一的前端组件封装
3. 指标选择器不支持多选模式
4. 缺少SQL预览和数据预览功能
5. 配置页面交互体验需要提升
6. 缺少可视化配置编辑器

---

### 🎨 任务1: 前端统一维度配置组件（2人日）

#### 1.1 创建通用维度选择器组件

**组件名称**: `DimensionSelector.vue`
**文件位置**: `frontend/metric-app/src/components/Dimension/DimensionSelector.vue`

**核心功能**：
- [ ] 树形展示维度结构（维度表 → 维度字段）
- [ ] 双模式支持：
  - `mode="single"`：单选（复合指标定义）
  - `mode="multiple"`：多选（指标超市宽表）
- [ ] 搜索过滤（按表名、字段名、编码）
- [ ] 排除已选（excludeCodes prop）
- [ ] 拖拽排序（多选模式下）
- [ ] 实时预览已选维度
- [ ] 一键预览维度脊柱SQL
- [ ] 加载已保存配置（autoLoad prop）

**API设计**：
```javascript
const props = defineProps({
  modelValue: Array,           // v-model：已选维度列表
  mode: {                      // 选择模式
    type: String,
    default: 'multiple',
    validator: (val) => ['single', 'multiple'].includes(val)
  },
  excludeCodes: Array,         // 排除的维度编码
  maxSelect: Number,           // 最大选择数量（多选模式）
  showPreview: Boolean,        // 是否显示SQL预览按钮
  autoLoad: Boolean,           // 是否自动加载已保存配置
  dataSource: {                // 数据来源
    type: String,
    default: 'config',         // 'config' | 'manual'
    validator: (val) => ['config', 'manual'].includes(val)
  }
})

const emit = defineEmits([
  'update:modelValue',    // v-model
  'select',               // 选择完成
  'change',               // 选择变化
  'preview'               // 预览SQL
])
```

**使用示例**：
```vue
<!-- 复合指标定义（单选，从配置加载） -->
<DimensionSelector
  v-model="selectedDimensions"
  mode="single"
  :exclude-codes="['data_date']"
  :auto-load="true"
  data-source="config"
  metric-code="COMPOUND_METRIC_1"
  @select="handleDimensionSelect"
/>

<!-- 指标超市宽表（多选，手动选择） -->
<DimensionSelector
  v-model="selectedDimensions"
  mode="multiple"
  :max-select="5"
  :show-preview="true"
  data-source="manual"
  @preview="handlePreviewSql"
/>
```

---

#### 1.2 创建维度脊柱预览组件

**组件名称**: `DimensionSpinePreview.vue`
**文件位置**: `frontend/metric-app/src/components/Dimension/SpinePreview.vue`

**核心功能**：
- [ ] SQL代码展示（Monaco Editor，语法高亮）
- [ ] 复制SQL到剪贴板
- [ ] 数据预览（执行SQL，展示前100条）
- [ ] 执行计划展示（EXPLAIN结果）
- [ ] 性能指标（执行时间、影响行数）
- [ ] 错误提示（SQL语法错误、表不存在等）
- [ ] 格式化SQL（美化SQL输出）
- [ ] 下载SQL文件

**UI布局**：
```vue
<el-dialog v-model="visible" title="维度脊柱SQL预览" width="80%">
  <!-- SQL展示区 -->
  <el-card>
    <template #header>
      <div class="card-header">
        <span>生成的SQL</span>
        <div>
          <el-button @click="formatSql">格式化</el-button>
          <el-button @click="copySql">复制SQL</el-button>
          <el-button @click="downloadSql">下载</el-button>
        </div>
      </div>
    </template>
    <div class="sql-container">
      <pre class="sql-code">{{ formattedSql }}</pre>
    </div>
  </el-card>

  <!-- 数据预览区 -->
  <el-card style="margin-top: 20px">
    <template #header>
      <div class="card-header">
        <span>数据预览（前{{ previewData.length }}条）</span>
        <el-button @click="refreshPreview" :loading="loading">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </template>
    <el-table :data="previewData" border max-height="400" stripe>
      <el-table-column
        v-for="col in columns"
        :key="col"
        :prop="col"
        :label="col"
        :min-width="120"
      />
    </el-table>
    <div class="preview-stats">
      <el-tag>执行时间: {{ executionTime }}ms</el-tag>
      <el-tag>总行数: {{ totalRows }}</el-tag>
    </div>
  </el-card>

  <!-- 执行计划 -->
  <el-card style="margin-top: 20px" v-if="executionPlan">
    <template #header>
      <span>执行计划</span>
    </template>
    <pre class="execution-plan">{{ executionPlan }}</pre>
  </el-card>

  <!-- 错误提示 -->
  <el-alert
    v-if="errorMessage"
    type="error"
    :title="errorMessage"
    :closable="false"
    style="margin-top: 20px"
  />
</el-dialog>
```

---

#### 1.3 优化维度关联配置页面

**现有页面**: `views/Dimension/Relation/List.vue`
**优化内容**：

**UI/UX优化**：
- [ ] 添加可视化配置编辑器（使用@antv/g6）
  - 图形化展示维度表关联关系
  - 节点拖拽调整表位置
  - 连线可视化展示JOIN关系
  - 不同JOIN类型用不同颜色连线
- [ ] 拖拽式JOIN顺序调整
  - 列表拖拽排序
  - 实时更新join_order字段
- [ ] 批量配置功能
  - 批量导入配置（Excel/JSON）
  - 批量修改JOIN类型
  - 批量调整顺序
- [ ] 配置模板
  - 预设常用组合（时间×客户、时间×产品、时间×地区）
  - 快速应用模板
  - 自定义模板保存

**功能增强**：
- [ ] 实时SQL预览
  - 配置修改时自动生成SQL
  - 右侧面板实时展示SQL
- [ ] 测试执行功能
  - 执行预览SQL验证正确性
  - 展示执行结果（前10条）
- [ ] 配置验证
  - 实时验证JOIN条件完整性
  - 检测循环依赖
  - 验证时间维度必须存在
  - 检测孤立表（未关联的维度表）
- [ ] 配置导入导出
  - 导出为JSON文件
  - 从JSON导入配置
  - 配置备份恢复

---

#### 1.4 创建通用指标选择器组件（优化版）

**现有组件**: `MetricSelectorDialog.vue`
**优化为**: `MetricSelector.vue`（统一版本）
**文件位置**: `frontend/metric-app/src/components/Metric/MetricSelector.vue`

**新增功能**：
- [ ] 双模式支持：
  - `mode="single"`：对话框单选（复合指标定义）
  - `mode="multiple"`：侧边栏多选（指标超市宽表）
- [ ] 拖拽排序（多选模式下）
  - 使用Sortable.js
  - 保存排序顺序
- [ ] 批量操作
  - 全选/反选/清空
  - 批量删除
- [ ] 智能搜索
  - 支持拼音搜索
  - 模糊匹配
  - 搜索历史记录
- [ ] 快速选择
  - 常用指标快捷选择
  - 最近使用指标
  - 收藏指标
- [ ] 分类展示
  - 按指标层级分类（L0/L1/L2）
  - 按指标类型分类（基础/复合）
  - 可折叠分类面板

**API设计**：
```javascript
const props = defineProps({
  modelValue: [Array, Object],  // v-model
  mode: {
    type: String,
    default: 'single',
    validator: (val) => ['single', 'multiple'].includes(val)
  },
  excludeCodes: Array,
  maxSelect: Number,
  showConfig: Boolean,           // 是否显示配置按钮（仅复合指标）
  metrics: Array,                // 外部传入指标列表
  autoLoad: Boolean
})

const emit = defineEmits([
  'update:modelValue',
  'select',
  'config',                      // 配置事件（仅复合指标）
  'remove'
])
```

---

### ⚙️ 任务2: 后端SQL生成引擎（1人日）

#### 2.1 创建维度脊柱生成Service

**现有逻辑**: `CompoundMetricSqlGenerator.buildDimensionSpine()`（私有方法）
**目标**: 抽取为独立Service

**文件位置**:
- `backend/.../service/DimensionSpineService.java`（接口）
- `backend/.../service/impl/DimensionSpineServiceImpl.java`（实现）

**核心方法**：
```java
public interface DimensionSpineService {

    /**
     * 生成维度脊柱SQL
     * @param dimensionCodes 维度字段编码列表（如：["customer_no", "data_date", "product_code"]）
     * @param filters 过滤条件（可选，如：{"data_date": "2026-03-06"}）
     * @return 维度脊柱SQL
     */
    String generateSpineSql(List<String> dimensionCodes, Map<String, Object> filters);

    /**
     * 生成维度脊柱SQL（带预览）
     * @param dimensionCodes 维度字段编码列表
     * @param filters 过滤条件
     * @param previewRows 预览行数
     * @return 预览响应（SQL + 数据 + 执行计划）
     */
    DimensionSpinePreviewResponse generateSpineSqlWithPreview(
        List<String> dimensionCodes,
        Map<String, Object> filters,
        int previewRows
    );

    /**
     * 验证SQL语法
     * @param sql SQL语句
     * @return 验证结果
     */
    SqlValidationResponse validateSql(String sql);

    /**
     * 从配置表生成维度脊柱SQL
     * @param configId 配置ID（metric_dimension表中的ID）
     * @return 维度脊柱SQL
     */
    String generateSpineSqlFromConfig(Long configId);

    /**
     * 格式化SQL
     * @param sql 原始SQL
     * @return 格式化后的SQL
     */
    String formatSql(String sql);
}
```

**实现要点**：
1. 从`dimension_relation`配置表读取关联关系
2. 按`join_order`排序
3. 验证时间维度必须存在
4. 构建CROSS JOIN SQL
5. 支持过滤条件（WHERE子句）
6. 执行预览SQL获取数据
7. 使用EXPLAIN获取执行计划

---

#### 2.2 创建Controller API

**文件位置**: `backend/.../controller/DimensionSpineController.java`

**API端点**：
```java
@Api(tags = "维度脊柱生成")
@RestController
@RequestMapping("/v1/dimension/spine")
public class DimensionSpineController {

    @Autowired
    private DimensionSpineService spineService;

    /**
     * POST /v1/dimension/spine/generate
     * 生成维度脊柱SQL
     */
    @PostMapping("/generate")
    public Result<DimensionSpineResponse> generateSpineSql(
        @RequestBody @Valid DimensionSpineRequest request
    );

    /**
     * POST /v1/dimension/spine/generate-with-preview
     * 生成维度脊柱SQL（带预览）
     */
    @PostMapping("/generate-with-preview")
    public Result<DimensionSpinePreviewResponse> generateSpineSqlWithPreview(
        @RequestBody @Valid DimensionSpineRequest request
    );

    /**
     * POST /v1/dimension/spine/validate
     * 验证SQL语法
     */
    @PostMapping("/validate")
    public Result<SqlValidationResponse> validateSql(
        @RequestBody @Valid SqlValidationRequest request
    );

    /**
     * POST /v1/dimension/spine/format
     * 格式化SQL
     */
    @PostMapping("/format")
    public Result<String> formatSql(
        @RequestBody @Valid SqlFormatRequest request
    );

    /**
     * GET /v1/dimension/spine/from-config/{configId}
     * 从配置表生成维度脊柱SQL
     */
    @GetMapping("/from-config/{configId}")
    public Result<String> generateSpineSqlFromConfig(
        @PathVariable Long configId
    );
}
```

---

#### 2.3 重构复合指标SQL生成器

**现有文件**: `CompoundMetricSqlGenerator.java`

**重构内容**：
```java
@Service
public class CompoundMetricSqlGenerator {

    @Autowired  // 新增：注入公共Service
    private DimensionSpineService spineService;

    /**
     * 生成复合指标SQL
     */
    public String generateCompoundMetricSql(MetricBaseInfo compoundMetric) {
        // 解析维度配置
        List<Map<String, Object>> dimensionsList = parseDimensions(compoundMetric.getDimensions());

        // 修改：调用公共Service生成维度脊柱
        String spineSql = spineService.generateSpineSql(
            extractDimensionCodes(dimensionsList),
            buildFilters(dimensionsList)
        );

        // 使用spineSql构建完整SQL
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ...\n");
        sql.append("FROM (\n");
        sql.append("  ").append(spineSql).append("\n");  // 使用生成的脊柱SQL
        sql.append(") DIM\n");

        // LEFT JOIN子指标...
        return sql.toString();
    }

    // 删除私有方法buildDimensionSpine()
    // 已抽取到DimensionSpineService
}
```

---

### 📊 任务3: 创建DTO类

**文件位置**: `backend/.../dto/dimension/`

**需要的DTO**：
- `DimensionSpineRequest.java` - 生成SQL请求
- `DimensionSpineResponse.java` - 生成SQL响应
- `DimensionSpinePreviewResponse.java` - 预览响应
- `SqlValidationRequest.java` - 验证请求
- `SqlValidationResponse.java` - 验证响应
- `SqlFormatRequest.java` - 格式化请求

---

### 🧪 测试要点

**功能测试**：
- [ ] **DimensionSelector组件**
  - 单选模式：选择、取消、排除已选
  - 多选模式：批量选择、拖拽排序、最大数量限制
  - 搜索功能：按表名、字段名搜索
  - 树形展示：表→字段层级正确
  - 配置加载：正确加载已保存配置

- [ ] **DimensionSpinePreview组件**
  - SQL展示：语法高亮、格式化
  - 数据预览：正确执行SQL、展示数据
  - 执行计划：EXPLAIN结果正确
  - 错误处理：SQL错误提示清晰
  - 复制/下载：功能正常

- [ ] **维度关联配置页面**
  - 可视化展示：节点和连线正确
  - 拖拽排序：顺序更新正确
  - 批量操作：导入导出正常
  - 配置验证：错误检测准确
  - 模板功能：保存应用正确

- [ ] **后端Service**
  - SQL生成：单维度、多维度、带过滤
  - 配置读取：正确读取dimension_relation
  - SQL预览：执行SQL返回数据
  - 执行计划：EXPLAIN结果正确
  - SQL验证：语法错误检测

- [ ] **后端Controller**
  - API响应：所有端点正常响应
  - 参数校验：@Valid注解生效
  - 错误处理：异常情况正确处理

**性能测试**：
- [ ] SQL生成速度：<100ms
- [ ] 预览数据查询：<1s（100条）
- [ ] 大维度数量：10+维度
- [ ] 并发测试：10个并发请求

**集成测试**：
- [ ] 复合指标定义流程
  - 选择维度 → 预览SQL → 保存配置 → 生成指标SQL
- [ ] 指标超市流程
  - 选择指标/维度 → 生成宽表 → 下载数据

---

### 🎯 使用场景对比

| 场景 | 使用组件 | 配置来源 | SQL生成方式 | SQL用途 |
|------|---------|----------|------------|---------|
| **复合指标定义** | DimensionSelector(single) | 手动选择 → 保存到metric_dimension | DELETE + INSERT | 定义新复合指标 |
| **指标超市-单指标下钻** | DimensionSelector(single) | 手动选择（不保存） | SELECT查询 | 查询下钻数据 |
| **指标超市-多指标宽表** | DimensionSelector(multiple) | 手动选择（不保存） | SELECT查询 | 生成宽表报表 |
| **基础指标定义** | DimensionSelector(multiple) | 手动选择 → 保存到metric_dimension | DELETE + INSERT | 定义新基础指标 |

---

### 🔗 依赖关系

**前置依赖**：
- 无（独立系统，可优先开发）

**后续依赖**：
- F1（指标市场查询）
- F2（指标下钻分析）
- F3（多指标报表生成）
- 复合指标定义优化（现有功能）
- 基础指标定义优化（现有功能）

---

### 📁 文件清单

**前端文件**（新增/修改）：
```
frontend/metric-app/src/
├── components/
│   ├── Dimension/
│   │   ├── DimensionSelector.vue         (新增) - 通用维度选择器
│   │   ├── SpinePreview.vue              (新增) - SQL预览组件
│   │   └── RelationVisualizer.vue        (新增) - 关系可视化
│   └── Metric/
│       └── MetricSelector.vue            (重构) - 通用指标选择器
├── views/
│   └── Dimension/
│       └── Relation/
│           └── List.vue                   (优化) - 配置页面
└── api/
    └── dimension-spine.js                 (新增) - API封装
```

**后端文件**（新增/修改）：
```
backend/.../src/main/java/com/gdgp/metric/
├── controller/
│   └── DimensionSpineController.java     (新增)
├── service/
│   ├── DimensionSpineService.java        (新增接口)
│   └── impl/
│       └── DimensionSpineServiceImpl.java (新增实现)
├── dto/
│   └── dimension/
│       ├── DimensionSpineRequest.java    (新增)
│       ├── DimensionSpineResponse.java   (新增)
│       ├── DimensionSpinePreviewResponse.java (新增)
│       ├── SqlValidationRequest.java     (新增)
│       ├── SqlValidationResponse.java    (新增)
│       └── SqlFormatRequest.java         (新增)
└── service/impl/
    └── CompoundMetricSqlGenerator.java   (修改) - 使用公共Service
```

---

## 📊 剩余优先级分类（更新后）

| 优先级 | 功能数量 | 预计工时 | 目标完成日期 |
|--------|----------|----------|--------------|
| **P0-1: 维度引擎** | 1个 | 3人日 | 2026-03-10 ⭐ 已完成 |
| **P0-2: 核心功能** | 5个 | 14人日 | 2026-03-15 |
| **P1: 重要功能** | 3个 | 6人日 | 2026-03-20 |
| **P2: 增强功能** | 1个 | 3人日 | 2026-03-25 |
| **P3: 辅助功能** | 1个 | 1人日 | 2026-03-30 |

**总计**: 11个功能，27人日

---

## 🎯 P0-2: 核心功能（必须完成）

### F1: 指标市场查询 API

**API端点**: `POST /v1/metric/market/query`
**功能描述**: 复杂条件查询指标数据，支持多维度、多时间范围筛选
**预计工时**: 3人日

**依赖**: P0-1维度引擎（使用DimensionSelector）

#### 后端任务（2人日）
- [ ] 创建DTO（MetricMarketQueryRequest/Response）
- [ ] 实现Service层
- [ ] 实现Controller接口
- [ ] 单元测试

#### 前端任务（1人日）
- [ ] 创建API封装
- [ ] 创建查询配置组件
- [ ] 集成到指标超市页面

---

### F2: 指标下钻分析

**API端点**: `POST /v1/metric/market/drill-down`
**功能描述**: 按维度层级下钻分析数据
**预计工时**: 4人日

**依赖**: P0-1维度引擎 + F1

---

### F3: 多指标报表生成

**API端点**: `POST /v1/metric/market/report/generate`
**功能描述**: 选择多个指标，生成宽表报表
**预计工时**: 3人日

**依赖**: P0-1维度引擎 + F1 + F2

---

### F4: 版本回滚

**API端点**: `POST /v1/metric/versions/{id}/rollback`
**功能描述**: 将指标回滚到指定历史版本
**预计工时**: 3人日

---

### F5: 数据导出

**API端点**: `POST /v1/metric/market/data/export`
**功能描述**: 导出指标查询结果为Excel/CSV
**预计工时**: 2人日

**依赖**: F1

---

## 🔶 P1: 重要功能

### F6: 版本更新
**API端点**: `PUT /v1/metric/versions/{id}`
**预计工时**: 2人日

### F7: 版本对比
**API端点**: `GET /v1/metric/versions/diff`
**预计工时**: 2人日

### F8: 数据质量检查
**API端点**: `POST /v1/data-quality/check`
**预计工时**: 3人日

---

## 🔸 P2: 增强功能

### F9: 缓存统计
**API端点**: `GET /v1/cache/stats`
**预计工时**: 1人日

---

## 📅 开发计划（更新后）

### Sprint 0: 维度配置引擎（2026-03-07 ~ 03-10，4个工作日）

**目标**: 完成P0-1维度引擎，为后续功能提供基础

| 日期 | 任务 | 负责人 | 产出 |
|------|------|--------|------|
| 03-07 | 任务1: 前端组件（启动） | 前端 | DimensionSelector.vue框架 |
| 03-08 | 任务1: 前端组件（完成） | 前端 | SpinePreview.vue, MetricSelector.vue |
| 03-09 | 任务2: 后端Service | 后端 | DimensionSpineService + Controller |
| 03-10 | 任务3: 集成测试 | 全员 | 集成测试报告 |

**里程碑**: 03-10 维度配置引擎完成，可被其他功能复用

### Sprint 1: P0-2核心功能（2026-03-11 ~ 03-15，5个工作日）

| 日期 | 功能 | 负责人 | 产出 |
|------|------|--------|------|
| 03-11 ~ 03-12 | F1: 指标市场查询 | 前后端 | API、查询配置组件 |
| 03-13 ~ 03-14 | F2: 指标下钻分析 | 前后端 | 下钻组件 |
| 03-15 | F3 + F5 | 后端 | 多指标报表、数据导出 |

**里程碑**: 03-15 P0全部功能完成

### Sprint 2: P1重要功能（2026-03-16 ~ 03-20，5个工作日）

| 日期 | 功能 | 负责人 | 产出 |
|------|------|--------|------|
| 03-16 ~ 03-17 | F6 + F7: 版本管理 | 前后端 | 版本更新、对比 |
| 03-18 ~ 03-19 | F8: 数据质量检查 | 前后端 | 质量检查页面 |
| 03-20 | 集成测试 | QA | 测试报告 |

**里程碑**: 03-20 P1功能全部完成

### Sprint 3: P2+P3增强功能（2026-03-21 ~ 03-30，10个工作日）

| 日期 | 功能 | 负责人 | 产出 |
|------|------|--------|------|
| 03-21 ~ 03-25 | F9: 缓存统计 | 前后端 | 缓存监控页面 |
| 03-26 ~ 03-27 | 系统优化 | 全员 | 性能优化 |
| 03-28 ~ 03-30 | 系统测试+文档 | 全员 | 测试报告、文档更新 |

**里程碑**: 03-30 所有计划功能完成

---

## 🔗 依赖关系图

```
P0-1: 维度配置与SQL生成引擎 ⭐ 第一优先级
  ├─→ DimensionSelector组件
  ├─→ SpinePreview组件
  ├─→ MetricSelector组件（重构）
  ├─→ DimensionSpineService
  └─→ DimensionSpineController
       ↓
  ├─→ F1 (指标市场查询)
  │     ├─→ F2 (下钻分析)
  │     │     └─→ F3 (多指标报表)
  │     └─→ F5 (数据导出)
  │
  ├─→ 复合指标定义优化
  └─→ 基础指标定义优化

  F4 (版本回滚)
    ├─→ F6 (版本更新)
    └─→ F7 (版本对比)

  F8 (数据质量检查) - 独立
  F9 (缓存统计) - 独立
```

---

## 📋 验收标准

### 功能验收
- [ ] 所有API接口通过Postman测试
- [ ] 前端页面无Console错误
- [ ] 核心流程可端到端执行
- [ ] 数据准确性验证通过

### 性能验收
- [ ] API响应时间 < 2s（单指标查询）
- [ ] API响应时间 < 5s（多指标宽表）
- [ ] 前端首屏加载 < 3s
- [ ] 支持并发100用户

### 文档验收
- [ ] API文档更新（Swagger）
- [ ] 用户手册更新
- [ ] 测试报告完整
- [ ] 部署文档更新

---

## 🚀 风险与挑战

| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| 复杂SQL性能问题 | 高 | 提前SQL性能测试，建立索引 |
| 前端组件复杂度高 | 中 | 复用现有组件，分阶段实现 |
| 版本回滚数据一致性 | 高 | 严格事务控制，充分测试 |
| 大数据量导出内存溢出 | 中 | 使用流式处理，分批导出 |

---

**最后更新**: 2026-03-06
**维护者**: Claude Sonnet 4.6
**审核状态**: 待用户审核
