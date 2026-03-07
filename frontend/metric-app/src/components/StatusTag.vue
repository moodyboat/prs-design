<template>
  <el-tag
    :type="tagType"
    :effect="effect"
    :size="size"
    :round="round"
    :closable="closable"
    @close="handleClose"
  >
    {{ displayText }}
  </el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  // 状态值：0-未激活/禁用/失败，1-已激活/启用/成功
  status: {
    type: [Number, String],
    required: true
  },
  // 状态类型：active, success, warning, danger, info
  statusType: {
    type: String,
    default: 'active'
  },
  // 自定义文本映射
  textMap: {
    type: Object,
    default: () => ({})
  },
  // 尺寸
  size: {
    type: String,
    default: 'default'
  },
  // 主题风格
  effect: {
    type: String,
    default: 'light'
  },
  // 是否圆角
  round: {
    type: Boolean,
    default: false
  },
  // 是否可关闭
  closable: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['close'])

// 默认状态文本映射
const defaultTextMap = {
  active: {
    0: '未激活',
    1: '已激活'
  },
  success: {
    0: '失败',
    1: '成功'
  },
  warning: {
    0: '正常',
    1: '警告'
  },
  danger: {
    0: '正常',
    1: '错误'
  },
  info: {
    0: '离线',
    1: '在线'
  }
}

// 计算显示文本
const displayText = computed(() => {
  const statusValue = Number(props.status)
  const map = Object.keys(props.textMap).length > 0 ? props.textMap : defaultTextMap[props.statusType] || {}
  return map[statusValue] || statusValue
})

// 计算标签类型
const tagType = computed(() => {
  // 如果自定义textMap中指定了type，使用自定义的
  if (props.textMap[props.status]?.type) {
    return props.textMap[props.status].type
  }

  // 否则根据statusType和status值确定
  const statusValue = Number(props.status)
  const type = props.statusType

  if (type === 'active') {
    return statusValue === 1 ? 'success' : 'info'
  } else if (type === 'success') {
    return statusValue === 1 ? 'success' : 'danger'
  } else if (type === 'warning') {
    return statusValue === 1 ? 'warning' : 'info'
  } else if (type === 'danger') {
    return statusValue === 1 ? 'danger' : 'success'
  } else if (type === 'info') {
    return statusValue === 1 ? 'success' : 'info'
  }
  return 'info'
})

const handleClose = () => {
  emit('close')
}
</script>

<style scoped>
/* 可以添加自定义样式 */
</style>
