<template>
  <div class="version-compare">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>版本对比</span>
        </div>
      </template>

      <el-alert
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      >
        选择同一指标的两个版本进行对比，查看字段级别的差异
      </el-alert>

      <!-- 选择器 -->
      <el-form :model="compareForm" label-width="120px" style="max-width: 800px; margin-bottom: 30px">
        <el-form-item label="指标编码" required>
          <el-input
            v-model="compareForm.metricCode"
            placeholder="请输入指标编码"
            style="width: 100%"
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="版本1" required>
          <el-select
            v-model="compareForm.version1"
            placeholder="选择第一个版本"
            style="width: 100%"
            :disabled="!compareForm.metricCode"
            @focus="loadVersionList"
          >
            <el-option
              v-for="ver in versionList"
              :key="ver.version"
              :label="`版本 ${ver.version} - ${ver.versionComment || ver.operationType}`"
              :value="ver.version"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="版本2" required>
          <el-select
            v-model="compareForm.version2"
            placeholder="选择第二个版本"
            style="width: 100%"
            :disabled="!compareForm.metricCode"
            @focus="loadVersionList"
          >
            <el-option
              v-for="ver in versionList"
              :key="ver.version"
              :label="`版本 ${ver.version} - ${ver.versionComment || ver.operationType}`"
              :value="ver.version"
            />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            @click="handleCompare"
            :loading="comparing"
            :disabled="!compareForm.metricCode || !compareForm.version1 || !compareForm.version2"
          >
            <el-icon><Document /></el-icon>
            开始对比
          </el-button>
          <el-button @click="handleReset" :disabled="comparing">
            <el-icon><RefreshLeft /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 对比结果 -->
      <div v-if="diffResult" class="diff-result">
        <el-divider content-position="left">
          <el-icon><DataAnalysis /></el-icon>
          对比结果
        </el-divider>

        <el-card shadow="never" class="diff-summary">
          <template #header>
            <span>对比摘要</span>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="指标编码">{{ compareForm.metricCode }}</el-descriptions-item>
            <el-descriptions-item label="对比版本">
              版本 {{ compareForm.version1 }} vs 版本 {{ compareForm.version2 }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 差异详情 -->
        <el-card shadow="never" style="margin-top: 20px">
          <template #header>
            <span>字段差异详情</span>
          </template>
          <pre class="diff-content">{{ diffResult }}</pre>
        </el-card>

        <!-- 可视化差异表格 -->
        <el-card shadow="never" style="margin-top: 20px" v-if="diffDetails">
          <template #header>
            <span>差异表格</span>
          </template>
          <el-table :data="diffDetails" border stripe>
            <el-table-column prop="field" label="字段名" width="200" />
            <el-table-column prop="oldValue" label="版本{{ compareForm.version1 }}值" min-width="200" />
            <el-table-column prop="newValue" label="版本{{ compareForm.version2 }}值" min-width="200" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.changed" type="danger">有变化</el-tag>
                <el-tag v-else type="success">无变化</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Document, RefreshLeft, DataAnalysis } from '@element-plus/icons-vue'
import { getVersionHistory, compareVersions } from '@/api/metric-version'

// 数据定义
const compareForm = reactive({
  metricCode: '',
  version1: null,
  version2: null
})

const versionList = ref([])
const diffResult = ref('')
const diffDetails = ref([])
const comparing = ref(false)

// 方法
const loadVersionList = async () => {
  if (!compareForm.metricCode || versionList.value.length > 0) {
    return
  }

  try {
    const res = await getVersionHistory(compareForm.metricCode)
    versionList.value = res.data || []
  } catch (error) {
    console.error('加载版本列表失败:', error)
  }
}

const handleSearch = () => {
  if (!compareForm.metricCode) {
    ElMessage.warning('请输入指标编码')
    return
  }
  
  versionList.value = []
  diffResult.value = ''
  diffDetails.value = []
  loadVersionList()
}

const handleCompare = async () => {
  if (!compareForm.metricCode) {
    ElMessage.warning('请输入指标编码')
    return
  }

  if (!compareForm.version1 || !compareForm.version2) {
    ElMessage.warning('请选择两个版本进行对比')
    return
  }

  if (compareForm.version1 === compareForm.version2) {
    ElMessage.warning('请选择不同的版本进行对比')
    return
  }

  comparing.value = true

  try {
    const res = await compareVersions({
      metricCode: compareForm.metricCode,
      version1: compareForm.version1,
      version2: compareForm.version2
    })

    diffResult.value = res.data || res

    // 解析差异内容生成表格
    parseDiffResult()
    
    ElMessage.success('对比完成')
  } catch (error) {
    console.error('对比失败:', error)
    ElMessage.error('对比失败：' + (error.message || '未知错误'))
  } finally {
    comparing.value = false
  }
}

const parseDiffResult = () => {
  const diffText = diffResult.value
  const lines = diffText.split('\n')
  const details = []

  lines.forEach(line => {
    // 解析格式: "  字段名: '值1' -> '值2'"
    const match = line.match(/^\s*(.+?):\s*'(.+?)'\s*->\s*'(.+?)'/)
    if (match) {
      const field = match[1].trim()
      const oldValue = match[2].trim()
      const newValue = match[3].trim()
      
      details.push({
        field,
        oldValue,
        newValue,
        changed: oldValue !== newValue
      })
    }
  })

  diffDetails.value = details
}

const handleReset = () => {
  compareForm.metricCode = ''
  compareForm.version1 = null
  compareForm.version2 = null
  versionList.value = []
  diffResult.value = ''
  diffDetails.value = []
}
</script>

<style scoped>
.version-compare {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.diff-result {
  margin-top: 30px;
}

.diff-summary {
  background: #f5f7fa;
}

.diff-content {
  background: #fafafa;
  padding: 15px;
  border-radius: 4px;
  font-family: 'Courier New', monospace;
  font-size: 14px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
}

:deep(.el-descriptions) {
  margin-bottom: 0;
}
</style>
