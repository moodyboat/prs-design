<template>
  <div class="graph-container">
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

          <el-button icon="Picture" @click="showGraph">图谱视图</el-button>
          <el-button icon="List" @click="showTable">表格视图</el-button>

          <el-divider direction="vertical"></el-divider>

          <el-input
            v-model="searchKeyword"
            placeholder="搜索节点..."
            prefix-icon="Search"
            style="width: 200px"
            @input="handleSearch"
          ></el-input>
        </div>

        <div class="toolbar-right">
          <el-button icon="Download" @click="handleExport">导出图谱</el-button>
          <el-button icon="FullScreen" @click="toggleFullscreen">全屏</el-button>
        </div>
      </div>

      <div class="statistics" v-if="graphData.nodes">
        <el-tag>节点总数: {{ graphData.nodes.length }}</el-tag>
        <el-tag type="success">关系总数: {{ graphData.edges.length }}</el-tag>
      </div>
    </el-card>

    <!-- 图谱视图 -->
    <el-card v-show="viewMode === 'graph'" class="graph-card">
      <div ref="graphContainer" class="graph-view"></div>
    </el-card>

    <!-- 表格视图 -->
    <el-card v-show="viewMode === 'table'" class="table-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="节点列表" name="nodes">
          <el-table :data="filteredNodes" style="width: 100%">
            <el-table-column prop="id" label="节点ID" width="200"></el-table-column>
            <el-table-column prop="name" label="节点名称" width="200"></el-table-column>
            <el-table-column prop="type" label="类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="path" label="路径"></el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="showNodeDetail(row)">详情</el-button>
                <el-button size="small" @click="showLineage(row.id, 'upstream')">上游</el-button>
                <el-button size="small" @click="showLineage(row.id, 'downstream')">下游</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="关系列表" name="edges">
          <el-table :data="graphData.edges" style="width: 100%">
            <el-table-column prop="source" label="源节点" width="200"></el-table-column>
            <el-table-column prop="target" label="目标节点" width="200"></el-table-column>
            <el-table-column prop="relation" label="关系类型" width="150">
              <template #default="{ row }">
                <el-tag type="info">{{ row.relation }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="detail" label="详情"></el-table-column>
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
import { ref, onMounted, computed, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as G6 from '@antv/g6'
import { triggerScan, getArchitectureData } from '@/api/architecture'
import { baseInstance } from '@/utils/request'

export default {
  name: 'ArchitectureGraph',
  setup() {
    const scanning = ref(false)
    const viewMode = ref('graph')
    const searchKeyword = ref('')
    const activeTab = ref('nodes')
    const graphData = ref({
      nodes: [],
      edges: []
    })
    const nodeDetailVisible = ref(false)
    const selectedNode = ref(null)
    const graphContainer = ref(null)
    let graph = null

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

    // 加载图谱数据
    const loadGraphData = async () => {
      try {
        const response = await baseInstance({
          url: '/v1/system/architecture/graph',
          method: 'get'
        })
        if (response) {
          graphData.value = response
          if (viewMode.value === 'graph') {
            await nextTick()
            renderGraph()
          }
        }
      } catch (error) {
        ElMessage.error('加载图谱数据失败: ' + error.message)
      }
    }

    // 渲染图谱
    const renderGraph = () => {
      if (!graphContainer.value) return

      // 清空旧图谱
      if (graph) {
        graph.destroy()
      }

      const container = graphContainer.value
      const width = container.offsetWidth
      const height = container.offsetHeight || 600

      // 转换数据格式
      const nodes = graphData.value.nodes.map(n => ({
        id: n.id,
        label: n.name,
        type: 'circle',
        style: {
          fill: getColorByType(n.type),
          stroke: '#666',
          lineWidth: 2
        },
        labelCfg: {
          style: {
            fill: '#333',
            fontSize: 12
          }
        }
      }))

      const edges = graphData.value.edges.map(e => ({
        source: e.source,
        target: e.target,
        label: e.relation,
        style: {
          stroke: '#999',
          lineWidth: 2,
          endArrow: true
        },
        labelCfg: {
          style: {
            fill: '#666',
            fontSize: 10
          }
        }
      }))

      graph = new G6.Graph({
        container: container,
        width,
        height,
        modes: {
          default: ['drag-canvas', 'zoom-canvas', 'drag-node']
        },
        layout: {
          type: 'force',
          preventOverlap: true,
          linkDistance: 150,
          nodeStrength: -50,
          edgeStrength: 0.1
        },
        defaultNode: {
          size: 40,
          style: {
            fill: '#C6E5FF',
            stroke: '#5B8FF9',
            lineWidth: 2
          },
          labelCfg: {
            style: {
              fill: '#000',
              fontSize: 12
            },
            position: 'bottom'
          }
        },
        defaultEdge: {
          type: 'line',
          style: {
            stroke: '#e2e2e2',
            lineWidth: 2,
            endArrow: true
          },
          labelCfg: {
            style: {
              fill: '#999',
              fontSize: 10
            },
            refY: 5
          }
        }
      })

      graph.data({
        nodes,
        edges
      })

      graph.render()

      // 点击节点事件
      graph.on('node:click', (evt) => {
        const node = evt.item
        const model = node.getModel()
        selectedNode.value = {
          id: model.id,
          name: model.label,
          type: nodes.find(n => n.id === model.id)?.type || 'unknown',
          path: graphData.value.nodes.find(n => n.id === model.id)?.path || ''
        }
        nodeDetailVisible.value = true
      })
    }

    // 根据类型获取颜色
    const getColorByType = (type) => {
      const colors = {
        controller: '#FF6B6B',
        service: '#4ECDC4',
        mapper: '#95E1D3',
        entity: '#F38181',
        component: '#AA96DA',
        api: '#FCBAD3',
        table: '#FFEAA7'
      }
      return colors[type] || '#C6E5FF'
    }

    // 触发扫描
    const handleScan = async () => {
      scanning.value = true
      try {
        await triggerScan('all')
        ElMessage.success('扫描已触发')
        setTimeout(() => {
          loadGraphData()
        }, 3000)
      } catch (error) {
        ElMessage.error('扫描失败: ' + error.message)
      } finally {
        scanning.value = false
      }
    }

    // 显示图谱视图
    const showGraph = () => {
      viewMode.value = 'graph'
      nextTick(() => {
        renderGraph()
      })
    }

    // 显示表格视图
    const showTable = () => {
      viewMode.value = 'table'
    }

    // 搜索
    const handleSearch = () => {
      // 搜索通过 computed 自动处理
    }

    // 导出图谱
    const handleExport = () => {
      const data = JSON.stringify(graphData.value, null, 2)
      const blob = new Blob([data], { type: 'application/json' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `architecture-graph-${Date.now()}.json`
      a.click()
      URL.revokeObjectURL(url)
      ElMessage.success('导出成功')
    }

    // 全屏
    const toggleFullscreen = () => {
      if (!document.fullscreenElement) {
        graphContainer.value.requestFullscreen()
      } else {
        document.exitFullscreen()
      }
    }

    // 显示节点详情
    const showNodeDetail = (node) => {
      selectedNode.value = node
      nodeDetailVisible.value = true
    }

    // 显示血缘关系
    const showLineage = async (nodeId, direction) => {
      try {
        const response = await baseInstance({
          url: `/v1/system/architecture/graph/lineage/${nodeId}`,
          method: 'get',
          params: { direction, depth: 5 }
        })
        if (response) {
          graphData.value = response
          ElMessage.success(`已加载 ${nodeId} 的${direction === 'upstream' ? '上游' : direction === 'downstream' ? '下游' : '完整'}血缘`)
          if (viewMode.value === 'graph') {
            await nextTick()
            renderGraph()
          }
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

    onMounted(() => {
      loadGraphData()
    })

    return {
      scanning,
      viewMode,
      searchKeyword,
      activeTab,
      graphData,
      filteredNodes,
      nodeDetailVisible,
      selectedNode,
      graphContainer,
      handleScan,
      showGraph,
      showTable,
      handleSearch,
      handleExport,
      toggleFullscreen,
      showNodeDetail,
      showLineage,
      getTypeTagType
    }
  }
}
</script>

<style scoped>
.graph-container {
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

.graph-card {
  flex: 1;
  overflow: hidden;
}

.graph-view {
  width: 100%;
  height: 600px;
  background: #f5f5f5;
}

.table-card {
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
