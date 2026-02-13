/**
 * 全风系统 - 预警规则配置
 *
 * 说明：
 * - 本文件定义系统内所有预警规则和阈值配置
 * - 预警级别：info(信息提示)、warning(预警)、alert(报警)、critical(严重)
 * - 部分阈值为建议值，可根据实际业务调整
 */

// ==================== 一、驾驶舱指标预警规则 ====================

/**
 * 1.1 关键监管指标预警规则（16项）
 * 参考：财务公司管理办法、监管报送指标计算规则
 */
export const regulatoryIndicatorRules = {
  // 资本充足率
  capitalAdequacyRatio: {
    code: 'R001',
    name: '资本充足率',
    thresholds: {
      critical: 10,      // 严重：低于10%
      alert: 10.5,       // 报警：低于10.5%
      warning: 11,       // 预警：低于11%
      normal: 12         // 正常：12%以上
    },
    frequency: 'daily',
    dataSource: 'capital_adequacy_data',
    formula: '(资本净额 / 加权风险资产) × 100%',
    description: '资本净额与加权风险资产的比值，反映银行资本充足程度'
  },

  // 流动性比例
  liquidityRatio: {
    code: 'R002',
    name: '流动性比例',
    thresholds: {
      critical: 20,      // 严重：低于20%
      alert: 25,         // 报警：低于25%（监管标准）
      warning: 30,       // 预警：低于30%
      normal: 35         // 正常：35%以上
    },
    frequency: 'daily',
    dataSource: 'liquidity_ratio_data',
    formula: '(流动性资产 / 流动性负债) × 100%',
    description: '流动性资产与流动性负债的比值，反映短期偿债能力'
  },

  // 贷款比例
  loanRatio: {
    code: 'R003',
    name: '贷款比例',
    thresholds: {
      critical: 80,      // 严重：高于80%
      alert: 75,         // 报警：高于75%
      warning: 70,       // 预警：高于70%
      normal: 65         // 正常：65%以下
    },
    frequency: 'daily',
    dataSource: 'loan_ratio_data',
    formula: '(贷款余额 / 资产总额) × 100%',
    description: '贷款余额与资产总额的比值'
  },

  // 集团外负债总额/资本净额
  groupExternalDebtToCapital: {
    code: 'R004',
    name: '集团外负债总额/资本净额',
    thresholds: {
      critical: 200,     // 严重：高于200%
      alert: 150,        // 报警：高于150%
      warning: 120,       // 预警：高于120%
      normal: 100        // 正常：100%以下
    },
    frequency: 'daily',
    dataSource: 'external_debt_data',
    formula: '(集团外负债总额 / 资本净额) × 100%',
    description: '反映集团外部负债规模'
  },

  // 不良资产率
  nonPerformingAssetRatio: {
    code: 'R005',
    name: '不良资产率',
    thresholds: {
      critical: 4,       // 严重：高于4%
      alert: 3,          // 报警：高于3%
      warning: 2,         // 预警：高于2%
      normal: 1.5        // 正常：1.5%以下
    },
    frequency: 'monthly',
    dataSource: 'asset_quality_data',
    formula: '(不良资产余额 / 资产总额) × 100%',
    description: '不良资产与资产总额的比值'
  },

  // 不良贷款率
  nonPerformingLoanRatio: {
    code: 'R006',
    name: '不良贷款率',
    thresholds: {
      critical: 3,       // 严重：高于3%
      alert: 2.5,        // 报警：高于2.5%
      warning: 2,         // 预警：高于2%（建议控制线）
      normal: 1.5        // 正常：1.5%以下
    },
    frequency: 'monthly',
    dataSource: 'loan_quality_data',
    formula: '(不良贷款余额 / 贷款总额) × 100%',
    description: '不良贷款与贷款总额的比值'
  },

  // 拨备覆盖率
  provisionCoverageRatio: {
    code: 'R007',
    name: '拨备覆盖率',
    thresholds: {
      critical: 120,     // 严重：低于120%
      alert: 130,        // 报警：低于130%
      warning: 150,       // 预警：低于150%（建议值）
      normal: 180        // 正常：180%以上
    },
    frequency: 'monthly',
    dataSource: 'provision_data',
    formula: '(贷款损失准备余额 / 不良贷款余额) × 100%',
    description: '贷款损失准备与不良贷款的比值，反映风险抵补能力'
  },

  // 贷款拨备率
  loanProvisionRatio: {
    code: 'R008',
    name: '贷款拨备率',
    thresholds: {
      critical: 2,       // 严重：低于2%
      alert: 2.2,        // 报警：低于2.2%
      warning: 2.5,       // 预警：低于2.5%
      normal: 3          // 正常：3%以上
    },
    frequency: 'monthly',
    dataSource: 'provision_data',
    formula: '(贷款损失准备余额 / 贷款总额) × 100%',
    description: '贷款损失准备与贷款总额的比值'
  },

  // 自有固定资产比例
  fixedAssetRatio: {
    code: 'R009',
    name: '自有固定资产比例',
    thresholds: {
      critical: 40,      // 严重：高于40%
      alert: 35,         // 报警：高于35%
      warning: 30,        // 预警：高于30%
      normal: 25         // 正常：25%以下
    },
    frequency: 'daily',
    dataSource: 'fixed_asset_data',
    formula: '(自有固定资产 / 资本净额) × 100%',
    description: '自有固定资产与资本净额的比值'
  },

  // 投资比例
  investmentRatio: {
    code: 'R010',
    name: '投资比例',
    thresholds: {
      critical: 75,      // 严重：高于75%
      alert: 70,         // 报警：高于70%
      warning: 65,        // 预警：高于65%
      normal: 60         // 正常：60%以下
    },
    frequency: 'daily',
    dataSource: 'investment_data',
    formula: '(投资总额 / 资本净额) × 100%',
    description: '投资总额与资本净额的比值'
  },

  // 票据承兑余额/资产总额
  billAcceptanceToAssets: {
    code: 'R011',
    name: '票据承兑余额/资产总额',
    thresholds: {
      critical: 30,      // 严重：高于30%
      alert: 25,         // 报警：高于25%
      warning: 20,        // 预警：高于20%
      normal: 15         // 正常：15%以下
    },
    frequency: 'daily',
    dataSource: 'bill_acceptance_data',
    formula: '(票据承兑余额 / 资产总额) × 100%',
    description: '票据承兑余额与资产总额的比值'
  },

  // 票据承兑余额/存放同业
  billAcceptanceToDueFromBanks: {
    code: 'R012',
    name: '票据承兑余额/存放同业',
    thresholds: {
      critical: 150,     // 严重：高于150%
      alert: 120,        // 报警：高于120%
      warning: 100,       // 预警：高于100%
      normal: 80         // 正常：80%以下
    },
    frequency: 'daily',
    dataSource: 'bill_acceptance_data',
    formula: '(票据承兑余额 / 存放同业余额) × 100%',
    description: '票据承兑余额与存放同业的比值'
  },

  // (票据承兑+转贴现)/资本净额
  billAcceptanceAndDiscountToCapital: {
    code: 'R013',
    name: '(票据承兑+转贴现)/资本净额',
    thresholds: {
      critical: 150,     // 严重：高于150%
      alert: 120,        // 报警：高于120%
      warning: 100,       // 预警：高于100%
      normal: 80         // 正常：80%以下
    },
    frequency: 'daily',
    dataSource: 'bill_acceptance_data',
    formula: '((票据承兑余额 + 转贴现余额) / 资本净额) × 100%',
    description: '票据业务总量与资本净额的比值'
  },

  // 承兑汇票保证金余额/存款总额
  billMarginToDeposits: {
    code: 'R014',
    name: '承兑汇票保证金余额/存款总额',
    thresholds: {
      critical: 15,      // 严重：高于15%
      alert: 12,         // 报警：高于12%
      warning: 10,        // 预警：高于10%
      normal: 8          // 正常：8%以下
    },
    frequency: 'daily',
    dataSource: 'bill_margin_data',
    formula: '(承兑汇票保证金余额 / 存款总额) × 100%',
    description: '承兑汇票保证金与存款总额的比值'
  }
}

/**
 * 1.2 监管评级定量指标得分规则（18项）
 * 参考：《财务公司监管评级办法》
 */
export const regulatoryRatingRules = {
  // 功能定位 - 半年平均全口径资金集中度
  averageFundConcentration: {
    code: 'RR001',
    name: '半年平均全口径资金集中度',
    scoreLevels: [
      { min: 90, max: 100, score: 100 },  // 90%-100%得100分
      { min: 80, max: 90, score: 90 },    // 80%-90%得90分
      { min: 70, max: 80, score: 80 },    // 70%-80%得80分
      { min: 60, max: 70, score: 70 },    // 60%-70%得70分
      { min: 0, max: 60, score: 60 }      // 0%-60%得60分
    ],
    weight: 10, // 权重10%
    description: '反映资金归集能力'
  },

  // 风险管理 - 不良资产率
  riskAssetRatio: {
    code: 'RR002',
    name: '不良资产率',
    scoreLevels: [
      { min: 0, max: 0.5, score: 100 },    // 0-0.5%得100分
      { min: 0.5, max: 1, score: 90 },     // 0.5%-1%得90分
      { min: 1, max: 1.5, score: 80 },     // 1%-1.5%得80分
      { min: 1.5, max: 2, score: 70 },     // 1.5%-2%得70分
      { min: 2, max: 100, score: 60 }      // 2%以上得60分
    ],
    weight: 8,
    description: '反映资产质量'
  },

  // 风险管理 - 境内账户集中比例
  domesticAccountConcentration: {
    code: 'RR003',
    name: '境内账户集中比例',
    scoreLevels: [
      { min: 90, max: 100, score: 100 },
      { min: 80, max: 90, score: 90 },
      { min: 70, max: 80, score: 80 },
      { min: 60, max: 70, score: 70 },
      { min: 0, max: 60, score: 60 }
    ],
    weight: 6,
    description: '反映账户管理能力'
  },

  // 风险管理 - 不良贷款率
  nonPerformingLoanRatio: {
    code: 'RR004',
    name: '不良贷款率',
    scoreLevels: [
      { min: 0, max: 0.5, score: 100 },
      { min: 0.5, max: 1, score: 90 },
      { min: 1, max: 1.5, score: 80 },
      { min: 1.5, max: 2, score: 70 },
      { min: 2, max: 100, score: 60 }
    ],
    weight: 10,
    description: '反映信贷资产质量'
  },

  // 风险管理 - 结算收支比
  settlementRatio: {
    code: 'RR005',
    name: '结算收支比',
    scoreLevels: [
      { min: 95, max: 100, score: 100 },   // 95%-100%得100分
      { min: 90, max: 95, score: 90 },     // 90%-95%得90分
      { min: 85, max: 90, score: 80 },     // 85%-90%得80分
      { min: 80, max: 85, score: 70 },     // 80%-85%得70分
      { min: 0, max: 80, score: 60 }       // 0%-80%得60分
    ],
    weight: 6,
    description: '反映结算服务质量'
  },

  // 风险管理 - 拨备覆盖率
  provisionCoverageRatio: {
    code: 'RR006',
    name: '拨备覆盖率',
    scoreLevels: [
      { min: 180, max: 100, score: 100 },  // 180%以上得100分
      { min: 160, max: 180, score: 90 },   // 160%-180%得90分
      { min: 150, max: 160, score: 85 },   // 150%-160%得85分
      { min: 130, max: 150, score: 75 },   // 130%-150%得75分
      { min: 0, max: 130, score: 60 }      // 0%-130%得60分
    ],
    weight: 10,
    description: '反映风险抵补能力'
  },

  // 资本管理 - 贷款拨备率
  loanProvisionRatio: {
    code: 'RR007',
    name: '贷款拨备率',
    scoreLevels: [
      { min: 3, max: 100, score: 100 },     // 3%以上得100分
      { min: 2.8, max: 3, score: 95 },      // 2.8%-3%得95分
      { min: 2.5, max: 2.8, score: 90 },    // 2.5%-2.8%得90分
      { min: 2, max: 2.5, score: 80 },      // 2%-2.5%得80分
      { min: 0, max: 2, score: 60 }         // 0%-2%得60分
    ],
    weight: 8,
    description: '反映拨备计提水平'
  },

  // 资本管理 - 资本充足率
  capitalAdequacyRatio: {
    code: 'RR008',
    name: '资本充足率',
    scoreLevels: [
      { min: 14, max: 100, score: 100 },    // 14%以上得100分
      { min: 12, max: 14, score: 90 },      // 12%-14%得90分
      { min: 11, max: 12, score: 80 },      // 11%-12%得80分
      { min: 10.5, max: 11, score: 70 },    // 10.5%-11%得70分
      { min: 0, max: 10.5, score: 60 }      // 0%-10.5%得60分
    ],
    weight: 15,
    description: '反映资本充足程度'
  },

  // 资本管理 - 流动性比例
  liquidityRatio: {
    code: 'RR009',
    name: '流动性比例',
    scoreLevels: [
      { min: 40, max: 100, score: 100 },    // 40%以上得100分
      { min: 35, max: 40, score: 95 },      // 35%-40%得95分
      { min: 30, max: 35, score: 90 },      // 30%-35%得90分
      { min: 25, max: 30, score: 75 },      // 25%-30%得75分
      { min: 0, max: 25, score: 60 }         // 0%-25%得60分
    ],
    weight: 12,
    description: '反映流动性安全边际'
  },

  // 资本管理 - 一级资本充足率
  tier1CapitalRatio: {
    code: 'RR010',
    name: '一级资本充足率',
    scoreLevels: [
      { min: 12, max: 100, score: 100 },    // 12%以上得100分
      { min: 10, max: 12, score: 90 },      // 10%-12%得90分
      { min: 9, max: 10, score: 80 },       // 9%-10%得80分
      { min: 8.5, max: 9, score: 70 },      // 8.5%-9%得70分
      { min: 0, max: 8.5, score: 60 }       // 0%-8.5%得60分
    ],
    weight: 10,
    description: '反映核心资本充足程度'
  },

  // 资本管理 - 贷款比例
  loanRatio: {
    code: 'RR011',
    name: '贷款比例',
    scoreLevels: [
      { min: 0, max: 50, score: 100 },      // 0%-50%得100分
      { min: 50, max: 60, score: 95 },      // 50%-60%得95分
      { min: 60, max: 70, score: 85 },      // 60%-70%得85分
      { min: 70, max: 75, score: 75 },      // 70%-75%得75分
      { min: 75, max: 100, score: 60 }      // 75%以上得60分
    ],
    weight: 8,
    description: '反映贷款业务占比'
  },

  // 资本管理 - 核心一级资本充足率
  coreTier1CapitalRatio: {
    code: 'RR012',
    name: '核心一级资本充足率',
    scoreLevels: [
      { min: 10, max: 100, score: 100 },    // 10%以上得100分
      { min: 9, max: 10, score: 90 },       // 9%-10%得90分
      { min: 8, max: 9, score: 80 },        // 8%-9%得80分
      { min: 7.5, max: 8, score: 70 },      // 7.5%-8%得70分
      { min: 0, max: 7.5, score: 60 }       // 0%-7.5%得60分
    ],
    weight: 10,
    description: '反映核心一级资本充足程度'
  },

  // 集团经营与支持 - 集团外负债比例
  groupExternalDebtRatio: {
    code: 'RR013',
    name: '集团外负债比例',
    scoreLevels: [
      { min: 0, max: 80, score: 100 },      // 0%-80%得100分
      { min: 80, max: 100, score: 90 },     // 80%-100%得90分
      { min: 100, max: 120, score: 80 },    // 100%-120%得80分
      { min: 120, max: 150, score: 70 },    // 120%-150%得70分
      { min: 150, max: 100, score: 60 }     // 150%以上得60分
    ],
    weight: 8,
    description: '反映集团外负债规模'
  },

  // 集团经营与支持 - 资产负债率
  assetLiabilityRatio: {
    code: 'RR014',
    name: '资产负债率',
    scoreLevels: [
      { min: 0, max: 60, score: 100 },      // 0%-60%得100分
      { min: 60, max: 70, score: 90 },      // 60%-70%得90分
      { min: 70, max: 75, score: 80 },      // 70%-75%得80分
      { min: 75, max: 80, score: 70 },      // 75%-80%得70分
      { min: 80, max: 100, score: 60 }      // 80%以上得60分
    ],
    weight: 8,
    description: '反映资产负债结构'
  },

  // 集团经营与支持 - 净资产收益率
  roe: {
    code: 'RR015',
    name: '净资产收益率',
    scoreLevels: [
      { min: 15, max: 100, score: 100 },    // 15%以上得100分
      { min: 12, max: 15, score: 90 },      // 12%-15%得90分
      { min: 10, max: 12, score: 80 },      // 10%-12%得80分
      { min: 8, max: 10, score: 70 },       // 8%-10%得70分
      { min: 0, max: 8, score: 60 }         // 0%-8%得60分
    ],
    weight: 10,
    description: '反映盈利能力'
  },

  // 集团经营与支持 - 现金流动负债比率
  cashFlowToDebtRatio: {
    code: 'RR016',
    name: '现金流动负债比率',
    scoreLevels: [
      { min: 30, max: 100, score: 100 },    // 30%以上得100分
      { min: 25, max: 30, score: 90 },      // 25%-30%得90分
      { min: 20, max: 25, score: 80 },      // 20%-25%得80分
      { min: 15, max: 20, score: 70 },      // 15%-20%得70分
      { min: 0, max: 15, score: 60 }        // 0%-15%得60分
    ],
    weight: 8,
    description: '反映短期偿债能力'
  }
}

// ==================== 二、流动性风险预警规则 ====================

/**
 * 2.1 流动性风险指标预警规则
 */
export const liquidityRiskRules = {
  // 流动性覆盖率
  liquidityCoverageRatio: {
    code: 'L001',
    name: '流动性覆盖率',
    thresholds: {
      critical: 100,     // 严重：低于100%（监管标准）
      alert: 110,        // 报警：低于110%
      warning: 120,       // 预警：低于120%
      normal: 130        // 正常：130%以上
    },
    frequency: 'daily',
    description: '高质量流动性资产与未来30天现金净流出量的比值'
  },

  // 流动性比例
  liquidityRatio: {
    code: 'L002',
    name: '流动性比例',
    thresholds: {
      critical: 20,      // 严重：低于20%
      alert: 25,         // 报警：低于25%（监管标准）
      warning: 30,       // 预警：低于30%
      normal: 35         // 正常：35%以上
    },
    frequency: 'daily',
    description: '流动性资产与流动性负债的比值'
  },

  // 流动性匹配率
  liquidityMatchingRatio: {
    code: 'L003',
    name: '流动性匹配率',
    thresholds: {
      critical: 85,      // 严重：低于85%
      alert: 90,         // 报警：低于90%
      warning: 95,       // 预警：低于95%
      normal: 100        // 正常：100%以上
    },
    frequency: 'monthly',
    description: '反映资产负债期限匹配程度'
  },

  // 优质流动性资产充足率
  highQualityLiquidityAssetsRatio: {
    code: 'L004',
    name: '优质流动性资产充足率',
    thresholds: {
      critical: 100,     // 严重：低于100%（监管标准）
      alert: 110,        // 报警：低于110%
      warning: 120,       // 预警：低于120%
      normal: 130        // 正常：130%以上
    },
    frequency: 'monthly',
    description: '优质流动性资产与短期负债的比值'
  },

  // 存贷比
  loanToDepositRatio: {
    code: 'L005',
    name: '存贷比',
    thresholds: {
      critical: 80,      // 严重：高于80%
      alert: 75,         // 报警：高于75%
      warning: 70,       // 预警：高于70%
      normal: 65         // 正常：65%以下
    },
    frequency: 'daily',
    description: '贷款总额与存款总额的比值'
  },

  // 核心负债依存度
  coreLiabilityDependencyRatio: {
    code: 'L006',
    name: '核心负债依存度',
    thresholds: {
      critical: 60,      // 严重：低于60%
      alert: 65,         // 报警：低于65%
      warning: 70,       // 预警：低于70%
      normal: 75         // 正常：75%以上
    },
    frequency: 'monthly',
    description: '核心负债与总负债的比值'
  },

  // 流动性缺口率
  liquidityGapRatio: {
    code: 'L007',
    name: '流动性缺口率',
    thresholds: {
      critical: -10,     // 严重：低于-10%
      alert: -5,         // 报警：低于-5%
      warning: 0,         // 预警：低于0%
      normal: 5          // 正常：5%以上
    },
    frequency: 'monthly',
    description: '反映流动性缺口情况'
  },

  // 日均备付率
  dailyReserveRatio: {
    code: 'L008',
    name: '日均备付率',
    thresholds: {
      critical: 1.5,     // 严重：低于1.5%
      alert: 2,          // 报警：低于2%
      warning: 2.5,       // 预警：低于2.5%
      normal: 3          // 正常：3%以上
    },
    frequency: 'daily',
    description: '日均备付金额与日均存款的比值'
  }
}

// ==================== 三、操作风险预警规则 ====================

/**
 * 3.1 操作风险规则配置
 */
export const operationalRiskRules = {
  // 大额交易限额
  largeTransactionLimit: {
    code: 'O001',
    name: '大额交易限额',
    rules: {
      privatePayment: {
        limit: 500000,           // 对私支付：50万元
        alert: true,             // 超限报警
        description: '对私单笔支付超过50万元'
      },
      corporatePayment: {
        limit: 5000000,          // 对公支付：500万元
        alert: true,             // 超限报警
        description: '对公单笔支付超过500万元'
      },
      dailyTotal: {
        limit: 20000000,         // 单日累计：2000万元
        alert: true,             // 超限报警
        description: '单日累计交易超过2000万元'
      }
    },
    action: 'monitor_and_alert',  // 监控并报警
    description: '监测超过限额的大额交易'
  },

  // 密码重试监控
  passwordRetryLimit: {
    code: 'O002',
    name: '密码重试限制',
    rules: {
      maxRetries: 5,             // 最大重试次数：5次
      lockoutDuration: 1800,     // 锁定时长：30分钟（1800秒）
      alertOn: 4,                // 第4次重试时预警
      lockOn: 5                  // 第5次重试时锁定
    },
    action: 'lock_account',       // 锁定账户
    description: '密码连续输错超过5次锁定账户30分钟'
  },

  // 账户对账超期预警
  accountReconciliationOverdue: {
    code: 'O003',
    name: '账户对账超期预警',
    rules: {
      warningDays: 25,           // 提前预警：25天未对账
      alertDays: 30,             // 报警：30天未对账
      criticalDays: 60           // 严重：60天未对账
    },
    action: 'alert_and_report',   // 预警并上报
    description: '超过30天未对账触发预警'
  },

  // 证照过期提前预警
  licenseExpiryWarning: {
    code: 'O004',
    name: '证照过期提前预警',
    rules: {
      businessLicense: 30,       // 营业执照：提前30天
      legalPersonID: 30,         // 法人身份证：提前30天
      otherCertificates: 60      // 其他证照：提前60天
    },
    action: 'advance_warning',   // 提前预警
    description: '证照到期前30天预警'
  },

  // 贷款利率偏离度监测
  loanInterestRateDeviation: {
    code: 'O005',
    name: '贷款利率偏离度监测',
    rules: {
      maxDeviation: 0.5,         // 最大偏离：±50bp（0.5%）
      benchmarkType: 'lpr',      // 基准类型：LPR
      warningThreshold: 0.3,    // 预警阈值：±30bp
      alertThreshold: 0.5       // 报警阈值：±50bp
    },
    action: 'monitor_and_alert',
    description: '监测贷款利率与基准利率偏离度'
  },

  // 存款利率偏离度监测
  depositInterestRateDeviation: {
    code: 'O006',
    name: '存款利率偏离度监测',
    rules: {
      maxDeviation: 0.5,         // 最大偏离：±50bp（0.5%）
      benchmarkType: 'central_bank_rate',  // 基准类型：央行利率
      warningThreshold: 0.3,    // 预警阈值：±30bp
      alertThreshold: 0.5       // 报警阈值：±50bp
    },
    action: 'monitor_and_alert',
    description: '监测存款利率与基准利率偏离度'
  },

  // 授信合同到期提前预警
  creditContractExpiryWarning: {
    code: 'O007',
    name: '授信合同到期提前预警',
    rules: {
      advanceDays: 60,           // 提前预警：60天（2个月）
      reminderDays: [60, 30, 7], // 提醒节点：60天、30天、7天
      escalateDays: 30           // 升级节点：30天内升级处理
    },
    action: 'advance_notification',
    description: '授信合同到期前60天开始预警'
  },

  // 冲正交易监控
  reversalTransactionMonitor: {
    code: 'O008',
    name: '冲正交易监控',
    rules: {
      amountAlert: 100000,       // 金额预警：10万元以上
      timeAlert: 'same_day',     // 时间预警：当日冲正
      frequencyAlert: 3,         // 频率预警：同一账户3次以上
      autoCheck: true            // 自动检查：核对原始交易
    },
    action: 'investigate_and_alert',
    description: '监控异常冲正交易（大额、频繁、当日）'
  }
}

// ==================== 四、成员单位360预警规则 ====================

/**
 * 4.1 财务预警规则（29项）
 */
export const financialAlertRules = {
  // 1. 销售、利润、利润率持续下降
  salesProfitDecline: {
    code: 'F001',
    name: '销售利润持续下降',
    conditions: {
      consecutiveQuarters: 3,    // 连续3个季度
      salesDeclineRate: 10,     // 销售下降率：10%
      profitDeclineRate: 15,    // 利润下降率：15%
      marginDeclineRate: 5      // 利润率下降率：5%
    },
    alertLevel: 'warning',
    description: '连续3个季度销售、利润、利润率均下降'
  },

  // 2. 以前年度销售大幅增长，本年高额信用减值
  highCreditImpairment: {
    code: 'F002',
    name: '以前年度销售大幅增长，本年高额信用减值',
    conditions: {
      previousGrowthRate: 30,   // 以前年度销售增长率：30%
      currentImpairmentRate: 5, // 当前信用减值率：5%
      threshold: 0.1           // 减值/增长比阈值：10%
    },
    alertLevel: 'alert',
    description: '以前年度销售大幅增长但本年发生高额信用减值'
  },

  // 3. 销售大幅增长，利润率下降或持续较低
  salesGrowthMarginDecline: {
    code: 'F003',
    name: '销售大幅增长但利润率下降',
    conditions: {
      salesGrowthRate: 20,      // 销售增长率：20%
      marginThreshold: 5,       // 利润率阈值：5%
      marginDecline: 2         // 利润率下降：2个百分点
    },
    alertLevel: 'warning',
    description: '销售大幅增长但利润率下降或持续在较低水平'
  },

  // 4. 毛利率大幅下降或持续下降
  grossMarginDecline: {
    code: 'F004',
    name: '毛利率大幅下降或持续下降',
    conditions: {
      suddenDrop: 10,           // 大幅下降：10个百分点
      consecutiveDecline: 2,    // 持续下降：连续2年
      lowMargin: 8             // 低毛利率：低于8%
    },
    alertLevel: 'warning',
    description: '毛利率大幅下降或持续下降，或显著高于往年但存货增加'
  },

  // 5. 财务费用、管理费用增长过快
  expenseGrowthTooFast: {
    code: 'F005',
    name: '财务费用、管理费用增长过快',
    conditions: {
      salesGrowthRate: 10,      // 销售增长率：10%
      expenseGrowthRate: 20,    // 费用增长率：20%
      gapThreshold: 10         // 差距阈值：10个百分点
    },
    alertLevel: 'warning',
    description: '与销售收入相比，财务费用、管理费用增长过快'
  },

  // 6. 经营净现金持续为负或大幅下降
  operatingCashFlowNegative: {
    code: 'F006',
    name: '经营净现金持续为负或大幅下降',
    conditions: {
      consecutiveQuarters: 3,    // 连续3个季度
      declineRate: 30,          // 下降率：30%
      currentStatus: 'negative' // 当前状态：为负
    },
    alertLevel: 'alert',
    description: '经营净现金持续为负或持续大幅下降，接近枯竭'
  },

  // 7. 现金流量结构异常变化
  cashFlowStructureAbnormal: {
    code: 'F007',
    name: '现金流量结构异常变化',
    conditions: {
      operatingRatioChange: 20, // 经营活动占比变化：20%
      investingRatioChange: 20, // 投资活动占比变化：20%
      financingRatioChange: 20  // 筹资活动占比变化：20%
    },
    alertLevel: 'warning',
    description: '现金流量结构发生异常变化'
  },

  // 8. 盈利与现金流持续不相符
  profitCashFlowMismatch: {
    code: 'F008',
    name: '盈利与现金流持续不相符',
    conditions: {
      consecutivePeriods: 2,    // 连续2期
      profitPositive: true,     // 利润为正
      cashFlowNegative: true,   // 现金流为负
      deviationThreshold: 0.2   // 偏离阈值：20%
    },
    alertLevel: 'warning',
    description: '企业盈利与现金流持续不相符'
  },

  // 9. 其他应收款占比异常
  otherReceivablesAbnormal: {
    code: 'F009',
    name: '其他应收款占比异常',
    conditions: {
      threshold: 20,           // 占总资产比例：20%
      growthRate: 50,          // 增长率：50%
      consolidatedDiff: 10     // 合并报表差异：10%
    },
    alertLevel: 'alert',
    description: '其他应收款占比异常，可能存在资金占用'
  },

  // 10. 大额对外投资
  largeExternalInvestment: {
    code: 'F010',
    name: '大额对外投资',
    conditions: {
      amountThreshold: 50000000, // 金额阈值：5000万元
      ratioToRevenue: 30,      // 占营收比例：30%
      relatedToBusiness: false // 与主营业务关联度：低
    },
    alertLevel: 'warning',
    description: '出现大额对外投资，需关注与主营业务关联度'
  },

  // 11. 资产负债率过高或短期债务异常增加
  debtRatioTooHigh: {
    code: 'F011',
    name: '资产负债率过高或短期债务异常增加',
    conditions: {
      debtRatioThreshold: 70,   // 资产负债率阈值：70%
      shortTermDebtGrowth: 50, // 短期债务增长率：50%
      longTermDebtGrowth: 30   // 长期债务增长率：30%
    },
    alertLevel: 'alert',
    description: '资产负债率过高或短期债务异常增加，长期债务大量增加'
  },

  // 12. 存货或应收款过大或大幅增加
  inventoryReceivablesTooHigh: {
    code: 'F012',
    name: '存货或应收款过大或大幅增加',
    conditions: {
      inventoryRatio: 30,      // 存货占总资产比例：30%
      receivablesRatio: 25,    // 应收款占总资产比例：25%
      growthRate: 40          // 增长率：40%
    },
    alertLevel: 'warning',
    description: '存货或应收款金额与占比过大或大幅增加'
  },

  // 13. 固定资产、在建工程大幅增长
  fixedAssetsGrowth: {
    code: 'F013',
    name: '固定资产、在建工程大幅增长',
    conditions: {
      growthRate: 50,          // 增长率：50%
      revenueGrowthRate: 10,   // 营收增长率：10%
      mismatch: true          // 不匹配：资产增长远超营收增长
    },
    alertLevel: 'warning',
    description: '固定资产、在建工程大幅增长，或变动异常'
  },

  // 14. 审计意见非标
  auditOpinionNotStandard: {
    code: 'F014',
    name: '审计意见非标',
    conditions: {
      opinionTypes: ['保留意见', '否定意见', '无法发表意见'],
      emphasisMatter: true     // 强调事项段：存在
    },
    alertLevel: 'alert',
    description: '事务所出具了非标审计意见'
  },

  // 15. 报表勾稽关系异常
  reportRelationshipAbnormal: {
    code: 'F015',
    name: '报表勾稽关系异常',
    conditions: {
      balanceSheetMismatch: true,  // 资产负债表不平
      cashFlowMismatch: true,      // 现金流量表不平
      linkageMismatch: true        // 勾稽关系不匹配
    },
    alertLevel: 'critical',
    description: '财务报表中会计科目金额间勾稽关系存在异常'
  },

  // 16. 三年中两年亏损、一年微利等
  threeYearsTwoLosses: {
    code: 'F016',
    name: '连续亏损或微利',
    conditions: {
      pattern1: 'two_losses_one_small_profit',  // 两年亏损一年微利
      pattern2: 'three_consecutive_losses',     // 三年连续亏损
      pattern3: 'increasing_losses_small_profit' // 两金增加、每年微利
    },
    alertLevel: 'critical',
    description: '三年中两年亏损、一年微利；或三年连续亏损；或利润持续下降当年亏损'
  },

  // 17. 关联方资金占用、违规担保
  relatedPartyFundMisappropriation: {
    code: 'F017',
    name: '关联方资金占用、违规担保',
    conditions: {
      misappropriationAmount: 10000000,  // 占用金额：1000万元
      guaranteeViolation: true,            // 违规担保：存在
      disclosureStatus: 'undisclosed'      // 披露状态：未披露
    },
    alertLevel: 'critical',
    description: '关联方资金占用（未归还资金超1000万）或违规担保'
  },

  // 18. 控股股东高比例质押
  controllingShareholderPledge: {
    code: 'F018',
    name: '控股股东高比例质押',
    conditions: {
      pledgeRatioThreshold: 80,  // 质押比例阈值：80%
      controllingShareholder: true // 控股股东：是
    },
    alertLevel: 'warning',
    description: '控股股东所持股票高比例质押（超80%）'
  },

  // 19. 主营业务陷入停顿
  mainBusinessStagnation: {
    code: 'F019',
    name: '主营业务陷入停顿',
    conditions: {
      revenueDecline: 80,        // 营收下降：80%
      productionSuspension: true, // 停产：是
      assetFreeze: true         // 资产冻结：是
    },
    alertLevel: 'critical',
    description: '主营业务陷入停顿、主要资产或账户被冻结'
  },

  // 20. 上市公司频繁收到监管函
  listedCompanyRegulatoryLetters: {
    code: 'F020',
    name: '上市公司频繁收到监管函',
    conditions: {
      letterTypes: ['问询函', '监管关注函', '行政处罚'],
      frequency: 3,              // 频率：3次以上
      period: 12                // 期间：12个月
    },
    alertLevel: 'warning',
    description: '上市公司频繁收到交易所或证监局的问询函、监管关注函或行政处罚'
  },

  // 21. 扣非后利润连续几年为负
  nonRecurringProfitNegative: {
    code: 'F021',
    name: '扣非后利润连续为负',
    conditions: {
      consecutiveYears: 2,      // 连续年数：2年
      nonRecurringLoss: true,   // 扣非后亏损：是
      oneTimeIncome: true       // 依赖一次性收入：是
    },
    alertLevel: 'alert',
    description: '扣除非经常性损益后的利润连续几年为负，或依赖一次性收入'
  },

  // 22. 应收账款激增
  receivablesSurge: {
    code: 'F022',
    name: '应收账款激增',
    conditions: {
      receivablesGrowthRate: 50, // 应收账款增长率：50%
      revenueGrowthRate: 15,     // 营业收入增长率：15%
      gapThreshold: 35          // 差距阈值：35个百分点
    },
    alertLevel: 'warning',
    description: '应收账款激增，增幅远超营业收入增幅'
  },

  // 23. 利息费用与有息负债不匹配
  interestExpenseMismatch: {
    code: 'F023',
    name: '利息费用与有息负债不匹配',
    conditions: {
      impliedRate: 8,           // 隐含利率：8%
      marketRateRange: [4, 6],  // 市场利率范围：4%-6%
      deviation: 2              // 偏离：±2%
    },
    alertLevel: 'warning',
    description: '利息费用与有息负债总额不匹配，可能存在隐性债务'
  },

  // 24. 大额商誉
  largeGoodwill: {
    code: 'F024',
    name: '大额商誉',
    conditions: {
      goodwillToEquityRatio: 50,  // 商誉占净资产比例：50%
      impairmentRisk: true        // 减值风险：高
    },
    alertLevel: 'warning',
    description: '大额商誉（商誉高于净资产50%），可能成为亏损因素'
  },

  // 25. 在建工程、固定资产持续扩大但营收未改善
  constructionAssetsExpansion: {
    code: 'F025',
    name: '在建工程、固定资产持续扩大但营收未改善',
    conditions: {
      consecutiveYears: 2,      // 连续年数：2年
      assetGrowthRate: 30,     // 资产增长率：30%
      revenueGrowthRate: 5,    // 营收增长率：5%
      longTermUnconverted: true // 长期不转固（2-3年）
    },
    alertLevel: 'warning',
    description: '在建工程、固定资产持续扩大但营收未改善，或长期不转固'
  },

  // 26. 借款规模与财务费用不匹配
  borrowingExpenseMismatch: {
    code: 'F026',
    name: '借款规模与财务费用不匹配',
    conditions: {
      borrowingGrowthRate: 30, // 借款增长率：30%
      expenseGrowthRate: 5,   // 财务费用增长率：5%
      capitalizationSuspicion: true // 可能利息不当资本化
    },
    alertLevel: 'warning',
    description: '借款规模与财务费用不匹配，可能存在利息不当资本化'
  },

  // 27. 董事会专业委员会会议次数突然增加
  boardMeetingsIncrease: {
    code: 'F027',
    name: '董事会专业委员会会议次数突然增加',
    conditions: {
      increaseRate: 100,        // 增长率：100%
      period: 'half_year',     // 期间：半年
      previousPeriod: 2        // 以前期间：2次
    },
    alertLevel: 'info',
    description: '董事会专业委员会会议次数突然增加'
  },

  // 28. 短债长投
  shortTermDebtLongTermInvestment: {
    code: 'F028',
    name: '短债长投',
    conditions: {
      shortTermDebtToTotalDebt: 40, // 短期债务占总债务比例：40%
      longTermAssetsGrowth: 50,       // 长期资产增长率：50%
      mismatch: true                   // 不匹配：是
    },
    alertLevel: 'warning',
    description: '短债长投（短期借款/总负债比例高，长期资产同步激增）'
  },

  // 29. 营收降20%触发预警（二级单位）
  secondaryUnitRevenueDecline: {
    code: 'F029',
    name: '二级单位营收下降预警',
    conditions: {
      declineRate: 20,         // 下降率：20%
      entityType: 'secondary', // 企业类型：二级单位
      consecutivePeriods: 2   // 连续期数：2期
    },
    alertLevel: 'warning',
    description: '二级单位营收下降20%触发预警'
  }
}

/**
 * 4.2 信用等级下迁预警规则
 */
export const creditRatingDowngradeRules = {
  // 客户信用等级下降
  customerRatingDowngrade: {
    code: 'C001',
    name: '客户信用等级下降',
    conditions: {
      fromLevel: ['A', 'A+', 'AA', 'AA+'],  // 从A级及以上
      alertTrigger: true,                   // 触发预警
      accessConditionCheck: true             // 检查准入条件
    },
    alertLevel: 'warning',
    description: '评级从A级及以上降至其他级'
  },

  // 组合预警：评级降至BB级且触发2项以上财务预警
  combinedAlert: {
    code: 'C002',
    name: '组合预警-评级下降+财务恶化',
    conditions: {
      targetLevel: 'BB',              // 目标等级：BB级
      financialAlertCount: 2,        // 财务预警数量：2项以上
      alertTypes: ['loss', 'sales_drop', 'cash_flow_negative', 'abnormal_report'] // 预警类型
    },
    alertLevel: 'alert',
    description: '评级结果降至BB级，且触发2项以上财务指标预警'
  },

  // 保证人保证能力下降
  guarantorCapacityDecline: {
    code: 'C003',
    name: '保证人保证能力下降',
    conditions: {
      ratingDowngrade: true,       // 评级下降
      financialDeterioration: true, // 财务恶化
      assetDecline: true           // 资产下降
    },
    alertLevel: 'warning',
    description: '保证人保证能力下降'
  }
}

/**
 * 4.3 逾期、资产质量风险预警规则
 */
export const overdueRiskRules = {
  // 本金利息逾期马上提示
  principalInterestOverdue: {
    code: 'O001',
    name: '本金利息逾期',
    conditions: {
      overdueAmount: 0,          // 逾期金额：大于0
      overdueDays: 1,            // 逾期天数：1天
      alertImmediate: true       // 立即预警
    },
    alertLevel: 'critical',
    autoCloseOnRepayment: true,   // 还款后自动关闭
    description: '本金利息逾期的马上提示'
  },

  // 本息逾期超过60天转不良
  overdue60DaysToNPL: {
    code: 'O002',
    name: '本息逾期超过60天转不良',
    conditions: {
      overdueDays: 60,           // 逾期天数：60天
      action: 'reclassify_npl',  // 操作：重组分类为不良
      notifyRisk: true           // 通知风险部门
    },
    alertLevel: 'critical',
    description: '本息逾期超过60天提示转不良'
  },

  // 贷款本息到期日前还款账户无足额资金
  insufficientFundsBeforeDue: {
    code: 'O003',
    name: '还款账户余额不足预警',
    conditions: {
      advanceDays: 3,            // 提前天数：3天
      accountBalance: 0,         // 账户余额：0
      dueAmount: 100000,        // 到期金额：10万元
      alertToManager: true       // 通知客户经理
    },
    alertLevel: 'warning',
    description: '贷款本息到期日前还款账户无足额资金进行提示'
  },

  // 借新还旧
  newLoanRepayOld: {
    code: 'O004',
    name: '借新还旧',
    conditions: {
      pattern: 'new_repay_old',  // 模式：借新还旧
      frequency: 2,             // 频率：2次以上
      monitor: true             // 监控：是
    },
    alertLevel: 'warning',
    description: '在财务公司借新还旧'
  },

  // 展期
  loanExtension: {
    code: 'O005',
    name: '贷款展期',
    conditions: {
      extensionExists: true,    // 存在展期
      checkCompliance: true,    // 检查合规性
      originalTermCheck: true  // 检查原合同期限
    },
    alertLevel: 'warning',
    complianceCheck: 'extension_period_compliance', // 展期期限合规性检查
    description: '在财务公司展期（检查展期期限是否合规）'
  },

  // 抵质押物变现能力差或估值大幅下降
  collateralImpairment: {
    code: 'O006',
    name: '抵质押物减值',
    conditions: {
      valueDecline: 30,         // 估值下降：30%
      liquidityIssue: true,     // 流动性问题：是
      insuranceExpired: true    // 保险过期：是
    },
    alertLevel: 'alert',
    description: '抵质押物变现能力差或估值大幅下降'
  },

  // 票据解付失败
  billPaymentFailure: {
    code: 'O007',
    name: '票据解付失败',
    fields: {
      customerName: 'customer_name',
      dueDate: 'due_date',
      amount: 'amount',
      failureReason: 'failure_reason'
    },
    alertLevel: 'warning',
    description: '票据解付失败提示和统计'
  },

  // 票据违约
  billDefault: {
    code: 'O008',
    name: '票据违约',
    fields: {
      customerName: 'customer_name',
      billType: 'bill_type',
      dueDate: 'due_date',
      amount: 'amount',
      defaultReason: 'default_reason'
    },
    alertLevel: 'critical',
    description: '票据违约情况提示和统计'
  }
}

// ==================== 五、风险预警级别定义 ====================

/**
 * 预警级别定义和处理流程
 */
export const alertLevelConfig = {
  info: {
    level: 1,
    name: '信息提示',
    color: '#909399',
    icon: 'InfoFilled',
    action: 'log_only',
    notification: false,
    escalation: false
  },

  warning: {
    level: 2,
    name: '预警',
    color: '#e6a23c',
    icon: 'Warning',
    action: 'monitor_and_notify',
    notification: true,
    escalation: false,
    responseTime: 72  // 72小时内响应
  },

  alert: {
    level: 3,
    name: '报警',
    color: '#f56c6c',
    icon: 'CircleClose',
    action: 'immediate_response',
    notification: true,
    escalation: true,
    responseTime: 24  // 24小时内响应
  },

  critical: {
    level: 4,
    name: '严重',
    color: '#cc0000',
    icon: 'CircleClose',
    action: 'emergency_response',
    notification: true,
    escalation: true,
    responseTime: 4,   // 4小时内响应
    autoEscalate: true  // 自动升级
  }
}

// ==================== 六、预警规则辅助函数 ====================

/**
 * 根据指标值获取预警级别
 * @param {string} ruleCode - 规则代码（如 'R001', 'L001' 等）
 * @param {number} currentValue - 当前指标值（数值，不含百分号）
 * @returns {string} - 预警级别: 'critical', 'alert', 'warning', 'normal', 'info'
 */
export function getAlertLevel(ruleCode, currentValue) {
  const rules = getAllRules()
  const rule = rules[ruleCode]

  if (!rule || !rule.thresholds) {
    return 'info'
  }

  const { thresholds } = rule

  // 如果没有配置阈值，返回 info
  if (!thresholds || Object.keys(thresholds).length === 0) {
    return 'info'
  }

  // 根据指标类型判断方向：越小越危险 OR 越大越危险
  // 监管指标（R开头）：率和比例通常是越小越危险，但有些是越大越危险
  // 流动性指标（L开头）：需要根据具体指标判断

  const isLowerWorse = thresholds.critical < thresholds.normal

  if (isLowerWorse) {
    // 数值越小越危险（如资本充足率、流动性比例、拨备覆盖率等）
    if (thresholds.critical !== undefined && currentValue <= thresholds.critical) return 'critical'
    if (thresholds.alert !== undefined && currentValue <= thresholds.alert) return 'alert'
    if (thresholds.warning !== undefined && currentValue <= thresholds.warning) return 'warning'
    if (thresholds.normal !== undefined && currentValue >= thresholds.normal) return 'normal'
  } else {
    // 数值越大越危险（如不良贷款率、集团外负债比例等）
    if (thresholds.critical !== undefined && currentValue >= thresholds.critical) return 'critical'
    if (thresholds.alert !== undefined && currentValue >= thresholds.alert) return 'alert'
    if (thresholds.warning !== undefined && currentValue >= thresholds.warning) return 'warning'
    if (thresholds.normal !== undefined && currentValue <= thresholds.normal) return 'normal'
  }

  // 默认返回 normal
  return 'normal'
}

/**
 * 获取所有规则
 */
export function getAllRules() {
  return {
    ...regulatoryIndicatorRules,
    ...regulatoryRatingRules,
    ...liquidityRiskRules,
    ...operationalRiskRules,
    ...financialAlertRules,
    ...creditRatingDowngradeRules,
    ...overdueRiskRules
  }
}

/**
 * 根据规则代码获取规则
 */
export function getRuleByCode(ruleCode) {
  const allRules = getAllRules()
  return allRules[ruleCode]
}

/**
 * 验证规则配置是否完整
 */
export function validateRuleConfig(ruleCode) {
  const rule = getRuleByCode(ruleCode)

  if (!rule) {
    return { valid: false, error: '规则不存在' }
  }

  const errors = []

  if (!rule.code) {
    errors.push('缺少规则代码')
  }

  if (!rule.name) {
    errors.push('缺少规则名称')
  }

  if (!rule.thresholds && !rule.conditions && !rule.rules) {
    errors.push('缺少阈值或条件配置')
  }

  if (!rule.description) {
    errors.push('缺少规则描述')
  }

  return {
    valid: errors.length === 0,
    errors
  }
}

/**
 * 导出规则到Excel（用于业务部门确认）
 */
export function exportRulesToExcel() {
  const allRules = getAllRules()
  const ruleList = Object.keys(allRules).map(key => {
    const rule = allRules[key]
    return {
      '规则代码': rule.code,
      '规则名称': rule.name,
      '预警阈值': rule.thresholds ? JSON.stringify(rule.thresholds) : '-',
      '监测频率': rule.frequency || '-',
      '数据来源': rule.dataSource || '-',
      '计算公式': rule.formula || '-',
      '描述': rule.description
    }
  })

  return ruleList
}
