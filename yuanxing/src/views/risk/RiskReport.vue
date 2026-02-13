<template>
  <div class="risk-report-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">风险报告管理</h1>
      <div class="header-actions">
        <el-button type="primary" @click="handleCreateReport" :icon="DocumentAdd">
          创建新报告
        </el-button>
        <el-button @click="showTemplateManager = true" :icon="Management">
          模板管理
        </el-button>
      </div>
    </div>

    <!-- 报告列表和预览 -->
    <el-row :gutter="20">
      <!-- 左侧：报告列表 -->
      <el-col :xs="24" :md="8">
        <el-card class="report-list-card">
          <template #header>
            <div class="card-header">
              <span>报告列表</span>
              <el-radio-group v-model="listViewMode" size="small">
                <el-radio-button label="all">全部</el-radio-button>
                <el-radio-button label="month">月报</el-radio-button>
                <el-radio-button label="quarter">季报</el-radio-button>
                <el-radio-button label="year">年报</el-radio-button>
              </el-radio-group>
            </div>
          </template>

          <!-- 按时间分组显示 -->
          <div v-for="group in groupedReports" :key="group.year" class="report-group">
            <div class="group-header">
              <el-icon><Calendar /></el-icon>
              <span>{{ group.year }}年</span>
            </div>
            <div
              v-for="report in group.reports"
              :key="report.id"
              class="report-item"
              :class="{ active: currentReport?.id === report.id }"
              @click="selectReport(report)"
            >
              <div class="report-info">
                <div class="report-title">{{ report.title }}</div>
                <div class="report-meta">
                  <el-tag :type="getReportTypeTag(report.type)" size="small">
                    {{ report.typeText }}
                  </el-tag>
                  <span class="report-date">{{ report.createDate }}</span>
                </div>
              </div>
              <div class="report-status">
                <el-icon v-if="report.status === 'completed'" class="status-icon completed">
                  <CircleCheck />
                </el-icon>
                <el-icon v-else-if="report.status === 'draft'" class="status-icon draft">
                  <Edit />
                </el-icon>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：报告详情和操作 -->
      <el-col :xs="24" :md="16">
        <el-card class="report-detail-card" v-if="currentReport">
          <template #header>
            <div class="card-header">
              <span>{{ currentReport.title }}</span>
              <div class="header-actions">
                <el-button-group size="small">
                  <el-button @click="handleEditTemplate" :disabled="!currentReport || currentReport.approvalStatus === 'approved'">
                    <el-icon><Edit /></el-icon>
                    编辑模板
                  </el-button>
                  <el-button @click="handleExportWord" :disabled="!currentReport || currentReport.status !== 'completed'">
                    <el-icon><Download /></el-icon>
                    导出Word
                  </el-button>
                  <el-button @click="handlePreview" :disabled="!currentReport">
                    <el-icon><View /></el-icon>
                    预览
                  </el-button>
                </el-button-group>
                <el-dropdown @command="handleApprovalAction" v-if="currentReport && currentReport.approvalStatus === 'pending'" trigger="click">
                  <el-button type="primary" size="small" :icon="Upload">
                    审批操作
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-item command="approve">
                      <el-icon><Check /></el-icon>
                      通过
                    </el-dropdown-item>
                    <el-dropdown-item command="reject">
                      <el-icon><Close /></el-icon>
                      驳回
                    </el-dropdown-item>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </template>

          <!-- 报告概览 -->
          <div class="report-overview">
            <el-descriptions :column="3" border>
              <el-descriptions-item label="报告类型">
                {{ currentReport.typeText }}
              </el-descriptions-item>
              <el-descriptions-item label="报告期间">
                {{ currentReport.period }}
              </el-descriptions-item>
              <el-descriptions-item label="创建日期">
                {{ currentReport.createDate }}
              </el-descriptions-item>
              <el-descriptions-item label="创建人">
                {{ currentReport.creator }}
              </el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="getStatusTag(currentReport.status)">
                  {{ getStatusText(currentReport.status) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="最后修改">
                {{ currentReport.updateDate }}
              </el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 审批流程 -->
          <div class="approval-flow-section" v-if="currentReport.approvalFlow && currentReport.approvalFlow.length > 0">
            <div class="approval-header">
              <h3>审批流程</h3>
              <el-tag :type="getApprovalStatusTag(currentReport.approvalStatus)">
                {{ getApprovalStatusText(currentReport.approvalStatus) }}
              </el-tag>
            </div>
            <el-steps :active="getApprovalActiveStep(currentReport.approvalFlow)" finish-status="success" align-center>
              <el-step
                v-for="(step, index) in currentReport.approvalFlow"
                :key="index"
                :title="step.step"
                :description="`${step.user} - ${step.time}`"
              >
                <template #description>
                  <div class="step-description">
                    <span class="step-user">{{ step.user }}</span>
                    <span class="step-time">{{ step.time }}</span>
                    <div v-if="step.comment" class="step-comment">
                      <el-icon><Document /></el-icon>
                      <span>{{ step.comment }}</span>
                    </div>
                  </div>
                </template>
              </el-step>
            </el-steps>

            <!-- 审批操作按钮 -->
            <div class="approval-actions" v-if="currentReport.approvalStatus === 'pending'">
              <el-button type="primary" @click="handleSubmitForApproval" :icon="Upload">
                <el-icon><Upload /></el-icon>
                提交审批
              </el-button>
            </div>
          </div>

          <!-- 报告内容预览 -->
          <div class="report-content-preview">
            <div class="preview-header">
              <h3>报告内容</h3>
              <el-radio-group v-model="previewMode" size="small">
                <el-radio-button label="structure">结构视图</el-radio-button>
                <el-radio-button label="content">内容预览</el-radio-button>
              </el-radio-group>
            </div>

            <!-- 结构视图 -->
            <div v-if="previewMode === 'structure'" class="structure-view">
              <el-tree
                :data="reportStructure"
                :props="{ label: 'title', children: 'children' }"
                default-expand-all
                :expand-on-click-node="false"
              >
                <template #default="{ node, data }">
                  <div class="tree-node">
                    <span class="node-icon">
                      <el-icon v-if="data.type === 'section'"><Folder /></el-icon>
                      <el-icon v-else-if="data.type === 'chart'"><DataLine /></el-icon>
                      <el-icon v-else><Document /></el-icon>
                    </span>
                    <span class="node-title">{{ data.title }}</span>
                    <el-tag v-if="data.source" size="small" type="info">
                      {{ data.source }}
                    </el-tag>
                  </div>
                </template>
              </el-tree>
            </div>

            <!-- 内容预览 -->
            <div v-else class="content-view">
              <div v-html="renderReportContent()"></div>
            </div>
          </div>
        </el-card>

        <!-- 空状态 -->
        <el-card v-else class="empty-state">
          <el-empty description="请选择一个报告查看详情">
            <el-button type="primary" @click="handleCreateReport">创建新报告</el-button>
          </el-empty>
        </el-card>
      </el-col>
    </el-row>

    <!-- 创建报告对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      title="创建风险报告"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="reportForm" :rules="reportRules" ref="reportFormRef" label-width="120px">
        <el-form-item label="报告标题" prop="title">
          <el-input v-model="reportForm.title" placeholder="请输入报告标题" />
        </el-form-item>

        <el-form-item label="报告类型" prop="type">
          <el-radio-group v-model="reportForm.type">
            <el-radio label="month">月度报告</el-radio>
            <el-radio label="quarter">季度报告</el-radio>
            <el-radio label="year">年度报告</el-radio>
            <el-radio label="custom">自定义报告</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="报告期间" prop="period">
          <el-date-picker
            v-model="reportForm.period"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>

        <el-form-item label="选择模板" prop="templateId">
          <el-select v-model="reportForm.templateId" placeholder="请选择报告模板" style="width: 100%">
            <el-option
              v-for="template in reportTemplates"
              :key="template.id"
              :label="template.name"
              :value="template.id"
            >
              <div class="template-option">
                <span>{{ template.name }}</span>
                <el-tag size="small" type="info">{{ template.type }}</el-tag>
              </div>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="报告说明" prop="description">
          <el-input
            v-model="reportForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入报告说明"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreateSubmit" :loading="creating">
          创建报告
        </el-button>
      </template>
    </el-dialog>

    <!-- 模板编辑器对话框 -->
    <el-dialog
      v-model="showTemplateEditor"
      title="报告模板编辑器"
      width="90%"
      fullscreen
      :close-on-click-modal="false"
    >
      <div class="template-editor-container">
        <!-- 左侧：组件库 -->
        <div class="component-library">
          <div class="library-header">
            <h3>组件库</h3>
          </div>
          <el-collapse v-model="activeLibrary" accordion>
            <el-collapse-item title="驾驶舱指标" name="dashboard">
              <div class="component-list">
                <div
                  v-for="item in dashboardComponents"
                  :key="item.id"
                  class="component-item"
                  draggable="true"
                  @dragstart="handleDragStart($event, item)"
                >
                  <el-icon><TrendCharts /></el-icon>
                  <span>{{ item.name }}</span>
                </div>
              </div>
            </el-collapse-item>

            <el-collapse-item title="信用风险" name="credit">
              <div class="component-list">
                <div
                  v-for="item in creditRiskComponents"
                  :key="item.id"
                  class="component-item"
                  draggable="true"
                  @dragstart="handleDragStart($event, item)"
                >
                  <el-icon><Warning /></el-icon>
                  <span>{{ item.name }}</span>
                </div>
              </div>
            </el-collapse-item>

            <el-collapse-item title="流动性风险" name="liquidity">
              <div class="component-list">
                <div
                  v-for="item in liquidityRiskComponents"
                  :key="item.id"
                  class="component-item"
                  draggable="true"
                  @dragstart="handleDragStart($event, item)"
                >
                  <el-icon><DataLine /></el-icon>
                  <span>{{ item.name }}</span>
                </div>
              </div>
            </el-collapse-item>

            <el-collapse-item title="市场风险" name="market">
              <div class="component-list">
                <div
                  v-for="item in marketRiskComponents"
                  :key="item.id"
                  class="component-item"
                  draggable="true"
                  @dragstart="handleDragStart($event, item)"
                >
                  <el-icon><Odometer /></el-icon>
                  <span>{{ item.name }}</span>
                </div>
              </div>
            </el-collapse-item>

            <el-collapse-item title="操作风险" name="operational">
              <div class="component-list">
                <div
                  v-for="item in operationalRiskComponents"
                  :key="item.id"
                  class="component-item"
                  draggable="true"
                  @dragstart="handleDragStart($event, item)"
                >
                  <el-icon><Tools /></el-icon>
                  <span>{{ item.name }}</span>
                </div>
              </div>
            </el-collapse-item>

            <el-collapse-item title="基础组件" name="basic">
              <div class="component-list">
                <div
                  v-for="item in basicComponents"
                  :key="item.id"
                  class="component-item"
                  draggable="true"
                  @dragstart="handleDragStart($event, item)"
                >
                  <el-icon><Document /></el-icon>
                  <span>{{ item.name }}</span>
                </div>
              </div>
            </el-collapse-item>
          </el-collapse>
        </div>

        <!-- 中间：模板画布 -->
        <div class="template-canvas">
          <div class="canvas-header">
            <h3>报告模板</h3>
            <div class="header-actions">
              <el-button size="small" @click="handleSaveTemplate">
                <el-icon><DocumentAdd /></el-icon>
                保存模板
              </el-button>
              <el-button size="small" @click="handlePreviewTemplate">
                <el-icon><View /></el-icon>
                预览
              </el-button>
            </div>
          </div>
          <div
            class="canvas-area"
            @drop="handleDrop"
            @dragover="handleDragOver"
          >
            <div v-if="templateSections.length === 0" class="canvas-empty">
              <el-empty description="拖拽左侧组件到此处构建报告模板" />
            </div>
            <div v-else class="template-sections">
              <draggable
                v-model="templateSections"
                item-key="id"
                @end="handleDragEnd"
              >
                <template #item="{ element: section, index }">
                  <div
                    class="template-section"
                    :class="{ 'section-active': activeSectionId === section.id }"
                    @click="selectSection(section)"
                  >
                    <div class="section-header">
                      <span class="section-index">{{ index + 1 }}</span>
                      <span class="section-title">{{ section.title }}</span>
                      <div class="section-actions">
                        <el-button
                          size="small"
                          text
                          @click.stop="moveSection(index, 'up')"
                          :disabled="index === 0"
                        >
                          <el-icon><ArrowUp /></el-icon>
                        </el-button>
                        <el-button
                          size="small"
                          text
                          @click.stop="moveSection(index, 'down')"
                          :disabled="index === templateSections.length - 1"
                        >
                          <el-icon><ArrowDown /></el-icon>
                        </el-button>
                        <el-button
                          size="small"
                          text
                          type="danger"
                          @click.stop="removeSection(index)"
                        >
                          <el-icon><Delete /></el-icon>
                        </el-button>
                      </div>
                    </div>
                    <div class="section-content">
                      <el-tag size="small" type="info">{{ section.type }}</el-tag>
                      <el-tag size="small" v-if="section.source">{{ section.source }}</el-tag>
                    </div>
                  </div>
                </template>
              </draggable>
            </div>
          </div>
        </div>

        <!-- 右侧：属性编辑器 -->
        <div class="property-editor">
          <div class="editor-header">
            <h3>属性编辑</h3>
          </div>
          <div v-if="activeSection" class="editor-content">
            <el-form :model="activeSection" label-width="100px" size="small">
              <el-form-item label="组件标题">
                <el-input v-model="activeSection.title" />
              </el-form-item>

              <el-form-item label="组件类型">
                <el-select v-model="activeSection.type" disabled>
                  <el-option label="标题" value="heading" />
                  <el-option label="段落" value="paragraph" />
                  <el-option label="图表" value="chart" />
                  <el-option label="表格" value="table" />
                  <el-option label="指标卡片" value="metric" />
                  <el-option label="分隔线" value="divider" />
                </el-select>
              </el-form-item>

              <el-form-item label="数据来源">
                <el-select v-model="activeSection.source">
                  <el-option label="管理驾驶舱" value="dashboard" />
                  <el-option label="信用风险" value="credit-risk" />
                  <el-option label="流动性风险" value="liquidity-risk" />
                  <el-option label="市场风险" value="market-risk" />
                  <el-option label="操作风险" value="operational-risk" />
                  <el-option label="自定义" value="custom" />
                </el-select>
              </el-form-item>

              <el-form-item label="自定义内容" v-if="activeSection.type === 'paragraph'">
                <el-input
                  v-model="activeSection.content"
                  type="textarea"
                  :rows="6"
                  placeholder="输入段落内容"
                />
              </el-form-item>

              <el-form-item label="图表类型" v-if="activeSection.type === 'chart'">
                <el-select v-model="activeSection.chartType">
                  <el-option label="折线图" value="line" />
                  <el-option label="柱状图" value="bar" />
                  <el-option label="饼图" value="pie" />
                  <el-option label="雷达图" value="radar" />
                </el-select>
              </el-form-item>

              <el-form-item label="级别" v-if="activeSection.type === 'heading'">
                <el-select v-model="activeSection.level">
                  <el-option label="一级标题" :value="1" />
                  <el-option label="二级标题" :value="2" />
                  <el-option label="三级标题" :value="3" />
                </el-select>
              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="updateSection">
                  更新组件
                </el-button>
              </el-form-item>
            </el-form>
          </div>
          <div v-else class="editor-empty">
            <el-empty description="请选择一个组件进行编辑" :image-size="80" />
          </div>
        </div>
      </div>

      <template #footer>
        <el-button @click="showTemplateEditor = false">取消</el-button>
        <el-button type="primary" @click="handleSaveAndClose">
          保存并关闭
        </el-button>
      </template>
    </el-dialog>

    <!-- 模板管理对话框 -->
    <el-dialog
      v-model="showTemplateManager"
      title="报告模板管理"
      width="80%"
    >
      <div class="template-manager">
        <div class="manager-toolbar">
          <el-button type="primary" @click="handleNewTemplate">
            <el-icon><Plus /></el-icon>
            新建模板
          </el-button>
          <el-input
            v-model="templateSearch"
            placeholder="搜索模板"
            style="width: 300px"
            clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <el-table :data="filteredTemplates" style="width: 100%">
          <el-table-column prop="name" label="模板名称" width="200" />
          <el-table-column prop="type" label="类型" width="120">
            <template #default="{ row }">
              <el-tag size="small">{{ row.type }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="说明" />
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="200" align="center">
            <template #default="{ row }">
              <el-button size="small" @click="handleEditTemplateInManager(row)">编辑</el-button>
              <el-button size="small" type="primary" @click="handleUseTemplate(row)">
                使用
              </el-button>
              <el-button
                size="small"
                type="danger"
                @click="handleDeleteTemplate(row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <!-- 报告预览对话框 -->
    <el-dialog
      v-model="showPreviewDialog"
      title="报告预览"
      width="80%"
      fullscreen
    >
      <div class="report-preview-container">
        <div class="preview-toolbar">
          <el-button @click="handlePrint">
            <el-icon><Printer /></el-icon>
            打印
          </el-button>
          <el-button type="primary" @click="handleExportWord">
            <el-icon><Download /></el-icon>
            导出Word
          </el-button>
          <el-button @click="showPreviewDialog = false">关闭</el-button>
        </div>
        <div class="preview-content" id="report-preview-content">
          <div class="report-document">
            <!-- 报告封面 -->
            <div class="report-cover">
              <h1>{{ currentReport?.title }}</h1>
              <div class="report-meta">
                <p>报告类型：{{ currentReport?.typeText }}</p>
                <p>报告期间：{{ currentReport?.period }}</p>
                <p>生成日期：{{ currentReport?.createDate }}</p>
              </div>
            </div>

            <!-- 报告内容 -->
            <div class="report-body">
              <div v-for="(section, index) in currentReport?.sections" :key="index">
                <!-- 标题 -->
                <component
                  :is="`h${section.level || 2}`"
                  v-if="section.type === 'heading'"
                >
                  {{ section.title }}
                </component>

                <!-- 段落 -->
                <p v-if="section.type === 'paragraph'">
                  {{ section.content }}
                </p>

                <!-- 图表占位 -->
                <div v-if="section.type === 'chart'" class="chart-placeholder">
                  <el-icon><DataLine /></el-icon>
                  <p>{{ section.title }}</p>
                  <el-tag size="small">{{ section.source }}</el-tag>
                </div>

                <!-- 表格占位 -->
                <div v-if="section.type === 'table'" class="table-placeholder">
                  <el-icon><Grid /></el-icon>
                  <p>{{ section.title }}</p>
                  <el-tag size="small">{{ section.source }}</el-tag>
                </div>

                <!-- 指标卡片 -->
                <div v-if="section.type === 'metric'" class="metric-cards">
                  <div class="metric-card">
                    <h4>{{ section.title }}</h4>
                    <p class="metric-value">{{ section.value || '-' }}</p>
                    <p class="metric-change">{{ section.change || '-' }}</p>
                  </div>
                </div>

                <!-- 分隔线 -->
                <hr v-if="section.type === 'divider'" />
              </div>
            </div>

            <!-- 报告结尾 -->
            <div class="report-footer">
              <p>报告生成时间：{{ new Date().toLocaleString('zh-CN') }}</p>
              <p>系统自动生成，仅供参考</p>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  DocumentAdd, Management, Calendar, CircleCheck, Edit, Download, View,
  Folder, DataLine, Document, TrendCharts, Warning, Odometer, Tools,
  ArrowUp, ArrowDown, Delete, Plus, Search, Printer, Grid,
  Check, Close, Select, Upload
} from '@element-plus/icons-vue'
import draggable from 'vuedraggable'
import { Document as DocxDocument, Packer, Paragraph, TextRun, HeadingLevel, Table, TableRow, TableCell, WidthType, AlignmentType } from 'docx'
import { generateReportSections, fillReportData } from '@/utils/reportDataService'

// ==================== 数据定义 ====================

// 报告列表数据
const reports = ref([
  {
    id: 1,
    title: '2024年1月风险监测报告',
    type: 'month',
    typeText: '月度报告',
    period: '2024-01-01 至 2024-01-31',
    createDate: '2024-01-31',
    updateDate: '2024-01-31 16:30',
    creator: '张三',
    status: 'completed', // draft/pending/completed
    approvalStatus: 'approved', // pending/approved/rejected
    approvalFlow: [
      { step: '提交审批', user: '张三', time: '2024-01-31 16:30', status: 'completed' },
      { step: '部门审核', user: '李四', time: '2024-01-31 17:00', status: 'completed', comment: '内容完整，同意提交' },
      { step: '高管审批', user: '王五', time: '2024-01-31 17:30', status: 'completed', comment: '同意发布' }
    ],
    sections: []
  },
  {
    id: 2,
    title: '2024年第一季度风险报告',
    type: 'quarter',
    typeText: '季度报告',
    period: '2024-01-01 至 2024-03-31',
    createDate: '2024-03-31',
    updateDate: '2024-03-31 17:00',
    creator: '李四',
    status: 'completed',
    approvalStatus: 'approved',
    approvalFlow: [
      { step: '提交审批', user: '李四', time: '2024-03-31 17:00', status: 'completed' },
      { step: '部门审核', user: '王五', time: '2024-03-31 17:30', status: 'completed', comment: '数据准确，同意提交' },
      { step: '高管审批', user: '赵六', time: '2024-03-31 18:00', status: 'completed', comment: '批准' }
    ],
    sections: []
  },
  {
    id: 3,
    title: '2023年度风险管理报告',
    type: 'year',
    typeText: '年度报告',
    period: '2023-01-01 至 2023-12-31',
    createDate: '2024-01-15',
    updateDate: '2024-01-15 14:20',
    creator: '王五',
    status: 'completed',
    approvalStatus: 'approved',
    approvalFlow: [
      { step: '提交审批', user: '王五', time: '2024-01-15 14:20', status: 'completed' },
      { step: '部门审核', user: '赵六', time: '2024-01-15 15:00', status: 'completed', comment: '年度总结报告已审阅' },
      { step: '高管审批', user: '钱七', time: '2024-01-15 16:00', status: 'completed', comment: '批准发布' }
    ],
    sections: []
  },
  {
    id: 4,
    title: '2024年2月风险监测报告（草稿）',
    type: 'month',
    typeText: '月度报告',
    period: '2024-02-01 至 2024-02-29',
    createDate: '2024-02-28',
    updateDate: '2024-02-28 10:15',
    creator: '张三',
    status: 'draft',
    approvalStatus: 'pending',
    approvalFlow: [],
    sections: []
  }
])

// 当前选中的报告
const currentReport = ref(null)

// 视图模式
const listViewMode = ref('all')
const previewMode = ref('structure')

// 对话框显示状态
const showCreateDialog = ref(false)
const showTemplateEditor = ref(false)
const showTemplateManager = ref(false)
const showPreviewDialog = ref(false)

// 报告表单
const reportForm = reactive({
  title: '',
  type: 'month',
  period: [],
  templateId: '',
  description: ''
})

const reportRules = {
  title: [{ required: true, message: '请输入报告标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择报告类型', trigger: 'change' }],
  period: [{ required: true, message: '请选择报告期间', trigger: 'change' }],
  templateId: [{ required: true, message: '请选择报告模板', trigger: 'change' }]
}

const reportFormRef = ref(null)
const creating = ref(false)

// 报告模板
const reportTemplates = ref([
  {
    id: 'template-1',
    name: '标准月度报告模板',
    type: '月度报告',
    description: '包含驾驶舱、各专题风险的标准月度报告模板',
    createTime: '2024-01-01',
    sections: []
  },
  {
    id: 'template-2',
    name: '季度综合报告模板',
    type: '季度报告',
    description: '包含详细分析和趋势的季度报告模板',
    createTime: '2024-01-01',
    sections: []
  },
  {
    id: 'template-3',
    name: '年度总结报告模板',
    type: '年度报告',
    description: '年度风险管理总结报告模板',
    createTime: '2024-01-01',
    sections: []
  }
])

// 模板搜索
const templateSearch = ref('')

// 组件库数据
const dashboardComponents = ref([
  { id: 'd-1', name: '关键监管指标', type: 'metric', source: 'dashboard' },
  { id: 'd-2', name: '八大风险评分', type: 'chart', source: 'dashboard' },
  { id: 'd-3', name: '监管评级得分', type: 'table', source: 'dashboard' },
  { id: 'd-4', name: '预算执行情况', type: 'chart', source: 'dashboard' },
  { id: 'd-5', name: '客户群分析', type: 'chart', source: 'dashboard' }
])

const creditRiskComponents = ref([
  { id: 'c-1', name: '信用风险概览', type: 'metric', source: 'credit-risk' },
  { id: 'c-2', name: '不良贷款率趋势', type: 'chart', source: 'credit-risk' },
  { id: 'c-3', name: '行业分布分析', type: 'chart', source: 'credit-risk' },
  { id: 'c-4', name: '客户评级分布', type: 'table', source: 'credit-risk' },
  { id: 'c-5', name: '集中度分析', type: 'chart', source: 'credit-risk' }
])

const liquidityRiskComponents = ref([
  { id: 'l-1', name: '流动性风险概览', type: 'metric', source: 'liquidity-risk' },
  { id: 'l-2', name: '流动性覆盖率趋势', type: 'chart', source: 'liquidity-risk' },
  { id: 'l-3', name: '流动性缺口分析', type: 'chart', source: 'liquidity-risk' },
  { id: 'l-4', name: '存贷比变化', type: 'chart', source: 'liquidity-risk' }
])

const marketRiskComponents = ref([
  { id: 'm-1', name: '市场风险概览', type: 'metric', source: 'market-risk' },
  { id: 'm-2', name: '利率敏感性分析', type: 'chart', source: 'market-risk' },
  { id: 'm-3', name: '汇率风险分析', type: 'chart', source: 'market-risk' },
  { id: 'm-4', name: 'VaR分析', type: 'chart', source: 'market-risk' }
])

const operationalRiskComponents = ref([
  { id: 'o-1', name: '操作风险概览', type: 'metric', source: 'operational-risk' },
  { id: 'o-2', name: '损失事件统计', type: 'chart', source: 'operational-risk' },
  { id: 'o-3', name: '风险事件分布', type: 'table', source: 'operational-risk' }
])

const basicComponents = ref([
  { id: 'b-1', name: '一级标题', type: 'heading', level: 1 },
  { id: 'b-2', name: '二级标题', type: 'heading', level: 2 },
  { id: 'b-3', name: '三级标题', type: 'heading', level: 3 },
  { id: 'b-4', name: '段落文本', type: 'paragraph', content: '' },
  { id: 'b-5', name: '分隔线', type: 'divider' }
])

// 当前编辑的模板章节
const templateSections = ref([])
const activeSection = ref(null)
const activeSectionId = ref(null)

// 组件库展开状态
const activeLibrary = ref(['dashboard'])

// ==================== 计算属性 ====================

// 按年份分组的报告列表
const groupedReports = computed(() => {
  const groups = {}
  const filtered = reports.value.filter(report => {
    if (listViewMode.value === 'all') return true
    return report.type === listViewMode.value
  })

  filtered.forEach(report => {
    const year = new Date(report.createDate).getFullYear()
    if (!groups[year]) {
      groups[year] = { year, reports: [] }
    }
    groups[year].reports.push(report)
  })

  return Object.values(groups).sort((a, b) => b.year - a.year)
})

// 过滤后的模板列表
const filteredTemplates = computed(() => {
  if (!templateSearch.value) return reportTemplates.value
  return reportTemplates.value.filter(template =>
    template.name.includes(templateSearch.value) ||
    template.description.includes(templateSearch.value)
  )
})

// 报告结构树
const reportStructure = computed(() => {
  if (!currentReport.value || !currentReport.value.sections) {
    return []
  }

  return currentReport.value.sections.map((section, index) => ({
    id: `section-${index}`,
    title: section.title,
    type: section.type,
    source: section.source,
    children: []
  }))
})

// ==================== 方法 ====================

// 选择报告
const selectReport = (report) => {
  currentReport.value = report
  // 如果报告有sections则使用，否则使用模板的sections
  if (!report.sections || report.sections.length === 0) {
    const template = reportTemplates.value.find(t => t.id === report.templateId)
    if (template && template.sections) {
      report.sections = JSON.parse(JSON.stringify(template.sections))
    }
  }
}

// 获取报告类型标签
const getReportTypeTag = (type) => {
  const map = {
    'month': 'primary',
    'quarter': 'success',
    'year': 'warning',
    'custom': 'info'
  }
  return map[type] || 'info'
}

// 获取状态标签
const getStatusTag = (status) => {
  const map = {
    'completed': 'success',
    'draft': 'warning',
    'pending': 'info'
  }
  return map[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const map = {
    'completed': '已完成',
    'draft': '草稿',
    'pending': '待生成'
  }
  return map[status] || '未知'
}

// 获取审批状态标签
const getApprovalStatusTag = (status) => {
  const map = {
    'pending': 'warning',
    'approved': 'success',
    'rejected': 'danger'
  }
  return map[status] || 'info'
}

// 获取审批状态文本
const getApprovalStatusText = (status) => {
  const map = {
    'pending': '待审批',
    'approved': '已通过',
    'rejected': '已驳回'
  }
  return map[status] || '未知'
}

// 获取审批流程当前步骤
const getApprovalActiveStep = (approvalFlow) => {
  if (!approvalFlow || approvalFlow.length === 0) return 0

  // 找到第一个未完成的步骤索引
  const activeIndex = approvalFlow.findIndex(step => step.status !== 'completed')
  return activeIndex === -1 ? approvalFlow.length : activeIndex
}

// 提交审批
const handleSubmitForApproval = async () => {
  try {
    await ElMessageBox.confirm('确定要提交该报告进行审批吗？', '提交审批', {
      type: 'warning'
    })

    if (currentReport.value) {
      // 添加第一步审批记录
      currentReport.value.approvalStatus = 'pending'
      currentReport.value.approvalFlow = [
        {
          step: '提交审批',
          user: currentReport.value.creator,
          time: new Date().toLocaleString('zh-CN'),
          status: 'completed',
          comment: '已提交审批'
        }
      ]
      currentReport.value.updateDate = new Date().toLocaleString('zh-CN')

      ElMessage.success('报告已提交审批')
    }
  } catch {
    // 用户取消
  }
}

// 审批操作（审批人使用）
const handleApproveReport = async () => {
  try {
    const { value: comment } = await ElMessageBox.prompt('请输入审批意见', '审批通过', {
      confirmButtonText: '通过',
      cancelButtonText: '驳回',
      inputPattern: /.+/,
      inputPlaceholder: '请输入审批意见'
    })

    if (currentReport.value) {
      const nextStep = currentReport.value.approvalFlow.length + 1

      // 更新当前步骤状态
      const lastStep = currentReport.value.approvalFlow[currentReport.value.approvalFlow.length - 1]
      if (lastStep) {
        lastStep.comment = comment
      }

      // 如果是最后一步，标记为已通过
      if (nextStep >= 3) {
        currentReport.value.approvalStatus = 'approved'
        currentReport.value.status = 'completed'
        currentReport.value.approvalFlow.push({
          step: '审批完成',
          user: '当前审批人',
          time: new Date().toLocaleString('zh-CN'),
          status: 'completed',
          comment: `审批通过：${comment}`
        })
      }

      currentReport.value.updateDate = new Date().toLocaleString('zh-CN')
      ElMessage.success('审批通过')
    }
  } catch {
    // 用户取消
  }
}

// 驳回报告
const handleRejectReport = async () => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入驳回原因', '驳回报告', {
      confirmButtonText: '驳回',
      inputPattern: /.+/,
      inputPlaceholder: '请输入驳回原因'
    })

    if (currentReport.value) {
      currentReport.value.approvalStatus = 'rejected'
      currentReport.value.approvalFlow.push({
        step: '审批驳回',
        user: '当前审批人',
        time: new Date().toLocaleString('zh-CN'),
        status: 'completed',
        comment: `驳回原因：${reason}`
      })
      currentReport.value.updateDate = new Date().toLocaleString('zh-CN')

      ElMessage.success('报告已驳回')
    }
  } catch {
    // 用户取消
  }
}

// 处理审批操作命令
const handleApprovalAction = async (command) => {
  if (command === 'approve') {
    await handleApproveReport()
  } else if (command === 'reject') {
    await handleRejectReport()
  }
}

// 创建新报告
const handleCreateReport = () => {
  Object.assign(reportForm, {
    title: '',
    type: 'month',
    period: [],
    templateId: '',
    description: ''
  })
  showCreateDialog.value = true
}

// 提交创建报告
const handleCreateSubmit = async () => {
  try {
    const valid = await reportFormRef.value.validate()
    if (!valid) return

    creating.value = true

    // 自动生成报告章节内容
    const sections = generateReportSections(reportForm.type)
    const filledSections = fillReportData(sections)

    const newReport = {
      id: Date.now(),
      title: reportForm.title,
      type: reportForm.type,
      typeText: reportForm.type === 'month' ? '月度报告' :
                reportForm.type === 'quarter' ? '季度报告' :
                reportForm.type === 'year' ? '年度报告' : '自定义报告',
      period: `${reportForm.period[0]} 至 ${reportForm.period[1]}`,
      createDate: new Date().toISOString().split('T')[0],
      updateDate: new Date().toLocaleString('zh-CN'),
      creator: '当前用户',
      status: 'draft',
      approvalStatus: 'pending', // pending/approved/rejected
      approvalFlow: [],
      templateId: reportForm.templateId,
      description: reportForm.description,
      sections: filledSections
    }

    reports.value.unshift(newReport)
    currentReport.value = newReport

    showCreateDialog.value = false
    ElMessage.success('报告创建成功，已自动填充核心内容')
  } catch (error) {
    console.error('创建报告失败:', error)
  } finally {
    creating.value = false
  }
}

// 编辑模板
const handleEditTemplate = () => {
  if (!currentReport.value) {
    ElMessage.warning('请先选择一个报告')
    return
  }

  // 加载报告的sections到模板编辑器
  templateSections.value = currentReport.value.sections ?
    JSON.parse(JSON.stringify(currentReport.value.sections)) : []

  showTemplateEditor.value = true
}

// 拖拽开始
const handleDragStart = (event, item) => {
  event.dataTransfer.setData('application/json', JSON.stringify(item))
}

// 拖拽经过
const handleDragOver = (event) => {
  event.preventDefault()
}

// 放下
const handleDrop = (event) => {
  event.preventDefault()
  const data = event.dataTransfer.getData('application/json')
  if (!data) return

  const item = JSON.parse(data)
  const newSection = {
    id: `section-${Date.now()}`,
    title: item.name,
    type: item.type,
    source: item.source,
    level: item.level || 2,
    content: item.content || '',
    chartType: item.chartType || 'line',
    value: '',
    change: ''
  }

  templateSections.value.push(newSection)
  ElMessage.success(`已添加组件：${item.name}`)
}

// 拖拽结束
const handleDragEnd = () => {
  // 拖拽排序后的处理
}

// 选择章节
const selectSection = (section) => {
  activeSection.value = section
  activeSectionId.value = section.id
}

// 移动章节
const moveSection = (index, direction) => {
  const newIndex = direction === 'up' ? index - 1 : index + 1
  if (newIndex < 0 || newIndex >= templateSections.value.length) return

  const temp = templateSections.value[index]
  templateSections.value[index] = templateSections.value[newIndex]
  templateSections.value[newIndex] = temp
}

// 删除章节
const removeSection = (index) => {
  templateSections.value.splice(index, 1)
  if (activeSection.value && activeSectionId.value === templateSections.value[index]?.id) {
    activeSection.value = null
    activeSectionId.value = null
  }
}

// 更新章节
const updateSection = () => {
  ElMessage.success('组件已更新')
}

// 保存模板
const handleSaveTemplate = () => {
  if (currentReport.value) {
    currentReport.value.sections = JSON.parse(JSON.stringify(templateSections.value))
    currentReport.value.updateDate = new Date().toLocaleString('zh-CN')
  }
  ElMessage.success('模板已保存')
}

// 预览模板
const handlePreviewTemplate = () => {
  ElMessage.info('预览功能开发中')
}

// 保存并关闭模板编辑器
const handleSaveAndClose = () => {
  handleSaveTemplate()
  showTemplateEditor.value = false
}

// 新建模板
const handleNewTemplate = () => {
  ElMessage.info('新建模板功能开发中')
}

// 使用模板
const handleUseTemplate = (template) => {
  showTemplateManager.value = false
  // 创建一个使用该模板的新报告
  Object.assign(reportForm, {
    title: `${template.name} - ${new Date().toLocaleDateString('zh-CN')}`,
    type: template.type === '月度报告' ? 'month' :
          template.type === '季度报告' ? 'quarter' :
          template.type === '年度报告' ? 'year' : 'custom',
    period: [],
    templateId: template.id,
    description: template.description
  })
  showCreateDialog.value = true
}

// 编辑已有模板
const handleEditTemplateInManager = (template) => {
  showTemplateManager.value = false
  // 这里应该打开模板编辑器并加载该模板
  ElMessage.info(`编辑模板：${template.name}`)
}

// 删除模板
const handleDeleteTemplate = async (template) => {
  try {
    await ElMessageBox.confirm(`确定要删除模板"${template.name}"吗？`, '提示', {
      type: 'warning'
    })

    const index = reportTemplates.value.findIndex(t => t.id === template.id)
    if (index > -1) {
      reportTemplates.value.splice(index, 1)
      ElMessage.success('模板已删除')
    }
  } catch {
    // 用户取消
  }
}

// 预览报告
const handlePreview = () => {
  if (!currentReport.value) {
    ElMessage.warning('请先选择一个报告')
    return
  }
  showPreviewDialog.value = true
}

// 打印
const handlePrint = () => {
  window.print()
}

// 导出Word文档
const handleExportWord = async () => {
  if (!currentReport.value) {
    ElMessage.warning('请先选择一个报告')
    return
  }

  try {
    ElMessage.info('正在生成Word文档...')

    // 创建文档
    const doc = new DocxDocument({
      sections: [{
        properties: {},
        children: [
          // 标题
          new Paragraph({
            text: currentReport.value.title,
            heading: HeadingLevel.TITLE,
            alignment: AlignmentType.CENTER,
            spacing: { after: 400 }
          }),

          // 报告元信息
          new Paragraph({
            children: [
              new TextRun({ text: '报告类型：', bold: true }),
              new TextRun(currentReport.value.typeText)
            ],
            spacing: { after: 200 }
          }),
          new Paragraph({
            children: [
              new TextRun({ text: '报告期间：', bold: true }),
              new TextRun(currentReport.value.period)
            ],
            spacing: { after: 200 }
          }),
          new Paragraph({
            children: [
              new TextRun({ text: '生成日期：', bold: true }),
              new TextRun(currentReport.value.createDate)
            ],
            spacing: { after: 400 }
          }),

          // 报告内容
          ...generateReportContent()
        ]
      }]
    })

    // 生成Blob
    const blob = await Packer.toBlob(doc)

    // 下载文件
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `${currentReport.value.title}.docx`
    a.click()
    window.URL.revokeObjectURL(url)

    ElMessage.success('Word文档导出成功')
  } catch (error) {
    console.error('导出Word失败:', error)
    ElMessage.error('导出Word失败：' + error.message)
  }
}

// 生成报告内容（用于Word导出）
const generateReportContent = () => {
  const content = []

  if (!currentReport.value || !currentReport.value.sections) {
    return content
  }

  currentReport.value.sections.forEach(section => {
    switch (section.type) {
      case 'heading':
        content.push(new Paragraph({
          text: section.title,
          heading: section.level === 1 ? HeadingLevel.HEADING_1 :
                   section.level === 2 ? HeadingLevel.HEADING_2 :
                   HeadingLevel.HEADING_3,
          spacing: { before: 400, after: 200 }
        }))
        break

      case 'paragraph':
        content.push(new Paragraph({
          text: section.content || '（暂无内容）',
          spacing: { after: 200 }
        }))
        break

      case 'chart':
        content.push(new Paragraph({
          text: `【图表】${section.title}`,
          spacing: { after: 200 }
        }))
        content.push(new Paragraph({
          text: `数据来源：${section.source || '未知'}`,
          spacing: { after: 400 }
        }))
        break

      case 'table':
        content.push(new Paragraph({
          text: `【表格】${section.title}`,
          spacing: { after: 200 }
        }))
        content.push(new Paragraph({
          text: `数据来源：${section.source || '未知'}`,
          spacing: { after: 400 }
        }))
        break

      case 'metric':
        content.push(new Paragraph({
          text: `【指标】${section.title}`,
          spacing: { after: 100 }
        }))
        if (section.value) {
          content.push(new Paragraph({
            text: `当前值：${section.value}`,
            spacing: { after: 100 }
          }))
        }
        if (section.change) {
          content.push(new Paragraph({
            text: `变化：${section.change}`,
            spacing: { after: 400 }
          }))
        }
        break

      case 'divider':
        content.push(new Paragraph({
          text: '',
          border: { bottom: { color: 'auto', space: '1', value: 'single' } },
          spacing: { after: 400 }
        }))
        break
    }
  })

  return content
}

// 渲染报告内容（用于HTML预览）
const renderReportContent = () => {
  if (!currentReport.value || !currentReport.value.sections) {
    return '<p class="text-gray-500">暂无内容</p>'
  }

  let html = ''

  currentReport.value.sections.forEach(section => {
    switch (section.type) {
      case 'cover':
        html += `
          <div style="text-align: center; padding: 60px 20px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; border-radius: 8px; margin-bottom: 30px;">
            <h1 style="font-size: 36px; margin: 0 0 20px;">${currentReport.value.title}</h1>
            <p style="font-size: 18px; margin: 10px 0;">${currentReport.value.typeText}</p>
            <p style="font-size: 16px; margin: 10px 0;">${currentReport.value.period}</p>
            <p style="font-size: 14px; margin: 20px 0 0; opacity: 0.9;">生成时间：${currentReport.value.createDate}</p>
          </div>
        `
        break

      case 'heading':
        const level = section.level || 2
        const colors = { 1: '#1f2937', 2: '#374151', 3: '#4b5563' }
        const sizes = { 1: '28px', 2: '22px', 3: '18px' }
        html += `<h${level} style="margin: ${level === 1 ? '40' : '30'}px 0 15px; color: ${colors[level]}; font-size: ${sizes[level]}; font-weight: 600; border-bottom: 2px solid #e5e7eb; padding-bottom: 10px;">${section.title}</h${level}>`
        break

      case 'paragraph':
        html += `<p style="margin: 15px 0; line-height: 1.8; color: #4b5563; text-indent: 2em;">${section.content || '（暂无内容）'}</p>`
        break

      case 'list':
        const items = section.content.split(/(?=^\d+)/gm).filter(s => s.trim())
        html += `<div style="margin: 15px 0;"><ul style="line-height: 2;">${items.map(item => `<li style="margin: 8px 0;">${item.trim()}</li>`).join('')}</ul></div>`
        break

      case 'chart':
        if (section.data && (section.data.series || section.data.indicators)) {
          // 渲染雷达图（八大风险）
          if (section.data.indicators) {
            html += `
              <div style="margin: 25px 0; padding: 25px; background: white; border: 1px solid #e5e7eb; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.05);">
                <h4 style="margin: 0 0 20px; color: #1f2937; font-size: 18px;">${section.title}</h4>
                <div style="display: flex; flex-wrap: wrap; gap: 15px; justify-content: center;">
                  ${section.data.indicators.map((ind, i) => `
                    <div style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 12px 20px; border-radius: 20px; font-size: 14px;">
                      <strong>${ind}</strong>: <span style="font-size: 16px;">${section.data.scores[i]}分</span>
                    </div>
                  `).join('')}
                </div>
              </div>
            `
          } else if (section.data.labels && section.data.series) {
            // 渲染趋势图
            html += `
              <div style="margin: 25px 0; padding: 25px; background: white; border: 1px solid #e5e7eb; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.05);">
                <h4 style="margin: 0 0 20px; color: #1f2937; font-size: 18px;">${section.title}</h4>
                <div style="overflow-x: auto;">
                  <table style="width: 100%; border-collapse: collapse; font-size: 13px;">
                    <thead>
                      <tr style="background: #f9fafb;">
                        <th style="border: 1px solid #e5e7eb; padding: 10px; text-align: center; font-weight: 600;">指标</th>
                        ${section.data.labels.map(month => `<th style="border: 1px solid #e5e7eb; padding: 10px; text-align: center; font-weight: 600;">${month}</th>`).join('')}
                      </tr>
                    </thead>
                    <tbody>
                      ${section.data.series.map(serie => `
                        <tr>
                          <td style="border: 1px solid #e5e7eb; padding: 10px; font-weight: 600;">${serie.name}</td>
                          ${serie.data.map(val => `<td style="border: 1px solid #e5e7eb; padding: 10px; text-align: center;">${val}</td>`).join('')}
                        </tr>
                      `).join('')}
                    </tbody>
                  </table>
                </div>
              </div>
            `
          } else if (section.data.categories && section.data.values) {
            // 渲染柱状图
            html += `
              <div style="margin: 25px 0; padding: 25px; background: white; border: 1px solid #e5e7eb; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.05);">
                <h4 style="margin: 0 0 20px; color: #1f2937; font-size: 18px;">${section.title}</h4>
                <div style="display: flex; flex-direction: column; gap: 12px;">
                  ${section.data.categories.map((cat, i) => {
                    const val = section.data.values[i]
                    const maxVal = Math.max(...section.data.values)
                    const width = (val / maxVal * 100).toFixed(1)
                    return `
                      <div>
                        <div style="display: flex; justify-content: space-between; margin-bottom: 5px; font-size: 13px;">
                          <span style="font-weight: 600;">${cat}</span>
                          <span style="color: #667eea;">${val}</span>
                        </div>
                        <div style="background: #f3f4f6; border-radius: 4px; height: 24px; overflow: hidden;">
                          <div style="background: linear-gradient(90deg, #667eea 0%, #764ba2 100%); height: 100%; width: ${width}%; transition: width 0.3s;"></div>
                        </div>
                      </div>
                    `
                  }).join('')}
                </div>
              </div>
            `
          }
        } else {
          // 占位符
          html += `
            <div style="margin: 20px 0; padding: 20px; border: 1px dashed #d9d9d9; border-radius: 4px; text-align: center; background: #fafafa;">
              <p style="margin: 10px 0 5px; font-weight: 600; color: #6b7280;">${section.title}</p>
              <p style="font-size: 12px; color: #9ca3af;">${section.content || '数据来源：' + (section.source || '驾驶舱')}</p>
            </div>
          `
        }
        break

      case 'table':
        if (section.data && Array.isArray(section.data)) {
          const headers = Object.keys(section.data[0])
          html += `
            <div style="margin: 25px 0; padding: 20px; background: white; border: 1px solid #e5e7eb; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.05);">
              <h4 style="margin: 0 0 15px; color: #1f2937; font-size: 18px;">${section.title}</h4>
              <div style="overflow-x: auto;">
                <table style="width: 100%; border-collapse: collapse; font-size: 13px;">
                  <thead>
                    <tr style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white;">
                      ${headers.map(h => `<th style="border: 1px solid #764ba2; padding: 12px 8px; text-align: center; font-weight: 600;">${h}</th>`).join('')}
                    </tr>
                  </thead>
                  <tbody>
                    ${section.data.map((row, i) => `
                      <tr style="background: ${i % 2 === 0 ? '#ffffff' : '#f9fafb'};">
                        ${headers.map(h => `<td style="border: 1px solid #e5e7eb; padding: 10px 8px; text-align: center;">${row[h]}</td>`).join('')}
                      </tr>
                    `).join('')}
                  </tbody>
                </table>
              </div>
            </div>
          `
        } else {
          html += `
            <div style="margin: 20px 0; padding: 20px; border: 1px dashed #d9d9d9; border-radius: 4px; text-align: center; background: #fafafa;">
              <p style="margin: 10px 0 5px; font-weight: 600; color: #6b7280;">${section.title}</p>
              <p style="font-size: 12px; color: #9ca3af;">数据来源：${section.source || '驾驶舱'}</p>
            </div>
          `
        }
        break

      case 'metric':
        if (section.value) {
          html += `
            <div style="margin: 20px 0; padding: 20px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 8px; box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);">
              <h4 style="margin: 0 0 15px; color: white; font-size: 16px;">${section.title}</h4>
              <div style="display: flex; align-items: baseline; gap: 15px;">
                <p style="font-size: 36px; font-weight: 700; color: white; margin: 0;">${section.value}</p>
                <p style="font-size: 18px; color: #fbbf24; margin: 0; font-weight: 600;">
                  ${section.change || section.level || ''}
                </p>
              </div>
              ${section.alertCount !== undefined ? `
                <div style="margin-top: 15px; display: flex; gap: 20px; font-size: 13px; color: rgba(255,255,255,0.9);">
                  <span>预警数量: <strong>${section.alertCount}</strong></span>
                  <span>事件数量: <strong>${section.eventCount}</strong></span>
                </div>
              ` : ''}
            </div>
          `
        }
        break

      case 'metric-group':
        if (section.data && Array.isArray(section.data)) {
          html += `
            <div style="margin: 25px 0; padding: 25px; background: white; border: 1px solid #e5e7eb; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.05);">
              <h4 style="margin: 0 0 20px; color: #1f2937; font-size: 18px;">${section.title}</h4>
              <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 15px;">
                ${section.data.map(metric => `
                  <div style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 15px; border-radius: 6px;">
                    <div style="font-size: 12px; margin-bottom: 8px; opacity: 0.9;">${metric.name}</div>
                    <div style="font-size: 24px; font-weight: 700; margin-bottom: 5px;">${metric.value}</div>
                    <div style="font-size: 12px; opacity: 0.9;">
                      <span>变化: ${metric.trend}</span>
                      <span style="margin-left: 10px;">阈值: ${metric.regulatoryThreshold}</span>
                    </div>
                  </div>
                `).join('')}
              </div>
            </div>
          `
        }
        break

      case 'divider':
        html += `<hr style="margin: 30px 0; border: none; border-top: 2px solid #e5e7eb;">`
        break

      case 'footer':
        html += `
          <div style="margin-top: 50px; padding: 20px; text-align: center; color: #9ca3af; font-size: 13px; border-top: 1px solid #e5e7eb;">
            <p style="margin: 5px 0;">报告生成时间：${new Date().toLocaleString('zh-CN')}</p>
            <p style="margin: 5px 0;">系统自动生成，仅供参考</p>
          </div>
        `
        break
    }
  })

  return html
}

// 初始化
onMounted(() => {
  // 为示例报告填充实际内容
  reports.value.forEach(report => {
    if (!report.sections || report.sections.length === 0) {
      const sections = generateReportSections(report.type)
      report.sections = fillReportData(sections)
    }
  })

  // 自动选择第一个报告
  if (reports.value.length > 0) {
    selectReport(reports.value[0])
  }
})
</script>

<style scoped lang="scss">
.risk-report-container {
  padding: 20px;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    .page-title {
      margin: 0;
      font-size: 24px;
      font-weight: 600;
      color: #303133;
    }

    .header-actions {
      display: flex;
      gap: 12px;
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  // 报告列表
  .report-list-card {
    height: calc(100vh - 200px);
    overflow-y: auto;

    .report-group {
      margin-bottom: 20px;

      .group-header {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 10px;
        background: #f5f7fa;
        border-radius: 4px;
        margin-bottom: 10px;
        font-weight: 600;
        color: #303133;
      }

      .report-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px;
        margin-bottom: 8px;
        background: #fff;
        border: 1px solid #ebeef5;
        border-radius: 4px;
        cursor: pointer;
        transition: all 0.3s;

        &:hover {
          border-color: #409eff;
          box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
        }

        &.active {
          background: #ecf5ff;
          border-color: #409eff;
        }

        .report-info {
          flex: 1;

          .report-title {
            font-weight: 600;
            color: #303133;
            margin-bottom: 6px;
          }

          .report-meta {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 12px;

            .report-date {
              color: #909399;
            }
          }
        }

        .report-status {
          .status-icon {
            font-size: 20px;

            &.completed {
              color: #67c23a;
            }

            &.draft {
              color: #e6a23c;
            }
          }
        }
      }
    }
  }

  // 报告详情
  .report-detail-card {
    height: calc(100vh - 200px);
    overflow-y: auto;

    .report-overview {
      margin-bottom: 20px;
    }

    .report-content-preview {
      .preview-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;

        h3 {
          margin: 0;
        }
      }

      .structure-view {
        :deep(.el-tree) {
          .tree-node {
            display: flex;
            align-items: center;
            gap: 8px;
            flex: 1;

            .node-icon {
              color: #909399;
            }

            .node-title {
              flex: 1;
            }
          }
        }
      }

      .content-view {
        padding: 20px;
        background: #f5f7fa;
        border-radius: 4px;
        min-height: 400px;
      }
    }
  }

  // 空状态
  .empty-state {
    height: calc(100vh - 200px);
    display: flex;
    align-items: center;
    justify-content: center;
  }

  // 模板编辑器
  .template-editor-container {
    display: flex;
    height: 70vh;
    gap: 20px;

    .component-library {
      width: 250px;
      border-right: 1px solid #ebeef5;
      padding-right: 20px;
      overflow-y: auto;

      .library-header {
        margin-bottom: 16px;

        h3 {
          margin: 0;
        }
      }

      .component-list {
        .component-item {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 10px;
          margin-bottom: 8px;
          background: #fff;
          border: 1px solid #ebeef5;
          border-radius: 4px;
          cursor: move;
          transition: all 0.3s;

          &:hover {
            border-color: #409eff;
            box-shadow: 0 2px 4px rgba(64, 158, 255, 0.2);
          }
        }
      }
    }

    .template-canvas {
      flex: 1;
      display: flex;
      flex-direction: column;

      .canvas-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;

        h3 {
          margin: 0;
        }
      }

      .canvas-area {
        flex: 1;
        border: 2px dashed #d9d9d9;
        border-radius: 4px;
        padding: 20px;
        overflow-y: auto;

        .canvas-empty {
          height: 100%;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .template-sections {
          .template-section {
            background: #fff;
            border: 1px solid #ebeef5;
            border-radius: 4px;
            padding: 12px;
            margin-bottom: 12px;
            cursor: pointer;
            transition: all 0.3s;

            &:hover {
              border-color: #409eff;
            }

            &.section-active {
              background: #ecf5ff;
              border-color: #409eff;
            }

            .section-header {
              display: flex;
              align-items: center;
              gap: 8px;
              margin-bottom: 8px;

              .section-index {
                display: flex;
                align-items: center;
                justify-content: center;
                width: 24px;
                height: 24px;
                background: #409eff;
                color: #fff;
                border-radius: 50%;
                font-size: 12px;
                font-weight: 600;
              }

              .section-title {
                flex: 1;
                font-weight: 600;
              }

              .section-actions {
                display: flex;
                gap: 4px;
              }
            }

            .section-content {
              display: flex;
              gap: 8px;
            }
          }
        }
      }
    }

    .property-editor {
      width: 300px;
      border-left: 1px solid #ebeef5;
      padding-left: 20px;
      overflow-y: auto;

      .editor-header {
        margin-bottom: 16px;

        h3 {
          margin: 0;
        }
      }

      .editor-content {
        :deep(.el-form-item) {
          margin-bottom: 16px;
        }
      }

      .editor-empty {
        display: flex;
        align-items: center;
        justify-content: center;
        min-height: 300px;
      }
    }
  }

  // 模板管理
  .template-manager {
    .manager-toolbar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;

      .template-option {
        display: flex;
        justify-content: space-between;
        align-items: center;
        width: 100%;
      }
    }
  }

  // 报告预览
  .report-preview-container {
    .preview-toolbar {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
      margin-bottom: 20px;
      padding-bottom: 20px;
      border-bottom: 1px solid #ebeef5;
    }

    .preview-content {
      height: calc(100vh - 200px);
      overflow-y: auto;
      background: #f5f5f5;
      padding: 40px;

      .report-document {
        max-width: 800px;
        margin: 0 auto;
        background: #fff;
        padding: 60px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

        .report-cover {
          text-align: center;
          padding: 60px 0;
          page-break-after: always;

          h1 {
            font-size: 36px;
            margin-bottom: 40px;
          }

          .report-meta {
            p {
              margin: 10px 0;
              font-size: 16px;
              color: #606266;
            }
          }
        }

        .report-body {
          h1, h2, h3, h4 {
            margin: 30px 0 15px;
          }

          p {
            margin: 10px 0;
            line-height: 1.8;
          }

          .chart-placeholder,
          .table-placeholder {
            margin: 30px 0;
            padding: 40px;
            border: 2px dashed #d9d9d9;
            border-radius: 8px;
            text-align: center;

            .el-icon {
              font-size: 64px;
              color: #c0c4cc;
            }

            p {
              margin: 20px 0 10px;
              font-size: 18px;
              font-weight: 600;
            }
          }

          .metric-cards {
            .metric-card {
              margin: 20px 0;
              padding: 20px;
              background: #f5f7fa;
              border-radius: 8px;

              h4 {
                margin: 0 0 10px;
              }

              .metric-value {
                font-size: 32px;
                font-weight: 700;
                color: #409eff;
                margin: 10px 0;
              }

              .metric-change {
                color: #67c23a;
                font-size: 16px;
                margin: 5px 0;
              }
            }
          }
        }

        .report-footer {
          margin-top: 60px;
          padding-top: 20px;
          border-top: 1px solid #ebeef5;
          text-align: center;
          color: #909399;
          font-size: 14px;

          p {
            margin: 5px 0;
          }
        }
      }
    }
  }
}

@media print {
  .preview-toolbar,
  .page-header,
  .report-list-card {
    display: none !important;
  }
}
</style>
