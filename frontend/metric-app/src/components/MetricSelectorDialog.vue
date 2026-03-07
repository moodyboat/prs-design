<template>
  <el-dialog
    v-model="visible"
    title="选择子指标"
    width="70%"
    :close-on-click-modal="false"
    @open="handleOpen"
  >
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="指标编码">
        <el-input
          v-model="searchForm.metricCode"
          placeholder="请输入指标编码"
          clearable
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item label="指标名称">
        <el-input
          v-model="searchForm.metricName"
          placeholder="请输入指标名称"
          clearable
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item label="指标类型">
        <el-select v-model="searchForm.metricType" placeholder="全部" clearable>
          <el-option label="基础指标" value="BASE" />
          <el-option label="复合指标" value="COMPOUND" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
        <el-button @click="handleReset">
          <el-icon><RefreshLeft /></el-icon>
          重置
        </el-button>
      </el-form-item>
    </el-form>

    <el-table
      v-loading="loading"
      :data="metricList"
      highlight-current-row
      @current-change="handleCurrentChange"
      style="width: 100%; margin-top: 20px"
      max-height="400"
    >
      <el-table-column type="index" width="50" />
      <el-table-column prop="metricCode" label="指标编码" width="180" />
      <el-table-column prop="metricName" label="指标名称" width="200" />
      <el-table-column prop="metricLevel" label="指标层级" width="100">
        <template #default="{ row }">
          <el-tag :type="row.metricLevel === 0 ? 'success' : 'warning'">
            L{{ row.metricLevel }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="metricType" label="指标类型" width="120">
        <template #default="{ row }">
          {{ row.metricType === 'BASE' ? '基础指标' : '复合指标' }}
        </template>
      </el-table-column>
      <el-table-column prop="aggregationType" label="聚合函数" width="120" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
    </el-table>

    <el-pagination
      v-model:current-page="pagination.current"
      v-model:page-size="pagination.size"
      :page-sizes="[10, 20, 50, 100]"
      :total="pagination.total"
      layout="total, sizes, prev, pager, next, jumper"
      style="margin-top: 20px; text-align: right"
      @size-change="handleSearch"
      @current-change="handleSearch"
    />

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :disabled="!selectedMetric" @click="handleConfirm">
          确定
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { Search, RefreshLeft } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { listMetricBase } from '@/api/metric-base'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  excludeCodes: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue', 'select'])

const visible = computed({
  get() {
    return props.modelValue
  },
  set(val) {
    emit('update:modelValue', val)
  }
})

const searchForm = reactive({
  metricCode: '',
  metricName: '',
  metricType: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loading = ref(false)
const metricList = ref([])
const selectedMetric = ref(null)

const handleSearch = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const response = await listMetricBase(params)

    // 排除已选择的指标
    metricList.value = (response.records || []).filter(
      item => !props.excludeCodes.includes(item.metricCode)
    )
    pagination.total = response.total || 0
  } catch (error) {
    ElMessage.error('查询失败：' + error.message)
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  searchForm.metricCode = ''
  searchForm.metricName = ''
  searchForm.metricType = ''
  pagination.current = 1
  handleSearch()
}

const handleCurrentChange = (row) => {
  selectedMetric.value = row
}

const handleConfirm = () => {
  if (!selectedMetric.value) {
    ElMessage.warning('请选择一个指标')
    return
  }
  emit('select', selectedMetric.value)
  visible.value = false
  selectedMetric.value = null
}

// 对话框打开时自动加载数据
const handleOpen = () => {
  handleSearch()
}

defineExpose({
  handleOpen
})
</script>

<style scoped>
.search-form {
  margin-bottom: 20px;
}
</style>
