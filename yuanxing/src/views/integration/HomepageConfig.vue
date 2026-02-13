<template>
  <div class="homepage-config">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>个性化首页管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            创建布局
          </el-button>
        </div>
      </template>

      <el-table :data="layouts" stripe>
        <el-table-column prop="name" label="布局名称" width="200" />
        <el-table-column prop="type" label="适用对象" width="150">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="widgets" label="组件数" width="100">
          <template #default="{ row }">
            <el-tag type="primary">{{ row.widgets }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creator" label="创建人" width="120" />
        <el-table-column prop="updateTime" label="更新时间" width="180" />
        <el-table-column prop="isDefault" label="默认" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isDefault ? 'success' : 'info'">
              {{ row.isDefault ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="280">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handlePreview(row)">
              预览
            </el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button
              link
              type="success"
              size="small"
              @click="handleSetDefault(row)"
              :disabled="row.isDefault"
            >
              设为默认
            </el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="900px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="布局名称">
          <el-input v-model="form.name" placeholder="请输入布局名称" />
        </el-form-item>
        <el-form-item label="适用对象">
          <el-select v-model="form.type" placeholder="请选择适用对象">
            <el-option label="全部用户" value="全部用户" />
            <el-option label="管理员" value="管理员" />
            <el-option label="财务部" value="财务部" />
            <el-option label="风控部" value="风控部" />
            <el-option label="自定义" value="自定义" />
          </el-select>
        </el-form-item>
        <el-form-item label="可用组件">
          <el-checkbox-group v-model="form.selectedWidgets">
            <el-checkbox label="stat">统计卡片</el-checkbox>
            <el-checkbox label="chart">图表组件</el-checkbox>
            <el-checkbox label="table">数据表格</el-checkbox>
            <el-checkbox label="todo">待办事项</el-checkbox>
            <el-checkbox label="alert">预警列表</el-checkbox>
            <el-checkbox label="news">新闻公告</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="布局说明">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入布局说明" />
        </el-form-item>
      </el-form>

      <el-divider>布局预览</el-divider>

      <div class="layout-preview">
        <el-row :gutter="20">
          <el-col :span="24" v-if="form.selectedWidgets.includes('stat')">
            <el-card class="preview-item">统计卡片区域</el-card>
          </el-col>
          <el-col :span="12" v-if="form.selectedWidgets.includes('chart')">
            <el-card class="preview-item">图表区域</el-card>
          </el-col>
          <el-col :span="12" v-if="form.selectedWidgets.includes('todo')">
            <el-card class="preview-item">待办事项</el-card>
          </el-col>
          <el-col :span="24" v-if="form.selectedWidgets.includes('table')">
            <el-card class="preview-item">数据表格区域</el-card>
          </el-col>
        </el-row>
      </div>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const layouts = ref([
  {
    id: 1,
    name: '标准首页布局',
    type: '全部用户',
    widgets: 6,
    creator: '系统管理员',
    updateTime: '2024-01-15 10:30:00',
    isDefault: true,
    description: '标准布局，包含统计、图表、待办等',
    selectedWidgets: ['stat', 'chart', 'todo', 'alert']
  },
  {
    id: 2,
    name: '财务专用布局',
    type: '财务部',
    widgets: 4,
    creator: '张三',
    updateTime: '2024-01-14 15:20:00',
    isDefault: false,
    description: '财务部门专用，突出财务数据和预警',
    selectedWidgets: ['stat', 'chart', 'table', 'alert']
  },
  {
    id: 3,
    name: '风控分析布局',
    type: '风控部',
    widgets: 5,
    creator: '李四',
    updateTime: '2024-01-13 09:45:00',
    isDefault: false,
    description: '风控部门专用，强调风险监控和分析',
    selectedWidgets: ['stat', 'chart', 'table', 'alert', 'todo']
  }
])

const dialogVisible = ref(false)
const dialogTitle = ref('创建布局')
const form = ref({
  name: '',
  type: '全部用户',
  selectedWidgets: ['stat', 'chart'],
  description: ''
})

const getTypeColor = (type) => {
  const colorMap = {
    '全部用户': 'primary',
    '管理员': 'danger',
    '财务部': 'success',
    '风控部': 'warning',
    '自定义': 'info'
  }
  return colorMap[type] || 'info'
}

const handleAdd = () => {
  dialogTitle.value = '创建布局'
  form.value = {
    name: '',
    type: '全部用户',
    selectedWidgets: ['stat', 'chart'],
    description: ''
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑布局'
  form.value = { ...row }
  dialogVisible.value = true
}

const handlePreview = (row) => {
  ElMessage.info(`预览布局: ${row.name}`)
}

const handleSetDefault = (row) => {
  layouts.value.forEach((item) => (item.isDefault = false))
  row.isDefault = true
  ElMessage.success(`已将 ${row.name} 设为默认布局`)
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除布局"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = layouts.value.findIndex((item) => item.id === row.id)
    layouts.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  if (dialogTitle.value === '创建布局') {
    layouts.value.push({
      id: Date.now(),
      ...form.value,
      widgets: form.value.selectedWidgets.length,
      creator: '当前用户',
      updateTime: new Date().toLocaleString('zh-CN'),
      isDefault: false
    })
    ElMessage.success('创建成功')
  } else {
    const index = layouts.value.findIndex((item) => item.id === form.value.id)
    layouts.value[index] = {
      ...layouts.value[index],
      ...form.value,
      widgets: form.value.selectedWidgets.length,
      updateTime: new Date().toLocaleString('zh-CN')
    }
    ElMessage.success('更新成功')
  }
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.homepage-config {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .layout-preview {
    padding: 20px;
    background: #f5f7fa;
    border-radius: 4px;

    .preview-item {
      margin-bottom: 15px;
      text-align: center;
      min-height: 100px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: #fff;
    }
  }
}
</style>
