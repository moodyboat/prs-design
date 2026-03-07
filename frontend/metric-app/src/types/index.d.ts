/**
 * 指标相关类型定义
 */

/**
 * 基础指标信息
 */
export interface MetricBaseInfo {
  id?: number
  metricCode: string
  metricName: string
  metricType: 'BASE' | 'COMPOUND' | 'DERIVED'
  metricLevel: number
  factTableCode?: string
  formulaExpression?: string
  componentMetricIds?: string
  aggregationFunction?: string
  aggregationColumn?: string
  metricUnit?: string
  metricDimension?: string
  isActive?: number
  createdBy?: string
  createdTime?: string
  updatedTime?: string
  isDeleted?: number
}

/**
 * 分页查询参数
 */
export interface PageParams {
  current: number
  size: number
  total?: number
}

/**
 * 分页查询结果
 */
export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

/**
 * 维度信息
 */
export interface DimensionInfo {
  id?: number
  dimTableCode: string
  dimTableName: string
  dimFieldCode: string
  dimFieldName: string
  dataType: string
  isPrimaryKey?: number
  isDeleted?: number
}

/**
 * 维度关联信息
 */
export interface DimensionRelation {
  id?: number
  parentTableCode: string
  parentFieldCode: string
  childTableCode: string
  childFieldCode: string
  relationType: 'ONE_TO_ONE' | 'ONE_TO_MANY' | 'MANY_TO_MANY'
  joinCondition?: string
  isDeleted?: number
}

/**
 * 事实表信息
 */
export interface FactTableInfo {
  id?: number
  tableCode: string
  tableName: string
  dataSourceId?: number
  tableType?: string
  rowCount?: number
  lastSyncTime?: string
  isDeleted?: number
}

/**
 * 字段定义
 */
export interface FieldDef {
  id?: number
  tableCode: string
  fieldCode: string
  fieldName: string
  dataType: string
  isPrimaryKey?: number
  isRequired?: number
  defaultValue?: string
  isDeleted?: number
}

/**
 * 数据源配置
 */
export interface DataSourceConfig {
  id?: number
  sourceName: string
  sourceType: 'MYSQL' | 'POSTGRESQL' | 'ORACLE'
  host: string
  port: number
  databaseName: string
  username: string
  password?: string
  isActive?: number
  isDeleted?: number
}

/**
 * API响应结果
 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data?: T
  timestamp?: number
}

/**
 * 统一响应结构
 */
export interface Result<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

/**
 * 维度表定义
 */
export interface DimTableDef {
  id?: number
  tableCode: string
  tableName: string
  tableType?: string
  dimensionType?: string
  rowCount?: number
  isDeleted?: number
}

/**
 * 维度字段定义
 */
export interface DimFieldDef {
  id?: number
  tableCode: string
  fieldCode: string
  fieldName: string
  dataType: string
  isPrimaryKey?: number
  isDeleted?: number
}

/**
 * 脚本信息
 */
export interface ScriptInfo {
  id?: number
  scriptCode: string
  scriptName: string
  scriptType: string
  metricCode?: string
  scriptContent?: string
  isActive?: number
  isDeleted?: number
}

/**
 * 指标计算结果
 */
export interface MetricCalcResult {
  id?: number
  metricCode: string
  metricName: string
  dataDate?: string
  etlDate?: string
  dimensionValues?: string
  dimensionHash?: string
  metricValue?: number
  isDeleted?: number
}

/**
 * 表单提交响应
 */
export interface FormResponse {
  success: boolean
  message: string
  data?: any
}
