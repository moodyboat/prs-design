<template>
  <div class="style-config-test">
    <h1>🎨 样式配置管理</h1>
    <p class="subtitle">现代化配色方案已应用</p>

    <div class="color-preview">
      <h3>当前品牌配色</h3>
      <div class="color-grid">
        <div class="color-item">
          <div class="color-box primary"></div>
          <span>主色</span>
          <code>#6366f1</code>
        </div>
        <div class="color-item">
          <div class="color-box success"></div>
          <span>成功色</span>
          <code>#10b981</code>
        </div>
        <div class="color-item">
          <div class="color-box warning"></div>
          <span>警告色</span>
          <code>#f59e0b</code>
        </div>
        <div class="color-item">
          <div class="color-box danger"></div>
          <span>危险色</span>
          <code>#ef4444</code>
        </div>
        <div class="color-item">
          <div class="color-box info"></div>
          <span>信息色</span>
          <code>#64748b</code>
        </div>
      </div>
    </div>

    <div class="button-preview">
      <h3>按钮样式预览</h3>
      <div class="button-group">
        <el-button type="primary">主要按钮</el-button>
        <el-button type="success">成功按钮</el-button>
        <el-button type="warning">警告按钮</el-button>
        <el-button type="danger">危险按钮</el-button>
        <el-button type="info">信息按钮</el-button>
      </div>
    </div>

    <div class="config-list">
      <h3>配置功能</h3>
      <el-card>
        <p>✅ 配色已更新为现代化方案</p>
        <p>📍 访问完整管理页面： <el-link href="#/style-config" type="primary">/style-config</el-link></p>
        <p>🔧 或直接在下方修改颜色</p>

        <el-divider></el-divider>

        <div class="color-picker-section">
          <h4>快速调整主色</h4>
          <el-color-picker v-model="primaryColor" show-alpha @change="handleColorChange" />
          <el-input v-model="primaryColor" placeholder="选择或输入颜色">
            <template #append>
              <el-button @click="applyColor">应用</el-button>
            </template>
          </el-input>
          <p class="hint">当前颜色: <code>{{ primaryColor }}</code></p>
        </div>
      </el-card>
    </div>

    <div class="info-section">
      <h3>🎨 新配色特点</h3>
      <ul class="feature-list">
        <li>✨ <strong>靛蓝色主调</strong> - 比纯蓝更柔和、更专业</li>
        <li>💚 <strong>翡翠绿成功色</strong> - 更鲜艳、更自然</li>
        <li>🟠 <strong>琥珀警告色</strong> - 更醒目、更温暖</li>
        <li>❤️ <strong>鲜红危险色</strong> - 更强烈、更清晰</li>
        <li>🔷 <strong>石板灰信息色</strong> - 更现代的中性色</li>
        <li>🔵 <strong>8px按钮圆角</strong> - 更圆润、更友好</li>
        <li>🟪 <strong>12px卡片圆角</strong> - 更柔和、更现代</li>
      </ul>
    </div>

    <div class="action-section">
      <h3>快捷操作</h3>
      <div class="action-buttons">
        <el-button type="success" @click="goToFullPage">
          <el-icon><Setting /></el-icon>
          打开完整管理页面
        </el-button>
        <el-button type="warning" @click="resetToOriginal">
          <el-icon><RefreshLeft /></el-icon>
          恢复原始配色
        </el-button>
        <el-button @click="applyModern">
          <el-icon><Check /></el-icon>
          应用现代化配色
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Setting, RefreshLeft, Check } from '@element-plus/icons-vue'

const router = useRouter()
const primaryColor = ref('#6366f1')

const handleColorChange = () => {
  console.log('颜色已选择:', primaryColor.value)
}

const applyColor = () => {
  const root = document.documentElement
  root.style.setProperty('--el-color-primary', primaryColor.value)
  ElMessage.success(`主色已应用: ${primaryColor.value}`)
}

const goToFullPage = () => {
  router.push('/style-config')
}

const resetToOriginal = () => {
  // 恢复原始配色
  const colors = {
    '--el-color-primary': '#409EFF',
    '--el-color-success': '#67C23A',
    '--el-color-warning': '#E6A23C',
    '--el-color-danger': '#F56C6C',
    '--el-color-info': '#909399'
  }

  const root = document.documentElement
  Object.entries(colors).forEach(([key, value]) => {
    root.style.setProperty(key, value)
  })

  primaryColor.value = '#409EFF'
  ElMessage.success('已恢复原始配色')
}

const applyModern = () => {
  // 应用现代化配色
  const colors = {
    '--el-color-primary': '#6366f1',
    '--el-color-success': '#10b981',
    '--el-color-warning': '#f59e0b',
    '--el-color-danger': '#ef4444',
    '--el-color-info': '#64748b'
  }

  const root = document.documentElement
  Object.entries(colors).forEach(([key, value]) => {
    root.style.setProperty(key, value)
  })

  primaryColor.value = '#6366f1'
  ElMessage.success('现代化配色已应用')
}

onMounted(() => {
  console.log('样式配置测试页面已加载')
  // 应用当前的现代化配色
  applyModern()
})
</script>

<style scoped>
.style-config-test {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

h1 {
  font-size: 32px;
  margin-bottom: 10px;
  color: var(--el-color-primary);
}

.subtitle {
  font-size: 18px;
  color: var(--el-text-color-secondary);
  margin-bottom: 40px;
}

.color-preview {
  margin-bottom: 40px;
}

.color-preview h3 {
  margin-bottom: 20px;
  font-size: 20px;
}

.color-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.color-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  border: 1px solid var(--el-border-color);
  border-radius: 12px;
  background: var(--el-fill-color-blank);
  transition: all 0.3s;
}

.color-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.color-box {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  margin-bottom: 12px;
  border: 1px solid rgba(0,0,0,0.1);
}

.color-box.primary {
  background-color: var(--el-color-primary);
}

.color-box.success {
  background-color: var(--el-color-success);
}

.color-box.warning {
  background-color: var(--el-color-warning);
}

.color-box.danger {
  background-color: var(--el-color-danger);
}

.color-box.info {
  background-color: var(--el-color-info);
}

.color-item span {
  font-weight: 500;
  margin-bottom: 4px;
}

.color-item code {
  background: var(--el-fill-color-light);
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  color: var(--el-color-danger);
}

.button-preview {
  margin-bottom: 40px;
}

.button-preview h3 {
  margin-bottom: 20px;
  font-size: 20px;
}

.button-group {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.config-list {
  margin-bottom: 40px;
}

.config-list h3 {
  margin-bottom: 20px;
  font-size: 20px;
}

.color-picker-section {
  max-width: 400px;
}

.color-picker-section h4 {
  margin-bottom: 16px;
}

.hint {
  margin-top: 12px;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.info-section {
  margin-bottom: 40px;
  padding: 20px;
  background: var(--el-fill-color-light);
  border-radius: 12px;
}

.info-section h3 {
  margin-bottom: 16px;
  font-size: 20px;
}

.feature-list {
  list-style: none;
  padding: 0;
}

.feature-list li {
  padding: 8px 0;
  font-size: 16px;
  line-height: 1.6;
}

.action-section h3 {
  margin-bottom: 16px;
  font-size: 20px;
}

.action-buttons {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
</style>
