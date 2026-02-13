<template>
  <div class="schedule-integration">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>调度中心对接</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加任务
          </el-button>
        </div>
      </template>

      <el-table :data="tasks" stripe>
        <el-table-column prop="name" label="任务名称" width="200" />
        <el-table-column prop="type" label="任务类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cron" label="Cron表达式" width="180" />
        <el-table-column prop="lastRun" label="最后执行" width="180" />
        <el-table-column prop="nextRun" label="下次执行" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'running' ? 'success' : 'info'">
              {{ row.status === 'running' ? '运行中' : '已停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="250">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleExecute(row)">立即执行</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="任务名称">
          <el-input v-model="form.name" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="任务类型">
          <el-select v-model="form.type" placeholder="请选择任务类型">
            <el-option label="数据同步" value="数据同步" />
            <el-option label="规则执行" value="规则执行" />
            <el-option label="报表生成" value="报表生成" />
          </el-select>
        </el-form-item>
        <el-form-item label="Cron表达式">
          <el-input v-model="form.cron" placeholder="请输入Cron表达式,如: 0 0 2 * * ?" />
        </el-form-item>
        <el-form-item label="任务类">
          <el-input v-model="form.jobClass" placeholder="请输入任务类全路径" />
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

const tasks = ref([
  {
    id: 1,
    name: '每日数据同步',
    type: '数据同步',
    cron: '0 0 2 * * ?',
    lastRun: '2024-01-15 02:00:00',
    nextRun: '2024-01-16 02:00:00',
    status: 'running',
    jobClass: 'com.example.DataSyncJob'
  },
  {
    id: 2,
    name: '规则扫描任务',
    type: '规则执行',
    cron: '0 0 */4 * * ?',
    lastRun: '2024-01-15 08:00:00',
    nextRun: '2024-01-15 12:00:00',
    status: 'running',
    jobClass: 'com.example.RuleScanJob'
  }
])

const dialogVisible = ref(false)
const dialogTitle = ref('添加任务')
const form = ref({
  name: '',
  type: '',
  cron: '',
  jobClass: ''
})

const handleAdd = () => {
  dialogTitle.value = '添加任务'
  form.value = { name: '', type: '', cron: '', jobClass: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑任务'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleExecute = (row) => {
  ElMessage.success(`正在执行任务: ${row.name}`)
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除任务"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = tasks.value.findIndex((item) => item.id === row.id)
    tasks.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  tasks.value.push({
    id: Date.now(),
    ...form.value,
    lastRun: '-',
    nextRun: '-',
    status: 'running'
  })
  ElMessage.success('添加成功')
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.schedule-integration {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
