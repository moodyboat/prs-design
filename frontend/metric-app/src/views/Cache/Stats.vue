<template>
  <div class="cache-stats-container">
    <el-card class="header-card">
      <template #header>
        <div class="card-header">
          <span class="title">缓存统计监控</span>
          <div>
            <el-button type="primary" @click="loadCacheStats" :loading="loading">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
            <el-button type="warning" @click="handleClearAll">
              <el-icon><Delete /></el-icon>
              清除所有缓存
            </el-button>
          </div>
        </div>
      </template>

      <!-- 健康评分 -->
      <div v-if="cacheStats" class="health-score">
        <el-progress
          type="circle"
          :percentage="cacheStats.healthScore"
          :color="getHealthColor(cacheStats.healthScore)"
          :width="150"
        >
          <template #default="{ percentage }">
            <span class="score-text">{{ percentage }}分</span>
            <span class="score-label">健康评分</span>
          </template>
        </el-progress>
        <div class="score-tips">
          <el-tag :type="getHealthTagType(cacheStats.healthScore)" size="large">
            {{ getHealthStatus(cacheStats.healthScore) }}
          </el-tag>
          <div class="update-time">更新时间: {{ cacheStats.timestamp }}</div>
        </div>
      </div>
    </el-card>

    <!-- Caffeine缓存统计 -->
    <el-card v-if="cacheStats?.caffeineStats" class="caffeine-card" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span class="title">Caffeine本地缓存</span>
          <el-tag type="success">已连接</el-tag>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">缓存大小</div>
            <div class="stat-value">
              {{ cacheStats.caffeineStats.currentSize }} /
              {{ cacheStats.caffeineStats.maximumSize }}
            </div>
            <el-progress
              :percentage="getCaffeineUsageRate()"
              :stroke-width="10"
            />
          </div>
        </el-col>

        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">命中率</div>
            <div class="stat-value">
              {{ (cacheStats.caffeineStats.hitRate * 100).toFixed(2) }}%
            </div>
            <el-progress
              :percentage="cacheStats.caffeineStats.hitRate * 100"
              :color="getHitRateColor(cacheStats.caffeineStats.hitRate)"
              :stroke-width="10"
            />
          </div>
        </el-col>

        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">命中/未命中</div>
            <div class="stat-value">
              {{ formatNumber(cacheStats.caffeineStats.hitCount) }} /
              {{ formatNumber(cacheStats.caffeineStats.missCount) }}
            </div>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">加载次数</div>
            <div class="stat-value">
              {{ formatNumber(cacheStats.caffeineStats.loadCount) }}
            </div>
            <div class="stat-sub">
              失败: {{ cacheStats.caffeineStats.loadFailureCount }}
            </div>
          </div>
        </el-col>
      </el-row>

      <el-divider />

      <el-descriptions :column="3" border>
        <el-descriptions-item label="驱逐次数">
          {{ formatNumber(cacheStats.caffeineStats.evictionCount) }}
        </el-descriptions-item>
        <el-descriptions-item label="总加载耗时">
          {{ cacheStats.caffeineStats.totalLoadTime }} ms
        </el-descriptions-item>
        <el-descriptions-item label="缓存名称">
          {{ cacheStats.caffeineStats.cacheName }}
        </el-descriptions-item>
      </el-descriptions>

      <div style="margin-top: 20px">
        <el-button type="warning" @click="handleClearCaffeine" :loading="clearing">
          清除Caffeine缓存
        </el-button>
      </div>
    </el-card>

    <!-- Redis缓存统计 -->
    <el-card v-if="cacheStats?.redisStats" class="redis-card" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span class="title">Redis分布式缓存</span>
          <el-tag :type="cacheStats.redisStats.connected ? 'success' : 'danger'">
            {{ cacheStats.redisStats.connected ? '已连接' : '未连接' }}
          </el-tag>
        </div>
      </template>

      <el-row :gutter="20" v-if="cacheStats.redisStats.connected">
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">内存使用</div>
            <div class="stat-value">
              {{ formatBytes(cacheStats.redisStats.usedMemory) }}
            </div>
            <div class="stat-sub">
              峰值: {{ formatBytes(cacheStats.redisStats.usedMemoryPeak) }}
            </div>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">键总数</div>
            <div class="stat-value">
              {{ formatNumber(cacheStats.redisStats.totalKeys) }}
            </div>
            <div class="stat-sub">
              过期: {{ cacheStats.redisStats.expiredKeys }}
            </div>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">命中率</div>
            <div class="stat-value">
              {{ ((cacheStats.redisStats.keyspaceHits || 0) * 100).toFixed(2) }}%
            </div>
            <div class="stat-sub">
              未命中: {{ formatNumber(cacheStats.redisStats.keyspaceMisses) }}
            </div>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">每秒命令数</div>
            <div class="stat-value">
              {{ cacheStats.redisStats.instantaneousOpsPerSec?.toFixed(2) || '0.00' }}
            </div>
          </div>
        </el-col>
      </el-row>

      <el-alert
        v-else
        title="Redis未连接"
        type="error"
        description="无法连接到Redis服务器，请检查Redis服务是否启动"
        :closable="false"
        show-icon
      />

      <el-divider v-if="cacheStats.redisStats.connected" />

      <el-descriptions v-if="cacheStats.redisStats.connected" :column="3" border>
        <el-descriptions-item label="主机">
          {{ cacheStats.redisStats.host }}:{{ cacheStats.redisStats.port }}
        </el-descriptions-item>
        <el-descriptions-item label="数据库">
          {{ cacheStats.redisStats.database }}
        </el-descriptions-item>
        <el-descriptions-item label="平均存活时间">
          {{ cacheStats.redisStats.avgTtl }}秒
        </el-descriptions-item>
      </el-descriptions>

      <div v-if="cacheStats.redisStats.connected" style="margin-top: 20px">
        <el-button type="danger" @click="handleClearRedis" :loading="clearing">
          清除Redis缓存
        </el-button>
      </div>
    </el-card>

    <!-- 性能建议 -->
    <el-card v-if="cacheStats" style="margin-top: 20px">
      <template #header>
        <span class="title">性能建议</span>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="(tip, index) in getPerformanceTips()"
          :key="index"
          :type="tip.type"
          placement="top"
        >
          <el-card>
            <h4>{{ tip.title }}</h4>
            <p>{{ tip.message }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Delete } from '@element-plus/icons-vue'
import { getCacheStats, clearCaffeineCache, clearRedisCache, clearAllCache } from '@/api/cache'

const loading = ref(false)
const clearing = ref(false)
const cacheStats = ref(null)
let refreshTimer = null

const loadCacheStats = async () => {
  loading.value = true
  try {
    const res = await getCacheStats()
    cacheStats.value = res.data
  } catch (error) {
    ElMessage.error('加载缓存统计失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const handleClearCaffeine = async () => {
  try {
    await ElMessageBox.confirm('确定要清除Caffeine本地缓存吗？', '确认操作', {
      type: 'warning'
    })

    clearing.value = true
    await clearCaffeineCache()
    ElMessage.success('Caffeine缓存已清除')
    await loadCacheStats()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清除失败：' + (error.message || '未知错误'))
    }
  } finally {
    clearing.value = false
  }
}

const handleClearRedis = async () => {
  try {
    await ElMessageBox.confirm('确定要清除Redis缓存吗？这将删除所有缓存数据！', '确认操作', {
      type: 'warning',
      confirmButtonText: '确定清除',
      cancelButtonText: '取消'
    })

    clearing.value = true
    await clearRedisCache()
    ElMessage.success('Redis缓存已清除')
    await loadCacheStats()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清除失败：' + (error.message || '未知错误'))
    }
  } finally {
    clearing.value = false
  }
}

const handleClearAll = async () => {
  try {
    await ElMessageBox.confirm('确定要清除所有缓存（Caffeine + Redis）吗？', '确认操作', {
      type: 'warning',
      confirmButtonText: '确定清除',
      cancelButtonText: '取消'
    })

    clearing.value = true
    await clearAllCache()
    ElMessage.success('所有缓存已清除')
    await loadCacheStats()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清除失败：' + (error.message || '未知错误'))
    }
  } finally {
    clearing.value = false
  }
}

const getHealthColor = (score) => {
  if (score >= 90) return '#67C23A'
  if (score >= 70) return '#409EFF'
  if (score >= 50) return '#E6A23C'
  return '#F56C6C'
}

const getHealthTagType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 70) return ''
  if (score >= 50) return 'warning'
  return 'danger'
}

const getHealthStatus = (score) => {
  if (score >= 90) return '优秀'
  if (score >= 70) return '良好'
  if (score >= 50) return '一般'
  return '较差'
}

const getHitRateColor = (rate) => {
  if (rate >= 0.8) return '#67C23A'
  if (rate >= 0.6) return '#409EFF'
  if (rate >= 0.4) return '#E6A23C'
  return '#F56C6C'
}

const getCaffeineUsageRate = () => {
  if (!cacheStats.value?.caffeineStats) return 0
  const { currentSize, maximumSize } = cacheStats.value.caffeineStats
  return maximumSize > 0 ? (currentSize / maximumSize) * 100 : 0
}

const formatNumber = (num) => {
  if (num === null || num === undefined) return '0'
  return num.toLocaleString()
}

const formatBytes = (bytes) => {
  if (bytes === null || bytes === undefined) return '0 B'
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i]
}

const getPerformanceTips = () => {
  const tips = []

  if (!cacheStats.value) return tips

  const { caffeineStats, redisStats, healthScore } = cacheStats.value

  // Caffeine缓存建议
  if (caffeineStats) {
    if (caffeineStats.hitRate < 0.6) {
      tips.push({
        type: 'warning',
        title: 'Caffeine命中率偏低',
        message: `当前命中率为${(caffeineStats.hitRate * 100).toFixed(2)}%，建议检查缓存配置或考虑增加缓存大小`
      })
    }

    const usageRate = caffeineStats.currentSize / caffeineStats.maximumSize
    if (usageRate > 0.9) {
      tips.push({
        type: 'warning',
        title: 'Caffeine缓存接近满载',
        message: `当前使用率为${(usageRate * 100).toFixed(2)}%，建议增加maximumSize配置`
      })
    }

    if (caffeineStats.evictionCount > 1000) {
      tips.push({
        type: 'info',
        title: '缓存驱逐次数较多',
        message: `已驱逐${formatNumber(caffeineStats.evictionCount)}次，考虑延长过期时间或增加缓存大小`
      })
    }
  }

  // Redis缓存建议
  if (redisStats && redisStats.connected) {
    if (redisStats.keyspaceHits < 0.6) {
      tips.push({
        type: 'warning',
        title: 'Redis命中率偏低',
        message: `当前命中率为${((redisStats.keyspaceHits || 0) * 100).toFixed(2)}%，建议优化缓存策略`
      })
    }
  }

  // 健康评分建议
  if (healthScore < 70) {
    tips.push({
      type: 'error',
      title: '整体健康评分较低',
      message: `当前评分为${healthScore}分，建议检查缓存配置和应用使用情况`
    })
  } else if (healthScore >= 90) {
    tips.push({
      type: 'success',
      title: '缓存状态良好',
      message: '当前缓存系统运行健康，各项指标表现优秀'
    })
  }

  if (tips.length === 0) {
    tips.push({
      type: 'success',
      title: '缓存状态正常',
      message: '当前缓存系统运行正常，无明显问题'
    })
  }

  return tips
}

onMounted(() => {
  loadCacheStats()
  // 自动刷新（每30秒）
  refreshTimer = setInterval(() => {
    loadCacheStats()
  }, 30000)
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style scoped lang="scss">
.cache-stats-container {
  padding: 20px;

  .header-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .title {
        font-size: 18px;
        font-weight: bold;
      }
    }

    .health-score {
      display: flex;
      align-items: center;
      gap: 40px;
      padding: 20px;
      background: #f5f7fa;
      border-radius: 8px;

      .score-text {
        display: block;
        font-size: 32px;
        font-weight: bold;
        color: #303133;
      }

      .score-label {
        display: block;
        font-size: 14px;
        color: #909399;
        margin-top: 5px;
      }

      .score-tips {
        flex: 1;

        .update-time {
          margin-top: 15px;
          font-size: 12px;
          color: #909399;
        }
      }
    }
  }

  .caffeine-card,
  .redis-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .title {
        font-size: 16px;
        font-weight: bold;
      }
    }

    .stat-item {
      padding: 15px;
      background: #f5f7fa;
      border-radius: 8px;
      text-align: center;

      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-bottom: 10px;
      }

      .stat-value {
        font-size: 20px;
        font-weight: bold;
        color: #303133;
        margin-bottom: 10px;
      }

      .stat-sub {
        font-size: 12px;
        color: #909399;
        margin-top: 5px;
      }
    }
  }

  .title {
    font-size: 16px;
    font-weight: bold;
  }
}
</style>
