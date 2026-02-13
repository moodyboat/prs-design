/**
 * 统一指标服务
 * 所有指标相关操作都通过这个服务
 */
import { ref } from 'vue'

// 模拟指标数据（实际应该从API获取）
const mockIndicators = ref([
  {
    id: 1,
    code: 'CAR_001',
    name: '资本充足率',
    type: 'basic',
    category: '监管',
    formula: '资本净额 / 加权风险资产',
    sourceTable: 'dtl_capital',
    unit: '%'
  },
  {
    id: 2,
    code: 'LR_001',
    name: '流动性比例',
    type: 'basic',
    category: '监管',
    formula: '流动性资产 / 流动性负债',
    sourceTable: 'dtl_liquidity',
    unit: '%'
  },
  {
    id: 3,
    code: 'NAR_001',
    name: '不良资产率',
    type: 'basic',
    category: '风险',
    formula: '不良资产 / 资产总额',
    sourceTable: 'dtl_assets',
    unit: '%'
  },
  {
    id: 4,
    code: 'NPL_001',
    name: '不良贷款率',
    type: 'basic',
    category: '风险',
    formula: '不良贷款 / 各项贷款余额',
    sourceTable: 'dtl_loans',
    unit: '%'
  },
  {
    id: 5,
    code: 'PCR_001',
    name: '拨备覆盖率',
    type: 'basic',
    category: '风险',
    formula: '贷款损失准备 / 不良贷款',
    sourceTable: 'dtl_provision',
    unit: '%'
  },
  {
    id: 6,
    code: 'LCR_001',
    name: '流动性覆盖率',
    type: 'basic',
    category: '监管',
    formula: '优质流动性资产 / 未来30天现金净流出',
    sourceTable: 'dtl_liquidity_high',
    unit: '%'
  },
  {
    id: 7,
    code: 'CET1AR_001',
    name: '核心一级资本充足率',
    type: 'basic',
    category: '监管',
    formula: '核心一级资本 / 加权风险资产',
    sourceTable: 'dtl_capital_tier1',
    unit: '%'
  },
  {
    id: 8,
    code: 'REV_001',
    name: '营业收入',
    type: 'basic',
    category: '财务',
    formula: 'sum(营业收入)',
    sourceTable: 'dtl_revenue',
    unit: '万元'
  },
  {
    id: 9,
    code: 'PROF_001',
    name: '净利润',
    type: 'basic',
    category: '财务',
    formula: '营业收入 - 成本费用',
    sourceTable: 'dtl_profit',
    unit: '万元'
  },
  {
    id: 10,
    code: 'ROE_001',
    name: '净资产收益率',
    type: 'derived',
    category: '财务',
    formula: '净利润 / 平均净资产 * 100%',
    sourceTable: 'calculated',
    unit: '%',
    components: ['PROF_001', 'AVG_EQ_001']
  },
  {
    id: 11,
    code: 'DEBT_ASSET_001',
    name: '资产负债率',
    type: 'basic',
    category: '财务',
    formula: '总负债 / 总资产 * 100%',
    sourceTable: 'dtl_balance_sheet',
    unit: '%'
  },
  {
    id: 12,
    code: 'GROWTH_REV_001',
    name: '收入增长率',
    type: 'derived',
    category: '财务',
    formula: '(本期收入 - 上期收入) / 上期收入 * 100%',
    sourceTable: 'calculated',
    unit: '%'
  }
])

class MetricService {
  /**
   * 获取所有指标列表
   */
  static async getList(params = {}) {
    // 模拟API调用
    return new Promise((resolve) => {
      setTimeout(() => {
        let result = [...mockIndicators.value]

        // 按分类筛选
        if (params.category) {
          result = result.filter(m => m.category === params.category)
        }

        // 按类型筛选
        if (params.type) {
          result = result.filter(m => m.type === params.type)
        }

        // 搜索
        if (params.keyword) {
          const keyword = params.keyword.toLowerCase()
          result = result.filter(m =>
            m.name.toLowerCase().includes(keyword) ||
            m.code.toLowerCase().includes(keyword)
          )
        }

        resolve({
          code: 200,
          data: result,
          message: 'success'
        })
      }, 300)
    })
  }

  /**
   * 获取单个指标详情
   */
  static async getById(id) {
    return new Promise((resolve, reject) => {
      setTimeout(() => {
        const metric = mockIndicators.value.find(m => m.id === id)
        if (metric) {
          resolve({
            code: 200,
            data: metric,
            message: 'success'
          })
        } else {
          reject({
            code: 404,
            message: '指标不存在'
          })
        }
      }, 200)
    })
  }

  /**
   * 获取指标实时值
   */
  static async getValue(id, params = {}) {
    // 模拟API调用 - 实际应该从数据仓库或API获取
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({
          code: 200,
          data: {
            metricId: id,
            value: '14.5%', // 示例值
            timestamp: new Date().toISOString(),
            yoy: '+0.3%',
            qoq: '+0.1%'
          },
          message: 'success'
        })
      }, 200)
    })
  }

  /**
   * 获取指标历史数据
   */
  static async getHistory(id, params = {}) {
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({
          code: 200,
          data: {
            metricId: id,
            period: params.period || 'month',
            data: [
              { date: '2024-07', value: '13.8%' },
              { date: '2024-08', value: '14.1%' },
              { date: '2024-09', value: '14.5%' }
            ]
          },
          message: 'success'
        })
      }, 200)
    })
  }

  /**
   * 获取指标的分子分母明细（用于穿透）
   */
  static async getDrillDown(id, drillType) {
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({
          code: 200,
          data: {
            metricId: id,
            drillType,
            details: [
              { name: '项目A', value: 1000 },
              { name: '项目B', value: 2000 },
              { name: '项目C', value: 3000 }
            ]
          },
          message: 'success'
        })
      }, 300)
    })
  }

  /**
   * 创建指标
   */
  static async create(data) {
    return new Promise((resolve) => {
      setTimeout(() => {
        const newId = Math.max(...mockIndicators.value.map(m => m.id)) + 1
        const newMetric = {
          id: newId,
          ...data
        }
        mockIndicators.value.push(newMetric)
        resolve({
          code: 200,
          data: newMetric,
          message: '创建成功'
        })
      }, 300)
    })
  }

  /**
   * 更新指标
   */
  static async update(id, data) {
    return new Promise((resolve, reject) => {
      setTimeout(() => {
        const index = mockIndicators.value.findIndex(m => m.id === id)
        if (index !== -1) {
          mockIndicators.value[index] = { ...mockIndicators.value[index], ...data }
          resolve({
            code: 200,
            data: mockIndicators.value[index],
            message: '更新成功'
          })
        } else {
          reject({
            code: 404,
            message: '指标不存在'
          })
        }
      }, 300)
    })
  }

  /**
   * 删除指标
   */
  static async delete(id) {
    return new Promise((resolve, reject) => {
      setTimeout(() => {
        const index = mockIndicators.value.findIndex(m => m.id === id)
        if (index !== -1) {
          mockIndicators.value.splice(index, 1)
          resolve({
            code: 200,
            message: '删除成功'
          })
        } else {
          reject({
            code: 404,
            message: '指标不存在'
          })
        }
      }, 200)
    })
  }
}

export default MetricService
