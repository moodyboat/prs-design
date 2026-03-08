/**
 * 样式配置组合式函数 (Composable)
 * <p>
 * 提供样式配置的加载、应用、更新等功能的统一接口
 * 支持实时预览、CSS变量应用、配置导入导出等
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-08
 *
 * @example
 * ```js
 * import { useStyleConfig } from '@/composables/useStyleConfig'
 *
 * export default {
 *   setup() {
 *     const {
 *       configs,
 *       loading,
 *       loadStyleConfig,
 *       updateConfigValue,
 *       previewStyle,
 *       resetStyle
 *     } = useStyleConfig()
 *
 *     onMounted(() => {
 *       loadStyleConfig()
 *     })
 *
 *     return { configs, loading, loadStyleConfig, updateConfigValue, previewStyle, resetStyle }
 *   }
 * }
 * ```
 */
import { ref, computed, onMounted } from 'vue'
import { useStyleConfigStore } from '@/stores/styleConfig'
import { previewStyleConfigs } from '@/api/styleConfig'
import { ElMessage } from 'element-plus'

/**
 * 使用样式配置
 *
 * @param {Object} options - 配置选项
 * @param {boolean} options.autoLoad - 是否自动加载，默认为 true
 * @param {Function} options.onLoadSuccess - 加载成功回调
 * @param {Function} options.onLoadError - 加载失败回调
 * @returns {Object} 样式配置相关的状态和方法
 */
export function useStyleConfig(options = {}) {
  const {
    autoLoad = true,
    onLoadSuccess,
    onLoadError
  } = options

  // Store
  const styleConfigStore = useStyleConfigStore()

  // 本地状态
  const loading = ref(false)
  const error = ref(null)
  const previewMode = ref(false)
  const tempConfigs = ref({})

  // 计算属性
  const configs = computed(() => styleConfigStore.configs)
  const groups = computed(() => styleConfigStore.groups)
  const cssVariables = computed(() => styleConfigStore.cssVariables)
  const loaded = computed(() => styleConfigStore.loaded)

  // 按分组组织配置
  const configsByGroup = computed(() => {
    const grouped = {}
    configs.value.forEach(config => {
      if (!grouped[config.groupCode]) {
        grouped[config.groupCode] = []
      }
      grouped[config.groupCode].push(config)
    })
    return grouped
  })

  // 全局配置
  const globalConfigs = computed(() => {
    const globalGroups = groups.value.filter(g => g.groupCategory === 'global')
    const result = {}
    globalGroups.forEach(group => {
      result[group.groupCode] = configsByGroup.value[group.groupCode] || []
    })
    return result
  })

  // 组件配置
  const componentConfigs = computed(() => {
    const componentGroups = groups.value.filter(g => g.groupCategory === 'component')
    const result = {}
    componentGroups.forEach(group => {
      result[group.groupCode] = configsByGroup.value[group.groupCode] || []
    })
    return result
  })

  /**
   * 加载样式配置
   */
  async function loadStyleConfig() {
    if (loading.value) return

    loading.value = true
    error.value = null

    try {
      await styleConfigStore.loadConfigs()

      if (onLoadSuccess) {
        onLoadSuccess(configs.value)
      }

      console.log('[useStyleConfig] 样式配置加载成功')
    } catch (err) {
      error.value = err
      console.error('[useStyleConfig] 样式配置加载失败:', err)

      if (onLoadError) {
        onLoadError(err)
      }
    } finally {
      loading.value = false
    }
  }

  /**
   * 更新单个配置值
   */
  async function updateConfigValue(groupCode, itemCode, newValue) {
    try {
      const updateData = [{
        groupCode,
        itemCode,
        configValue: newValue
      }]

      const success = await styleConfigStore.updateConfigs(updateData)
      return success
    } catch (err) {
      console.error('[useStyleConfig] 更新配置失败:', err)
      ElMessage.error('更新配置失败: ' + (err.message || '未知错误'))
      return false
    }
  }

  /**
   * 批量更新配置值
   */
  async function batchUpdateConfigValues(updates) {
    try {
      const success = await styleConfigStore.updateConfigs(updates)
      return success
    } catch (err) {
      console.error('[useStyleConfig] 批量更新配置失败:', err)
      ElMessage.error('批量更新配置失败: ' + (err.message || '未知错误'))
      return false
    }
  }

  /**
   * 预览样式（应用临时配置）
   */
  async function previewStyle(tempValues) {
    try {
      const response = await previewStyleConfigs(tempValues)

      if (response.data) {
        // 应用预览样式
        const root = document.documentElement
        Object.entries(response.data).forEach(([key, value]) => {
          root.style.setProperty(key, value)
        })

        previewMode.value = true
        tempConfigs.value = tempValues

        ElMessage.success('样式预览已应用')
        return true
      }
      return false
    } catch (err) {
      console.error('[useStyleConfig] 预览样式失败:', err)
      ElMessage.error('预览失败: ' + (err.message || '未知错误'))
      return false
    }
  }

  /**
   * 取消预览（恢复原始样式）
   */
  function cancelPreview() {
    if (!previewMode.value) return

    // 重新加载配置
    styleConfigStore.generateAndApplyCSSVariables()

    previewMode.value = false
    tempConfigs.value = {}

    ElMessage.info('已取消预览')
  }

  /**
   * 重置为默认样式
   */
  async function resetStyle() {
    try {
      const success = await styleConfigStore.resetToDefault()
      return success
    } catch (err) {
      console.error('[useStyleConfig] 重置样式失败:', err)
      ElMessage.error('重置失败: ' + (err.message || '未知错误'))
      return false
    }
  }

  /**
   * 重新加载配置
   */
  async function reloadConfigs() {
    await styleConfigStore.reload()
  }

  /**
   * 获取指定分组的配置
   */
  function getGroupConfigs(groupCode) {
    return styleConfigStore.getConfigsByGroup(groupCode)
  }

  /**
   * 获取指定配置项的值
   */
  function getConfigValue(itemCode) {
    return styleConfigStore.getConfigValue(itemCode)
  }

  /**
   * 获取指定CSS变量的值
   */
  function getCSSValue(varName) {
    return styleConfigStore.getCSSValue(varName)
  }

  /**
   * 获取CSS变量值（用于内联样式）
   */
  function getCSSVarValue(varName) {
    const value = getCSSValue(varName)
    return value || `var(${varName})`
  }

  /**
   * 导出配置
   */
  function exportConfigs() {
    try {
      const data = {
        configs: configs.value,
        exportTime: new Date().toISOString(),
        version: '1.0'
      }

      const blob = new Blob([JSON.stringify(data, null, 2)], {
        type: 'application/json'
      })

      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `style-config-${Date.now()}.json`
      link.click()

      URL.revokeObjectURL(url)
      ElMessage.success('配置导出成功')
    } catch (err) {
      console.error('[useStyleConfig] 导出配置失败:', err)
      ElMessage.error('导出失败: ' + (err.message || '未知错误'))
    }
  }

  /**
   * 导入配置
   */
  async function importConfigs(file) {
    return new Promise((resolve, reject) => {
      const reader = new FileReader()

      reader.onload = async (e) => {
        try {
          const data = JSON.parse(e.target.result)

          if (!data.configs || !Array.isArray(data.configs)) {
            throw new Error('无效的配置文件格式')
          }

          const updates = data.configs.map(config => ({
            groupCode: config.groupCode,
            itemCode: config.itemCode,
            configValue: config.configValue
          }))

          const success = await batchUpdateConfigValues(updates)
          if (success) {
            resolve(true)
          } else {
            reject(new Error('导入失败'))
          }
        } catch (err) {
          console.error('[useStyleConfig] 导入配置失败:', err)
          ElMessage.error('导入失败: ' + (err.message || '未知错误'))
          reject(err)
        }
      }

      reader.onerror = () => {
        const err = new Error('文件读取失败')
        ElMessage.error('文件读取失败')
        reject(err)
      }

      reader.readAsText(file)
    })
  }

  // 自动加载
  if (autoLoad) {
    onMounted(() => {
      loadStyleConfig()
    })
  }

  return {
    // 状态
    configs,
    groups,
    cssVariables,
    loading,
    error,
    loaded,
    previewMode,

    // 计算属性
    configsByGroup,
    globalConfigs,
    componentConfigs,

    // 方法
    loadStyleConfig,
    updateConfigValue,
    batchUpdateConfigValues,
    previewStyle,
    cancelPreview,
    resetStyle,
    reloadConfigs,
    getGroupConfigs,
    getConfigValue,
    getCSSValue,
    getCSSVarValue,
    exportConfigs,
    importConfigs
  }
}
