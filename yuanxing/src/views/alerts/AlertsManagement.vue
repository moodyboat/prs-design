<template>
  <div class="alerts-management">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>信号管理</span>
          <div>
            <el-select v-model="filterLevel" placeholder="预警级别" style="width: 120px; margin-right: 10px">
              <el-option label="全部" value="" />
              <el-option label="严重" value="严重" />
              <el-option label="警告" value="警告" />
              <el-option label="提示" value="提示" />
            </el-select>
            <el-select
              v-model="filterStatus"
              placeholder="处理状态"
              style="width: 120px; margin-right: 10px"
            >
              <el-option label="全部" value="" />
              <el-option label="待处置" value="待处置" />
              <el-option label="处置中" value="处置中" />
              <el-option label="已完成" value="已完成" />
            </el-select>
            <el-button type="primary" @click="handleBatchProcess">批量处理</el-button>
          </div>
        </div>
      </template>

      <el-table
        :data="filteredAlerts"
        stripe
        @selection-change="handleSelectionChange"
        class="alerts-table"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="title" label="预警内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="level" label="级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="source" label="来源" width="150" />
        <el-table-column prop="time" label="触发时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleDetail(row)">详情</el-button>
            <el-button link type="success" size="small" @click="handleProcess(row)">处置</el-button>
            <el-button link type="danger" size="small" @click="handleIgnore(row)">忽略</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 预警详情对话框 -->
    <el-dialog v-model="detailVisible" title="预警详情" width="700px">
      <div v-if="currentAlert">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="预警内容" :span="2">{{ currentAlert.title }}</el-descriptions-item>
          <el-descriptions-item label="预警级别">
            <el-tag :type="getLevelType(currentAlert.level)">{{ currentAlert.level }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="预警来源">{{ currentAlert.source }}</el-descriptions-item>
          <el-descriptions-item label="触发时间">{{ currentAlert.time }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusType(currentAlert.status)">{{ currentAlert.status }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <div class="alert-detail">
          <h4>预警描述</h4>
          <p>{{ currentAlert.description || '暂无描述' }}</p>

          <h4>涉及主体</h4>
          <p>{{ currentAlert.entity || '某集团下属公司' }}</p>

          <h4>建议措施</h4>
          <ul>
            <li>立即核查相关数据</li>
            <li>联系业务部门了解情况</li>
            <li>评估风险影响范围</li>
            <li>制定应对方案</li>
          </ul>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleProcess(currentAlert)">立即处置</el-button>
      </template>
    </el-dialog>

    <!-- 处置对话框 -->
    <el-dialog v-model="processVisible" title="预警处置" width="600px">
      <el-form :model="processForm" label-width="120px">
        <el-form-item label="处置方式">
          <el-select v-model="processForm.type" placeholder="请选择处置方式">
            <el-option label="核实处理" value="verify" />
            <el-option label="忽略" value="ignore" />
            <el-option label="转交" value="transfer" />
          </el-select>
        </el-form-item>
        <el-form-item label="处置说明">
          <el-input
            v-model="processForm.note"
            type="textarea"
            :rows="4"
            placeholder="请输入处置说明"
          />
        </el-form-item>
        <el-form-item label="附件上传">
          <el-upload action="#" list-type="text">
            <el-button link type="primary">
              <el-icon><Upload /></el-icon>
              点击上传
            </el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitProcess">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { mockAlerts } from '@/utils/mockData'

const alerts = ref(mockAlerts)
const filterLevel = ref('')
const filterStatus = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const selectedAlerts = ref([])
const detailVisible = ref(false)
const processVisible = ref(false)
const currentAlert = ref(null)
const processForm = ref({
  type: '',
  note: ''
})

const filteredAlerts = computed(() => {
  let result = alerts.value
  if (filterLevel.value) {
    result = result.filter((item) => item.level === filterLevel.value)
  }
  if (filterStatus.value) {
    result = result.filter((item) => item.status === filterStatus.value)
  }
  return result
})

const total = computed(() => filteredAlerts.value.length)

const getLevelType = (level) => {
  const map = { 严重: 'danger', 警告: 'warning', 提示: 'info' }
  return map[level] || 'info'
}

const getStatusType = (status) => {
  const map = { 待处置: 'danger', 处置中: 'warning', 已完成: 'success' }
  return map[status] || 'info'
}

const handleSelectionChange = (selection) => {
  selectedAlerts.value = selection
}

const handleDetail = (row) => {
  currentAlert.value = row
  detailVisible.value = true
}

const handleProcess = (row) => {
  currentAlert.value = row
  processForm.value = {
    type: '',
    note: ''
  }
  detailVisible.value = false
  processVisible.value = true
}

const handleIgnore = (row) => {
  ElMessage.success(`已忽略预警: ${row.title}`)
}

const handleBatchProcess = () => {
  if (selectedAlerts.value.length === 0) {
    ElMessage.warning('请先选择要处理的预警')
    return
  }
  ElMessage.success(`已批量处理 ${selectedAlerts.value.length} 条预警`)
}

const handleSubmitProcess = () => {
  const index = alerts.value.findIndex((item) => item.id === currentAlert.value.id)
  alerts.value[index].status = '已完成'
  processVisible.value = false
  ElMessage.success('处置成功')
}
</script>

<style scoped lang="scss">
.alerts-management {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .alert-detail {
    h4 {
      margin: 15px 0 10px;
      color: #333;
    }

    p {
      color: #666;
      line-height: 1.8;
      margin-bottom: 10px;
    }

    ul {
      padding-left: 20px;
      color: #666;
      line-height: 1.8;
    }
  }
}
</style>
