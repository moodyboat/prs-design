<template>
  <div class="audit">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>审计日志</span>
          <div>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="margin-right: 10px"
            />
            <el-select v-model="filterType" placeholder="操作类型" style="width: 150px; margin-right: 10px">
              <el-option label="全部" value="" />
              <el-option label="登录" value="login" />
              <el-option label="数据操作" value="data" />
              <el-option label="系统配置" value="config" />
            </el-select>
            <el-button type="primary" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出日志
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="logs" stripe size="small">
        <el-table-column prop="time" label="操作时间" width="180" />
        <el-table-column prop="user" label="操作用户" width="120" />
        <el-table-column prop="action" label="操作类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getActionType(row.action)" size="small">{{ row.action }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="module" label="操作模块" width="150" />
        <el-table-column prop="description" label="操作描述" min-width="300" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="result" label="结果" width="80">
          <template #default="{ row }">
            <el-tag :type="row.result === '成功' ? 'success' : 'danger'" size="small">
              {{ row.result }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="100">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[20, 50, 100, 200]"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 日志详情对话框 -->
    <el-dialog v-model="detailVisible" title="日志详情" width="700px">
      <div v-if="currentLog">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="操作时间">{{ currentLog.time }}</el-descriptions-item>
          <el-descriptions-item label="操作用户">{{ currentLog.user }}</el-descriptions-item>
          <el-descriptions-item label="操作类型">
            <el-tag :type="getActionType(currentLog.action)">{{ currentLog.action }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作模块">{{ currentLog.module }}</el-descriptions-item>
          <el-descriptions-item label="IP地址">{{ currentLog.ip }}</el-descriptions-item>
          <el-descriptions-item label="操作结果">
            <el-tag :type="currentLog.result === '成功' ? 'success' : 'danger'">
              {{ currentLog.result }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作描述" :span="2">
            {{ currentLog.description }}
          </el-descriptions-item>
          <el-descriptions-item label="请求参数" :span="2">
            <pre class="log-detail">{{ currentLog.params || '无' }}</pre>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'

const dateRange = ref([])
const filterType = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const detailVisible = ref(false)
const currentLog = ref(null)

const logs = ref([
  {
    id: 1,
    time: '2024-01-15 10:30:25',
    user: 'admin',
    action: '登录',
    module: '系统',
    description: '用户登录系统',
    ip: '192.168.1.100',
    result: '成功',
    params: '{"username": "admin"}'
  },
  {
    id: 2,
    time: '2024-01-15 10:28:15',
    user: 'analyst01',
    action: '数据查询',
    module: '数据管理',
    description: '查询财务指标数据',
    ip: '192.168.1.101',
    result: '成功',
    params: '{"indicators": ["营业收入", "净利润"], "period": "2024-01"}'
  },
  {
    id: 3,
    time: '2024-01-15 10:25:30',
    user: 'admin',
    action: '系统配置',
    module: '规则管理',
    description: '更新预警规则配置',
    ip: '192.168.1.100',
    result: '成功',
    params: '{"ruleId": 1, "config": {...}}'
  },
  {
    id: 4,
    time: '2024-01-15 10:20:10',
    user: 'analyst02',
    action: '数据导出',
    module: '自助分析',
    description: '导出关联交易分析报告',
    ip: '192.168.1.102',
    result: '成功',
    params: '{"reportId": 123, "format": "xlsx"}'
  },
  {
    id: 5,
    time: '2024-01-15 10:15:45',
    user: 'analyst01',
    action: '数据修改',
    module: '数据管理',
    description: '修改指标定义',
    ip: '192.168.1.101',
    result: '失败',
    params: '{"indicatorId": 5, "name": "新指标"}'
  },
  {
    id: 6,
    time: '2024-01-15 10:10:20',
    user: 'viewer01',
    action: '查看',
    module: '穿透式监管',
    description: '查看财务风险分析报告',
    ip: '192.168.1.103',
    result: '成功',
    params: '{"reportId": 456}'
  },
  {
    id: 7,
    time: '2024-01-15 10:05:00',
    user: 'admin',
    action: '用户管理',
    module: '系统管理',
    description: '创建新用户',
    ip: '192.168.1.100',
    result: '成功',
    params: '{"username": "analyst03", "role": "分析师"}'
  }
])

const filteredLogs = computed(() => {
  let result = logs.value
  if (filterType.value) {
    result = result.filter((log) => log.action.includes(filterType.value))
  }
  return result
})

const total = computed(() => filteredLogs.value.length)

const getActionType = (action) => {
  const map = { 登录: 'primary', 数据查询: 'info', 数据导出: 'success', 数据修改: 'warning', 系统配置: 'danger' }
  return map[action] || 'info'
}

const handleDetail = (row) => {
  currentLog.value = row
  detailVisible.value = true
}

const handleExport = () => {
  ElMessage.success('正在导出审计日志...')
}
</script>

<style scoped lang="scss">
.audit {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .log-detail {
    background: #f5f7fa;
    padding: 12px;
    border-radius: 4px;
    font-size: 12px;
    max-height: 200px;
    overflow: auto;
  }
}
</style>
