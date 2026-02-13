/**
 * 全风系统 - 内部数据模型定义
 *
 * 说明：
 * - 本文件定义系统内部使用的数据模型
 * - 不涉及外部数据接入，仅定义系统内部数据结构
 * - 所有数据模型支持模拟数据和真实数据两种模式
 */

// ==================== 一、驾驶舱数据模型 ====================

/**
 * 1.1 关键监管指标数据模型
 */
export class RegulatoryIndicatorData {
  constructor() {
    this.indicatorId = String()          // 指标ID
    this.indicatorCode = String()        // 指标编码
    this.indicatorName = String()        // 指标名称
    this.calcDate = Date()               // 计算日期
    this.indicatorValue = Number()       // 指标值
    this.numeratorValue = Number()       // 分子值
    this.denominatorValue = Number()     // 分母值
    this.yoyValue = Number()             // 同比值
    this.momValue = Number()             // 环比值
    this.regulatoryThreshold = Number()  // 监管合规值
    this.industryAverage = Number()      // 军工财务公司行业均值
    this.industryRank = String()         // 行业排名
    this.isCompliant = Boolean()         // 是否达标
    this.alertLevel = String()           // 预警级别：info/warning/alert/critical
    this.trendData = Array()            // 趋势数据（2020-2025月频）
    this.drillDownData = Object()        // 下钻数据（分子、分母明细）
  }
}

/**
 * 1.2 监管评级定量指标数据模型
 */
export class RegulatoryRatingData {
  constructor() {
    this.indicatorId = String()          // 指标ID
    this.indicatorCode = String()        // 指标编码
    this.indicatorName = String()        // 指标名称
    this.calcDate = Date()               // 计算日期
    this.indicatorValue = Number()       // 指标值
    this.score = Number()                // 得分
    this.weight = Number()               // 权重
    this.weightedScore = Number()        // 加权得分
    this.scoreLevel = String()           // 得分等级
    this.targetScore = Number()          // 目标得分
    this.historicalData = Array()        // 历史数据
  }
}

/**
 * 1.3 年度经营指标预算执行数据模型
 */
export class BudgetExecutionData {
  constructor() {
    this.itemId = String()               // 项目ID
    this.itemName = String()             // 项目名称
    this.itemType = String()             // 项目类型（公司/业务板块）
    this.year = Number()                 // 年度
    this.period = String()               // 期间（Q1/Q2/Q3/Q4/年度）
    this.budgetValue = Number()          // 预算数
    this.actualValue = Number()          // 实际数
    this.completionRate = Number()       // 完成率（%）
    this.yoyCompletionRate = Number()   // 同比完成率
    this.industryAverage = Number()      // 行业均值
    this.historicalData = Array()        // 历年数据
    this.drillDownData = Object()        // 下钻数据（业务板块明细）
  }
}

/**
 * 1.4 业务板块数据模型
 */
export class BusinessSegmentData {
  constructor() {
    this.segmentId = String()            // 板块ID
    this.segmentName = String()          // 板块名称（信贷/同业/投资）
    this.year = Number()                 // 年度
    this.period = String()               // 期间
    this.revenue = Number()              // 收入
    this.profit = Number()               // 利润
    this.profitMargin = Number()         // 利润率
    this.budgetRevenue = Number()        // 预算收入
    this.budgetProfit = Number()         // 预算利润
    this.revenueCompletionRate = Number() // 收入预算完成率
    this.profitCompletionRate = Number()  // 利润预算完成率
    this.yoyRevenue = Number()           // 收入同比
    this.yoyProfit = Number()            // 利润同比
  }
}

// ==================== 二、信用风险数据模型 ====================

/**
 * 2.1 贷款质量迁徙率数据模型
 */
export class LoanMigrationData {
  constructor() {
    this.reportDate = Date()             // 报告日期
    this.period = String()               // 期间（2024Q4）
    this.migrationType = String()        // 迁徙类型
    this.fromLevel = String()            // 原级别（正常/关注/次级/可疑/损失）
    this.toLevel = String()              // 到级别
    this.migrationRate = Number()        // 迁徙率（%）
    this.migrationAmount = Number()      // 迁徙金额
    this.outstandingAmount = Number()    // 期末余额
  }
}

/**
 * 2.2 风险集中度数据模型
 */
export class RiskConcentrationData {
  constructor() {
    this.reportDate = Date()             // 报告日期
    this.concentrationType = String()    // 集中度类型
    this.indicatorName = String()        // 指标名称
    this.indicatorValue = Number()       // 指标值
    this.threshold = Number()            // 阈值
    this.isOverLimit = Boolean()         // 是否超限
    this.alertLevel = String()           // 预警级别
    this.topTenExposure = Array()        // 前十大风险暴露
  }
}

/**
 * 2.3 单一股东贷款超限数据模型
 */
export class ShareholderLoanLimitData {
  constructor() {
    this.shareholderId = String()       // 股东ID
    this.shareholderName = String()     // 股东名称
    this.loanAmount = Number()          // 贷款余额
    this.registeredCapital = Number()   // 注册资本
    this.shareholding = Number()        // 持股比例
    this.limit = Number()               // 限额（注册资本×50%或出资额）
    this.exceededAmount = Number()      // 超限金额
    this.isOverLimit = Boolean()        // 是否超限
    this.alertLevel = String()          // 预警级别
    this.reportDate = Date()            // 报告日期
  }
}

/**
 * 2.4 贷款本息逾期数据模型
 */
export class LoanOverdueData {
  constructor() {
    this.overdueId = String()           // 逾期ID
    this.customerId = String()           // 客户ID
    this.customerName = String()        // 客户名称
    this.contractId = String()          // 合同ID
    this.loanAmount = Number()          // 贷款金额
    this.overdueAmount = Number()       // 逾期金额
    this.overduePrincipal = Number()    // 逾期本金
    this.overdueInterest = Number()     // 逾期利息
    this.overdueDays = Number()         // 逾期天数
    this.overdueReason = String()       // 逾期原因
    this.overdueDate = Date()           // 逾期日期
    this.alertLevel = String()          // 预警级别
  }
}

/**
 * 2.5 同业交易对手授信用信数据模型
 */
export class CounterpartyCreditData {
  constructor() {
    this.counterpartyId = String()     // 交易对手ID
    this.counterpartyName = String()   // 交易对手名称
    this.counterpartyType = String()   // 交易对手类型
    this.creditLimit = Number()        // 授信额度
    this.usedAmount = Number()         // 用信余额
    this.availableAmount = Number()     // 可用额度
    this.utilizationRate = Number()    // 额度使用率
    this.isOverLimit = Boolean()       // 是否超限
    this.alertLevel = String()         // 预警级别
    this.creditRating = String()       // 信用评级
    this.ratingChange = String()       // 评级变动
    this.news = Array()                // 重大舆情
  }
}

// ==================== 三、流动性风险数据模型 ====================

/**
 * 3.1 流动性缺口数据模型（G21）
 */
export class LiquidityGapData {
  constructor() {
    this.gapId = String()               // 缺口ID
    this.reportDate = Date()            // 报告日期
    this.timeBucket = String()          // 期限档位
    this.assetAmount = Number()         // 资产金额
    this.liabilityAmount = Number()     // 负债金额
    this.gapAmount = Number()          // 缺口金额
    this.gapRatio = Number()           // 缺口率（%）
    this.cumulativeGap = Number()      // 累计缺口
    this.isWarning = Boolean()          // 是否预警
    this.alertLevel = String()          // 预警级别
  }
}

/**
 * 3.2 资金备份数据模型
 */
export class FundReserveData {
  constructor() {
    this.reportDate = Date()            // 报告日期
    this.dailyAverageReserve = Number() // 日均备付金额
    this.dailyAverageReserveRatio = Number() // 日均备付率
    this.tier1Reserve = Number()       // 一级备付金额
    this.tier2Reserve = Number()       // 二级备付金额
    this.totalReserve = Number()        // 总备付金额
    this.trendData = Array()           // 近7日备付率趋势
  }
}

/**
 * 3.3 流动性限额数据模型
 */
export class LiquidityLimitData {
  constructor() {
    this.limitId = String()             // 限额ID
    this.limitName = String()           // 限额名称
    this.limitType = String()           // 限额类型
    this.limitAmount = Number()         // 限额金额
    this.usedAmount = Number()          // 已用金额
    this.availableAmount = Number()     // 可用金额
    this.utilizationRate = Number()     // 使用率
    this.isOverLimit = Boolean()        // 是否超限
    this.alertLevel = String()          // 预警级别
  }
}

/**
 * 3.4 特定情景事件数据模型
 */
export class LiquidityScenarioData {
  constructor() {
    this.scenarioId = String()         // 情景ID
    this.scenarioName = String()        // 情景名称
    this.scenarioType = String()        // 情景类型
    this.triggerCondition = String()    // 触发条件
    this.isActive = Boolean()           // 是否触发
    this.triggerDate = Date()           // 触发日期
    this.impact = String()             // 影响描述
    this.handlingStatus = String()      // 处置状态
  }
}

// ==================== 四、市场风险数据模型 ====================

/**
 * 4.1 持仓量数据模型
 */
export class PositionData {
  constructor() {
    this.positionId = String()          // 持仓ID
    this.instrumentType = String()     // 工具类型（债券/基金/股票）
    this.instrumentName = String()     // 工具名称
    this.holdingAmount = Number()      // 持仓数量
    this.holdingValue = Number()       // 持仓市值
    this.assetClassification = String() // 五级分类
    this.yieldRate = Number()          // 收益率
    this.duration = Number()           // 久期
    this.reportDate = Date()           // 报告日期
  }
}

/**
 * 4.2 利率趋势数据模型
 */
export class InterestRateTrendData {
  constructor() {
    this.rateType = String()           // 利率类型（LPR/国债收益率）
    this.term = String()               // 期限（1年/5年/10年）
    this.rateDate = Date()             // 利率日期
    this.rateValue = Number()          // 利率值
    this.trendDirection = String()     // 趋势方向（上升/下降）
    this.changeBasis = Number()        // 变动基点
  }
}

/**
 * 4.3 汇率趋势数据模型
 */
export class ExchangeRateTrendData {
  constructor() {
    this.currencyPair = String()       // 货币对（USD/CNY, EUR/CNY）
    this.rateDate = Date()             // 汇率日期
    this.rateValue = Number()          // 汇率值
    this.trendDirection = String()     // 趋势方向
    this.changeRate = Number()         // 变动率
  }
}

/**
 * 4.4 市场重大事项数据模型
 */
export class MarketEventData {
  constructor() {
    this.eventId = String()            // 事件ID
    this.eventType = String()          // 事项类型
    this.description = String()        // 事项描述
    this.relatedParty = String()       // 关联方
    this.severity = String()           // 严重程度（重大/高/中/低）
    this.occurDate = Date()            // 发生日期
    this.impact = String()             // 影响评估
    this.status = String()             // 处置状态
  }
}

// ==================== 五、操作风险数据模型 ====================

/**
 * 5.1 大额交易数据模型
 */
export class LargeTransactionData {
  constructor() {
    this.transactionId = String()      // 交易ID
    this.transactionDate = Date()     // 交易日期
    this.counterparty = String()       // 交易对手
    this.transactionType = String()   // 交易类型
    this.amount = Number()            // 交易金额
    this.limit = Number()             // 限额
    this.exceededAmount = Number()    // 超限金额
    this.isExceeded = Boolean()       // 是否超限
    this.alertLevel = String()        // 预警级别
  }
}

/**
 * 5.2 可疑交易数据模型
 */
export class SuspiciousTransactionData {
  constructor() {
    this.transactionId = String()      // 交易ID
    this.scenarioType = String()      // 场景类型（11种之一）
    this.transactionDate = Date()     // 交易日期
    this.payerAccount = String()      // 付款账户
    this.payeeAccount = String()      // 收款账户
    this.amount = Number()            // 交易金额
    this.frequency = Number()         // 交易频率
    this.riskIndicator = String()    // 风险指标
    this.alertReason = String()       // 预警原因
    this.alertLevel = String()        // 预警级别
  }
}

/**
 * 5.3 账户监测数据模型
 */
export class AccountMonitoringData {
  constructor() {
    this.accountId = String()          // 账户ID
    this.accountType = String()        // 账户类型（公司/成员单位）
    this.accountNo = String()          // 账户号码
    this.accountName = String()        // 账户名称
    this.balance = Number()            // 账户余额
    this.lastTransactionDate = Date()  // 最后交易日期
    this.transactionCount = Number()   // 交易次数
    this.accountStatus = String()      // 账户状态（正常/冻结/久悬）
    this.isDormant = Boolean()         // 是否久悬户
    this.daysSinceLastTransaction = Number() // 距最后交易天数
    this.isFrozen = Boolean()          // 是否冻结
    this.alertReason = String()       // 预警原因
  }
}

/**
 * 5.4 冲正交易数据模型
 */
export class ReversalTransactionData {
  constructor() {
    this.transactionId = String()      // 交易ID
    this.originalTransactionId = String() // 原交易ID
    this.reversalDate = Date()        // 冲正日期
    this.reversalAmount = Number()    // 冲正金额
    this.reversalReason = String()   // 冲正原因
    this.isAbnormal = Boolean()      // 是否异常
    this.alertLevel = String()        // 预警级别
  }
}

// ==================== 六、信息科技风险数据模型 ====================

/**
 * 6.1 信息科技风险指标数据模型
 */
export class TechRiskIndicatorData {
  constructor() {
    this.indicatorId = String()       // 指标ID
    this.indicatorName = String()     // 指标名称
    this.reportDate = Date()         // 报告日期
    this.indicatorValue = Number()   // 指标值
    this.warningThreshold = Number() // 预警阈值
    this.alertThreshold = Number()   // 报警阈值
    this.complianceValue = Number() // 合规值
    this.isCompliant = Boolean()     // 是否合规
    this.alertLevel = String()       // 预警级别
  }
}

/**
 * 6.2 外包风险事件数据模型
 */
export class OutsourcingRiskEventData {
  constructor() {
    this.eventId = String()           // 事件ID
    this.eventType = String()         // 事件类型
    this.providerName = String()      // 服务提供商
    this.eventDescription = String() // 事件描述
    this.impactLevel = String()       // 影响程度
    this.occurDate = Date()           // 发生日期
    this.status = String()            // 处置状态
    this.handlingProgress = String() // 处置进展
  }
}

/**
 * 6.3 运营中断事件数据模型
 */
export class OperationalInterruptionData {
  constructor() {
    this.eventId = String()           // 事件ID
    this.eventLevel = String()        // 事件等级（I级/II级）
    this.systemName = String()        // 系统名称
    this.interruptionReason = String()// 中断原因
    this.interruptionDuration = Number() // 中断时长（小时）
    this.impactScope = String()      // 影响范围
    this.occurDate = Date()          // 发生日期
    this.status = String()           // 处置状态
  }
}

// ==================== 七、成员单位360数据模型 ====================

/**
 * 7.1 企业基础信息数据模型
 */
export class EnterpriseBaseInfo {
  constructor() {
    this.enterpriseId = String()      // 企业ID
    this.enterpriseName = String()   // 企业名称
    this.creditCode = String()        // 统一社会信用代码
    this.legalRepresentative = String() // 法定代表人
    this.registeredAddress = String() // 注册地址
    this.industryCode = String()     // 行业代码
    this.companySize = String()      // 企业规模（大型/中型/小型/微型）
    this.businessStatus = String()   // 经营状态
    this.establishedDate = Date()   // 成立时间
    this.registeredCapital = Number() // 注册资本
    this.paidInCapital = Number()    // 实缴资本
    this.businessScope = String()   // 经营范围
    this.level = Number()            // 层级（1/2/3/4）
    this.isMember = Boolean()        // 是否成员单位
    this.isOnList = Boolean()        // 是否在备案名录中
  }
}

/**
 * 7.2 财务信息数据模型
 */
export class FinancialInfoData {
  constructor() {
    this.enterpriseId = String()      // 企业ID
    this.reportDate = Date()         // 报告日期
    this.reportType = String()       // 报告类型（年报/季报/月报）
    this.totalAssets = Number()      // 总资产
    this.totalLiabilities = Number() // 总负债
    this.netAssets = Number()       // 净资产
    this.revenue = Number()          // 营业收入
    this.netProfit = Number()        // 净利润
    this.operatingCashFlow = Number() // 经营活动现金流
    this.grossProfit = Number()     // 毛利润
    this.netProfitMargin = Number() // 销售净利率
    this.assetLiabilityRatio = Number() // 资产负债率
    this.currentRatio = Number()    // 流动比率
    this.quickRatio = Number()      // 速动比率
    this.auditOpinion = String()    // 审计意见
  }
}

/**
 * 7.3 财务预警数据模型
 */
export class FinancialAlertData {
  constructor() {
    this.alertId = String()          // 预警ID
    this.enterpriseId = String()     // 企业ID
    this.alertRule = String()        // 预警规则（29项之一）
    this.alertDate = Date()          // 预警日期
    this.alertLevel = String()       // 预警级别
    this.alertValue = Number()       // 预警值
    this.threshold = Number()        // 阈值
    this.alertDescription = String() // 预警描述
    this.status = String()           // 处置状态
    this.handler = String()          // 处置人
    this.dueDate = Date()            // 要求完成时间
  }
}

/**
 * 7.4 业务行为数据模型
 */
export class BusinessBehaviorData {
  constructor() {
    this.enterpriseId = String()     // 企业ID
    this.creditRating = String()     // 信用评级
    this.creditLimit = Number()      // 授信额度
    this.usedAmount = Number()       // 用信余额
    this.depositBalance = Number()   // 存款余额
    this.loanBalance = Number()     // 贷款余额
    this.depositRate = Number()     // 存款利率
    this.loanRate = Number()        // 贷款利率
    this.transactionCount = Number() // 交易次数
    this.transactionAmount = Number() // 交易金额
    this.contribution = Number()     // 贡献度
    this.isHighValue = Boolean()    // 是否高净值客户
    this.isHighRisk = Boolean()     // 是否高风险客户
  }
}

/**
 * 7.5 交易行为数据模型
 */
export class TransactionBehaviorData {
  constructor() {
    this.enterpriseId = String()     // 企业ID
    this.transactionDate = Date()   // 交易日期
    this.transactionType = String() // 交易类型
    this.amount = Number()          // 交易金额
    this.counterparty = String()    // 交易对手
    this.purpose = String()         // 交易用途
    this.isLargeAmount = Boolean()  // 是否大额交易
    this.isSuspicious = Boolean()  // 是否可疑交易
    this.suspiciousReason = String() // 可疑原因
  }
}

/**
 * 7.6 授信合同数据模型
 */
export class CreditContractData {
  constructor() {
    this.contractId = String()       // 合同ID
    this.enterpriseId = String()     // 企业ID
    this.contractType = String()     // 合同类型
    this.creditLimit = Number()      // 授信额度
    this.usedAmount = Number()       // 用信余额
    this.signDate = Date()          // 签订日期
    this.startDate = Date()         // 起始日期
    this.endDate = Date()           // 到期日期
    this.interestRate = Number()    // 利率
    this.status = String()          // 状态（正常/展期/逾期）
    this.daysToExpiry = Number()    // 距到期天数
    this.isExpiringSoon = Boolean() // 即将到期（60天内）
  }
}

// ==================== 八、风险事件通用数据模型 ====================

/**
 * 8.1 风险事件数据模型
 */
export class RiskEventData {
  constructor() {
    this.eventId = String()           // 事件ID
    this.eventCode = String()        // 事件编码
    this.eventType = String()        // 事件类型
    this.eventTitle = String()       // 事件标题
    this.eventLevel = String()       // 事件等级（重大/较大/一般/较小）
    this.enterpriseId = String()     // 关联企业ID
    this.department = String()       // 责任部门
    this.occurDate = Date()          // 发生日期
    this.discoverDate = Date()       // 发现日期
    this.impactAmount = Number()     // 涉及金额
    this.lossAmount = Number()       // 损失金额
    this.eventDesc = String()        // 事件描述
    this.impactScope = String()      // 影响范围
    this.dispositionStatus = String() // 处置状态
    this.dispositionPerson = String() // 处置人
    this.dueDate = Date()           // 要求完成时间
    this.actualCompleteDate = Date() // 实际完成日期
    this.dispositionMeasures = String() // 处置措施
  }
}

/**
 * 8.2 预警信息数据模型
 */
export class AlertMessageData {
  constructor() {
    this.alertId = String()          // 预警ID
    this.alertType = String()        // 预警类型
    this.alertLevel = String()       // 预警级别
    this.alertTitle = String()       // 预警标题
    this.alertContent = String()     // 预警内容
    this.relatedObjectId = String()  // 关联对象ID
    this.alertDate = Date()         // 预警日期
    this.alertTime = String()       // 预警时间
    this.status = String()          // 状态（待处置/处置中/已完成）
    this.handler = String()         // 处置人
    this.handleResult = String()    // 处置结果
    this.closeDate = Date()         // 关闭日期
  }
}

// ==================== 九、报告数据模型 ====================

/**
 * 9.1 风险监测报告数据模型
 */
export class RiskMonitoringReportData {
  constructor() {
    this.reportId = String()         // 报告ID
    this.reportType = String()       // 报告类型（月度/半年/年度）
    this.reportPeriod = String()    // 报告期间
    this.reportDate = Date()        // 报告日期
    this.overallRiskLevel = String() // 整体风险等级
    this.keyFindings = Array()      // 关键发现
    this.riskItems = Array()        // 风险事项列表
    this.recommendations = Array()  // 建议
    this.approver = String()        // 审批人
    this.approvalDate = Date()      // 审批日期
    this.status = String()          // 状态（草稿/待审/已发布）
  }
}

/**
 * 9.2 风险事项清单数据模型
 */
export class RiskItemListData {
  constructor() {
    this.itemId = String()           // 事项ID
    this.itemCode = String()         // 事项编号
    this.itemType = String()         // 事项类型（风险类别）
    this.itemTitle = String()        // 事项标题
    this.itemDescription = String()  // 事项描述
    this.riskLevel = String()       // 风险等级
    this.occurDate = Date()         // 发生日期
    this.discoverDate = Date()      // 发现日期
    this.status = String()          // 状态（待处置/处置中/已完成/已关闭）
    this.responsiblePerson = String() // 责任人
    this.progress = String()        // 进展
    this.updateDate = Date()        // 更新日期
  }
}

// ==================== 十、辅助函数 ====================

/**
 * 数据验证函数
 */
export function validateDataModel(dataModelClass, data) {
  const errors = []

  if (!data) {
    errors.push('数据为空')
    return { valid: false, errors }
  }

  // 根据数据模型类进行验证
  const instance = new dataModelClass()
  const requiredFields = Object.keys(instance).filter(key => {
    const value = instance[key]
    return value !== undefined && value !== null && value !== ''
  })

  requiredFields.forEach(field => {
    if (data[field] === undefined || data[field] === null || data[field] === '') {
      errors.push(`缺少必填字段: ${field}`)
    }
  })

  return {
    valid: errors.length === 0,
    errors
  }
}

/**
 * 生成模拟数据
 */
export function generateMockData(dataModelClass, count = 10) {
  const mockDataList = []

  for (let i = 0; i < count; i++) {
    const instance = new dataModelClass()
    // 根据不同数据模型生成不同的模拟数据
    // 这里简化处理，实际应用中需要更复杂的逻辑
    mockDataList.push(instance)
  }

  return mockDataList
}

/**
 * 导出数据模型定义
 */
export function exportDataModelDefinitions() {
  return {
    regulatoryIndicator: 'RegulatoryIndicatorData',
    regulatoryRating: 'RegulatoryRatingData',
    budgetExecution: 'BudgetExecutionData',
    businessSegment: 'BusinessSegmentData',
    loanMigration: 'LoanMigrationData',
    riskConcentration: 'RiskConcentrationData',
    shareholderLoanLimit: 'ShareholderLoanLimitData',
    loanOverdue: 'LoanOverdueData',
    counterpartyCredit: 'CounterpartyCreditData',
    liquidityGap: 'LiquidityGapData',
    fundReserve: 'FundReserveData',
    liquidityLimit: 'LiquidityLimitData',
    liquidityScenario: 'LiquidityScenarioData',
    position: 'PositionData',
    interestRateTrend: 'InterestRateTrendData',
    exchangeRateTrend: 'ExchangeRateTrendData',
    marketEvent: 'MarketEventData',
    largeTransaction: 'LargeTransactionData',
    suspiciousTransaction: 'SuspiciousTransactionData',
    accountMonitoring: 'AccountMonitoringData',
    reversalTransaction: 'ReversalTransactionData',
    techRiskIndicator: 'TechRiskIndicatorData',
    outsourcingRiskEvent: 'OutsourcingRiskEventData',
    operationalInterruption: 'OperationalInterruptionData',
    enterpriseBaseInfo: 'EnterpriseBaseInfo',
    financialInfo: 'FinancialInfoData',
    financialAlert: 'FinancialAlertData',
    businessBehavior: 'BusinessBehaviorData',
    transactionBehavior: 'TransactionBehaviorData',
    creditContract: 'CreditContractData',
    riskEvent: 'RiskEventData',
    alertMessage: 'AlertMessageData',
    riskMonitoringReport: 'RiskMonitoringReportData',
    riskItemList: 'RiskItemListData'
  }
}
