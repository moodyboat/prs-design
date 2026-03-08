<template>
  <div class="version-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>版本历史</span>
        </div>
      </template>

      <!-- 查询条件 -->
      <el-form :model="queryForm" inline class="query-form">
        <el-form-item label="指标名称">
          <el-input
            v-model="queryForm.metricName"
            placeholder="请输入指标名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="指标编码">
          <el-input
            v-model="queryForm.metricCode"
            placeholder="请输入指标编码"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select
            v-model="queryForm.operationType"
            placeholder="请选择操作类型"
            clearable
            style="width: 150px"
          >
            <el-option label="创建" value="CREATE" />
            <el-option label="更新" value="UPDATE" />
            <el-option label="删除" value="DELETE" />
          </el-select>
        </el-form-item>
        <el-form-item label="版本时间">
          <el-date-picker
            v-model="queryForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
          />
        </el-form-item>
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

      <!-- 版本列表 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="metricCode" label="指标编码" width="150" />
        <el-table-column prop="metricName" label="指标名称" width="200" />
        <el-table-column prop="versionNo" label="版本号" width="100" />
        <el-table-column label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getOperationType(row.operationType)">
              {{ getOperationText(row.operationType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operator" label="操作人" width="120" />
        <el-table-column prop="createdTime" label="操作时间" width="160" />
        <el-table-column prop="changeDesc" label="变更说明" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <div class="operation-buttons">
              <el-button
                type="primary"
                link
                @click="handleView(row)"
              >
                查看
              </el-button>
              <el-button
                type="success"
                link
                @click="handleCompare(row)"
                :disabled="row.versionNo === 1"
              >
                对比
              </el-button>
              <el-button
                type="warning"
                link
                @click="handleRollback(row)"
                :disabled="!canRollback(row)"
              >
                回滚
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
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="handleQuery"
        @current-change="handleQuery"
      />
    </el-card>

    <!-- 查看版本详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="版本详情"
      width="70%"
      :close-on-click-modal="false"
    >
      <div v-if="currentVersion">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="指标编码">
            {{ currentVersion.metricCode }}
          </el-descriptions-item>
          <el-descriptions-item label="指标名称">
            {{ currentVersion.metricName }}
          </el-descriptions-item>
          <el-descriptions-item label="版本号">
            v{{ currentVersion.versionNo }}
          </el-descriptions-item>
          <el-descriptions-item label="操作类型">
            <el-tag :type="getOperationType(currentVersion.operationType)">
              {{ getOperationText(currentVersion.operationType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作人">
            {{ currentVersion.operator }}
          </el-descriptions-item>
          <el-descriptions-item label="操作时间">
            {{ currentVersion.createdTime }}
          </el-descriptions-item>
          <el-descriptions-item label="变更说明" :span="2">
            {{ currentVersion.changeDesc || '无' }}
          </el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">版本内容</el-divider>

        <el-input
          v-model="currentVersion.versionContent"
          type="textarea"
          :rows="20"
          readonly
        />
      </div>
    </el-dialog>

    <!-- 版本对比对话框 -->
    <el-dialog
      v-model="compareVisible"
      title="版本对比"
      width="90%"
      :close-on-click-modal="false"
    >
      <div v-if="compareData">
        <el-form :inline="true" style="margin-bottom: 20px">
          <el-form-item label="当前版本">
            <el-select
              v-model="compareData.currentVersionId"
              placeholder="选择当前版本"
              style="width: 200px"
              @change="loadCompareData"
            >
              <el-option
                v-for="v in versionOptions"
                :key="v.id"
                :label="`v${v.versionNo} - ${v.createdTime}`"
                :value="v.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="对比版本">
            <el-select
              v-model="compareData.compareVersionId"
              placeholder="选择对比版本"
              style="width: 200px"
              @change="loadCompareData"
            >
              <el-option
                v-for="v in versionOptions"
                :key="v.id"
                :label="`v${v.versionNo} - ${v.createdTime}`"
                :value="v.id"
              />
            </el-select>
          </el-form-item>
        </el-form>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-card shadow="hover">
              <template #header>
                <div style="display: flex; justify-content: space-between; align-items: center">
                  <span>当前版本 (v{{ compareData.currentVersionNo }})</span>
                  <el-tag>{{ compareData.currentVersionTime }}</el-tag>
                </div>
              </template>
              <el-input
                v-model="compareData.currentContent"
                type="textarea"
                :rows="25"
                readonly
              />
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="hover">
              <template #header>
                <div style="display: flex; justify-content: space-between; align-items: center">
                  <span>对比版本 (v{{ compareData.compareVersionNo }})</span>
                  <el-tag>{{ compareData.compareVersionTime }}</el-tag>
                </div>
              </template>
              <el-input
                v-model="compareData.compareContent"
                type="textarea"
                :rows="25"
                readonly
              />
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import {
  getVersionList,
  getVersionDetail,
  getVersionListByMetric,
  compareVersions,
  rollbackVersion
} from '@/api/version'

// 查询表单
const queryForm = reactive({
  metricName: '',
  metricCode: '',
  operationType: '',
  dateRange: []
})

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表格数据
const loading = ref(false)
const tableData = ref([])

// 版本详情
const detailVisible = ref(false)
const currentVersion = ref(null)

// 版本对比
const compareVisible = ref(false)
const compareData = ref(null)
const versionOptions = ref([])

// 获取操作类型样式
const getOperationType = (type) => {
  const map = {
    'CREATE': 'success',
    'UPDATE': 'warning',
    'DELETE': 'danger'
  }
  return map[type] || 'info'
}

// 获取操作类型文本
const getOperationText = (type) => {
  const map = {
    'CREATE': '创建',
    'UPDATE': '更新',
    'DELETE': '删除'
  }
  return map[type] || type
}

// 判断是否可以回滚
const canRollback = (row) => {
  // 只有更新操作且不是最新版本才能回滚
  return row.operationType === 'UPDATE'
}

// 查询
const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      metricName: queryForm.metricName,
      metricCode: queryForm.metricCode,
      operationType: queryForm.operationType
    }

    if (queryForm.dateRange && queryForm.dateRange.length === 2) {
      params.startDate = queryForm.dateRange[0]
      params.endDate = queryForm.dateRange[1]
    }

    const response = await getVersionList(params)
    tableData.value = response.records
    pagination.total = response.total
  } catch (error) {
    ElMessage.error('查询失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

// 重置
const handleReset = () => {
  queryForm.metricName = ''
  queryForm.metricCode = ''
  queryForm.operationType = ''
  queryForm.dateRange = []
  pagination.current = 1
  handleQuery()
}

// 查看详情
const handleView = async (row) => {
  try {
    const response = await getVersionDetail(row.id)
    currentVersion.value = response
    detailVisible.value = true
  } catch (error) {
    ElMessage.error('加载详情失败: ' + error.message)
  }
}

// 版本对比
const handleCompare = async (row) => {
  try {
    // 加载该指标的所有版本
    const versions = await getVersionListByMetric(row.metricCode)
    versionOptions.value = versions

    // 默认选择当前版本和上一个版本
    const currentIndex = versions.findIndex(v => v.id === row.id)
    const currentVersion = versions[currentIndex]
    const prevVersion = versions[currentIndex + 1]

    if (!prevVersion) {
      ElMessage.warning('没有可对比的版本')
      return
    }

    compareData.value = {
      currentVersionId: currentVersion.id,
      currentVersionNo: currentVersion.versionNo,
      currentVersionTime: currentVersion.createdTime,
      currentContent: '',
      compareVersionId: prevVersion.id,
      compareVersionNo: prevVersion.versionNo,
      compareVersionTime: prevVersion.createdTime,
      compareContent: ''
    }

    compareVisible.value = true
    await loadCompareData()
  } catch (error) {
    ElMessage.error('加载版本对比失败: ' + error.message)
  }
}

// 加载对比数据
const loadCompareData = async () => {
  if (!compareData.value.currentVersionId || !compareData.value.compareVersionId) {
    return
  }

  try {
    const response = await compareVersions(
      compareData.value.currentVersionId,
      compareData.value.compareVersionId
    )

    compareData.value.currentContent = JSON.stringify(response.currentVersion, null, 2)
    compareData.value.compareContent = JSON.stringify(response.compareVersion, null, 2)

    // 更新版本号和时间
    const current = versionOptions.value.find(v => v.id === compareData.value.currentVersionId)
    const compare = versionOptions.value.find(v => v.id === compareData.value.compareVersionId)

    if (current) {
      compareData.value.currentVersionNo = current.versionNo
      compareData.value.currentVersionTime = current.createdTime
    }
    if (compare) {
      compareData.value.compareVersionNo = compare.versionNo
      compareData.value.compareVersionTime = compare.createdTime
    }
  } catch (error) {
    ElMessage.error('加载对比数据失败: ' + error.message)
  }
}

// 回滚版本
const handleRollback = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认将指标 "${row.metricName}" 回滚到版本 v${row.versionNo} 吗？`,
      '版本回滚',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await rollbackVersion(row.id)
    ElMessage.success('回滚成功')
    handleQuery()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('回滚失败: ' + error.message)
    }
  }
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.version-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.query-form {
  margin-top: 20px;
}
</style>
