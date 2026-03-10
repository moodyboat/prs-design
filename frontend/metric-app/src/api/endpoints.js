/**
 * 统一 API 端点配置
 *
 * 集中管理所有 API 端点 URL，支持：
 * 1. URL 集中管理
 * 2. 函数式 URL 生成（支持参数化）
 * 3. API 版本统一管理
 * 4. 易于维护和重构
 *
 * @author Claude Code
 * @since 2026-03-10
 */

// ========== API 版本配置 ==========
const API_VERSION = '/v1'

// ========== 维度管理端点 ==========
export const DIMENSION = {
  table: {
    // 列表查询
    list: `${API_VERSION}/dimension/table/list`,
    // 详情查询
    detail: (id) => `${API_VERSION}/dimension/table/${id}`,
    // 创建
    create: `${API_VERSION}/dimension/table`,
    // 更新
    update: `${API_VERSION}/dimension/table`,
    // 删除
    delete: (id) => `${API_VERSION}/dimension/table/${id}`,
    // 预览
    preview: (id) => `${API_VERSION}/dimension/table/preview/${id}`,
    // ❌ 已删除：syncSchema 端点属于事实表（FACT_TABLE.syncSchema）
    // 维度列表查询（新功能）
    dimensionList: `${API_VERSION}/dimension/table/dimension-list`,
    // 生成维度 SQL
    generateSql: `${API_VERSION}/dimension/table/generate-sql`,
    // 执行维度 SQL 查询
    executeQuery: `${API_VERSION}/dimension/table/execute-query`,
    // 生成维度脊柱 SQL
    generateSpineSql: `${API_VERSION}/dimension/table/generate-spine-sql`
  },

  field: {
    // 列表查询
    list: `${API_VERSION}/dimension/field/list`,
    // 详情查询
    detail: (id) => `${API_VERSION}/dimension/field/${id}`,
    // 创建
    create: `${API_VERSION}/dimension/field`,
    // 更新
    update: `${API_VERSION}/dimension/field`,
    // 删除
    delete: (id) => `${API_VERSION}/dimension/field/${id}`,
    // 批量更新
    batchUpdate: `${API_VERSION}/dimension/field/batch`,
    // 同步表字段
    sync: (tableCode) => `${API_VERSION}/dimension/field/sync/${tableCode}`
  },

  relation: {
    // 列表查询
    list: `${API_VERSION}/dimension/relation/list`,
    // 详情查询
    detail: (id) => `${API_VERSION}/dimension/relation/${id}`,
    // 创建
    create: `${API_VERSION}/dimension/relation`,
    // 更新（✅ 修复：id 需要在 URL 路径中）
    update: (id) => `${API_VERSION}/dimension/relation/${id}`,
    // 删除
    delete: (id) => `${API_VERSION}/dimension/relation/${id}`,
    // 批量更新顺序
    batchUpdateOrder: `${API_VERSION}/dimension/relation/batch-update-order`,
    // 启用/停用
    toggleStatus: (id) => `${API_VERSION}/dimension/relation/${id}/toggle-status`
  }
}

// ========== 事实表管理端点 ==========
export const FACT_TABLE = {
  // 列表查询
  list: `${API_VERSION}/fact/table/list`,
  // 详情查询
  detail: (id) => `${API_VERSION}/fact/table/${id}`,
  // 创建
  create: `${API_VERSION}/fact/table`,
  // 更新
  update: `${API_VERSION}/fact/table`,
  // 删除
  delete: (id) => `${API_VERSION}/fact/table/${id}`,
  // 同步表结构
  syncSchema: (tableCode) => `${API_VERSION}/fact/table/sync-schema/${tableCode}`,
  // 预览
  preview: (id) => `${API_VERSION}/fact/table/preview/${id}`,
  // 数据质量检核
  qualityCheck: (tableCode) => `${API_VERSION}/fact/table/quality-check/${tableCode}`
}

export const DATA_FIELD = {
  // 列表查询
  list: `${API_VERSION}/data-table/field/list`,
  // 详情查询
  detail: (id) => `${API_VERSION}/data-table/field/${id}`,
  // 创建
  create: `${API_VERSION}/data-table/field`,
  // 更新
  update: `${API_VERSION}/data-table/field`,
  // 删除
  delete: (id) => `${API_VERSION}/data-table/field/${id}`,
  // 批量更新
  batchUpdate: `${API_VERSION}/data-table/field/batch`
}

// ========== 指标管理端点 ==========
export const METRIC = {
  base: {
    // 列表查询（支持类型过滤）
    list: `${API_VERSION}/metric/base/list`,
    // 详情查询
    detail: (id) => `${API_VERSION}/metric/base/${id}`,
    // 创建
    create: `${API_VERSION}/metric/base`,
    // 更新
    update: (id) => `${API_VERSION}/metric/base/${id}`,
    // 删除
    delete: (id) => `${API_VERSION}/metric/base/${id}`,
    // 生成 SQL
    generateSql: (metricCode) => `${API_VERSION}/metric/base/generate-sql/${metricCode}`,
    // 根据事实表查询指标
    listByFact: (factTableCode) => `${API_VERSION}/metric/base/list-by-fact/${factTableCode}`
  },

  script: {
    // 列表查询
    list: `${API_VERSION}/metric/script/list`,
    // 详情查询
    detail: (id) => `${API_VERSION}/metric/script/${id}`,
    // 创建
    create: `${API_VERSION}/metric/script`,
    // 更新
    update: `${API_VERSION}/metric/script`,
    // 删除
    delete: (id) => `${API_VERSION}/metric/script/${id}`
    // ❌ 已删除：toggleStatus 端点不存在，且前端未使用
  },

  layerScript: {
    // 列表查询
    list: `${API_VERSION}/metric/layer-script/list`,
    // 详情查询
    detail: (id) => `${API_VERSION}/metric/layer-script/${id}`,
    // 创建
    create: `${API_VERSION}/metric/layer-script`,
    // 更新
    update: `${API_VERSION}/metric/layer-script`,
    // 删除
    delete: (id) => `${API_VERSION}/metric/layer-script/${id}`
  },

  calcResult: {
    // 列表查询
    list: `${API_VERSION}/metric/calc/list`,
    // 详情查询
    detail: (id) => `${API_VERSION}/metric/calc/result/${id}`,
    // 计算
    calculate: `${API_VERSION}/metric/calc/calculate`,
    // 批量计算
    batchCalculate: `${API_VERSION}/metric/calc/batch-calculate`
  },

  market: {
    // 列表查询（用于选择器）
    list: `${API_VERSION}/metric/market/list`,
    // 单指标查询
    querySingle: `${API_VERSION}/metric/market/query-single`,
    // 宽表查询
    queryWide: `${API_VERSION}/metric/market/query-wide`,
    // ✅ 多指标查询（后端使用 multi-report）
    multiReport: `${API_VERSION}/metric/market/multi-report`,
    // 复杂条件查询
    query: `${API_VERSION}/metric/market/query`,
    // 查询指标支持的维度列表
    dimensions: (metricCode) => `${API_VERSION}/metric/market/dimensions/${metricCode}`,
    // 导出数据
    export: `${API_VERSION}/metric/market/export`,
    // 指标下钻分析
    drillDown: `${API_VERSION}/metric/market/drill-down`,
    // 多指标报表生成
    generateReport: `${API_VERSION}/metric/market/generate-report`
    // ❌ 删除未使用的端点：trend, queryTree (后端未实现，前端也未使用)
  },

  version: {
    // 列表查询（分页）
    list: `${API_VERSION}/metric/version/list`,
    // 分页查询
    page: `${API_VERSION}/metric/version/page`,
    // 详情查询
    detail: (id) => `${API_VERSION}/metric/version/${id}`,
    // 创建
    create: `${API_VERSION}/metric/version`,
    // 更新
    update: (id) => `${API_VERSION}/metric/version/${id}`,
    // 删除
    delete: (id) => `${API_VERSION}/metric/version/${id}`,
    // 查询版本历史
    history: (metricCode) => `${API_VERSION}/metric/version/history/${metricCode}`,
    // 查询当前版本
    current: (metricCode) => `${API_VERSION}/metric/version/current/${metricCode}`,
    // 对比版本
    compare: `${API_VERSION}/metric/version/compare`,
    // 回滚版本
    rollback: (id) => `${API_VERSION}/metric/version/rollback/${id}`,
    // 回滚到指定版本（带 ID）
    rollbackTo: (id) => `${API_VERSION}/metric/version/${id}/rollback`,
    // 更新版本说明
    comment: (id) => `${API_VERSION}/metric/version/comment/${id}`
  }
}

// ========== 维度脊柱端点 ==========
export const DIMENSION_SPINE = {
  // 生成 SQL
  generate: `${API_VERSION}/dimension/spine/generate`,
  // 生成 SQL（带预览）
  generateWithPreview: `${API_VERSION}/dimension/spine/generate-with-preview`,
  // 执行 SQL 预览
  preview: `${API_VERSION}/dimension/spine/preview`,
  // ❌ 已删除：previewData 端点不存在且未使用
  // 验证 SQL 语法
  validate: `${API_VERSION}/dimension/spine/validate`,
  // 获取 SQL 执行计划
  explain: `${API_VERSION}/dimension/spine/explain`,
  // 格式化 SQL
  format: `${API_VERSION}/dimension/spine/format`,
  // 执行计划（备选名称）
  explainPlan: `${API_VERSION}/dimension/spine/explain-plan`,
  // 从配置表生成 SQL
  fromConfig: (configId) => `${API_VERSION}/dimension/spine/from-config/${configId}`
}

// ========== 数据源管理端点 ==========
export const DATASOURCE = {
  // 列表查询
  list: `${API_VERSION}/datasource/list`,
  // 详情查询
  detail: (id) => `${API_VERSION}/datasource/${id}`,
  // 创建
  create: `${API_VERSION}/datasource`,
  // 更新
  update: `${API_VERSION}/datasource`,
  // 删除
  delete: (id) => `${API_VERSION}/datasource/${id}`,
  // 测试连接（通过ID）
  test: (id) => `${API_VERSION}/datasource/test/${id}`,
  // 测试连接（通过配置对象，用于表单）
  testConnection: `${API_VERSION}/datasource/test`,
  // 启用/停用
  toggleStatus: (id) => `${API_VERSION}/datasource/${id}/toggle-status`
}

// ========== 脚本管理端点 ==========
export const SCRIPT = {
  // 列表查询
  list: `${API_VERSION}/metric/script/list`,
  // 详情查询
  detail: (id) => `${API_VERSION}/metric/script/${id}`,
  // 创建
  create: `${API_VERSION}/metric/script`,
  // 更新
  update: `${API_VERSION}/metric/script`,
  // 删除
  delete: (id) => `${API_VERSION}/metric/script/${id}`,
  // 执行
  execute: (scriptCode) => `${API_VERSION}/metric/script/execute/${scriptCode}`,
  // 批量执行
  batchExecute: `${API_VERSION}/metric/script/execute-all`,
  // 查询执行日志
  executionLogs: `${API_VERSION}/metric/script-exec-log/list`
}

// ========== 缓存管理端点 ==========
export const CACHE = {
  // 获取统计
  stats: `${API_VERSION}/cache/stats`,
  // ✅ 修复：清除 Caffeine 本地缓存（后端使用 l1 命名）
  clearCaffeine: `${API_VERSION}/cache/clear/l1`,
  // ✅ 修复：清除 Redis 缓存（后端使用 l2 命名）
  clearRedis: (prefix) => `${API_VERSION}/cache/clear/l2/${prefix || ''}`,
  // 清除所有缓存
  clearAll: `${API_VERSION}/cache/clear/all`,
  // 清空缓存（通用）
  clear: `${API_VERSION}/cache/clear`,
  // ✅ 修复：预热（后端使用 warmup 不是 warm-up）
  warmUp: `${API_VERSION}/cache/warmup`
  // ❌ 已删除：config 和 updateConfig 端点不存在且未使用
}

// ========== 汇率管理端点 ==========
export const EXCHANGE_RATE = {
  // 获取可用的目标币种列表
  availableCurrencies: `${API_VERSION}/exchange-rate/available-currencies`,
  // ❌ 已删除：list 端点不存在且未使用
  // 检查汇率是否存在
  check: `${API_VERSION}/exchange-rate/check`
}

// ========== 样式配置端点 ==========
export const STYLE_CONFIG = {
  // 分组管理
  groups: {
    list: `${API_VERSION}/style-config/groups`,
    byCategory: (category) => `${API_VERSION}/style-config/groups/category/${category}`
  },
  // 配置项管理
  items: {
    list: `${API_VERSION}/style-config/items`,
    byGroup: (groupCode) => `${API_VERSION}/style-config/items/group/${groupCode}`
  },
  // 配置值管理
  values: {
    list: `${API_VERSION}/style-config/values`,
    byGroup: (groupCode) => `${API_VERSION}/style-config/values/group/${groupCode}`,
    byItem: (itemCode) => `${API_VERSION}/style-config/values/item/${itemCode}`,
    batchUpdate: `${API_VERSION}/style-config/values/batch`
  },
  // 重置配置
  reset: `${API_VERSION}/style-config/reset`,
  resetGroup: (groupCode) => `${API_VERSION}/style-config/reset/${groupCode}`,
  // 导入导出
  export: `${API_VERSION}/style-config/export`,
  import: `${API_VERSION}/style-config/import`,
  preview: `${API_VERSION}/style-config/preview`,
  // CSS 变量
  cssVariables: `${API_VERSION}/style-config/css-variables`,
  // 缓存管理
  cache: {
    clear: `${API_VERSION}/style-config/cache/clear`,
    warmup: `${API_VERSION}/style-config/cache/warmup`
  },
  // 快照管理
  snapshot: `${API_VERSION}/style-config/snapshot`,
  snapshots: `${API_VERSION}/style-config/snapshots`,
  restoreSnapshot: (id) => `${API_VERSION}/style-config/snapshot/${id}/restore`,
  deleteSnapshot: (id) => `${API_VERSION}/style-config/snapshot/${id}`
}

// ========== 系统配置端点 ==========
export const CONFIG = {
  // 获取所有配置
  all: `${API_VERSION}/config/all`,
  // 聚合函数配置
  aggregationFunctions: `${API_VERSION}/config/aggregation-functions`,
  // 数据类型配置
  dataTypes: `${API_VERSION}/config/data-types`,
  // 字段用途配置
  fieldUsages: `${API_VERSION}/config/field-usages`,
  // 指标类型配置
  metricTypes: `${API_VERSION}/config/metric-types`
}

// ========== 通用版本管理端点 ==========
export const VERSION = {
  // 获取版本列表
  list: `${API_VERSION}/version/list`,
  // 获取版本详情
  detail: (versionId) => `${API_VERSION}/version/${versionId}`,
  // 根据指标编码获取版本列表
  byMetric: (metricCode) => `${API_VERSION}/version/metric/${metricCode}`,
  // 版本对比
  compare: `${API_VERSION}/version/compare`,
  // 版本回滚
  rollback: (versionId) => `${API_VERSION}/version/rollback/${versionId}`,
  // 获取版本差异
  diff: `${API_VERSION}/version/diff`
}

// ========== 其他端点 ==========
export const MISC = {
  // 数据质量
  dataQuality: {
    check: `${API_VERSION}/data-quality/check`,
    report: `${API_VERSION}/data-quality/report`
  },

  // 样式配置
  styleConfig: {
    list: `${API_VERSION}/style-config/list`,
    save: `${API_VERSION}/style-config/save`,
    reset: `${API_VERSION}/style-config/reset`
  },

  // 汇率配置
  // ❌ 已删除：list, create, update, delete, sync 端点不存在且未使用
  // 后端只有 available-currencies 和 check 两个端点（已在 EXCHANGE_RATE 中定义）


  // 架构分析
  architecture: {
    // ✅ 修复：后端路径是 /v1/system/architecture/data
    stats: `${API_VERSION}/system/architecture/data`,
    // ✅ 修复：lineage 需要路径参数 nodeId
    lineage: (nodeId) => `${API_VERSION}/system/architecture/lineage/${nodeId}`,
    // ✅ 修复：添加 /system 前缀
    scan: `${API_VERSION}/system/architecture/scan`
  }
}

// ========== 统一导出 ==========
export default {
  DIMENSION,
  FACT_TABLE,
  DATA_FIELD,
  METRIC,
  DIMENSION_SPINE,
  DATASOURCE,
  SCRIPT,
  CACHE,
  MISC
}
