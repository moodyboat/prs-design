<template>
  <div class="users">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <div>
            <el-input
              v-model="searchText"
              placeholder="搜索用户"
              style="width: 200px; margin-right: 10px"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增用户
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="filteredUsers" stripe>
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="email" label="邮箱" width="200" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '启用' ? 'success' : 'danger'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLogin" label="最后登录" width="180" />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" size="small" @click="handleResetPassword(row)">
              重置密码
            </el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 用户编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="userForm" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="userForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="userForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="userForm.role" placeholder="请选择角色">
            <el-option label="管理员" value="管理员" />
            <el-option label="分析师" value="分析师" />
            <el-option label="查看者" value="查看者" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="userForm.status">
            <el-radio label="启用">启用</el-radio>
            <el-radio label="停用">停用</el-radio>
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
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const users = ref([
  {
    id: 1,
    username: 'admin',
    name: '系统管理员',
    email: 'admin@example.com',
    phone: '13800138000',
    role: '管理员',
    status: '启用',
    lastLogin: '2024-01-15 10:30:00'
  },
  {
    id: 2,
    username: 'analyst01',
    name: '张三',
    email: 'zhangsan@example.com',
    phone: '13800138001',
    role: '分析师',
    status: '启用',
    lastLogin: '2024-01-15 09:15:00'
  },
  {
    id: 3,
    username: 'analyst02',
    name: '李四',
    email: 'lisi@example.com',
    phone: '13800138002',
    role: '分析师',
    status: '启用',
    lastLogin: '2024-01-14 16:45:00'
  },
  {
    id: 4,
    username: 'viewer01',
    name: '王五',
    email: 'wangwu@example.com',
    phone: '13800138003',
    role: '查看者',
    status: '停用',
    lastLogin: '2024-01-10 10:20:00'
  }
])

const searchText = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')

const userForm = ref({
  username: '',
  name: '',
  email: '',
  phone: '',
  role: '',
  status: '启用'
})

const filteredUsers = computed(() => {
  if (!searchText.value) return users.value
  return users.value.filter(
    (user) =>
      user.name.includes(searchText.value) ||
      user.username.includes(searchText.value) ||
      user.email.includes(searchText.value)
  )
})

const total = computed(() => filteredUsers.value.length)

const handleAdd = () => {
  dialogTitle.value = '新增用户'
  userForm.value = {
    username: '',
    name: '',
    email: '',
    phone: '',
    role: '',
    status: '启用'
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑用户'
  userForm.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = () => {
  if (dialogTitle.value === '新增用户') {
    users.value.push({
      id: Date.now(),
      ...userForm.value,
      lastLogin: '-'
    })
    ElMessage.success('用户已添加')
  } else {
    const index = users.value.findIndex((u) => u.id === userForm.value.id)
    users.value[index] = { ...users.value[index], ...userForm.value }
    ElMessage.success('用户信息已更新')
  }
  dialogVisible.value = false
}

const handleResetPassword = (row) => {
  ElMessageBox.confirm(`确定要重置用户"${row.name}"的密码吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('密码已重置为: 123456')
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除用户"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = users.value.findIndex((u) => u.id === row.id)
    users.value.splice(index, 1)
    ElMessage.success('用户已删除')
  })
}
</script>

<style scoped lang="scss">
.users {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
