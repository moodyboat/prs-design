# PRS 指标定义系统 - 待办事项清单

**创建日期**: 2026-03-06
**基于**: 设计文档与实现对比分析报告
**整体完成度**: 83% (48/58)
**剩余功能**: 10个

---

## 📊 优先级分类

| 优先级 | 功能数量 | 预计工时 | 目标完成日期 |
|--------|----------|----------|--------------|
| **P0 - 核心功能** | 5个 | 15人日 | 2026-03-15 |
| **P0 - 代码重构** | 1个 | 1.5人日 | 2026-03-07 |
| **P1 - 重要功能** | 3个 | 6人日 | 2026-03-20 |
| **P2 - 增强功能** | 1个 | 3人日 | 2026-03-25 |
| **P3 - 辅助功能** | 1个 | 1人日 | 2026-03-30 |

**总计**: 11个功能（10个新功能 + 1个重构），26.5人日

---

## 🎯 P0 - 核心功能（必须完成）

### F1: 指标市场查询 API

**API端点**: `POST /v1/metric/market/query`
**功能描述**: 复杂条件查询指标数据，支持多维度、多时间范围筛选
**预计工时**: 3人日

#### 任务分解

##### 后端任务（2人日）
- [ ] **F1-B1**: 创建请求DTO `MetricMarketQueryRequest`
  - 添加字段：metricCodes, dimensionFilters, timeRange, pagination
  - 添加校验注解：@Valid, @NotNull, @Min
  - 文件：`backend/.../dto/MetricMarketQueryRequest.java`

- [ ] **F1-B2**: 创建响应DTO `MetricMarketQueryResponse`
  - 添加字段：records, total, metrics, dimensions
  - 添加字段：dataPreview（前100条预览）
  - 文件：`backend/.../dto/MetricMarketQueryResponse.java`

- [ ] **F1-B3**: 实现Service层 `MetricMarketService.queryMetrics()`
  - 参数：MetricMarketQueryRequest
  - 逻辑：
    1. 解析metricCodes，获取指标定义
    2. 构建动态SQL（维度脊柱 + LEFT JOIN）
    3. 执行查询，支持分页
    4. 返回结果
  - 文件：`backend/.../service/impl/MetricMarketServiceImpl.java`

- [ ] **F1-B4**: 实现Controller接口
  - 端点：`POST /v1/metric/market/query`
  - 参数：@RequestBody @Valid MetricMarketQueryRequest
  - 返回：Result<MetricMarketQueryResponse>
  - 文件：`backend/.../controller/MetricMarketController.java`

- [ ] **F1-B5**: 单元测试
  - 测试类：`MetricMarketControllerTest.java`
  - 测试用例：
    - 正常查询
    - 空结果
    - 无效参数
    - 分页
  - 文件：`backend/.../test/.../MetricMarketControllerTest.java`

##### 前端任务（1人日）
- [ ] **F1-F1**: 创建API封装
  - 方法：`export const queryMetrics = (data) => request({ url: '/api/v1/metric/market/query', method: 'post', data })`
  - 文件：`frontend/metric-app/src/api/metric-market.js`

- [ ] **F1-F2**: 创建查询配置组件
  - 组件：`QueryConfig.vue`
  - 功能：
    - 指标多选器
    - 维度条件配置（级联选择器）
    - 时间范围选择器
    - 高级筛选开关
  - 文件：`frontend/metric-app/src/views/MetricMarket/QueryConfig.vue`

- [ ] **F1-F3**: 集成到现有指标超市页面
  - 修改：`frontend/metric-app/src/views/MetricMarket/Query.vue`
  - 替换原有简单查询为复杂查询API

##### 数据库任务（0人日）
- 无需修改数据库

##### 测试要点
- [ ] 单指标查询
- [ ] 多指标组合查询
- [ ] 多维度AND/OR条件
- [ ] 时间范围筛选
- [ ] 分页功能
- [ ] 性能测试（100万+数据量）

##### 依赖关系
- 依赖：无
- 被依赖：F2（下钻分析）、F3（多指标报表）

---

### F2: 指标下钻分析

**API端点**: `POST /v1/metric/market/drill-down`
**功能描述**: 按维度层级下钻分析数据，支持从汇总到明细的逐级展开
**预计工时**: 4人日

#### 任务分解

##### 后端任务（2.5人日）
- [ ] **F2-B1**: 创建请求DTO `DrillDownRequest`
  - 添加字段：metricCode, drillPath（下钻路径）, level（下钻层级）
  - 添加字段：dimensionFilters, timeRange
  - 文件：`backend/.../dto/DrillDownRequest.java`

- [ ] **F2-B2**: 创建响应DTO `DrillDownResponse`
  - 添加字段：currentLevel, data, nextLevelOptions
  - 添加字段：drillPath（已下钻路径）
  - 文件：`backend/.../dto/DrillDownResponse.java`

- [ ] **F2-B3**: 实现Service层 `MetricMarketService.drillDown()`
  - 逻辑：
    1. 根据drillPath确定当前层级
    2. 构建当前层级SQL（GROUP BY当前维度）
    3. 计算下级维度可选值
    4. 返回汇总数据和下级选项
  - 文件：`backend/.../service/impl/MetricMarketServiceImpl.java`

- [ ] **F2-B4**: 实现Controller接口
  - 端点：`POST /v1/metric/market/drill-down`
  - 文件：`backend/.../controller/MetricMarketController.java`

- [ ] **F2-B5**: 维度层级查询Service
  - 方法：`getDimensionHierarchy(dimensionCode)`
  - 返回：树形层级结构
  - 文件：`backend/.../service/impl/DimensionRelationServiceImpl.java`

##### 前端任务（1.5人日）
- [ ] **F2-F1**: 创建API封装
  - 方法：`export const drillDown = (data) => request({ ... })`
  - 文件：`frontend/metric-app/src/api/metric-market.js`

- [ ] **F2-F2**: 创建下钻组件
  - 组件：`DrillDownChart.vue`
  - 功能：
    - 面包屑导航（下钻路径）
    - 汇总数据表格
    - 下级维度卡片（可点击）
    - 返回上一级按钮
  - 文件：`frontend/metric-app/src/components/MetricMarket/DrillDownChart.vue`

- [ ] **F2-F3**: 集成ECharts可视化
  - 柱状图/饼图展示
  - 点击图表元素下钻
  - 动画过渡效果

##### 数据库任务（0人日）
- 无需修改数据库

##### 测试要点
- [ ] 单维度下钻（地区→省份→城市）
- [ ] 多维度组合下钻
- [ ] 下钻后数据准确性
- [ ] 返回上一级
- [ ] 跨维度下钻
- [ ] 性能测试（多层下钻）

##### 依赖关系
- 依赖：F1（指标市场查询）
- 被依赖：F3（多指标报表）

---

### F3: 多指标报表生成

**API端点**: `POST /v1/metric/market/report/generate`
**功能描述**: 选择多个指标，生成宽表报表，支持预览和导出
**预计工时**: 3人日

#### 任务分解

##### 后端任务（2人日）
- [ ] **F3-B1**: 创建请求DTO `ReportGenerateRequest`
  - 添加字段：metricCodes（List）, dimensions, timeRange
  - 添加字段：outputFormat（JSON/CSV/EXCEL）
  - 文件：`backend/.../dto/ReportGenerateRequest.java`

- [ ] **F3-B2**: 创建响应DTO `ReportGenerateResponse`
  - 添加字段：reportId, columns, data, downloadUrl
  - 文件：`backend/.../dto/ReportGenerateResponse.java`

- [ ] **F3-B3**: 实现Service层 `MetricMarketService.generateReport()`
  - 逻辑：
    1. 计算公共维度
    2. 生成宽表SQL（CROSS JOIN维度 + LEFT JOIN指标）
    3. 执行查询
    4. 根据format生成文件或返回JSON
  - 文件：`backend/.../service/impl/MetricMarketServiceImpl.java`

- [ ] **F3-B4**: 实现文件导出Service
  - 方法：`exportToExcel(data, columns)`
  - 使用Apache POI生成Excel
  - 文件：`backend/.../util/ExcelExportUtil.java`

- [ ] **F3-B5**: 实现Controller接口
  - 端点：`POST /v1/metric/market/report/generate`
  - 支持同步返回JSON
  - 支持异步生成文件（返回reportId）
  - 文件：`backend/.../controller/MetricMarketController.java`

##### 前端任务（1人日）
- [ ] **F3-F1**: 创建API封装
  - 方法：`export const generateReport = (data) => request({ ... })`
  - 文件：`frontend/metric-app/src/api/metric-market.js`

- [ ] **F3-F2**: 创建报表配置组件
  - 组件：`ReportConfig.vue`
  - 功能：
    - 指标多选（拖拽排序）
    - 维度选择
    - 时间范围
    - 导出格式选择
  - 文件：`frontend/metric-app/src/components/MetricMarket/ReportConfig.vue`

- [ ] **F3-F3**: 创建报表预览组件
  - 组件：`ReportPreview.vue`
  - 功能：
    - 宽表数据展示
    - 列排序/筛选
    - 导出按钮
  - 文件：`frontend/metric-app/src/components/MetricMarket/ReportPreview.vue`

##### 数据库任务（0人日）
- 无需修改数据库

##### 测试要点
- [ ] 2个指标宽表
- [ ] 5+个指标宽表
- [ ] 不同维度组合
- [ ] Excel导出功能
- [ ] CSV导出功能
- [ ] 大数据量性能（10万+行）

##### 依赖关系
- 依赖：F1（指标市场查询）、F2（下钻分析）
- 被依赖：无

---

### F4: 维度脊柱SQL生成（功能抽取与API化）

**API端点**: `POST /v1/dimension/spine/generate`
**功能描述**: 将现有的维度脊柱生成逻辑抽取为独立API，供多处复用
**当前状态**: ⚠️ 逻辑已实现（私有方法），需要暴露为公共API
**预计工时**: 1人日（从2人日减少，因为逻辑已存在）

#### 现状分析

**已实现**：
- ✅ `CompoundMetricSqlGenerator.buildDimensionSpine()` 私有方法
- ✅ CROSS JOIN维度SQL生成逻辑完整
- ✅ 已在复合指标SQL生成中验证

**待实现**：
- ❌ 抽取为独立的Service公共方法
- ❌ 创建Controller API接口
- ❌ 前端调用组件（指标超市等多场景复用）

#### 任务分解

##### 后端任务（0.5人日）

- [ ] **F4-B1**: 创建 `DimensionSpineService` 接口和实现
  - 从 `CompoundMetricSqlGenerator.buildDimensionSpine()` 抽取逻辑
  - 公共方法：`generateSpineSql(List<String> dimensionCodes, Map<String, Object> filters)`
  - 返回：`DimensionSpineResponse`（包含sql, previewData, executionPlan）
  - 文件：
    - `backend/.../service/DimensionSpineService.java`（接口）
    - `backend/.../service/impl/DimensionSpineServiceImpl.java`（实现）

- [ ] **F4-B2**: 修改 `CompoundMetricSqlGenerator`
  - 删除私有方法 `buildDimensionSpine()`
  - 注入 `DimensionSpineService`
  - 调用公共Service方法
  - 文件：`backend/.../service/impl/CompoundMetricSqlGenerator.java`

- [ ] **F4-B3**: 创建Controller接口
  - 端点：`POST /v1/dimension/spine/generate`
  - 请求：`DimensionSpineRequest`（dimensionCodes, filters）
  - 响应：`Result<DimensionSpineResponse>`
  - 文件：`backend/.../controller/DimensionSpineController.java`（新增）

- [ ] **F4-B4**: 创建DTO
  - `DimensionSpineRequest.java`
  - `DimensionSpineResponse.java`
  - 文件：`backend/.../dto/dimension/`

- [ ] **F4-B5**: 单元测试
  - 测试单个维度
  - 测试多维度CROSS JOIN
  - 测试带过滤条件
  - 文件：`backend/.../test/.../DimensionSpineServiceTest.java`

##### 前端任务（0.5人日）

- [ ] **F4-F1**: 创建API封装
  - 方法：`export const generateSpineSql = (data) => request({ url: '/api/v1/dimension/spine/generate', method: 'post', data })`
  - 文件：`frontend/metric-app/src/api/dimension-spine.js`（新增）

- [ ] **F4-F2**: 创建SQL预览组件
  - 组件：`DimensionSpinePreview.vue`
  - 功能：
    - 维度多选器
    - SQL代码展示（Monaco Editor，语法高亮）
    - 预览数据表格（前100条）
    - 复制SQL按钮
    - 执行计划展示
  - 文件：`frontend/metric-app/src/components/Dimension/SpinePreview.vue`（新增）

- [ ] **F4-F3**: 集成到多指标宽表生成
  - 在指标超市多指标页面调用维度脊柱API
  - 文件：`frontend/metric-app/src/views/MetricMarket/WideTable.vue`

- [ ] **F4-F4**: 集成到复合指标定义
  - 复合指标公式编辑器中增加"预览维度脊柱"按钮
  - 文件：`frontend/metric-app/src/views/Metric/Compound/FormEnhanced.vue`

##### 数据库任务（0人日）
- 无需修改数据库

##### 测试要点
- [ ] 单维度脊柱：`SELECT customer_no FROM dim_customer`
- [ ] 多维度CROSS JOIN：`SELECT d.customer_no, d.data_date FROM dim_customer CROSS JOIN dim_date`
- [ ] 带过滤条件的脊柱：`WHERE d.data_date = '2026-03-06'`
- [ ] SQL语法正确性验证
- [ ] 预览数据准确性（前100条）
- [ ] 执行计划合理性

##### 重构收益

**重构前**：
```java
// CompoundMetricSqlGenerator内部私有方法
private String buildDimensionSpine(...) { ... }
```

**重构后**：
```java
// 独立Service，多处复用
@Service
public class DimensionSpineServiceImpl {
    public String generateSpineSql(...) { ... }
}

// 复合指标调用
@Autowired
private DimensionSpineService spineService;

// 指标超市调用
@Autowired
private DimensionSpineService spineService;

// 用户自定义查询调用
@Autowired
private DimensionSpineService spineService;
```

##### 依赖关系
- 依赖：无（已有逻辑，只需抽取）
- 被依赖：
  - F1（指标市场查询）- 可复用
  - F3（多指标报表生成）- 可复用
  - 复合指标定义 - 内部调用

##### 技术债务
- **为什么是私有方法？**：最初设计时只考虑复合指标场景
- **为什么现在抽取？**：指标超市等多指标场景需要复用
- **抽取难度**：低（逻辑完整，只需移动+封装）

---

### F5: 版本回滚

**API端点**: `POST /v1/metric/versions/{id}/rollback`
**功能描述**: 将指标回滚到指定历史版本
**预计工时**: 3人日

#### 任务分解

##### 后端任务（2人日）
- [ ] **F5-B1**: 实现Service层 `MetricVersionService.rollbackToVersion()`
  - 方法：`rollbackToVersion(metricId, versionId)`
  - 逻辑：
    1. 查询历史版本数据
    2. 备份当前版本（创建新版本）
    3. 恢复历史版本数据到当前表
    4. 记录回滚日志
  - 文件：`backend/.../service/impl/MetricVersionServiceImpl.java`

- [ ] **F5-B2**: 版本比较Service
  - 方法：`compareVersions(versionId1, versionId2)`
  - 返回：差异字段列表（JSON对比）
  - 文件：`backend/.../service/impl/MetricVersionServiceImpl.java`

- [ ] **F5-B3**: 回滚日志实体和表
  - 表：`metric_rollback_log`
  - 字段：id, metric_id, from_version, to_version, rollback_time, operator
  - 文件：`backend/.../entity/MetricRollbackLog.java`

- [ ] **F5-B4**: 实现Controller接口
  - 端点：`POST /v1/metric/versions/{id}/rollback`
  - 参数：@PathVariable versionId, @RequestParam operator
  - 文件：`backend/.../controller/MetricVersionController.java`

- [ ] **F5-B5**: 事务管理
  - 确保回滚操作的原子性
  - 失败时自动回滚

##### 前端任务（1人日）
- [ ] **F5-F1**: 创建API封装
  - 方法：`export const rollbackVersion = (id, data) => request({ ... })`
  - 文件：`frontend/metric-app/src/api/metric-version.js`

- [ ] **F5-F2**: 创建版本对比组件
  - 组件：`VersionDiff.vue`
  - 功能：
    - 并排显示两个版本
    - 高亮差异字段
    - JSON Diff视图
  - 文件：`frontend/metric-app/src/components/Metric/VersionDiff.vue`

- [ ] **F5-F3**: 集成回滚功能
  - 在版本列表添加"回滚"按钮
  - 二次确认对话框
  - 回滚进度提示
  - 文件：`frontend/metric-app/src/views/Metric/Version.vue`

##### 数据库任务（0人日）
- [ ] **F5-D1**: 创建回滚日志表
  ```sql
  CREATE TABLE metric_rollback_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    metric_id BIGINT NOT NULL,
    from_version_id BIGINT NOT NULL,
    to_version_id BIGINT NOT NULL,
    rollback_time DATETIME NOT NULL,
    operator VARCHAR(50) NOT NULL,
    created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
  );
  ```
  - 文件：`sql/schema/metric-rollback-log.sql`

##### 测试要点
- [ ] 回滚到上一个版本
- [ ] 回滚到历史任意版本
- [ ] 回滚后数据完整性
- [ ] 回滚失败时的回滚
- [ ] 版本对比准确性
- [ ] 并发回滚处理

##### 依赖关系
- 依赖：现有版本管理功能
- 被依赖：F7（版本更新）、F8（版本对比）

---

## 🔶 P1 - 重要功能（建议完成）

### F6: 数据导出

**API端点**: `POST /v1/metric/market/data/export`
**功能描述**: 导出指标查询结果为Excel/CSV文件
**预计工时**: 2人日

#### 任务分解

##### 后端任务（1人日）
- [ ] **F6-B1**: 实现异步导出Service
  - 方法：`exportDataAsync(queryRequest, format)`
  - 生成任务ID，后台执行导出
  - 文件：`backend/.../service/impl/DataExportServiceImpl.java`

- [ ] **F6-B2**: 文件存储Service
  - 方法：`saveFile(file, filename)`
  - 保存到本地或OSS
  - 返回下载URL
  - 文件：`backend/.../service/impl/FileStorageServiceImpl.java`

- [ ] **F6-B3**: 导出任务状态查询
  - 表：`data_export_task`
  - 字段：task_id, status, file_url, created_time
  - 文件：`backend/.../entity/DataExportTask.java`

- [ ] **F6-B4**: 实现Controller接口
  - 端点：`POST /v1/metric/market/data/export`
  - 端点：`GET /v1/metric/market/data/export/status/{taskId}`
  - 文件：`backend/.../controller/MetricMarketController.java`

##### 前端任务（1人日）
- [ ] **F6-F1**: 创建导出组件
  - 组件：`DataExport.vue`
  - 功能：
    - 导出格式选择（Excel/CSV）
    - 导出进度条
    - 下载链接
  - 文件：`frontend/metric-app/src/components/MetricMarket/DataExport.vue`

- [ ] **F6-F2**: 轮询导出状态
  - 每2秒查询一次任务状态
  - 完成后显示下载按钮

##### 数据库任务（0人日）
- [ ] **F6-D1**: 创建导出任务表
  ```sql
  CREATE TABLE data_export_task (
    task_id VARCHAR(36) PRIMARY KEY,
    metric_codes TEXT,
    status VARCHAR(20) NOT NULL,
    file_url VARCHAR(500),
    created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_time DATETIME
  );
  ```

##### 测试要点
- [ ] 小数据量导出（<1000行）
- [ ] 大数据量导出（>10万行）
- [ ] 异步任务状态准确性
- [ ] 文件下载完整性
- [ ] 并发导出处理

##### 依赖关系
- 依赖：F1（指标市场查询）
- 被依赖：无

---

### F7: 版本更新

**API端点**: `PUT /v1/metric/versions/{id}`
**功能描述**: 更新历史版本的元数据（备注、标签等）
**预计工时**: 2人日

#### 任务分解

##### 后端任务（1人日）
- [ ] **F7-B1**: 实现Service层 `MetricVersionService.updateVersion()`
  - 只允许更新非关键字段（remark, tags）
  - 不允许修改metric_code, formula等核心字段
  - 文件：`backend/.../service/impl/MetricVersionServiceImpl.java`

- [ ] **F7-B2**: 实现Controller接口
  - 端点：`PUT /v1/metric/versions/{id}`
  - 文件：`backend/.../controller/MetricVersionController.java`

##### 前端任务（1人日）
- [ ] **F7-F1**: 创建版本编辑对话框
  - 组件：`VersionEditDialog.vue`
  - 功能：
    - 备注编辑
    - 标签管理
    - 保存按钮
  - 文件：`frontend/metric-app/src/components/Metric/VersionEditDialog.vue`

- [ ] **F7-F2**: 集成到版本列表
  - 添加"编辑"按钮
  - 文件：`frontend/metric-app/src/views/Metric/Version.vue`

##### 测试要点
- [ ] 更新备注
- [ ] 更新标签
- [ ] 禁止修改核心字段
- [ ] 版本数据完整性

##### 依赖关系
- 依赖：现有版本管理功能
- 被依赖：无

---

### F8: 版本对比

**API端点**: `GET /v1/metric/versions/diff`
**功能描述**: 对比两个版本之间的差异
**预计工时**: 2人日

#### 任务分解

##### 后端任务（1人日）
- [ ] **F8-B1**: 实现Service层（已在F5-B2完成）
  - 方法：`compareVersions(versionId1, versionId2)`
  - 返回：差异字段列表

- [ ] **F8-B2**: 实现Controller接口
  - 端点：`GET /v1/metric/versions/diff?versionId1=xxx&versionId2=xxx`
  - 文件：`backend/.../controller/MetricVersionController.java`

##### 前端任务（1人日）
- [ ] **F8-F1**: 创建版本对比组件（已在F5-F2完成）
  - 组件：`VersionDiff.vue`

- [ ] **F8-F2**: 集成到版本列表
  - 添加"对比"按钮
  - 选择两个版本进行对比
  - 文件：`frontend/metric-app/src/views/Metric/Version.vue`

##### 测试要点
- [ ] 相邻版本对比
- [ ] 跨版本对比
- [ ] 差异高亮准确性
- [ ] JSON Diff视图

##### 依赖关系
- 依赖：F5（版本回滚）
- 被依赖：无

---

## 🔷 P2 - 增强功能（可选）

### F9: 数据质量检查

**API端点**: `POST /v1/data-quality/check`
**功能描述**: 检查指标数据质量（完整性、准确性、一致性）
**预计工时**: 3人日

#### 任务分解

##### 后端任务（2人日）
- [ ] **F9-B1**: 创建数据质量检查规则引擎
  - 文件：`backend/.../service/impl/DataQualityServiceImpl.java`
  - 规则类型：
    - 完整性检查：NULL值、缺失数据
    - 准确性检查：数值范围、数据类型
    - 一致性检查：维度值是否在维度表中

- [ ] **F9-B2**: 创建请求/响应DTO
  - `DataQualityCheckRequest`: metricCode, checkType, timeRange
  - `DataQualityCheckResponse`: issues, score, summary
  - 文件：`backend/.../dto/DataQualityCheck*.java`

- [ ] **F9-B3**: 实现Controller接口
  - 端点：`POST /v1/data-quality/check`
  - 文件：`backend/.../controller/DataQualityController.java`（新增）

##### 前端任务（1人日）
- [ ] **F9-F1**: 创建数据质量检查页面
  - 组件：`DataQualityCheck.vue`
  - 功能：
    - 指标选择
    - 检查规则配置
    - 检查结果展示
    - 问题明细列表
  - 文件：`frontend/metric-app/src/views/DataQuality/Check.vue`

##### 测试要点
- [ ] 完整性检查
- [ ] 准确性检查
- [ ] 一致性检查
- [ ] 性能测试（大数据量）

##### 依赖关系
- 依赖：无
- 被依赖：无

---

## 🔸 P3 - 辅助功能（低优先级）

### F10: 缓存统计

**API端点**: `GET /v1/cache/stats`
**功能描述**: 查询缓存命中率、内存使用等统计信息
**预计工时**: 1人日

#### 任务分解

##### 后端任务（0.5人日）
- [ ] **F10-B1**: 实现缓存统计Service
  - 方法：`getCacheStats()`
  - 返回：命中率、内存使用、缓存条目数
  - 文件：`backend/.../service/impl/CacheManagementServiceImpl.java`

- [ ] **F10-B2**: 实现Controller接口
  - 端点：`GET /v1/cache/stats`
  - 文件：`backend/.../controller/ConfigController.java`

##### 前端任务（0.5人日）
- [ ] **F10-F1**: 创建缓存统计页面
  - 组件：`CacheStats.vue`
  - 功能：
    - 统计卡片展示
    - 图表可视化（ECharts）
    - 刷新按钮
  - 文件：`frontend/metric-app/src/views/System/CacheStats.vue`

##### 测试要点
- [ ] 统计数据准确性
- [ ] 实时性

##### 依赖关系
- 依赖：无
- 被依赖：无

---

## 🔄 代码重构任务（优先级：P0）

### R1: 指标选择器组件重构（统一复合指标和指标超市）

**问题描述**：
- 复合指标定义和指标超市都使用指标选择功能
- 当前实现重复：MetricSelectorDialog vs Query.vue中的选择逻辑
- 差异只在：单选vs多选，配置需求不同

**重构收益**：
- ✅ 代码复用，减少重复
- ✅ 统一交互体验
- ✅ 便于维护和扩展

**重构方案**：

#### 创建通用MetricSelector组件

##### 后端任务（0人日）
- 无需修改后端

##### 前端任务（1.5人日）

- [ ] **R1-F1**: 创建通用指标选择器组件
  - 组件：`MetricSelector.vue`（通用版本）
  - 功能：
    - 支持两种模式：`mode="single"` | `mode="multiple"`
    - 单选模式：对话框形式，选择后返回单个指标
    - 多选模式：侧边栏形式，支持批量选择、拖拽排序
    - 搜索、过滤、分页（复用现有逻辑）
    - 排除已选指标（excludeCodes prop）
  - 文件：`frontend/metric-app/src/components/Metric/MetricSelector.vue`

- [ ] **R1-F2**: 创建指标配置组件（仅复合指标使用）
  - 组件：`MetricConfig.vue`
  - 功能：
    - 别名编辑
    - 时间偏移配置
    - 币种折算配置
    - 仅在复合指标定义时显示
  - 文件：`frontend/metric-app/src/components/Metric/MetricConfig.vue`

- [ ] **R1-F3**: 重构复合指标定义页面
  - 使用新的通用MetricSelector（单选模式）
  - 使用MetricConfig组件
  - 删除旧的MetricSelectorDialog
  - 文件：`frontend/metric-app/src/views/Metric/Compound/FormEnhanced.vue`

- [ ] **R1-F4**: 重构指标超市页面
  - 单指标：使用通用MetricSelector（单选模式）
  - 多指标宽表：使用通用MetricSelector（多选模式）
  - 删除重复的选择逻辑
  - 文件：`frontend/metric-app/src/views/MetricMarket/Query.vue`

##### 组件API设计

```vue
<!-- MetricSelector.vue 通用组件 -->
<template>
  <!-- 单选模式：对话框 -->
  <el-dialog v-if="mode === 'single'" v-model="visible">
    <!-- 搜索、表格、分页 -->
  </el-dialog>

  <!-- 多选模式：侧边栏 -->
  <el-drawer v-else-if="mode === 'multiple'" v-model="visible">
    <!-- 搜索、指标列表、已选区域、拖拽排序 -->
  </el-drawer>
</template>

<script setup>
const props = defineProps({
  mode: {
    type: String,
    default: 'single', // 'single' | 'multiple'
    validator: (val) => ['single', 'multiple'].includes(val)
  },
  excludeCodes: Array,
  maxSelect: {
    type: Number,
    default: Infinity // 多选模式下的最大选择数量
  }
})

const emit = defineEmits(['select', 'update:modelValue'])
</script>
```

**使用示例**：

```vue
<!-- 复合指标定义（单选 + 配置） -->
<MetricSelector
  v-model="selectorVisible"
  mode="single"
  :exclude-codes="excludeCodes"
  @select="handleMetricSelect"
/>

<MetricConfig
  v-if="selectedMetric"
  v-model="metricConfig"
  :metric="selectedMetric"
/>

<!-- 指标超市单指标（单选，无配置） -->
<MetricSelector
  v-model="selectorVisible"
  mode="single"
  @select="handleMetricSelect"
/>

<!-- 指标超市多指标宽表（多选，无配置） -->
<MetricSelector
  v-model="selectorVisible"
  mode="multiple"
  :max-select="10"
  @select="handleMetricsSelect"
/>
```

##### SQL生成差异（不在这个重构中处理）

**复合指标定义**（在F2中处理）：
```sql
-- DELETE + INSERT模式
DELETE FROM metric_calc_result WHERE metric_code = 'COMPOUND_METRIC_1';
INSERT INTO metric_calc_result (...)
SELECT
  DIM.customer_no,
  (M1.metric_value / M2.metric_value) * 100 AS metric_value  -- 公式计算
FROM (维度脊柱) DIM
LEFT JOIN (...) M1 ON ...
LEFT JOIN (...) M2 ON ...;
```

**指标超市宽表**（在F3中处理）：
```sql
-- SELECT查询模式
SELECT
  DIM.customer_no,
  DIM.data_date,
  M1.metric_value AS LOAN_BALANCE,     -- 直接作为字段
  M2.metric_value AS DEPOSIT_AMOUNT,
  M3.metric_value AS INTEREST_AMOUNT
FROM (维度脊柱) DIM
LEFT JOIN (...) M1 ON ...
LEFT JOIN (...) M2 ON ...
LEFT JOIN (...) M3 ON ...;
```

##### 测试要点
- [ ] 单选模式：选择、取消、排除已选
- [ ] 多选模式：批量选择、拖拽排序、最大数量限制
- [ ] 搜索功能：编码、名称搜索
- [ ] 分页功能
- [ ] 配置组件：别名、时间偏移、币种折算

##### 依赖关系
- 依赖：无
- 被依赖：
  - F2（指标下钻分析）- 可复用
  - F3（多指标报表生成）- 可复用

##### 重构前后对比

**重构前**：
```
MetricSelectorDialog.vue  (仅复合指标用)
Query.vue 选择逻辑         (仅指标超市用)
→ 重复代码，不统一
```

**重构后**：
```
MetricSelector.vue         (通用，单选/多选)
  ├─ 单选模式：对话框
  └─ 多选模式：侧边栏

MetricConfig.vue           (复合指标配置)
  ├─ 别名编辑
  ├─ 时间偏移
  └─ 币种折算

复合指标定义 → MetricSelector(single) + MetricConfig
指标超市单指标 → MetricSelector(single)
指标超市多指标 → MetricSelector(multiple)
→ 代码复用，统一体验
```

---

## 📅 开发计划

### Sprint 1: P0核心功能（2026-03-07 ~ 2026-03-15，9个工作日）

**目标**: 完成F1-F5 + R1，核心业务闭环

| 日期 | 功能 | 负责人 | 产出 |
|------|------|--------|------|
| 03-07 | **R1: 指标选择器组件重构** | 前端 | 通用组件、复用代码 |
| 03-08 ~ 03-09 | F1: 指标市场查询 | 后端 | API、DTO、Service、Controller |
| 03-10 ~ 03-12 | F2: 指标下钻分析 | 前后端 | API、下钻组件 |
| 03-13 ~ 03-14 | F3: 多指标报表生成 | 前后端 | API、报表配置组件 |
| 03-15 | F4 + F5 | 后端 | 维度脊柱、版本回滚 |

**里程碑**: 03-15 P0功能全部完成，可进行内部演示

### Sprint 2: P1重要功能（2026-03-16 ~ 2026-03-20，5个工作日）

**目标**: 完成F6-F8，增强用户体验

| 日期 | 功能 | 负责人 | 产出 |
|------|------|--------|------|
| 03-16 ~ 03-17 | F6: 数据导出 | 前后端 | 异步导出、文件存储 |
| 03-18 ~ 03-19 | F7 + F8: 版本管理 | 前后端 | 版本更新、对比 |
| 03-20 | 集成测试 | QA | 测试报告 |

**里程碑**: 03-20 P1功能全部完成

### Sprint 3: P2+P3增强功能（2026-03-21 ~ 2026-03-30，10个工作日）

**目标**: 完成F9-F10，系统完善

| 日期 | 功能 | 负责人 | 产出 |
|------|------|--------|------|
| 03-21 ~ 03-25 | F9: 数据质量检查 | 前后端 | 质量检查页面 |
| 03-26 ~ 03-27 | F10: 缓存统计 | 前后端 | 缓存监控页面 |
| 03-28 ~ 03-30 | 系统测试+优化 | 全员 | 测试报告、性能优化 |

**里程碑**: 03-30 所有计划功能完成

---

## 🔗 依赖关系图

```
R1 (指标选择器组件重构) ← 第一优先级
  ├─→ F1 (指标市场查询)
  │     ├─→ F2 (下钻分析)
  │     │     └─→ F3 (多指标报表)
  │     └─→ F4 (维度脊柱)
  │
  F5 (版本回滚)
    ├─→ F7 (版本更新)
    └─→ F8 (版本对比)

  F6 (数据导出)
    └─→ 依赖 F1

  F9 (数据质量检查) - 独立
  F10 (缓存统计) - 独立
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
