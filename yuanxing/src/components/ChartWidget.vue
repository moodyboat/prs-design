<template>
  <div class="chart-widget">
    <el-card shadow="hover">
      <template #header v-if="config.title">
        <div class="widget-header">
          <span class="widget-title">{{ config.title }}</span>
          <div class="header-actions" v-if="showActions">
            <el-button link size="small" @click="handleRefresh">
              <el-icon><Refresh /></el-icon>
            </el-button>
            <el-button link size="small" @click="handleFullscreen">
              <el-icon><FullScreen /></el-icon>
            </el-button>
            <el-dropdown @command="handleMoreAction">
              <el-icon class="more-icon"><MoreFilled /></el-icon>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="refresh">刷新</el-dropdown-item>
                  <el-dropdown-item command="drillDown" v-if="config.enableDrillDown">下钻分析</el-dropdown-item>
                  <el-dropdown-item command="export">导出图表</el-dropdown-item>
                  <el-dropdown-item command="config">配置</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </template>
      <div :ref="chartRef" class="chart-container" :style="{ height: height }"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Refresh, FullScreen, MoreFilled } from '@element-plus/icons-vue'

const props = defineProps({
  config: {
    type: Object,
    required: true,
    default: () => ({
      title: '',
      option: {},
      enableDrillDown: false,
      data: null
    })
  },
  height: {
    type: String,
    default: '350px'
  },
  showActions: {
    type: Boolean,
    default: true
  },
  autoResize: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['chart-click', 'drill-down', 'refresh', 'export'])

const chartRef = ref()
let chart = null

// 初始化图表
const initChart = () => {
  if (!chartRef.value) return

  try {
    // 如果已有实例，先销毁
    if (chart) {
      chart.dispose()
    }

    chart = echarts.init(chartRef.value)
    chart.setOption(props.config.option)

    // 点击事件
    if (props.config.onClick) {
      chart.off('click') // 移除之前的监听器
      chart.on('click', (params) => {
        emit('chart-click', params)
        props.config.onClick(params)
      })
    }
  } catch (error) {
    console.error('图表初始化失败:', error)
    ElMessage.error('图表初始化失败')
  }
}

// 刷新图表
const handleRefresh = () => {
  emit('refresh')
  if (chart) {
    chart.setOption(props.config.option, true)
  }
}

// 全屏显示
const handleFullscreen = () => {
  // 实现全屏逻辑
  ElMessage.info('全屏功能开发中')
}

// 更多操作
const handleMoreAction = (command) => {
  switch (command) {
    case 'refresh':
      handleRefresh()
      break
    case 'drillDown':
      emit('drill-down', props.config)
      break
    case 'export':
      handleExport()
      break
    case 'config':
      ElMessage.info('配置功能开发中')
      break
  }
}

// 导出图表
const handleExport = () => {
  if (!chart) return

  const url = chart.getDataURL({
    type: 'png',
    pixelRatio: 2,
    backgroundColor: '#fff'
  })

  const link = document.createElement('a')
  link.href = url
  link.download = `${props.config.title || 'chart'}.png`
  link.click()

  emit('export', url)
  ElMessage.success('图表导出成功')
}

// 调整大小
const resize = () => {
  if (chart) {
    chart.resize()
  }
}

// 监听配置变化
watch(() => props.config, (newConfig) => {
  if (chart && newConfig.option) {
    chart.setOption(newConfig.option, true)
  }
}, { deep: true })

onMounted(() => {
  nextTick(() => {
    initChart()
    if (props.autoResize) {
      window.addEventListener('resize', resize)
    }
  })
})

onUnmounted(() => {
  if (chart) {
    chart.dispose()
    chart = null
  }
  if (props.autoResize) {
    window.removeEventListener('resize', resize)
  }
})

// 暴露方法
defineExpose({
  refresh: handleRefresh,
  resize,
  getChart: () => chart,
  getInstance: () => chart
})
</script>

<style scoped lang="scss">
.chart-widget {
  width: 100%;
  height: 100%;

  .widget-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .widget-title {
      font-size: 16px;
      font-weight: 600;
      color: #333;
    }

    .header-actions {
      display: flex;
      align-items: center;
      gap: 8px;

      .more-icon {
        cursor: pointer;
        color: #999;
        font-size: 18px;

        &:hover {
          color: #409EFF;
        }
      }
    }
  }

  .chart-container {
    width: 100%;
    min-height: 300px;
  }
}
</style>
