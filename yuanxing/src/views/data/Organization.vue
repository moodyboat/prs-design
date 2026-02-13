<template>
  <div class="page-container">
    <div class="organization">
      <el-card shadow="hover">
        <template #header>
          <div class="card-header">
            <span>组织穿透分析</span>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              添加组织
            </el-button>
          </div>
        </template>

        <el-row :gutter="20">
          <el-col :xs="24" :sm="24" :md="8">
            <div class="org-tree">
              <div class="tree-header">组织架构</div>
              <el-tree
                :data="orgTreeData"
                :props="{ children: 'children', label: 'name' }"
                node-key="id"
                :highlight-current="true"
                @node-click="handleNodeClick"
              >
                <template #default="{ node, data }">
                  <span class="custom-tree-node">
                    <span>{{ node.label }}</span>
                    <span class="node-tag">
                      <el-tag size="small">{{ data.type }}</el-tag>
                    </span>
                  </span>
                </template>
              </el-tree>
            </div>
          </el-col>

          <el-col :xs="24" :sm="24" :md="16">
            <el-card shadow="never">
              <template #header>
                <span>组织详情</span>
              </template>
              <div v-if="selectedOrg">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="组织名称">{{ selectedOrg.name }}</el-descriptions-item>
                  <el-descriptions-item label="组织类型">
                    <el-tag>{{ selectedOrg.type }}</el-tag>
                  </el-descriptions-item>
                  <el-descriptions-item label="层级">{{ selectedOrg.level }}</el-descriptions-item>
                  <el-descriptions-item label="总资产(万元)">
                    {{ selectedOrg.assets?.toLocaleString() || '-' }}
                  </el-descriptions-item>
                </el-descriptions>

                <el-divider />

                <div ref="orgChartRef" class="chart-container"></div>
              </div>
              <el-empty v-else description="请选择组织查看详情" />
            </el-card>
          </el-col>
        </el-row>
      </el-card>

      <el-card shadow="hover" class="mt-20">
        <template #header>
          <span>组织穿透分析</span>
        </template>
        <div class="table-container">
          <el-table :data="organizations" stripe>
            <el-table-column prop="name" label="组织名称" width="200" />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag>{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="level" label="层级" width="80" />
            <el-table-column prop="parent" label="上级组织" width="150">
              <template #default="{ row }">
                {{ getParentName(row.parent) }}
              </template>
            </el-table-column>
            <el-table-column prop="assets" label="总资产(万元)" width="150">
              <template #default="{ row }">
                {{ row.assets?.toLocaleString() || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="150">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handlePenetrate(row)">
                  穿透分析
                </el-button>
                <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { mockOrganizations } from '@/utils/mockData'

const organizations = ref(mockOrganizations)
const selectedOrg = ref(null)
const orgChartRef = ref()
let orgChart = null

const orgTreeData = computed(() => {
  const buildTree = (parentId = null) => {
    return organizations.value
      .filter((org) => org.parent === parentId)
      .map((org) => ({
        ...org,
        children: buildTree(org.id)
      }))
  }
  return buildTree()
})

const getParentName = (parentId) => {
  const parent = organizations.value.find((org) => org.id === parentId)
  return parent?.name || '-'
}

const handleNodeClick = (data) => {
  selectedOrg.value = data
  setTimeout(() => {
    initOrgChart()
  }, 100)
}

const handleAdd = () => {
  ElMessage.info('添加组织功能开发中')
}

const handleEdit = (row) => {
  ElMessage.info(`编辑组织: ${row.name}`)
}

const handlePenetrate = (row) => {
  ElMessage.success(`正在对${row.name}进行穿透分析`)
  selectedOrg.value = row
  setTimeout(() => {
    initOrgChart()
  }, 100)
}

const initOrgChart = () => {
  if (!orgChartRef.value || !selectedOrg.value) return

  if (orgChart) {
    orgChart.dispose()
  }

  orgChart = echarts.init(orgChartRef.value)

  // 模拟资产穿透数据
  const data = [
    { name: '总资产', value: selectedOrg.value.assets || 0 },
    { name: '流动资产', value: Math.round((selectedOrg.value.assets || 0) * 0.6) },
    { name: '固定资产', value: Math.round((selectedOrg.value.assets || 0) * 0.3) },
    { name: '无形资产', value: Math.round((selectedOrg.value.assets || 0) * 0.1) }
  ]

  const option = {
    title: {
      text: `${selectedOrg.value.name} - 资产结构`,
      left: 'center'
    },
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}万元 ({d}%)'
    },
    legend: { orient: 'vertical', left: 'left' },
    series: [
      {
        name: '资产构成',
        type: 'pie',
        radius: '60%',
        data: data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }

  orgChart.setOption(option)
}

const handleResize = () => {
  orgChart?.resize()
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  orgChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.page-container {
  width: 100%;
  max-width: 100%;
  padding: 20px;
  box-sizing: border-box;
}

.organization {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .org-tree {
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    overflow: hidden;

    .tree-header {
      padding: 12px;
      background: #f5f7fa;
      font-weight: 600;
      border-bottom: 1px solid #dcdfe6;
    }

    .custom-tree-node {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: space-between;
      font-size: 14px;
      padding-right: 8px;

      .node-tag {
        margin-left: 8px;
      }
    }
  }

  .table-container {
    width: 100%;
    overflow-x: auto;

    .el-table {
      width: 100%;

      th,
      td {
        word-break: break-word;
      }
    }
  }

  .chart-container {
    width: 100%;
    height: 400px;
  }
}

@media (max-width: 768px) {
  .organization {
    .chart-container {
      height: 300px;
    }
  }
}

@media (max-width: 576px) {
  .organization {
    .org-tree {
      .custom-tree-node {
        font-size: 12px;
      }
    }
  }
}
</style>
