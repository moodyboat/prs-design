<template>
  <div class="dim-field-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维度字段管理 - {{ route.query.tableName || route.query.tableCode }}</span>
          <div>
            <el-button @click="handleBack">返回</el-button>
            <el-button type="primary" @click="handleSyncMetadata" :loading="syncing">
              <el-icon><Refresh /></el-icon>
              同步元数据
            </el-button>
            <el-button type="success" @click="handleSave" :loading="saving">
              <el-icon><Check /></el-icon>
              保存
            </el-button>
          </div>
        </div>
      </template>

      <!-- 关联维度说明 -->
      <el-alert
        v-if="relatedDimensions.length > 1"
        type="info"
        :closable="false"
        style="margin-bottom: 15px"
      >
        <template #title>
          <strong>关联维度说明：</strong>
        </template>
        <div style="margin-top: 8px">
          当前表已定义 <strong>{{ relatedDimensions.length }}</strong> 个关联维度：
          <el-tag
            v-for="dim in relatedDimensions"
            :key="dim.fieldCode"
            type="success"
            size="small"
            style="margin-right: 5px; margin-bottom: 5px"
          >
            {{ dim.fieldComment || dim.fieldCode }}
          </el-tag>
          <div style="margin-top: 8px; font-size: 12px; color: #666">
            ✓ 这些维度来自同一张表，生成维度脊柱时只会CROSS JOIN一次，不会重复取表
          </div>
        </div>
      </el-alert>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column type="selection" width="55" />
        <el-table-column label="序号" width="70" align="center">
          <template #default="{ $index }">
            {{ $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="fieldCode" label="字段编码" width="150" />
        <el-table-column prop="columnName" label="列名" width="150" />
        <el-table-column prop="fieldComment" label="列中文名" min-width="150" show-overflow-tooltip />
        <el-table-column label="维度名称" width="180">
          <template #default="{ row }">
            <el-input
              v-if="row.isDimension === 1"
              v-model="row.dimensionName"
              placeholder="请输入维度名称"
              size="small"
              clearable
            />
            <span v-else style="color: #999; font-size: 12px">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="fieldType" label="字段类型" width="100" />
        <el-table-column label="是否为维度" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.isDimension"
              :active-value="1"
              :inactive-value="0"
              @change="handleToggleDimension(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="主键" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.isPrimaryKey === 1" type="success">是</el-tag>
            <el-tag v-else type="info">否</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right" align="center">
          <template #default="{ row }">
            <el-popconfirm
              title="确定删除该字段吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { Refresh, Check } from '@element-plus/icons-vue'
import { listDimFields, updateDimField, deleteDimField, syncTableFields } from '@/api/dimField.js'

const route = useRoute()
const router = useRouter()

// 数据
const tableData = ref([])
const loading = ref(false)
const syncing = ref(false)
const saving = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 返回
const handleBack = () => {
  router.back()
}

// 同步元数据
const handleSyncMetadata = async () => {
  syncing.value = true
  try {
    const res = await syncTableFields(route.query.tableCode)
    ElMessage.success(`同步成功，共获取 ${res.total || 0} 个字段`)
    loadData()
  } catch (error) {
    ElMessage.error('同步失败：' + (error.message || '未知错误'))
  } finally {
    syncing.value = false
  }
}

// 保存配置
const handleSave = async () => {
  saving.value = true
  try {
    // 批量更新所有字段
    const updatePromises = tableData.value.map(row => {
      return updateDimField(row.id, {
        tableCode: row.tableCode,
        fieldCode: row.fieldCode,
        columnName: row.columnName,
        fieldComment: row.fieldComment,
        fieldType: row.fieldType,
        isPrimaryKey: row.isPrimaryKey,
        isDimension: row.isDimension,
        dimensionName: row.dimensionName || row.fieldComment || row.fieldCode
      })
    })

    await Promise.all(updatePromises)
    ElMessage.success('保存成功')
    loadData()
  } catch (error) {
    ElMessage.error('保存失败：' + (error.message || '未知错误'))
  } finally {
    saving.value = false
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await deleteDimField(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    ElMessage.error('删除失败：' + (error.message || '未知错误'))
  }
}

// 分页
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadData()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadData()
}

// 计算属性：关联维度列表
const relatedDimensions = computed(() => {
  return tableData.value.filter(f => f.isDimension === 1)
})

// 切换维度状态
const handleToggleDimension = (row) => {
  if (row.isDimension === 1 && !row.dimensionName) {
    // 自动填充维度名称
    row.dimensionName = row.fieldComment || row.fieldCode
  }
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await listDimFields({
      tableCode: route.query.tableCode,
      current: currentPage.value,
      size: pageSize.value
    })

    // 为每行数据初始化dimensionName字段
    tableData.value = (res.records || []).map(row => ({
      ...row,
      dimensionName: row.dimensionName || row.fieldComment || row.fieldCode,
      isDimension: row.isDimension || 0
    }))

    total.value = res.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dim-field-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
