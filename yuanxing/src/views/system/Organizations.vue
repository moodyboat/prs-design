<template>
  <div class="organizations">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>机构管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加机构
          </el-button>
        </div>
      </template>

      <el-table :data="organizations" stripe row-key="id" :tree-props="{ children: 'children' }">
        <el-table-column prop="name" label="机构名称" width="300" />
        <el-table-column prop="code" label="机构代码" width="150" />
        <el-table-column prop="type" label="机构类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="!row.children" size="small">{{ row.type }}</el-tag>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="leader" label="负责人" width="120" />
        <el-table-column prop="phone" label="联系电话" width="150" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'" size="small">
              {{ row.status === 'active' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="250">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleAddChild(row)">
              添加下级
            </el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="机构名称">
          <el-input v-model="form.name" placeholder="请输入机构名称" />
        </el-form-item>
        <el-form-item label="机构代码">
          <el-input v-model="form.code" placeholder="请输入机构代码" />
        </el-form-item>
        <el-form-item label="机构类型">
          <el-select v-model="form.type" placeholder="请选择机构类型">
            <el-option label="部门" value="部门" />
            <el-option label="小组" value="小组" />
            <el-option label="分公司" value="分公司" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.leader" placeholder="请输入负责人" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" active-value="active" inactive-value="inactive" />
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

const organizations = ref([
  {
    id: 1,
    name: '集团总部',
    code: 'HQ',
    type: '',
    leader: '张总',
    phone: '010-12345678',
    status: 'active',
    children: [
      {
        id: 11,
        name: '财务部',
        code: 'FIN',
        type: '部门',
        leader: '李经理',
        phone: '010-12345679',
        status: 'active'
      },
      {
        id: 12,
        name: '风控部',
        code: 'RISK',
        type: '部门',
        leader: '王经理',
        phone: '010-12345680',
        status: 'active'
      }
    ]
  }
])

const dialogVisible = ref(false)
const dialogTitle = ref('添加机构')
const form = ref({
  name: '',
  code: '',
  type: '',
  leader: '',
  phone: '',
  status: 'active'
})

const handleAdd = () => {
  dialogTitle.value = '添加机构'
  form.value = { name: '', code: '', type: '', leader: '', phone: '', status: 'active' }
  dialogVisible.value = true
}

const handleAddChild = (row) => {
  dialogTitle.value = `添加下级机构 - ${row.name}`
  form.value = {
    parentId: row.id,
    name: '',
    code: '',
    type: '',
    leader: '',
    phone: '',
    status: 'active'
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑机构'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除机构"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  ElMessage.success('保存成功')
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.organizations {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
