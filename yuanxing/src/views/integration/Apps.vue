<template>
  <div class="apps">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>应用接入管理</span>
          <div class="header-actions">
            <el-button @click="handleAddGroup">
              <el-icon><FolderAdd /></el-icon>
              新建分组
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              接入新应用
            </el-button>
          </div>
        </div>
      </template>

      <!-- 分组标签页 -->
      <el-tabs v-model="activeGroup" type="card" closable @tab-remove="handleRemoveGroup">
        <el-tab-pane label="全部" name="all">
          <template #label>
            <span>全部</span>
            <el-badge :value="getAllApps().length" class="tab-badge" />
          </template>
        </el-tab-pane>
        <el-tab-pane
          v-for="group in groups"
          :key="group.id"
          :label="group.name"
          :name="group.id"
        >
          <template #label>
            <span>{{ group.name }}</span>
            <el-badge :value="getAppsByGroup(group.id).length" class="tab-badge" />
          </template>
        </el-tab-pane>
      </el-tabs>

      <!-- 分组操作栏 -->
      <div v-if="activeGroup !== 'all'" class="group-actions">
        <el-alert type="info" :closable="false" show-icon>
          <template #title>
            <span>当前分组：{{ getCurrentGroupName() }} | 共 {{ getAppsByGroup(activeGroup).length }} 个应用</span>
          </template>
        </el-alert>
        <div class="group-buttons">
          <el-button size="small" @click="handleEditGroup">
            <el-icon><Edit /></el-icon>
            编辑分组
          </el-button>
          <el-button size="small" type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加到此分组
          </el-button>
        </div>
      </div>

      <!-- 应用列表 -->
      <el-table :data="displayedApps" stripe>
        <el-table-column prop="name" label="应用名称" width="220" />
        <el-table-column prop="type" label="应用类型" width="150">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="accessUrl" label="访问地址" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.accessUrl" class="url-text">
              <el-icon><Link /></el-icon>
              {{ formatUrl(row.accessUrl) }}
            </span>
            <span v-else class="text-gray">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="menuLocation" label="菜单位置" width="200">
          <template #default="{ row }">
            <el-tag v-if="row.menuLocation" type="info" size="small">
              {{ formatMenuLocation(row.menuLocation) }}
            </el-tag>
            <span v-else class="text-gray">未配置</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              active-value="启用"
              inactive-value="停用"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="lastAccess" label="最后访问" width="180" />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleConfig(row)">配置</el-button>
            <el-button link type="primary" size="small" @click="handleViewKey(row)">密钥</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 分组编辑对话框 -->
    <el-dialog v-model="groupVisible" :title="groupDialogTitle" width="500px">
      <el-form :model="groupForm" label-width="120px">
        <el-form-item label="分组名称" required>
          <el-input v-model="groupForm.name" placeholder="请输入分组名称（如：BI系统、ERP系统）" />
        </el-form-item>
        <el-form-item label="分组描述">
          <el-input v-model="groupForm.description" type="textarea" :rows="3" placeholder="请输入分组描述" />
        </el-form-item>
        <el-form-item label="排序序号">
          <el-input-number v-model="groupForm.order" :min="1" :max="99" />
          <div class="form-tip">数字越小，排序越靠前</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="groupVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveGroup">保存</el-button>
      </template>
    </el-dialog>

    <!-- 应用配置对话框 -->
    <el-dialog v-model="configVisible" title="应用配置" width="800px">
      <el-form :model="appForm" label-width="140px">
        <!-- 基本信息 -->
        <el-divider content-position="left">基本信息</el-divider>
        <el-form-item label="应用名称">
          <el-input v-model="appForm.name" placeholder="请输入应用名称" />
        </el-form-item>
        <el-form-item label="应用类型">
          <el-select v-model="appForm.type" placeholder="请选择应用类型" @change="handleTypeChange">
            <el-option label="Web应用" value="Web应用" />
            <el-option label="移动应用" value="移动应用" />
            <el-option label="桌面应用" value="桌面应用" />
            <el-option label="服务" value="服务" />
            <el-option label="BI报表" value="BI报表" />
            <el-option label="外部系统" value="外部系统" />
          </el-select>
        </el-form-item>

        <!-- BI报表/外部系统专用配置 -->
        <template v-if="appForm.type === 'BI报表' || appForm.type === '外部系统'">
          <el-divider content-position="left">访问配置</el-divider>
          <el-form-item label="访问地址" required>
            <el-input v-model="appForm.accessUrl" placeholder="请输入报表或系统的访问URL">
              <template #prepend>
                <el-icon><Link /></el-icon>
              </template>
            </el-input>
            <div class="form-tip">
              示例：https://bi.gientechai.com/shareChart/#/shareChart/xxx
            </div>
          </el-form-item>
          <el-form-item label="集成方式">
            <el-radio-group v-model="appForm.integrationMode">
              <el-radio label="iframe">iframe嵌入</el-radio>
              <el-radio label="newWindow">新窗口打开</el-radio>
              <el-radio label="redirect">页面跳转</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="是否需要认证" v-if="appForm.type === 'BI报表'">
            <el-switch v-model="appForm.requireAuth" active-text="是" inactive-text="否" />
          </el-form-item>
        </template>

        <!-- 普通应用配置 -->
        <template v-else>
          <el-form-item label="回调地址">
            <el-input v-model="appForm.callbackUrl" placeholder="请输入回调地址" />
          </el-form-item>
          <el-form-item label="权限范围">
            <el-checkbox-group v-model="appForm.scopes">
              <el-checkbox label="read">读取数据</el-checkbox>
              <el-checkbox label="write">写入数据</el-checkbox>
              <el-checkbox label="admin">管理权限</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          <el-form-item label="IP白名单">
            <el-input v-model="appForm.ipWhitelist" type="textarea" :rows="3" placeholder="每行一个IP地址" />
          </el-form-item>
        </template>

        <!-- 菜单配置 -->
        <el-divider content-position="left">菜单配置</el-divider>
        <el-form-item label="显示在菜单">
          <el-switch v-model="appForm.showInMenu" />
          <div class="form-tip">开启后，该应用会显示在系统菜单中</div>
        </el-form-item>

        <template v-if="appForm.showInMenu">
          <el-form-item label="菜单位置" required>
            <el-cascader
              v-model="appForm.menuLocation"
              :options="menuOptions"
              :props="{ checkStrictly: true, emitPath: false }"
              placeholder="请选择菜单位置"
              clearable
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="自定义目录">
            <el-input v-model="appForm.customMenu" placeholder="可选：输入自定义菜单名称">
              <template #prepend>自定义</template>
            </el-input>
            <div class="form-tip">
              如需要创建新的菜单目录，请在此输入目录名称（例如："外部应用"）
            </div>
          </el-form-item>

          <el-form-item label="菜单图标">
            <el-select v-model="appForm.menuIcon" placeholder="请选择图标">
              <el-option label="图表" value="DataAnalysis" />
              <el-option label="文档" value="Document" />
              <el-option label="设置" value="Setting" />
              <el-option label="链接" value="Link" />
              <el-option label="仪表板" value="Monitor" />
              <el-option label="工具" value="Tools" />
            </el-select>
          </el-form-item>

          <el-form-item label="排序序号">
            <el-input-number v-model="appForm.menuOrder" :min="1" :max="99" />
            <div class="form-tip">数字越小，排序越靠前</div>
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="configVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 密钥查看对话框 -->
    <el-dialog v-model="keyVisible" title="应用密钥" width="600px">
      <el-alert title="请妥善保管密钥信息" type="warning" :closable="false" style="margin-bottom: 20px" />
      <el-descriptions :column="1" border>
        <el-descriptions-item label="App ID">{{ currentApp?.appId }}</el-descriptions-item>
        <el-descriptions-item label="App Secret">
          <el-input v-model="appSecret" readonly>
            <template #append>
              <el-button @click="handleCopy">复制</el-button>
            </template>
          </el-input>
        </el-descriptions-item>
        <el-descriptions-item label="访问令牌">
          <el-input v-model="accessToken" readonly>
            <template #append>
              <el-button @click="handleCopyToken">复制</el-button>
            </template>
          </el-input>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="keyVisible = false">关闭</el-button>
        <el-button type="warning" @click="handleRefreshToken">刷新令牌</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Link, FolderAdd, Edit } from '@element-plus/icons-vue'

// 分组数据
const groups = ref([
  { id: 'bi', name: 'BI系统', description: '来自BI工具的各类报表', order: 1 },
  { id: 'erp', name: 'ERP系统', description: 'ERP相关集成应用', order: 2 },
  { id: 'external', name: '外部系统', description: '第三方外部系统', order: 3 },
  { id: 'internal', name: '内部应用', description: '内部自建应用', order: 4 }
])

const activeGroup = ref('all')
const groupVisible = ref(false)
const groupDialogTitle = ref('')
const groupForm = ref({
  id: '',
  name: '',
  description: '',
  order: 1
})

// 菜单选项（与Layout.vue中的菜单结构对应）
const menuOptions = ref([
  {
    value: 'analysis',
    label: '自助分析',
    children: [
      { value: '/analysis/indicators', label: '指标管理' },
      { value: '/analysis/chart-components', label: '组件化图表库' },
      { value: '/analysis/indicator-market', label: '指标超市' },
      { value: '/analysis/report-query', label: '报表查询' },
      { value: '/analysis/financial-analysis', label: '财务分析' }
    ]
  },
  {
    value: 'regulatory',
    label: '穿透式监管',
    children: [
      { value: '/regulatory/overview', label: '监管总览' },
      { value: '/regulatory/false-trade', label: '虚假贸易识别' },
      { value: '/regulatory/related-party', label: '关联交易监测' },
      { value: '/regulatory/fund-flow', label: '资金流向追踪' },
      { value: '/regulatory/wide-tables', label: '宽表管理' }
    ]
  },
  {
    value: 'risk',
    label: '全面风险管理',
    children: [
      { value: '/risk/dashboard', label: '全风驾驶舱' },
      { value: '/risk/credit-risk', label: '信用风险' },
      { value: '/risk/market-risk', label: '市场风险' },
      { value: '/risk/liquidity-risk', label: '流动性风险' },
      { value: '/risk/operational-risk', label: '操作风险' }
    ]
  },
  {
    value: 'alerts',
    label: '消息中心',
    children: [
      { value: '/alerts/dashboard', label: '预警看板' },
      { value: '/alerts/workbench', label: '预警工作台' },
      { value: '/alerts/tasks', label: '待办任务' }
    ]
  },
  {
    value: 'data',
    label: '数据管理',
    children: [
      { value: '/data/indicators', label: '指标定义' },
      { value: '/data/sources', label: '数据源管理' },
      { value: '/data/dimensions', label: '维度管理' },
      { value: '/data/manager', label: '数据管理器' }
    ]
  },
  {
    value: 'rules',
    label: '规则管理',
    children: [
      { value: '/rules/config', label: '规则配置' },
      { value: '/rules/scripts', label: '脚本与调度' },
      { value: '/rules/results', label: '规则结果查询' }
    ]
  },
  {
    value: 'system',
    label: '系统管理',
    children: [
      { value: '/system/users', label: '用户管理' },
      { value: '/system/roles', label: '角色管理' },
      { value: '/system/auth-management', label: '权限管理' },
      { value: '/system/audit-log', label: '审计日志' },
      { value: '/system/system-monitor', label: '系统监控' }
    ]
  },
  {
    value: 'integration',
    label: '集成管理',
    children: [
      { value: '/integration/apps', label: '应用接入' },
      { value: '/integration/external-partner', label: '外部合作方' }
    ]
  },
  {
    value: 'config',
    label: '配置中心',
    children: [
      { value: '/config/system', label: '系统配置' },
      { value: '/config/workflow', label: '工作流配置' },
      { value: '/config/ai-config', label: 'AI配置' },
      { value: '/config/topic-config', label: '专题配置' },
      { value: '/config/homepage-config', label: '首页配置' }
    ]
  }
])

const apps = ref([
  // BI系统分组下的应用
  {
    id: 1,
    name: 'BI风险分析仪表板',
    type: 'BI报表',
    appId: 'app_bi_001',
    groupId: 'bi',
    status: '启用',
    lastAccess: '2024-12-20 10:00:00',
    accessUrl: 'https://bi.gientechai.com/shareChart/#/shareChart/1fbfe5d2c333496495750bf2a1fc7fac?type=NONE',
    integrationMode: 'iframe',
    requireAuth: false,
    menuLocation: '/analysis/report-query',
    showInMenu: true,
    menuIcon: 'DataAnalysis',
    menuOrder: 5
  },
  {
    id: 2,
    name: 'BI财务分析报表',
    type: 'BI报表',
    appId: 'app_bi_002',
    groupId: 'bi',
    status: '启用',
    lastAccess: '2024-12-19 15:30:00',
    accessUrl: 'https://bi.gientechai.com/shareChart/#/shareChart/financial-analysis?type=NONE',
    integrationMode: 'iframe',
    requireAuth: false,
    menuLocation: '/analysis/financial-analysis',
    showInMenu: true,
    menuIcon: 'Monitor',
    menuOrder: 6
  },
  {
    id: 3,
    name: 'BI运营监控大屏',
    type: 'BI报表',
    appId: 'app_bi_003',
    groupId: 'bi',
    status: '启用',
    lastAccess: '2024-12-18 09:20:00',
    accessUrl: 'https://bi.gientechai.com/shareChart/#/shareChart/operation-monitor?type=NONE',
    integrationMode: 'newWindow',
    requireAuth: true,
    menuLocation: '/regulatory/overview',
    showInMenu: false,
    menuIcon: 'DataAnalysis',
    menuOrder: 7
  },
  {
    id: 4,
    name: 'BI客户行为分析',
    type: 'BI报表',
    appId: 'app_bi_004',
    groupId: 'bi',
    status: '停用',
    lastAccess: '2024-12-15 14:50:00',
    accessUrl: 'https://bi.gientechai.com/shareChart/#/shareChart/customer-behavior?type=NONE',
    integrationMode: 'iframe',
    requireAuth: false,
    menuLocation: '',
    showInMenu: false,
    menuIcon: 'DataAnalysis',
    menuOrder: 8
  },
  // ERP系统分组下的应用
  {
    id: 101,
    name: 'ERP系统集成',
    type: '服务',
    appId: 'app_erp_001',
    groupId: 'erp',
    status: '启用',
    lastAccess: '2024-01-15 10:30:00',
    callbackUrl: 'https://erp.example.com/callback',
    menuLocation: '/data/sources',
    showInMenu: false
  },
  {
    id: 102,
    name: 'ERP数据同步服务',
    type: '服务',
    appId: 'app_erp_002',
    groupId: 'erp',
    status: '启用',
    lastAccess: '2024-01-14 16:20:00',
    callbackUrl: 'https://erp.example.com/sync/callback',
    menuLocation: '/data/manager',
    showInMenu: false
  },
  // 外部系统分组下的应用
  {
    id: 201,
    name: '第三方征信系统',
    type: '外部系统',
    appId: 'app_ext_001',
    groupId: 'external',
    status: '启用',
    lastAccess: '2024-12-20 11:00:00',
    accessUrl: 'https://credit.example.com/api/query',
    integrationMode: 'redirect',
    requireAuth: true,
    menuLocation: '/integration/external-partner',
    showInMenu: false,
    menuIcon: 'Link',
    menuOrder: 10
  },
  // 内部应用分组
  {
    id: 301,
    name: '移动端应用',
    type: '移动应用',
    appId: 'app_mobile_001',
    groupId: 'internal',
    status: '启用',
    lastAccess: '2024-01-15 09:15:00',
    callbackUrl: 'https://mobile.example.com/callback',
    menuLocation: null,
    showInMenu: false
  },
  {
    id: 302,
    name: '报表系统',
    type: 'Web应用',
    appId: 'app_web_001',
    groupId: 'internal',
    status: '停用',
    lastAccess: '2024-01-14 16:45:00',
    callbackUrl: 'https://report.example.com/callback',
    menuLocation: null,
    showInMenu: false
  }
])

const configVisible = ref(false)
const keyVisible = ref(false)
const currentApp = ref(null)
const appSecret = ref('sk_live_xxxxxxxxxxxxxxxx')
const accessToken = ref('pat_xxxxxxxxxxxxxxxx')

const appForm = ref({
  name: '',
  type: '',
  callbackUrl: '',
  accessUrl: '',
  integrationMode: 'iframe',
  requireAuth: false,
  scopes: [],
  ipWhitelist: '',
  showInMenu: false,
  menuLocation: '',
  customMenu: '',
  menuIcon: 'Link',
  menuOrder: 10,
  groupId: ''
})

// 计算属性：显示的应用列表
const displayedApps = computed(() => {
  if (activeGroup.value === 'all') {
    return apps.value
  }
  return getAppsByGroup(activeGroup.value)
})

// 获取所有应用数量
const getAllApps = () => {
  return apps.value
}

// 根据分组获取应用
const getAppsByGroup = (groupId) => {
  return apps.value.filter(app => app.groupId === groupId)
}

// 获取当前分组名称
const getCurrentGroupName = () => {
  const group = groups.value.find(g => g.id === activeGroup.value)
  return group ? group.name : ''
}

// 格式化URL显示
const formatUrl = (url) => {
  if (!url) return '-'
  if (url.length > 50) {
    return url.substring(0, 50) + '...'
  }
  return url
}

// 格式化菜单位置显示
const formatMenuLocation = (location) => {
  if (!location) return '未配置'
  const locationMap = {
    '/analysis/indicators': '自助分析 > 指标管理',
    '/analysis/chart-components': '自助分析 > 图表库',
    '/analysis/indicator-market': '自助分析 > 指标超市',
    '/analysis/report-query': '自助分析 > 报表查询',
    '/analysis/financial-analysis': '自助分析 > 财务分析',
    '/regulatory/overview': '穿透式监管 > 监管总览',
    '/regulatory/false-trade': '穿透式监管 > 虚假贸易',
    '/regulatory/related-party': '穿透式监管 > 关联交易',
    '/data/sources': '数据管理 > 数据源',
    '/integration/external-partner': '集成管理 > 外部合作方'
  }
  return locationMap[location] || location
}

const handleAdd = () => {
  appForm.value = {
    name: '',
    type: '',
    callbackUrl: '',
    accessUrl: '',
    integrationMode: 'iframe',
    requireAuth: false,
    scopes: [],
    ipWhitelist: '',
    showInMenu: false,
    menuLocation: '',
    customMenu: '',
    menuIcon: 'Link',
    menuOrder: 10,
    groupId: activeGroup.value === 'all' ? '' : activeGroup.value
  }
  currentApp.value = null
  configVisible.value = true
}

// 分组管理方法
const handleAddGroup = () => {
  groupForm.value = {
    id: '',
    name: '',
    description: '',
    order: groups.value.length + 1
  }
  groupDialogTitle.value = '新建分组'
  groupVisible.value = true
}

const handleEditGroup = () => {
  const group = groups.value.find(g => g.id === activeGroup.value)
  if (group) {
    groupForm.value = { ...group }
    groupDialogTitle.value = '编辑分组'
    groupVisible.value = true
  }
}

const handleSaveGroup = () => {
  if (!groupForm.value.name) {
    ElMessage.warning('请输入分组名称')
    return
  }

  if (groupForm.value.id) {
    // 编辑现有分组
    const index = groups.value.findIndex(g => g.id === groupForm.value.id)
    if (index !== -1) {
      groups.value[index] = { ...groupForm.value }
      ElMessage.success('分组已更新')
    }
  } else {
    // 新建分组
    groups.value.push({
      id: 'group_' + Date.now(),
      ...groupForm.value
    })
    ElMessage.success('分组已创建')
  }

  groupVisible.value = false
}

const handleRemoveGroup = (targetName) => {
  if (targetName === 'all') {
    ElMessage.warning('不能删除"全部"标签')
    return
  }

  const group = groups.value.find(g => g.id === targetName)
  const appsInGroup = getAppsByGroup(targetName)

  ElMessageBox.confirm(
    `确定要删除分组"${group?.name}"吗？该分组下的 ${appsInGroup.length} 个应用将移动到"内部应用"分组。`,
    '删除分组',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // 将该分组下的应用移动到internal分组
    appsInGroup.forEach(app => {
      app.groupId = 'internal'
    })

    // 删除分组
    const index = groups.value.findIndex(g => g.id === targetName)
    groups.value.splice(index, 1)

    // 如果删除的是当前选中的分组，切换到"全部"
    if (activeGroup.value === targetName) {
      activeGroup.value = 'all'
    }

    ElMessage.success('分组已删除')
  }).catch(() => {})
}

const handleConfig = (row) => {
  currentApp.value = row
  appForm.value = {
    ...row,
    scopes: row.scopes || ['read'],
    showInMenu: row.showInMenu || false,
    menuLocation: row.menuLocation || '',
    customMenu: row.customMenu || '',
    menuIcon: row.menuIcon || 'Link',
    menuOrder: row.menuOrder || 10,
    groupId: row.groupId || ''
  }
  configVisible.value = true
}

const handleTypeChange = (type) => {
  // 切换应用类型时，清空特定字段
  if (type === 'BI报表' || type === '外部系统') {
    appForm.value.callbackUrl = ''
    appForm.value.scopes = []
    appForm.value.ipWhitelist = ''
  } else {
    appForm.value.accessUrl = ''
    appForm.value.integrationMode = 'iframe'
    appForm.value.requireAuth = false
  }
}

const handleSave = () => {
  if (currentApp.value) {
    const index = apps.value.findIndex((a) => a.id === currentApp.value.id)
    apps.value[index] = { ...apps.value[index], ...appForm.value }
    ElMessage.success('配置已更新')
  } else {
    apps.value.push({
      id: Date.now(),
      ...appForm.value,
      appId: `app_${Date.now()}`,
      status: '启用',
      lastAccess: '-'
    })
    ElMessage.success('应用已添加')
  }
  configVisible.value = false
}

const handleViewKey = (row) => {
  currentApp.value = row
  keyVisible.value = true
}

const handleCopy = () => {
  navigator.clipboard.writeText(appSecret.value)
  ElMessage.success('App Secret已复制')
}

const handleCopyToken = () => {
  navigator.clipboard.writeText(accessToken.value)
  ElMessage.success('访问令牌已复制')
}

const handleRefreshToken = () => {
  accessToken.value = `pat_${Date.now()}`
  ElMessage.success('令牌已刷新')
}

const handleStatusChange = (row) => {
  ElMessage.success(`应用"${row.name}"已${row.status}`)
}

const getTypeColor = (type) => {
  const colorMap = {
    'BI报表': 'danger',
    '外部系统': 'warning',
    'Web应用': 'primary',
    '移动应用': 'success',
    '桌面应用': 'info',
    '服务': ''
  }
  return colorMap[type] || ''
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除应用"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = apps.value.findIndex((a) => a.id === row.id)
    apps.value.splice(index, 1)
    ElMessage.success('应用已删除')
  })
}
</script>

<style scoped lang="scss">
.apps {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-actions {
      display: flex;
      gap: 12px;
    }
  }

  .tab-badge {
    margin-left: 8px;
  }

  .group-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    gap: 16px;

    .el-alert {
      flex: 1;
    }

    .group-buttons {
      display: flex;
      gap: 8px;
    }
  }

  .text-gray {
    color: #909399;
    font-size: 12px;
  }

  .url-text {
    display: flex;
    align-items: center;
    gap: 4px;
    color: #606266;
    font-size: 13px;

    .el-icon {
      color: #909399;
    }
  }

  .form-tip {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
    line-height: 1.5;
  }

  :deep(.el-divider) {
    margin: 16px 0;
  }

  :deep(.el-divider__text) {
    font-weight: 600;
    color: #303133;
  }

  :deep(.el-tabs__item) {
    display: flex;
    align-items: center;
  }
}
</style>
