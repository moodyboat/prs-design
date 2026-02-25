<template>
  <div class="architecture-container">
    <el-card class="toolbar-card">
      <div class="toolbar">
        <div class="toolbar-left">
          <el-button
            type="primary"
            icon="Refresh"
            @click="handleScan"
            :loading="scanning"
          >
            {{ scanning ? '扫描中...' : '触发扫描' }}
          </el-button>

          <el-divider direction="vertical"></el-divider>

          <el-radio-group v-model="filterLayer" @change="handleFilterChange">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="frontend">前端</el-radio-button>
            <el-radio-button value="backend">后端</el-radio-button>
            <el-radio-button value="database">数据库</el-radio-button>
          </el-radio-group>

          <el-select
            v-model="filterNodeType"
            placeholder="节点类型"
            clearable
            style="width: 150px; margin-left: 10px"
            @change="handleFilterChange"
          >
            <el-option label="全部" value=""></el-option>
            <el-option label="Controller" value="controller"></el-option>
            <el-option label="Service" value="service"></el-option>
            <el-option label="Entity" value="entity"></el-option>
            <el-option label="Mapper" value="mapper"></el-option>
            <el-option label="Component" value="component"></el-option>
            <el-option label="Route" value="route"></el-option>
            <el-option label="Table" value="table"></el-option>
          </el-select>
        </div>

        <div class="toolbar-right">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索节点..."
            prefix-icon="Search"
            style="width: 250px"
            @input="handleSearch"
          ></el-input>

          <el-button icon="Download" @click="handleExport">导出</el-button>
        </div>
      </div>

      <div class="statistics" v-if="graphData.statistics">
        <el-tag>节点总数: {{ graphData.statistics.totalNodes }}</el-tag>
        <el-tag type="success">关系总数: {{ graphData.statistics.totalEdges }}</el-tag>
        <el-tag type="info">前端节点: {{ graphData.statistics.frontendNodes || 0 }}</el-tag>
        <el-tag type="warning">后端节点: {{ graphData.statistics.backendNodes || 0 }}</el-tag>
        <el-tag type="danger">数据库节点: {{ graphData.statistics.databaseNodes || 0 }}</el-tag>
      </div>
    </el-card>

    <el-card class="content-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="节点列表" name="nodes">
          <el-table :data="filteredNodes" style="width: 100%">
            <el-table-column prop="id" label="节点ID" width="200"></el-table-column>
            <el-table-column prop="name" label="节点名称" width="250"></el-table-column>
            <el-table-column prop="type" label="类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="layer" label="层级" width="100">
              <template #default="{ row }">
                <el-tag :type="getLayerTagType(row.layer)">{{ row.layer }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="path" label="路径"></el-table-column>
            <el-table-column label="操作" width="250" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="showNodeDetail(row)">详情</el-button>
                <el-button size="small" @click="showLineage(row.id, 'upstream')">上游</el-button>
                <el-button size="small" @click="showLineage(row.id, 'downstream')">下游</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="关系列表" name="edges">
          <el-table :data="filteredEdges" style="width: 100%">
            <el-table-column prop="source" label="源节点" width="200"></el-table-column>
            <el-table-column prop="target" label="目标节点" width="200"></el-table-column>
            <el-table-column prop="relation" label="关系类型" width="150">
              <template #default="{ row }">
                <el-tag type="info">{{ row.relation }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="label" label="标签"></el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 节点详情对话框 -->
    <el-dialog
      v-model="nodeDetailVisible"
      :title="selectedNode ? selectedNode.name : '节点详情'"
      width="600px"
    >
      <div v-if="selectedNode" class="node-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="节点ID">{{ selectedNode.id }}</el-descriptions-item>
          <el-descriptions-item label="节点名称">{{ selectedNode.name }}</el-descriptions-item>
          <el-descriptions-item label="节点类型">{{ selectedNode.type }}</el-descriptions-item>
          <el-descriptions-item label="所属层级">{{ selectedNode.layer }}</el-descriptions-item>
          <el-descriptions-item label="节点路径" :span="2">{{ selectedNode.path }}</el-descriptions-item>
        </el-descriptions>

        <el-divider></el-divider>

        <div class="lineage-actions">
          <el-button @click="showLineage(selectedNode.id, 'upstream')">查看上游血缘</el-button>
          <el-button @click="showLineage(selectedNode.id, 'downstream')">查看下游血缘</el-button>
          <el-button type="primary" @click="showLineage(selectedNode.id, 'both')">查看完整血缘</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { triggerScan, getArchitectureData, getNodeLineage } from '@/api/architecture'

export default {
  name: 'Architecture',
  setup() {
    const scanning = ref(false)
    const filterLayer = ref('')
    const filterNodeType = ref('')
    const searchKeyword = ref('')
    const activeTab = ref('nodes')
    const graphData = ref({
      nodes: [],
      edges: [],
      statistics: null
    })
    const nodeDetailVisible = ref(false)
    const selectedNode = ref(null)

    // 过滤后的节点
    const filteredNodes = computed(() => {
      let nodes = graphData.value.nodes || []

      if (searchKeyword.value) {
        nodes = nodes.filter(n =>
          n.id.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
          n.name.toLowerCase().includes(searchKeyword.value.toLowerCase())
        )
      }

      return nodes
    })

    // 过滤后的边
    const filteredEdges = computed(() => {
      return graphData.value.edges || []
    })

    // 加载架构数据
    const loadArchitectureData = async () => {
      try {
        const params = {}
        if (filterLayer.value) params.layer = filterLayer.value
        if (filterNodeType.value) params.nodeType = filterNodeType.value

        const response = await getArchitectureData(params)
        if (response) {
          graphData.value = response
        }
      } catch (error) {
        ElMessage.error('加载架构数据失败: ' + error.message)
      }
    }

    // 触发扫描
    const handleScan = async () => {
      scanning.value = true
      try {
        await triggerScan('all')
        ElMessage.success('扫描已触发')
        setTimeout(() => loadArchitectureData(), 2000)
      } catch (error) {
        ElMessage.error('扫描失败: ' + error.message)
      } finally {
        scanning.value = false
      }
    }

    // 过滤变更
    const handleFilterChange = () => {
      loadArchitectureData()
    }

    // 搜索
    const handleSearch = () => {
      // 搜索通过 computed 自动处理
    }

    // 导出
    const handleExport = () => {
      const data = JSON.stringify(graphData.value, null, 2)
      const blob = new Blob([data], { type: 'application/json' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `architecture-${Date.now()}.json`
      a.click()
      URL.revokeObjectURL(url)
      ElMessage.success('导出成功')
    }

    // 显示节点详情
    const showNodeDetail = (node) => {
      selectedNode.value = node
      nodeDetailVisible.value = true
    }

    // 显示血缘关系
    const showLineage = async (nodeId, direction) => {
      try {
        const response = await getNodeLineage(nodeId, direction)
        if (response) {
          graphData.value = response
          ElMessage.success(`已加载 ${nodeId} 的${direction === 'upstream' ? '上游' : direction === 'downstream' ? '下游' : '完整'}血缘`)
          activeTab.value = 'nodes'
        }
      } catch (error) {
        ElMessage.error('加载血缘关系失败: ' + error.message)
      }
    }

    // 获取类型标签样式
    const getTypeTagType = (type) => {
      const types = {
        controller: 'danger',
        service: 'warning',
        mapper: 'info',
        entity: 'success',
        table: '',
        component: 'primary'
      }
      return types[type] || ''
    }

    // 获取层级标签样式
    const getLayerTagType = (layer) => {
      const layers = {
        frontend: 'primary',
        backend: 'success',
        database: 'warning'
      }
      return layers[layer] || ''
    }

    onMounted(() => {
      loadArchitectureData()
    })

    return {
      scanning,
      filterLayer,
      filterNodeType,
      searchKeyword,
      activeTab,
      graphData,
      filteredNodes,
      filteredEdges,
      nodeDetailVisible,
      selectedNode,
      handleScan,
      handleFilterChange,
      handleSearch,
      handleExport,
      showNodeDetail,
      showLineage,
      getTypeTagType,
      getLayerTagType
    }
  }
}
</script>

<style scoped>
.architecture-container {
  padding: 20px;
  height: calc(100vh - 100px);
  display: flex;
  flex-direction: column;
}

.toolbar-card {
  margin-bottom: 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.toolbar-left,
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.statistics {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.content-card {
  flex: 1;
  overflow: hidden;
}

.node-detail {
  padding: 10px;
}

.lineage-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}
</style>
