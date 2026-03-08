<template>
  <div class="data-quality-container">
    <el-card class="search-card">
      <el-form :model="queryForm" inline label-width="100px">
        <el-form-item label="指标选择">
          <el-select
            v-model="queryForm.metricCodes"
            multiple
            filterable
            placeholder="请选择指标"
            style="width: 400px"
            collapse-tags
            collapse-tags-tooltip
          >
            <el-option
              v-for="metric in metricList"
              :key="metric.metricCode"
              :label="`${metric.metricName} (${metric.metricCode})`"
              :value="metric.metricCode"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="检查类型">
          <el-select v-model="queryForm.checkType" placeholder="请选择检查类型" style="width: 200px">
            <el-option label="全部检查" value="ALL" />
            <el-option label="完整性检查" value="COMPLETENESS" />
            <el-option label="重复性检查" value="DUPLICATION" />
            <el-option label="异常值检查" value="OUTLIERS" />
            <el-option label="新鲜度检查" value="FRESHNESS" />
          </el-select>
        </el-form-item>

        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 300px"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleCheck" :loading="checking">
            <el-icon><Search /></el-icon>
            开始检查
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 质量评分概览 -->
    <el-card v-if="checkResult" class="score-card" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span class="title">质量评分概览</span>
          <el-tag :type="getScoreType(checkResult.overallScore)" size="large">
            总分: {{ checkResult.overallScore }}分
          </el-tag>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="6">
          <div class="score-item">
            <div class="score-label">完整性</div>
            <el-progress
              :percentage="checkResult.completeness?.score || 0"
              :color="getProgressColor(checkResult.completeness?.score)"
              :stroke-width="20"
            />
            <div class="score-detail">
              空值率: {{ checkResult.completeness?.nullRate || 0 }}%
            </div>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="score-item">
            <div class="score-label">重复性</div>
            <el-progress
              :percentage="checkResult.duplication?.score || 0"
              :color="getProgressColor(checkResult.duplication?.score)"
              :stroke-width="20"
            />
            <div class="score-detail">
              重复率: {{ checkResult.duplication?.duplicateRate || 0 }}%
            </div>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="score-item">
            <div class="score-label">异常值</div>
            <el-progress
              :percentage="checkResult.outlier?.score || 0"
              :color="getProgressColor(checkResult.outlier?.score)"
              :stroke-width="20"
            />
            <div class="score-detail">
              异常率: {{ checkResult.outlier?.outlierRate || 0 }}%
            </div>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="score-item">
            <div class="score-label">新鲜度</div>
            <el-progress
              :percentage="checkResult.freshness?.score || 0"
              :color="getProgressColor(checkResult.freshness?.score)"
              :stroke-width="20"
            />
            <div class="score-detail">
              延迟: {{ checkResult.freshness?.dataLagDays || 0 }}天
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 完整性检查详情 -->
    <el-card v-if="checkResult?.completeness" style="margin-top: 20px">
      <template #header>
        <span class="title">完整性检查详情</span>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="完整性得分">
          <el-tag :type="getScoreType(checkResult.completeness.score)">
            {{ checkResult.completeness.score }}分
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总记录数">
          {{ checkResult.completeness.totalRecords }}
        </el-descriptions-item>
        <el-descriptions-item label="空值记录数">
          {{ checkResult.completeness.nullRecords }}
        </el-descriptions-item>
        <el-descriptions-item label="空值率">
          {{ checkResult.completeness.nullRate }}%
        </el-descriptions-item>
      </el-descriptions>

      <el-table
        :data="getMetricStatsList(checkResult.completeness.metricStats)"
        style="margin-top: 20px"
        border
      >
        <el-table-column prop="metricCode" label="指标编码" width="200" />
        <el-table-column prop="nullCount" label="空值数量" width="120" />
        <el-table-column prop="notNullCount" label="非空值数量" width="120" />
        <el-table-column prop="nullRate" label="空值率" width="120">
          <template #default="{ row }">
            <el-tag :type="row.nullRate > 5 ? 'danger' : row.nullRate > 1 ? 'warning' : 'success'">
              {{ row.nullRate }}%
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 重复性检查详情 -->
    <el-card v-if="checkResult?.duplication" style="margin-top: 20px">
      <template #header>
        <span class="title">重复性检查详情</span>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="重复性得分">
          <el-tag :type="getScoreType(checkResult.duplication.score)">
            {{ checkResult.duplication.score }}分
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="重复记录数">
          {{ checkResult.duplication.duplicateRecords }}
        </el-descriptions-item>
        <el-descriptions-item label="重复率" :span="2">
          {{ checkResult.duplication.duplicateRate }}%
        </el-descriptions-item>
      </el-descriptions>

      <el-table
        v-if="checkResult.duplication.details?.length"
        :data="checkResult.duplication.details"
        style="margin-top: 20px"
        border
        max-height="300"
      >
        <el-table-column prop="dimensionKey" label="维度值组合" />
        <el-table-column prop="count" label="重复次数" width="120">
          <template #default="{ row }">
            <el-tag type="warning">{{ row.count }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="未发现重复记录" :image-size="80" />
    </el-card>

    <!-- 异常值检查详情 -->
    <el-card v-if="checkResult?.outlier" style="margin-top: 20px">
      <template #header>
        <span class="title">异常值检查详情</span>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="异常值得分">
          <el-tag :type="getScoreType(checkResult.outlier.score)">
            {{ checkResult.outlier.score }}分
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="异常值数量">
          {{ checkResult.outlier.outlierCount }}
        </el-descriptions-item>
        <el-descriptions-item label="异常率" :span="2">
          {{ checkResult.outlier.outlierRate }}%
        </el-descriptions-item>
      </el-descriptions>

      <el-table
        v-if="checkResult.outlier.details?.length"
        :data="checkResult.outlier.details"
        style="margin-top: 20px"
        border
        max-height="300"
      >
        <el-table-column prop="metricCode" label="指标编码" width="150" />
        <el-table-column prop="dimensionValues" label="维度值" />
        <el-table-column prop="metricValue" label="指标值" width="120">
          <template #default="{ row }">
            <el-tag type="danger">{{ row.metricValue?.toFixed(2) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deviationRatio" label="偏差倍数(σ)" width="120">
          <template #default="{ row }">
            <el-tag type="warning">{{ row.deviationRatio }}x</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="未发现异常值" :image-size="80" />
    </el-card>

    <!-- 新鲜度检查详情 -->
    <el-card v-if="checkResult?.freshness" style="margin-top: 20px">
      <template #header>
        <span class="title">新鲜度检查详情</span>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="新鲜度得分">
          <el-tag :type="getScoreType(checkResult.freshness.score)">
            {{ checkResult.freshness.score }}分
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="最新ETL时间">
          {{ checkResult.freshness.latestEtlTime }}
        </el-descriptions-item>
        <el-descriptions-item label="数据延迟">
          {{ checkResult.freshness.dataLagDays }}天
        </el-descriptions-item>
        <el-descriptions-item label="过期记录数">
          {{ checkResult.freshness.staleRecords }}
        </el-descriptions-item>
        <el-descriptions-item label="过期记录率" :span="2">
          {{ checkResult.freshness.staleRate }}%
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 改进建议 -->
    <el-card v-if="checkResult?.recommendations?.length" style="margin-top: 20px">
      <template #header>
        <span class="title">改进建议</span>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="(rec, index) in checkResult.recommendations"
          :key="index"
          :timestamp="`建议${index + 1}`"
          placement="top"
        >
          <el-card>
            <p>{{ rec }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { checkDataQuality } from '@/api/data-quality'
import { listMetricBase } from '@/api/metric-base'
import { SELECTOR_SIZE } from '@/constants/pagination'

const queryForm = reactive({
  metricCodes: [],
  checkType: 'ALL',
  startDate: '',
  endDate: ''
})

const dateRange = ref([])
const checking = ref(false)
const checkResult = ref(null)
const metricList = ref([])

const loadMetrics = async () => {
  try {
    const res = await listMetricBase({ current: 1, size: SELECTOR_SIZE })
    metricList.value = res.records || []
  } catch (error) {
    ElMessage.error('加载指标列表失败：' + (error.message || '未知错误'))
  }
}

const handleCheck = async () => {
  if (!queryForm.metricCodes.length) {
    ElMessage.warning('请至少选择一个指标')
    return
  }

  if (dateRange.value && dateRange.value.length === 2) {
    queryForm.startDate = dateRange.value[0]
    queryForm.endDate = dateRange.value[1]
  } else {
    queryForm.startDate = ''
    queryForm.endDate = ''
  }

  checking.value = true
  try {
    const res = await checkDataQuality(queryForm)
    checkResult.value = res.data
    ElMessage.success('检查完成')
  } catch (error) {
    ElMessage.error('检查失败：' + (error.message || '未知错误'))
  } finally {
    checking.value = false
  }
}

const handleReset = () => {
  queryForm.metricCodes = []
  queryForm.checkType = 'ALL'
  dateRange.value = []
  checkResult.value = null
}

const getScoreType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 70) return ''
  if (score >= 50) return 'warning'
  return 'danger'
}

const getProgressColor = (score) => {
  if (score >= 90) return '#67C23A'
  if (score >= 70) return '#409EFF'
  if (score >= 50) return '#E6A23C'
  return '#F56C6C'
}

const getMetricStatsList = (metricStats) => {
  if (!metricStats) return []
  return Object.keys(metricStats).map(key => ({
    metricCode: key,
    ...metricStats[key]
  }))
}

onMounted(() => {
  loadMetrics()
})
</script>

<style scoped lang="scss">
.data-quality-container {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;
  }

  .score-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .title {
        font-size: 16px;
        font-weight: bold;
      }
    }

    .score-item {
      text-align: center;

      .score-label {
        margin-bottom: 10px;
        font-size: 14px;
        font-weight: bold;
      }

      .score-detail {
        margin-top: 10px;
        font-size: 12px;
        color: #909399;
      }
    }
  }

  .title {
    font-size: 16px;
    font-weight: bold;
  }
}
</style>
