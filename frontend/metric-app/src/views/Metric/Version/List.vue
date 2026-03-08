<template>
  <div class="version-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>指标版本管理</span>
          <el-input
            v-model="searchMetricCode"
            placeholder="请输入指标编码"
            style="width: 300px; margin-right: 10px"
            @change="loadVersions"
            clearable
          >
            <template #append>
              <el-button :icon="Search" @click="loadVersions" />
            </template>
          </el-input>
          <el-button type="primary" @click="handleRefresh" :loading="loading">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <!-- 当前版本卡片 -->
      <el-card v-if="currentVersion" shadow="never" style="margin-bottom: 20px; background: #f0f9ff;">
        <template #header>
          <div class="current-version-header">
            <el-icon><Star /></el-icon>
            <span style="margin-left: 10px">当前版本</span>
            <el-tag type="success" style="margin-left: auto">版本 {{ currentVersion.version }}</el-tag>
          </div>
        </template>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="指标编码">{{ currentVersion.metricCode }}</el-descriptions-item>
          <el-descriptions-item label="指标名称">{{ currentVersion.metricName }}</el-descriptions-item>
          <el-descriptions-item label="指标类型">{{ currentVersion.metricType }}</el-descriptions-item>
          <el-descriptions-item label="操作类型">{{ currentVersion.operationType }}</el-descriptions-item>
          <el-descriptions-item label="操作人">{{ currentVersion.operator }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatTime(currentVersion.createdTime) }}</el-descriptions-item>
          <el-descriptions-item label="版本说明" :span="3">
            {{ currentVersion.versionComment || '无说明' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 版本历史表格 -->
      <el-table
        :data="versionList"
        v-loading="loading"
        border
        stripe
        style="width: 100%"
        :default-sort="{ prop: 'version', order: 'descending' }"
      >
        <el-table-column prop="version" label="版本号" width="80" sortable />
        
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isCurrent === 1" type="success">当前</el-tag>
            <el-tag v-else type="info">历史</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="operationType" label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.operationType === 'CREATE'" type="success">创建</el-tag>
            <el-tag v-else-if="row.operationType === 'UPDATE'" type="warning">更新</el-tag>
            <el-tag v-else-if="row.operationType === 'ROLLBACK'" type="danger">回滚</el-tag>
            <el-tag v-else type="info">删除</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="versionComment" label="版本说明" min-width="200" show-overflow-tooltip />

        <el-table-column prop="operator" label="操作人" width="120" />

        <el-table-column prop="createdTime" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createdTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <div class="operation-buttons">
              <el-button
                v-if="row.isCurrent !== 1"
                type="primary"
                link
                @click="handleRollback(row)"
              >
                <el-icon><RefreshLeft /></el-icon>
                回滚
              </el-button>
              <el-button
                type="primary"
                link
                @click="handleEditComment(row)"
              >
                <el-icon><Edit /></el-icon>
                编辑说明
              </el-button>
              <el-button
                type="danger"
                link
                v-if="row.isCurrent !== 1"
                @click="handleDelete(row)"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; display: flex; justify-content: flex-end"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 编辑版本说明对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑版本说明"
      width="500px"
    >
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="版本号">
          <el-input v-model="editForm.version" disabled />
        </el-form-item>
        <el-form-item label="版本说明" required>
          <el-input
            v-model="editForm.versionComment"
            type="textarea"
            :rows="4"
            placeholder="请输入版本说明"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveComment" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Star, RefreshLeft, Edit, Delete } from '@element-plus/icons-vue'
import {
  getVersionHistoryPage,
  getCurrentVersion,
  rollbackToVersion,
  updateVersionComment,
  deleteVersion
} from '@/api/metric-version'

// 数据定义
const searchMetricCode = ref('')
const loading = ref(false)
const versionList = ref([])
const currentVersion = ref(null)
const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

// 编辑对话框
const editDialogVisible = ref(false)
const saving = ref(false)
const editForm = reactive({
  id: null,
  version: null,
  versionComment: ''
})

// 方法
const loadVersions = async () => {
  if (!searchMetricCode.value) {
    ElMessage.warning('请输入指标编码')
    return
  }

  loading.value = true

  try {
    // 加载当前版本
    const currentRes = await getCurrentVersion(searchMetricCode.value)
    currentVersion.value = currentRes.data || null

    // 加载版本历史
    const historyRes = await getVersionHistoryPage({
      metricCode: searchMetricCode.value,
      current: pagination.current,
      size: pagination.size
    })

    versionList.value = historyRes.records || []
    pagination.total = historyRes.total || 0

    ElMessage.success(`加载成功，共 ${pagination.total} 个版本`)
  } catch (error) {
    console.error('加载版本失败:', error)
    ElMessage.error('加载版本失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const handleRefresh = () => {
  loadVersions()
}

const handleRollback = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要回滚到版本 ${row.version} 吗？此操作将创建新版本记录。`,
      '确认回滚',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    loading.value = true

    await rollbackToVersion({
      metricCode: searchMetricCode.value,
      version: row.version,
      operator: 'admin'
    })

    ElMessage.success('回滚成功')
    await loadVersions()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('回滚失败:', error)
      ElMessage.error('回滚失败：' + (error.message || '未知错误'))
    }
  } finally {
    loading.value = false
  }
}

const handleEditComment = (row) => {
  editForm.id = row.id
  editForm.version = row.version
  editForm.versionComment = row.versionComment || ''
  editDialogVisible.value = true
}

const handleSaveComment = async () => {
  if (!editForm.versionComment.trim()) {
    ElMessage.warning('请输入版本说明')
    return
  }

  saving.value = true

  try {
    await updateVersionComment(editForm.id, {
      versionComment: editForm.versionComment,
      operator: 'admin'
    })

    ElMessage.success('保存成功')
    editDialogVisible.value = false
    await loadVersions()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败：' + (error.message || '未知错误'))
  } finally {
    saving.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除版本 ${row.version} 吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    loading.value = true

    await deleteVersion(row.id)

    ElMessage.success('删除成功')
    await loadVersions()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败：' + (error.message || '未知错误'))
    }
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  pagination.current = 1
  loadVersions()
}

const handlePageChange = () => {
  loadVersions()
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

// 生命周期
onMounted(() => {
  // 页面加载时，如果有路由参数则自动加载
  const urlParams = new URLSearchParams(window.location.search)
  const metricCode = urlParams.get('metricCode')
  if (metricCode) {
    searchMetricCode.value = metricCode
    loadVersions()
  }
})
</script>

<style scoped>
.version-list {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.current-version-header {
  display: flex;
  align-items: center;
  font-weight: 600;
  color: #303133;
}

:deep(.el-descriptions) {
  margin-bottom: 0;
}

:deep(.el-table) {
  margin-top: 20px;
}
</style>
