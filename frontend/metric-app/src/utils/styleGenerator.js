/**
 * CSS变量生成器工具
 * <p>
 * 将样式配置转换为CSS变量，支持运行时动态修改样式
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-08
 */

/**
 * 生成CSS变量字符串
 * @param {Object} configs - 样式配置对象 { cssVarName: value }
 * @returns {string} CSS变量字符串
 */
export function generateCSSVariablesString(configs) {
  if (!configs || typeof configs !== 'object') {
    return ''
  }

  const vars = Object.entries(configs)
    .map(([key, value]) => `  ${key}: ${value};`)
    .join('\n')

  return `:root {\n${vars}\n}`
}

/**
 * 应用CSS变量到DOM
 * @param {Object} configs - 样式配置对象 { cssVarName: value }
 */
export function applyCSSVariables(configs) {
  if (!configs || typeof configs !== 'object') {
    console.warn('[CSSVariableGenerator] 无效的配置对象')
    return
  }

  const root = document.documentElement
  let appliedCount = 0

  Object.entries(configs).forEach(([key, value]) => {
    if (key && value !== undefined && value !== null) {
      try {
        root.style.setProperty(key, String(value))
        appliedCount++
      } catch (err) {
        console.warn(`[CSSVariableGenerator] 应用变量失败: ${key}=${value}`, err)
      }
    }
  })

  console.log(`[CSSVariableGenerator] 已应用 ${appliedCount} 个CSS变量`)
}

/**
 * 从配置列表生成CSS变量对象
 * @param {Array} configs - 配置列表 [{ cssVarName, configValue, ... }]
 * @returns {Object} CSS变量对象 { cssVarName: configValue }
 */
export function configsToCSSVariables(configs) {
  if (!Array.isArray(configs)) {
    return {}
  }

  const vars = {}

  configs.forEach(config => {
    if (config.cssVarName && config.configValue !== undefined && config.configValue !== null) {
      vars[config.cssVarName] = config.configValue
    }
  })

  return vars
}

/**
 * 移除所有CSS变量
 */
export function removeAllCSSVariables() {
  const root = document.documentElement
  const style = root.style

  // 获取所有以 -- 开头的CSS变量
  const variablesToRemove = []

  for (let i = 0; i < style.length; i++) {
    const prop = style[i]
    if (prop.startsWith('--')) {
      variablesToRemove.push(prop)
    }
  }

  // 移除所有CSS变量
  variablesToRemove.forEach(prop => {
    root.style.removeProperty(prop)
  })

  console.log(`[CSSVariableGenerator] 已移除 ${variablesToRemove.length} 个CSS变量`)
}

/**
 * 获取当前应用的所有CSS变量
 * @returns {Object} CSS变量对象
 */
export function getAppliedCSSVariables() {
  const root = document.documentElement
  const style = getComputedStyle(root)
  const vars = {}

  // 遍历所有样式属性，提取CSS变量
  for (let i = 0; i < style.length; i++) {
    const prop = style[i]
    if (prop.startsWith('--')) {
      vars[prop] = style.getPropertyValue(prop).trim()
    }
  }

  return vars
}

/**
 * 预览CSS变量（应用临时变量，可恢复）
 * @param {Object} tempVars - 临时CSS变量
 * @returns {Function} 恢复函数
 */
export function previewCSSVariables(tempVars) {
  if (!tempVars || typeof tempVars !== 'object') {
    console.warn('[CSSVariableGenerator] 无效的临时配置对象')
    return () => {}
  }

  // 保存当前值
  const originalVars = {}

  Object.entries(tempVars).forEach(([key, value]) => {
    const root = document.documentElement
    const currentValue = root.style.getPropertyValue(key)
    originalVars[key] = currentValue

    // 应用新值
    root.style.setProperty(key, String(value))
  })

  console.log('[CSSVariableGenerator] 预览模式已启用')

  // 返回恢复函数
  return function restorePreview() {
    const root = document.documentElement

    Object.entries(originalVars).forEach(([key, value]) => {
      if (value) {
        root.style.setProperty(key, value)
      } else {
        root.style.removeProperty(key)
      }
    })

    console.log('[CSSVariableGenerator] 预览模式已结束')
  }
}

/**
 * 生成CSS变量注入的style标签
 * @param {Object} configs - 样式配置对象
 * @param {string} id - style标签ID
 * @returns {HTMLStyleElement} style元素
 */
export function createCSSVariableStyle(configs, id = 'dynamic-css-variables') {
  // 移除已存在的style标签
  const existing = document.getElementById(id)
  if (existing) {
    existing.remove()
  }

  // 创建新的style标签
  const style = document.createElement('style')
  style.id = id
  style.type = 'text/css'

  const cssString = generateCSSVariablesString(configs)
  style.textContent = cssString

  return style
}

/**
 * 注入CSS变量到页面（使用style标签）
 * @param {Object} configs - 样式配置对象
 * @param {string} id - style标签ID
 */
export function injectCSSVariables(configs, id = 'dynamic-css-variables') {
  const style = createCSSVariableStyle(configs, id)

  // 添加到head
  const head = document.head || document.getElementsByTagName('head')[0]
  head.appendChild(style)

  console.log(`[CSSVariableGenerator] CSS变量已注入到 #${id}`)
}

/**
 * 验证CSS变量名
 * @param {string} varName - CSS变量名
 * @returns {boolean} 是否有效
 */
export function isValidCSSVarName(varName) {
  if (typeof varName !== 'string') {
    return false
  }

  // CSS变量必须以 -- 开头
  if (!varName.startsWith('--')) {
    return false
  }

  // 检查格式：--开头，后面跟着字母、数字、连字符
  const regex = /^--[a-zA-Z0-9\-_]+$/
  return regex.test(varName)
}

/**
 * 规范化CSS变量名
 * @param {string} name - 变量名
 * @returns {string} 规范化后的CSS变量名
 */
export function normalizeCSSVarName(name) {
  if (typeof name !== 'string') {
    return ''
  }

  // 如果已经以 -- 开头，直接返回
  if (name.startsWith('--')) {
    return isValidCSSVarName(name) ? name : ''
  }

  // 添加 -- 前缀
  const normalizedName = '--' + name

  return isValidCSSVarName(normalizedName) ? normalizedName : ''
}

/**
 * 批量验证配置项
 * @param {Array} configs - 配置列表
 * @returns {Object} 验证结果 { valid: [], invalid: [] }
 */
export function validateConfigs(configs) {
  const result = {
    valid: [],
    invalid: []
  }

  if (!Array.isArray(configs)) {
    return result
  }

  configs.forEach(config => {
    if (config.cssVarName && isValidCSSVarName(config.cssVarName)) {
      result.valid.push(config)
    } else {
      result.invalid.push({
        ...config,
        error: config.cssVarName ? '无效的CSS变量名' : '缺少CSS变量名'
      })
    }
  })

  return result
}

// 默认导出
export default {
  generateCSSVariablesString,
  applyCSSVariables,
  configsToCSSVariables,
  removeAllCSSVariables,
  getAppliedCSSVariables,
  previewCSSVariables,
  createCSSVariableStyle,
  injectCSSVariables,
  isValidCSSVarName,
  normalizeCSSVarName,
  validateConfigs
}
