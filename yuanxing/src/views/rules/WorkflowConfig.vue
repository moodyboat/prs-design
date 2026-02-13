<template>
  <div class="workflow-config">
    <!-- 流程列表 -->
    <el-card shadow="hover" class="list-card">
      <template #header>
        <div class="card-header">
          <span>预警流程配置</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            创建流程
          </el-button>
        </div>
      </template>

      <el-table :data="workflows" stripe>
        <el-table-column prop="name" label="流程名称" width="200" />
        <el-table-column prop="key" label="流程标识" width="180" />
        <el-table-column prop="category" label="流程分类" width="120">
          <template #default="{ row }">
            <el-tag :type="getCategoryColor(row.category)">{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="80" />
        <el-table-column prop="nodes" label="节点数" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'">
              {{ row.status === 'active' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="180" />
        <el-table-column label="操作" fixed="right" width="320">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleDesign(row)">
              流程设计
            </el-button>
            <el-button link type="primary" size="small" @click="handleViewInstances(row)">
              流程实例
            </el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button link type="success" size="small" @click="handlePublish(row)" v-if="row.status !== 'active'">
              发布
            </el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 流程设计器对话框 -->
    <el-dialog v-model="designerVisible" :title="`流程设计 - ${currentWorkflow?.name}`" width="90%" top="5vh">
      <div class="workflow-designer">
        <!-- 工具栏 -->
        <div class="designer-toolbar">
          <div class="toolbar-left">
            <span class="workflow-info">{{ currentWorkflow?.name }} (v{{ currentWorkflow?.version }})</span>
          </div>
          <div class="toolbar-right">
            <el-button-group>
              <el-button size="small" @click="handleAddNode('start')">
                <el-icon><VideoPlay /></el-icon>
                开始节点
              </el-button>
              <el-button size="small" @click="handleAddNode('approval')">
                <el-icon><User /></el-icon>
                审批节点
              </el-button>
              <el-button size="small" @click="handleAddNode('condition')">
                <el-icon><Share /></el-icon>
                条件网关
              </el-button>
              <el-button size="small" @click="handleAddNode('parallel')">
                <el-icon><Grid /></el-icon>
                并行网关
              </el-button>
              <el-button size="small" @click="handleAddNode('notice')">
                <el-icon><Bell /></el-icon>
                通知节点
              </el-button>
              <el-button size="small" @click="handleAddNode('subprocess')">
                <el-icon><Files /></el-icon>
                子流程
              </el-button>
              <el-button size="small" @click="handleAddNode('end')">
                <el-icon><VideoPause /></el-icon>
                结束节点
              </el-button>
            </el-button-group>
            <el-divider direction="vertical" />
            <el-button type="primary" size="small" @click="handleSaveDesign">
              <el-icon><DocumentCopy /></el-icon>
              保存设计
            </el-button>
          </div>
        </div>

        <!-- 流程画布区域 -->
        <div class="designer-canvas">
          <!-- SVG连线层 -->
          <svg class="connections-layer" :width="canvasWidth" :height="canvasHeight">
            <defs>
              <marker id="arrowhead" markerWidth="10" markerHeight="10" refX="8" refY="3" orient="auto">
                <polygon points="0 0, 10 3, 0 6" fill="#409eff" />
              </marker>
            </defs>
            <line
              v-for="(conn, index) in connections"
              :key="'conn-' + index"
              :x1="getNodeById(conn.from).x + 60"
              :y1="getNodeById(conn.from).y + 30"
              :x2="getNodeById(conn.to).x + 60"
              :y2="getNodeById(conn.to).y + 30"
              stroke="#409eff"
              stroke-width="2"
              marker-end="url(#arrowhead)"
            />
          </svg>

          <!-- 节点层 -->
          <div
            v-for="node in nodes"
            :key="node.id"
            class="flow-node"
            :class="{ 'node-selected': selectedNodeId === node.id }"
            :style="{ left: node.x + 'px', top: node.y + 'px' }"
            @click="handleSelectNode(node)"
            @mousedown="startDrag($event, node)"
          >
            <!-- 节点图标 -->
            <div class="node-icon" :class="'node-type-' + node.type">
              <el-icon :size="24">
                <component :is="getNodeIcon(node.type)" />
              </el-icon>
            </div>
            <!-- 节点内容 -->
            <div class="node-content">
              <div class="node-title">{{ node.name }}</div>
              <div class="node-type">{{ getNodeTypeText(node.type) }}</div>
            </div>
            <!-- 删除按钮 -->
            <el-button
              v-if="node.type !== 'start' && node.type !== 'end'"
              class="node-delete"
              type="danger"
              circle
              size="small"
              @click.stop="handleDeleteNode(node)"
            >
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>

        <!-- 节点属性配置面板 -->
        <div class="node-properties" v-if="selectedNode">
          <el-card shadow="hover">
            <template #header>
              <span>节点属性 - {{ selectedNode.name }}</span>
            </template>

            <el-form :model="selectedNode" label-width="100px" size="small">
              <el-form-item label="节点名称">
                <el-input v-model="selectedNode.name" />
              </el-form-item>

              <el-form-item label="节点类型">
                <el-input v-model="selectedNode.type" disabled />
              </el-form-item>

              <!-- 审批节点特有属性 -->
              <template v-if="selectedNode.type === 'approval'">
                <el-divider>审批配置</el-divider>
                <el-form-item label="审批人类型">
                  <el-select v-model="selectedNode.assignType">
                    <el-option label="指定用户" value="user" />
                    <el-option label="指定角色" value="role" />
                    <el-option label="部门负责人" value="deptLeader" />
                    <el-option label="发起人上级" value="superior" />
                    <el-option label="动态表达式" value="expression" />
                  </el-select>
                </el-form-item>
                <el-form-item label="审批人/角色" v-if="['user', 'role'].includes(selectedNode.assignType)">
                  <el-select v-model="selectedNode.assignees" multiple>
                    <el-option label="张三" value="user001" />
                    <el-option label="李四" value="user002" />
                    <el-option label="财务部" value="role:finance" />
                    <el-option label="风控部" value="role:risk" />
                  </el-select>
                </el-form-item>
                <el-form-item label="会签方式">
                  <el-radio-group v-model="selectedNode.signType">
                    <el-radio label="or">或签（一人通过即可）</el-radio>
                    <el-radio label="and">会签（全部通过）</el-radio>
                    <el-radio label="seq">依次审批</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item label="超时时间">
                  <el-input-number v-model="selectedNode.timeout" :min="1" :max="720" />
                  <span style="margin-left: 10px">小时</span>
                </el-form-item>
                <el-form-item label="超时处理">
                  <el-select v-model="selectedNode.timeoutAction">
                    <el-option label="自动通过" value="approve" />
                    <el-option label="自动拒绝" value="reject" />
                    <el-option label="升级给上级" value="escalate" />
                    <el-option label="提醒催办" value="remind" />
                  </el-select>
                </el-form-item>
              </template>

              <!-- 条件网关特有属性 -->
              <template v-if="selectedNode.type === 'condition'">
                <el-divider>条件配置</el-divider>
                <el-form-item label="条件表达式">
                  <el-input
                    v-model="selectedNode.condition"
                    type="textarea"
                    :rows="3"
                    placeholder="例如：riskLevel == 'high' && amount > 1000000"
                  />
                </el-form-item>
                <el-form-item label="变量说明">
                  <el-alert type="info" :closable="false">
                    <template #title>
                      可用变量：riskLevel(风险等级), amount(金额), alertType(预警类型), target(预警对象)
                    </template>
                  </el-alert>
                </el-form-item>
              </template>

              <!-- 通知节点特有属性 -->
              <template v-if="selectedNode.type === 'notice'">
                <el-divider>通知配置</el-divider>
                <el-form-item label="通知方式">
                  <el-checkbox-group v-model="selectedNode.noticeChannels">
                    <el-checkbox label="系统通知">系统通知</el-checkbox>
                    <el-checkbox label="邮件">邮件</el-checkbox>
                    <el-checkbox label="短信">短信</el-checkbox>
                    <el-checkbox label="微信">微信</el-checkbox>
                  </el-checkbox-group>
                </el-form-item>
                <el-form-item label="通知对象">
                  <el-select v-model="selectedNode.noticeTargets" multiple>
                    <el-option label="流程发起人" value="initiator" />
                    <el-option label="当前审批人" value="currentApprover" />
                    <el-option label="财务部" value="dept:finance" />
                    <el-option label="风控部" value="dept:risk" />
                  </el-select>
                </el-form-item>
                <el-form-item label="通知模板">
                  <el-select v-model="selectedNode.noticeTemplate">
                    <el-option label="标准模板" value="standard" />
                    <el-option label="紧急模板" value="urgent" />
                    <el-option label="自定义模板" value="custom" />
                  </el-select>
                </el-form-item>
              </template>

              <!-- 子流程特有属性 -->
              <template v-if="selectedNode.type === 'subprocess'">
                <el-divider>子流程配置</el-divider>
                <el-form-item label="调用流程">
                  <el-select v-model="selectedNode.subProcessId">
                    <el-option label="财务审批子流程" value="sub_finance" />
                    <el-option label="风控评估子流程" value="sub_risk" />
                    <el-option label="合规审核子流程" value="sub_compliance" />
                  </el-select>
                </el-form-item>
                <el-form-item label="参数传递">
                  <el-input
                    v-model="selectedNode.variables"
                    type="textarea"
                    :rows="2"
                    placeholder="例如：{&quot;amount&quot;: &quot;${amount}&quot;, &quot;dept&quot;: &quot;${dept}&quot;}"
                  />
                </el-form-item>
              </template>

              <el-form-item label="节点描述">
                <el-input v-model="selectedNode.description" type="textarea" :rows="2" />
              </el-form-item>
            </el-form>

            <el-divider>流转连线</el-divider>
            <div class="connection-actions">
              <el-button size="small" @click="handleAddConnection">
                <el-icon><Plus /></el-icon>
                添加连线
              </el-button>
              <el-button size="small" type="danger" @click="handleDeleteConnection">
                <el-icon><Delete /></el-icon>
                删除选中连线
              </el-button>
            </div>
          </el-card>
        </div>
      </div>

      <template #footer>
        <el-button @click="designerVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleSaveAndPublish">保存并发布</el-button>
      </template>
    </el-dialog>

    <!-- 流程实例对话框 -->
    <el-dialog v-model="instancesVisible" :title="`流程实例 - ${currentWorkflow?.name}`" width="80%">
      <el-table :data="instances" stripe>
        <el-table-column prop="instanceId" label="实例ID" width="200" />
        <el-table-column prop="businessKey" label="业务编号" width="180" />
        <el-table-column prop="startUser" label="发起人" width="120" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="currentNode" label="当前节点" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getInstanceStatusColor(row.status)">
              {{ getInstanceStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewInstanceDetail(row)">
              查看详情
            </el-button>
            <el-button
              link
              type="danger"
              size="small"
              @click="handleTerminateInstance(row)"
              v-if="row.status === 'running'"
            >
              终止
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 创建/编辑流程对话框 -->
    <el-dialog v-model="formVisible" :title="formTitle" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="流程名称">
          <el-input v-model="form.name" placeholder="请输入流程名称" />
        </el-form-item>
        <el-form-item label="流程标识">
          <el-input v-model="form.key" placeholder="请输入流程标识（英文）" />
        </el-form-item>
        <el-form-item label="流程分类">
          <el-select v-model="form.category" placeholder="请选择">
            <el-option label="财务预警" value="财务预警" />
            <el-option label="交易预警" value="交易预警" />
            <el-option label="合规预警" value="合规预警" />
            <el-option label="风险预警" value="风险预警" />
          </el-select>
        </el-form-item>
        <el-form-item label="流程描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveForm">下一步：设计流程</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, VideoPlay, VideoPause, User, Share, Grid, Bell, Files, Close,
  DocumentCopy, Delete
} from '@element-plus/icons-vue'

// 流程列表数据
const workflows = ref([
  {
    id: 1,
    name: '财务预警审批流程',
    key: 'finance_alert_flow',
    category: '财务预警',
    version: '1.0',
    nodes: 5,
    status: 'active',
    updateTime: '2024-01-15 14:30:00',
    description: '财务预警的标准审批流程'
  },
  {
    id: 2,
    name: '高风险预警处理流程',
    key: 'high_risk_flow',
    category: '风险预警',
    version: '2.1',
    nodes: 7,
    status: 'active',
    updateTime: '2024-01-14 10:20:00',
    description: '高风险预警的多级审批流程'
  },
  {
    id: 3,
    name: '合规预警审核流程',
    key: 'compliance_flow',
    category: '合规预警',
    version: '1.0',
    nodes: 4,
    status: 'draft',
    updateTime: '2024-01-13 16:45:00',
    description: '合规预警的快速审核流程'
  }
])

// 流程实例数据
const instances = ref([
  {
    instanceId: 'INS20240115001',
    businessKey: 'ALT20240115001',
    startUser: '系统',
    startTime: '2024-01-15 10:30:00',
    currentNode: '部门审核',
    status: 'running'
  },
  {
    instanceId: 'INS20240114002',
    businessKey: 'ALT20240114002',
    startUser: '系统',
    startTime: '2024-01-14 09:15:00',
    currentNode: '已完成',
    status: 'completed'
  }
])

// 对话框状态
const designerVisible = ref(false)
const instancesVisible = ref(false)
const formVisible = ref(false)
const formTitle = ref('创建流程')
const currentWorkflow = ref(null)

// 表单数据
const form = ref({
  name: '',
  key: '',
  category: '',
  description: ''
})

// 流程设计器数据
const canvasWidth = ref(1200)
const canvasHeight = ref(600)
const nodes = ref([])
const connections = ref([])
const selectedNodeId = ref(null)
const selectedNode = ref(null)

// 拖拽相关
const isDragging = ref(false)
const dragOffset = ref({ x: 0, y: 0 })

// 辅助函数
const getCategoryColor = (category) => {
  const map = {
    '财务预警': 'danger',
    '交易预警': 'warning',
    '合规预警': 'primary',
    '风险预警': 'success'
  }
  return map[category] || 'info'
}

const getNodeIcon = (type) => {
  const map = {
    'start': VideoPlay,
    'end': VideoPause,
    'approval': User,
    'condition': Share,
    'parallel': Grid,
    'notice': Bell,
    'subprocess': Files
  }
  return map[type] || User
}

const getNodeTypeText = (type) => {
  const map = {
    'start': '开始',
    'end': '结束',
    'approval': '审批',
    'condition': '条件网关',
    'parallel': '并行网关',
    'notice': '通知',
    'subprocess': '子流程'
  }
  return map[type] || type
}

const getNodeById = (id) => {
  return nodes.value.find(n => n.id === id) || { x: 0, y: 0 }
}

const getInstanceStatusColor = (status) => {
  const map = {
    'running': 'warning',
    'completed': 'success',
    'terminated': 'danger',
    'suspended': 'info'
  }
  return map[status] || 'info'
}

const getInstanceStatusText = (status) => {
  const map = {
    'running': '运行中',
    'completed': '已完成',
    'terminated': '已终止',
    'suspended': '已挂起'
  }
  return map[status] || status
}

// 操作函数
const handleCreate = () => {
  formTitle.value = '创建流程'
  form.value = {
    name: '',
    key: '',
    category: '',
    description: ''
  }
  formVisible.value = true
}

const handleEdit = (row) => {
  formTitle.value = '编辑流程'
  form.value = { ...row }
  formVisible.value = true
}

const handleSaveForm = () => {
  if (!form.value.name || !form.value.key) {
    ElMessage.warning('请填写流程名称和标识')
    return
  }
  formVisible.value = false

  // 初始化流程设计器
  currentWorkflow.value = { ...form.value, version: '1.0' }
  nodes.value = [
    {
      id: 'start_1',
      name: '开始',
      type: 'start',
      x: 50,
      y: 250,
      description: '流程开始'
    },
    {
      id: 'end_1',
      name: '结束',
      type: 'end',
      x: 1000,
      y: 250,
      description: '流程结束'
    }
  ]
  connections.value = []
  selectedNodeId.value = null
  selectedNode.value = null
  designerVisible.value = true
}

const handleDesign = (row) => {
  currentWorkflow.value = row
  // 加载已有流程设计（模拟）
  nodes.value = [
    {
      id: 'start_1',
      name: '开始',
      type: 'start',
      x: 50,
      y: 250,
      description: '流程开始'
    },
    {
      id: 'approval_1',
      name: '部门审核',
      type: 'approval',
      x: 250,
      y: 250,
      assignType: 'role',
      assignees: ['role:dept'],
      signType: 'or',
      timeout: 24,
      timeoutAction: 'remind',
      description: '部门负责人审核'
    },
    {
      id: 'approval_2',
      name: '财务复核',
      type: 'approval',
      x: 500,
      y: 250,
      assignType: 'role',
      assignees: ['role:finance'],
      signType: 'and',
      timeout: 48,
      timeoutAction: 'escalate',
      description: '财务部门复核'
    },
    {
      id: 'end_1',
      name: '结束',
      type: 'end',
      x: 1000,
      y: 250,
      description: '流程结束'
    }
  ]
  connections.value = [
    { from: 'start_1', to: 'approval_1' },
    { from: 'approval_1', to: 'approval_2' },
    { from: 'approval_2', to: 'end_1' }
  ]
  designerVisible.value = true
}

const handleAddNode = (type) => {
  const id = `${type}_${Date.now()}`
  const typeNames = {
    'start': '开始',
    'end': '结束',
    'approval': '审批',
    'condition': '条件',
    'parallel': '并行',
    'notice': '通知',
    'subprocess': '子流程'
  }

  nodes.value.push({
    id,
    name: typeNames[type] + '节点',
    type,
    x: 200 + Math.random() * 600,
    y: 100 + Math.random() * 400,
    description: ''
  })

  ElMessage.success(`已添加${typeNames[type]}节点`)
}

const handleDeleteNode = (node) => {
  ElMessageBox.confirm(`确定删除节点"${node.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = nodes.value.findIndex(n => n.id === node.id)
    nodes.value.splice(index, 1)
    // 删除相关连线
    connections.value = connections.value.filter(c => c.from !== node.id && c.to !== node.id)
    if (selectedNodeId.value === node.id) {
      selectedNodeId.value = null
      selectedNode.value = null
    }
    ElMessage.success('删除成功')
  })
}

const handleSelectNode = (node) => {
  selectedNodeId.value = node.id
  selectedNode.value = node
}

const startDrag = (event, node) => {
  if (node.type === 'start' || node.type === 'end') return

  isDragging.value = true
  dragOffset.value = {
    x: event.clientX - node.x,
    y: event.clientY - node.y
  }

  const handleMouseMove = (e) => {
    if (!isDragging.value) return
    node.x = e.clientX - dragOffset.value.x
    node.y = e.clientY - dragOffset.value.y
  }

  const handleMouseUp = () => {
    isDragging.value = false
    document.removeEventListener('mousemove', handleMouseMove)
    document.removeEventListener('mouseup', handleMouseUp)
  }

  document.addEventListener('mousemove', handleMouseMove)
  document.addEventListener('mouseup', handleMouseUp)
}

const handleAddConnection = () => {
  if (!selectedNodeId.value) {
    ElMessage.warning('请先选择源节点')
    return
  }
  ElMessage.info('请点击目标节点以建立连线')
  // 这里应该实现连线交互逻辑
}

const handleDeleteConnection = () => {
  ElMessage.info('请先选择要删除的连线')
}

const handleSaveDesign = () => {
  ElMessage.success('流程设计已保存')
}

const handleSaveAndPublish = () => {
  ElMessage.success('流程已发布')
  designerVisible.value = false
}

const handleViewInstances = (row) => {
  currentWorkflow.value = row
  instancesVisible.value = true
}

const handleViewInstanceDetail = (row) => {
  ElMessage.info('查看实例详情：' + row.instanceId)
}

const handleTerminateInstance = (row) => {
  ElMessageBox.confirm(`确定终止流程实例"${row.instanceId}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('流程实例已终止')
  })
}

const handlePublish = (row) => {
  ElMessageBox.confirm(`确定发布流程"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 'active'
    ElMessage.success('流程已发布')
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除流程"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = workflows.value.findIndex(item => item.id === row.id)
    workflows.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}
</script>

<style scoped lang="scss">
.workflow-config {
  .list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .workflow-designer {
    height: 700px;
    display: flex;
    flex-direction: column;

    .designer-toolbar {
      padding: 10px;
      background: #f5f7fa;
      border-radius: 4px;
      margin-bottom: 10px;
      display: flex;
      justify-content: space-between;
      align-items: center;

      .toolbar-left {
        .workflow-info {
          font-size: 16px;
          font-weight: 600;
        }
      }

      .toolbar-right {
        display: flex;
        gap: 10px;
        align-items: center;
      }
    }

    .designer-canvas {
      flex: 1;
      position: relative;
      background: #fff;
      border: 1px solid #dcdfe6;
      border-radius: 4px;
      overflow: hidden;

      .connections-layer {
        position: absolute;
        top: 0;
        left: 0;
        pointer-events: none;
      }

      .flow-node {
        position: absolute;
        width: 120px;
        background: #fff;
        border: 2px solid #dcdfe6;
        border-radius: 8px;
        padding: 10px;
        cursor: pointer;
        transition: all 0.3s;

        &:hover {
          border-color: #409eff;
          box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
        }

        &.node-selected {
          border-color: #409eff;
          background: #ecf5ff;
        }

        .node-icon {
          width: 40px;
          height: 40px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          margin: 0 auto 10px;

          &.node-type-start {
            background: #67c23a;
            color: #fff;
          }

          &.node-type-end {
            background: #f56c6c;
            color: #fff;
          }

          &.node-type-approval {
            background: #409eff;
            color: #fff;
          }

          &.node-type-condition {
            background: #e6a23c;
            color: #fff;
          }

          &.node-type-parallel {
            background: #909399;
            color: #fff;
          }

          &.node-type-notice {
            background: #f0f9ff;
            color: #409eff;
          }

          &.node-type-subprocess {
            background: #d9ecff;
            color: #409eff;
          }
        }

        .node-content {
          text-align: center;

          .node-title {
            font-size: 14px;
            font-weight: 600;
            margin-bottom: 4px;
          }

          .node-type {
            font-size: 12px;
            color: #909399;
          }
        }

        .node-delete {
          position: absolute;
          top: -8px;
          right: -8px;
          display: none;
        }

        &:hover .node-delete {
          display: block;
        }
      }
    }

    .node-properties {
      width: 350px;
      margin-left: 10px;
      overflow-y: auto;

      .connection-actions {
        display: flex;
        gap: 10px;
      }
    }
  }
}
</style>
