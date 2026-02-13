<template>
  <div class="knowledge-base">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>知识库管理</span>
          <div>
            <el-input
              v-model="searchKey"
              placeholder="搜索知识"
              style="width: 200px; margin-right: 10px"
              clearable
            />
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              添加知识
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="filteredKnowledge" stripe>
        <el-table-column prop="title" label="标题" width="250" />
        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="summary" label="摘要" show-overflow-tooltip />
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column prop="updateTime" label="更新时间" width="180" />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option label="财务知识" value="财务知识" />
            <el-option label="业务知识" value="业务知识" />
            <el-option label="系统知识" value="系统知识" />
            <el-option label="合规知识" value="合规知识" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="10" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload action="#" :auto-upload="false" multiple>
            <el-button>点击上传</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchKey = ref('')

const knowledgeList = ref([
  {
    id: 1,
    title: '财务指标计算方法',
    category: '财务知识',
    summary: '介绍各种财务指标的计算公式和应用场景',
    author: '张三',
    updateTime: '2024-01-15 10:30:00',
    content: '资产负债率 = 总负债 / 总资产 × 100%'
  },
  {
    id: 2,
    title: '关联交易识别规则',
    category: '业务知识',
    summary: '如何识别和判断关联交易',
    author: '李四',
    updateTime: '2024-01-14 15:20:00',
    content: '关联交易是指关联方之间发生的转移资源或义务的事项'
  }
])

const dialogVisible = ref(false)
const dialogTitle = ref('添加知识')
const form = ref({
  title: '',
  category: '',
  content: ''
})

const filteredKnowledge = computed(() => {
  if (!searchKey.value) return knowledgeList.value
  return knowledgeList.value.filter((item) =>
    item.title.toLowerCase().includes(searchKey.value.toLowerCase())
  )
})

const handleAdd = () => {
  dialogTitle.value = '添加知识'
  form.value = { title: '', category: '', content: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑知识'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleView = (row) => {
  ElMessage.info(`查看知识: ${row.title}`)
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除知识"${row.title}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = knowledgeList.value.findIndex((item) => item.id === row.id)
    knowledgeList.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  knowledgeList.value.push({
    id: Date.now(),
    ...form.value,
    author: '当前用户',
    updateTime: new Date().toLocaleString('zh-CN')
  })
  ElMessage.success('添加成功')
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.knowledge-base {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
