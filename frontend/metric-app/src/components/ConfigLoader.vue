<template>
  <div v-if="loading" class="config-loader">
    <div class="loading-content">
      <el-icon class="loading-icon" :size="40">
        <Loading />
      </el-icon>
      <p>正在加载系统配置...</p>
    </div>
  </div>
  <slot v-else></slot>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useConfigStore } from '@/stores/config'
import { Loading } from '@element-plus/icons-vue'

const configStore = useConfigStore()
const loading = ref(true)

onMounted(async () => {
  try {
    await configStore.loadConfigs()
  } catch (error) {
    console.error('配置加载失败:', error)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.config-loader {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  width: 100vw;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.loading-content {
  text-align: center;
  color: white;
}

.loading-icon {
  animation: rotate 2s linear infinite;
  margin-bottom: 20px;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.loading-content p {
  font-size: 16px;
  margin: 0;
}
</style>
