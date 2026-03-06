<template>
  <div class="fact-field-list">
    <el-card class="header-card">
      <div class="header">
        <el-button @click="handleBack" :icon="ArrowLeft">返回</el-button>
        <div class="title">
          <h2>{{ tableName }} - 字段配置</h2>
          <p>表编码: {{ tableCode }}</p>
        </div>
      </div>
    </el-card>

    <el-card class="table-card">
      <div class="table-header">
        <el-button type="primary" @click="handleAdd">新增字段</el-button>
        <el-button type="success" @click="handleBatchImport">批量导入</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="fieldCode" label="字段编码" width="200" />
        <el-table-column prop="columnName" label="列名" width="200" />
        <el-table-column prop="fieldAlias" label="字段别名" width="200" />
        <el-table-column prop="dataType" label="数据类型" width="120" />
        <el-table-column prop="fieldLength" label="长度" width="100" />
        <el-table-column label="字段用途" width="150">
          <template #default="{ row }">
            <el-select v-model="row.fieldUsage" @change="handleFieldUsageChange(row)" placeholder="选择用途">
              <el-option
                v-for="usage in configStore.fieldUsages"
                :key="usage.usageCode"
                :label="usage.usageName"
                :value="usage.usageCode"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="fieldComment" label="说明" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isEnable === 1 ? 'success' : 'info'">
              {{ row.isEnable === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="pagination"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <FactFieldForm
      v-if="formVisible"
      :visible="formVisible"
      :table-code="tableCode"
      :form-data="formData"
      @close="formVisible = false"
      @refresh="loadTableData"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { useRouter, useRoute } from 'vue-router'
import { listFactFields, deleteFactField, saveFieldUsage } from '@/api/factTable'
import FactFieldForm from './components/FactFieldForm.vue'
import { useConfigStore } from '@/stores/config'

const configStore = useConfigStore()

const router = useRouter()
const route = useRoute()

const tableCode = ref(route.params.tableCode || '')
const tableName = ref(route.query.tableName || '未知表')

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表单
const formVisible = ref(false)
const formData = ref(null)

// 加载数据
const loadTableData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      tableCode: tableCode.value
    }
    const res = await listFactFields(params)
    tableData.value = res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 返回
const handleBack = () => {
  router.back()
}

// 新增
const handleAdd = () => {
  console.log('[FieldList] handleAdd 被调用')
  formData.value = null
  formVisible.value = true
  console.log('[FieldList] formVisible 已设置为:', formVisible.value)
}

// 编辑
const handleEdit = (row) => {
  formData.value = { ...row }
  formVisible.value = true
}

// 批量导入
const handleBatchImport = () => {
  ElMessage.info('批量导入功能待实现')
}

// 字段用途变更
const handleFieldUsageChange = async (row) => {
  try {
    const res = await saveFieldUsage({
      id: row.id,
      fieldUsage: row.fieldUsage
    })
    if (res === true || res === 'true') {
      ElMessage.success('保存成功')
    } else {
      ElMessage.error('保存失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该字段吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteFactField(row.id)
    if (res === true || res === 'true') {
      ElMessage.success('删除成功')
      loadTableData()
    } else {
      ElMessage.error('删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 分页
const handleSizeChange = (size) => {
  pagination.size = size
  loadTableData()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  loadTableData()
}

onMounted(() => {
  console.log('[FieldList] 组件已挂载')
  loadTableData()
})

// 监控formVisible变化
watch(formVisible, (newVal, oldVal) => {
  console.log('[FieldList] formVisible 变化:', { old: oldVal, new: newVal })
})

// 监控formData变化
watch(formData, (newVal) => {
  console.log('[FieldList] formData 变化:', newVal)
})
</script>

<style lang="scss" scoped>
.fact-field-list {
  padding: 20px;

  .header-card {
    margin-bottom: 20px;

    .header {
      display: flex;
      align-items: center;
      gap: 16px;

      .title {
        flex: 1;

        h2 {
          margin: 0 0 8px 0;
          font-size: 20px;
          font-weight: 600;
        }

        p {
          margin: 0;
          color: #666;
          font-size: 14px;
        }
      }
    }
  }

  .table-card {
    .table-header {
      margin-bottom: 16px;
    }

    .pagination {
      margin-top: 16px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>
