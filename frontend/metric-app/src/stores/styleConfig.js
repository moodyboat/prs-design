import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import {
  listAllStyleConfigs,
  listStyleGroups,
  getCurrentCSSVariables,
  batchUpdateStyleConfigs,
  resetStyleToDefault
} from '@/api/styleConfig'
import { ElMessage } from 'element-plus'

/**
 * 样式配置Store
 * 管理所有动态样式配置（颜色、字体、间距等）
 */
export const useStyleConfigStore = defineStore('styleConfig', () => {
  // 状态
  const configs = ref([])
  const groups = ref([])
  const cssVariables = ref({})
  const loading = ref(false)
  const loaded = ref(false)
  const error = ref(null)

  // 计算属性 - 按分组组织配置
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

  // 计算属性 - 全局样式配置
  const globalConfigs = computed(() => {
    const globalGroups = groups.value.filter(g => g.groupCategory === 'global')
    const result = {}
    globalGroups.forEach(group => {
      result[group.groupCode] = configsByGroup.value[group.groupCode] || []
    })
    return result
  })

  // 计算属性 - 组件样式配置
  const componentConfigs = computed(() => {
    const componentGroups = groups.value.filter(g => g.groupCategory === 'component')
    const result = {}
    componentGroups.forEach(group => {
      result[group.groupCode] = configsByGroup.value[group.groupCode] || []
    })
    return result
  })

  /**
   * 加载所有样式配置（带降级策略）
   * 如果API调用失败，使用浏览器缓存或默认样式
   */
  async function loadConfigs() {
    // 避免重复加载
    if (loaded.value) {
      return
    }

    loading.value = true
    error.value = null

    try {
      console.log('[StyleConfig] 开始加载样式配置...')

      // 并行加载配置和分组
      const [configsResponse, groupsResponse, cssVarsResponse] = await Promise.all([
        listAllStyleConfigs().catch(() => null),
        listStyleGroups().catch(() => null),
        getCurrentCSSVariables().catch(() => null)
      ])

      // 处理配置数据
      if (configsResponse && configsResponse.data) {
        configs.value = configsResponse.data
      } else {
        // 尝试从LocalStorage加载
        const cached = loadFromLocalStorage()
        if (cached) {
          configs.value = cached.configs || []
          console.log('[StyleConfig] 使用LocalStorage缓存的配置')
        }
      }

      // 处理分组数据
      if (groupsResponse && groupsResponse.data) {
        groups.value = groupsResponse.data
      }

      // 处理CSS变量
      if (cssVarsResponse && cssVarsResponse.data) {
        cssVariables.value = cssVarsResponse.data
        applyCSSVariables(cssVariables.value)
      } else if (configs.value.length > 0) {
        // 从配置生成CSS变量
        generateAndApplyCSSVariables()
      }

      loaded.value = true
      saveToLocalStorage()

      console.log('[StyleConfig] 配置加载成功:', {
        配置数量: configs.value.length,
        分组数量: groups.value.length,
        CSS变量数量: Object.keys(cssVariables.value).length
      })

    } catch (err) {
      error.value = err
      console.error('[StyleConfig] 配置加载失败:', err)

      // 降级策略：使用LocalStorage或默认样式
      const cached = loadFromLocalStorage()
      if (cached) {
        configs.value = cached.configs || []
        cssVariables.value = cached.cssVariables || {}
        if (Object.keys(cssVariables.value).length > 0) {
          applyCSSVariables(cssVariables.value)
        }
        console.log('[StyleConfig] 降级到LocalStorage缓存')
      } else {
        console.warn('[StyleConfig] 无可用缓存，使用浏览器默认样式')
      }

      loaded.value = true
    } finally {
      loading.value = false
    }
  }

  /**
   * 批量更新配置
   */
  async function updateConfigs(newConfigs) {
    try {
      const response = await batchUpdateStyleConfigs({
        configs: newConfigs
      })

      if (response.success !== false) {
        // 重新加载配置
        await loadConfigs()
        ElMessage.success('样式配置更新成功')
        return true
      } else {
        ElMessage.error(response.message || '样式配置更新失败')
        return false
      }
    } catch (err) {
      console.error('[StyleConfig] 更新配置失败:', err)
      ElMessage.error('样式配置更新失败: ' + (err.message || '未知错误'))
      return false
    }
  }

  /**
   * 重置为默认配置
   */
  async function resetToDefault() {
    try {
      const response = await resetStyleToDefault()

      if (response.success !== false) {
        // 重新加载配置
        await loadConfigs()
        ElMessage.success('已重置为默认样式')
        return true
      } else {
        ElMessage.error(response.message || '重置失败')
        return false
      }
    } catch (err) {
      console.error('[StyleConfig] 重置配置失败:', err)
      ElMessage.error('重置失败: ' + (err.message || '未知错误'))
      return false
    }
  }

  /**
   * 生成并应用CSS变量
   */
  function generateAndApplyCSSVariables() {
    const vars = {}
    configs.value.forEach(config => {
      if (config.cssVarName && config.configValue) {
        vars[config.cssVarName] = config.configValue
      }
    })
    cssVariables.value = vars
    applyCSSVariables(vars)
  }

  /**
   * 应用CSS变量到DOM
   */
  function applyCSSVariables(vars) {
    const root = document.documentElement
    Object.entries(vars).forEach(([key, value]) => {
      root.style.setProperty(key, value)
    })
    console.log('[StyleConfig] CSS变量已应用:', Object.keys(vars).length, '个变量')
  }

  /**
   * 保存到LocalStorage
   */
  function saveToLocalStorage() {
    try {
      const data = {
        configs: configs.value,
        groups: groups.value,
        cssVariables: cssVariables.value,
        timestamp: Date.now()
      }
      localStorage.setItem('prs_style_config', JSON.stringify(data))
    } catch (err) {
      console.warn('[StyleConfig] LocalStorage保存失败:', err)
    }
  }

  /**
   * 从LocalStorage加载
   */
  function loadFromLocalStorage() {
    try {
      const cached = localStorage.getItem('prs_style_config')
      if (cached) {
        return JSON.parse(cached)
      }
    } catch (err) {
      console.warn('[StyleConfig] LocalStorage读取失败:', err)
    }
    return null
  }

  /**
   * 清除LocalStorage缓存
   */
  function clearLocalStorage() {
    try {
      localStorage.removeItem('prs_style_config')
    } catch (err) {
      console.warn('[StyleConfig] LocalStorage清除失败:', err)
    }
  }

  /**
   * 重新加载配置
   */
  async function reload() {
    loaded.value = false
    await loadConfigs()
  }

  /**
   * 获取指定分组的配置
   */
  function getConfigsByGroup(groupCode) {
    return configsByGroup.value[groupCode] || []
  }

  /**
   * 获取指定配置项的值
   */
  function getConfigValue(itemCode) {
    const config = configs.value.find(c => c.itemCode === itemCode)
    return config ? config.configValue : null
  }

  /**
   * 获取指定CSS变量的值
   */
  function getCSSValue(varName) {
    return cssVariables.value[varName] || null
  }

  return {
    // 状态
    configs,
    groups,
    cssVariables,
    loading,
    loaded,
    error,

    // 计算属性
    configsByGroup,
    globalConfigs,
    componentConfigs,

    // 方法
    loadConfigs,
    updateConfigs,
    resetToDefault,
    generateAndApplyCSSVariables,
    applyCSSVariables,
    saveToLocalStorage,
    clearLocalStorage,
    reload,
    getConfigsByGroup,
    getConfigValue,
    getCSSValue
  }
})
