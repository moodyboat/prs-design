<template>
  <div class="tag-customer-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>标签客户群管理</h2>
      <p class="subtitle">定义标签、分配客户、组合筛选、生成名单</p>
    </div>

    <!-- 操作栏 -->
    <el-card class="operation-card" shadow="never">
      <el-row :gutter="20">
        <el-col :span="18">
          <el-space>
            <el-button type="primary" :icon="Plus" @click="handleCreateTag">
              新建标签
            </el-button>
            <el-button :icon="Upload" @click="handleBatchImport">
              批量导入
            </el-button>
            <el-button :icon="Download" @click="handleExportList">
              导出名单
            </el-button>
            <el-divider direction="vertical" />
            <el-button :icon="Refresh" @click="loadCustomerTags">
              刷新
            </el-button>
          </el-space>
        </el-col>
        <el-col :span="6">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索标签名称"
            :prefix-icon="Search"
            clearable
            @input="handleSearch"
          />
        </el-col>
      </el-row>
    </el-card>

    <!-- 主内容区 -->
    <el-row :gutter="20" class="main-content">
      <!-- 左侧：标签分类树 -->
      <el-col :xs="24" :md="6">
        <el-card class="category-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>标签分类</span>
              <el-tag size="small">{{ totalTagCount }}个标签</el-tag>
            </div>
          </template>

          <el-tree
            ref="categoryTreeRef"
            :data="tagCategories"
            :props="{ label: 'name', children: 'tags' }"
            default-expand-all
            highlight-current
            node-key="id"
            @node-click="handleCategoryClick"
          >
            <template #default="{ node, data }">
              <div class="tree-node">
                <span v-if="data.type === 'category'" class="node-icon">
                  <el-icon><Folder /></el-icon>
                </span>
                <span v-else class="node-icon">
                  <el-icon><PriceTag /></el-icon>
                </span>
                <span class="node-label">{{ data.name }}</span>
                <el-tag v-if="data.count" size="small" type="info">
                  {{ data.count }}
                </el-tag>
              </div>
            </template>
          </el-tree>
        </el-card>
      </el-col>

      <!-- 右侧：标签列表和客户列表 -->
      <el-col :xs="24" :md="18">
        <el-tabs v-model="activeTab" class="content-tabs">
          <!-- 标签管理Tab -->
          <el-tab-pane label="标签管理" name="tags">
            <el-card class="tag-list-card" shadow="never">
              <!-- 快速筛选 -->
              <div class="filter-bar">
                <el-space>
                  <span>标签类型：</span>
                  <el-radio-group v-model="tagTypeFilter" size="small" @change="handleTagTypeFilter">
                    <el-radio-button label="">全部</el-radio-button>
                    <el-radio-button label="attribute">属性标签</el-radio-button>
                    <el-radio-button label="business">业务标签</el-radio-button>
                    <el-radio-button label="risk">风险标签</el-radio-button>
                    <el-radio-button label="custom">自定义标签</el-radio-button>
                  </el-radio-group>
                </el-space>
              </div>

              <!-- 标签列表 -->
              <div class="tag-grid">
                <div
                  v-for="tag in filteredTags"
                  :key="tag.id"
                  class="tag-card"
                  :class="{ 'tag-selected': selectedTagId === tag.id }"
                  @click="handleTagClick(tag)"
                >
                  <div class="tag-header">
                    <el-tag :type="getTagTypeColor(tag.type)" size="large">
                      {{ tag.name }}
                    </el-tag>
                    <el-dropdown v-if="tag.type === 'custom'" @command="(cmd) => handleTagCommand(cmd, tag)">
                      <el-icon class="more-icon"><MoreFilled /></el-icon>
                      <template #dropdown>
                        <el-dropdown-menu>
                          <el-dropdown-item command="edit">
                            <el-icon><Edit /></el-icon> 编辑
                          </el-dropdown-item>
                          <el-dropdown-item command="assign">
                            <el-icon><User /></el-icon> 分配客户
                          </el-dropdown-item>
                          <el-dropdown-item command="export">
                            <el-icon><Download /></el-icon> 导出名单
                          </el-dropdown-item>
                          <el-dropdown-item divided command="delete">
                            <el-icon><Delete /></el-icon> 删除
                          </el-dropdown-item>
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>
                  </div>
                  <div class="tag-body">
                    <div class="tag-info">
                      <div class="info-item">
                        <span class="label">类型：</span>
                        <span class="value">{{ getTagTypeName(tag.type) }}</span>
                      </div>
                      <div class="info-item">
                        <span class="label">客户数：</span>
                        <span class="value highlight">{{ tag.customerCount || 0 }}</span>
                      </div>
                      <div class="info-item" v-if="tag.description">
                        <span class="label">说明：</span>
                        <span class="value">{{ tag.description }}</span>
                      </div>
                      <div class="info-item" v-if="tag.createdAt">
                        <span class="label">创建：</span>
                        <span class="value">{{ tag.createdAt }}</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </el-tab-pane>

          <!-- 客户列表Tab -->
          <el-tab-pane label="客户列表" name="customers">
            <el-card class="customer-list-card" shadow="never">
              <!-- 筛选条件 -->
              <div class="filter-section">
                <el-form :inline="true" :model="filterForm" class="filter-form">
                  <el-form-item label="标签筛选">
                    <el-select
                      v-model="filterForm.selectedTags"
                      multiple
                      collapse-tags
                      collapse-tags-tooltip
                      placeholder="选择标签（可多选）"
                      style="width: 300px"
                    >
                      <el-option
                        v-for="tag in allTags"
                        :key="tag.id"
                        :label="tag.name"
                        :value="tag.id"
                      >
                        <span>{{ tag.name }}</span>
                        <span style="color: #8492a6; font-size: 12px">({{ tag.customerCount || 0 }})</span>
                      </el-option>
                    </el-select>
                  </el-form-item>
                  <el-form-item label="客户名称">
                    <el-input v-model="filterForm.customerName" placeholder="输入客户名称" clearable />
                  </el-form-item>
                  <el-form-item label="信用等级">
                    <el-select v-model="filterForm.creditRating" placeholder="选择等级" clearable>
                      <el-option label="AAA" value="AAA" />
                      <el-option label="AA" value="AA" />
                      <el-option label="A" value="A" />
                      <el-option label="BBB" value="BBB" />
                      <el-option label="其他" value="other" />
                    </el-select>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" :icon="Search" @click="handleFilterCustomers">
                      筛选
                    </el-button>
                    <el-button :icon="Refresh" @click="handleResetFilter">
                      重置
                    </el-button>
                  </el-form-item>
                </el-form>
              </div>

              <!-- 已选标签展示 -->
              <div v-if="filterForm.selectedTags.length > 0" class="selected-tags-bar">
                <span>已选标签：</span>
                <el-tag
                  v-for="tagId in filterForm.selectedTags"
                  :key="tagId"
                  closable
                  @close="handleRemoveTag(tagId)"
                  style="margin: 0 5px 5px 0"
                >
                  {{ getTagNameById(tagId) }}
                </el-tag>
                <el-button type="text" size="small" @click="filterForm.selectedTags = []">
                  清空全部
                </el-button>
              </div>

              <!-- 客户表格 -->
              <el-table
                :data="filteredCustomers"
                stripe
                style="width: 100%"
                @selection-change="handleSelectionChange"
              >
                <el-table-column type="selection" width="55" />
                <el-table-column prop="name" label="客户名称" width="200" />
                <el-table-column prop="creditRating" label="信用等级" width="100" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getRatingColor(row.creditRating)" size="small">
                      {{ row.creditRating }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="标签" width="300">
                  <template #default="{ row }">
                    <el-tag
                      v-for="tag in row.tags"
                      :key="tag"
                      size="small"
                      style="margin: 2px"
                    >
                      {{ tag }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="loanBalance" label="贷款余额（万元）" width="140" align="right" />
                <el-table-column prop="depositBalance" label="存款余额（万元）" width="140" align="right" />
                <el-table-column prop="contribution" label="贡献度" width="100" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getContributionType(row.contribution)" size="small">
                      {{ row.contribution }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="{ row }">
                    <el-button type="text" size="small" @click="handleViewCustomer(row)">
                      查看
                    </el-button>
                    <el-button type="text" size="small" @click="handleManageTags(row)">
                      管理标签
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>

              <!-- 分页 -->
              <div class="pagination-container">
                <el-pagination
                  v-model:current-page="pagination.currentPage"
                  v-model:page-size="pagination.pageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  :total="pagination.total"
                  layout="total, sizes, prev, pager, next, jumper"
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                />
              </div>
            </el-card>
          </el-tab-pane>
        </el-tabs>
      </el-col>
    </el-row>

    <!-- 新建/编辑标签对话框 -->
    <el-dialog
      v-model="showTagDialog"
      :title="tagDialogMode === 'create' ? '新建标签' : '编辑标签'"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form :model="tagForm" :rules="tagRules" ref="tagFormRef" label-width="100px">
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="tagForm.name" placeholder="请输入标签名称" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="标签类型" prop="type">
          <el-radio-group v-model="tagForm.type">
            <el-radio label="attribute">属性标签</el-radio>
            <el-radio label="business">业务标签</el-radio>
            <el-radio label="risk">风险标签</el-radio>
            <el-radio label="custom">自定义标签</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="所属分类" prop="category">
          <el-select v-model="tagForm.category" placeholder="选择分类" style="width: 100%">
            <el-option label="专精特新" value="specialized" />
            <el-option label="主责主业" value="mainBusiness" />
            <el-option label="五篇大文章" value="fiveArticles" />
            <el-option label="客户价值" value="customerValue" />
            <el-option label="风险等级" value="riskLevel" />
            <el-option label="自定义" value="custom" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签颜色" prop="color">
          <el-color-picker v-model="tagForm.color" />
        </el-form-item>
        <el-form-item label="说明" prop="description">
          <el-input
            v-model="tagForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入标签说明"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="自动分配规则">
          <el-input
            v-model="tagForm.rule"
            type="textarea"
            :rows="3"
            placeholder="可选：设置自动分配规则（如：贡献度>1000万）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showTagDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveTag">保存</el-button>
      </template>
    </el-dialog>

    <!-- 批量导入对话框 -->
    <el-dialog v-model="showImportDialog" title="批量导入标签" width="500px">
      <el-upload
        class="upload-area"
        drag
        action="/api/upload"
        :on-success="handleImportSuccess"
        :before-upload="handleBeforeImport"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          拖拽文件到此处或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持 .xlsx, .xls, .csv 格式，请按照模板格式填写
          </div>
        </template>
      </el-upload>
      <el-divider />
      <el-button type="text" @click="handleDownloadTemplate">
        <el-icon><Download /></el-icon>
        下载导入模板
      </el-button>
    </el-dialog>

    <!-- 管理客户标签对话框 -->
    <el-dialog v-model="showManageTagsDialog" title="管理客户标签" width="600px">
      <div class="customer-info">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="客户名称">{{ currentCustomer.name }}</el-descriptions-item>
          <el-descriptions-item label="信用等级">
            <el-tag :type="getRatingColor(currentCustomer.creditRating)">
              {{ currentCustomer.creditRating }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="贷款余额">{{ currentCustomer.loanBalance }}万元</el-descriptions-item>
          <el-descriptions-item label="存款余额">{{ currentCustomer.depositBalance }}万元</el-descriptions-item>
        </el-descriptions>
      </div>
      <el-divider />
      <div class="tag-assignment">
        <h4>为该客户分配标签</h4>
        <el-checkbox-group v-model="customerTags">
          <el-row :gutter="10">
            <el-col :span="12" v-for="tag in allTags" :key="tag.id">
              <el-checkbox :label="tag.id">{{ tag.name }}</el-checkbox>
            </el-col>
          </el-row>
        </el-checkbox-group>
      </div>
      <template #footer>
        <el-button @click="showManageTagsDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveCustomerTags">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Upload, Download, Refresh, Search, Folder, PriceTag,
  MoreFilled, Edit, Delete, User, UploadFilled
} from '@element-plus/icons-vue'

// ==================== 数据定义 ====================

// 标签分类
const tagCategories = ref([
  {
    id: 'category-1',
    name: '专精特新',
    type: 'category',
    count: 3,
    children: [],
    tags: [
      { id: 'tag-1', name: '专精特新企业', type: 'attribute', count: 15 },
      { id: 'tag-2', name: '专精特新小巨人', type: 'attribute', count: 8 },
      { id: 'tag-3', name: '制造业单项冠军', type: 'attribute', count: 5 }
    ]
  },
  {
    id: 'category-2',
    name: '主责主业',
    type: 'category',
    count: 5,
    tags: [
      { id: 'tag-4', name: 'JP企业', type: 'attribute', count: 12 },
      { id: 'tag-5', name: '集团清理退出', type: 'attribute', count: 3 },
      { id: 'tag-6', name: '上市公司', type: 'attribute', count: 18 },
      { id: 'tag-7', name: '两业单位', type: 'attribute', count: 25 },
      { id: 'tag-8', name: '集团产业链', type: 'attribute', count: 30 }
    ]
  },
  {
    id: 'category-3',
    name: '五篇大文章',
    type: 'category',
    count: 3,
    tags: [
      { id: 'tag-9', name: '绿色信贷客户', type: 'business', count: 22 },
      { id: 'tag-10', name: '科技贷款客户', type: 'business', count: 28 },
      { id: 'tag-11', name: '普惠中小微企业', type: 'business', count: 156 }
    ]
  },
  {
    id: 'category-4',
    name: '客户价值',
    type: 'category',
    count: 2,
    tags: [
      { id: 'tag-12', name: '高净值客户', type: 'business', count: 45 },
      { id: 'tag-13', name: '品牌信息单位', type: 'business', count: 12 }
    ]
  },
  {
    id: 'category-5',
    name: '风险等级',
    type: 'category',
    count: 1,
    tags: [
      { id: 'tag-14', name: '高风险客户', type: 'risk', count: 12 }
    ]
  },
  {
    id: 'category-6',
    name: '自定义标签',
    type: 'category',
    count: 0,
    tags: []
  }
])

// 所有标签
const allTags = computed(() => {
  const tags = []
  tagCategories.value.forEach(category => {
    if (category.tags) {
      tags.push(...category.tags.map(tag => ({
        ...tag,
        category: category.name,
        customerCount: tag.count || 0
      })))
    }
  })
  return tags
})

// 当前选中的标签
const selectedTagId = ref(null)

// 搜索关键词
const searchKeyword = ref('')

// 活动Tab
const activeTab = ref('tags')

// 标签类型筛选
const tagTypeFilter = ref('')

// 筛选后的标签
const filteredTags = computed(() => {
  let tags = allTags.value

  // 类型筛选
  if (tagTypeFilter.value) {
    tags = tags.filter(tag => tag.type === tagTypeFilter.value)
  }

  // 关键词搜索
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    tags = tags.filter(tag =>
      tag.name.toLowerCase().includes(keyword) ||
      (tag.description && tag.description.toLowerCase().includes(keyword))
    )
  }

  return tags
})

// 总标签数
const totalTagCount = computed(() => allTags.value.length)

// ==================== 客户数据 ====================

// 筛选表单
const filterForm = ref({
  selectedTags: [],
  customerName: '',
  creditRating: ''
})

// 模拟客户数据
const mockCustomers = ref([
  {
    id: 1,
    name: '某高新技术企业A',
    creditRating: 'AAA',
    tags: ['专精特新企业', '高净值客户'],
    loanBalance: 5000,
    depositBalance: 2000,
    contribution: '高'
  },
  {
    id: 2,
    name: '某制造业公司B',
    creditRating: 'AA',
    tags: ['制造业单项冠军', '绿色信贷客户'],
    loanBalance: 3000,
    depositBalance: 1500,
    contribution: '中'
  },
  {
    id: 3,
    name: '某小微企业C',
    creditRating: 'A',
    tags: ['普惠中小微企业'],
    loanBalance: 500,
    depositBalance: 200,
    contribution: '低'
  },
  {
    id: 4,
    name: '某上市公司D',
    creditRating: 'AAA',
    tags: ['上市公司', '高净值客户', '品牌信息单位'],
    loanBalance: 8000,
    depositBalance: 3000,
    contribution: '高'
  },
  {
    id: 5,
    name: '某高风险企业E',
    creditRating: 'BBB',
    tags: ['高风险客户'],
    loanBalance: 2000,
    depositBalance: 500,
    contribution: '中'
  }
])

// 筛选后的客户
const filteredCustomers = ref([...mockCustomers.value])

// 分页
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// ==================== 对话框状态 ====================

const showTagDialog = ref(false)
const tagDialogMode = ref('create')
const showImportDialog = ref(false)
const showManageTagsDialog = ref(false)

// 标签表单
const tagForm = ref({
  name: '',
  type: 'custom',
  category: 'custom',
  color: '#409eff',
  description: '',
  rule: ''
})

// 标签表单验证规则
const tagRules = {
  name: [
    { required: true, message: '请输入标签名称', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择标签类型', trigger: 'change' }
  ],
  category: [
    { required: true, message: '请选择所属分类', trigger: 'change' }
  ]
}

// 当前操作的客户
const currentCustomer = ref({})
const customerTags = ref([])

// ==================== 方法 ====================

// 加载标签数据
const loadCustomerTags = () => {
  // 这里从API加载标签数据
  console.log('加载标签数据')
}

// 分类点击
const handleCategoryClick = (data) => {
  console.log('点击分类:', data)
  if (data.type === 'category') {
    tagTypeFilter.value = ''
  } else {
    // 点击具体标签
    selectedTagId.value = data.id
    activeTab.value = 'customers'
    filterForm.value.selectedTags = [data.id]
    handleFilterCustomers()
  }
}

// 标签点击
const handleTagClick = (tag) => {
  selectedTagId.value = tag.id
  activeTab.value = 'customers'
  filterForm.value.selectedTags = [tag.id]
  handleFilterCustomers()
}

// 标签类型筛选
const handleTagTypeFilter = () => {
  console.log('筛选类型:', tagTypeFilter.value)
}

// 搜索
const handleSearch = () => {
  console.log('搜索:', searchKeyword.value)
}

// 新建标签
const handleCreateTag = () => {
  tagDialogMode.value = 'create'
  tagForm.value = {
    name: '',
    type: 'custom',
    category: 'custom',
    color: '#409eff',
    description: '',
    rule: ''
  }
  showTagDialog.value = true
}

// 编辑标签
const handleEditTag = (tag) => {
  tagDialogMode.value = 'edit'
  tagForm.value = { ...tag }
  showTagDialog.value = true
}

// 保存标签
const handleSaveTag = () => {
  console.log('保存标签:', tagForm.value)
  ElMessage.success('标签保存成功')
  showTagDialog.value = false
}

// 标签操作命令
const handleTagCommand = (command, tag) => {
  switch (command) {
    case 'edit':
      handleEditTag(tag)
      break
    case 'assign':
      ElMessage.info('分配客户功能')
      break
    case 'export':
      handleExportSingleTag(tag)
      break
    case 'delete':
      handleDeleteTag(tag)
      break
  }
}

// 导出单个标签名单
const handleExportSingleTag = (tag) => {
  console.log('导出标签名单:', tag.name)
  ElMessage.success(`已导出"${tag.name}"的客户名单`)
}

// 删除标签
const handleDeleteTag = (tag) => {
  ElMessageBox.confirm(`确定要删除标签"${tag.name}"吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    console.log('删除标签:', tag)
    ElMessage.success('标签删除成功')
  })
}

// 批量导入
const handleBatchImport = () => {
  showImportDialog.value = true
}

// 导出名单
const handleExportList = () => {
  console.log('导出名单')
  ElMessage.success('已导出客户名单')
}

// 导入成功
const handleImportSuccess = (response) => {
  console.log('导入成功:', response)
  ElMessage.success('批量导入成功')
  showImportDialog.value = false
}

// 导入前验证
const handleBeforeImport = (file) => {
  const isValid = [
    'application/vnd.ms-excel',
    'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    'text/csv'
  ].includes(file.type)

  if (!isValid) {
    ElMessage.error('只能上传 Excel 或 CSV 文件!')
    return false
  }
  return true
}

// 下载导入模板
const handleDownloadTemplate = () => {
  console.log('下载模板')
  ElMessage.success('正在下载导入模板...')
}

// 筛选客户
const handleFilterCustomers = () => {
  console.log('筛选客户:', filterForm.value)
  // 这里根据筛选条件过滤客户
  // 简单模拟：如果选择了标签
  if (filterForm.value.selectedTags.length > 0) {
    filteredCustomers.value = mockCustomers.value.filter(customer =>
      customer.tags.some(tag => filterForm.value.selectedTags.includes(tag))
    )
  }

  if (filterForm.value.customerName) {
    filteredCustomers.value = filteredCustomers.value.filter(customer =>
      customer.name.includes(filterForm.value.customerName)
    )
  }

  if (filterForm.value.creditRating) {
    filteredCustomers.value = filteredCustomers.value.filter(customer =>
      customer.creditRating === filterForm.value.creditRating
    )
  }

  pagination.value.total = filteredCustomers.value.length
}

// 重置筛选
const handleResetFilter = () => {
  filterForm.value = {
    selectedTags: [],
    customerName: '',
    creditRating: ''
  }
  filteredCustomers.value = [...mockCustomers.value]
  pagination.value.total = filteredCustomers.value.length
}

// 移除标签
const handleRemoveTag = (tagId) => {
  const index = filterForm.value.selectedTags.indexOf(tagId)
  if (index > -1) {
    filterForm.value.selectedTags.splice(index, 1)
    handleFilterCustomers()
  }
}

// 获取标签名称
const getTagNameById = (id) => {
  const tag = allTags.value.find(t => t.id === id)
  return tag ? tag.name : ''
}

// 选择变更
const handleSelectionChange = (selection) => {
  console.log('选择变更:', selection)
}

// 分页变更
const handleSizeChange = (size) => {
  pagination.value.pageSize = size
}

const handleCurrentChange = (page) => {
  pagination.value.currentPage = page
}

// 查看客户详情
const handleViewCustomer = (customer) => {
  console.log('查看客户:', customer)
  // 跳转到成员企业详情页
}

// 管理客户标签
const handleManageTags = (customer) => {
  currentCustomer.value = customer
  customerTags.value = [...customer.tags]
  showManageTagsDialog.value = true
}

// 保存客户标签
const handleSaveCustomerTags = () => {
  // 更新客户标签
  const index = mockCustomers.value.findIndex(c => c.id === currentCustomer.value.id)
  if (index > -1) {
    mockCustomers.value[index].tags = customerTags.value
  }
  ElMessage.success('客户标签更新成功')
  showManageTagsDialog.value = false
  // 刷新客户列表
  handleFilterCustomers()
}

// 关闭对话框
const handleDialogClose = () => {
  console.log('对话框关闭')
}

// ==================== 辅助方法 ====================

// 获取标签类型颜色
const getTagTypeColor = (type) => {
  const colorMap = {
    'attribute': '',
    'business': 'success',
    'risk': 'danger',
    'custom': 'warning'
  }
  return colorMap[type] || ''
}

// 获取标签类型名称
const getTagTypeName = (type) => {
  const nameMap = {
    'attribute': '属性标签',
    'business': '业务标签',
    'risk': '风险标签',
    'custom': '自定义标签'
  }
  return nameMap[type] || '未知'
}

// 获取信用等级颜色
const getRatingColor = (rating) => {
  const colorMap = {
    'AAA': 'success',
    'AA': 'success',
    'A': '',
    'BBB': 'warning',
    'other': 'info'
  }
  return colorMap[rating] || 'info'
}

// 获取贡献度类型
const getContributionType = (contribution) => {
  const typeMap = {
    '高': 'success',
    '中': '',
    '低': 'warning'
  }
  return typeMap[contribution] || ''
}

// ==================== 生命周期 ====================

onMounted(() => {
  loadCustomerTags()
  pagination.value.total = mockCustomers.value.length
})
</script>

<style scoped lang="scss">
.tag-customer-management {
  padding: 20px;

  .page-header {
    margin-bottom: 20px;

    h2 {
      margin: 0 0 10px 0;
      font-size: 24px;
      color: #303133;
    }

    .subtitle {
      margin: 0;
      font-size: 14px;
      color: #909399;
    }
  }

  .operation-card {
    margin-bottom: 20px;
  }

  .main-content {
    .category-card {
      min-height: 600px;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-weight: 600;
      }

      .tree-node {
        display: flex;
        align-items: center;
        gap: 8px;
        width: 100%;
        padding: 4px 0;
        cursor: pointer;

        &:hover {
          background: #f5f7fa;
        }

        .node-icon {
          color: #909399;
        }

        .node-label {
          flex: 1;
          font-size: 14px;
        }
      }
    }

    .content-tabs {
      .tag-list-card {
        min-height: 600px;

        .filter-bar {
          margin-bottom: 20px;
          padding: 15px;
          background: #f5f7fa;
          border-radius: 4px;
        }

        .tag-grid {
          display: grid;
          grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
          gap: 15px;

          .tag-card {
            border: 1px solid #e4e7ed;
            border-radius: 8px;
            padding: 15px;
            cursor: pointer;
            transition: all 0.3s;

            &:hover {
              box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
              transform: translateY(-2px);
            }

            &.tag-selected {
              border-color: #409eff;
              background: #ecf5ff;
            }

            .tag-header {
              display: flex;
              justify-content: space-between;
              align-items: center;
              margin-bottom: 12px;

              .more-icon {
                cursor: pointer;
                color: #909399;

                &:hover {
                  color: #409eff;
                }
              }
            }

            .tag-body {
              .tag-info {
                .info-item {
                  display: flex;
                  margin-bottom: 8px;
                  font-size: 13px;

                  &:last-child {
                    margin-bottom: 0;
                  }

                  .label {
                    color: #909399;
                    margin-right: 8px;
                    min-width: 60px;
                  }

                  .value {
                    color: #606266;
                    flex: 1;

                    &.highlight {
                      color: #409eff;
                      font-weight: 600;
                    }
                  }
                }
              }
            }
          }
        }
      }

      .customer-list-card {
        .filter-section {
          margin-bottom: 20px;

          .filter-form {
            :deep(.el-form-item) {
              margin-bottom: 10px;
            }
          }
        }

        .selected-tags-bar {
          margin-bottom: 15px;
          padding: 10px;
          background: #f5f7fa;
          border-radius: 4px;
          font-size: 14px;

          span {
            margin-right: 10px;
            font-weight: 600;
          }
        }

        .pagination-container {
          margin-top: 20px;
          display: flex;
          justify-content: flex-end;
        }
      }
    }
  }
}

.upload-area {
  text-align: center;

  .el-icon--upload {
    font-size: 67px;
    color: #409eff;
    margin: 20px 0;
  }

  .el-upload__text {
    font-size: 14px;
    color: #606266;
  }

  .el-upload__tip {
    margin-top: 10px;
    font-size: 12px;
    color: #909399;
  }
}

.customer-info {
  margin-bottom: 20px;
}

.tag-assignment {
  h4 {
    margin: 0 0 15px 0;
    font-size: 16px;
    color: #303133;
  }

  :deep(.el-checkbox-group) {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }
}
</style>
