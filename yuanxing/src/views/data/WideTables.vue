<template>
  <div class="data-models">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h2>数据模型管理</h2>
        <p>管理平台各类数据模型，支撑上层应用的数据需求</p>
      </div>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        创建模型
      </el-button>
    </div>

    <!-- 分类标签页 -->
    <el-tabs v-model="activeCategory" class="category-tabs">
      <!-- 公共模型 -->
      <el-tab-pane name="public">
        <template #label>
          <div class="tab-label">
            <el-icon><Grid /></el-icon>
            <span>公共模型</span>
            <el-badge :value="modelsByCategory.public.length" class="tab-badge" />
          </div>
        </template>
        <div class="category-desc">
          <el-alert type="info" :closable="false" show-icon>
            公共模型是平台的基础数据模型，供所有业务模块共享使用。
          </el-alert>
        </div>
        <el-table :data="modelsByCategory[currentCategory || 'public']"
                  stripe
                  border
                  class="model-table-list"
                  @row-click="handleViewDetail">
          <el-table-column type="index" label="#" width="60" align="center" />
          <el-table-column prop="name" label="模型名称" width="200" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="model-name-cell">
                <el-icon :size="18" :color="getIconColor(row.iconClass)">
                  <component :is="row.icon" />
                </el-icon>
                <span>{{ row.name }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="tableName" label="物理表名" width="180" />
          <el-table-column prop="description" label="模型描述" min-width="300" show-overflow-tooltip />
          <el-table-column prop="columnCount" label="字段数" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" type="info">{{ row.columnCount }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="updateFrequency" label="更新频率" width="120" align="center">
            <template #default="{ row }">
              <el-tag size="small" :type="getFrequencyTagColor(row.updateFrequency)">
                {{ row.updateFrequency }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="recordCount" label="记录数" width="120" align="right" />
          <el-table-column prop="sourceCount" label="数据源" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" type="warning">{{ row.sourceCount }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="usedBy" label="被引用" width="100" align="center" />
          <el-table-column label="操作" width="220" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click.stop="handleViewDetail(row)">查看详情</el-button>
              <el-button link type="primary" @click.stop="handleEdit(row)">编辑</el-button>
              <el-dropdown @command="(cmd) => handleMenuCommand(cmd, row)" trigger="click" @click.stop>
                <el-button link type="primary">更多</el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="sync">同步数据</el-dropdown-item>
                    <el-dropdown-item command="export">导出</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 企业模型 -->
      <el-tab-pane name="enterprise">
        <template #label>
          <div class="tab-label">
            <el-icon><OfficeBuilding /></el-icon>
            <span>企业模型</span>
            <el-badge :value="modelsByCategory.enterprise.length" class="tab-badge" />
          </div>
        </template>
        <div class="category-desc">
          <el-alert type="info" :closable="false" show-icon>
            企业模型面向成员企业分析场景，包含企业财务、经营、风险等主题数据模型，支撑成员360评价。
          </el-alert>
        </div>
        <el-table :data="modelsByCategory[currentCategory || 'enterprise']"
                  stripe
                  border
                  class="model-table-list"
                  @row-click="handleViewDetail">
          <el-table-column type="index" label="#" width="60" align="center" />
          <el-table-column prop="name" label="模型名称" width="200" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="model-name-cell">
                <el-icon :size="18" :color="getIconColor(row.iconClass)">
                  <component :is="row.icon" />
                </el-icon>
                <span>{{ row.name }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="tableName" label="物理表名" width="180" />
          <el-table-column prop="description" label="模型描述" min-width="300" show-overflow-tooltip />
          <el-table-column prop="columnCount" label="字段数" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" type="info">{{ row.columnCount }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="updateFrequency" label="更新频率" width="120" align="center">
            <template #default="{ row }">
              <el-tag size="small" :type="getFrequencyTagColor(row.updateFrequency)">
                {{ row.updateFrequency }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="recordCount" label="记录数" width="120" align="right" />
          <el-table-column prop="sourceCount" label="数据源" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" type="warning">{{ row.sourceCount }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="usedBy" label="被引用" width="100" align="center" />
          <el-table-column label="操作" width="220" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click.stop="handleViewDetail(row)">查看详情</el-button>
              <el-button link type="primary" @click.stop="handleEdit(row)">编辑</el-button>
              <el-dropdown @command="(cmd) => handleMenuCommand(cmd, row)" trigger="click" @click.stop>
                <el-button link type="primary">更多</el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="sync">同步数据</el-dropdown-item>
                    <el-dropdown-item command="export">导出</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 穿透式监管 -->
      <el-tab-pane name="regulatory">
        <template #label>
          <div class="tab-label">
            <el-icon><Monitor /></el-icon>
            <span>穿透式监管</span>
            <el-badge :value="modelsByCategory.regulatory.length" class="tab-badge" />
          </div>
        </template>
        <div class="category-desc">
          <el-alert type="info" :closable="false" show-icon>
            穿透式监管数据模型支撑虚假贸易识别、关联交易监测、资金流向追踪等监管场景，实现多层级数据穿透分析。
          </el-alert>
        </div>
        <el-table :data="modelsByCategory[currentCategory || 'regulatory']"
                  stripe
                  border
                  class="model-table-list"
                  @row-click="handleViewDetail">
          <el-table-column type="index" label="#" width="60" align="center" />
          <el-table-column prop="name" label="模型名称" width="200" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="model-name-cell">
                <el-icon :size="18" :color="getIconColor(row.iconClass)">
                  <component :is="row.icon" />
                </el-icon>
                <span>{{ row.name }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="tableName" label="物理表名" width="180" />
          <el-table-column prop="description" label="模型描述" min-width="300" show-overflow-tooltip />
          <el-table-column prop="columnCount" label="字段数" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" type="info">{{ row.columnCount }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="updateFrequency" label="更新频率" width="120" align="center">
            <template #default="{ row }">
              <el-tag size="small" :type="getFrequencyTagColor(row.updateFrequency)">
                {{ row.updateFrequency }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="recordCount" label="记录数" width="120" align="right" />
          <el-table-column prop="sourceCount" label="数据源" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" type="warning">{{ row.sourceCount }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="usedBy" label="被引用" width="100" align="center" />
          <el-table-column label="操作" width="220" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click.stop="handleViewDetail(row)">查看详情</el-button>
              <el-button link type="primary" @click.stop="handleEdit(row)">编辑</el-button>
              <el-dropdown @command="(cmd) => handleMenuCommand(cmd, row)" trigger="click" @click.stop>
                <el-button link type="primary">更多</el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="sync">同步数据</el-dropdown-item>
                    <el-dropdown-item command="export">导出</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 全面风险管理 -->
      <el-tab-pane name="risk">
        <template #label>
          <div class="tab-label">
            <el-icon><Star /></el-icon>
            <span>全面风险管理</span>
            <el-badge :value="modelsByCategory.risk.length" class="tab-badge" />
          </div>
        </template>
        <div class="category-desc">
          <el-alert type="info" :closable="false" show-icon>
            全面风险管理数据模型支撑信用风险、市场风险、流动性风险、操作风险等各类风险识别、计量、监测和预警。
          </el-alert>
        </div>
        <el-table :data="modelsByCategory[currentCategory || 'risk']"
                  stripe
                  border
                  class="model-table-list"
                  @row-click="handleViewDetail">
          <el-table-column type="index" label="#" width="60" align="center" />
          <el-table-column prop="name" label="模型名称" width="200" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="model-name-cell">
                <el-icon :size="18" :color="getIconColor(row.iconClass)">
                  <component :is="row.icon" />
                </el-icon>
                <span>{{ row.name }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="tableName" label="物理表名" width="180" />
          <el-table-column prop="description" label="模型描述" min-width="300" show-overflow-tooltip />
          <el-table-column prop="columnCount" label="字段数" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" type="info">{{ row.columnCount }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="updateFrequency" label="更新频率" width="120" align="center">
            <template #default="{ row }">
              <el-tag size="small" :type="getFrequencyTagColor(row.updateFrequency)">
                {{ row.updateFrequency }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="recordCount" label="记录数" width="120" align="right" />
          <el-table-column prop="sourceCount" label="数据源" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" type="warning">{{ row.sourceCount }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="usedBy" label="被引用" width="100" align="center" />
          <el-table-column label="操作" width="220" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click.stop="handleViewDetail(row)">查看详情</el-button>
              <el-button link type="primary" @click.stop="handleEdit(row)">编辑</el-button>
              <el-dropdown @command="(cmd) => handleMenuCommand(cmd, row)" trigger="click" @click.stop>
                <el-button link type="primary">更多</el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="sync">同步数据</el-dropdown-item>
                    <el-dropdown-item command="export">导出</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 自助分析 -->
      <el-tab-pane name="analysis">
        <template #label>
          <div class="tab-label">
            <el-icon><DataAnalysis /></el-icon>
            <span>自助分析</span>
            <el-badge :value="modelsByCategory.analysis.length" class="tab-badge" />
          </div>
        </template>
        <div class="category-desc">
          <el-alert type="info" :closable="false" show-icon>
            自助分析数据模型支撑指标超市、报表查询、财务分析等自助式数据分析场景，提供灵活的数据查询和分析能力。
          </el-alert>
        </div>
        <el-table :data="modelsByCategory[currentCategory || 'analysis']"
                  stripe
                  border
                  class="model-table-list"
                  @row-click="handleViewDetail">
          <el-table-column type="index" label="#" width="60" align="center" />
          <el-table-column prop="name" label="模型名称" width="200" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="model-name-cell">
                <el-icon :size="18" :color="getIconColor(row.iconClass)">
                  <component :is="row.icon" />
                </el-icon>
                <span>{{ row.name }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="tableName" label="物理表名" width="180" />
          <el-table-column prop="description" label="模型描述" min-width="300" show-overflow-tooltip />
          <el-table-column prop="columnCount" label="字段数" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" type="info">{{ row.columnCount }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="updateFrequency" label="更新频率" width="120" align="center">
            <template #default="{ row }">
              <el-tag size="small" :type="getFrequencyTagColor(row.updateFrequency)">
                {{ row.updateFrequency }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="recordCount" label="记录数" width="120" align="right" />
          <el-table-column prop="sourceCount" label="数据源" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" type="warning">{{ row.sourceCount }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="usedBy" label="被引用" width="100" align="center" />
          <el-table-column label="操作" width="220" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click.stop="handleViewDetail(row)">查看详情</el-button>
              <el-button link type="primary" @click.stop="handleEdit(row)">编辑</el-button>
              <el-dropdown @command="(cmd) => handleMenuCommand(cmd, row)" trigger="click" @click.stop>
                <el-button link type="primary">更多</el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="sync">同步数据</el-dropdown-item>
                    <el-dropdown-item command="export">导出</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" :title="currentModel.name" width="1200px" top="3vh" class="detail-dialog">
      <el-tabs v-model="detailActiveTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="模型名称">{{ currentModel.name }}</el-descriptions-item>
            <el-descriptions-item label="物理表名">
              <el-tag type="info">{{ currentModel.tableName }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="所属分类">
              <el-tag>{{ getCategoryName(currentModel.category) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="字段数量">{{ currentModel.columnCount }} 个</el-descriptions-item>
            <el-descriptions-item label="数据源数量">{{ currentModel.sourceCount }} 个</el-descriptions-item>
            <el-descriptions-item label="更新频率">
              <el-tag :type="getFrequencyTagColor(currentModel.updateFrequency)">
                {{ currentModel.updateFrequency }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="记录数">{{ currentModel.recordCount }}</el-descriptions-item>
            <el-descriptions-item label="被引用">{{ currentModel.usedBy }} 次</el-descriptions-item>
            <el-descriptions-item label="最后更新">{{ currentModel.lastUpdate }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ currentModel.createTime }}</el-descriptions-item>
            <el-descriptions-item label="模型描述" :span="2">
              {{ currentModel.description }}
            </el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>

        <!-- 表结构设计 -->
        <el-tab-pane label="表结构设计" name="structure">
          <div class="structure-header">
            <el-alert type="info" :closable="false" show-icon style="margin-bottom: 16px">
              <template #title>
                <span>表结构：{{ currentModel.tableName }}</span>
              </template>
              <p style="margin: 8px 0 0 0; font-size: 13px; color: #606266;">
                PK = 主键 (Primary Key) | FK = 外键 (Foreign Key) | IDX = 索引 (Index)
              </p>
            </el-alert>
          </div>

          <el-table :data="currentModel.columns || modelColumns[currentModel.id] || []"
                    stripe
                    border
                    class="structure-table"
                    :row-class-name="getTableRowClassName">
            <el-table-column type="index" label="#" width="50" align="center" />
            <el-table-column prop="name" label="字段名" width="180" fixed>
              <template #default="{ row }">
                <span class="column-name">{{ row.name }}</span>
                <el-tag v-if="row.isPrimary" type="danger" size="small" style="margin-left: 4px">PK</el-tag>
                <el-tag v-if="row.isForeign" type="warning" size="small" style="margin-left: 4px">FK</el-tag>
                <el-tag v-if="row.isIndex" type="info" size="small" style="margin-left: 4px">IDX</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="type" label="数据类型" width="120" />
            <el-table-column prop="length" label="长度" width="100" />
            <el-table-column prop="nullable" label="可空" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.nullable ? 'warning' : 'success'" size="small">
                  {{ row.nullable ? '是' : '否' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="defaultValue" label="默认值" width="100">
              <template #default="{ row }">
                <span v-if="row.defaultValue" class="default-value">{{ row.defaultValue }}</span>
                <span v-else class="text-gray">-</span>
              </template>
            </el-table-column>
            <el-table-column prop="foreignKey" label="外键关联" width="200">
              <template #default="{ row }">
                <div v-if="row.foreignKey" class="foreign-key-cell">
                  <el-icon><Link /></el-icon>
                  <el-link type="primary" @click="handleViewLinkedTable(row.foreignKey.table)">
                    {{ row.foreignKey.table }}
                  </el-link>
                  <span class="foreign-field">.{{ row.foreignKey.field }}</span>
                </div>
                <span v-else class="text-gray">-</span>
              </template>
            </el-table-column>
            <el-table-column prop="dict" label="码值字典" width="120">
              <template #default="{ row }">
                <el-link v-if="row.dict" type="success" @click="handleViewDict(row.dict)">
                  <el-icon><List /></el-icon>
                  {{ row.dict }}
                </el-link>
                <span v-else class="text-gray">-</span>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="说明" show-overflow-tooltip />
          </el-table>
        </el-tab-pane>

        <!-- 表关联关系 -->
        <el-tab-pane label="表关联关系" name="relations">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-card shadow="hover">
                <template #header>
                  <span><el-icon><Upload /></el-icon> 上游数据源（被引用）</span>
                </template>
                <el-table :data="getForeignKeysToThisTable(currentModel)" stripe>
                  <el-table-column prop="table" label="关联表" width="200">
                    <template #default="{ row }">
                      <el-link type="primary" @click="handleViewLinkedTable(row.table)">
                        {{ row.table }}
                      </el-link>
                    </template>
                  </el-table-column>
                  <el-table-column prop="field" label="关联字段" width="150" />
                  <el-table-column prop="relation" label="关联类型" width="100">
                    <template #default="{ row }">
                      <el-tag size="small" type="warning">N:1</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="description" label="说明" show-overflow-tooltip />
                </el-table>
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card shadow="hover">
                <template #header>
                  <span><el-icon><Download /></el-icon> 下游表（引用其他表）</span>
                </template>
                <el-table :data="getForeignKeysFromThisTable(currentModel)" stripe>
                  <el-table-column prop="table" label="关联表" width="200">
                    <template #default="{ row }">
                      <el-link type="primary" @click="handleViewLinkedTable(row.table)">
                        {{ row.table }}
                      </el-link>
                    </template>
                  </el-table-column>
                  <el-table-column prop="localField" label="本表字段" width="150" />
                  <el-table-column prop="foreignField" label="外键字段" width="150" />
                  <el-table-column prop="relation" label="关联类型" width="100">
                    <template #default="{ row }">
                      <el-tag size="small" type="success">1:N</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="description" label="说明" show-overflow-tooltip />
                </el-table>
              </el-card>
            </el-col>
          </el-row>

          <el-divider content-position="left">表关系图</el-divider>
          <div class="erd-container">
            <div class="erd-node" v-for="node in getRelatedTables(currentModel)" :key="node.table" @click="handleViewLinkedTable(node.table)">
              <div class="node-header" :class="node.type">
                <el-icon><Files /></el-icon>
                <span>{{ node.table }}</span>
              </div>
              <div class="node-fields">
                <div v-for="field in node.fields.slice(0, 5)" :key="field" class="field-item">
                  {{ field }}
                </div>
                <div v-if="node.fields.length > 5" class="field-more">
                  ...还有{{ node.fields.length - 5 }}个字段
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 数据预览 -->
        <el-tab-pane label="数据预览" name="preview">
          <el-table :data="currentModel.previewData || mockPreviewData" stripe border max-height="400">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="field1" label="字段1" width="150" />
            <el-table-column prop="field2" label="字段2" width="150" />
            <el-table-column prop="field3" label="字段3" width="150" />
            <el-table-column prop="createTime" label="创建时间" width="180" />
          </el-table>
        </el-tab-pane>

        <!-- 码值字典 -->
        <el-tab-pane label="码值字典" name="dictionary">
          <div class="dictionary-section">
            <el-alert type="success" :closable="false" show-icon style="margin-bottom: 16px">
              <template #title>
                该表使用的码值字典
              </template>
              <p style="margin: 8px 0 0 0; font-size: 13px; color: #606266;">
                点击字典名称查看详细码值
              </p>
            </el-alert>

            <el-collapse v-model="activeDicts" accordion>
              <el-collapse-item v-for="dict in getTableDictionaries(currentModel)" :key="dict.name" :name="dict.name">
                <template #title>
                  <div class="dict-title">
                    <el-icon><Notebook /></el-icon>
                    <span class="dict-name">{{ dict.name }}</span>
                    <el-tag size="small" type="info">{{ dict.values.length }} 个码值</el-tag>
                  </div>
                </template>
                <el-table :data="dict.values" stripe border size="small">
                  <el-table-column prop="code" label="码值" width="100" />
                  <el-table-column prop="label" label="显示名称" width="200" />
                  <el-table-column prop="description" label="说明" show-overflow-tooltip />
                  <el-table-column prop="sort" label="排序" width="80" align="center" />
                  <el-table-column prop="status" label="状态" width="80" align="center">
                    <template #default="{ row }">
                      <el-tag :type="row.status === '启用' ? 'success' : 'info'" size="small">
                        {{ row.status }}
                      </el-tag>
                    </template>
                  </el-table-column>
                </el-table>
              </el-collapse-item>
            </el-collapse>

            <el-empty v-if="getTableDictionaries(currentModel).length === 0" description="该表没有使用码值字典" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <!-- 码值字典查看对话框 -->
    <el-dialog v-model="dictDialogVisible" :title="`码值字典 - ${currentDictName}`" width="700px">
      <el-table :data="currentDictValues" stripe border>
        <el-table-column prop="code" label="码值" width="100" />
        <el-table-column prop="label" label="显示名称" width="200" />
        <el-table-column prop="description" label="说明" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === '启用' ? 'success' : 'info'" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 创建/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="模型名称" required>
          <el-input v-model="form.name" placeholder="请输入模型名称" />
        </el-form-item>
        <el-form-item label="物理表名" required>
          <el-input v-model="form.tableName" placeholder="请输入物理表名" />
        </el-form-item>
        <el-form-item label="所属分类" required>
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option label="公共模型" value="public" />
            <el-option label="企业模型" value="enterprise" />
            <el-option label="穿透式监管" value="regulatory" />
            <el-option label="全面风险管理" value="risk" />
            <el-option label="自助分析" value="analysis" />
          </el-select>
        </el-form-item>
        <el-form-item label="更新频率">
          <el-select v-model="form.updateFrequency" placeholder="请选择更新频率">
            <el-option label="实时" value="实时" />
            <el-option label="每小时" value="每小时" />
            <el-option label="每天" value="每天" />
            <el-option label="每周" value="每周" />
            <el-option label="每月" value="每月" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联数据源">
          <el-select v-model="form.sources" multiple placeholder="请选择关联数据源">
            <el-option label="财务系统" value="财务系统" />
            <el-option label="ERP系统" value="ERP系统" />
            <el-option label="CRM系统" value="CRM系统" />
            <el-option label="资金系统" value="资金系统" />
            <el-option label="征信系统" value="征信系统" />
          </el-select>
        </el-form-item>
        <el-form-item label="模型描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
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
import {
  Plus, Grid, OfficeBuilding, Monitor, Star, DataAnalysis,
  DataLine, Money, User, Warning, Management, Document, Coin,
  MoreFilled, Link, List, Upload, Download, Notebook, Files, Bell,
  CreditCard, Timer, Tickets, Van, Connection, Location, DocumentChecked,
  Operation, Histogram, Odometer, TrendCharts, PieChart
} from '@element-plus/icons-vue'

const activeCategory = ref('public')
const detailVisible = ref(false)
const detailActiveTab = ref('basic')
const dialogVisible = ref(false)
const dialogTitle = ref('创建数据模型')
const currentModel = ref({})
const dictDialogVisible = ref(false)
const currentDictName = ref('')
const currentDictValues = ref([])
const activeDicts = ref([])

const form = ref({
  name: '',
  tableName: '',
  category: 'public',
  updateFrequency: '',
  sources: [],
  description: ''
})

const mockPreviewData = ref([
  { id: '1', field1: '企业A', field2: '100000', field3: '50000', createTime: '2024-01-15 10:00:00' },
  { id: '2', field1: '企业B', field2: '200000', field3: '80000', createTime: '2024-01-15 11:00:00' },
  { id: '3', field1: '企业C', field2: '150000', field3: '60000', createTime: '2024-01-15 12:00:00' }
])

// 码值字典
const dataDictionaries = {
  'RISK_LEVEL': [
    { code: 'HIGH', label: '高风险', description: '风险等级为高，需要重点关注', sort: 3, status: '启用' },
    { code: 'MEDIUM', label: '中风险', description: '风险等级为中，需要关注', sort: 2, status: '启用' },
    { code: 'LOW', label: '低风险', description: '风险等级为低，正常关注', sort: 1, status: '启用' }
  ],
  'RISK_TYPE': [
    { code: 'CREDIT', label: '信用风险', description: '借款人无法履约的风险', sort: 1, status: '启用' },
    { code: 'MARKET', label: '市场风险', description: '市场价格波动风险', sort: 2, status: '启用' },
    { code: 'LIQUIDITY', label: '流动性风险', description: '资金流动性不足风险', sort: 3, status: '启用' },
    { code: 'OPERATIONAL', label: '操作风险', description: '内部操作失误风险', sort: 4, status: '启用' }
  ],
  'ALERT_STATUS': [
    { code: 'PENDING', label: '待处置', description: '预警待处理', sort: 1, status: '启用' },
    { code: 'PROCESSING', label: '处置中', description: '正在处理中', sort: 2, status: '启用' },
    { code: 'RESOLVED', label: '已解决', description: '已处理完成', sort: 3, status: '启用' },
    { code: 'IGNORED', label: '已忽略', description: '已忽略该预警', sort: 4, status: '启用' }
  ],
  'ENTERPRISE_TYPE': [
    { code: 'GROUP', label: '集团总部', description: '集团总部企业', sort: 1, status: '启用' },
    { code: 'SUBSIDIARY', label: '子公司', description: '下属子公司', sort: 2, status: '启用' },
    { code: 'BRANCH', label: '分公司', description: '分公司机构', sort: 3, status: '启用' }
  ],
  'INDICATOR_TYPE': [
    { code: 'BASIC', label: '基础型', description: '基础指标，无需计算', sort: 1, status: '启用' },
    { code: 'FORMULA', label: '公式型', description: '通过公式计算得出的指标', sort: 2, status: '启用' },
    { code: 'AGGREGATE', label: '聚合型', description: '聚合汇总指标', sort: 3, status: '启用' },
    { code: 'DERIVED', label: '衍生型', description: '衍生计算指标', sort: 4, status: '启用' }
  ],
  'TRADE_TYPE': [
    { code: 'GOODS', label: '货物贸易', description: '实物商品贸易', sort: 1, status: '启用' },
    { code: 'SERVICES', label: '服务贸易', description: '服务类贸易', sort: 2, status: '启用' },
    { code: 'FINANCIAL', label: '金融贸易', description: '金融资产交易', sort: 3, status: '启用' }
  ],
  'FUND_DIRECTION': [
    { code: 'IN', label: '流入', description: '资金流入', sort: 1, status: '启用' },
    { code: 'OUT', label: '流出', description: '资金流出', sort: 2, status: '启用' }
  ],
  // 新增码值字典
  'ACCOUNT_TYPE': [
    { code: 'BASIC', label: '基本户', description: '基本存款账户', sort: 1, status: '启用' },
    { code: 'GENERAL', label: '一般户', description: '一般存款账户', sort: 2, status: '启用' },
    { code: 'SPECIAL', label: '专用户', description: '专用存款账户', sort: 3, status: '启用' },
    { code: 'TEMPORARY', label: '临时户', description: '临时存款账户', sort: 4, status: '启用' }
  ],
  'COMPANY_SIZE': [
    { code: 'LARGE', label: '大型', description: '大型企业', sort: 1, status: '启用' },
    { code: 'MEDIUM', label: '中型', description: '中型企业', sort: 2, status: '启用' },
    { code: 'SMALL', label: '小型', description: '小型企业', sort: 3, status: '启用' },
    { code: 'MICRO', label: '微型', description: '微型企业', sort: 4, status: '启用' }
  ],
  'BUSINESS_STATUS': [
    { code: 'ACTIVE', label: '存续', description: '企业正常经营', sort: 1, status: '启用' },
    { code: 'CANCELLED', label: '注销', description: '企业已注销', sort: 2, status: '启用' },
    { code: 'REVOKED', label: '吊销', description: '营业执照被吊销', sort: 3, status: '启用' },
    { code: 'SUSPENDED', label: '停业', description: '停业整顿', sort: 4, status: '启用' }
  ],
  'CONTRACT_TYPE': [
    { code: 'PURCHASE', label: '采购合同', description: '采购商品或服务', sort: 1, status: '启用' },
    { code: 'SALES', label: '销售合同', description: '销售商品或服务', sort: 2, status: '启用' },
    { code: 'SERVICE', label: '服务合同', description: '提供服务', sort: 3, status: '启用' },
    { code: 'LOAN', label: '借款合同', description: '资金借贷', sort: 4, status: '启用' }
  ],
  'INVOICE_TYPE': [
    { code: 'VAT_SPECIAL', label: '增值税专用发票', description: '专票', sort: 1, status: '启用' },
    { code: 'VAT_GENERAL', label: '增值税普通发票', description: '普票', sort: 2, status: '启用' },
    { code: 'ELECTRONIC', label: '电子发票', description: '电子形式发票', sort: 3, status: '启用' }
  ],
  'EVENT_TYPE': [
    { code: 'CREDIT', label: '信用风险', description: '信用风险事件', sort: 1, status: '启用' },
    { code: 'MARKET', label: '市场风险', description: '市场风险事件', sort: 2, status: '启用' },
    { code: 'OPERATIONAL', label: '操作风险', description: '操作风险事件', sort: 3, status: '启用' },
    { code: 'LIQUIDITY', label: '流动性风险', description: '流动性风险事件', sort: 4, status: '启用' },
    { code: 'COMPLIANCE', label: '合规风险', description: '合规风险事件', sort: 5, status: '启用' },
    { code: 'REPUTATION', label: '声誉风险', description: '声誉风险事件', sort: 6, status: '启用' },
    { code: 'STRATEGIC', label: '战略风险', description: '战略风险事件', sort: 7, status: '启用' }
  ],
  'EVENT_LEVEL': [
    { code: 'CRITICAL', label: '重大', description: '重大风险事件', sort: 1, status: '启用' },
    { code: 'MAJOR', label: '较大', description: '较大风险事件', sort: 2, status: '启用' },
    { code: 'GENERAL', label: '一般', description: '一般风险事件', sort: 3, status: '启用' },
    { code: 'MINOR', label: '较小', description: '较小风险事件', sort: 4, status: '启用' }
  ],
  'SCENARIO_TYPE': [
    { code: 'HISTORICAL', label: '历史情景', description: '基于历史事件的情景', sort: 1, status: '启用' },
    { code: 'HYPOTHETICAL', label: '假设情景', description: '假设的极端情景', sort: 2, status: '启用' },
    { code: 'REVERSE', label: '反向情景', description: '反向压力情景', sort: 3, status: '启用' }
  ],
  'INSTRUMENT_TYPE': [
    { code: 'BOND', label: '债券', description: '债券类工具', sort: 1, status: '启用' },
    { code: 'STOCK', label: '股票', description: '股票类工具', sort: 2, status: '启用' },
    { code: 'OPTION', label: '期权', description: '期权类工具', sort: 3, status: '启用' },
    { code: 'FUTURES', label: '期货', description: '期货类工具', sort: 4, status: '启用' },
    { code: 'SWAP', label: '互换', description: '互换类工具', sort: 5, status: '启用' }
  ],
  'TIME_BUCKET': [
    { code: 'OVERNIGHT', label: '隔夜', description: '隔夜期限', sort: 1, status: '启用' },
    { code: '7D', label: '7天', description: '7天内', sort: 2, status: '启用' },
    { code: '1M', label: '1月', description: '1个月内', sort: 3, status: '启用' },
    { code: '3M', label: '3月', description: '3个月内', sort: 4, status: '启用' },
    { code: '6M', label: '6月', description: '6个月内', sort: 5, status: '启用' },
    { code: '1Y', label: '1年', description: '1年内', sort: 6, status: '启用' },
    { code: '2Y', label: '2年', description: '2年内', sort: 7, status: '启用' },
    { code: '5Y_PLUS', label: '5年以上', description: '5年以上', sort: 8, status: '启用' }
  ],
  'RELATION_TYPE': [
    { code: 'INVESTMENT', label: '投资', description: '投资关系', sort: 1, status: '启用' },
    { code: 'GUARANTEE', label: '担保', description: '担保关系', sort: 2, status: '启用' },
    { code: 'SHAREHOLDING', label: '持股', description: '持股关系', sort: 3, status: '启用' },
    { code: 'TRADE', label: '交易', description: '交易关系', sort: 4, status: '启用' },
    { code: 'KINSHIP', label: '亲属', description: '亲属关系', sort: 5, status: '启用' }
  ],
  'GUARANTEE_METHOD': [
    { code: 'MORTGAGE', label: '抵押', description: '抵押担保', sort: 1, status: '启用' },
    { code: 'PLEDGE', label: '质押', description: '质押担保', sort: 2, status: '启用' },
    { code: 'GUARANTEE', label: '保证', description: '保证担保', sort: 3, status: '启用' },
    { code: 'NONE', label: '信用', description: '信用无担保', sort: 4, status: '启用' }
  ]
}

// 数据模型定义
const dataModels = ref([
  // 公共模型
  {
    id: 1,
    name: '企业基础信息模型',
    tableName: 'dm_enterprise_base',
    category: 'public',
    icon: 'OfficeBuilding',
    iconClass: 'icon-blue',
    sourceCount: 2,
    columnCount: 35,
    updateFrequency: '每天',
    recordCount: '156万',
    usedBy: 28,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-06-01 10:00:00',
    sources: ['ERP系统', '工商系统'],
    description: '企业基本信息模型，包含企业名称、统一社会信用代码、成立时间、注册资本、法定代表人、注册地址、行业分类、企业规模、经营状态、经营范围等基础字段'
  },
  {
    id: 2,
    name: '组织架构表',
    tableName: 'dm_organization',
    category: 'public',
    icon: 'Management',
    iconClass: 'icon-purple',
    sourceCount: 1,
    columnCount: 18,
    updateFrequency: '每周',
    recordCount: '2.3万',
    usedBy: 15,
    lastUpdate: '2024-01-14 03:00:00',
    createTime: '2023-06-05 14:00:00',
    sources: ['ERP系统'],
    description: '集团组织架构模型，支持多层级组织关系查询'
  },
  {
    id: 3,
    name: '日历维度表',
    tableName: 'dm_date_dimension',
    category: 'public',
    icon: 'Grid',
    iconClass: 'icon-green',
    sourceCount: 0,
    columnCount: 15,
    updateFrequency: '每月',
    recordCount: '3650',
    usedBy: 42,
    lastUpdate: '2024-01-01 00:00:00',
    createTime: '2023-01-01 00:00:00',
    sources: [],
    description: '日期维度模型，包含年、季度、月、周、日等时间维度字段'
  },
  // 企业模型
  {
    id: 101,
    name: '企业财务综合表',
    tableName: 'dm_enterprise_financial',
    category: 'enterprise',
    icon: 'Money',
    iconClass: 'icon-orange',
    sourceCount: 3,
    columnCount: 52,
    updateFrequency: '每天',
    recordCount: '892万',
    usedBy: 18,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-07-01 10:00:00',
    sources: ['财务系统', 'ERP系统', '资金系统'],
    description: '企业财务综合模型，整合资产负债表、利润表、现金流量表等财务数据'
  },
  {
    id: 102,
    name: '企业经营分析表',
    tableName: 'dm_enterprise_operation',
    category: 'enterprise',
    icon: 'TrendCharts',
    iconClass: 'icon-blue',
    sourceCount: 2,
    columnCount: 38,
    updateFrequency: '每周',
    recordCount: '456万',
    usedBy: 12,
    lastUpdate: '2024-01-14 03:00:00',
    createTime: '2023-07-10 14:00:00',
    sources: ['ERP系统', 'CRM系统'],
    description: '企业经营分析模型，包含营收、成本、利润率、增长率等经营指标'
  },
  {
    id: 103,
    name: '企业信用评分表',
    tableName: 'dm_enterprise_credit',
    category: 'enterprise',
    icon: 'User',
    iconClass: 'icon-cyan',
    sourceCount: 3,
    columnCount: 45,
    updateFrequency: '每月',
    recordCount: '23.4万',
    usedBy: 8,
    lastUpdate: '2024-01-10 02:00:00',
    createTime: '2023-08-01 10:00:00',
    sources: ['征信系统', '财务系统', 'ERP系统'],
    description: '企业信用评分模型，包含信用等级、信用分、历史违约记录等'
  },
  // 穿透式监管模型
  {
    id: 201,
    name: '关联交易分析表',
    tableName: 'reg_related_party_trade',
    category: 'regulatory',
    icon: 'DataLine',
    iconClass: 'icon-red',
    sourceCount: 2,
    columnCount: 42,
    updateFrequency: '每天',
    recordCount: '1256万',
    usedBy: 10,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-09-01 10:00:00',
    sources: ['ERP系统', '资金系统'],
    description: '关联交易分析模型，识别集团内部关联交易，支持多层级穿透查询'
  },
  {
    id: 202,
    name: '资金流向追踪表',
    tableName: 'reg_fund_flow_tracking',
    category: 'regulatory',
    icon: 'Coin',
    iconClass: 'icon-yellow',
    sourceCount: 2,
    columnCount: 35,
    updateFrequency: '实时',
    recordCount: '5678万',
    usedBy: 15,
    lastUpdate: '2024-01-15 10:30:00',
    createTime: '2023-09-15 14:00:00',
    sources: ['资金系统', '银行系统'],
    description: '资金流向追踪模型，实时追踪资金流动路径，识别异常资金往来'
  },
  {
    id: 203,
    name: '虚假贸易识别表',
    tableName: 'reg_false_trade_detection',
    category: 'regulatory',
    icon: 'Warning',
    iconClass: 'icon-pink',
    sourceCount: 3,
    columnCount: 58,
    updateFrequency: '每天',
    recordCount: '342万',
    usedBy: 6,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-10-01 10:00:00',
    sources: ['ERP系统', '海关系统', '税务系统'],
    description: '虚假贸易识别模型，通过多维度数据识别虚假贸易行为'
  },
  {
    id: 204,
    name: '股权穿透表',
    tableName: 'reg_equity_penetration',
    category: 'regulatory',
    icon: 'PieChart',
    iconClass: 'icon-purple',
    sourceCount: 2,
    columnCount: 28,
    updateFrequency: '每周',
    recordCount: '89万',
    usedBy: 9,
    lastUpdate: '2024-01-14 03:00:00',
    createTime: '2023-10-15 14:00:00',
    sources: ['工商系统', 'ERP系统'],
    description: '股权穿透模型，支持多层级股权关系查询和穿透分析'
  },
  {
    id: 205,
    name: '货物运输追踪表',
    tableName: 'reg_goods_transport',
    category: 'regulatory',
    icon: 'Van',
    iconClass: 'icon-cyan',
    sourceCount: 3,
    columnCount: 45,
    updateFrequency: '实时',
    recordCount: '2345万',
    usedBy: 12,
    lastUpdate: '2024-01-15 10:30:00',
    createTime: '2023-11-01 10:00:00',
    sources: ['物流系统', '海关系统', 'ERP系统'],
    description: '货物运输追踪模型，实时追踪货物运输全过程，监控物流、资金流、信息流的一致性'
  },
  {
    id: 206,
    name: '合同履约监控表',
    tableName: 'reg_contract_performance',
    category: 'regulatory',
    icon: 'Document',
    iconClass: 'icon-orange',
    sourceCount: 2,
    columnCount: 38,
    updateFrequency: '每天',
    recordCount: '678万',
    usedBy: 8,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-11-15 14:00:00',
    sources: ['合同系统', '财务系统'],
    description: '合同履约监控模型，跟踪合同执行情况，识别违约风险和异常变更'
  },
  {
    id: 207,
    name: '多层嵌套交易识别表',
    tableName: 'reg_nested_transaction',
    category: 'regulatory',
    icon: 'Connection',
    iconClass: 'icon-red',
    sourceCount: 4,
    columnCount: 52,
    updateFrequency: '每天',
    recordCount: '445万',
    usedBy: 11,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-12-01 10:00:00',
    sources: ['ERP系统', '财务系统', '税务系统', '工商系统'],
    description: '多层嵌套交易识别模型，识别集团内部多层嵌套的关联交易模式'
  },
  {
    id: 208,
    name: '大额资金监测表',
    tableName: 'reg_large_amount_monitor',
    category: 'regulatory',
    icon: 'Money',
    iconClass: 'icon-yellow',
    sourceCount: 3,
    columnCount: 32,
    updateFrequency: '实时',
    recordCount: '1234万',
    usedBy: 20,
    lastUpdate: '2024-01-15 10:30:00',
    createTime: '2023-12-15 14:00:00',
    sources: ['资金系统', '银行系统', '支付系统'],
    description: '大额资金监测模型，实时监控大额和异常资金流动，符合监管要求'
  },
  {
    id: 209,
    name: '异常交易行为识别表',
    tableName: 'reg_abnormal_transaction',
    category: 'regulatory',
    icon: 'Warning',
    iconClass: 'icon-pink',
    sourceCount: 5,
    columnCount: 48,
    updateFrequency: '每天',
    recordCount: '567万',
    usedBy: 14,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2024-01-05 10:00:00',
    sources: ['ERP系统', '财务系统', '资金系统', '税务系统', '工商系统'],
    description: '异常交易行为识别模型，通过多维度分析识别异常交易模式和风险行为'
  },
  // 全面风险管理模型
  {
    id: 301,
    name: '企业风险评分表',
    tableName: 'risk_enterprise_score',
    category: 'risk',
    icon: 'TrendCharts',
    iconClass: 'icon-blue',
    sourceCount: 3,
    columnCount: 32,
    updateFrequency: '每天',
    recordCount: '156万',
    usedBy: 22,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-11-01 10:00:00',
    sources: ['财务系统', '征信系统', 'ERP系统'],
    description: '企业风险评分模型，综合评估企业各类风险，生成风险评分和等级'
  },
  {
    id: 302,
    name: '风险预警表',
    tableName: 'risk_alert',
    category: 'risk',
    icon: 'Bell',
    iconClass: 'icon-blue',
    sourceCount: 4,
    columnCount: 28,
    updateFrequency: '实时',
    recordCount: '89万',
    usedBy: 18,
    lastUpdate: '2024-01-15 10:30:00',
    createTime: '2023-11-15 14:00:00',
    sources: ['财务系统', 'ERP系统', '资金系统', '规则引擎'],
    description: '风险预警模型，实时监控各类风险指标，触发预警信号'
  },
  {
    id: 303,
    name: '风险指标表',
    tableName: 'risk_indicator',
    category: 'risk',
    icon: 'DataLine',
    iconClass: 'icon-green',
    sourceCount: 3,
    columnCount: 25,
    updateFrequency: '每天',
    recordCount: '456万',
    usedBy: 15,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-12-01 10:00:00',
    sources: ['财务系统', 'ERP系统', '监管系统'],
    description: '风险指标模型，存储各类风险指标的定义、阈值、计算方法等'
  },
  {
    id: 304,
    name: '信用风险计量表',
    tableName: 'risk_credit_measurement',
    category: 'risk',
    icon: 'Coin',
    iconClass: 'icon-purple',
    sourceCount: 3,
    columnCount: 65,
    updateFrequency: '每天',
    recordCount: '2345万',
    usedBy: 12,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-12-15 14:00:00',
    sources: ['财务系统', '征信系统', 'ERP系统'],
    description: '信用风险计量模型，计算违约概率(PD)、违约损失率(LGD)、风险暴露(EAD)等'
  },
  {
    id: 305,
    name: '流动性风险表',
    tableName: 'risk_liquidity',
    category: 'risk',
    icon: 'Management',
    iconClass: 'icon-cyan',
    sourceCount: 2,
    columnCount: 42,
    updateFrequency: '每天',
    recordCount: '567万',
    usedBy: 10,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2024-01-05 10:00:00',
    sources: ['资金系统', '财务系统'],
    description: '流动性风险模型，监测流动性覆盖率(LCR)、净稳定资金率(NSFR)等指标'
  },
  {
    id: 306,
    name: '市场风险计量表',
    tableName: 'risk_market_measurement',
    category: 'risk',
    icon: 'TrendCharts',
    iconClass: 'icon-orange',
    sourceCount: 4,
    columnCount: 58,
    updateFrequency: '每天',
    recordCount: '3456万',
    usedBy: 15,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-12-20 10:00:00',
    sources: ['交易系统', '行情系统', '财务系统', '风控系统'],
    description: '市场风险计量模型，计算VaR（风险价值）、敏感度、压力测试等市场风险指标'
  },
  {
    id: 307,
    name: '操作风险损失数据表',
    tableName: 'risk_operational_loss',
    category: 'risk',
    icon: 'DocumentDelete',
    iconClass: 'icon-red',
    sourceCount: 5,
    columnCount: 52,
    updateFrequency: '实时',
    recordCount: '12万',
    usedBy: 18,
    lastUpdate: '2024-01-15 10:30:00',
    createTime: '2023-11-20 14:00:00',
    sources: ['内审系统', '法务系统', '财务系统', '业务系统', '合规系统'],
    description: '操作风险损失数据模型，收集和分类操作风险损失事件，支持损失分布法计量'
  },
  {
    id: 308,
    name: '压力测试表',
    tableName: 'risk_stress_test',
    category: 'risk',
    icon: 'Odometer',
    iconClass: 'icon-purple',
    sourceCount: 6,
    columnCount: 68,
    updateFrequency: '每周',
    recordCount: '4560',
    usedBy: 20,
    lastUpdate: '2024-01-14 03:00:00',
    createTime: '2023-10-25 10:00:00',
    sources: ['风险系统', '财务系统', '资金系统', '交易系统', 'ERP系统', '宏观经济数据'],
    description: '压力测试模型，模拟极端情景下的风险暴露，评估资本充足性'
  },
  {
    id: 309,
    name: '风险集中度分析表',
    tableName: 'risk_concentration',
    category: 'risk',
    icon: 'PieChart',
    iconClass: 'icon-cyan',
    sourceCount: 3,
    columnCount: 42,
    updateFrequency: '每天',
    recordCount: '234万',
    usedBy: 12,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-12-10 14:00:00',
    sources: ['业务系统', '财务系统', '客户关系系统'],
    description: '风险集中度分析模型，分析行业、区域、客户等维度的风险集中度'
  },
  {
    id: 310,
    name: '资本充足率计算表',
    tableName: 'risk_capital_adequacy',
    category: 'risk',
    icon: 'Histogram',
    iconClass: 'icon-blue',
    sourceCount: 4,
    columnCount: 75,
    updateFrequency: '每天',
    recordCount: '1250',
    usedBy: 25,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-11-10 10:00:00',
    sources: ['财务系统', '风险系统', '监管系统', '资金系统'],
    description: '资本充足率计算模型，计算核心资本充足率、一级资本充足率、总资本充足率等监管指标'
  },
  {
    id: 311,
    name: '风险暴露计量表',
    tableName: 'risk_exposure',
    category: 'risk',
    icon: 'DataLine',
    iconClass: 'icon-yellow',
    sourceCount: 5,
    columnCount: 55,
    updateFrequency: '每天',
    recordCount: '5678万',
    usedBy: 16,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-12-05 14:00:00',
    sources: ['业务系统', '财务系统', '资金系统', '交易系统', '担保系统'],
    description: '风险暴露计量模型，计量各类业务的风险暴露(EAD)，支持信用风险和资本计算'
  },
  {
    id: 312,
    name: '风险缓释表',
    tableName: 'risk_mitigation',
    category: 'risk',
    icon: 'Shield',
    iconClass: 'icon-green',
    sourceCount: 4,
    columnCount: 38,
    updateFrequency: '每天',
    recordCount: '89万',
    usedBy: 14,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2024-01-02 10:00:00',
    sources: ['担保系统', '押品系统', '财务系统', '法务系统'],
    description: '风险缓释模型，管理抵押品、担保、净额结算等风险缓释工具，降低风险暴露'
  },
  {
    id: 313,
    name: '风险关联图谱表',
    tableName: 'risk_network_graph',
    category: 'risk',
    icon: 'Connection',
    iconClass: 'icon-pink',
    sourceCount: 3,
    columnCount: 48,
    updateFrequency: '每小时',
    recordCount: '1234万',
    usedBy: 10,
    lastUpdate: '2024-01-15 09:00:00',
    createTime: '2023-11-25 14:00:00',
    sources: ['关系图谱系统', '业务系统', '企业数据系统'],
    description: '风险关联图谱模型，构建企业间、业务间的风险关联网络，识别传染性风险'
  },
  {
    id: 314,
    name: '风险偏好设置表',
    tableName: 'risk_appetite',
    category: 'risk',
    icon: 'Setting',
    iconClass: 'icon-blue',
    sourceCount: 2,
    columnCount: 32,
    updateFrequency: '每月',
    recordCount: '450',
    usedBy: 30,
    lastUpdate: '2024-01-10 02:00:00',
    createTime: '2023-09-20 10:00:00',
    sources: ['风险管理系统', '战略规划系统'],
    description: '风险偏好设置模型，定义和管理各类风险的风险限额、偏好指标和容忍度'
  },
  {
    id: 315,
    name: '风险报告表',
    tableName: 'risk_report',
    category: 'risk',
    icon: 'Document',
    iconClass: 'icon-purple',
    sourceCount: 6,
    columnCount: 45,
    updateFrequency: '每周',
    recordCount: '8900',
    usedBy: 35,
    lastUpdate: '2024-01-14 03:00:00',
    createTime: '2023-10-10 14:00:00',
    sources: ['风险系统', '财务系统', '业务系统', '监管系统', 'BI系统', '报表系统'],
    description: '风险报告模型，生成各类风险报告（日报、周报、月报、监管报告），支持风险可视化分析'
  },
  // 自助分析模型
  {
    id: 401,
    name: '指标定义表',
    tableName: 'ana_indicator_definition',
    category: 'analysis',
    icon: 'DataAnalysis',
    iconClass: 'icon-purple',
    sourceCount: 2,
    columnCount: 38,
    updateFrequency: '每周',
    recordCount: '1250',
    usedBy: 35,
    lastUpdate: '2024-01-14 03:00:00',
    createTime: '2023-09-01 10:00:00',
    sources: ['指标管理系统', '业务系统'],
    description: '指标定义模型，存储指标的元数据信息，包括名称、编码、类型、计算公式、数据来源等'
  },
  {
    id: 402,
    name: '指标数据表',
    tableName: 'ana_indicator_data',
    category: 'analysis',
    icon: 'DataLine',
    iconClass: 'icon-green',
    sourceCount: 5,
    columnCount: 22,
    updateFrequency: '每天',
    recordCount: '1.2亿',
    usedBy: 42,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-09-15 14:00:00',
    sources: ['财务系统', 'ERP系统', '资金系统', '监管系统', '征信系统'],
    description: '指标数据模型，存储各类指标的实际数据，支持时间序列查询和对比分析'
  },
  {
    id: 403,
    name: '报表定义表',
    tableName: 'ana_report_definition',
    category: 'analysis',
    icon: 'Document',
    iconClass: 'icon-orange',
    sourceCount: 1,
    columnCount: 28,
    updateFrequency: '每周',
    recordCount: '156',
    usedBy: 25,
    lastUpdate: '2024-01-10 02:00:00',
    createTime: '2023-10-01 10:00:00',
    sources: ['报表系统'],
    description: '报表定义模型，存储报表的配置信息，包括布局、样式、数据源、参数等'
  },
  {
    id: 404,
    name: '报表数据表',
    tableName: 'ana_report_data',
    category: 'analysis',
    icon: 'Files',
    iconClass: 'icon-cyan',
    sourceCount: 3,
    columnCount: 18,
    updateFrequency: '每天',
    recordCount: '890万',
    usedBy: 20,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-10-15 14:00:00',
    sources: ['报表系统', '数据仓库', '缓存系统'],
    description: '报表数据模型，存储报表的查询结果和缓存数据'
  },
  // ========== 新增数据模型（P0优先级 - 核心基础表）==========
  {
    id: 501,
    name: '账户信息表',
    tableName: 'dm_account',
    category: 'public',
    icon: 'CreditCard',
    iconClass: 'icon-blue',
    sourceCount: 2,
    columnCount: 10,
    updateFrequency: '每天',
    recordCount: '45万',
    usedBy: 15,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-06-10 10:00:00',
    sources: ['资金系统', '银行系统'],
    description: '账户信息模型，存储企业各类银行账户信息，支撑资金流向追踪功能'
  },
  {
    id: 502,
    name: '监管指标定义表',
    tableName: 'reg_indicator',
    category: 'regulatory',
    icon: 'DataLine',
    iconClass: 'icon-purple',
    sourceCount: 1,
    columnCount: 12,
    updateFrequency: '每月',
    recordCount: '16',
    usedBy: 35,
    lastUpdate: '2024-01-10 02:00:00',
    createTime: '2023-08-01 10:00:00',
    sources: ['监管系统'],
    description: '监管指标定义模型，管理16项监管指标的元数据，包括计算公式、阈值、频率等'
  },
  {
    id: 503,
    name: '监管指标数据表',
    tableName: 'reg_indicator_data',
    category: 'regulatory',
    icon: 'TrendCharts',
    iconClass: 'icon-green',
    sourceCount: 5,
    columnCount: 10,
    updateFrequency: '每天',
    recordCount: '5670',
    usedBy: 30,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-08-01 14:00:00',
    sources: ['财务系统', '风险系统', '监管系统', '资金系统', 'ERP系统'],
    description: '监管指标数据模型，存储16项监管指标的历史数据，支持趋势分析和合规性检查'
  },
  {
    id: 504,
    name: '压力测试情景库表',
    tableName: 'stress_scenario',
    category: 'risk',
    icon: 'Odometer',
    iconClass: 'icon-red',
    sourceCount: 2,
    columnCount: 9,
    updateFrequency: '每月',
    recordCount: '45',
    usedBy: 20,
    lastUpdate: '2024-01-10 02:00:00',
    createTime: '2023-09-01 10:00:00',
    sources: ['风险系统', '宏观经济数据'],
    description: '压力测试情景库模型，管理各类压力测试情景，支持历史情景、假设情景、反向情景，包含JSON格式冲击参数'
  },
  {
    id: 505,
    name: '投资组合表',
    tableName: 'portfolio',
    category: 'risk',
    icon: 'Histogram',
    iconClass: 'icon-orange',
    sourceCount: 2,
    columnCount: 9,
    updateFrequency: '每天',
    recordCount: '1250',
    usedBy: 15,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-10-01 10:00:00',
    sources: ['交易系统', '财务系统'],
    description: '投资组合模型，管理各类投资组合，包含组合类型、久期、凸性等风险计量参数，支撑市场风险VaR计算'
  },
  {
    id: 506,
    name: '金融工具表',
    tableName: 'financial_instrument',
    category: 'risk',
    icon: 'Coin',
    iconClass: 'icon-cyan',
    sourceCount: 3,
    columnCount: 11,
    updateFrequency: '每周',
    recordCount: '3450',
    usedBy: 18,
    lastUpdate: '2024-01-14 02:00:00',
    createTime: '2023-10-01 14:00:00',
    sources: ['交易系统', '行情系统', '财务系统'],
    description: '金融工具模型，管理债券、股票、期权、期货、互换等各类金融工具的基础信息'
  },
  {
    id: 507,
    name: 'G21流动性缺口表',
    tableName: 'g21_liquidity_gap',
    category: 'risk',
    icon: 'Timer',
    iconClass: 'icon-yellow',
    sourceCount: 2,
    columnCount: 10,
    updateFrequency: '每天',
    recordCount: '8900',
    usedBy: 25,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-11-01 10:00:00',
    sources: ['资金系统', '财务系统'],
    description: 'G21流动性缺口模型，按期限档位（隔夜、7天、1月等）统计流动性缺口，计算缺口率和累计缺口，支撑流动性风险管理'
  },
  {
    id: 508,
    name: '风险事件表',
    tableName: 'risk_event',
    category: 'risk',
    icon: 'Warning',
    iconClass: 'icon-pink',
    sourceCount: 6,
    columnCount: 18,
    updateFrequency: '实时',
    recordCount: '1250',
    usedBy: 40,
    lastUpdate: '2024-01-15 10:30:00',
    createTime: '2023-09-15 14:00:00',
    sources: ['内审系统', '法务系统', '合规系统', '业务系统', '财务系统', '风险系统'],
    description: '风险事件模型，统一管理各类风险事件（信用、市场、操作、流动性、合规、声誉、战略），包含事件等级、处置流程、完成时限等'
  },
  // ========== P1优先级 - 重要支撑表 ==========
  {
    id: 601,
    name: '股东信息表',
    tableName: 'dm_shareholder',
    category: 'enterprise',
    icon: 'User',
    iconClass: 'icon-purple',
    sourceCount: 2,
    columnCount: 9,
    updateFrequency: '每周',
    recordCount: '45万',
    usedBy: 12,
    lastUpdate: '2024-01-14 02:00:00',
    createTime: '2023-07-15 10:00:00',
    sources: ['工商系统', 'ERP系统'],
    description: '股东信息模型，管理企业股东结构，包含持股比例、认缴出资、实缴出资、实际控制人标识，支撑股权穿透分析'
  },
  {
    id: 602,
    name: '合同明细表',
    tableName: 'dm_contract',
    category: 'regulatory',
    icon: 'Document',
    iconClass: 'icon-orange',
    sourceCount: 2,
    columnCount: 12,
    updateFrequency: '每天',
    recordCount: '234万',
    usedBy: 10,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-08-15 14:00:00',
    sources: ['合同系统', '财务系统'],
    description: '合同明细模型，管理采购、销售、服务、借款等各类合同，包含合同金额、签订日期、履约状态、违约信息，支撑合同履约监控'
  },
  {
    id: 603,
    name: '发票信息表',
    tableName: 'dm_invoice',
    category: 'regulatory',
    icon: 'Tickets',
    iconClass: 'icon-cyan',
    sourceCount: 2,
    columnCount: 13,
    updateFrequency: '每天',
    recordCount: '567万',
    usedBy: 8,
    lastUpdate: '2024-01-15 02:00:00',
    createTime: '2023-09-01 10:00:00',
    sources: ['税务系统', 'ERP系统'],
    description: '发票信息模型，管理增值税专用发票、普通发票、电子发票，包含购买方、销售方、货物服务、认证状态、异常标识，支撑虚假贸易识别'
  },
  {
    id: 604,
    name: '物流明细表',
    tableName: 'dm_logistics',
    category: 'regulatory',
    icon: 'Van',
    iconClass: 'icon-green',
    sourceCount: 3,
    columnCount: 14,
    updateFrequency: '实时',
    recordCount: '1234万',
    usedBy: 12,
    lastUpdate: '2024-01-15 10:30:00',
    createTime: '2023-09-15 14:00:00',
    sources: ['物流系统', '海关系统', 'ERP系统'],
    description: '物流明细模型，管理货物运输信息，包含运单号、发货人、收货人、货物名称、重量、价值、运输状态、轨迹信息，支撑货物运输追踪'
  },
  {
    id: 605,
    name: '网络关系图数据表',
    tableName: 'dm_relation_graph',
    category: 'public',
    icon: 'Connection',
    iconClass: 'icon-pink',
    sourceCount: 3,
    columnCount: 11,
    updateFrequency: '每小时',
    recordCount: '2345万',
    usedBy: 18,
    lastUpdate: '2024-01-15 09:00:00',
    createTime: '2023-10-01 10:00:00',
    sources: ['关系图谱系统', '业务系统', '企业数据系统'],
    description: '网络关系图模型，存储企业间、个人间的投资、担保、持股、交易、亲属等关系网络数据，支撑关系图谱可视化和风险传染分析'
  },
  {
    id: 606,
    name: '财务报表明细表',
    tableName: 'dm_financial_statement',
    category: 'enterprise',
    icon: 'Money',
    iconClass: 'icon-blue',
    sourceCount: 2,
    columnCount: 10,
    updateFrequency: '每月',
    recordCount: '890万',
    usedBy: 22,
    lastUpdate: '2024-01-10 02:00:00',
    createTime: '2023-07-20 14:00:00',
    sources: ['财务系统', 'ERP系统'],
    description: '财务报表明细模型，存储资产负债表、利润表、现金流量表的明细项目数据，包含报表类型、报告日期、项目金额、审计意见，支撑财务分析'
  },
  {
    id: 607,
    name: '行业分类表',
    tableName: 'dm_industry',
    category: 'public',
    icon: 'Grid',
    iconClass: 'icon-purple',
    sourceCount: 1,
    columnCount: 7,
    updateFrequency: '每月',
    recordCount: '1500',
    usedBy: 28,
    lastUpdate: '2024-01-10 02:00:00',
    createTime: '2023-06-01 10:00:00',
    sources: ['国家统计局'],
    description: '行业分类模型，按照国民经济行业分类标准，包含行业代码、行业名称、层级、风险权重，支撑风险集中度分析'
  },
  {
    id: 608,
    name: '地区分类表',
    tableName: 'dm_region',
    category: 'public',
    icon: 'Location',
    iconClass: 'icon-green',
    sourceCount: 1,
    columnCount: 7,
    updateFrequency: '每月',
    recordCount: '3500',
    usedBy: 25,
    lastUpdate: '2024-01-10 02:00:00',
    createTime: '2023-06-01 14:00:00',
    sources: ['民政部'],
    description: '地区分类模型，按照省、市、区县三级行政区划，包含地区代码、地区名称、层级、风险等级，支撑风险集中度分析'
  },
  // ========== P2优先级 - 配置表 ==========
  {
    id: 701,
    name: '监管规则表',
    tableName: 'reg_rule',
    category: 'regulatory',
    icon: 'DocumentChecked',
    iconClass: 'icon-blue',
    sourceCount: 1,
    columnCount: 11,
    updateFrequency: '每周',
    recordCount: '125',
    usedBy: 30,
    lastUpdate: '2024-01-14 02:00:00',
    createTime: '2023-08-20 10:00:00',
    sources: ['监管系统'],
    description: '监管规则模型，管理各类监管规则的定义，包含规则表达式、参数、阈值、处置措施，支持规则引擎动态配置'
  },
  {
    id: 702,
    name: '预警规则表',
    tableName: 'alert_rule',
    category: 'risk',
    icon: 'Bell',
    iconClass: 'icon-yellow',
    sourceCount: 2,
    columnCount: 10,
    updateFrequency: '每周',
    recordCount: '85',
    usedBy: 35,
    lastUpdate: '2024-01-14 02:00:00',
    createTime: '2023-09-10 14:00:00',
    sources: ['风险系统', '规则引擎'],
    description: '预警规则模型，管理预警监控规则，包含监控对象、监控指标、预警条件、预警等级、通知渠道，支撑实时预警系统'
  },
  {
    id: 703,
    name: '报告模板表',
    tableName: 'report_template',
    category: 'analysis',
    icon: 'Document',
    iconClass: 'icon-orange',
    sourceCount: 1,
    columnCount: 8,
    updateFrequency: '每月',
    recordCount: '45',
    usedBy: 25,
    lastUpdate: '2024-01-10 02:00:00',
    createTime: '2023-10-10 10:00:00',
    sources: ['报表系统'],
    description: '报告模板模型，管理各类报告模板配置，包含模板类型、内容结构（JSON/HTML）、数据源配置、图表配置，支撑智能报告生成'
  },
  {
    id: 704,
    name: '风险处置流程表',
    tableName: 'risk_disposition',
    category: 'risk',
    icon: 'Operation',
    iconClass: 'icon-cyan',
    sourceCount: 1,
    columnCount: 9,
    updateFrequency: '每月',
    recordCount: '125',
    usedBy: 30,
    lastUpdate: '2024-01-10 02:00:00',
    createTime: '2023-11-01 14:00:00',
    sources: ['风险管理系统'],
    description: '风险处置流程模型，管理各类风险事件的处置流程，包含处置步骤、步骤顺序、责任角色、完成时限，支撑风险事件规范化处置'
  }
])

// 表结构定义（包含主键、外键、码值字典）
const modelColumns = {
  201: [ // 关联交易分析模型
    { name: 'trade_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '交易ID' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'related_party_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '关联方企业ID（外键）' },
    { name: 'trade_type', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'TRADE_TYPE', description: '交易类型' },
    { name: 'trade_amount', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '交易金额' },
    { name: 'trade_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '交易日期' },
    { name: 'risk_level', type: 'VARCHAR', length: '10', nullable: true, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'LOW', dict: 'RISK_LEVEL', description: '风险等级' },
    { name: 'create_time', type: 'TIMESTAMP', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'CURRENT_TIMESTAMP', dict: null, description: '创建时间' }
  ],
  202: [ // 资金流向追踪模型
    { name: 'flow_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '流水ID' },
    { name: 'from_account_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_account', field: 'account_id' }, dict: null, description: '转出账户ID（外键）' },
    { name: 'to_account_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_account', field: 'account_id' }, dict: null, description: '转入账户ID（外键）' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'amount', type: 'DECIMAL', length: '18_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '金额' },
    { name: 'direction', type: 'VARCHAR', length: '10', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'FUND_DIRECTION', description: '流向（流入/流出）' },
    { name: 'transaction_time', type: 'TIMESTAMP', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '交易时间' }
  ],
  301: [ // 企业风险评分模型
    { name: 'score_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '评分ID' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'risk_type', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'RISK_TYPE', description: '风险类型' },
    { name: 'score', type: 'DECIMAL', length: '5_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '风险评分（0-100）' },
    { name: 'risk_level', type: 'VARCHAR', length: '10', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'LOW', dict: 'RISK_LEVEL', description: '风险等级' },
    { name: 'score_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '评分日期' },
    { name: 'trend', type: 'VARCHAR', length: '10', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '趋势（up/down/stable）' }
  ],
  302: [ // 风险预警模型
    { name: 'alert_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '预警ID' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'indicator_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'risk_indicator', field: 'indicator_id' }, dict: null, description: '指标ID（外键）' },
    { name: 'alert_type', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'RISK_TYPE', description: '预警类型' },
    { name: 'alert_level', type: 'VARCHAR', length: '10', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'RISK_LEVEL', description: '预警等级' },
    { name: 'alert_content', type: 'TEXT', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '预警内容' },
    { name: 'status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'PENDING', dict: 'ALERT_STATUS', description: '处理状态' },
    { name: 'alert_time', type: 'TIMESTAMP', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '预警时间' }
  ],
  303: [ // 风险指标模型
    { name: 'indicator_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '指标ID' },
    { name: 'indicator_code', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '指标编码' },
    { name: 'indicator_name', type: 'VARCHAR', length: '200', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '指标名称' },
    { name: 'risk_type', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'RISK_TYPE', description: '风险类型' },
    { name: 'threshold_min', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '最小阈值' },
    { name: 'threshold_max', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '最大阈值' },
    { name: 'formula', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '计算公式' },
    { name: 'status', type: 'VARCHAR', length: '10', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'ACTIVE', dict: null, description: '状态（ACTIVE/INACTIVE）' }
  ],
  306: [ // 市场风险计量模型
    { name: 'market_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '市场风险ID' },
    { name: 'portfolio_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'portfolio', field: 'id' }, dict: null, description: '投资组合ID（外键）' },
    { name: 'instrument_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'financial_instrument', field: 'id' }, dict: null, description: '金融工具ID（外键）' },
    { name: 'var_1day', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '1日VaR（风险价值）' },
    { name: 'var_10day', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '10日VaR' },
    { name: 'sensitivity_delta', type: 'DECIMAL', length: '10_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: 'Delta敏感度' },
    { name: 'sensitivity_gamma', type: 'DECIMAL', length: '10_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: 'Gamma敏感度' },
    { name: 'sensitivity_vega', type: 'DECIMAL', length: '10_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: 'Vega敏感度' },
    { name: 'calc_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '计算日期' },
    { name: 'confidence_level', type: 'VARCHAR', length: '10', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '95%', dict: null, description: '置信水平' }
  ],
  307: [ // 操作风险损失数据模型
    { name: 'loss_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '损失事件ID' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: true, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'event_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '事件日期' },
    { name: 'loss_type', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'OP_LOSS_TYPE', description: '损失类型' },
    { name: 'loss_cause', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'OP_LOSS_CAUSE', description: '损失原因' },
    { name: 'loss_amount', type: 'DECIMAL', length: '18_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '损失金额' },
    { name: 'recovery_amount', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '追回金额' },
    { name: 'business_line', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'BUSINESS_LINE', description: '业务条线' },
    { name: 'event_description', type: 'TEXT', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '事件描述' },
    { name: 'report_date', type: 'TIMESTAMP', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'CURRENT_TIMESTAMP', dict: null, description: '上报时间' }
  ],
  308: [ // 压力测试模型
    { name: 'test_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '压力测试ID' },
    { name: 'test_name', type: 'VARCHAR', length: '200', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '测试名称' },
    { name: 'test_type', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'STRESS_TEST_TYPE', description: '测试类型' },
    { name: 'scenario_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'stress_scenario', field: 'id' }, dict: null, description: '情景ID（外键）' },
    { name: 'risk_type', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'RISK_TYPE', description: '风险类型' },
    { name: 'baseline_capital', type: 'DECIMAL', length: '18_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '基线资本' },
    { name: 'stressed_capital', type: 'DECIMAL', length: '18_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '压力情景资本' },
    { name: 'capital_shortfall', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '资本缺口' },
    { name: 'test_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '测试日期' },
    { name: 'status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'DRAFT', dict: 'TEST_STATUS', description: '测试状态' }
  ],
  310: [ // 资本充足率计算模型
    { name: 'car_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '资本充足率ID' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'calc_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '计算日期' },
    { name: 'tier1_capital', type: 'DECIMAL', length: '18_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '一级资本' },
    { name: 'tier2_capital', type: 'DECIMAL', length: '18_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '二级资本' },
    { name: 'total_capital', type: 'DECIMAL', length: '18_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '总资本' },
    { name: 'risk_weighted_assets', type: 'DECIMAL', length: '18_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '风险加权资产' },
    { name: 'car_ratio', type: 'DECIMAL', length: '5_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '资本充足率(%)' },
    { name: 'tier1_car_ratio', type: 'DECIMAL', length: '5_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '一级资本充足率(%)' },
    { name: 'regulatory_minimum', type: 'DECIMAL', length: '5_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '8.00', dict: null, description: '监管最低要求(%)' },
    { name: 'is_compliant', type: 'VARCHAR', length: '5', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'YES', dict: null, description: '是否达标（YES/NO）' }
  ],
  312: [ // 风险缓释模型
    { name: 'mitigation_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '缓释ID' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'exposure_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'risk_exposure', field: 'exposure_id' }, dict: null, description: '风险暴露ID（外键）' },
    { name: 'mitigation_type', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'MITIGATION_TYPE', description: '缓释类型（抵押/担保/净额结算）' },
    { name: 'collateral_type', type: 'VARCHAR', length: '50', nullable: true, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'COLLATERAL_TYPE', description: '抵押品类型' },
    { name: 'collateral_value', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '抵押品价值' },
    { name: 'haircut_ratio', type: 'DECIMAL', length: '5_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '1.0000', dict: null, description: '折算率' },
    { name: 'effective_amount', type: 'DECIMAL', length: '18_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '有效缓释金额' },
    { name: 'status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'ACTIVE', dict: 'MITIGATION_STATUS', description: '状态' },
    { name: 'expiry_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '到期日期' }
  ],
  401: [ // 指标定义模型
    { name: 'indicator_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '指标ID' },
    { name: 'indicator_code', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '指标编码' },
    { name: 'indicator_name', type: 'VARCHAR', length: '200', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '指标名称' },
    { name: 'indicator_type', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'INDICATOR_TYPE', description: '指标类型' },
    { name: 'category', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '指标分类' },
    { name: 'formula', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '计算公式' },
    { name: 'data_source', type: 'VARCHAR', length: '100', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '数据来源' },
    { name: 'unit', type: 'VARCHAR', length: '20', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '单位' },
    { name: 'status', type: 'VARCHAR', length: '10', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'ACTIVE', dict: null, description: '状态' }
  ],
  402: [ // 指标数据模型
    { name: 'data_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '数据ID' },
    { name: 'indicator_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'ana_indicator_definition', field: 'indicator_id' }, dict: null, description: '指标ID（外键）' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: true, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'data_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '数据日期' },
    { name: 'data_value', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '指标值' },
    { name: 'data_dimension', type: 'VARCHAR', length: '100', nullable: true, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '数据维度' },
    { name: 'create_time', type: 'TIMESTAMP', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'CURRENT_TIMESTAMP', dict: null, description: '创建时间' }
  ],
  // ========== 新增表结构定义 ==========
  1: [ // 企业基础信息表扩展
    { name: 'id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '企业ID' },
    { name: 'name', type: 'VARCHAR', length: '200', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '企业名称' },
    { name: 'credit_code', type: 'VARCHAR', length: '18', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '统一社会信用代码' },
    { name: 'legal_representative', type: 'VARCHAR', length: '50', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '法定代表人' },
    { name: 'registered_address', type: 'VARCHAR', length: '200', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '注册地址' },
    { name: 'industry_code', type: 'VARCHAR', length: '20', nullable: true, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_industry', field: 'industry_code' }, dict: null, description: '行业分类代码（外键）' },
    { name: 'company_size', type: 'VARCHAR', length: '20', nullable: true, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'COMPANY_SIZE', description: '企业规模（大型/中型/小型/微型）' },
    { name: 'business_status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'ACTIVE', dict: 'BUSINESS_STATUS', description: '经营状态（存续/注销/吊销/停业）' },
    { name: 'established_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '成立日期' },
    { name: 'registered_capital', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '注册资本' },
    { name: 'paid_in_capital', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '实缴资本' },
    { name: 'business_scope', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '经营范围' },
    { name: 'create_time', type: 'TIMESTAMP', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'CURRENT_TIMESTAMP', dict: null, description: '创建时间' }
  ],
  501: [ // 账户信息表
    { name: 'account_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '账户ID' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'account_no', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '账户号码' },
    { name: 'account_name', type: 'VARCHAR', length: '100', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '账户名称' },
    { name: 'account_type', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'ACCOUNT_TYPE', description: '账户类型（基本户/一般户/专用户/临时户）' },
    { name: 'bank_name', type: 'VARCHAR', length: '100', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '开户银行' },
    { name: 'currency', type: 'VARCHAR', length: '10', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'CNY', dict: null, description: '币种' },
    { name: 'balance', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '账户余额' },
    { name: 'open_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '开户日期' },
    { name: 'status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'NORMAL', dict: null, description: '账户状态（正常/冻结/注销）' }
  ],
  502: [ // 监管指标定义表
    { name: 'indicator_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '指标ID' },
    { name: 'indicator_code', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '指标编码' },
    { name: 'indicator_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '指标名称' },
    { name: 'indicator_category', type: 'VARCHAR', length: '50', nullable: true, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '指标分类（资本/流动性/资产质量）' },
    { name: 'numerator_formula', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '分子公式' },
    { name: 'denominator_formula', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '分母公式' },
    { name: 'regulatory_threshold', type: 'DECIMAL', length: '10_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '监管阈值' },
    { name: 'warning_threshold', type: 'DECIMAL', length: '10_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '预警阈值' },
    { name: 'calc_frequency', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '月报', dict: null, description: '计算频率（日报/周报/月报）' },
    { name: 'status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '启用', dict: null, description: '状态（启用/停用）' },
    { name: 'description', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '指标说明' }
  ],
  503: [ // 监管指标数据表
    { name: 'data_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '数据ID' },
    { name: 'indicator_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'reg_indicator', field: 'indicator_id' }, dict: null, description: '指标ID（外键）' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'calc_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '计算日期' },
    { name: 'indicator_value', type: 'DECIMAL', length: '18_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '指标值' },
    { name: 'threshold_value', type: 'DECIMAL', length: '10_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '阈值' },
    { name: 'is_compliant', type: 'VARCHAR', length: '5', nullable: true, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'YES', dict: null, description: '是否达标（YES/NO）' },
    { name: 'numerator_value', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '分子值' },
    { name: 'denominator_value', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '分母值' },
    { name: 'create_time', type: 'TIMESTAMP', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'CURRENT_TIMESTAMP', dict: null, description: '创建时间' }
  ],
  504: [ // 压力测试情景库表
    { name: 'scenario_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '情景ID' },
    { name: 'scenario_code', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '情景编码' },
    { name: 'scenario_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '情景名称' },
    { name: 'scenario_type', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'SCENARIO_TYPE', description: '情景类型（历史/假设/反向）' },
    { name: 'probability', type: 'DECIMAL', length: '5_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '发生概率' },
    { name: 'severity', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '严重程度（极端/严重/中等/轻微）' },
    { name: 'description', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '情景描述' },
    { name: 'shock_params', type: 'JSON', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '冲击参数（JSON格式）' },
    { name: 'status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '启用', dict: null, description: '状态（启用/停用）' },
    { name: 'create_time', type: 'TIMESTAMP', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'CURRENT_TIMESTAMP', dict: null, description: '创建时间' }
  ],
  505: [ // 投资组合表
    { name: 'portfolio_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '组合ID' },
    { name: 'portfolio_code', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '组合编码' },
    { name: 'portfolio_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '组合名称' },
    { name: 'portfolio_type', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'INSTRUMENT_TYPE', description: '组合类型（债券/股票/衍生品/混合）' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: true, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'total_value', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '组合总市值' },
    { name: 'duration', type: 'DECIMAL', length: '10_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '组合久期' },
    { name: 'convexity', type: 'DECIMAL', length: '10_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '组合凸性' },
    { name: 'status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '正常', dict: null, description: '状态（正常/冻结/清算）' },
    { name: 'create_time', type: 'TIMESTAMP', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'CURRENT_TIMESTAMP', dict: null, description: '创建时间' }
  ],
  506: [ // 金融工具表
    { name: 'instrument_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '工具ID' },
    { name: 'instrument_code', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '工具编码' },
    { name: 'instrument_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '工具名称' },
    { name: 'instrument_type', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'INSTRUMENT_TYPE', description: '工具类型（债券/股票/期权/期货/互换）' },
    { name: 'underlying_asset', type: 'VARCHAR', length: '50', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '标的资产' },
    { name: 'currency', type: 'VARCHAR', length: '10', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'CNY', dict: null, description: '币种' },
    { name: 'face_value', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '面值' },
    { name: 'issue_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '发行日期' },
    { name: 'maturity_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '到期日期' },
    { name: 'coupon_rate', type: 'DECIMAL', length: '10_6', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '票面利率' },
    { name: 'status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '存续', dict: null, description: '状态（存续/到期/违约）' }
  ],
  507: [ // G21流动性缺口表
    { name: 'gap_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '缺口ID' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'report_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '报告日期' },
    { name: 'time_bucket', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'TIME_BUCKET', description: '期限档位（隔夜/7天/1月/3月/6月/1年/2年/5年以上）' },
    { name: 'asset_amount', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '资产金额' },
    { name: 'liability_amount', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '负债金额' },
    { name: 'gap_amount', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '缺口金额' },
    { name: 'gap_ratio', type: 'DECIMAL', length: '10_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '缺口率（%）' },
    { name: 'cumulative_gap', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '累计缺口' },
    { name: 'is_warning', type: 'VARCHAR', length: '5', nullable: true, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'NO', dict: null, description: '是否预警（YES/NO）' }
  ],
  508: [ // 风险事件表
    { name: 'event_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '事件ID' },
    { name: 'event_code', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '事件编码' },
    { name: 'event_type', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'EVENT_TYPE', description: '事件类型（信用/市场/操作/流动性/合规/声誉/战略）' },
    { name: 'event_title', type: 'VARCHAR', length: '200', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '事件标题' },
    { name: 'event_level', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'EVENT_LEVEL', description: '事件等级（重大/较大/一般/较小）' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: true, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '关联企业ID（外键）' },
    { name: 'department', type: 'VARCHAR', length: '100', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '责任部门' },
    { name: 'occur_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '发生日期' },
    { name: 'discover_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '发现日期' },
    { name: 'impact_amount', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '涉及金额' },
    { name: 'loss_amount', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '损失金额' },
    { name: 'event_desc', type: 'TEXT', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '事件描述' },
    { name: 'impact_scope', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '影响范围' },
    { name: 'disposition_status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '待处置', dict: 'ALERT_STATUS', description: '处置状态（待处置/处置中/已完成）' },
    { name: 'disposition_person', type: 'VARCHAR', length: '50', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '处置人' },
    { name: 'due_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '要求完成时间' },
    { name: 'actual_complete_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '实际完成日期' },
    { name: 'disposition_measures', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '处置措施' }
  ],
  601: [ // 股东信息表
    { name: 'shareholder_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '股东ID' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'shareholder_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '股东名称' },
    { name: 'shareholder_type', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '股东类型（个人/企业/机构）' },
    { name: 'share_ratio', type: 'DECIMAL', length: '10_4', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.0000', dict: null, description: '持股比例（%）' },
    { name: 'registered_capital', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '认缴出资额' },
    { name: 'paid_in_capital', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '实缴出资额' },
    { name: 'investment_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '投资日期' },
    { name: 'is_controller', type: 'VARCHAR', length: '5', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'NO', dict: null, description: '是否实际控制人（YES/NO）' }
  ],
  602: [ // 合同明细表
    { name: 'contract_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '合同ID' },
    { name: 'contract_no', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '合同编号' },
    { name: 'contract_type', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'CONTRACT_TYPE', description: '合同类型（采购/销售/服务/借款等）' },
    { name: 'party_a', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '甲方' },
    { name: 'party_b', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '乙方' },
    { name: 'contract_amount', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '合同金额' },
    { name: 'sign_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '签订日期' },
    { name: 'start_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '开始日期' },
    { name: 'end_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '结束日期' },
    { name: 'payment_terms', type: 'VARCHAR', length: '200', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '付款条件' },
    { name: 'performance_status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '正常', dict: 'ALERT_STATUS', description: '履约状态（正常/延期/违约/完成）' },
    { name: 'actual_performance_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '实际履约日期' },
    { name: 'breach_desc', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '违约描述' }
  ],
  603: [ // 发票信息表
    { name: 'invoice_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '发票ID' },
    { name: 'invoice_no', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '发票号码' },
    { name: 'invoice_type', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'INVOICE_TYPE', description: '发票类型（专票/普票/电子票）' },
    { name: 'invoice_code', type: 'VARCHAR', length: '20', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '发票代码' },
    { name: 'buyer_name', type: 'VARCHAR', length: '200', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '购买方名称' },
    { name: 'seller_name', type: 'VARCHAR', length: '200', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '销售方名称' },
    { name: 'invoice_amount', type: 'DECIMAL', length: '18_2', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '发票金额' },
    { name: 'tax_amount', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '0.00', dict: null, description: '税额' },
    { name: 'invoice_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '开票日期' },
    { name: 'goods_services', type: 'TEXT', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '货物或应税劳务名称' },
    { name: 'is_verified', type: 'VARCHAR', length: '5', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'NO', dict: null, description: '是否认证（YES/NO）' },
    { name: 'is_abnormal', type: 'VARCHAR', length: '5', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'NO', dict: null, description: '是否异常（YES/NO）' },
    { name: 'abnormal_reason', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '异常原因' }
  ],
  604: [ // 物流明细表
    { name: 'logistics_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '物流ID' },
    { name: 'waybill_no', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '运单号' },
    { name: 'logistics_company', type: 'VARCHAR', length: '100', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '物流公司' },
    { name: 'goods_name', type: 'VARCHAR', length: '200', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '货物名称' },
    { name: 'goods_weight', type: 'DECIMAL', length: '10_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '货物重量（吨）' },
    { name: 'goods_value', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '货物价值' },
    { name: 'sender_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '发货人' },
    { name: 'sender_address', type: 'VARCHAR', length: '500', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '发货地址' },
    { name: 'receiver_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '收货人' },
    { name: 'receiver_address', type: 'VARCHAR', length: '500', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '收货地址' },
    { name: 'ship_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '发货日期' },
    { name: 'estimated_arrival', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '预计到达日期' },
    { name: 'actual_arrival', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '实际到达日期' },
    { name: 'transport_status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '在途', dict: 'ALERT_STATUS', description: '运输状态（在途/已签收/异常）' },
    { name: 'tracking_info', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '轨迹信息（JSON）' }
  ],
  605: [ // 网络关系图数据表
    { name: 'relation_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '关系ID' },
    { name: 'source_type', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '源节点类型（企业/个人/机构）' },
    { name: 'source_id', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '源节点ID' },
    { name: 'target_type', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '目标节点类型' },
    { name: 'target_id', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '目标节点ID' },
    { name: 'relation_type', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'RELATION_TYPE', description: '关系类型（投资/担保/持股/交易/亲属等）' },
    { name: 'relation_weight', type: 'DECIMAL', length: '10_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '关系权重' },
    { name: 'relation_desc', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '关系描述' },
    { name: 'start_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '关系开始日期' },
    { name: 'end_date', type: 'DATE', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '关系结束日期' },
    { name: 'is_active', type: 'VARCHAR', length: '5', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: 'YES', dict: null, description: '是否有效（YES/NO）' }
  ],
  606: [ // 财务报表明细表
    { name: 'statement_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '报表ID' },
    { name: 'enterprise_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_enterprise_base', field: 'id' }, dict: null, description: '企业ID（外键）' },
    { name: 'report_type', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '报表类型（资产负债表/利润表/现金流量表）' },
    { name: 'report_date', type: 'DATE', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '报告日期（年/季/月）' },
    { name: 'item_code', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '报表项目编码' },
    { name: 'item_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '报表项目名称' },
    { name: 'item_value', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '项目金额' },
    { name: 'unit', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '元', dict: null, description: '单位（元/万元/亿元）' },
    { name: 'is_audited', type: 'VARCHAR', length: '5', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'NO', dict: null, description: '是否审计（YES/NO）' },
    { name: 'audit_opinion', type: 'VARCHAR', length: '50', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '审计意见' }
  ],
  607: [ // 行业分类表
    { name: 'industry_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '行业ID' },
    { name: 'industry_code', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '行业代码' },
    { name: 'industry_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '行业名称' },
    { name: 'parent_code', type: 'VARCHAR', length: '20', nullable: true, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_industry', field: 'industry_code' }, dict: null, description: '父级行业代码' },
    { name: 'industry_level', type: 'INT', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '1', dict: null, description: '行业层级（1/2/3级）' },
    { name: 'risk_weight', type: 'DECIMAL', length: '5_4', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '风险权重' },
    { name: 'description', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '行业描述' }
  ],
  608: [ // 地区分类表
    { name: 'region_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '地区ID' },
    { name: 'region_code', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '地区代码' },
    { name: 'region_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '地区名称' },
    { name: 'parent_code', type: 'VARCHAR', length: '20', nullable: true, isPrimary: false, isForeign: true, isIndex: true, defaultValue: '', foreignKey: { table: 'dm_region', field: 'region_code' }, dict: null, description: '上级地区代码' },
    { name: 'region_level', type: 'INT', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '1', dict: null, description: '地区层级（省/市/区县）' },
    { name: 'risk_level', type: 'VARCHAR', length: '20', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: 'RISK_LEVEL', description: '风险等级' },
    { name: 'description', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '地区描述' }
  ],
  701: [ // 监管规则表
    { name: 'rule_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '规则ID' },
    { name: 'rule_code', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '规则编码' },
    { name: 'rule_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '规则名称' },
    { name: 'rule_category', type: 'VARCHAR', length: '50', nullable: true, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '规则分类' },
    { name: 'rule_expression', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '规则表达式（JSON或SQL）' },
    { name: 'rule_params', type: 'JSON', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '规则参数' },
    { name: 'threshold_min', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '最小阈值' },
    { name: 'threshold_max', type: 'DECIMAL', length: '18_2', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '最大阈值' },
    { name: 'action_type', type: 'VARCHAR', length: '50', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '处置措施类型' },
    { name: 'action_desc', type: 'TEXT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '处置措施描述' },
    { name: 'status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '启用', dict: null, description: '状态（启用/停用）' },
    { name: 'create_time', type: 'TIMESTAMP', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'CURRENT_TIMESTAMP', dict: null, description: '创建时间' }
  ],
  702: [ // 预警规则表
    { name: 'rule_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '规则ID' },
    { name: 'rule_code', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '规则编码' },
    { name: 'rule_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '规则名称' },
    { name: 'monitor_object', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '监控对象（企业/行业/地区）' },
    { name: 'monitor_indicator', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '监控指标' },
    { name: 'alert_condition', type: 'TEXT', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '预警条件' },
    { name: 'alert_level', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: 'RISK_LEVEL', description: '预警等级（严重/重要/一般）' },
    { name: 'alert_message', type: 'TEXT', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '预警消息模板' },
    { name: 'notification_channel', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '通知渠道（邮件/短信/系统）' },
    { name: 'status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '启用', dict: null, description: '状态（启用/停用）' },
    { name: 'create_time', type: 'TIMESTAMP', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'CURRENT_TIMESTAMP', dict: null, description: '创建时间' }
  ],
  703: [ // 报告模板表
    { name: 'template_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '模板ID' },
    { name: 'template_code', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '模板编码' },
    { name: 'template_name', type: 'VARCHAR', length: '100', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '模板名称' },
    { name: 'template_type', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '报告类型（月报/季报/年报/专项）' },
    { name: 'template_content', type: 'TEXT', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '报告模板内容（JSON或HTML）' },
    { name: 'data_source', type: 'JSON', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '数据源配置' },
    { name: 'chart_config', type: 'JSON', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '图表配置' },
    { name: 'status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '启用', dict: null, description: '状态（启用/停用）' },
    { name: 'create_time', type: 'TIMESTAMP', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: 'CURRENT_TIMESTAMP', dict: null, description: '创建时间' }
  ],
  704: [ // 风险处置流程表
    { name: 'disposition_id', type: 'VARCHAR', length: '32', nullable: false, isPrimary: true, isForeign: false, isIndex: true, defaultValue: '', description: '处置ID' },
    { name: 'event_type', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'EVENT_TYPE', description: '事件类型' },
    { name: 'event_level', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: 'EVENT_LEVEL', description: '事件等级' },
    { name: 'disposition_step', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '', dict: null, description: '处置步骤' },
    { name: 'step_order', type: 'INT', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: true, defaultValue: '1', dict: null, description: '步骤顺序' },
    { name: 'step_desc', type: 'TEXT', length: '', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '步骤描述' },
    { name: 'responsible_role', type: 'VARCHAR', length: '50', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '', dict: null, description: '责任角色' },
    { name: 'due_hours', type: 'INT', length: '', nullable: true, isPrimary: false, isForeign: false, isIndex: false, defaultValue: null, dict: null, description: '要求完成时限（小时）' },
    { name: 'status', type: 'VARCHAR', length: '20', nullable: false, isPrimary: false, isForeign: false, isIndex: false, defaultValue: '启用', dict: null, description: '状态（启用/停用）' }
  ]
}

const modelsByCategory = computed(() => {
  return {
    public: dataModels.value.filter(m => m.category === 'public'),
    enterprise: dataModels.value.filter(m => m.category === 'enterprise'),
    regulatory: dataModels.value.filter(m => m.category === 'regulatory'),
    risk: dataModels.value.filter(m => m.category === 'risk'),
    analysis: dataModels.value.filter(m => m.category === 'analysis')
  }
})

const currentCategory = computed(() => activeCategory.value)

const getCategoryName = (category) => {
  const map = {
    'public': '公共模型',
    'enterprise': '企业模型',
    'regulatory': '穿透式监管',
    'risk': '全面风险管理',
    'analysis': '自助分析'
  }
  return map[category] || category
}

const getFrequencyTagColor = (frequency) => {
  const colorMap = {
    '实时': 'danger',
    '每小时': 'warning',
    '每天': 'primary',
    '每周': 'success',
    '每月': 'info'
  }
  return colorMap[frequency] || 'info'
}

const getIconColor = (iconClass) => {
  const colorMap = {
    'icon-blue': '#409eff',
    'icon-green': '#67c23a',
    'icon-orange': '#e6a23c',
    'icon-red': '#f56c6c',
    'icon-purple': '#667eea',
    'icon-cyan': '#13c2c2',
    'icon-yellow': '#fadb14',
    'icon-pink': '#eb2f96'
  }
  return colorMap[iconClass] || '#409eff'
}

const handleEdit = (model) => {
  dialogTitle.value = '编辑数据模型'
  form.value = { ...model }
  dialogVisible.value = true
}

const getTableRowClassName = ({ row }) => {
  if (row.isPrimary) return 'primary-row'
  if (row.isForeign) return 'foreign-row'
  return ''
}

const getForeignKeysToThisTable = (model) => {
  // 查找引用此表的其他表
  const refs = []
  const columns = modelColumns[model.id] || []
  columns.forEach(col => {
    if (col.isForeign && col.foreignKey) {
      refs.push({
        table: col.foreignKey.table,
        field: col.foreignKey.field,
        relation: '外键引用',
        description: `${col.name} 引用 ${col.foreignKey.table}.${col.foreignKey.field}`
      })
    }
  })
  return refs
}

const getForeignKeysFromThisTable = (model) => {
  // 查找此表引用的其他表
  const refs = []
  const columns = modelColumns[model.id] || []
  columns.forEach(col => {
    if (col.isForeign && col.foreignKey) {
      refs.push({
        table: col.foreignKey.table,
        localField: col.name,
        foreignField: col.foreignKey.field,
        relation: '外键引用',
        description: `引用 ${col.foreignKey.table}.${col.foreignKey.field}`
      })
    }
  })
  return refs
}

const getRelatedTables = (model) => {
  const related = [{ table: model.tableName, type: 'current', fields: (modelColumns[model.id] || []).map(c => c.name) }]

  const columns = modelColumns[model.id] || []
  columns.forEach(col => {
    if (col.isForeign && col.foreignKey) {
      const existing = related.find(r => r.table === col.foreignKey.table)
      if (!existing) {
        related.push({
          table: col.foreignKey.table,
          type: 'related',
          fields: ['id', 'name', 'code', 'status'] // 示例字段
        })
      }
    }
  })

  return related
}

const getTableDictionaries = (model) => {
  const dicts = []
  const columns = modelColumns[model.id] || []
  const usedDicts = new Set()

  columns.forEach(col => {
    if (col.dict && !usedDicts.has(col.dict)) {
      usedDicts.add(col.dict)
      dicts.push({
        name: col.dict,
        values: dataDictionaries[col.dict] || []
      })
    }
  })

  return dicts
}

const handleAdd = () => {
  dialogTitle.value = '创建数据模型'
  form.value = {
    name: '',
    tableName: '',
    category: activeCategory.value,
    updateFrequency: '',
    sources: [],
    description: ''
  }
  dialogVisible.value = true
}

const handleViewDetail = (model) => {
  currentModel.value = model
  detailActiveTab.value = 'basic'
  detailVisible.value = true
}

const handleViewLinkedTable = (tableName) => {
  ElMessage.info(`查看表: ${tableName}`)
  // 可以在这里实现跳转到该表的详情
}

const handleViewDict = (dictName) => {
  currentDictName.value = dictName
  currentDictValues.value = dataDictionaries[dictName] || []
  dictDialogVisible.value = true
}

const handleMenuCommand = (command, model) => {
  switch (command) {
    case 'edit':
      dialogTitle.value = '编辑数据模型'
      form.value = { ...model }
      dialogVisible.value = true
      break
    case 'sync':
      ElMessage.success(`正在同步数据: ${model.name}`)
      break
    case 'export':
      ElMessage.success(`正在导出: ${model.name}`)
      break
    case 'delete':
      ElMessageBox.confirm(`确定要删除数据模型"${model.name}"吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const index = dataModels.value.findIndex((item) => item.id === model.id)
        dataModels.value.splice(index, 1)
        ElMessage.success('删除成功')
      })
      break
  }
}

const handleSubmit = () => {
  if (dialogTitle.value === '创建数据模型') {
    const iconMap = {
      'public': 'Grid',
      'enterprise': 'OfficeBuilding',
      'regulatory': 'Monitor',
      'risk': 'Star',
      'analysis': 'DataAnalysis'
    }
    const colorMap = {
      'public': 'icon-blue',
      'enterprise': 'icon-green',
      'regulatory': 'icon-orange',
      'risk': 'icon-purple',
      'analysis': 'icon-purple'
    }
    dataModels.value.push({
      id: Date.now(),
      ...form.value,
      icon: iconMap[form.value.category],
      iconClass: colorMap[form.value.category],
      sourceCount: form.value.sources.length,
      columnCount: 0,
      recordCount: '0',
      usedBy: 0,
      lastUpdate: '-',
      createTime: new Date().toLocaleString()
    })
    ElMessage.success('创建成功')
  } else {
    const index = dataModels.value.findIndex((item) => item.id === form.value.id)
    dataModels.value[index] = {
      ...dataModels.value[index],
      ...form.value,
      sourceCount: form.value.sources.length
    }
    ElMessage.success('更新成功')
  }
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.data-models {
  padding: 20px;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 20px;

    .header-content {
      h2 {
        font-size: 24px;
        font-weight: 600;
        color: #303133;
        margin: 0 0 8px 0;
      }

      p {
        font-size: 14px;
        color: #909399;
        margin: 0;
      }
    }
  }

  .category-tabs {
    :deep(.el-tabs__header) {
      margin-bottom: 20px;
    }

    .tab-label {
      display: flex;
      align-items: center;
      gap: 8px;

      .tab-badge {
        margin-left: 4px;
      }
    }

    .category-desc {
      margin-bottom: 20px;

      :deep(.el-alert__title) {
        font-size: 14px;
      }
    }

    .model-table-list {
      .model-name-cell {
        display: flex;
        align-items: center;
        gap: 8px;
        font-weight: 500;
      }

      // 操作列按钮垂直对齐
      :deep(.el-table__cell) {
        .cell {
          display: flex;
          align-items: center;
        }
      }

      :deep(.el-table__row) {
        cursor: pointer;

        &:hover {
          background-color: #f5f7fa;
        }
      }
    }

    .model-list {
      .model-card {
        cursor: pointer;
        transition: all 0.3s;
        height: 100%;
        margin-bottom: 20px;

        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
        }

        .model-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 16px;

          .model-icon {
            width: 56px;
            height: 56px;
            border-radius: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #fff;

            &.icon-blue {
              background: linear-gradient(135deg, #409eff 0%, #53b8ff 100%);
            }

            &.icon-green {
              background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
            }

            &.icon-orange {
              background: linear-gradient(135deg, #e6a23c 0%, #f0a020 100%);
            }

            &.icon-red {
              background: linear-gradient(135deg, #f56c6c 0%, #ff7875 100%);
            }

            &.icon-purple {
              background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            }

            &.icon-cyan {
              background: linear-gradient(135deg, #13c2c2 0%, #21ccf2 100%);
            }

            &.icon-yellow {
              background: linear-gradient(135deg, #fadb14 0%, #ffec3d 100%);
            }

            &.icon-pink {
              background: linear-gradient(135deg, #eb2f96 0%, #f759ab 100%);
            }
          }

          .more-btn {
            color: #909399;
            cursor: pointer;
            padding: 4px;
            border-radius: 4px;
            transition: all 0.3s;

            &:hover {
              background: #f5f7fa;
              color: #409eff;
            }
          }
        }

        .model-name {
          font-size: 16px;
          font-weight: 600;
          color: #303133;
          margin-bottom: 8px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .model-table {
          font-size: 13px;
          color: #909399;
          margin-bottom: 12px;
          font-family: 'Courier New', monospace;
        }

        .model-meta {
          display: flex;
          gap: 8px;
          margin-bottom: 16px;
        }

        .model-stats {
          display: flex;
          justify-content: space-around;
          padding-top: 16px;
          border-top: 1px solid #ebeef5;

          .stat-item {
            text-align: center;

            .stat-value {
              display: block;
              font-size: 18px;
              font-weight: bold;
              color: #409eff;
              margin-bottom: 4px;
            }

            .stat-label {
              font-size: 12px;
              color: #909399;
            }
          }
        }
      }
    }
  }

  .detail-dialog {
    :deep(.el-dialog__body) {
      padding: 10px 20px;
    }

    .column-name {
      font-family: 'Courier New', monospace;
      font-weight: 600;
    }

    .default-value {
      color: #909399;
      font-style: italic;
    }

    .text-gray {
      color: #c0c4cc;
    }

    .structure-table {
      :deep(.primary-row) {
        background-color: #fef0f0;
      }

      :deep(.foreign-row) {
        background-color: #fdf6ec;
      }

      .foreign-key-cell {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 13px;

        .foreign-field {
          color: #909399;
          font-family: 'Courier New', monospace;
        }
      }
    }

    .erd-container {
      display: flex;
      flex-wrap: wrap;
      gap: 20px;
      padding: 20px;
      background: #f5f7fa;
      border-radius: 8px;

      .erd-node {
        cursor: pointer;
        transition: all 0.3s;
        border: 2px solid #e4e7ed;
        border-radius: 8px;
        padding: 12px;
        min-width: 200px;
        background: #fff;

        &:hover {
          border-color: #409eff;
          box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
        }

        .node-header {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 8px;
          border-radius: 4px;
          margin-bottom: 12px;
          font-weight: 600;
          font-size: 14px;

          &.current {
            background: #409eff;
            color: #fff;
          }

          &.related {
            background: #e6a23c;
            color: #fff;
          }
        }

        .node-fields {
          .field-item {
            padding: 4px 8px;
            font-size: 12px;
            color: #606266;
            border-bottom: 1px solid #f0f0f0;
            font-family: 'Courier New', monospace;
          }

          .field-more {
            padding: 4px 8px;
            font-size: 12px;
            color: #909399;
            font-style: italic;
          }
        }
      }
    }

    .dictionary-section {
      .dict-title {
        display: flex;
        align-items: center;
        gap: 8px;

        .dict-name {
          font-weight: 600;
          color: #303133;
        }
      }
    }
  }
}
</style>
