/**
 * 风险报告数据服务
 * 从各模块获取核心数据，整合到风险报告中
 */

/**
 * 生成趋势数据（模拟）
 */
function generateTrendData(baseValue, volatility) {
  const data = []
  const months = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
  for (let i = 0; i < 12; i++) {
    const change = (Math.random() - 0.5) * volatility
    data.push({
      month: months[i],
      value: parseFloat((baseValue + change).toFixed(2))
    })
  }
  return data
}

/**
 * 获取驾驶舱核心数据
 */
export function getDashboardData() {
  return {
    // 16项关键监管指标
    keyMetrics: [
      {
        id: 1,
        name: '资本充足率',
        code: 'CAR',
        value: '14.5%',
        icon: 'Coin',
        trend: '+0.3%',
        trendIcon: 'ArrowUp',
        trendClass: 'trend-up',
        level: 'safe',
        status: '正常',
        frequency: '日频',
        type: 'formula',
        formula: '资本净额 / 加权风险资产',
        regulatoryThreshold: '≥10.5%',
        industryAverage: '13.8%',
        rank: '15',
        totalCompanies: '248',
        trendData: generateTrendData(14.2, 0.5),
        components: [
          { metricId: 101, code: 'NET_CAPITAL', name: '资本净额', value: '1200亿元', type: 'aggregate', canDrill: true },
          { metricId: 102, code: 'RISK_ASSET', name: '加权风险资产', value: '8276亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 2,
        name: '一级资本充足率',
        code: 'T1CAR',
        value: '13.2%',
        icon: 'Coin',
        trend: '+0.2%',
        trendIcon: 'ArrowUp',
        trendClass: 'trend-up',
        level: 'safe',
        status: '正常',
        frequency: '日频',
        type: 'formula',
        formula: '一级资本净额 / 加权风险资产',
        regulatoryThreshold: '≥8.5%',
        industryAverage: '12.5%',
        rank: '22',
        totalCompanies: '248',
        trendData: generateTrendData(13.0, 0.4),
        components: [
          { metricId: 103, code: 'T1_CAPITAL', name: '一级资本净额', value: '1092亿元', type: 'aggregate', canDrill: true },
          { metricId: 102, code: 'RISK_ASSET', name: '加权风险资产', value: '8276亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 3,
        name: '流动性比例',
        code: 'LR',
        value: '62.8%',
        icon: 'DataLine',
        trend: '+5.2%',
        trendIcon: 'ArrowUp',
        trendClass: 'trend-up',
        level: 'safe',
        status: '正常',
        frequency: '日频',
        type: 'formula',
        formula: '流动性资产 / 流动性负债',
        regulatoryThreshold: '≥25%',
        industryAverage: '58.5%',
        rank: '38',
        totalCompanies: '248',
        trendData: generateTrendData(57.6, 3.0),
        components: [
          { metricId: 103, code: 'LIQUID_ASSET', name: '流动性资产', value: '1800亿元', type: 'aggregate', canDrill: true },
          { metricId: 104, code: 'LIQUID_LIAB', name: '流动性负债', value: '2866亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 4,
        name: '不良资产率',
        code: 'NAR',
        value: '1.82%',
        icon: 'WarningFilled',
        trend: '-0.12%',
        trendIcon: 'ArrowDown',
        trendClass: 'trend-down',
        level: 'safe',
        status: '正常',
        frequency: '月频',
        type: 'formula',
        formula: '不良资产 / 资产总额',
        regulatoryThreshold: '≤4%',
        industryAverage: '2.1%',
        rank: '85',
        totalCompanies: '248',
        trendData: generateTrendData(1.94, 0.2),
        components: [
          { metricId: 105, code: 'NPA', name: '不良资产余额', value: '144亿元', type: 'aggregate', canDrill: true },
          { metricId: 106, code: 'TA', name: '资产总额', value: '7895亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 5,
        name: '不良贷款率',
        code: 'NPL',
        value: '1.65%',
        icon: 'WarningFilled',
        trend: '-0.15%',
        trendIcon: 'ArrowDown',
        trendClass: 'trend-down',
        level: 'warning',
        status: '正常',
        frequency: '月频',
        type: 'formula',
        formula: '不良贷款 / 各项贷款余额',
        regulatoryThreshold: '≤5%',
        industryAverage: '1.85%',
        rank: '72',
        totalCompanies: '248',
        trendData: generateTrendData(1.80, 0.15),
        components: [
          { metricId: 107, code: 'NPL_BAL', name: '不良贷款余额', value: '59.4亿元', type: 'aggregate', canDrill: true },
          { metricId: 108, code: 'TL_BAL', name: '各项贷款余额', value: '3600亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 6,
        name: '拨备覆盖率',
        code: 'PCR',
        value: '185.3%',
        icon: 'SuccessFilled',
        trend: '+2.1%',
        trendIcon: 'ArrowUp',
        trendClass: 'trend-up',
        level: 'safe',
        status: '正常',
        frequency: '月频',
        type: 'formula',
        formula: '贷款减值准备 / 不良贷款余额',
        regulatoryThreshold: '≥150%',
        industryAverage: '175.2%',
        rank: '55',
        totalCompanies: '248',
        trendData: generateTrendData(183.2, 5.0),
        components: [
          { metricId: 109, code: 'LLR', name: '贷款减值准备', value: '110亿元', type: 'aggregate', canDrill: true },
          { metricId: 107, code: 'NPL_BAL', name: '不良贷款余额', value: '59.4亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 7,
        name: '贷款拨备率',
        code: 'LRR',
        value: '3.05%',
        icon: 'SuccessFilled',
        trend: '+0.1%',
        trendIcon: 'ArrowUp',
        trendClass: 'trend-up',
        level: 'safe',
        status: '正常',
        frequency: '月频',
        type: 'formula',
        formula: '贷款减值准备 / 各项贷款余额',
        regulatoryThreshold: '≥2.5%',
        industryAverage: '2.95%',
        rank: '48',
        totalCompanies: '248',
        trendData: generateTrendData(2.95, 0.1),
        components: [
          { metricId: 109, code: 'LLR', name: '贷款减值准备', value: '110亿元', type: 'aggregate', canDrill: true },
          { metricId: 108, code: 'TL_BAL', name: '各项贷款余额', value: '3600亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 8,
        name: '流动性覆盖率',
        code: 'LCR',
        value: '135.6%',
        icon: 'DataLine',
        trend: '+5.2%',
        trendIcon: 'ArrowUp',
        trendClass: 'trend-up',
        level: 'safe',
        status: '正常',
        frequency: '日频',
        type: 'formula',
        formula: '高质量流动性资产 / 未来30天净现金流出',
        regulatoryThreshold: '≥100%',
        industryAverage: '128.5%',
        rank: '42',
        totalCompanies: '248',
        trendData: generateTrendData(130.4, 6.0),
        components: [
          { metricId: 110, code: 'HQLA', name: '高质量流动性资产', value: '950亿元', type: 'aggregate', canDrill: true },
          { metricId: 111, code: 'NCO', name: '未来30天净现金流出', value: '700亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 9,
        name: '存贷比',
        code: 'LDR',
        value: '75.2%',
        icon: 'DataLine',
        trend: '-1.8%',
        trendIcon: 'ArrowDown',
        trendClass: 'trend-down',
        level: 'safe',
        status: '正常',
        frequency: '月频',
        type: 'formula',
        formula: '各项贷款余额 / 各项存款余额',
        regulatoryThreshold: '≤75%',
        industryAverage: '78.5%',
        rank: '95',
        totalCompanies: '248',
        trendData: generateTrendData(77.0, 1.5),
        components: [
          { metricId: 108, code: 'TL_BAL', name: '各项贷款余额', value: '3600亿元', type: 'aggregate', canDrill: true },
          { metricId: 112, code: 'TD_BAL', name: '各项存款余额', value: '4787亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 10,
        name: '核心负债依存度',
        code: 'CLD',
        value: '68.5%',
        icon: 'DataLine',
        trend: '+2.3%',
        trendIcon: 'ArrowUp',
        trendClass: 'trend-up',
        level: 'safe',
        status: '正常',
        frequency: '月频',
        type: 'formula',
        formula: '核心负债 / 总负债',
        regulatoryThreshold: '≥60%',
        industryAverage: '65.2%',
        rank: '58',
        totalCompanies: '248',
        trendData: generateTrendData(66.2, 2.0),
        components: [
          { metricId: 113, code: 'CL', name: '核心负债', value: '3350亿元', type: 'aggregate', canDrill: true },
          { metricId: 114, code: 'TL', name: '总负债', value: '4890亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 11,
        name: '杠杆率',
        code: 'LRV',
        value: '6.8%',
        icon: 'Coin',
        trend: '+0.3%',
        trendIcon: 'ArrowUp',
        trendClass: 'trend-up',
        level: 'safe',
        status: '正常',
        frequency: '月频',
        type: 'formula',
        formula: '一级资本净额 / 资产总额',
        regulatoryThreshold: '≥4%',
        industryAverage: '6.2%',
        rank: '52',
        totalCompanies: '248',
        trendData: generateTrendData(6.5, 0.3),
        components: [
          { metricId: 103, code: 'T1_CAPITAL', name: '一级资本净额', value: '540亿元', type: 'aggregate', canDrill: true },
          { metricId: 106, code: 'TA', name: '资产总额', value: '7895亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 12,
        name: '最大十家客户集中度',
        code: 'CTD10',
        value: '48.5%',
        icon: 'WarningFilled',
        trend: '-1.2%',
        trendIcon: 'ArrowDown',
        trendClass: 'trend-down',
        level: 'warning',
        status: '关注',
        frequency: '月频',
        type: 'formula',
        formula: '最大十家客户授信余额 / 资本净额',
        regulatoryThreshold: '≤50%',
        industryAverage: '52.3%',
        rank: '68',
        totalCompanies: '248',
        trendData: generateTrendData(49.7, 1.0),
        components: [
          { metricId: 115, code: 'TOP10', name: '最大十家客户授信余额', value: '582亿元', type: 'aggregate', canDrill: true },
          { metricId: 101, code: 'NET_CAPITAL', name: '资本净额', value: '1200亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 13,
        name: '拨贷比',
        code: 'PLL',
        value: '3.05%',
        icon: 'SuccessFilled',
        trend: '+0.08%',
        trendIcon: 'ArrowUp',
        trendClass: 'trend-up',
        level: 'safe',
        status: '正常',
        frequency: '月频',
        type: 'formula',
        formula: '贷款减值准备 / 各项贷款余额',
        regulatoryThreshold: '≥2.5%',
        industryAverage: '2.92%',
        rank: '50',
        totalCompanies: '248',
        trendData: generateTrendData(2.97, 0.08),
        components: [
          { metricId: 109, code: 'LLR', name: '贷款减值准备', value: '110亿元', type: 'aggregate', canDrill: true },
          { metricId: 108, code: 'TL_BAL', name: '各项贷款余额', value: '3600亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 14,
        name: '成本收入比',
        code: 'CIR',
        value: '32.5%',
        icon: 'DataLine',
        trend: '-0.8%',
        trendIcon: 'ArrowDown',
        trendClass: 'trend-down',
        level: 'safe',
        status: '正常',
        frequency: '季频',
        type: 'formula',
        formula: '业务及管理费用 / 营业收入',
        regulatoryThreshold: '≤35%',
        industryAverage: '34.2%',
        rank: '45',
        totalCompanies: '248',
        trendData: generateTrendData(33.3, 0.8),
        components: [
          { metricId: 116, code: 'OE', name: '业务及管理费用', value: '145亿元', type: 'aggregate', canDrill: true },
          { metricId: 117, code: 'OI', name: '营业收入', value: '446亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 15,
        name: '资产利润率',
        code: 'ROA',
        value: '1.15%',
        icon: 'TrendCharts',
        trend: '+0.05%',
        trendIcon: 'ArrowUp',
        trendClass: 'trend-up',
        level: 'safe',
        status: '正常',
        frequency: '季频',
        type: 'formula',
        formula: '净利润 / 资产总额',
        regulatoryThreshold: '≥0.8%',
        industryAverage: '1.02%',
        rank: '38',
        totalCompanies: '248',
        trendData: generateTrendData(1.10, 0.05),
        components: [
          { metricId: 118, code: 'NP', name: '净利润', value: '91亿元', type: 'aggregate', canDrill: true },
          { metricId: 106, code: 'TA', name: '资产总额', value: '7895亿元', type: 'aggregate', canDrill: true }
        ]
      },
      {
        id: 16,
        name: '资本利润率',
        code: 'ROE',
        value: '13.8%',
        icon: 'TrendCharts',
        trend: '+0.3%',
        trendIcon: 'ArrowUp',
        trendClass: 'trend-up',
        level: 'safe',
        status: '正常',
        frequency: '季频',
        type: 'formula',
        formula: '净利润 / 所有者权益',
        regulatoryThreshold: '≥11%',
        industryAverage: '12.5%',
        rank: '42',
        totalCompanies: '248',
        trendData: generateTrendData(13.5, 0.4),
        components: [
          { metricId: 118, code: 'NP', name: '净利润', value: '91亿元', type: 'aggregate', canDrill: true },
          { metricId: 119, code: 'OE', name: '所有者权益', value: '660亿元', type: 'aggregate', canDrill: true }
        ]
      }
    ],
    // 八大风险评分
    eightRisks: [
      { id: 1, name: '信用风险', score: 72, level: '中风险', alertCount: 12, eventCount: 28, path: '/risk/credit-risk' },
      { id: 2, name: '流动性风险', score: 88, level: '低风险', alertCount: 5, eventCount: 8, path: '/risk/liquidity-risk' },
      { id: 3, name: '市场风险', score: 65, level: '中风险', alertCount: 18, eventCount: 35, path: '/risk/market-risk' },
      { id: 4, name: '操作风险', score: 78, level: '中风险', alertCount: 9, eventCount: 15, path: '/risk/operational-risk' },
      { id: 5, name: '信息科技风险', score: 82, level: '低风险', alertCount: 4, eventCount: 7, path: '/risk/tech-risk' },
      { id: 6, name: '声誉风险', score: 90, level: '低风险', alertCount: 2, eventCount: 3, path: '/risk/reputation-risk' },
      { id: 7, name: '法律与合规风险', score: 75, level: '中风险', alertCount: 7, eventCount: 12, path: '/risk/compliance-risk' },
      { id: 8, name: '战略风险', score: 80, level: '低风险', alertCount: 3, eventCount: 6, path: '/risk/strategic-risk' }
    ],
    // 监管评级指标（18项）
    ratingIndicators: [
      { code: 'RR001', name: '半年平均全口径资金集中度', value: 92.5, weight: 10, description: '反映资金归集能力', autoScored: true },
      { code: 'RR002', name: '不良资产率', value: 0.45, weight: 8, description: '反映资产质量', autoScored: true },
      { code: 'RR003', name: '境内账户集中比例', value: 95.2, weight: 6, description: '反映账户管理能力', autoScored: true },
      { code: 'RR004', name: '不良贷款率', value: 0.82, weight: 10, description: '反映信贷资产质量', autoScored: true },
      { code: 'RR005', name: '结算收支比', value: 97.8, weight: 6, description: '反映结算服务质量', autoScored: true },
      { code: 'RR006', name: '拨备覆盖率', value: 185.3, weight: 10, description: '反映风险抵补能力', autoScored: true },
      { code: 'RR007', name: '贷款拨备率', value: 3.15, weight: 8, description: '反映拨备计提水平', autoScored: true },
      { code: 'RR008', name: '资本充足率', value: 14.5, weight: 15, description: '反映资本充足程度', autoScored: true },
      { code: 'RR009', name: '流动性比例', value: 62.8, weight: 12, description: '反映流动性安全边际', autoScored: true },
      { code: 'RR010', name: '一级资本充足率', value: 13.2, weight: 10, description: '反映核心资本充足程度', autoScored: true },
      { code: 'RR011', name: '贷款比例', value: 45.6, weight: 8, description: '反映贷款业务占比', autoScored: true },
      { code: 'RR012', name: '流动性覆盖率', value: 135.6, weight: 12, description: '反映短期流动性风险', autoScored: true },
      { code: 'RR013', name: '核心负债依存度', value: 68.5, weight: 10, description: '反映负债稳定性', autoScored: true },
      { code: 'RR014', name: '杠杆率', value: 6.8, weight: 8, description: '反映杠杆水平', autoScored: true },
      { code: 'RR015', name: '最大十家客户集中度', value: 48.5, weight: 12, description: '反映风险集中度', autoScored: true },
      { code: 'RR016', name: '拨贷比', value: 3.05, weight: 8, description: '反映拨备充足性', autoScored: true },
      { code: 'RR017', name: '成本收入比', value: 32.5, weight: 10, description: '反映运营效率', autoScored: true },
      { code: 'RR018', name: '资产利润率', value: 1.15, weight: 15, description: '反映盈利能力', autoScored: true }
    ],
    // 总评级得分
    totalRatingScore: 89.5,
    // 最终评级
    finalRating: '一级'
  }
}

/**
 * 获取信用风险核心数据
 */
export function getCreditRiskData() {
  // 这里应该从CreditRisk.vue获取实际数据
  // 暂时返回模拟数据
  return {
   不良贷款率: {
      value: '1.65%',
      change: '-0.15%',
      trend: 'down',
      level: 'normal'
    },
    拨备覆盖率: {
      value: '185.3%',
      change: '+2.1%',
      trend: 'up',
      level: 'normal'
    },
    贷款余额: '3600亿元',
    不良贷款余额: '59.4亿元',
    行业分布: [
      { industry: '制造业', ratio: '35%', amount: '1260亿元' },
      { industry: '批发零售业', ratio: '25%', amount: '900亿元' },
      { industry: '房地产业', ratio: '15%', amount: '540亿元' },
      { industry: '其他', ratio: '25%', amount: '900亿元' }
    ],
    客户评级分布: [
      { rating: 'AAA', count: 15, amount: '800亿元' },
      { rating: 'AA', count: 28, amount: '1200亿元' },
      { rating: 'A', count: 45, amount: '1000亿元' },
      { rating: 'BBB', count: 20, amount: '400亿元' },
      { rating: '其他', count: 12, amount: '200亿元' }
    ]
  }
}

/**
 * 获取流动性风险核心数据
 */
export function getLiquidityRiskData() {
  return {
    流动性覆盖率: {
      value: '135.6%',
      change: '+5.2%',
      trend: 'up',
      level: 'normal'
    },
    流动性比例: {
      value: '62.8%',
      change: '+5.2%',
      trend: 'up',
      level: 'normal'
    },
    流动性缺口: [
      { period: '隔夜', gap: '120亿元', ratio: '15%' },
      { period: '7天', gap: '80亿元', ratio: '10%' },
      { period: '1月', gap: '200亿元', ratio: '25%' },
      { period: '3月', gap: '300亿元', ratio: '35%' }
    ],
    存贷比: {
      value: '45.6%',
      change: '-2.1%',
      trend: 'down',
      level: 'normal'
    }
  }
}

/**
 * 获取市场风险核心数据
 */
export function getMarketRiskData() {
  return {
    VaR: {
      value: '2.5亿元',
      change: '+0.3亿元',
      level: 'normal'
    },
    利率风险: {
      敏感性: '中等',
      重定价缺口: '150亿元',
      方向: '负缺口'
    },
    汇率风险: {
      敞口额: '800亿元',
      主要币种: '美元/欧元',
      level: 'normal'
    }
  }
}

/**
 * 获取操作风险核心数据
 */
export function getOperationalRiskData() {
  return {
    损失事件数: 15,
    损失金额: '120万元',
    事件分布: [
      { type: '内部欺诈', count: 5, amount: '40万元' },
      { type: '外部欺诈', count: 3, amount: '30万元' },
      { type: '就业制度', count: 2, amount: '20万元' },
      { type: '客户、产品和业务活动', count: 5, amount: '30万元' }
    ]
  }
}

/**
 * 生成报告章节内容
 * @param {string} reportType - 报告类型（month/quarter/year）
 * @returns {Array} 报告章节数组
 */
export function generateReportSections(reportType = 'month') {
  const sections = []

  // ==================== 报告封面 ====================
  sections.push({
    id: 'cover',
    title: '报告封面',
    type: 'cover',
    level: 1
  })

  // ==================== 报告摘要 ====================
  sections.push({
    id: 'summary',
    title: '报告摘要',
    type: 'heading',
    level: 1
  })

  sections.push({
    id: 'summary-content',
    title: '本报告期内，公司整体风险状况保持稳定，各项风险指标均在监管要求范围内。',
    type: 'paragraph',
    content: '本报告期内，公司整体风险状况保持稳定。资本充足率为14.5%，高于监管要求4个百分点；流动性比例62.8%，流动性覆盖率135.6%，均处于安全水平。不良贷款率1.65%，较上期下降0.15个百分点，资产质量持续改善。八大风险总体可控，信用风险和市场风险需重点关注。'
  })

  // ==================== 一、关键监管指标分析 ====================
  sections.push({
    id: 'h1-indicators',
    title: '一、关键监管指标分析',
    type: 'heading',
    level: 1
  })

  sections.push({
    id: 'h2-indicators-overview',
    title: '1.1 指标总览',
    type: 'heading',
    level: 2
  })

  // 16项关键监管指标概览
  sections.push({
    id: 'indicators-table',
    title: '16项关键监管指标一览表',
    type: 'table',
    source: 'dashboard',
    chartType: 'key-metrics-table',
    content: '展示资本充足率、流动性比例、不良贷款率等16项关键监管指标的当前值、变化趋势、监管阈值等'
  })

  sections.push({
    id: 'indicators-chart',
    title: '关键监管指标趋势图',
    type: 'chart',
    chartType: 'line',
    source: 'dashboard',
    content: '16项关键监管指标的近12个月趋势变化'
  })

  // 资本充足指标详细分析
  sections.push({
    id: 'h2-capital',
    title: '1.2 资本充足指标分析',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'capital-metrics',
    title: '资本充足率指标',
    type: 'metric-group',
    source: 'dashboard',
    content: '资本充足率、一级资本充足率、杠杆率等资本指标',
    metrics: ['CAR', 'T1CAR', 'LRV']
  })

  sections.push({
    id: 'capital-trend',
    title: '资本充足率趋势分析',
    type: 'chart',
    chartType: 'line',
    source: 'dashboard',
    content: '资本充足率、一级资本充足率近12个月趋势'
  })

  // 流动性指标详细分析
  sections.push({
    id: 'h2-liquidity',
    title: '1.3 流动性指标分析',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'liquidity-metrics',
    title: '流动性风险指标',
    type: 'metric-group',
    source: 'dashboard',
    content: '流动性比例、流动性覆盖率、存贷比等流动性指标',
    metrics: ['LR', 'LCR', 'LDR', 'CLD']
  })

  sections.push({
    id: 'liquidity-trend',
    title: '流动性指标趋势图',
    type: 'chart',
    chartType: 'line',
    source: 'dashboard',
    content: '流动性比例、流动性覆盖率近12个月趋势'
  })

  // 资产质量指标详细分析
  sections.push({
    id: 'h2-asset-quality',
    title: '1.4 资产质量指标分析',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'asset-quality-metrics',
    title: '资产质量指标',
    type: 'metric-group',
    source: 'dashboard',
    content: '不良资产率、不良贷款率、拨备覆盖率等资产质量指标',
    metrics: ['NAR', 'NPL', 'PCR', 'LRR', 'PLL']
  })

  sections.push({
    id: 'npl-trend',
    title: '不良贷款率变化趋势',
    type: 'chart',
    chartType: 'line',
    source: 'dashboard',
    content: '不良贷款率近12个月变化趋势'
  })

  sections.push({
    id: 'provision-trend',
    title: '拨备覆盖率变化趋势',
    type: 'chart',
    chartType: 'line',
    source: 'dashboard',
    content: '拨备覆盖率近12个月变化趋势'
  })

  // 盈利能力指标分析
  sections.push({
    id: 'h2-profitability',
    title: '1.5 盈利能力指标分析',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'profitability-metrics',
    title: '盈利能力指标',
    type: 'metric-group',
    source: 'dashboard',
    content: '资产利润率、资本利润率、成本收入比等盈利指标',
    metrics: ['ROA', 'ROE', 'CIR']
  })

  sections.push({
    id: 'profitability-trend',
    title: '盈利能力趋势图',
    type: 'chart',
    chartType: 'line',
    source: 'dashboard',
    content: 'ROA、ROE近12个月变化趋势'
  })

  // 集中度指标分析
  sections.push({
    id: 'h2-concentration',
    title: '1.6 风险集中度分析',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'concentration-metric',
    title: '最大十家客户集中度',
    type: 'metric',
    source: 'dashboard',
    content: '最大十家客户授信余额占资本净额的比例'
  })

  sections.push({
    id: 'concentration-analysis',
    title: '集中度风险分析',
    type: 'paragraph',
    content: '本期最大十家客户集中度为48.5%，较上期下降1.2个百分点，低于监管阈值50%，风险集中度处于可控范围。建议持续关注大额授信客户的风险变化，做好风险缓释措施。'
  })

  // ==================== 二、八大风险评估 ====================
  sections.push({
    id: 'h1-eight-risks',
    title: '二、八大风险评估',
    type: 'heading',
    level: 1
  })

  sections.push({
    id: 'eight-risks-overview',
    title: '2.1 八大风险总览',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'eight-risks-radar',
    title: '八大风险评分雷达图',
    type: 'chart',
    chartType: 'radar',
    source: 'dashboard',
    content: '信用风险、流动性风险、市场风险、操作风险、信息科技风险、声誉风险、法律合规风险、战略风险八大风险评分'
  })

  sections.push({
    id: 'eight-risks-table',
    title: '八大风险评分汇总表',
    type: 'table',
    source: 'dashboard',
    content: '八大风险的评分、等级、预警数量、事件数量统计'
  })

  // 信用风险评估
  sections.push({
    id: 'h2-credit-risk-dashboard',
    title: '2.2 信用风险评估',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'credit-risk-score',
    title: '信用风险评分',
    type: 'metric',
    source: 'dashboard',
    content: '信用风险综合评分72分，处于中风险水平'
  })

  sections.push({
    id: 'credit-risk-alerts',
    title: '信用风险预警统计',
    type: 'chart',
    chartType: 'bar',
    source: 'dashboard',
    content: '本期信用风险预警12条，风险事件28起'
  })

  // 流动性风险评估
  sections.push({
    id: 'h2-liquidity-risk-dashboard',
    title: '2.3 流动性风险评估',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'liquidity-risk-score',
    title: '流动性风险评分',
    type: 'metric',
    source: 'dashboard',
    content: '流动性风险综合评分88分，处于低风险水平'
  })

  sections.push({
    id: 'liquidity-risk-alerts',
    title: '流动性风险预警统计',
    type: 'chart',
    chartType: 'bar',
    source: 'dashboard',
    content: '本期流动性风险预警5条，风险事件8起'
  })

  // 市场风险评估
  sections.push({
    id: 'h2-market-risk-dashboard',
    title: '2.4 市场风险评估',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'market-risk-score',
    title: '市场风险评分',
    type: 'metric',
    source: 'dashboard',
    content: '市场风险综合评分65分，处于中风险水平'
  })

  sections.push({
    id: 'market-risk-alerts',
    title: '市场风险预警统计',
    type: 'chart',
    chartType: 'bar',
    source: 'dashboard',
    content: '本期市场风险预警18条，风险事件35起'
  })

  // 操作风险评估
  sections.push({
    id: 'h2-operational-risk-dashboard',
    title: '2.5 操作风险评估',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'operational-risk-score',
    title: '操作风险评分',
    type: 'metric',
    source: 'dashboard',
    content: '操作风险综合评分78分，处于中风险水平'
  })

  sections.push({
    id: 'operational-risk-alerts',
    title: '操作风险预警统计',
    type: 'chart',
    chartType: 'bar',
    source: 'dashboard',
    content: '本期操作风险预警9条，风险事件15起'
  })

  // ==================== 三、监管评级分析 ====================
  sections.push({
    id: 'h1-rating',
    title: '三、监管评级分析',
    type: 'heading',
    level: 1
  })

  sections.push({
    id: 'rating-overview',
    title: '3.1 监管评级总览',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'rating-score',
    title: '监管评级总得分',
    type: 'metric',
    source: 'dashboard',
    content: '监管评级定量指标总得分89.5分，最终评级为一级'
  })

  sections.push({
    id: 'rating-indicators-table',
    title: '18项监管评级定量指标得分表',
    type: 'table',
    source: 'dashboard',
    content: '18项监管评级定量指标的名称、权重、指标值、得分'
  })

  sections.push({
    id: 'rating-indicators-chart',
    title: '监管评级指标得分分布',
    type: 'chart',
    chartType: 'bar',
    source: 'dashboard',
    content: '18项监管评级指标的得分分布情况'
  })

  sections.push({
    id: 'rating-weight-analysis',
    title: '监管评级权重分析',
    type: 'chart',
    chartType: 'pie',
    source: 'dashboard',
    content: '各评级指标权重占比'
  })

  // ==================== 四、信用风险专题分析 ====================
  sections.push({
    id: 'h1-credit-detail',
    title: '四、信用风险专题分析',
    type: 'heading',
    level: 1
  })

  sections.push({
    id: 'credit-overview',
    title: '4.1 信用风险概览',
    type: 'metric',
    source: 'credit-risk'
  })

  sections.push({
    id: 'npl-analysis',
    title: '不良贷款分析',
    type: 'chart',
    chartType: 'line',
    source: 'credit-risk',
    content: '不良贷款率、不良贷款余额近12个月变化'
  })

  sections.push({
    id: 'industry-distribution',
    title: '贷款行业分布',
    type: 'chart',
    chartType: 'pie',
    source: 'credit-risk',
    content: '贷款在制造业、批发零售业、房地产业等行业的分布'
  })

  sections.push({
    id: 'customer-rating',
    title: '客户评级分布',
    type: 'table',
    source: 'credit-risk',
    content: '各信用评级客户数量和金额分布'
  })

  // ==================== 五、流动性风险专题分析 ====================
  sections.push({
    id: 'h1-liquidity-detail',
    title: '五、流动性风险专题分析',
    type: 'heading',
    level: 1
  })

  sections.push({
    id: 'liquidity-overview',
    title: '5.1 流动性风险概览',
    type: 'metric',
    source: 'liquidity-risk'
  })

  sections.push({
    id: 'lcr-analysis',
    title: '流动性覆盖率分析',
    type: 'chart',
    chartType: 'line',
    source: 'liquidity-risk',
    content: '流动性覆盖率近12个月变化趋势'
  })

  sections.push({
    id: 'liquidity-gap',
    title: '流动性缺口分析',
    type: 'chart',
    chartType: 'bar',
    source: 'liquidity-risk',
    content: '各期限档位的流动性缺口情况'
  })

  // ==================== 六、市场风险专题分析 ====================
  sections.push({
    id: 'h1-market-detail',
    title: '六、市场风险专题分析',
    type: 'heading',
    level: 1
  })

  sections.push({
    id: 'var-analysis',
    title: 'VaR分析',
    type: 'chart',
    chartType: 'bar',
    source: 'market-risk',
    content: 'VaR值及其近12个月变化'
  })

  sections.push({
    id: 'interest-rate-risk',
    title: '利率风险分析',
    type: 'chart',
    chartType: 'line',
    source: 'market-risk',
    content: '利率敏感性分析'
  })

  // ==================== 七、操作风险专题分析 ====================
  sections.push({
    id: 'h1-operational-detail',
    title: '七、操作风险专题分析',
    type: 'heading',
    level: 1
  })

  sections.push({
    id: 'loss-events',
    title: '损失事件统计',
    type: 'table',
    source: 'operational-risk',
    content: '按类型统计的操作风险损失事件数量和金额'
  })

  sections.push({
    id: 'loss-events-trend',
    title: '损失事件趋势',
    type: 'chart',
    chartType: 'line',
    source: 'operational-risk',
    content: '操作风险损失事件近12个月变化趋势'
  })

  // ==================== 八、风险预警汇总 ====================
  sections.push({
    id: 'h1-alerts',
    title: '八、风险预警汇总',
    type: 'heading',
    level: 1
  })

  sections.push({
    id: 'recent-alerts',
    title: '本期重要预警',
    type: 'table',
    source: 'dashboard',
    content: '本期各类风险预警清单，包括预警类型、内容、等级和时间'
  })

  sections.push({
    id: 'alert-distribution',
    title: '预警类型分布',
    type: 'chart',
    chartType: 'pie',
    source: 'dashboard',
    content: '各类风险预警的数量分布'
  })

  // ==================== 九、风险结论与建议 ====================
  sections.push({
    id: 'h1-conclusion',
    title: '九、风险结论与建议',
    type: 'heading',
    level: 1
  })

  sections.push({
    id: 'conclusion-overview',
    title: '9.1 总体评价',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'conclusion-content',
    title: '综上所述，公司整体风险可控，但仍需关注部分指标的变动趋势。',
    type: 'paragraph',
    content: '本报告期内，公司整体风险状况保持稳定。资本充足水平良好，流动性充裕，资产质量持续改善。八大风险总体可控，信用风险和市场风险处于中等水平，需要重点关注。建议持续监控关键指标变化，加强风险预警和应对能力。'
  })

  sections.push({
    id: 'recommendations',
    title: '9.2 改进建议',
    type: 'heading',
    level: 2
  })

  sections.push({
    id: 'recommendations-content',
    title: '风险管理改进建议',
    type: 'list',
    content: '1）持续监控信用风险指标变化，加强贷后管理；2）保持充足的流动性储备，优化资产负债结构；3）完善操作风险管理制度，减少风险事件发生；4）加强市场风险监测，提高风险对冲能力；5）持续优化资本结构，提升资本充足水平。'
  })

  // ==================== 报告结尾 ====================
  sections.push({
    id: 'footer',
    title: '报告生成时间',
    type: 'footer',
    level: 2
  })

  return sections
}

/**
 * 填充报告章节的实际数据
 */
export function fillReportData(sections) {
  const dashboardData = getDashboardData()
  const creditData = getCreditRiskData()
  const liquidityData = getLiquidityRiskData()
  const marketData = getMarketRiskData()
  const operationalData = getOperationalRiskData()

  return sections.map(section => {
    switch (section.source) {
      case 'dashboard':
        // 16项关键监管指标表格
        if (section.id === 'indicators-table') {
          return {
            ...section,
            data: dashboardData.keyMetrics.map(metric => ({
              指标名称: metric.name,
              指标编码: metric.code,
              当前值: metric.value,
              变化: metric.trend,
              监管阈值: metric.regulatoryThreshold,
              行业平均: metric.industryAverage,
              行业排名: `${metric.rank}/${metric.totalCompanies}`,
              状态: metric.status
            }))
          }
        }
        // 指标趋势图
        if (section.id === 'indicators-chart' || section.id === 'capital-trend') {
          return {
            ...section,
            data: {
              labels: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
              series: dashboardData.keyMetrics.slice(0, 5).map(metric => ({
                name: metric.name,
                data: metric.trendData.map(d => d.value)
              }))
            }
          }
        }
        // 资本充足指标组
        if (section.id === 'capital-metrics') {
          return {
            ...section,
            data: dashboardData.keyMetrics.filter(m => ['CAR', 'T1CAR', 'LRV'].includes(m.code))
          }
        }
        // 流动性指标组
        if (section.id === 'liquidity-metrics') {
          return {
            ...section,
            data: dashboardData.keyMetrics.filter(m => ['LR', 'LCR', 'LDR', 'CLD'].includes(m.code))
          }
        }
        // 资产质量指标组
        if (section.id === 'asset-quality-metrics') {
          return {
            ...section,
            data: dashboardData.keyMetrics.filter(m => ['NAR', 'NPL', 'PCR', 'LRR', 'PLL'].includes(m.code))
          }
        }
        // 盈利能力指标组
        if (section.id === 'profitability-metrics') {
          return {
            ...section,
            data: dashboardData.keyMetrics.filter(m => ['ROA', 'ROE', 'CIR'].includes(m.code))
          }
        }
        // 八大风险雷达图
        if (section.id === 'eight-risks-radar') {
          return {
            ...section,
            data: {
              indicators: dashboardData.eightRisks.map(r => r.name),
              scores: dashboardData.eightRisks.map(r => r.score)
            }
          }
        }
        // 八大风险汇总表
        if (section.id === 'eight-risks-table') {
          return {
            ...section,
            data: dashboardData.eightRisks.map(risk => ({
              风险类型: risk.name,
              风险评分: risk.score,
              风险等级: risk.level,
              预警数量: risk.alertCount,
              事件数量: risk.eventCount
            }))
          }
        }
        // 单个风险评分
        if (section.id.includes('-score') && section.id !== 'rating-score') {
          const riskTypeMap = {
            'credit-risk-score': '信用风险',
            'liquidity-risk-score': '流动性风险',
            'market-risk-score': '市场风险',
            'operational-risk-score': '操作风险'
          }
          const riskName = riskTypeMap[section.id]
          const risk = dashboardData.eightRisks.find(r => r.name === riskName)
          return {
            ...section,
            value: `${risk.score}分`,
            change: risk.level,
            level: risk.level,
            alertCount: risk.alertCount,
            eventCount: risk.eventCount
          }
        }
        // 风险预警统计图
        if (section.id.includes('-alerts')) {
          return {
            ...section,
            data: {
              categories: dashboardData.eightRisks.map(r => r.name),
              values: dashboardData.eightRisks.map(r => r.alertCount)
            }
          }
        }
        // 监管评级得分
        if (section.id === 'rating-score') {
          return {
            ...section,
            value: `${dashboardData.totalRatingScore}分`,
            rating: dashboardData.finalRating
          }
        }
        // 监管评级指标表
        if (section.id === 'rating-indicators-table') {
          return {
            ...section,
            data: dashboardData.ratingIndicators.map(ind => ({
              指标编码: ind.code,
              指标名称: ind.name,
              权重: `${ind.weight}%`,
              指标值: ind.value,
              描述: ind.description
            }))
          }
        }
        // 监管评级指标图
        if (section.id === 'rating-indicators-chart') {
          return {
            ...section,
            data: {
              categories: dashboardData.ratingIndicators.map(ind => ind.name),
              values: dashboardData.ratingIndicators.map(ind => ind.value)
            }
          }
        }
        // 集中度指标
        if (section.id === 'concentration-metric') {
          const metric = dashboardData.keyMetrics.find(m => m.code === 'CTD10')
          return {
            ...section,
            value: metric.value,
            change: metric.trend,
            threshold: metric.regulatoryThreshold
          }
        }
        break

      case 'credit-risk':
        if (section.title.includes('信用风险概览')) {
          return {
            ...section,
            value: creditData.不良贷款率.value,
            change: creditData.不良贷款率.change
          }
        }
        if (section.id === 'industry-distribution') {
          return {
            ...section,
            data: {
              categories: creditData.行业分布.map(i => i.industry),
              values: creditData.行业分布.map(i => parseFloat(i.ratio))
            }
          }
        }
        if (section.id === 'customer-rating') {
          return {
            ...section,
            data: creditData.客户评级分布
          }
        }
        break

      case 'liquidity-risk':
        if (section.title.includes('流动性风险概览')) {
          return {
            ...section,
            value: liquidityData.流动性覆盖率.value,
            change: liquidityData.流动性覆盖率.change
          }
        }
        if (section.id === 'liquidity-gap') {
          return {
            ...section,
            data: {
              categories: liquidityData.流动性缺口.map(g => g.period),
              assets: liquidityData.流动性缺口.map(g => parseFloat(g.gap)),
              liabilities: liquidityData.流动性缺口.map(g => parseFloat(g.ratio))
            }
          }
        }
        break

      case 'market-risk':
        if (section.title.includes('VaR分析')) {
          return {
            ...section,
            value: marketData.VaR.value,
            change: marketData.VaR.change
          }
        }
        break

      case 'operational-risk':
        if (section.title.includes('损失事件统计')) {
          return {
            ...section,
            data: operationalData.事件分布
          }
        }
        if (section.id === 'loss-events-trend') {
          return {
            ...section,
            data: {
              months: ['1月', '2月', '3月', '4月', '5月', '6月'],
              values: [3, 2, 4, 3, 2, 1]
            }
          }
        }
        break
    }

    return section
  })
}
