<template>
  <div class="action-buttons">
    <el-button
      v-for="btn in visibleButtons"
      :key="btn.key"
      :type="btn.type || 'default'"
      :size="btn.size || 'small'"
      :icon="btn.icon"
      :plain="btn.plain"
      :round="btn.round"
      :circle="btn.circle"
      :loading="btn.loading"
      :disabled="btn.disabled || loading"
      :link="btn.link"
      :text="btn.text"
      @click="handleClick(btn)"
    >
      {{ btn.label }}
    </el-button>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  // 按钮配置数组
  buttons: {
    type: Array,
    default: () => []
  },
  // 最大显示按钮数量（超出显示在更多下拉中）
  maxDisplay: {
    type: Number,
    default: 5
  },
  // 加载状态
  loading: {
    type: Boolean,
    default: false
  },
  // 按钮大小
  size: {
    type: String,
    default: 'small'
  }
})

const emit = defineEmits(['click'])

// 计算可见按钮（限制maxDisplay数量）
const visibleButtons = computed(() => {
  if (props.maxDisplay <= 0) {
    return props.buttons
  }
  return props.buttons.slice(0, props.maxDisplay)
})

const handleClick = (btn) => {
  if (btn.onClick && typeof btn.onClick === 'function') {
    btn.onClick()
  } else {
    emit('click', btn.key, btn)
  }
}
</script>

<style scoped>
.action-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
}

.action-buttons .el-button + .el-button {
  margin-left: 0;
}
</style>
