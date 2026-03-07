/**
 * 聚合函数相关常量
 * <p>
 * 统一管理所有聚合函数相关的常量，避免硬编码
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-07
 */

/**
 * 聚合函数枚举
 */
export const AggregationFunction = {
  SUM: 'SUM',
  AVG: 'AVG',
  COUNT: 'COUNT',
  MIN: 'MIN',
  MAX: 'MAX',
  DISTINCT_COUNT: 'DISTINCT_COUNT'
}

/**
 * 聚合函数选项列表
 * 用于 el-select 的选项
 */
export const AggregationFunctionOptions = [
  { label: '求和 (SUM)', value: AggregationFunction.SUM },
  { label: '平均 (AVG)', value: AggregationFunction.AVG },
  { label: '计数 (COUNT)', value: AggregationFunction.COUNT },
  { label: '去重计数 (DISTINCT_COUNT)', value: AggregationFunction.DISTINCT_COUNT },
  { label: '最小值 (MIN)', value: AggregationFunction.MIN },
  { label: '最大值 (MAX)', value: AggregationFunction.MAX }
]
