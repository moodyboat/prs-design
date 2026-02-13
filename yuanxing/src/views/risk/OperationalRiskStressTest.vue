<template>
  <div class="operational-risk-stress-test">
    <!-- 顶部操作栏 -->
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>操作风险压力测试</h2>
          <p class="subtitle">大额交易、可疑交易等操作风险监测与预警</p>
        </div>
        <div class="action-section">
          <el-button @click="loadTestData">
            <el-icon><Refresh /></el-icon>
            加载测试数据
          </el-button>
          <el-button type="primary" @click="runScan">
            <el-icon><Search /></el-icon>
            开始扫描
          </el-button>
          <el-button type="success" @click="exportAlerts">
            <el-icon><Download /></el-icon>
            导出预警
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 监测模块概览 -->
    <el-row :gutter="20" class="modules-overview">
      <el-col :xs="12" :sm="8" :md="6" v-for="module in monitorModules" :key="module.id">
        <el-card class="module-card" @click="selectModule(module)">
          <div class="module-icon" :class="module.colorClass">
            <el-icon :size="32">
              <component :is="module.icon" />
            </el-icon>
          </div>
          <div class="module-info">
            <div class="module-name">{{ module.name }}</div>
            <div class="module-stats">
              <el-statistic title="监测项目" :value="module.items" suffix="个" />
              <el-statistic title="预警数量" :value="module.alerts" suffix="条">
                <template #default>
                  <span :class="module.alertClass">{{ module.alerts }}</span>
                </template>
              </el-statistic>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 模块详情 -->
    <el-card shadow="hover" class="detail-card">
      <template #header>
        <div class="section-header">
          <span>{{ selectedModuleName }}</span>
          <div class="header-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索内容"
              style="width: 200px"
              clearable
              @input="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="filterLevel" placeholder="全部级别" style="width:120px" @change="handleFilter">
              <el-option label="全部" value="" />
              <el-option label="高危" value="high" />
              <el-option label="中危" value="medium" />
              <el-option label="低危" value="low" />
            </el-select>
            <el-button type="primary" size="small" @click="exportModuleData">
              <el-icon><Download /></el-icon>
              导出
            </el-button>
          </div>
        </div>
      </template>

      <!-- 当前选中模块的内容 -->
      <div v-if="selectedModuleId === 1" class="large-transaction">
        <!-- 大额交易监测 -->
        <el-table :data="largeTransactions" stripe border>
          <el-table-column prop="transactionId" label="交易编号" width="150" />
          <el-table-column prop="type" label="交易类型" width="120" />
          <el-table-column prop="amount" label="金额（万元）" width="140" sortable />
          <el-table-column prop="limit" label="限额" width="100" />
          <el-table-column prop="exceedAmount" label="超额金额" width="100">
            <template #default="{ row }">
              <span :class="row.exceedAmount > 0 ? 'exceed-yes' : 'exceed-no'">
                {{ row.exceedAmount > 0 ? '+' : '' }}{{ row.exceedAmount }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="level" label="风险等级" width="100">
            <template #default="{ row }">
              <el-tag :type="getAlertLevelType(row.level)">{{ row.level }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="time" label="交易时间" width="160" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="viewTransactionDetail(row)">
                查看详情
              </el-button>
              <el-button link type="warning" size="small" @click="addAlert(row)">
                标记
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div v-else-if="selectedModuleId === 2" class="suspicious-transaction">
        <!-- 可疑支付交易监测 -->
        <el-table :data="suspiciousTransactions" stripe border>
          <el-table-column type="selection" width="55" />
          <el-table-column prop="pattern" label="可疑模式" width="200" show-overflow-tooltip />
          <el-table-column prop="transactionId" label="交易编号" width="150" />
          <el-table-column prop="amount" label="金额（万元）" width="120" sortable />
          <el-table-column prop="frequency" label="频率" width="100" />
          <el-table-column prop="riskScore" label="风险评分" width="100">
            <template #default="{ row }">
              <el-rate v-model="row.riskScore" disabled show-score />
            </template>
          </el-table-column>
          <el-table-column prop="riskLevel" label="风险等级" width="100">
            <template #default="{ row }">
              <el-tag :type="getRiskLevelType(row.riskLevel)">{{ row.riskLevel }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="time" label="最近交易时间" width="160" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="viewTransactionDetail(row)">
                详情
              </el-button>
              <el-button link type="danger" size="small" @click="freezeTransaction(row)">
                冻结
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div v-else-if="selectedModuleId === 3" class="account-monitor">
        <!-- 账户监测 -->
        <el-table :data="accountAlerts" stripe border>
          <el-table-column prop="accountNo" label="账户账号" width="180" />
          <el-table-column prop="type" label="账户类型" width="120" />
          <el-table-column prop="alertType" label="预警类型" width="150" />
          <el-table-column prop="description" label="预警描述" show-overflow-tooltip />
          <el-table-column prop="days" label="持续天数" width="100">
            <template #default="{ row }">
              <el-tag :type="getDaysTagType(row.days)">{{ row.days }}天</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="level" label="严重程度" width="100">
            <template #default="{ row }">
              <el-tag :type="getSeverityType(row.level)">{{ row.level }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="date" label="预警时间" width="160" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="handleAlert(row)">
                处理
              </el-button>
              <el-button link type="info" size="small" @click="dismissAlert(row)">
                忽略
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div v-else-if="selectedModuleId === 4" class="correction-transaction">
        <!-- 冲正交易监测 -->
        <el-table :data="correctionTransactions" stripe border>
          <el-table-column prop="originalId" label="原交易编号" width="150" />
          <el-table-column prop="correctionId" label="冲正交易编号" width="150" />
          <el-table-column prop="amount" label="冲正金额（万元）" width="140" sortable />
          <el-table-column prop="reason" label="冲正原因" width="150" />
          <el-table-column prop="timeDiff" label="时间间隔" width="100" />
          <el-table-column prop="riskLevel" label="风险等级" width="100">
            <template #default="{ row }">
              <el-tag :type="getRiskLevelType(row.riskLevel)">{{ row.riskLevel }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="operator" label="操作员" width="120" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="viewCorrectionDetail(row)">
                详情
              </el-button>
              <el-button link type="warning" size="small" @click="reviewCorrection(row)">
                审核
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div v-else class="module-placeholder">
        <el-empty :description="`${selectedModuleName}功能开发中...`"></el-empty>
      </div>
    </el-card>

    <!-- 预警详情对话框 -->
    <el-dialog v-model="alertDialogVisible" title="预警详情" width="800px">
      <el-descriptions :column="2" border v-if="selectedAlert">
        <el-descriptions-item label="预警类型">{{ selectedAlert.type }}</el-descriptions-item>
        <el-descriptions-item label="风险等级">
          <el-tag :type="getAlertLevelType(selectedAlert.level)">{{ selectedAlert.level }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="涉及金额">{{ selectedAlert.amount }}</el-descriptions-item>
        <el-descriptions-item label="交易时间">{{ selectedAlert.time }}</el-descriptions-item>
        <el-descriptions-item label="交易对手">{{ selectedAlert.counterparty }}</el-descriptions-item>
        <el-descriptions-item label="具体描述" :span="2">{{ selectedAlert.description }}</el-descriptions-item>
      </el-descriptions>

      <el-divider>历史记录</el-divider>

      <el-timeline>
        <el-timeline-item
          v-for="record in selectedAlert.history"
          :key="record.id"
          :timestamp="record.time"
          :type="record.type"
        >
          {{ record.description }}
        </el-timeline-item>
      </el-timeline>

      <template #footer>
        <el-button @click="alertDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleAlertProcess">处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search, Download, VideoPlay, Warning } from '@element-plus/icons-vue'

// 监测模块
const monitorModules = ref([
  {
    id: 1,
    name: '大额交易监测',
    icon: 'Money',
    colorClass: 'gradient-blue',
    items: 5,
    alerts: 3,
    alertClass: 'text-danger'
  },
  {
    id: 2,
    name: '可疑支付交易监测',
    icon: 'Warning',
    colorClass: 'gradient-warning',
    items: 8,
    alerts: 15,
    alertClass: 'text-warning'
  },
  {
    id: 3,
    name: '账户监测',
    icon: 'User',
    colorClass: 'gradient-green',
    items: 6,
    alerts: 8,
    alertClass: 'text-primary'
  },
  {
    id: 4,
    name: '冲正交易监测',
    icon: 'RefreshLeft',
    colorClass: 'gradient-orange',
    items: 3,
    alerts: 1,
    alertClass: 'text-info'
  },
  {
    id: 5,
    name: '密码重试监控',
    icon: 'Lock',
    colorClass: 'gradient-red',
    items: 2,
    alerts: 2,
    alertClass: 'text-warning'
  },
  {
    id: 6,
    name: '客户管理监测',
    icon: 'UserFilled',
    colorClass: 'gradient-cyan',
    items: 4,
    alerts: 5,
    alertClass: 'text-primary'
  },
  {
    id: 7,
    name: '评级授信',
    icon: 'Document',
    colorClass: 'gradient-purple',
    items: 3,
    alerts: 2,
    alertClass: 'text-info'
  },
  {
    id: 8,
    name: '系统运维监控',
    icon: 'Monitor',
    colorClass: 'gradient-blue',
    items: 6,
    alerts: 1,
    alertClass: 'text-success'
  }
])

const selectedModuleId = ref(1)
const searchKeyword = ref('')
const filterLevel = ref('')
const alertDialogVisible = ref(false)
const selectedAlert = ref(null)

// 计算属性
const selectedModuleName = computed(() => {
  const module = monitorModules.value.find(m => m.id === selectedModuleId.value)
  return module ? module.name : ''
})

// 模拟数据
const largeTransactions = ref([
  {
    transactionId: 'TXN202401150001',
    type: '贷款发放',
    amount: 5280.50,
    limit: 5000,
    exceedAmount: 280.50,
    level: '高危',
    time: '2024-01-15 14:32:15'
  },
  {
    transactionId: 'TXN202401150002',
    type: '票据承兑',
    amount: 5150.00,
    limit: 5000,
    exceedAmount: 150.00,
    level: '高危',
    time: '2024-01-15 15:20:08'
  }
])

const suspiciousTransactions = ref([
  {
    id: 1,
    pattern: '资金分散转入集中转出',
    transactionId: 'TXN202401150001',
    amount: 4800,
    frequency: '1小时内8次',
    riskScore: 4.5,
    riskLevel: '高危',
    time: '2024-01-15 16:45:30'
  },
  {
    id: 2,
    pattern: '与经营范围不符',
    transactionId: 'TXN202401150002',
    amount: 2500,
    frequency: '3次',
    riskScore: 3.8,
    riskLevel: '中危',
    time: '2024-01-15 17:20:15'
  }
])

const accountAlerts = ref([
  {
    id: 1,
    accountNo: '622900123456789',
    type: '成员单位',
    alertType: '证照即将过期',
    description: '营业执照将于30天后过期',
    days: 30,
    level: '中',
    date: '2024-01-15 09:00:00'
  },
  {
    id: 2,
    accountNo: '622900987654321',
    type: '银行账户',
    alertType: '余额异常波动',
    description: '余额连续3天下降超过50%',
    days: 3,
    level: '高',
    date: '2024-01-15 10:30:00'
  }
])

const correctionTransactions = ref([
  {
    originalId: 'TXN202401150001',
    correctionId: 'TXN202401150001-C',
    amount: 150.00,
    reason: '重复支付',
    timeDiff: '5分钟',
    riskLevel: '低',
    operator: '张三'
  }
])

// 获取样式类型
const getAlertLevelType = (level) => {
  return level === '高危' ? 'danger' : level === '中危' ? 'warning' : level === '低危' ? 'success' : 'info'
}

const getRiskLevelType = (level) => {
  return level === '高危' ? 'danger' : level === '中危' ? 'warning' : level === '低危' ? 'success' : 'info'
}

const getSeverityType = (level) => {
  return level === '严重' ? 'danger' : level === '重要' ? 'warning' : 'info'
}

const getDaysTagType = (days) => {
  if (days > 30) return 'danger'
  if (days > 7) return 'warning'
  return 'success'
}

// 加载测试数据
const loadTestData = () => {
  ElMessage.success('测试数据加载完成')
}

// 开始扫描
const runScan = () => {
  ElMessage.info('正在扫描操作风险...')
}

// 选择模块
const selectModule = (module) => {
  selectedModuleId.value = module.id
}

// 搜索
const handleSearch = () => {
  ElMessage.success('搜索完成')
}

// 过滤
const handleFilter = () => {
  ElMessage.success('过滤完成')
}

// 查看交易详情
const viewTransactionDetail = (row) => {
  // 打开穿透对话框
  ElMessage.info(`查看交易详情：${row.transactionId}`)
}

// 标记预警
const addAlert = (row) => {
  ElMessage.success(`已标记预警`)
}

// 冻结交易
const freezeTransaction = (row) => {
  ElMessageBox.confirm(`确定要冻结交易"${row.transactionId}"吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('交易已冻结')
  })
}

// 处理预警
const handleAlert = (row) => {
  selectedAlert.value = row
  alertDialogVisible.value = true
}

// 忽略预警
const dismissAlert = (row) => {
  ElMessage.success('预警已忽略')
}

// 处理预警
const handleAlertProcess = () => {
  ElMessage.success('预警已处理')
}

// 导出预警
const exportAlerts = () => {
  ElMessage.success('预警数据已导出')
}

// 导出模块数据
const exportModuleData = () => {
  ElMessage.success('模块数据已导出')
}

// 查看冲正详情
const viewCorrectionDetail = (row) => {
  ElMessage.info(`查看冲正详情：${row.correctionId}`)
}

// 审核冲正
const reviewCorrection = (row) => {
  ElMessage.info(`审核冲正交易：${row.correctionId}`)
}
</script>

<style scoped lang="scss">
@use '@/assets/styles/design-system' as *;

.operational-risk-stress-test {
  .header-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .title-section {
        h2 {
          margin: 0 0 8px 0;
          font-size: 20px;
          font-weight: 600;
          color: #303133;
        }

        .subtitle {
          margin: 0;
          font-size: 13px;
          color: #909399;
        }
      }

      .action-section {
        display: flex;
        gap: 12px;
      }
    }
  }

  .modules-overview {
    margin-bottom: 20px;

    .module-card {
      cursor: pointer;
      transition: $transition-base;

      &:hover {
        transform: translateY(-4px);
        box-shadow: $box-shadow-base;
      }

      .module-icon {
        width: 64px;
        height: 64px;
        border-radius: $border-radius-large;
        @include flex-center;
        margin: 0 auto 16px;
        color: $color-white;
      }

      .module-info {
        text-align: center;

        .module-name {
          font-size: $font-size-base;
          font-weight: 600;
          color: $text-color-primary;
          margin-bottom: $space-3;
        }

        .module-stats {
          display: flex;
          justify-content: space-around;
          gap: $space-4;
        }
      }
    }
  }

  .detail-card {
    .exceed-yes {
      color: $color-danger;
      font-weight: 600;
    }

    .exceed-no {
      color: $color-success;
    }
  }

  .module-placeholder {
    min-height: 400px;
  }
}
</style>
