/**
 * 预警规则应用工具函数
 *
 * 说明：
 * - 本文件提供预警规则检查和应用的工具函数
 * - 各组件可以通过这些函数应用预警规则
 * - 支持自动预警级别判断和预警信息生成
 */

import {
  regulatoryIndicatorRules,
  liquidityRiskRules,
  operationalRiskRules,
  financialAlertRules,
  creditRatingDowngradeRules,
  overdueRiskRules,
  alertLevelConfig
} from '@/config/alertRules'

/**
 * 根据规则检查指标值并返回预警级别
 * @param {String} ruleCode - 规则代码
 * @param {Number} currentValue - 当前指标值
 * @param {Object} extraData - 额外数据（可选）
 * @returns {Object} 预警信息 { level, message, color, icon }
 */
export function checkAlertLevel(ruleCode, currentValue, extraData = {}) {
  // 获取所有规则
  const allRules = {
    ...regulatoryIndicatorRules,
    ...liquidityRiskRules,
    ...operationalRiskRules
  }

  const rule = allRules[ruleCode]

  if (!rule) {
    return {
      level: 'info',
      message: '规则未配置',
      color: alertLevelConfig.info.color,
      icon: alertLevelConfig.info.icon
    }
  }

  // 如果规则有阈值配置
  if (rule.thresholds) {
    const { thresholds } = rule

    // 判断指标值与阈值的关系
    let alertLevel = 'normal'

    // 对于率和比例，数值越低越严重的指标
    if (rule.name && (
      rule.name.includes('率') ||
      rule.name.includes('比例') ||
      rule.name.includes('覆盖率') ||
      rule.name.includes('充足率')
    )) {
      if (currentValue <= thresholds.critical) {
        alertLevel = 'critical'
      } else if (currentValue <= thresholds.alert) {
        alertLevel = 'alert'
      } else if (currentValue <= thresholds.warning) {
        alertLevel = 'warning'
      } else if (currentValue >= thresholds.normal) {
        alertLevel = 'normal'
      }
    }
    // 对于绝对值，可能越高或越低越严重
    else {
      if (thresholds.critical !== undefined && currentValue >= thresholds.critical) {
        alertLevel = 'critical'
      } else if (thresholds.alert !== undefined && currentValue >= thresholds.alert) {
        alertLevel = 'alert'
      } else if (thresholds.warning !== undefined && currentValue >= thresholds.warning) {
        alertLevel = 'warning'
      } else if (thresholds.normal !== undefined && currentValue <= thresholds.normal) {
        alertLevel = 'normal'
      }
    }

    const config = alertLevelConfig[alertLevel] || alertLevelConfig.info

    return {
      level: alertLevel,
      message: getAlertMessage(rule, alertLevel, currentValue),
      color: config.color,
      icon: config.icon,
      threshold: thresholds
    }
  }

  // 如果规则有条件配置（用于复杂规则判断）
  if (rule.conditions && extraData) {
    return checkConditionBasedRule(rule, extraData)
  }

  return {
    level: 'info',
    message: '规则未配置阈值',
    color: alertLevelConfig.info.color,
    icon: alertLevelConfig.info.icon
  }
}

/**
 * 检查基于条件的规则
 * @param {Object} rule - 规则对象
 * @param {Object} data - 数据对象
 * @returns {Object} 预警信息
 */
function checkConditionBasedRule(rule, data) {
  const { conditions, alertLevel: defaultLevel = 'warning' } = rule
  const alerts = []

  // 检查每个条件
  Object.keys(conditions).forEach(key => {
    const expectedValue = conditions[key]
    const actualValue = data[key]

    if (expectedValue !== undefined && actualValue !== undefined) {
      if (typeof expectedValue === 'number') {
        if (actualValue >= expectedValue) {
          alerts.push(`${key}: ${actualValue} (阈值: ${expectedValue})`)
        }
      } else if (typeof expectedValue === 'boolean') {
        if (actualValue === expectedValue) {
          alerts.push(`${key}: ${actualValue}`)
        }
      } else if (Array.isArray(expectedValue)) {
        if (expectedValue.includes(actualValue)) {
          alerts.push(`${key}: ${actualValue}`)
        }
      }
    }
  })

  if (alerts.length > 0) {
    const config = alertLevelConfig[defaultLevel] || alertLevelConfig.warning
    return {
      level: defaultLevel,
      message: alerts.join('; '),
      color: config.color,
      icon: config.icon,
      details: alerts
    }
  }

  return {
    level: 'info',
    message: '条件检查通过',
    color: alertLevelConfig.info.color,
    icon: alertLevelConfig.info.icon
  }
}

/**
 * 生成预警消息
 * @param {Object} rule - 规则对象
 * @param {String} level - 预警级别
 * @param {Number} value - 指标值
 * @returns {String} 预警消息
 */
function getAlertMessage(rule, level, value) {
  const levelNames = {
    info: '信息提示',
    warning: '预警',
    alert: '报警',
    critical: '严重',
    normal: '正常'
  }

  if (rule.thresholds) {
    const { thresholds } = rule
    let thresholdText = ''

    if (level === 'critical' && thresholds.critical !== undefined) {
      thresholdText = `（阈值: ${thresholds.critical}${rule.name.includes('率') || rule.name.includes('比例') ? '%' : ''}）`
    } else if (level === 'alert' && thresholds.alert !== undefined) {
      thresholdText = `（阈值: ${thresholds.alert}${rule.name.includes('率') || rule.name.includes('比例') ? '%' : ''}）`
    } else if (level === 'warning' && thresholds.warning !== undefined) {
      thresholdText = `（阈值: ${thresholds.warning}${rule.name.includes('率') || rule.name.includes('比例') ? '%' : ''}）`
    }

    return `${levelNames[level]}: ${rule.name}当前值为${value}${rule.name.includes('率') || rule.name.includes('比例') ? '%' : ''}${thresholdText}`
  }

  return `${levelNames[level]}: ${rule.name}`
}

/**
 * 批量检查指标并返回预警列表
 * @param {Array} indicators - 指标数组 [{code, value, extraData}]
 * @returns {Array} 预警列表
 */
export function batchCheckAlerts(indicators) {
  const alerts = []

  indicators.forEach(indicator => {
    const result = checkAlertLevel(
      indicator.code,
      indicator.value,
      indicator.extraData || {}
    )

    if (result.level !== 'normal' && result.level !== 'info') {
      alerts.push({
        ruleCode: indicator.code,
        ruleName: indicator.name,
        currentValue: indicator.value,
        ...result
      })
    }
  })

  // 按预警级别排序（critical > alert > warning）
  const levelOrder = { critical: 4, alert: 3, warning: 2, info: 1 }
  alerts.sort((a, b) => levelOrder[b.level] - levelOrder[a.level])

  return alerts
}

/**
 * 根据当前值获取标签类型
 * @param {String} ruleCode - 规则代码
 * @param {Number} currentValue - 当前值
 * @returns {String} 标签类型
 */
export function getAlertTagType(ruleCode, currentValue) {
  const result = checkAlertLevel(ruleCode, currentValue)
  const typeMap = {
    critical: 'danger',
    alert: 'danger',
    warning: 'warning',
    info: 'info',
    normal: 'success'
  }
  return typeMap[result.level] || 'info'
}

/**
 * 格式化预警信息用于显示
 * @param {Object} alertInfo - 预警信息对象
 * @returns {String} 格式化的预警信息
 */
export function formatAlertInfo(alertInfo) {
  const { level, message, color } = alertInfo
  return `[${level.toUpperCase()}] ${message}`
}

/**
 * 生成预警报告
 * @param {Array} alerts - 预警数组
 * @returns {Object} 报告对象
 */
export function generateAlertReport(alerts) {
  const summary = {
    total: alerts.length,
    critical: alerts.filter(a => a.level === 'critical').length,
    alert: alerts.filter(a => a.level === 'alert').length,
    warning: alerts.filter(a => a.level === 'warning').length,
    info: alerts.filter(a => a.level === 'info').length
  }

  const report = {
    generateTime: new Date().toISOString(),
    summary,
    alerts,
    recommendations: generateRecommendations(alerts)
  }

  return report
}

/**
 * 生成处理建议
 * @param {Array} alerts - 预警数组
 * @returns {Array} 建议数组
 */
function generateRecommendations(alerts) {
  const recommendations = []

  alerts.forEach(alert => {
    if (alert.level === 'critical') {
      recommendations.push({
        priority: '紧急',
        alert: alert.ruleName,
        recommendation: '立即启动应急预案，采取措施将指标控制在合规范围内',
        responsible: '风险管理部门',
        deadline: '4小时内'
      })
    } else if (alert.level === 'alert') {
      recommendations.push({
        priority: '高',
        alert: alert.ruleName,
        recommendation: '尽快分析原因并制定处置方案',
        responsible: '相关业务部门',
        deadline: '24小时内'
      })
    } else if (alert.level === 'warning') {
      recommendations.push({
        priority: '中',
        alert: alert.ruleName,
        recommendation: '持续关注指标变化趋势，做好风险预案',
        responsible: '监控部门',
        deadline: '72小时内'
      })
    }
  })

  return recommendations
}

/**
 * 导出预警规则到Excel格式
 * @returns {Array} 规则列表
 */
export function exportAlertRules() {
  const rules = {
    regulatory: Object.values(regulatoryIndicatorRules),
    liquidity: Object.values(liquidityRiskRules),
    operational: Object.values(operationalRiskRules),
    financial: Object.values(financialAlertRules),
    creditRating: Object.values(creditRatingDowngradeRules),
    overdue: Object.values(overdueRiskRules)
  }

  const exportList = []

  Object.keys(rules).forEach(category => {
    rules[category].forEach(rule => {
      exportList.push({
        '规则代码': rule.code,
        '规则名称': rule.name,
        '预警级别': 'info/warning/alert/critical',
        '监测频率': rule.frequency || '按需',
        '阈值配置': rule.thresholds ? JSON.stringify(rule.thresholds) : (rule.conditions ? JSON.stringify(rule.conditions) : '-'),
        '数据来源': rule.dataSource || '-',
        '计算公式': rule.formula || '-',
        '规则描述': rule.description || '-'
      })
    })
  })

  return exportList
}

/**
 * 获取规则配置详情
 * @param {String} ruleCode - 规则代码
 * @returns {Object} 规则详情
 */
export function getRuleDetail(ruleCode) {
  const allRules = {
    ...regulatoryIndicatorRules,
    ...liquidityRiskRules,
    ...operationalRiskRules,
    ...financialAlertRules,
    ...creditRatingDowngradeRules,
    ...overdueRiskRules
  }

  const rule = allRules[ruleCode]

  if (!rule) {
    return null
  }

  return {
    ...rule,
    alertLevelConfig: alertLevelConfig
  }
}

/**
 * 验证数据是否符合规则要求
 * @param {String} ruleCode - 规则代码
 * @param {Object} data - 数据对象
 * @returns {Object} 验证结果 { valid, errors, warnings }
 */
export function validateDataWithRule(ruleCode, data) {
  const result = {
    valid: true,
    errors: [],
    warnings: []
  }

  const ruleDetail = getRuleDetail(ruleCode)

  if (!ruleDetail) {
    result.valid = false
    result.errors.push(`规则不存在: ${ruleCode}`)
    return result
  }

  // 检查数据完整性
  if (ruleCode.startsWith('R') && ruleDetail.dataSource) {
    // 监管指标需要分子分母数据
    if (data.numeratorValue === undefined || data.denominatorValue === undefined) {
      result.warnings.push('缺少分子或分母数据')
    }
  }

  // 检查数值范围
  if (data.indicatorValue !== undefined) {
    const alertCheck = checkAlertLevel(ruleCode, data.indicatorValue)
    if (alertCheck.level === 'critical' || alertCheck.level === 'alert') {
      result.warnings.push(alertCheck.message)
    }
  }

  return result
}
