<template>
  <el-card shadow="never" class="formula-editor">
    <template #header>
      <div class="card-header">
        <span>公式编辑器</span>
        <div>
          <el-button size="small" @click="insertTemplate">
            插入示例公式
          </el-button>
          <el-button size="small" type="primary" @click="validateFormula">
            验证公式
          </el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="info"
      :closable="false"
      style="margin-bottom: 20px"
    >
      <template #title>
        <strong>使用说明：</strong>
      </template>
      <div style="margin-top: 8px">
        <p>1. 使用子指标的<strong>别名</strong>进行引用（例如：存款余额、贷款余额）</p>
        <p>2. 支持基本运算符：<code>+ - * / ( )</code></p>
        <p>3. 示例公式：<code>(净利润 / 总收入) * 100</code></p>
      </div>
    </el-alert>

    <el-form-item label="公式表达式" prop="formula">
      <el-input
        v-model="localFormula"
        type="textarea"
        :rows="4"
        placeholder="请输入公式表达式，例如：(净利润 / 总收入) * 100"
        @input="handleFormulaChange"
      />
    </el-form-item>

    <!-- 可用别名列表 -->
    <el-form-item label="可用别名">
      <div class="alias-list">
        <el-tag
          v-for="alias in availableAliases"
          :key="alias"
          style="margin-right: 8px; margin-bottom: 8px; cursor: pointer"
          @click="insertAlias(alias)"
        >
          {{ alias }}
        </el-tag>
        <el-text v-if="!availableAliases || availableAliases.length === 0" type="info">
          请先添加子指标
        </el-text>
      </div>
    </el-form-item>

    <!-- 公式验证结果 -->
    <el-alert
      v-if="validationResult"
      :type="validationResult.valid ? 'success' : 'error'"
      :closable="false"
      style="margin-top: 15px"
    >
      <template #title>
        <strong>验证结果：</strong>
      </template>
      <div style="margin-top: 8px">
        {{ validationResult.message }}
      </div>
    </el-alert>
  </el-card>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  availableAliases: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue'])

const localFormula = ref(props.modelValue || '')
const validationResult = ref(null)

const handleFormulaChange = () => {
  emit('update:modelValue', localFormula.value)
  validationResult.value = null
}

const insertAlias = (alias) => {
  localFormula.value += alias
  handleFormulaChange()
  ElMessage.success(`已插入别名: ${alias}`)
}

const insertTemplate = () => {
  if (props.availableAliases && props.availableAliases.length >= 2) {
    localFormula.value = `(${props.availableAliases[0]} / ${props.availableAliases[1]}) * 100`
  } else {
    localFormula.value = '(指标A / 指标B) * 100'
  }
  handleFormulaChange()
  ElMessage.success('已插入示例公式')
}

const validateFormula = () => {
  if (!localFormula.value || localFormula.value.trim() === '') {
    validationResult.value = {
      valid: false,
      message: '公式不能为空'
    }
    return false
  }

  // 检查括号匹配
  let stack = []
  for (let char of localFormula.value) {
    if (char === '(') stack.push(char)
    if (char === ')') {
      if (stack.length === 0) {
        validationResult.value = {
          valid: false,
          message: '括号不匹配，请检查公式'
        }
        return false
      }
      stack.pop()
    }
  }
  if (stack.length !== 0) {
    validationResult.value = {
      valid: false,
      message: '括号不匹配，请检查公式'
    }
    return false
  }

  // 检查是否包含未定义的别名
  const formulaWords = localFormula.value.match(/[\u4e00-\u9fa5a-zA-Z0-9_]+/g) || []
  const undefinedAliases = formulaWords.filter(
    word => !props.availableAliases.includes(word) &&
            !['SUM', 'AVG', 'COUNT', 'MAX', 'MIN'].includes(word.toUpperCase()) &&
            isNaN(word)
  )

  if (undefinedAliases.length > 0) {
    validationResult.value = {
      valid: false,
      message: `公式包含未定义的别名: ${undefinedAliases.join(', ')}`
    }
    return false
  }

  // 简单语法检查
  const invalidPatterns = [/[\+\-\*\/]{2,}/, /[\+\-\*\/]$/, /^[\+\-\*\/]/]
  for (let pattern of invalidPatterns) {
    if (pattern.test(localFormula.value)) {
      validationResult.value = {
        valid: false,
        message: '公式语法错误，请检查运算符'
      }
      return false
    }
  }

  validationResult.value = {
    valid: true,
    message: '公式验证通过！'
  }
  return true
}

watch(
  () => props.modelValue,
  (newVal) => {
    localFormula.value = newVal || ''
  }
)
</script>

<style scoped>
.formula-editor {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.alias-list {
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

code {
  background-color: #ecf5ff;
  padding: 2px 6px;
  border-radius: 3px;
  color: #409eff;
}
</style>
