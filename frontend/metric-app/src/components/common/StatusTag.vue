<template>
  <div class="status-tag">
    <el-tag
      :type="tagType"
      :effect="effect"
      :size="size"
      :hit="hit"
      :color="color"
    >
      {{ displayText }}
    </el-tag>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  // 状态值
  status: {
    type: [String, Number],
    default: ''
  },
  // 自定义文本
  text: {
    type: String,
    default: ''
  },
  // 状态类型映射
  statusTypeMap: {
    type: Object,
    default: () => ({})
  },
  // 标签类型：success/warning/info/danger
  type: {
    type: String,
    default: ''
  },
  // 主题风格：light/dark/plain
  effect: {
    type: String,
    default: 'light'
  },
  // 尺寸：large/default/small
  size: {
    type: String,
    default: 'default'
  },
  // 是否有边框描边
  hit: {
    type: Boolean,
    default: false
  },
  // 背景颜色
  color: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['click'])

// 默认状态类型映射
const defaultStatusMap = {
  // 启用/禁用
  '0': { type: 'info', text: '禁用' },
  '1': { type: 'success', text: '启用' },
  'true': { type: 'success', text: '是' },
  'false': { type: 'info', text: '否' },
  'active': { type: 'success', text: '激活' },
  'inactive': { type: 'info', text: '未激活' },
  'enabled': { type: 'success', text: '已启用' },
  'disabled': { type: 'danger', text: '已禁用' },

  // 常见状态
  'pending': { type: 'warning', text: '待处理' },
  'processing': { type: 'primary', text: '处理中' },
  'completed': { type: 'success', text: '已完成' },
  'failed': { type: 'danger', text: '失败' },
  'cancelled': { type: 'info', text: '已取消' },

  // 数据质量
  'good': { type: 'success', text: '良好' },
  'warning': { type: 'warning', text: '警告' },
  'error': { type: 'danger', text: '错误' },

  // 性能评级
  'high': { type: 'success', text: '高' },
  'medium': { type: 'warning', text: '中' },
  'low': { type: 'danger', text: '低' }
}

const displayText = computed(() => {
  if (props.text) return props.text

  const statusKey = String(props.status).toLowerCase()
  const customMap = props.statusTypeMap[statusKey]
  if (customMap) return customMap.text || customMap

  const defaultMap = defaultStatusMap[statusKey]
  if (defaultMap) return defaultMap.text

  return props.status
})

const tagType = computed(() => {
  if (props.type) return props.type

  const statusKey = String(props.status).toLowerCase()
  const customMap = props.statusTypeMap[statusKey]
  if (customMap) return customMap.type || 'info'

  const defaultMap = defaultStatusMap[statusKey]
  if (defaultMap) return defaultMap.type

  return 'info'
})
</script>

<style scoped>
.status-tag {
  display: inline-block;
}
</style>
