<template>
  <div class="page-container">
    <div class="dimensions-header">
      <h2>维度管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增维度
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="searchText"
        placeholder="搜索维度名称、代码..."
        style="flex: 1; min-width: 200px; max-width: 400px;"
        clearable
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-select v-model="filterType" placeholder="维度类型" style="width: 150px;" clearable>
        <el-option label="全部类型" value="" />
        <el-option label="时间维度" value="time" />
        <el-option label="组织维度" value="org" />
        <el-option label="地区维度" value="region" />
        <el-option label="业务维度" value="business" />
      </el-select>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 维度列表 -->
    <el-card shadow="hover" class="table-card">
      <div class="table-container">
        <el-table :data="filteredData" stripe style="width: 100%">
          <el-table-column prop="code" label="维度代码" width="150" />
          <el-table-column prop="name" label="维度名称" width="200" />
          <el-table-column prop="type" label="维度类型" width="120">
            <template #default="{ row }">
              <el-tag :type="getTypeTagColor(row.type)">{{ getTypeName(row.type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="level" label="层级数" width="100" />
          <el-table-column prop="description" label="描述" min-width="200" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'enabled' ? 'success' : 'danger'">
                {{ row.status === 'enabled' ? '已启用' : '已停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="维度代码" prop="code">
          <el-input v-model="form.code" placeholder="请输入维度代码" />
        </el-form-item>
        <el-form-item label="维度名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入维度名称" />
        </el-form-item>
        <el-form-item label="维度类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择维度类型">
            <el-option label="时间维度" value="time" />
            <el-option label="组织维度" value="org" />
            <el-option label="地区维度" value="region" />
            <el-option label="业务维度" value="business" />
          </el-select>
        </el-form-item>
        <el-form-item label="层级数" prop="level">
          <el-input-number v-model="form.level" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="enabled">启用</el-radio>
            <el-radio label="disabled">停用</el-radio>
          </el-radio-group>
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
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 搜索和筛选
const searchText = ref('')
const filterType = ref('')

// 表格数据
const tableData = ref([
  {
    id: 1,
    code: 'DIM001',
    name: '年维度',
    type: 'time',
    level: 1,
    description: '按年份进行数据聚合分析',
    status: 'enabled'
  },
  {
    id: 2,
    code: 'DIM002',
    name: '地区维度',
    type: 'region',
    level: 2,
    description: '按省市区进行数据分析',
    status: 'enabled'
  },
  {
    id: 3,
    code: 'DIM003',
    name: '组织维度',
    type: 'org',
    level: 3,
    description: '集团-二级-成员企业三级',
    status: 'enabled'
  },
  {
    id: 4,
    code: 'DIM004',
    name: '业务类型',
    type: 'business',
    level: 1,
    description: '主营业务类型分类',
    status: 'disabled'
  }
])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()

// 表单数据
const form = reactive({
  id: null,
  code: '',
  name: '',
  type: 'time',
  level: 1,
  description: '',
  status: 'enabled'
})

// 表单验证规则
const rules = {
  code: [
    { required: true, message: '请输入维度代码', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入维度名称', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择维度类型', trigger: 'change' }
  ],
  level: [
    { required: true, message: '请输入层级数', trigger: 'blur' }
  ]
}

// 过滤数据
const filteredData = computed(() => {
  return tableData.value.filter(item => {
    const matchSearch = !searchText.value ||
      item.name.includes(searchText.value) ||
      item.code.includes(searchText.value)
    const matchFilter = !filterType.value || item.type === filterType.value
    return matchSearch && matchFilter
  })
})

// 方法
const getTypeTagColor = (type) => {
  const colors = {
    time: '',
    org: 'success',
    region: 'warning',
    business: 'danger'
  }
  return colors[type] || ''
}

const getTypeName = (type) => {
  const names = {
    time: '时间维度',
    org: '组织维度',
    region: '地区维度',
    business: '业务维度'
  }
  return names[type] || type
}

const handleSearch = () => {
  ElMessage.success('查询成功')
}

const handleReset = () => {
  searchText.value = ''
  filterType.value = ''
  ElMessage.info('已重置筛选条件')
}

const handleAdd = () => {
  dialogTitle.value = '新增维度'
  isEdit.value = false
  Object.assign(form, {
    id: null,
    code: '',
    name: '',
    type: 'time',
    level: 1,
    description: '',
    status: 'enabled'
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑维度'
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除维度"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = tableData.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      tableData.value.splice(index, 1)
      ElMessage.success('删除成功')
    }
  })
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    // 这里添加API调用
    if (isEdit.value) {
      const index = tableData.value.findIndex(item => item.id === form.id)
      if (index > -1) {
        tableData.value[index] = { ...form }
      }
      ElMessage.success('更新成功')
    } else {
      form.id = Date.now()
      tableData.value.push({ ...form })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
  } catch (error) {
    console.error('验证失败:', error)
  }
}
</script>

<style scoped lang="scss">
.dimensions-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  h2 {
    font-size: 20px;
    font-weight: 600;
    color: #262626;
    margin: 0;
  }
}

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.table-card {
  margin-bottom: 20px;

  .el-card__body {
    padding: 0;
  }
}
</style>
