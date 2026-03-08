<template>
  <div class="style-preview">
    <!-- 品牌主题预览 -->
    <div v-if="groupCode === 'brand'" class="preview-section">
      <h4>品牌颜色</h4>
      <div class="color-preview-grid">
        <div class="color-item" v-for="color in brandColors" :key="color.name">
          <div class="color-box" :style="{ backgroundColor: color.value }"></div>
          <span class="color-label">{{ color.label }}</span>
          <code class="color-value">{{ color.value }}</code>
        </div>
      </div>
    </div>

    <!-- 按钮预览 -->
    <div v-else-if="groupCode === 'button'" class="preview-section">
      <h4>按钮样式</h4>
      <div class="button-preview">
        <el-button type="primary">主要按钮</el-button>
        <el-button type="success">成功按钮</el-button>
        <el-button type="warning">警告按钮</el-button>
        <el-button type="danger">危险按钮</el-button>
        <el-button type="info">信息按钮</el-button>
      </div>
      <div class="button-preview">
        <el-button type="primary" plain>主要按钮</el-button>
        <el-button type="success" plain>成功按钮</el-button>
        <el-button type="warning" plain>警告按钮</el-button>
        <el-button type="danger" plain>危险按钮</el-button>
      </div>
      <div class="button-preview">
        <el-button type="primary" :icon="Search">搜索</el-button>
        <el-button type="primary" :icon="Edit" circle />
        <el-button type="primary" :icon="Share" disabled />
      </div>
      <div class="button-preview">
        <el-button type="primary" size="large">大按钮</el-button>
        <el-button type="primary">默认按钮</el-button>
        <el-button type="primary" size="small">小按钮</el-button>
      </div>
    </div>

    <!-- 表格预览 -->
    <div v-else-if="groupCode === 'table'" class="preview-section">
      <h4>表格样式</h4>
      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="name" label="名称" width="180" />
        <el-table-column prop="code" label="编码" width="180" />
        <el-table-column prop="type" label="类型" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === '启用' ? 'success' : 'danger'">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 表单预览 -->
    <div v-else-if="groupCode === 'form' || groupCode === 'input'" class="preview-section">
      <h4>{{ groupCode === 'form' ? '表单' : '输入框' }}样式</h4>
      <el-form :model="formDemo" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="formDemo.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="formDemo.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="选择框">
          <el-select v-model="formDemo.select" placeholder="请选择">
            <el-option label="选项1" value="1" />
            <el-option label="选项2" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="开关">
          <el-switch v-model="formDemo.switch" />
        </el-form-item>
        <el-form-item label="单选">
          <el-radio-group v-model="formDemo.radio">
            <el-radio label="1">选项1</el-radio>
            <el-radio label="2">选项2</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="多选">
          <el-checkbox-group v-model="formDemo.checkbox">
            <el-checkbox label="1">选项1</el-checkbox>
            <el-checkbox label="2">选项2</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary">提交</el-button>
          <el-button>取消</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 菜单预览 -->
    <div v-else-if="groupCode === 'menu'" class="preview-section">
      <h4>菜单样式</h4>
      <el-menu
        :default-active="activeMenu"
        class="menu-preview"
        @select="handleMenuSelect"
      >
        <el-menu-item index="1">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="2">
          <el-icon><Document /></el-icon>
          <span>文档</span>
        </el-menu-item>
        <el-sub-menu index="3">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>设置</span>
          </template>
          <el-menu-item index="3-1">基本设置</el-menu-item>
          <el-menu-item index="3-2">高级设置</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </div>

    <!-- 卡片预览 -->
    <div v-else-if="groupCode === 'card'" class="preview-section">
      <h4>卡片样式</h4>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>卡片名称</span>
                <el-button class="button" text>操作按钮</el-button>
              </div>
            </template>
            <p>这是卡片内容区域，可以放置任何内容。</p>
            <template #footer>页脚内容</template>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover">
            <template #header>
              <span>悬停阴影卡片</span>
            </template>
            <p>鼠标悬停时显示阴影效果。</p>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="never">
            <template #header>
              <span>无阴影卡片</span>
            </template>
            <p>没有阴影效果的卡片。</p>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 通用预览 -->
    <div v-else class="preview-section">
      <el-empty :description="`${groupCode} 分组暂无预览`" :image-size="100" />
      <el-alert
        title="提示"
        type="info"
        :closable="false"
        style="margin-top: 20px"
      >
        <template #default>
          您可以在左侧修改配置值，然后点击"预览"按钮查看效果。
        </template>
      </el-alert>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import {
  House, Document, Setting, Search, Edit, Share
} from '@element-plus/icons-vue'

const props = defineProps({
  groupCode: {
    type: String,
    required: true
  }
})

const activeMenu = ref('1')

// 品牌颜色
const brandColors = computed(() => [
  { name: 'primaryColor', label: '主色', value: 'var(--el-color-primary)' },
  { name: 'successColor', label: '成功色', value: 'var(--el-color-success)' },
  { name: 'warningColor', label: '警告色', value: 'var(--el-color-warning)' },
  { name: 'dangerColor', label: '危险色', value: 'var(--el-color-danger)' },
  { name: 'infoColor', label: '信息色', value: 'var(--el-color-info)' }
])

// 表格数据
const tableData = ref([
  { name: '数据源1', code: 'DS001', type: 'MySQL', status: '启用' },
  { name: '数据源2', code: 'DS002', type: 'PostgreSQL', status: '禁用' },
  { name: '数据源3', code: 'DS003', type: 'Oracle', status: '启用' }
])

// 表单演示数据
const formDemo = ref({
  username: '',
  password: '',
  select: '',
  switch: false,
  radio: '1',
  checkbox: []
})

// 方法
const handleMenuSelect = (index) => {
  activeMenu.value = index
}
</script>

<style scoped lang="scss">
.style-preview {
  padding: 20px;
}

.preview-section {
  h4 {
    margin-bottom: 20px;
    color: var(--el-text-color-primary);
    font-size: 16px;
    font-weight: 600;
  }
}

.color-preview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 16px;
}

.color-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px;
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  transition: all 0.3s;

  &:hover {
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
  }
}

.color-box {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  border: 1px solid var(--el-border-color);
}

.color-label {
  font-size: 14px;
  font-weight: 500;
}

.color-value {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.button-preview {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.menu-preview {
  border-right: none;
  max-width: 200px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
