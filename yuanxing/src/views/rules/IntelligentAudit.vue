<template>
  <div class="intelligent-audit">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>智能审核规则配置</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加审核规则
          </el-button>
        </div>
      </template>

      <el-table :data="auditRules" stripe>
        <el-table-column prop="name" label="规则名称" width="200" />
        <el-table-column prop="category" label="审核类别" width="120">
          <template #default="{ row }">
            <el-tag :type="getCategoryColor(row.category)">{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="aiModel" label="AI模型" width="150" />
        <el-table-column prop="threshold" label="置信度阈值" width="120">
          <template #default="{ row }">
            <el-progress
              :percentage="row.threshold"
              :color="getThresholdColor(row.threshold)"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        <el-table-column prop="autoApprove" label="自动审批" width="100">
          <template #default="{ row }">
            <el-tag :type="row.autoApprove ? 'success' : 'info'">
              {{ row.autoApprove ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="accuracy" label="准确率" width="100">
          <template #default="{ row }">
            <span>{{ row.accuracy }}%</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'">
              {{ row.status === 'active' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="250">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleTest(row)">
              测试
            </el-button>
            <el-button link type="primary" size="small" @click="handleViewLogs(row)">
              查看日志
            </el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="form" label-width="140px">
        <el-form-item label="规则名称">
          <el-input v-model="form.name" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="审核类别">
          <el-select v-model="form.category" placeholder="请选择审核类别">
            <el-option label="财务数据" value="财务数据" />
            <el-option label="交易审核" value="交易审核" />
            <el-option label="合同审查" value="合同审查" />
            <el-option label="合规检查" value="合规检查" />
          </el-select>
        </el-form-item>
        <el-form-item label="AI模型">
          <el-select v-model="form.aiModel" placeholder="请选择AI模型">
            <el-option label="BERT分类模型" value="BERT分类模型" />
            <el-option label="GPT-4审核" value="GPT-4审核" />
            <el-option label="规则引擎" value="规则引擎" />
            <el-option label="自定义模型" value="自定义模型" />
          </el-select>
        </el-form-item>
        <el-form-item label="置信度阈值">
          <el-slider v-model="form.threshold" :marks="thresholdMarks" :step="5" />
          <span style="color: #909399; font-size: 12px">
            当AI模型的置信度达到此值时，自动通过审核
          </span>
        </el-form-item>
        <el-form-item label="自动审批">
          <el-switch v-model="form.autoApprove" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px">
            开启后，达到阈值的记录将自动审批通过
          </span>
        </el-form-item>
        <el-form-item label="人工复审规则">
          <el-checkbox-group v-model="form.manualReviewConditions">
            <el-checkbox label="low_confidence">低置信度</el-checkbox>
            <el-checkbox label="high_risk">高风险项</el-checkbox>
            <el-checkbox label="large_amount">大额交易</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="规则描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入规则描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const auditRules = ref([
  {
    id: 1,
    name: '财务报表自动审核',
    category: '财务数据',
    aiModel: 'BERT分类模型',
    threshold: 85,
    autoApprove: true,
    accuracy: 92,
    status: 'active',
    description: '自动审核财务报表的完整性和准确性'
  },
  {
    id: 2,
    name: '关联交易审核',
    category: '交易审核',
    aiModel: 'GPT-4审核',
    threshold: 75,
    autoApprove: false,
    accuracy: 88,
    status: 'active',
    description: '智能识别可疑的关联交易'
  },
  {
    id: 3,
    name: '合同合规性审查',
    category: '合同审查',
    aiModel: '规则引擎',
    threshold: 90,
    autoApprove: true,
    accuracy: 95,
    status: 'active',
    description: '检查合同条款的合规性'
  },
  {
    id: 4,
    name: '异常交易识别',
    category: '交易审核',
    aiModel: '自定义模型',
    threshold: 80,
    autoApprove: false,
    accuracy: 85,
    status: 'active',
    description: '识别异常的交易行为'
  }
])

const thresholdMarks = {
  50: '50%',
  75: '75%',
  100: '100%'
}

const dialogVisible = ref(false)
const dialogTitle = ref('添加审核规则')
const form = ref({
  name: '',
  category: '',
  aiModel: '',
  threshold: 75,
  autoApprove: false,
  manualReviewConditions: [],
  description: ''
})

const getCategoryColor = (category) => {
  const colorMap = {
    '财务数据': 'primary',
    '交易审核': 'success',
    '合同审查': 'warning',
    '合规检查': 'danger'
  }
  return colorMap[category] || 'info'
}

const getThresholdColor = (threshold) => {
  if (threshold >= 90) return '#67C23A'
  if (threshold >= 75) return '#409EFF'
  return '#E6A23C'
}

const handleAdd = () => {
  dialogTitle.value = '添加审核规则'
  form.value = {
    name: '',
    category: '',
    aiModel: '',
    threshold: 75,
    autoApprove: false,
    manualReviewConditions: [],
    description: ''
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑审核规则'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleTest = (row) => {
  ElMessage.success(`正在测试规则: ${row.name}`)
}

const handleViewLogs = (row) => {
  ElMessage.info(`查看规则日志: ${row.name}`)
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除审核规则"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = auditRules.value.findIndex((item) => item.id === row.id)
    auditRules.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  if (dialogTitle.value === '添加审核规则') {
    auditRules.value.push({
      id: Date.now(),
      ...form.value,
      accuracy: 0,
      status: 'active'
    })
    ElMessage.success('添加成功')
  } else {
    const index = auditRules.value.findIndex((item) => item.id === form.value.id)
    auditRules.value[index] = { ...auditRules.value[index], ...form.value }
    ElMessage.success('更新成功')
  }
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.intelligent-audit {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
