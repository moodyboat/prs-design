<template>
  <div class="roles">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增角色
          </el-button>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="8" v-for="role in roles" :key="role.id">
          <el-card shadow="hover" class="role-card">
            <template #header>
              <div class="role-header">
                <div class="role-info">
                  <el-icon :size="24" color="#409EFF">
                    <UserFilled />
                  </el-icon>
                  <span class="role-name">{{ role.name }}</span>
                </div>
                <el-tag :type="role.type === '系统角色' ? 'primary' : 'success'">
                  {{ role.type }}
                </el-tag>
              </div>
            </template>
            <div class="role-content">
              <p class="role-desc">{{ role.description }}</p>
              <div class="role-meta">
                <span>用户数: {{ role.userCount }}</span>
                <span>权限数: {{ role.permissionCount }}</span>
              </div>
              <div class="role-actions">
                <el-button link type="primary" @click="handlePermission(role)">权限配置</el-button>
                <el-button link type="primary" @click="handleEdit(role)">编辑</el-button>
                <el-button
                  link
                  type="danger"
                  @click="handleDelete(role)"
                  v-if="role.type !== '系统角色'"
                >
                  删除
                </el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- 角色编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="roleForm" label-width="100px">
        <el-form-item label="角色名称">
          <el-input v-model="roleForm.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色描述">
          <el-input
            v-model="roleForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
          />
        </el-form-item>
        <el-form-item label="权限配置">
          <el-tree
            :data="permissions"
            show-checkbox
            node-key="id"
            :props="{ children: 'children', label: 'label' }"
            :default-checked-keys="roleForm.permissions"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 权限配置对话框 -->
    <el-dialog v-model="permissionVisible" title="权限配置" width="700px">
      <div v-if="currentRole">
        <h3>{{ currentRole.name }} - 权限配置</h3>
        <el-tree
          :data="permissions"
          show-checkbox
          node-key="id"
          :props="{ children: 'children', label: 'label' }"
          default-expand-all
        />
      </div>
      <template #footer>
        <el-button @click="permissionVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSavePermissions">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const roles = ref([
  {
    id: 1,
    name: '管理员',
    type: '系统角色',
    description: '拥有系统所有权限，可进行系统配置和用户管理',
    userCount: 3,
    permissionCount: 56
  },
  {
    id: 2,
    name: '数据分析师',
    type: '系统角色',
    description: '可查看和分析数据，生成报表',
    userCount: 12,
    permissionCount: 24
  },
  {
    id: 3,
    name: '业务人员',
    type: '自定义角色',
    description: '可查看分配的数据和报表',
    userCount: 28,
    permissionCount: 15
  },
  {
    id: 4,
    name: '审计员',
    type: '系统角色',
    description: '可查看审计日志和系统操作记录',
    userCount: 5,
    permissionCount: 12
  }
])

const dialogVisible = ref(false)
const permissionVisible = ref(false)
const dialogTitle = ref('新增角色')
const currentRole = ref(null)

const roleForm = ref({
  name: '',
  description: '',
  permissions: []
})

const permissions = ref([
  {
    id: 'data',
    label: '数据管理',
    children: [
      { id: 'data-source', label: '数据源管理' },
      { id: 'data-indicator', label: '指标管理' },
      { id: 'data-quality', label: '数据质量' }
    ]
  },
  {
    id: 'rules',
    label: '规则管理',
    children: [
      { id: 'rules-config', label: '规则配置' },
      { id: 'rules-script', label: '脚本管理' }
    ]
  },
  {
    id: 'alerts',
    label: '预警管理',
    children: [
      { id: 'alerts-view', label: '查看预警' },
      { id: 'alerts-handle', label: '处置预警' }
    ]
  },
  {
    id: 'system',
    label: '系统管理',
    children: [
      { id: 'system-user', label: '用户管理' },
      { id: 'system-role', label: '角色管理' },
      { id: 'system-audit', label: '审计日志' }
    ]
  }
])

const handleAdd = () => {
  dialogTitle.value = '新增角色'
  roleForm.value = {
    name: '',
    description: '',
    permissions: []
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑角色'
  roleForm.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = () => {
  if (dialogTitle.value === '新增角色') {
    roles.value.push({
      id: Date.now(),
      ...roleForm.value,
      type: '自定义角色',
      userCount: 0,
      permissionCount: roleForm.value.permissions.length
    })
    ElMessage.success('角色已创建')
  } else {
    const index = roles.value.findIndex((r) => r.id === roleForm.value.id)
    roles.value[index] = { ...roles.value[index], ...roleForm.value }
    ElMessage.success('角色已更新')
  }
  dialogVisible.value = false
}

const handlePermission = (row) => {
  currentRole.value = row
  permissionVisible.value = true
}

const handleSavePermissions = () => {
  permissionVisible.value = false
  ElMessage.success('权限配置已保存')
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除角色"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = roles.value.findIndex((r) => r.id === row.id)
    roles.value.splice(index, 1)
    ElMessage.success('角色已删除')
  })
}
</script>

<style scoped lang="scss">
.roles {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .role-card {
    margin-bottom: 20px;

    .role-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .role-info {
        display: flex;
        align-items: center;
        gap: 8px;

        .role-name {
          font-weight: 600;
          font-size: 16px;
        }
      }
    }

    .role-content {
      .role-desc {
        color: #666;
        font-size: 14px;
        line-height: 1.6;
        margin-bottom: 12px;
        min-height: 50px;
      }

      .role-meta {
        display: flex;
        gap: 20px;
        font-size: 13px;
        color: #999;
        margin-bottom: 12px;
        padding-bottom: 12px;
        border-bottom: 1px solid #f0f0f0;
      }

      .role-actions {
        display: flex;
        gap: 12px;
      }
    }
  }
}
</style>
