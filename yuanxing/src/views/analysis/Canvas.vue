<template>
  <div class="canvas">
    <el-card shadow="hover" class="canvas-card">
      <template #header>
        <div class="card-header">
          <span>自定义分析画布</span>
          <el-space>
            <el-button @click="handleAddChart">
              <el-icon><Plus /></el-icon>
              添加图表
            </el-button>
            <el-button type="primary" @click="handleSave">
              <el-icon><Document /></el-icon>
              保存画布
            </el-button>
          </el-space>
        </div>
      </template>

      <div class="canvas-container">
        <div class="canvas-toolbar">
          <el-space>
            <el-select v-model="chartType" placeholder="图表类型" style="width: 120px" @change="handleAddChart">
              <el-option label="折线图" value="line" />
              <el-option label="柱状图" value="bar" />
              <el-option label="饼图" value="pie" />
              <el-option label="雷达图" value="radar" />
              <el-option label="仪表盘" value="gauge" />
            </el-select>
            <el-select v-model="dataSource" placeholder="数据源" style="width: 150px">
              <el-option label="财务数据" value="finance" />
              <el-option label="运营数据" value="operation" />
              <el-option label="风险数据" value="risk" />
            </el-select>
            <el-button @click="handleClear">清空画布</el-button>
          </el-space>
        </div>

        <div class="canvas-content">
          <div v-if="charts.length === 0" class="empty-canvas">
            <el-empty description="点击左侧工具栏添加图表开始分析">
              <el-button type="primary" @click="handleAddChart">添加图表</el-button>
            </el-empty>
          </div>
          <div v-else class="charts-grid">
            <div v-for="chart in charts" :key="chart.id" class="chart-item">
              <div class="chart-header">
                <span>{{ chart.title }}</span>
                <div>
                  <el-button link type="primary" size="small" @click="handleEditChart(chart)">
                    编辑
                  </el-button>
                  <el-button link type="danger" size="small" @click="handleDeleteChart(chart)">
                    删除
                  </el-button>
                </div>
              </div>
              <div :ref="`chart-${chart.id}`" class="chart-body"></div>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 图表编辑对话框 -->
    <el-dialog v-model="editVisible" title="编辑图表" width="600px">
      <el-form :model="chartForm" label-width="100px">
        <el-form-item label="图表标题">
          <el-input v-model="chartForm.title" />
        </el-form-item>
        <el-form-item label="图表类型">
          <el-select v-model="chartForm.type">
            <el-option label="折线图" value="line" />
            <el-option label="柱状图" value="bar" />
            <el-option label="饼图" value="pie" />
          </el-select>
        </el-form-item>
        <el-form-item label="数据维度">
          <el-select v-model="chartForm.dimension" multiple>
            <el-option label="时间" value="time" />
            <el-option label="地区" value="region" />
            <el-option label="部门" value="department" />
          </el-select>
        </el-form-item>
        <el-form-item label="指标">
          <el-select v-model="chartForm.indicators" multiple>
            <el-option label="营业收入" value="revenue" />
            <el-option label="净利润" value="profit" />
            <el-option label="资产负债率" value="debt" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveChart">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

const chartType = ref('line')
const dataSource = ref('finance')
const editVisible = ref(false)
const charts = ref([])
const chartInstances = new Map()

const chartForm = ref({
  id: null,
  title: '',
  type: 'line',
  dimension: [],
  indicators: []
})

const handleAddChart = () => {
  const id = Date.now()
  charts.value.push({
    id,
    title: '新图表',
    type: chartType.value,
    dataSource: dataSource.value
  })
  nextTick(() => {
    initChart(id)
  })
}

const initChart = (id) => {
  const chartRef = document.querySelector(`[ref="chart-${id}"]`)
  if (!chartRef) return

  const chart = echarts.init(chartRef)
  chartInstances.set(id, chart)

  const option = {
    title: { text: '示例图表', left: 'center' },
    tooltip: { trigger: 'axis' },
    legend: { bottom: 10 },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '数据系列1',
        type: 'line',
        data: [120, 200, 150, 80, 70, 110],
        smooth: true
      }
    ]
  }
  chart.setOption(option)
}

const handleEditChart = (chart) => {
  chartForm.value = { ...chart }
  editVisible.value = true
}

const handleSaveChart = () => {
  const index = charts.value.findIndex((c) => c.id === chartForm.value.id)
  charts.value[index] = { ...chartForm.value }
  editVisible.value = false
  ElMessage.success('图表已更新')
}

const handleDeleteChart = (chart) => {
  ElMessageBox.confirm('确定要删除此图表吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = charts.value.findIndex((c) => c.id === chart.id)
    charts.value.splice(index, 1)
    chartInstances.get(chart.id)?.dispose()
    chartInstances.delete(chart.id)
    ElMessage.success('图表已删除')
  })
}

const handleClear = () => {
  ElMessageBox.confirm('确定要清空画布吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    chartInstances.forEach((chart) => chart.dispose())
    chartInstances.clear()
    charts.value = []
    ElMessage.success('画布已清空')
  })
}

const handleSave = () => {
  ElMessage.success('画布已保存')
}

const handleResize = () => {
  chartInstances.forEach((chart) => chart.resize())
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  chartInstances.forEach((chart) => chart.dispose())
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.canvas {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .canvas-container {
    .canvas-toolbar {
      padding: 12px;
      background: #f5f7fa;
      border-radius: 4px;
      margin-bottom: 16px;
    }

    .canvas-content {
      min-height: 600px;
      background: #fafafa;
      border-radius: 4px;
      padding: 16px;

      .empty-canvas {
        display: flex;
        align-items: center;
        justify-content: center;
        height: 100%;
        min-height: 500px;
      }

      .charts-grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(450px, 1fr));
        gap: 16px;

        .chart-item {
          background: #fff;
          border: 1px solid #e4e7ed;
          border-radius: 8px;
          overflow: hidden;

          .chart-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 12px 16px;
            background: #f5f7fa;
            border-bottom: 1px solid #e4e7ed;
          }

          .chart-body {
            height: 350px;
            padding: 16px;
          }
        }
      }
    }
  }
}
</style>
