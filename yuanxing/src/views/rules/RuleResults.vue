<template>
  <div class="rule-results">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>规则执行结果管理</span>
          <div class="header-actions">
            <el-input
              v-model="searchKey"
              placeholder="搜索规则名称"
              style="width: 200px; margin-right: 10px"
              clearable
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" @click="handleRefresh">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="filteredResults" stripe>
        <el-table-column prop="ruleName" label="规则名称" width="200" />
        <el-table-column prop="ruleType" label="规则类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.ruleType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="executeTime" label="执行时间" width="180" />
        <el-table-column prop="executeDuration" label="执行耗时" width="120">
          <template #default="{ row }">
            <span>{{ row.executeDuration }}ms</span>
          </template>
        </el-table-column>
        <el-table-column prop="targetCount" label="检测对象数" width="120" />
        <el-table-column prop="alertCount" label="触发预警数" width="120">
          <template #default="{ row }">
            <el-tag :type="row.alertCount > 0 ? 'danger' : 'success'">
              {{ row.alertCount }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="250">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewDetail(row)">
              查看详情
            </el-button>
            <el-button link type="primary" size="small" @click="handleExport(row)">
              导出
            </el-button>
            <el-button
              link
              type="danger"
              size="small"
              :disabled="row.alertCount === 0"
              @click="handleViewAlerts(row)"
            >
              查看预警
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="执行结果详情" width="900px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="规则名称">{{ currentResult.ruleName }}</el-descriptions-item>
        <el-descriptions-item label="规则类型">
          <el-tag>{{ currentResult.ruleType }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="执行时间">{{ currentResult.executeTime }}</el-descriptions-item>
        <el-descriptions-item label="执行耗时">{{ currentResult.executeDuration }}ms</el-descriptions-item>
        <el-descriptions-item label="检测对象数">{{ currentResult.targetCount }}</el-descriptions-item>
        <el-descriptions-item label="触发预警数">
          <el-tag :type="currentResult.alertCount > 0 ? 'danger' : 'success'">
            {{ currentResult.alertCount }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="执行状态" :span="2">
          <el-tag :type="getStatusType(currentResult.status)">
            {{ getStatusText(currentResult.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="执行日志" :span="2">
          <el-input
            v-model="currentResult.log"
            type="textarea"
            :rows="6"
            readonly
            style="font-family: monospace"
          />
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'

const searchKey = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const detailVisible = ref(false)
const currentResult = ref({})

const ruleResults = ref([
  {
    id: 1,
    ruleName: '财务异常检测规则',
    ruleType: '财务规则',
    executeTime: '2024-01-15 10:30:00',
    executeDuration: 1250,
    targetCount: 156,
    alertCount: 3,
    status: 'success',
    log: '[INFO] 开始执行规则: 财务异常检测\n[INFO] 加载数据: 156条记录\n[INFO] 执行检测算法\n[WARN] 发现3个异常\n[INFO] 生成预警信号\n[SUCCESS] 规则执行完成'
  },
  {
    id: 2,
    ruleName: '关联交易监控',
    ruleType: '交易规则',
    executeTime: '2024-01-15 10:25:00',
    executeDuration: 890,
    targetCount: 89,
    alertCount: 1,
    status: 'success',
    log: '[INFO] 开始执行规则: 关联交易监控\n[INFO] 加载数据: 89条记录\n[INFO] 执行关联分析\n[WARN] 发现1个可疑交易\n[INFO] 生成预警信号\n[SUCCESS] 规则执行完成'
  },
  {
    id: 3,
    ruleName: '资金流向分析',
    ruleType: '资金规则',
    executeTime: '2024-01-15 10:20:00',
    executeDuration: 2100,
    targetCount: 234,
    alertCount: 0,
    status: 'success',
    log: '[INFO] 开始执行规则: 资金流向分析\n[INFO] 加载数据: 234条记录\n[INFO] 执行流向分析\n[INFO] 未发现异常\n[SUCCESS] 规则执行完成'
  },
  {
    id: 4,
    ruleName: '债务风险评估',
    ruleType: '风险规则',
    executeTime: '2024-01-15 10:15:00',
    executeDuration: 560,
    targetCount: 45,
    alertCount: 5,
    status: 'success',
    log: '[INFO] 开始执行规则: 债务风险评估\n[INFO] 加载数据: 45条记录\n[INFO] 计算风险指标\n[WARN] 发现5个高风险企业\n[INFO] 生成预警信号\n[SUCCESS] 规则执行完成'
  },
  {
    id: 5,
    ruleName: '虚假贸易检测',
    ruleType: '合规规则',
    executeTime: '2024-01-15 10:10:00',
    executeDuration: 3200,
    targetCount: 178,
    alertCount: 2,
    status: 'failed',
    log: '[ERROR] 规则执行失败: 数据源连接超时'
  }
])

const filteredResults = computed(() => {
  if (!searchKey.value) {
    return ruleResults.value
  }
  return ruleResults.value.filter((item) =>
    item.ruleName.toLowerCase().includes(searchKey.value.toLowerCase())
  )
})

const total = computed(() => filteredResults.value.length)

const getStatusType = (status) => {
  const typeMap = {
    success: 'success',
    failed: 'danger',
    running: 'warning'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    success: '成功',
    failed: '失败',
    running: '执行中'
  }
  return textMap[status] || status
}

const handleRefresh = () => {
  ElMessage.success('刷新成功')
}

const handleViewDetail = (row) => {
  currentResult.value = row
  detailVisible.value = true
}

const handleExport = (row) => {
  ElMessage.success(`正在导出 ${row.ruleName} 的执行结果...`)
}

const handleViewAlerts = (row) => {
  ElMessage.info(`查看 ${row.ruleName} 触发的 ${row.alertCount} 条预警`)
}

const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (page) => {
  currentPage.value = page
}
</script>

<style scoped lang="scss">
.rule-results {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-actions {
      display: flex;
      align-items: center;
    }
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
