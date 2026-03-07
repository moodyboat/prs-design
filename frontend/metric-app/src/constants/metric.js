/**
 * 指标相关常量
 * <p>
 * 统一管理所有指标类型相关的常量，避免硬编码
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-07
 */

/**
 * 指标类型枚举
 */
export const MetricType = {
  BASE: 'BASE',
  COMPOUND: 'COMPOUND',
  DERIVED: 'DERIVED'
}

/**
 * 指标类型选项列表
 * 用于 el-select 的选项
 */
export const MetricTypeOptions = [
  { label: '基础指标', value: MetricType.BASE },
  { label: '复合指标', value: MetricType.COMPOUND },
  { label: '派生指标', value: MetricType.DERIVED }
]

/**
 * 指标层级枚举
 */
export const MetricLevel = {
  L0: 0,
  L1: 1,
  L2: 2
}

/**
 * 指标层级选项列表
 */
export const MetricLevelOptions = [
  { label: 'L0 基础指标', value: MetricLevel.L0 },
  { label: 'L1 复合指标', value: MetricLevel.L1 },
  { label: 'L2 高级指标', value: MetricLevel.L2 }
]
