<template>
  <div class="report">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>智能报告</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            生成报告
          </el-button>
        </div>
      </template>

      <el-table :data="reports" stripe>
        <el-table-column prop="name" label="报告名称" width="250" />
        <el-table-column prop="period" label="报告周期" width="120" />
        <el-table-column prop="author" label="创建人" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '已发布' ? 'success' : 'warning'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" size="small" @click="handlePublish(row)">
              {{ row.status === '已发布' ? '撤回' : '发布' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 报告生成对话框 -->
    <el-dialog v-model="createVisible" title="生成智能报告" width="700px">
      <el-form :model="reportForm" label-width="120px">
        <el-form-item label="报告名称">
          <el-input v-model="reportForm.name" placeholder="请输入报告名称" />
        </el-form-item>
        <el-form-item label="报告类型">
          <el-select v-model="reportForm.type" placeholder="请选择报告类型">
            <el-option label="月度监管报告" value="monthly" />
            <el-option label="专项分析报告" value="special" />
            <el-option label="风险评估报告" value="risk" />
            <el-option label="自定义报告" value="custom" />
          </el-select>
        </el-form-item>
        <el-form-item label="报告周期">
          <el-date-picker v-model="reportForm.period" type="month" placeholder="选择月份" />
        </el-form-item>
        <el-form-item label="包含内容">
          <el-checkbox-group v-model="reportForm.content">
            <el-checkbox label="财务分析">财务分析</el-checkbox>
            <el-checkbox label="关联交易">关联交易</el-checkbox>
            <el-checkbox label="资金流向">资金流向</el-checkbox>
            <el-checkbox label="风险预警">风险预警</el-checkbox>
            <el-checkbox label="监管建议">监管建议</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="报告模板">
          <el-radio-group v-model="reportForm.template">
            <el-radio label="standard">标准模板</el-radio>
            <el-radio label="detailed">详细模板</el-radio>
            <el-radio label="summary">摘要模板</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="generating" @click="handleGenerate">
          {{ generating ? '生成中...' : '生成报告' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 报告预览对话框 -->
    <el-dialog v-model="previewVisible" title="报告预览" width="900px">
      <div v-if="currentReport" class="report-preview">
        <div class="report-header">
          <h1>{{ currentReport.name }}</h1>
          <div class="report-meta">
            <span>报告周期: {{ currentReport.period }}</span>
            <span>创建人: {{ currentReport.author }}</span>
            <span>创建时间: {{ currentReport.createTime }}</span>
          </div>
        </div>

        <el-divider />

        <div class="report-content">
          <h2>一、概述</h2>
          <p>本报告对集团整体运营情况进行全面分析，涵盖财务、关联交易、资金流向等多个维度。</p>

          <h2>二、主要发现</h2>
          <ul>
            <li>本月共触发预警信号1,081条，其中严重预警312条</li>
            <li>资产负债率整体保持在68.5%，处于正常范围</li>
            <li>发现23笔异常关联交易，需要重点关注</li>
            <li>资金净流入1.4亿元，流动性良好</li>
          </ul>

          <h2>三、财务分析</h2>
          <p>本月营业收入为13.2亿元，环比增长5.2%；净利润1.56亿元，环比增长8.1%。主要财务指标如下：</p>
          <el-table :data="financialData" size="small" border style="margin: 10px 0">
            <el-table-column prop="indicator" label="指标" />
            <el-table-column prop="value" label="数值" />
            <el-table-column prop="change" label="环比变化" />
          </el-table>

          <h2>四、风险评估</h2>
          <p>当前高风险企业12家，中风险企业45家，低风险企业177家。建议对高风险企业进行深入排查。</p>

          <h2>五、监管建议</h2>
          <ol>
            <li>加强对A子公司和B子公司的财务监管</li>
            <li>完善关联交易审批流程</li>
            <li>建立大额支付预警机制</li>
            <li>定期开展风险评估</li>
          </ol>
        </div>
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleDownload">下载PDF</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { mockReports } from '@/utils/mockData'

const reports = ref(mockReports)
const createVisible = ref(false)
const previewVisible = ref(false)
const generating = ref(false)
const currentReport = ref(null)

const reportForm = ref({
  name: '',
  type: '',
  period: '',
  content: [],
  template: 'standard'
})

const financialData = [
  { indicator: '营业收入', value: '13.2亿元', change: '+5.2%' },
  { indicator: '净利润', value: '1.56亿元', change: '+8.1%' },
  { indicator: '资产负债率', value: '68.5%', change: '+2.3%' },
  { indicator: '流动比率', value: '1.82', change: '+0.15' }
]

const handleCreate = () => {
  reportForm.value = {
    name: '',
    type: '',
    period: '',
    content: [],
    template: 'standard'
  }
  createVisible.value = true
}

const handleGenerate = () => {
  generating.value = true
  setTimeout(() => {
    generating.value = false
    createVisible.value = false
    reports.value.unshift({
      id: Date.now(),
      name: reportForm.value.name || '新报告',
      period: '2024-01',
      author: '当前用户',
      createTime: new Date().toLocaleString(),
      status: '草稿'
    })
    ElMessage.success('报告生成成功')
  }, 2000)
}

const handleView = (row) => {
  currentReport.value = row
  previewVisible.value = true
}

const handleEdit = (row) => {
  ElMessage.info(`编辑报告: ${row.name}`)
}

const handlePublish = (row) => {
  const status = row.status === '已发布' ? '草稿' : '已发布'
  const index = reports.value.findIndex((r) => r.id === row.id)
  reports.value[index].status = status
  ElMessage.success(`报告已${status === '已发布' ? '发布' : '撤回'}`)
}

const handleDownload = () => {
  ElMessage.success('正在下载PDF报告')
}
</script>

<style scoped lang="scss">
.report {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .report-preview {
    .report-header {
      text-align: center;
      margin-bottom: 20px;

      h1 {
        font-size: 24px;
        color: #333;
        margin-bottom: 15px;
      }

      .report-meta {
        display: flex;
        justify-content: center;
        gap: 30px;
        color: #666;
        font-size: 14px;
      }
    }

    .report-content {
      h2 {
        font-size: 18px;
        color: #333;
        margin: 20px 0 10px;
      }

      p {
        color: #666;
        line-height: 1.8;
        margin-bottom: 10px;
      }

      ul, ol {
        padding-left: 20px;
        color: #666;
        line-height: 1.8;
      }
    }
  }
}
</style>
