<template>
  <div class="action-buttons">
    <el-button
      v-if="showEdit"
      type="primary"
      :size="size"
      :icon="Edit"
      :disabled="editDisabled"
      :loading="editLoading"
      @click="handleEdit"
    >
      {{ editText }}
    </el-button>

    <el-button
      v-if="showView"
      type="info"
      :size="size"
      :icon="View"
      :disabled="viewDisabled"
      :loading="viewLoading"
      @click="handleView"
    >
      {{ viewText }}
    </el-button>

    <el-button
      v-if="showDelete"
      type="danger"
      :size="size"
      :icon="Delete"
      :disabled="deleteDisabled"
      :loading="deleteLoading"
      @click="handleDelete"
    >
      {{ deleteText }}
    </el-button>

    <el-dropdown v-if="showMore" trigger="click" @command="handleMore">
      <el-button type="default" :size="size" :icon="MoreFilled">
        更多
      </el-button>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item
            v-for="item in moreItems"
            :key="item.command"
            :command="item.command"
            :icon="item.icon"
            :disabled="item.disabled"
          >
            {{ item.text }}
          </el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>

    <slot name="extra"></slot>
  </div>
</template>

<script setup>
import { Edit, View, Delete, MoreFilled } from '@element-plus/icons-vue'

const props = defineProps({
  // 按钮尺寸
  size: {
    type: String,
    default: 'default'
  },
  // 编辑按钮配置
  showEdit: {
    type: Boolean,
    default: true
  },
  editText: {
    type: String,
    default: '编辑'
  },
  editDisabled: {
    type: Boolean,
    default: false
  },
  editLoading: {
    type: Boolean,
    default: false
  },
  // 查看按钮配置
  showView: {
    type: Boolean,
    default: false
  },
  viewText: {
    type: String,
    default: '查看'
  },
  viewDisabled: {
    type: Boolean,
    default: false
  },
  viewLoading: {
    type: Boolean,
    default: false
  },
  // 删除按钮配置
  showDelete: {
    type: Boolean,
    default: true
  },
  deleteText: {
    type: String,
    default: '删除'
  },
  deleteDisabled: {
    type: Boolean,
    default: false
  },
  deleteLoading: {
    type: Boolean,
    default: false
  },
  // 更多按钮配置
  showMore: {
    type: Boolean,
    default: false
  },
  moreItems: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['edit', 'view', 'delete', 'more'])

const handleEdit = () => {
  emit('edit')
}

const handleView = () => {
  emit('view')
}

const handleDelete = () => {
  emit('delete')
}

const handleMore = (command) => {
  emit('more', command)
}
</script>

<style scoped>
.action-buttons {
  display: inline-flex;
  gap: 8px;
  align-items: center;
}

.action-buttons .el-button {
  margin-left: 0;
}
</style>
