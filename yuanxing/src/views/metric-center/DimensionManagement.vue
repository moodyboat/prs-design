<template>
  <div class="dimension-management">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-button :icon="ArrowLeft" @click="handleBack">返回</el-button>
        <h2 class="page-title">维度管理</h2>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="handleAddDimension">
          <el-icon><Plus /></el-icon>
          新建维度
        </el-button>
      </div>
    </div>

    <!-- 主内容区域 -->
    <div class="content-layout">
      <!-- 左侧维度列表 -->
      <div class="dimension-list-panel">
        <div class="panel-header">
          <h3>维度列表</h3>
          <div class="header-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索维度名称"
              prefix-icon="Search"
              clearable
              size="small"
              style="width: 200px"
            />
          </div>
        </div>

        <div class="dimension-list">
          <div
            v-for="dimension in filteredDimensions"
            :key="dimension.id"
            :class="['dimension-item', { 'active': selectedDimensionId === dimension.id }]"
            @click="selectDimension(dimension)"
          >
            <div class="item-header">
              <el-icon class="dimension-icon"><Grid /></el-icon>
              <span class="dimension-name">{{ dimension.name }}</span>
              <el-dropdown trigger="click" @command="(cmd) => handleDimensionAction(cmd, dimension)">
                <el-icon class="more-icon"><MoreFilled /></el-icon>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="edit">编辑</el-dropdown-item>
                    <el-dropdown-item command="copy">复制</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
            <div class="item-body">
              <p class="dimension-code">{{ dimension.code }}</p>
              <div class="dimension-bindings">
                <el-tag v-if="dimension.binding" size="small" type="success">
                  {{ dimension.binding.datasourceName }}.{{ dimension.binding.tableName }}
                </el-tag>
                <el-tag v-else size="small" type="info">未绑定</el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧维度详情 -->
      <div class="dimension-detail-panel">
        <div v-if="!selectedDimension" class="empty-state">
          <el-icon class="empty-icon"><Grid /></el-icon>
          <p>请选择左侧维度查看详情</p>
        </div>

        <div v-else class="detail-content">
          <!-- 维度基本信息 -->
          <div class="detail-section">
            <div class="section-header">
              <h3>基本信息</h3>
              <el-button v-if="!isEditing" type="primary" size="small" @click="startEdit">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <div v-else class="edit-actions">
                <el-button size="small" @click="cancelEdit">取消</el-button>
                <el-button type="primary" size="small" @click="saveDimension">保存</el-button>
              </div>
            </div>

            <el-form :model="dimensionForm" :rules="dimensionRules" ref="dimensionFormRef" label-width="120px">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="维度名称" prop="name">
                    <el-input
                      v-model="dimensionForm.name"
                      :disabled="!isEditing"
                      placeholder="请输入维度名称"
                      maxlength="50"
                      show-word-limit
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="维度编码" prop="code">
                    <el-input
                      v-model="dimensionForm.code"
                      :disabled="!isEditing"
                      placeholder="请输入维度编码（英文）"
                      maxlength="50"
                    />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="维度类型">
                <el-radio-group v-model="dimensionForm.type" :disabled="!isEditing">
                  <el-radio value="standard">标准维度</el-radio>
                  <el-radio value="time">时间维度</el-radio>
                  <el-radio value="geography">地理维度</el-radio>
                  <el-radio value="custom">自定义维度</el-radio>
                </el-radio-group>
              </el-form-item>

              <el-form-item label="数据类型">
                <el-select v-model="dimensionForm.dataType" :disabled="!isEditing" placeholder="请选择数据类型">
                  <el-option label="字符串" value="string" />
                  <el-option label="整数" value="integer" />
                  <el-option label="长整数" value="bigint" />
                  <el-option label="小数" value="decimal" />
                  <el-option label="日期" value="date" />
                  <el-option label="时间戳" value="timestamp" />
                  <el-option label="布尔" value="boolean" />
                </el-select>
              </el-form-item>

              <el-form-item label="描述">
                <el-input
                  v-model="dimensionForm.description"
                  :disabled="!isEditing"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入维度描述"
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>
            </el-form>
          </div>

          <!-- 数据源绑定 -->
          <div class="detail-section">
            <div class="section-header">
              <h3>数据源绑定</h3>
            </div>

            <el-form :model="dimensionForm" :rules="dimensionRules" ref="dimensionFormRef" label-width="120px">
              <el-form-item label="数据源" prop="datasourceId">
                <el-select
                  v-model="dimensionForm.datasourceId"
                  placeholder="请选择数据源"
                  style="width: 100%"
                  :disabled="!isEditing"
                  @change="handleDatasourceChange"
                >
                  <el-option
                    v-for="ds in datasourceList"
                    :key="ds.id"
                    :label="ds.name"
                    :value="ds.id"
                  />
                </el-select>
              </el-form-item>

              <el-form-item label="物理表" prop="tableName">
                <el-select
                  v-model="dimensionForm.tableName"
                  placeholder="请选择物理表"
                  style="width: 100%"
                  :disabled="!isEditing || !dimensionForm.datasourceId"
                  @change="handleTableChange"
                >
                  <el-option
                    v-for="table in currentTables"
                    :key="table.id"
                    :label="table.name"
                    :value="table.name"
                  />
                </el-select>
              </el-form-item>

              <!-- 字段列表 -->
              <el-form-item v-if="dimensionForm.tableName" label="字段列表" prop="dimensionFields">
                <div class="fields-table-wrapper">
                  <el-table
                    :data="currentTableFields"
                    border
                    stripe
                    size="small"
                    class="fields-table"
                  >
                    <el-table-column prop="name" label="字段名称" width="150" />
                    <el-table-column prop="name" label="数据库字段名称" width="150">
                      <template #default="{ row }">
                        <span class="field-code">{{ row.name }}</span>
                      </template>
                    </el-table-column>
                    <el-table-column prop="comment" label="维度显示名称" min-width="150">
                      <template #default="{ row }">
                        {{ row.comment || '-' }}
                      </template>
                    </el-table-column>
                    <el-table-column label="别名" width="150">
                      <template #default="{ row }">
                        <el-input
                          v-if="isFieldChecked(row.name)"
                          :model-value="getFieldAlias(row.name)"
                          @input="updateFieldAlias(row.name, $event)"
                          placeholder="请输入别名"
                          size="small"
                          :disabled="!isEditing"
                        />
                        <span v-else class="field-placeholder">-</span>
                      </template>
                    </el-table-column>
                    <el-table-column label="是否设为维度列" width="130" align="center">
                      <template #default="{ row }">
                        <el-switch
                          :model-value="isFieldChecked(row.name)"
                          @change="handleFieldCheck(row.name, $event)"
                          :disabled="!isEditing"
                          active-color="#13ce66"
                          inactive-color="#dfe4ed"
                        />
                      </template>
                    </el-table-column>
                    <el-table-column label="数据类型" width="120">
                      <template #default="{ row }">
                        <el-tag size="small" type="info">{{ row.type }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="120" fixed="right">
                      <template #default="{ row }">
                        <el-button
                          v-if="isFieldChecked(row.name)"
                          link
                          type="primary"
                          size="small"
                          @click="viewFieldValues(row)"
                        >
                          查看维度值
                        </el-button>
                      </template>
                    </el-table-column>
                  </el-table>

                  <div class="fields-table-footer">
                    <span class="fields-count">
                      已选择 <strong>{{ dimensionForm.dimensionFields.length }}</strong> 个维度字段
                    </span>
                  </div>
                </div>
              </el-form-item>
            </el-form>

            <!-- 绑定信息展示 -->
            <div v-if="!isEditing && selectedDimension && selectedDimension.binding" class="binding-info">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="数据源">{{ selectedDimension.binding.datasourceName }}</el-descriptions-item>
                <el-descriptions-item label="物理表">{{ selectedDimension.binding.tableName }}</el-descriptions-item>
                <el-descriptions-item label="维度字段" :span="2">
                  <el-tag
                    v-for="field in selectedDimension.binding.dimensionFields"
                    :key="field.name"
                    style="margin-right: 8px; margin-bottom: 4px"
                  >
                    {{ field.name }}{{ field.alias !== field.name ? ` AS ${field.alias}` : '' }}
                  </el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </div>

          <!-- SQL 预览 -->
          <div class="detail-section">
            <div class="section-header">
              <h3>SQL 示例</h3>
              <el-button size="small" @click="copySQL">复制 SQL</el-button>
            </div>

            <div class="sql-preview">
              <pre><code>{{ generateDimensionSQL() }}</code></pre>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 维度值查看对话框 -->
    <el-dialog
      v-model="showFieldValuesDialog"
      :title="`字段维度值 - ${currentField?.name}`"
      width="800px"
      :close-on-click-modal="false"
    >
      <div class="field-values-dialog">
        <el-descriptions :column="2" border class="field-info">
          <el-descriptions-item label="字段名称">{{ currentField?.name }}</el-descriptions-item>
          <el-descriptions-item label="数据类型">{{ currentField?.type }}</el-descriptions-item>
          <el-descriptions-item label="显示名称">{{ currentField?.comment || '-' }}</el-descriptions-item>
          <el-descriptions-item label="值数量">{{ fieldValues.length }}</el-descriptions-item>
        </el-descriptions>

        <div class="field-values-content">
          <div class="values-header">
            <span>维度值列表</span>
            <el-input
              v-model="valueSearchKeyword"
              placeholder="搜索维度值"
              prefix-icon="Search"
              clearable
              size="small"
              style="width: 200px"
            />
          </div>

          <el-table
            :data="filteredFieldValues"
            border
            stripe
            size="small"
            max-height="400"
            class="values-table"
          >
            <el-table-column type="index" label="序号" width="80" />
            <el-table-column prop="value" label="维度值" min-width="200">
              <template #default="{ row }">
                <span class="value-text">{{ row.value }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="count" label="记录数" width="120" align="right">
              <template #default="{ row }">
                <el-tag size="small" type="info">{{ row.count.toLocaleString() }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="percentage" label="占比" width="120" align="right">
              <template #default="{ row }">
                <span class="percentage-text">{{ row.percentage }}%</span>
              </template>
            </el-table-column>
          </el-table>

          <div class="values-footer">
            <span class="values-summary">
              共 <strong>{{ filteredFieldValues.length }}</strong> 个维度值
              <template v-if="valueSearchKeyword">
                （搜索结果）
              </template>
            </span>
          </div>
        </div>
      </div>

      <template #footer>
        <el-button @click="showFieldValuesDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft, Plus, Search, Grid, MoreFilled, Edit
} from '@element-plus/icons-vue'

const router = useRouter()

// 搜索关键词
const searchKeyword = ref('')

// 当前选中的维度ID
const selectedDimensionId = ref(null)

// 是否处于编辑模式
const isEditing = ref(false)

// 表单引用
const dimensionFormRef = ref()

// 维度值查看对话框
const showFieldValuesDialog = ref(false)
const currentField = ref(null)
const fieldValues = ref([])
const valueSearchKeyword = ref('')

// 过滤后的维度值
const filteredFieldValues = computed(() => {
  if (!valueSearchKeyword.value) return fieldValues.value
  return fieldValues.value.filter(item =>
    String(item.value).toLowerCase().includes(valueSearchKeyword.value.toLowerCase())
  )
})

// 数据源列表
const datasourceList = ref([
  {
    id: 'mysql',
    name: 'MySQL-业务库',
    tables: [
      {
        id: 1,
        name: 'dim_date',
        description: '日期维度表',
        fields: [
          { name: 'date_key', type: 'int', comment: '日期键' },
          { name: 'date_value', type: 'date', comment: '日期值' },
          { name: 'year', type: 'int', comment: '年' },
          { name: 'quarter', type: 'int', comment: '季度' },
          { name: 'month', type: 'int', comment: '月' },
          { name: 'day', type: 'int', comment: '日' },
          { name: 'week', type: 'int', comment: '周' },
          { name: 'weekday', type: 'int', comment: '星期几' }
        ]
      },
      {
        id: 2,
        name: 'dim_region',
        description: '地区维度表',
        fields: [
          { name: 'region_id', type: 'varchar(20)', comment: '地区ID' },
          { name: 'region_name', type: 'varchar(50)', comment: '地区名称' },
          { name: 'country', type: 'varchar(50)', comment: '国家' },
          { name: 'province', type: 'varchar(50)', comment: '省份' },
          { name: 'city', type: 'varchar(50)', comment: '城市' }
        ]
      },
      {
        id: 3,
        name: 'dim_product',
        description: '商品维度表',
        fields: [
          { name: 'product_id', type: 'bigint', comment: '商品ID' },
          { name: 'product_name', type: 'varchar(200)', comment: '商品名称' },
          { name: 'category_id', type: 'bigint', comment: '分类ID' },
          { name: 'category_name', type: 'varchar(100)', comment: '分类名称' },
          { name: 'brand', type: 'varchar(100)', comment: '品牌' }
        ]
      },
      {
        id: 4,
        name: 'dim_customer',
        description: '客户维度表',
        fields: [
          { name: 'customer_id', type: 'bigint', comment: '客户ID' },
          { name: 'customer_name', type: 'varchar(100)', comment: '客户名称' },
          { name: 'customer_type', type: 'varchar(20)', comment: '客户类型' },
          { name: 'level', type: 'varchar(20)', comment: '客户等级' }
        ]
      }
    ]
  },
  {
    id: 'hive',
    name: 'Hive-数仓',
    tables: [
      {
        id: 5,
        name: 'dwd_dim_date',
        description: 'DWD层日期维度',
        fields: [
          { name: 'date_key', type: 'int', comment: '日期键' },
          { name: 'date_value', type: 'date', comment: '日期值' },
          { name: 'year', type: 'int', comment: '年' },
          { name: 'month', type: 'int', comment: '月' },
          { name: 'day', type: 'int', comment: '日' }
        ]
      }
    ]
  }
])

// 公共维度列表
const dimensions = ref([
  {
    id: 1,
    name: '日期维度',
    code: 'dim_date',
    type: 'time',
    dataType: 'date',
    description: '用于按日期、月份、季度、年份进行分组分析',
    binding: {
      datasourceId: 'mysql',
      datasourceName: 'MySQL-业务库',
      tableName: 'dim_date',
      dimensionFields: [
        { name: 'date_value', alias: 'report_date' },
        { name: 'year', alias: 'report_year' },
        { name: 'month', alias: 'report_month' }
      ]
    }
  },
  {
    id: 2,
    name: '地区维度',
    code: 'dim_region',
    type: 'geography',
    dataType: 'string',
    description: '用于按地区进行分组分析',
    binding: {
      datasourceId: 'mysql',
      datasourceName: 'MySQL-业务库',
      tableName: 'dim_region',
      dimensionFields: [
        { name: 'region_id', alias: 'region_code' },
        { name: 'region_name', alias: 'region_name' }
      ]
    }
  },
  {
    id: 3,
    name: '商品维度',
    code: 'dim_product',
    type: 'standard',
    dataType: 'bigint',
    description: '用于按商品进行分组分析',
    binding: {
      datasourceId: 'mysql',
      datasourceName: 'MySQL-业务库',
      tableName: 'dim_product',
      dimensionFields: [
        { name: 'product_id', alias: 'product_id' },
        { name: 'product_name', alias: 'product_name' }
      ]
    }
  },
  {
    id: 4,
    name: '客户维度',
    code: 'dim_customer',
    type: 'standard',
    dataType: 'bigint',
    description: '用于按客户进行分组分析',
    binding: {
      datasourceId: 'mysql',
      datasourceName: 'MySQL-业务库',
      tableName: 'dim_customer',
      dimensionFields: [
        { name: 'customer_id', alias: 'customer_id' }
      ]
    }
  }
])

// 维度表单
const dimensionForm = ref({
  name: '',
  code: '',
  type: 'standard',
  dataType: 'string',
  description: '',
  // 数据源绑定
  datasourceId: '',
  tableName: '',
  dimensionFields: [] // 维度字段数组，格式：[{ name: 'field_name', alias: 'field_alias' }]
})

// 维度表单验证规则
const dimensionRules = {
  name: [
    { required: true, message: '请输入维度名称', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入维度编码', trigger: 'blur' },
    { pattern: /^[a-z][a-z0-9_]*$/, message: '编码必须以小写字母开头，只能包含小写字母、数字和下划线', trigger: 'blur' }
  ],
  datasourceId: [
    { required: true, message: '请选择数据源', trigger: 'change' }
  ],
  tableName: [
    { required: true, message: '请选择物理表', trigger: 'change' }
  ],
  dimensionFields: [
    {
      validator: (rule, value, callback) => {
        if (!value || value.length === 0) {
          callback(new Error('请至少选择一个维度字段'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ]
}

// 当前数据源下的表列表（基于表单中的数据源ID）
const currentTables = computed(() => {
  if (!dimensionForm.value.datasourceId) return []
  const datasource = datasourceList.value.find(ds => ds.id === dimensionForm.value.datasourceId)
  return datasource ? datasource.tables : []
})

// 当前表的字段列表（基于表单中的表名）
const currentTableFields = computed(() => {
  if (!dimensionForm.value.tableName) return []
  const table = currentTables.value.find(t => t.name === dimensionForm.value.tableName)
  return table ? table.fields : []
})

// 字段勾选相关
// 判断字段是否被勾选
const isFieldChecked = (fieldName) => {
  return dimensionForm.value.dimensionFields.some(f => f.name === fieldName)
}

// 获取字段别名
const getFieldAlias = (fieldName) => {
  const field = dimensionForm.value.dimensionFields.find(f => f.name === fieldName)
  return field ? field.alias : fieldName
}

// 处理字段勾选
const handleFieldCheck = (fieldName, checked) => {
  if (checked) {
    // 添加字段，默认别名为字段名
    dimensionForm.value.dimensionFields.push({
      name: fieldName,
      alias: fieldName
    })
  } else {
    // 移除字段
    const index = dimensionForm.value.dimensionFields.findIndex(f => f.name === fieldName)
    if (index > -1) {
      dimensionForm.value.dimensionFields.splice(index, 1)
    }
  }
}

// 更新字段别名
const updateFieldAlias = (fieldName, alias) => {
  const field = dimensionForm.value.dimensionFields.find(f => f.name === fieldName)
  if (field) {
    field.alias = alias || fieldName
  }
}

// 查看字段维度值
const viewFieldValues = (field) => {
  currentField.value = field
  valueSearchKeyword.value = ''

  // 模拟生成维度值数据（实际应该从后端获取）
  fieldValues.value = generateMockFieldValues(field)

  showFieldValuesDialog.value = true
}

// 生成模拟字段维度值
const generateMockFieldValues = (field) => {
  const mockData = {
    // 日期维度字段
    'year': [
      { value: '2020', count: 36525, percentage: 18.5 },
      { value: '2021', count: 36524, percentage: 18.5 },
      { value: '2022', count: 36524, percentage: 18.5 },
      { value: '2023', count: 36524, percentage: 18.5 },
      { value: '2024', count: 51173, percentage: 25.9 }
    ],
    'quarter': [
      { value: '1', count: 48741, percentage: 24.7 },
      { value: '2', count: 48741, percentage: 24.7 },
      { value: '3', count: 48741, percentage: 24.7 },
      { value: '4', count: 48747, percentage: 24.7 }
    ],
    'month': [
      { value: '1', count: 16234, percentage: 8.2 },
      { value: '2', count: 14610, percentage: 7.4 },
      { value: '3', count: 16234, percentage: 8.2 },
      { value: '4', count: 15700, percentage: 8.0 },
      { value: '5', count: 16234, percentage: 8.2 },
      { value: '6', count: 15700, percentage: 8.0 },
      { value: '7', count: 16234, percentage: 8.2 },
      { value: '8', count: 16234, percentage: 8.2 },
      { value: '9', count: 15700, percentage: 8.0 },
      { value: '10', count: 16234, percentage: 8.2 },
      { value: '11', count: 15700, percentage: 8.0 },
      { value: '12', count: 16234, percentage: 8.2 }
    ],
    'day': [
      { value: '1', count: 6389, percentage: 3.2 },
      { value: '2', count: 6389, percentage: 3.2 },
      { value: '3', count: 6389, percentage: 3.2 },
      { value: '4', count: 6389, percentage: 3.2 },
      { value: '5', count: 6389, percentage: 3.2 },
      { value: '6', count: 6389, percentage: 3.2 },
      { value: '7', count: 6389, percentage: 3.2 },
      { value: '8', count: 6389, percentage: 3.2 },
      { value: '9', count: 6389, percentage: 3.2 },
      { value: '10', count: 6389, percentage: 3.2 },
      { value: '11', count: 6389, percentage: 3.2 },
      { value: '12', count: 6389, percentage: 3.2 },
      { value: '13', count: 6389, percentage: 3.2 },
      { value: '14', count: 6389, percentage: 3.2 },
      { value: '15', count: 6389, percentage: 3.2 },
      { value: '16', count: 6389, percentage: 3.2 },
      { value: '17', count: 6389, percentage: 3.2 },
      { value: '18', count: 6389, percentage: 3.2 },
      { value: '19', count: 6389, percentage: 3.2 },
      { value: '20', count: 6389, percentage: 3.2 },
      { value: '21', count: 6389, percentage: 3.2 },
      { value: '22', count: 6389, percentage: 3.2 },
      { value: '23', count: 6389, percentage: 3.2 },
      { value: '24', count: 6389, percentage: 3.2 },
      { value: '25', count: 6389, percentage: 3.2 },
      { value: '26', count: 6389, percentage: 3.2 },
      { value: '27', count: 6389, percentage: 3.2 },
      { value: '28', count: 6389, percentage: 3.2 },
      { value: '29', count: 6389, percentage: 3.2 },
      { value: '30', count: 6389, percentage: 3.2 },
      { value: '31', count: 5138, percentage: 2.6 }
    ],
    // 地区维度字段
    'country': [
      { value: '中国', count: 150000, percentage: 85.0 },
      { value: '美国', count: 18000, percentage: 10.2 },
      { value: '日本', count: 5000, percentage: 2.8 },
      { value: '韩国', count: 3000, percentage: 1.7 },
      { value: '其他', count: 1064, percentage: 0.3 }
    ],
    'province': [
      { value: '广东省', count: 35000, percentage: 19.8 },
      { value: '浙江省', count: 28000, percentage: 15.9 },
      { value: '江苏省', count: 26000, percentage: 14.7 },
      { value: '上海市', count: 24000, percentage: 13.6 },
      { value: '北京市', count: 22000, percentage: 12.5 },
      { value: '四川省', count: 15000, percentage: 8.5 },
      { value: '湖北省', count: 12000, percentage: 6.8 },
      { value: '福建省', count: 10000, percentage: 5.7 },
      { value: '其他', count: 4064, percentage: 2.5 }
    ],
    'city': [
      { value: '深圳市', count: 18000, percentage: 10.2 },
      { value: '广州市', count: 17000, percentage: 9.6 },
      { value: '杭州市', count: 16000, percentage: 9.1 },
      { value: '南京市', count: 15000, percentage: 8.5 },
      { value: '上海市', count: 24000, percentage: 13.6 },
      { value: '北京市', count: 22000, percentage: 12.5 },
      { value: '成都市', count: 12000, percentage: 6.8 },
      { value: '武汉市', count: 10000, percentage: 5.7 },
      { value: '厦门市', count: 8000, percentage: 4.5 },
      { value: '其他', count: 34064, percentage: 19.5 }
    ],
    // 商品维度字段
    'product_id': [
      { value: 'P001', count: 12500, percentage: 7.1 },
      { value: 'P002', count: 11200, percentage: 6.4 },
      { value: 'P003', count: 10500, percentage: 6.0 },
      { value: 'P004', count: 9800, percentage: 5.6 },
      { value: 'P005', count: 8900, percentage: 5.1 },
      { value: 'P006', count: 8500, percentage: 4.8 },
      { value: 'P007', count: 8200, percentage: 4.7 },
      { value: 'P008', count: 7800, percentage: 4.4 },
      { value: 'P009', count: 7500, percentage: 4.3 },
      { value: 'P010', count: 7200, percentage: 4.1 },
      { value: '其他', count: 87200, percentage: 47.5 }
    ],
    'product_name': [
      { value: 'iPhone 15 Pro', count: 12500, percentage: 7.1 },
      { value: 'MacBook Pro', count: 11200, percentage: 6.4 },
      { value: 'iPad Air', count: 10500, percentage: 6.0 },
      { value: 'AirPods Pro', count: 9800, percentage: 5.6 },
      { value: 'Apple Watch', count: 8900, percentage: 5.1 },
      { value: '小米14 Pro', count: 8500, percentage: 4.8 },
      { value: '华为Mate 60', count: 8200, percentage: 4.7 },
      { value: 'OPPO Find X7', count: 7800, percentage: 4.4 },
      { value: 'vivo X100', count: 7500, percentage: 4.3 },
      { value: '三星Galaxy S24', count: 7200, percentage: 4.1 },
      { value: '其他', count: 87200, percentage: 47.5 }
    ],
    'category_name': [
      { value: '手机', count: 65000, percentage: 36.9 },
      { value: '电脑', count: 48000, percentage: 27.2 },
      { value: '平板', count: 32000, percentage: 18.2 },
      { value: '耳机', count: 18000, percentage: 10.2 },
      { value: '手表', count: 12000, percentage: 6.8 },
      { value: '其他', count: 1064, percentage: 0.7 }
    ],
    'brand': [
      { value: 'Apple', count: 52000, percentage: 29.5 },
      { value: '小米', count: 34000, percentage: 19.3 },
      { value: '华为', count: 31000, percentage: 17.6 },
      { value: 'OPPO', count: 24000, percentage: 13.6 },
      { value: 'vivo', count: 22000, percentage: 12.5 },
      { value: '三星', count: 12000, percentage: 6.8 },
      { value: '其他', count: 2064, percentage: 0.7 }
    ],
    // 客户维度字段
    'customer_id': [
      { value: 'C001', count: 5800, percentage: 3.3 },
      { value: 'C002', count: 5200, percentage: 3.0 },
      { value: 'C003', count: 4900, percentage: 2.8 },
      { value: 'C004', count: 4600, percentage: 2.6 },
      { value: 'C005', count: 4300, percentage: 2.4 },
      { value: 'C006', count: 4100, percentage: 2.3 },
      { value: 'C007', count: 3900, percentage: 2.2 },
      { value: 'C008', count: 3700, percentage: 2.1 },
      { value: 'C009', count: 3500, percentage: 2.0 },
      { value: 'C010', count: 3300, percentage: 1.9 },
      { value: '其他', count: 134700, percentage: 75.4 }
    ],
    'customer_name': [
      { value: '腾讯科技', count: 8500, percentage: 4.8 },
      { value: '阿里巴巴', count: 7800, percentage: 4.4 },
      { value: '字节跳动', count: 7200, percentage: 4.1 },
      { value: '华为技术', count: 6500, percentage: 3.7 },
      { value: '京东集团', count: 5900, percentage: 3.3 },
      { value: '百度在线', count: 5400, percentage: 3.1 },
      { value: '网易公司', count: 5100, percentage: 2.9 },
      { value: '美团点评', count: 4800, percentage: 2.7 },
      { value: '滴滴出行', count: 4500, percentage: 2.6 },
      { value: '拼多多', count: 4200, percentage: 2.4 },
      { value: '其他', count: 116600, percentage: 66.0 }
    ],
    'customer_type': [
      { value: '企业客户', count: 120000, percentage: 68.0 },
      { value: '个人客户', count: 56000, percentage: 31.7 },
      { value: '政府机构', count: 1064, percentage: 0.3 }
    ],
    'level': [
      { value: 'VIP', count: 25000, percentage: 14.2 },
      { value: '金牌', count: 45000, percentage: 25.5 },
      { value: '银牌', count: 58000, percentage: 32.9 },
      { value: '普通', count: 49064, percentage: 27.4 }
    ]
  }

  // 返回对应字段的模拟数据，如果没有则生成默认数据
  return mockData[field.name] || [
    { value: '值1', count: 50000, percentage: 28.4 },
    { value: '值2', count: 45000, percentage: 25.5 },
    { value: '值3', count: 38000, percentage: 21.6 },
    { value: '值4', count: 28000, percentage: 15.9 },
    { value: '值5', count: 16064, percentage: 8.6 }
  ]
}

// 过滤后的维度列表
const filteredDimensions = computed(() => {
  if (!searchKeyword.value) return dimensions.value
  return dimensions.value.filter(dim =>
    dim.name.includes(searchKeyword.value) ||
    dim.code.includes(searchKeyword.value)
  )
})

// 当前选中的维度
const selectedDimension = computed(() => {
  return dimensions.value.find(dim => dim.id === selectedDimensionId.value)
})

// 选择维度
const selectDimension = (dimension) => {
  selectedDimensionId.value = dimension.id
  isEditing.value = false
  // 复制到表单
  Object.assign(dimensionForm.value, {
    name: dimension.name,
    code: dimension.code,
    type: dimension.type,
    dataType: dimension.dataType,
    description: dimension.description,
    // 绑定信息
    datasourceId: dimension.binding?.datasourceId || '',
    tableName: dimension.binding?.tableName || '',
    dimensionFields: dimension.binding?.dimensionFields || []
  })
}

// 添加维度
const handleAddDimension = () => {
  const newId = Math.max(...dimensions.value.map(d => d.id)) + 1
  const newDimension = {
    id: newId,
    name: '新建维度',
    code: `new_dimension_${newId}`,
    type: 'standard',
    dataType: 'string',
    description: '',
    binding: null
  }
  dimensions.value.push(newDimension)
  selectDimension(newDimension)
  isEditing.value = true
  ElMessage.success('已创建新维度，请编辑维度信息并绑定数据源')
}

// 维度操作
const handleDimensionAction = (command, dimension) => {
  switch (command) {
    case 'edit':
      selectDimension(dimension)
      isEditing.value = true
      break
    case 'copy':
      copyDimension(dimension)
      break
    case 'delete':
      deleteDimension(dimension)
      break
  }
}

// 复制维度
const copyDimension = (dimension) => {
  const newId = Math.max(...dimensions.value.map(d => d.id)) + 1
  const newDimension = {
    ...dimension,
    id: newId,
    name: `${dimension.name}_副本`,
    code: `${dimension.code}_copy`,
    binding: dimension.binding ? JSON.parse(JSON.stringify(dimension.binding)) : null
  }
  dimensions.value.push(newDimension)
  selectDimension(newDimension)
  ElMessage.success('维度已复制')
}

// 删除维度
const deleteDimension = (dimension) => {
  ElMessageBox.confirm(
    `确定要删除维度"${dimension.name}"吗？删除后将影响所有使用此维度的指标。`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    const index = dimensions.value.findIndex(d => d.id === dimension.id)
    dimensions.value.splice(index, 1)
    if (selectedDimensionId.value === dimension.id) {
      selectedDimensionId.value = null
    }
    ElMessage.success('维度已删除')
  })
}

// 开始编辑
const startEdit = () => {
  isEditing.value = true
}

// 取消编辑
const cancelEdit = () => {
  isEditing.value = false
  // 恢复原始数据
  if (selectedDimension.value) {
    selectDimension(selectedDimension.value)
  }
}

// 保存维度
const saveDimension = () => {
  dimensionFormRef.value.validate((valid) => {
    if (valid) {
      const dimension = dimensions.value.find(d => d.id === selectedDimensionId.value)
      if (dimension) {
        // 保存基本信息
        Object.assign(dimension, {
          name: dimensionForm.value.name,
          code: dimensionForm.value.code,
          type: dimensionForm.value.type,
          dataType: dimensionForm.value.dataType,
          description: dimensionForm.value.description
        })

        // 保存数据源绑定
        if (dimensionForm.value.datasourceId && dimensionForm.value.tableName && dimensionForm.value.dimensionFields.length > 0) {
          const datasource = datasourceList.value.find(ds => ds.id === dimensionForm.value.datasourceId)
          dimension.binding = {
            datasourceId: dimensionForm.value.datasourceId,
            datasourceName: datasource.name,
            tableName: dimensionForm.value.tableName,
            dimensionFields: JSON.parse(JSON.stringify(dimensionForm.value.dimensionFields))
          }
        } else {
          dimension.binding = null
        }

        isEditing.value = false
        ElMessage.success('维度信息已保存')
      }
    }
  })
}

// 数据源变更
const handleDatasourceChange = () => {
  dimensionForm.value.tableName = ''
  dimensionForm.value.dimensionFields = []
}

// 表变更
const handleTableChange = () => {
  dimensionForm.value.dimensionFields = []
}

// 生成维度 SQL
const generateDimensionSQL = () => {
  if (!selectedDimension.value || !selectedDimension.value.binding) {
    return '-- 请先添加数据源绑定'
  }

  const binding = selectedDimension.value.binding
  let sql = `-- 维度: ${selectedDimension.value.name} (${selectedDimension.value.code})\n\n`
  sql += `-- 绑定: ${binding.datasourceName}.${binding.tableName}\n`
  sql += `-- 维度字段: ${binding.dimensionFields.map(f => f.name).join(', ')}\n`
  sql += `\n`

  // 生成示例 SQL
  sql += `SELECT\n`
  const fields = binding.dimensionFields.map(f => {
    if (f.alias !== f.name) {
      return `  ${f.name} AS ${f.alias}`
    }
    return `  ${f.name}`
  })
  sql += fields.join(',\n')

  sql += `\nFROM ${binding.tableName}\n`
  sql += `LIMIT 100;\n`

  return sql
}

// 复制 SQL
const copySQL = () => {
  const sql = generateDimensionSQL()
  navigator.clipboard.writeText(sql)
  ElMessage.success('SQL 已复制到剪贴板')
}

// 返回
const handleBack = () => {
  router.back()
}
</script>

<style scoped>
.dimension-management {
  height: calc(100vh - 140px);
  display: flex;
  flex-direction: column;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

/* 主布局 */
.content-layout {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 20px;
  flex: 1;
  overflow: hidden;
}

/* 左侧维度列表 */
.dimension-list-panel {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.panel-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.dimension-list {
  flex: 1;
  overflow-y: auto;
}

.dimension-item {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.dimension-item:hover {
  border-color: #3b82f6;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.1);
}

.dimension-item.active {
  border-color: #3b82f6;
  background: #eff6ff;
}

.item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.dimension-icon {
  font-size: 16px;
  color: #3b82f6;
  margin-right: 8px;
}

.dimension-name {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  flex: 1;
}

.more-icon {
  font-size: 16px;
  color: #94a3b8;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.2s;
}

.more-icon:hover {
  background: #e2e8f0;
  color: #64748b;
}

.item-body {
  padding-left: 24px;
}

.dimension-code {
  font-size: 12px;
  color: #64748b;
  margin: 0 0 8px 0;
  font-family: 'Courier New', monospace;
}

.dimension-bindings {
  display: flex;
  gap: 8px;
}

/* 字段表格样式 */
.fields-table-wrapper {
  width: 100%;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  overflow: hidden;
}

.fields-table {
  width: 100%;
}

.fields-table .el-table__header th {
  background: #f8fafc;
  color: #1e293b;
  font-weight: 600;
}

.field-code {
  font-family: 'Monaco', 'Consolas', 'Monaco', monospace;
  font-size: 13px;
  color: #64748b;
}

.field-placeholder {
  color: #cbd5e1;
  font-size: 13px;
}

.fields-table-footer {
  padding: 12px 16px;
  background: #f8fafc;
  border-top: 1px solid #e2e8f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.fields-count {
  font-size: 13px;
  color: #64748b;
}

.fields-count strong {
  color: #3b82f6;
  font-weight: 600;
}

/* 右侧详情 */
.dimension-detail-panel {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  overflow-y: auto;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  color: #94a3b8;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.detail-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.detail-section {
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 16px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e2e8f0;
}

.section-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.edit-actions {
  display: flex;
  gap: 8px;
}

.binding-info {
  margin-top: 16px;
}

.sql-preview {
  background: #1e1e1e;
  border-radius: 6px;
  padding: 16px;
  max-height: 400px;
  overflow-y: auto;
}

.sql-preview pre {
  margin: 0;
  color: #d4d4d4;
  font-size: 13px;
  font-family: 'Monaco', 'Consolas', monospace;
  line-height: 1.6;
}

.sql-preview code {
  color: #d4d4d4;
}

/* 维度值查看对话框样式 */
.field-values-dialog {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.field-values-dialog .field-info {
  margin-bottom: 0;
}

.field-values-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.values-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
}

.values-table {
  width: 100%;
}

.value-text {
  font-family: 'Monaco', 'Consolas', monospace;
  font-size: 13px;
  color: #1e293b;
}

.percentage-text {
  font-weight: 600;
  color: #3b82f6;
}

.values-footer {
  padding: 12px 16px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.values-summary {
  font-size: 13px;
  color: #64748b;
}

.values-summary strong {
  color: #3b82f6;
  font-weight: 600;
}
</style>
