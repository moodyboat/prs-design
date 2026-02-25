<template>
  <div class="script-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>脚本列表</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            新增脚本
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :model="queryParams" inline class="search-form">
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="scriptCode" label="脚本编码" width="180" fixed />
        <el-table-column prop="scriptName" label="脚本名称" width="220" />
        <el-table-column prop="metricCode" label="关联指标" width="180" />
        <el-table-column prop="scriptType" label="脚本类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.scriptType === 'METRIC' ? 'primary' : 'warning'">
              {{ row.scriptType === 'METRIC' ? '指标脚本' : '预警脚本' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isActive" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isActive === 1 ? 'success' : 'danger'">
              {{ row.isActive === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="320" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">
              <el-icon><View /></el-icon>
              查看
            </el-button>
            <el-button type="success" link @click="handleExecute(row)">
              <el-icon><VideoPlay /></el-icon>
              执行
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="handleQuery"
        @current-change="handleQuery"
      />
    </el-card>

    <!-- 脚本详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="currentScript ? currentScript.scriptName : '脚本详情'"
      width="70%"
      :close-on-click-modal="false"
    >
      <el-descriptions v-if="currentScript" :column="2" border>
        <el-descriptions-item label="脚本编码">{{ currentScript.scriptCode }}</el-descriptions-item>
        <el-descriptions-item label="脚本名称">{{ currentScript.scriptName }}</el-descriptions-item>
        <el-descriptions-item label="关联指标">{{ currentScript.metricCode }}</el-descriptions-item>
        <el-descriptions-item label="脚本类型">
          <el-tag :type="currentScript.scriptType === 'METRIC' ? 'primary' : 'warning'">
            {{ currentScript.scriptType === 'METRIC' ? '指标脚本' : '预警脚本' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentScript.isActive === 1 ? 'success' : 'danger'">
            {{ currentScript.isActive === 1 ? '启用' : '停用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentScript.createdTime }}</el-descriptions-item>
        <el-descriptions-item label="脚本内容" :span="2">
          <el-input
            v-model="currentScript.scriptContent"
            type="textarea"
            :rows="15"
            readonly
          />
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleCopyScript">
          <el-icon><CopyDocument /></el-icon>
          复制SQL
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Search,
  Refresh,
  View,
  VideoPlay,
  Delete,
  CopyDocument
} from '@element-plus/icons-vue'
import {
  listScripts,
  deleteScript,
  executeScript
} from '@/api/script'

const router = useRouter()

// 数据定义
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const detailDialogVisible = ref(false)
const currentScript = ref(null)

const queryParams = reactive({
  current: 1,
  size: 10
})

// 方法
const handleQuery = async () => {
  loading.value = true
  try {
    const res = await listScripts(queryParams)
    tableData.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    console.error('查询失败:', error)
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryParams.current = 1
  handleQuery()
}

const handleCreate = () => {
  router.push('/script/create')
}

const handleView = async (row) => {
  currentScript.value = row
  detailDialogVisible.value = true
}

const handleExecute = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认执行脚本【${row.scriptName}】吗？`,
      '执行确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await executeScript(row.scriptCode)
    ElMessage.success('脚本执行成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('脚本执行失败')
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认删除脚本【${row.scriptName}】吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await deleteScript(row.id)
    ElMessage.success('删除成功')
    handleQuery()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleCopyScript = () => {
  if (!currentScript.value) return

  navigator.clipboard.writeText(currentScript.value.scriptContent).then(() => {
    ElMessage.success('SQL已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

// 生命周期
onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.script-list {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 10px;
}

:deep(.el-form-item) {
  margin-bottom: 10px;
}

:deep(.el-table) {
  font-size: 13px;
}

:deep(.el-pagination) {
  display: flex;
}
</style>
