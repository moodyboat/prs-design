export const mockUsers = [
  {
    id: 1,
    username: 'admin',
    password: '123456',
    name: '系统管理员',
    role: 'admin',
    avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
  },
  {
    id: 2,
    username: 'analyst',
    password: '123456',
    name: '数据分析员',
    role: 'analyst',
    avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
  }
]

// 数据源分类
export const mockDataSourceCategories = [
  {
    id: 'business',
    name: '业务系统',
    icon: 'Briefcase',
    description: '各类业务系统数据源',
    children: [
      { id: 'business-core', name: '核心业务系统', description: '核心业务交易数据' },
      { id: 'business-finance', name: '财务系统', description: '财务核算相关数据' },
      { id: 'business-hr', name: '人力资源系统', description: '组织人事相关数据' },
      { id: 'business-supply', name: '供应链系统', description: '采购供应链相关数据' },
      { id: 'business-crm', name: 'CRM系统', description: '客户关系管理数据' }
    ]
  },
  {
    id: 'warehouse',
    name: '数据仓库',
    icon: 'Database',
    description: '数仓分层结构数据源',
    children: [
      { id: 'warehouse-ods', name: 'ODS层', description: '操作数据层' },
      { id: 'warehouse-dwd', name: 'DWD层', description: '明细数据层' },
      { id: 'warehouse-dws', name: 'DWS层', description: '汇总数据层' },
      { id: 'warehouse-ads', name: 'ADS层', description: '应用数据层' }
    ]
  },
  {
    id: 'external',
    name: '外部数据',
    icon: 'Download',
    description: '外部接入数据源',
    children: [
      { id: 'external-jiuqi', name: '久其报表', description: '久其月报数据' },
      { id: 'external-siku', name: '司库系统', description: '司库管理数据' },
      { id: 'external-credit', name: '征信数据', description: '企业征信信息' },
      { id: 'external-industry', name: '工商数据', description: '工商注册信息' }
    ]
  },
  {
    id: 'other',
    name: '其他',
    icon: 'Files',
    description: '其他类型数据源',
    children: [
      { id: 'other-test', name: '测试数据源', description: '测试环境数据' },
      { id: 'other-temp', name: '临时数据源', description: '临时接入数据' }
    ]
  }
]

export const mockDataSources = [
  { id: 1, name: '核心业务系统', type: 'MySQL', status: 'active', tables: 45, lastUpdate: '2024-01-15', categoryId: 'business-core' },
  { id: 2, name: '财务系统', type: 'Oracle', status: 'active', tables: 32, lastUpdate: '2024-01-14', categoryId: 'business-finance' },
  { id: 3, name: '人力资源系统', type: 'PostgreSQL', status: 'inactive', tables: 18, lastUpdate: '2024-01-10', categoryId: 'business-hr' },
  { id: 4, name: '供应链系统', type: 'MySQL', status: 'active', tables: 56, lastUpdate: '2024-01-15', categoryId: 'business-supply' },
  { id: 5, name: 'ODS层贴源数据', type: 'MySQL', status: 'active', tables: 128, lastUpdate: '2024-01-15', categoryId: 'warehouse-ods' },
  { id: 6, name: 'DWD层明细数据', type: 'Hive', status: 'active', tables: 256, lastUpdate: '2024-01-15', categoryId: 'warehouse-dwd' },
  { id: 7, name: 'DWS层汇总数据', type: 'Hive', status: 'active', tables: 85, lastUpdate: '2024-01-14', categoryId: 'warehouse-dws' },
  { id: 8, name: 'ADS层数据集市', type: 'MySQL', status: 'active', tables: 42, lastUpdate: '2024-01-13', categoryId: 'warehouse-ads' },
  { id: 9, name: '久其月报数据', type: 'Oracle', status: 'active', tables: 67, lastUpdate: '2024-01-12', categoryId: 'external-jiuqi' },
  { id: 10, name: '司库系统数据', type: 'MySQL', status: 'active', tables: 38, lastUpdate: '2024-01-11', categoryId: 'external-siku' },
  { id: 11, name: '测试环境数据源', type: 'MySQL', status: 'inactive', tables: 25, lastUpdate: '2024-01-08', categoryId: 'other-test' }
]

export const mockIndicators = [
  { id: 1, name: '营业收入', code: 'INC_REV', category: '财务指标', unit: '万元', source: '财务系统' },
  { id: 2, name: '净利润', code: 'NET_PROFIT', category: '财务指标', unit: '万元', source: '财务系统' },
  { id: 3, name: '资产负债率', code: 'DEBT_RATIO', category: '风险指标', unit: '%', source: '财务系统' },
  { id: 4, name: '员工总数', code: 'EMP_COUNT', category: '运营指标', unit: '人', source: '人力资源系统' },
  { id: 5, name: '客户数量', code: 'CUST_COUNT', category: '运营指标', unit: '个', source: '核心业务系统' }
]

export const mockRules = [
  { id: 1, name: '资产负债率预警', type: '阈值规则', status: '启用', priority: '高', triggerCount: 156 },
  { id: 2, name: '营收异常波动检测', type: '趋势规则', status: '启用', priority: '中', triggerCount: 89 },
  { id: 3, name: '关联交易监控', type: '关系规则', status: '启用', priority: '高', triggerCount: 234 },
  { id: 4, name: '现金流异常预警', type: '阈值规则', status: '停用', priority: '中', triggerCount: 45 },
  { id: 5, name: '大额支付监测', type: '阈值规则', status: '启用', priority: '高', triggerCount: 312 }
]

export const mockAlerts = [
  { id: 1, title: '某集团资产负债率超标', level: '严重', source: '资产负债率预警', time: '2024-01-15 09:23:45', status: '待处置' },
  { id: 2, title: 'A子公司营收异常下降', level: '警告', source: '营收异常波动检测', time: '2024-01-15 08:45:12', status: '处置中' },
  { id: 3, title: 'B公司大额支付异常', level: '严重', source: '大额支付监测', time: '2024-01-15 10:12:33', status: '待处置' },
  { id: 4, title: '关联交易疑似违规', level: '提示', source: '关联交易监控', time: '2024-01-14 16:30:21', status: '已完成' },
  { id: 5, title: 'C公司现金流紧张', level: '警告', source: '现金流异常预警', time: '2024-01-14 14:20:15', status: '处置中' }
]

export const mockOrganizations = [
  { id: 1, name: '集团总部', level: 1, parent: null, type: '集团', assets: 5000000 },
  { id: 2, name: 'A子公司', level: 2, parent: 1, type: '子公司', assets: 1200000 },
  { id: 3, name: 'B子公司', level: 2, parent: 1, type: '子公司', assets: 800000 },
  { id: 4, name: 'C分公司', level: 2, parent: 1, type: '分公司', assets: 500000 },
  { id: 5, name: 'A-1部门', level: 3, parent: 2, type: '部门', assets: 300000 },
  { id: 6, name: 'A-2部门', level: 3, parent: 2, type: '部门', assets: 200000 },
  { id: 7, name: 'B-1部门', level: 3, parent: 3, type: '部门', assets: 250000 }
]

export const mockTasks = [
  { id: 1, title: '审核A子公司财务报表', type: '审核', priority: '高', deadline: '2024-01-16', status: '待处理' },
  { id: 2, title: '完善关联交易规则配置', type: '配置', priority: '中', deadline: '2024-01-17', status: '待处理' },
  { id: 3, title: '生成本月监管报告', type: '报告', priority: '高', deadline: '2024-01-18', status: '进行中' },
  { id: 4, title: '更新数据质量规则', type: '维护', priority: '低', deadline: '2024-01-20', status: '待处理' },
  { id: 5, title: '培训新用户系统操作', type: '培训', priority: '中', deadline: '2024-01-19', status: '进行中' }
]

export const mockReports = [
  { id: 1, name: '月度监管分析报告', period: '2024-01', author: '张三', createTime: '2024-01-15', status: '已发布' },
  { id: 2, name: '风险预警专项报告', period: '2024-01', author: '李四', createTime: '2024-01-14', status: '草稿' },
  { id: 3, name: '关联交易分析报告', period: '2024-01', author: '王五', createTime: '2024-01-13', status: '已发布' },
  { id: 4, name: '年度财务风险报告', period: '2023-12', author: '赵六', createTime: '2024-01-10', status: '已发布' }
]
