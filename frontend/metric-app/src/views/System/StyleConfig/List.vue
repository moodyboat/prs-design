<template>
  <div class="style-config-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <el-button :icon="ArrowLeft" @click="goBack" class="back-button">返回</el-button>
        <h2 class="page-title">
          <el-icon><Setting /></el-icon>
          样式配置管理
        </h2>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Download" @click="handleExport">导出配置</el-button>
        <el-upload
          :show-file-list="false"
          :before-upload="handleImport"
          accept=".json"
          style="margin-left: 10px"
        >
          <el-button type="success" :icon="Upload">导入配置</el-button>
        </el-upload>
        <el-button type="warning" :icon="RefreshLeft" @click="handleReset" style="margin-left: 10px">重置</el-button>
      </div>
    </div>

    <!-- 主体内容 -->
    <div class="style-config-content">
      <!-- 快速选择标签页 -->
      <div class="quick-tabs">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane
            v-for="category in categories"
            :key="category.key"
            :label="category.label"
            :name="category.key"
          >
            <div class="config-grid">
              <!-- 配置卡片 -->
              <div
                v-for="group in filteredGroups"
                :key="group.groupCode"
                class="config-card"
                :class="{ active: currentGroup?.groupCode === group.groupCode }"
                @click="handleGroupClick(group)"
              >
                <div class="card-header">
                  <el-icon><component :is="group.icon" /></el-icon>
                  <span class="group-name">{{ group.groupName }}</span>
                  <el-badge :value="getGroupConfigCount(group.groupCode)" class="config-count" />
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 配置表单区域 -->
      <div v-if="currentGroup" class="config-form-area">
        <el-card shadow="never">
          <template #header>
            <div class="form-header">
              <div class="header-left">
                <el-icon class="header-icon"><component :is="currentGroup.icon" /></el-icon>
                <span class="header-title">{{ currentGroup.groupName }}</span>
                <el-tag size="small" type="info">{{ currentConfigs.length }} 项配置</el-tag>
              </div>
              <div class="header-actions">
                <el-button type="primary" :icon="Check" @click="handleSave" :disabled="!hasChanges">
                  保存更改
                </el-button>
              </div>
            </div>
          </template>

          <!-- 配置表单 -->
          <div v-if="currentConfigs.length > 0" class="config-form">
            <el-form :model="formData" label-width="150px" label-position="left">
              <el-form-item
                v-for="config in currentConfigs"
                :key="config.itemCode"
                :label="config.itemName"
                :required="config.isRequired === 1"
              >
                <!-- 颜色选择器 -->
                <div v-if="config.inputType === 'color-picker'" class="color-picker-wrapper">
                  <el-color-picker
                    v-model="formData[config.itemCode]"
                    show-alpha
                    :predefine="predefineColors"
                    @change="handleValueChange(config.itemCode)"
                  />
                  <el-input
                    v-model="formData[config.itemCode]"
                    placeholder="请输入颜色值"
                    class="color-input"
                    @input="handleValueChange(config.itemCode)"
                  >
                    <template #append>
                      <el-button @click="copyToClipboard(formData[config.itemCode])">
                        <el-icon><DocumentCopy /></el-icon>
                      </el-button>
                    </template>
                  </el-input>
                  <div class="default-value-hint">
                    默认值: <code>{{ config.defaultValue }}</code>
                  </div>
                </div>

                <!-- 文本输入 -->
                <div v-else-if="config.inputType === 'text'" class="text-input-wrapper">
                  <el-input
                    v-model="formData[config.itemCode]"
                    :placeholder="`请输入${config.itemName}`"
                    @input="handleValueChange(config.itemCode)"
                  >
                    <template #append>
                      <el-button @click="copyToClipboard(formData[config.itemCode])">
                        <el-icon><DocumentCopy /></el-icon>
                      </el-button>
                    </template>
                  </el-input>
                  <div class="default-value-hint">
                    默认值: <code>{{ config.defaultValue }}</code>
                  </div>
                </div>

                <!-- 下拉选择 -->
                <div v-else-if="config.inputType === 'select'" class="select-wrapper">
                  <el-select
                    v-model="formData[config.itemCode]"
                    :placeholder="`请选择${config.itemName}`"
                    @change="handleValueChange(config.itemCode)"
                  >
                    <el-option
                      v-for="option in getValueOptions(config.valueOptions)"
                      :key="option.value"
                      :label="option.label"
                      :value="option.value"
                    />
                  </el-select>
                  <div class="default-value-hint">
                    默认值: <code>{{ config.defaultValue }}</code>
                  </div>
                </div>

                <!-- 描述信息 -->
                <div v-if="config.description" class="config-description">
                  <el-text type="info" size="small">
                    <el-icon><InfoFilled /></el-icon>
                    {{ config.description }}
                  </el-text>
                </div>
              </el-form-item>
            </el-form>
          </div>

          <!-- 空状态 -->
          <el-empty
            v-else
            description="请选择左侧分组查看配置"
            :image-size="120"
          />
        </el-card>

        <!-- 实时预览区域 -->
        <div class="preview-section">
          <el-card shadow="never">
            <template #header>
              <span class="card-title">组件预览</span>
            </template>
            <StylePreview v-if="currentGroup" :group-code="currentGroup.groupCode" />
            <el-empty v-else description="选择分组后查看预览" :image-size="80" />
          </el-card>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Setting, Download, Upload, RefreshLeft, View, Close, Check,
  DocumentCopy, InfoFilled, ArrowLeft
} from '@element-plus/icons-vue'
import { useStyleConfig } from '@/composables/useStyleConfig'
import StylePreview from './Preview.vue'

// 路由
const router = useRouter()

// 样式配置composable
const {
  configs,
  groups,
  loading,
  loadStyleConfig,
  batchUpdateConfigValues,
  resetStyle,
  exportConfigs,
  importConfigs,
  previewStyle,
  cancelPreview,
  getGroupConfigs
} = useStyleConfig({ autoLoad: true })

// 状态
const currentGroup = ref(null)
const previewMode = ref(false)
const formData = ref({})
const originalValues = ref({})
const hasChanges = computed(() => {
  return Object.keys(formData.value).some(key => {
    return formData.value[key] !== originalValues.value[key]
  })
})

// 当前分组的配置
const currentConfigs = computed(() => {
  if (!currentGroup.value) return []
  return getGroupConfigs(currentGroup.value.groupCode)
})

// 分组树形数据
const groupTreeData = computed(() => {
  const categoryMap = {
    global: { label: '全局样式', icon: 'Setting', children: [] },
    component: { label: '组件样式', icon: 'Grid', children: [] }
  }

  groups.value.forEach(group => {
    const category = categoryMap[group.groupCategory]
    if (category) {
      const groupConfigs = getGroupConfigs(group.groupCode)
      category.children.push({
        id: group.groupCode,
        label: group.groupName,
        groupCode: group.groupCode,
        groupName: group.groupName,
        groupCategory: group.groupCategory,
        count: groupConfigs.length,
        icon: group.groupCategory === 'global' ? 'Setting' : 'Grid',
        children: []
      })
    }
  })

  return Object.entries(categoryMap).map(([key, value]) => ({
    id: key,
    label: value.label,
    icon: value.icon,
    children: value.children
  })).filter(item => item.children.length > 0)
})

// 分类和分组
const categories = ref([
  { key: 'all', label: '全部配置' },
  { key: 'sidebar', label: '侧边栏样式' },
  { key: 'header', label: '顶部导航' },
  { key: 'button', label: '按钮样式' },
  { key: 'table', label: '表格样式' },
  { key: 'form', label: '表单样式' }
])

const activeTab = ref('sidebar')

const filteredGroups = computed(() => {
  if (activeTab.value === 'all') {
    return groups.value
  }
  return groups.value.filter(g => g.groupCode.includes(activeTab.value) || g.groupCode.toLowerCase().includes(activeTab.value))
})

// 自动选中侧边栏分组
watch(
  () => groups.value,
  (newGroups) => {
    if (newGroups.length > 0 && !currentGroup.value) {
      const sidebarGroup = newGroups.find(g => g.groupCode === 'sidebar')
      if (sidebarGroup) {
        currentGroup.value = sidebarGroup
        loadFormData()
      }
    }
  },
  { immediate: true }
)

const treeProps = {
  children: 'children',
  label: 'label'
}

// 预定义颜色
const predefineColors = ref([
  '#409EFF',
  '#67C23A',
  '#E6A23C',
  '#F56C6C',
  '#909399',
  '#ffffff',
  '#000000',
  '#303133',
  '#606266',
  '#909399',
  '#C0C4CC',
  '#DCDFE6',
  '#E4E7ED',
  '#EBEEF5',
  '#F2F6FC'
])

// 方法
const goBack = () => {
  router.back()
}

const handleTabChange = (tabName) => {
  // 切换标签时，自动选中该分类的第一个分组
  const matchingGroups = groups.value.filter(g =>
    g.groupCode.includes(tabName) || g.groupCode.toLowerCase().includes(tabName)
  )
  if (matchingGroups.length > 0) {
    currentGroup.value = matchingGroups[0]
    loadFormData()
  }
}

const getGroupConfigCount = (groupCode) => {
  return getGroupConfigs(groupCode).length
}

const handleGroupClick = (data) => {
  if (data.groupCode) {
    currentGroup.value = data
    loadFormData()
  }
}

const loadFormData = () => {
  if (!currentGroup.value) return

  formData.value = {}
  originalValues.value = {}

  currentConfigs.value.forEach(config => {
    formData.value[config.itemCode] = config.configValue
    originalValues.value[config.itemCode] = config.configValue
  })
}

const handleValueChange = (itemCode) => {
  // 值变化时标记有修改
  console.log('[StyleConfig] 值变化:', itemCode, formData.value[itemCode])
}

const handlePreview = async () => {
  try {
    const tempValues = {}
    Object.keys(formData.value).forEach(key => {
      if (formData.value[key] !== originalValues.value[key]) {
        tempValues[key] = formData.value[key]
      }
    })

    if (Object.keys(tempValues).length === 0) {
      ElMessage.warning('没有修改的值可以预览')
      return
    }

    const success = await previewStyle(tempValues)
    if (success) {
      previewMode.value = true
    }
  } catch (err) {
    console.error('[StyleConfig] 预览失败:', err)
  }
}

const handleCancelPreview = () => {
  cancelPreview()
  previewMode.value = false
}

const handleSave = async () => {
  try {
    if (!hasChanges.value) {
      ElMessage.info('没有修改需要保存')
      return
    }

    const updates = []
    Object.keys(formData.value).forEach(itemCode => {
      if (formData.value[itemCode] !== originalValues.value[itemCode]) {
        const config = currentConfigs.value.find(c => c.itemCode === itemCode)
        if (config) {
          updates.push({
            groupCode: config.groupCode,
            itemCode: config.itemCode,
            configValue: formData.value[itemCode]
          })
        }
      }
    })

    if (updates.length === 0) {
      ElMessage.info('没有修改需要保存')
      return
    }

    const success = await batchUpdateConfigValues(updates)
    if (success) {
      originalValues.value = { ...formData.value }
      ElMessage.success('配置保存成功')
    }
  } catch (err) {
    console.error('[StyleConfig] 保存失败:', err)
  }
}

const handleReset = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要重置为默认配置吗？此操作不可撤销。',
      '重置确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const success = await resetStyle()
    if (success) {
      loadFormData()
      ElMessage.success('已重置为默认配置')
    }
  } catch (err) {
    // 用户取消
  }
}

const handleExport = () => {
  try {
    exportConfigs()
  } catch (err) {
    console.error('[StyleConfig] 导出失败:', err)
  }
}

const handleImport = async (file) => {
  try {
    await ElMessageBox.confirm(
      '导入配置将覆盖当前配置，确定要继续吗？',
      '导入确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await importConfigs(file.raw)
    loadFormData()
    return false // 阻止默认上传行为
  } catch (err) {
    if (err !== 'cancel') {
      console.error('[StyleConfig] 导入失败:', err)
    }
    return false
  }
}

const copyToClipboard = async (text) => {
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制到剪贴板')
  } catch (err) {
    ElMessage.error('复制失败')
  }
}

const getValueOptions = (valueOptionsStr) => {
  try {
    if (!valueOptionsStr) return []
    return JSON.parse(valueOptionsStr)
  } catch (err) {
    console.error('[StyleConfig] 解析选项失败:', err)
    return []
  }
}

// 生命周期
onMounted(async () => {
  console.log('[StyleConfig] 组件已挂载')

  // 等待配置加载完成
  await loadStyleConfig()

  // 默认选择第一个分组
  if (groups.value.length > 0 && groupTreeData.value.length > 0) {
    const firstGroup = groupTreeData.value[0].children[0]
    if (firstGroup) {
      currentGroup.value = firstGroup
      loadFormData()
    }
  }
})
</script>

<style scoped lang="scss">
.style-config-container {
  padding: 20px;
  height: 100vh;
  overflow: hidden;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid var(--el-border-color);

  .header-content {
    display: flex;
    align-items: center;
    gap: 15px;

    .back-button {
      flex-shrink: 0;
    }

    .page-title {
      margin: 0;
      font-size: 20px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }

  .header-actions {
    display: flex;
    gap: 10px;
    align-items: center;
  }
}

.style-config-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
  height: calc(100vh - 120px);
}

.quick-tabs {
  flex-shrink: 0;

  .config-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 15px;
    padding: 20px 0;
  }

  .config-card {
    background: var(--bg-card, #ffffff);
    border: 2px solid var(--el-border-color);
    border-radius: 8px;
    padding: 15px;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      border-color: var(--el-color-primary);
      box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
      transform: translateY(-2px);
    }

    &.active {
      border-color: var(--el-color-primary);
      background-color: var(--el-color-primary-light-9);
      box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
    }

    .card-header {
      display: flex;
      align-items: center;
      gap: 10px;

      .group-name {
        flex: 1;
        font-weight: 600;
        font-size: 15px;
      }

      .config-count {
        margin-left: auto;
      }
    }
  }
}

.config-form-area {
  flex: 1;
  overflow-y: auto;

  .form-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-left {
      display: flex;
      align-items: center;
      gap: 12px;

      .header-icon {
        font-size: 24px;
        color: var(--el-color-primary);
      }

      .header-title {
        font-size: 18px;
        font-weight: 600;
      }
    }
  }
}

.config-form {
  padding: 20px 0;

  :deep(.el-form-item__label) {
    font-weight: 600;
    font-size: 15px;
  }

  :deep(.el-color-picker) {
    width: 100%;
  }

  .color-input-wrapper {
    display: flex;
    gap: 10px;
    align-items: center;

    .color-input {
      flex: 1;
    }

    .default-value-hint {
      font-size: 12px;
      color: var(--el-text-color-secondary);
      margin-top: 5px;

      code {
        background: var(--el-fill-color-light);
        padding: 2px 6px;
        border-radius: 4px;
        font-family: 'Courier New', monospace;
      }
    }
  }

  .text-input-wrapper {
    .default-value-hint {
      font-size: 12px;
      color: var(--el-text-color-secondary);
      margin-top: 5px;

      code {
        background: var(--el-fill-color-light);
        padding: 2px 6px;
        border-radius: 4px;
        font-family: 'Courier New', monospace;
      }
    }
  }

  .select-wrapper {
    width: 100%;

    .default-value-hint {
      font-size: 12px;
      color: var(--el-text-color-secondary);
      margin-top: 5px;

      code {
        background: var(--el-fill-color-light);
        padding: 2px 6px;
        border-radius: 4px;
        font-family: 'Courier New', monospace;
      }
    }
  }
}

.group-nav {
  width: 280px;
  flex-shrink: 0;
  border-right: 1px solid var(--el-border-color);
  padding-right: 20px;
}

.group-tree {
  background: transparent;

  :deep(.el-tree-node__content) {
    height: 40px;
    border-radius: 4px;

    &:hover {
      background-color: var(--el-fill-color-light);
    }
  }

  :deep(.is-current > .el-tree-node__content) {
    background-color: var(--el-color-primary-light-9);
    color: var(--el-color-primary);
  }
}

.custom-tree-node {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;

  .node-label {
    flex: 1;
  }

  .node-badge {
    margin-left: auto;
  }
}

.config-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
  overflow-y: auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .card-title {
    font-size: 16px;
    font-weight: 600;
  }

  .card-actions {
    display: flex;
    gap: 8px;
  }
}

.config-form {
  max-height: 400px;
  overflow-y: auto;
  padding-right: 10px;
}

.color-picker-wrapper,
.text-input-wrapper,
.select-wrapper {
  display: flex;
  flex-direction: column;
  gap: 8px;

  .el-input,
  .el-select {
    width: 100%;
  }
}

.color-input {
  width: 100%;
}

.default-value-hint {
  font-size: 12px;
  color: var(--el-text-color-secondary);

  code {
    background-color: var(--el-fill-color-light);
    padding: 2px 6px;
    border-radius: 3px;
    color: var(--el-color-danger);
  }
}

.config-description {
  margin-top: 4px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.preview-section {
  flex-shrink: 0;
}

.mb-4 {
  margin-bottom: 16px;
}

.flex {
  display: flex;

  &.items-center {
    align-items: center;
  }
}

.mr-2 {
  margin-right: 8px;
}

.text-large {
  font-size: 18px;
}

.font-600 {
  font-weight: 600;
}
</style>
