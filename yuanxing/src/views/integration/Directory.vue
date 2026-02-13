<template>
  <div class="directory">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>目录管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加目录
          </el-button>
        </div>
      </template>

      <el-table :data="directories" stripe row-key="id" :tree-props="{ children: 'children' }">
        <el-table-column prop="name" label="目录名称" width="300" />
        <el-table-column prop="code" label="目录代码" width="200" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="!row.children" size="small">{{ row.type }}</el-tag>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路径" width="200" />
        <el-table-column prop="icon" label="图标" width="100" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="visible" label="可见" width="80">
          <template #default="{ row }">
            <el-tag :type="row.visible ? 'success' : 'info'" size="small">
              {{ row.visible ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="250">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleAddChild(row)">
              添加子项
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="目录名称">
          <el-input v-model="form.name" placeholder="请输入目录名称" />
        </el-form-item>
        <el-form-item label="目录代码">
          <el-input v-model="form.code" placeholder="请输入目录代码" />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio label="menu">菜单</el-radio>
            <el-radio label="page">页面</el-radio>
            <el-radio label="button">按钮</el-radio>
            <el-radio label="link">链接</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路径">
          <el-input v-model="form.path" placeholder="请输入路径" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="是否可见">
          <el-switch v-model="form.visible" />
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

const directories = ref([
  {
    id: 1,
    name: '数据管理',
    code: 'DATA_MGMT',
    type: 'menu',
    path: '/data',
    icon: 'Database',
    sort: 1,
    visible: true,
    children: [
      { id: 11, name: '数据源管理', code: 'DATA_SOURCES', type: 'page', path: '/data/sources', icon: '', sort: 1, visible: true },
      { id: 12, name: '指标管理', code: 'INDICATORS', type: 'page', path: '/data/indicators', icon: '', sort: 2, visible: true }
    ]
  },
  {
    id: 2,
    name: '规则管理',
    code: 'RULE_MGMT',
    type: 'menu',
    path: '/rules',
    icon: 'Memo',
    sort: 2,
    visible: true,
    children: [
      { id: 21, name: '规则配置', code: 'RULES_CONFIG', type: 'page', path: '/rules/config', icon: '', sort: 1, visible: true },
      { id: 22, name: '脚本管理', code: 'SCRIPTS', type: 'page', path: '/rules/scripts', icon: '', sort: 2, visible: true }
    ]
  }
])

const dialogVisible = ref(false)
const dialogTitle = ref('添加目录')
const form = ref({
  name: '',
  code: '',
  type: 'menu',
  path: '',
  icon: '',
  sort: 0,
  visible: true
})

const handleAdd = () => {
  dialogTitle.value = '添加目录'
  form.value = {
    name: '',
    code: '',
    type: 'menu',
    path: '',
    icon: '',
    sort: 0,
    visible: true
  }
  dialogVisible.value = true
}

const handleAddChild = (row) => {
  dialogTitle.value = `添加子目录 - ${row.name}`
  form.value = {
    parentId: row.id,
    name: '',
    code: '',
    type: 'page',
    path: '',
    icon: '',
    sort: 0,
    visible: true
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑目录'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除目录"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  if (dialogTitle.value === '添加目录') {
    ElMessage.success('添加成功')
  } else {
    ElMessage.success('更新成功')
  }
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.directory {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
