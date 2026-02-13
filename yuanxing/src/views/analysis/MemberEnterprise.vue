<template>
  <div class="member-enterprise">
    <!-- 显著的搜索区域 -->
    <el-card class="search-card" shadow="hover">
      <div class="search-section">
        <div class="search-main">
          <div class="search-title">
            <el-icon :size="24" color="#409eff"><Search /></el-icon>
            <span>成员企业查询</span>
          </div>
          <div class="search-input-wrapper">
            <el-input
              v-model="searchKey"
              placeholder="输入企业名称、统一社会信用代码进行搜索..."
              size="large"
              clearable
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
              <template #append>
                <el-button type="primary" @click="handleSearch">
                  搜索
                </el-button>
              </template>
            </el-input>
          </div>
        </div>

        <div class="search-filters">
          <el-form :inline="true" :model="filterForm">
            <el-form-item label="企业层级">
              <el-select v-model="filterForm.level" placeholder="全部" clearable style="width: 120px">
                <el-option label="一级企业" :value="1" />
                <el-option label="二级企业" :value="2" />
                <el-option label="三级企业" :value="3" />
                <el-option label="四级企业" :value="4" />
              </el-select>
            </el-form-item>
            <el-form-item label="风险等级">
              <el-select v-model="filterForm.riskLevel" placeholder="全部" clearable style="width: 120px">
                <el-option label="低风险" value="低" />
                <el-option label="中风险" value="中" />
                <el-option label="高风险" value="高" />
              </el-select>
            </el-form-item>
            <el-form-item label="评分范围">
              <el-slider
                v-model="filterForm.scoreRange"
                range
                :min="0"
                :max="100"
                :marks="{ 0: '0', 50: '50', 100: '100' }"
                style="width: 200px"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleFilter">筛选</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </el-card>

    <!-- 统计概览 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card gradient-blue">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="32"><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.total }}</div>
              <div class="stat-label">成员企业总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card gradient-green">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="32"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.avgScore }}</div>
              <div class="stat-label">平均评分</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card gradient-orange">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="32"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.highRisk }}</div>
              <div class="stat-label">高风险企业</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card gradient-purple">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="32"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalRevenue }}</div>
              <div class="stat-label">总营收(亿元)</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 财务预警区域 -->
    <el-card class="warning-section" shadow="never" v-if="currentEnterprise.id">
      <template #header>
        <div class="section-header">
          <span>
            <el-icon><Bell /></el-icon>
            财务预警检测
          </span>
          <div class="header-actions">
            <el-button size="small" @click="handleRunFinancialCheck" :icon="Refresh">
              刷新检测
            </el-button>
            <el-button size="small" type="primary" @click="handleViewAllWarnings" :icon="View">
              查看全部
            </el-button>
          </div>
        </div>
      </template>

      <!-- 预警统计 -->
      <div class="warning-stats">
        <el-row :gutter="15">
          <el-col :span="6">
            <div class="warning-stat-item" :class="`level-${getWarningLevel(statistics.warningLevel)}`">
              <div class="stat-icon">
                <el-icon><Warning /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.warningLevel }}</div>
                <div class="stat-label">预警等级</div>
              </div>
            </div>
          </el-col>
          <el-col :span="18">
            <div class="warning-summary">
              <el-space :size="10">
                <el-tag type="danger" size="large">严重: {{ statistics.warningStats.critical || 0 }}</el-tag>
                <el-tag type="warning" size="large">重要: {{ statistics.warningStats.major || 0 }}</el-tag>
                <el-tag type="info" size="large">一般: {{ statistics.warningStats.minor || 0 }}</el-tag>
              </el-space>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 触发的预警列表 -->
      <div class="triggered-warnings" v-if="currentEnterprise.warnings && currentEnterprise.warnings.length > 0">
        <el-divider content-position="left">
          <span class="divider-text">触发预警 ({{ currentEnterprise.warnings.length }}条)</span>
        </el-divider>
        <el-space wrap :size="10" style="margin-top: 15px;">
          <el-alert
            v-for="warning in currentEnterprise.warnings"
            :key="warning.id"
            :type="getWarningAlertType(warning.severity)"
            :closable="false"
            style="width: 100%"
          >
            <template #title>
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <span>{{ warning.title }}</span>
                <el-tag :type="getWarningTagType(warning.severity)" size="small">
                  {{ getWarningSeverityText(warning.severity) }}
                </el-tag>
              </div>
            </template>
            <template #default>
              <div style="margin-top: 8px; font-size: 13px; color: #606266;">
                {{ warning.description }}
              </div>
              <div style="margin-top: 8px; font-size: 12px; color: #909399;">
                <el-space>
                  <span>检测时间: {{ warning.detectTime }}</span>
                  <span>|</span>
                  <span>规则编号: {{ warning.ruleCode }}</span>
                  <el-button
                    type="text"
                    size="small"
                    @click="handleViewWarningDetail(warning)"
                    style="margin-left: 10px"
                  >
                    查看详情
                  </el-button>
                </el-space>
              </div>
            </template>
          </el-alert>
        </el-space>
      </div>
    </el-card>

    <!-- 快捷榜单和图表 -->
    <el-row :gutter="20" class="charts-row">
      <!-- 最佳企业榜单 -->
      <el-col :xs="24" :md="8">
        <el-card class="ranking-card" shadow="hover">
          <template #header>
            <div class="card-header-with-icon">
              <el-icon color="#67c23a" :size="20"><Trophy /></el-icon>
              <span>最佳企业 TOP5</span>
            </div>
          </template>
          <div class="ranking-list">
            <div
              v-for="(item, index) in topEnterprises"
              :key="item.id"
              class="ranking-item top"
              @click="handleViewDetail(item)"
            >
              <div class="ranking-badge">{{ index + 1 }}</div>
              <div class="ranking-info">
                <div class="ranking-name">{{ item.name }}</div>
                <div class="ranking-meta">
                  <el-tag size="small" type="success">评分 {{ item.score }}</el-tag>
                  <span class="ranking-revenue">营收 {{ item.revenue }}万元</span>
                </div>
              </div>
              <el-icon class="ranking-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 最差企业榜单 -->
      <el-col :xs="24" :md="8">
        <el-card class="ranking-card" shadow="hover">
          <template #header>
            <div class="card-header-with-icon">
              <el-icon color="#f56c6c" :size="20"><Warning /></el-icon>
              <span>重点关注 TOP5</span>
            </div>
          </template>
          <div class="ranking-list">
            <div
              v-for="(item, index) in bottomEnterprises"
              :key="item.id"
              class="ranking-item bottom"
              @click="handleViewDetail(item)"
            >
              <div class="ranking-badge">{{ index + 1 }}</div>
              <div class="ranking-info">
                <div class="ranking-name">{{ item.name }}</div>
                <div class="ranking-meta">
                  <el-tag size="small" :type="getRiskColor(item.riskLevel)">
                    {{ item.riskLevel }}风险
                  </el-tag>
                  <span class="ranking-score">评分 {{ item.score }}</span>
                </div>
              </div>
              <el-icon class="ranking-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 评分分布图 -->
      <el-col :xs="24" :md="8">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header-with-icon">
              <el-icon color="#409eff" :size="20"><PieChart /></el-icon>
              <span>评分分布</span>
            </div>
          </template>
          <div ref="scoreDistChartRef" style="height: 280px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 趋势图表 -->
    <el-card class="trend-card" shadow="hover">
      <template #header>
        <div class="card-header-with-icon">
          <el-icon color="#409eff" :size="20"><DataLine /></el-icon>
          <span>整体趋势分析</span>
        </div>
      </template>
      <div ref="trendChartRef" style="height: 350px"></div>
    </el-card>

    <!-- 企业列表 -->
    <el-card class="table-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>企业明细列表</span>
          <el-button type="primary" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出数据
          </el-button>
        </div>
      </template>

      <el-table :data="filteredEnterprises" stripe>
        <el-table-column prop="name" label="企业名称" width="250" fixed>
          <template #default="{ row }">
            <div class="enterprise-name">
              <el-icon><OfficeBuilding /></el-icon>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="层级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getLevelColor(row.level)" effect="dark">L{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="revenue" label="营业收入(万元)" width="150" sortable align="right">
          <template #default="{ row }">
            <span class="number-highlight">{{ row.revenue }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="profit" label="净利润(万元)" width="150" sortable align="right">
          <template #default="{ row }">
            <span :class="getProfitClass(row.profit)">{{ row.profit }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="profitMargin" label="利润率(%)" width="140" sortable>
          <template #default="{ row }">
            <div class="progress-wrapper">
              <el-progress
                :percentage="Math.abs(row.profitMargin)"
                :color="row.profitMargin >= 0 ? '#67c23a' : '#f56c6c'"
                :stroke-width="10"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="debtRatio" label="资产负债率(%)" width="150" sortable>
          <template #default="{ row }">
            <div class="progress-wrapper">
              <el-progress
                :percentage="row.debtRatio"
                :color="getDebtRatioColor(row.debtRatio)"
                :stroke-width="10"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.riskLevel)" effect="dark">
              {{ row.riskLevel }}风险
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="综合评分" width="120" sortable align="center">
          <template #default="{ row }">
            <div class="score-display">
              <span :style="{ color: getScoreColor(row.score) }">{{ row.score }}</span>
              <el-icon v-if="row.trend === 'up'" color="#67c23a"><ArrowUp /></el-icon>
              <el-icon v-else color="#f56c6c"><ArrowDown /></el-icon>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="180" align="center">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewDetail(row)">
              查看详情
            </el-button>
            <el-button link type="primary" size="small" @click="handleAnalyze(row)">
              深度分析
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" :title="currentEnterprise.name" width="900px" top="5vh">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="企业名称">{{ currentEnterprise.name }}</el-descriptions-item>
            <el-descriptions-item label="层级">
              <el-tag>L{{ currentEnterprise.level }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="营业收入">{{ currentEnterprise.revenue }}万元</el-descriptions-item>
            <el-descriptions-item label="净利润">{{ currentEnterprise.profit }}万元</el-descriptions-item>
            <el-descriptions-item label="利润率">{{ currentEnterprise.profitMargin }}%</el-descriptions-item>
            <el-descriptions-item label="资产负债率">{{ currentEnterprise.debtRatio }}%</el-descriptions-item>
            <el-descriptions-item label="风险等级">
              <el-tag :type="getRiskColor(currentEnterprise.riskLevel)">
                {{ currentEnterprise.riskLevel }}风险
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="综合评分">
              <span :style="{ color: getScoreColor(currentEnterprise.score), fontWeight: 'bold', fontSize: '16px' }">
                {{ currentEnterprise.score }}分
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="成立时间">{{ currentEnterprise.establishDate }}</el-descriptions-item>
            <el-descriptions-item label="注册资本">{{ currentEnterprise.registeredCapital }}</el-descriptions-item>
            <el-descriptions-item label="经营范围" :span="2">
              {{ currentEnterprise.businessScope }}
            </el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>

        <el-tab-pane label="财务指标" name="financial">
          <div ref="financialChartRef" style="height: 400px"></div>
        </el-tab-pane>

        <el-tab-pane label="预警信息" name="alerts">
          <el-table :data="mockAlerts" stripe>
            <el-table-column prop="alertId" label="预警编号" width="150" />
            <el-table-column prop="type" label="预警类型" width="120" />
            <el-table-column prop="description" label="预警描述" />
            <el-table-column prop="level" label="风险等级" width="100">
              <template #default="{ row }">
                <el-tag :type="getRiskColor(row.level)">{{ row.level }}风险</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="date" label="发生时间" width="180" />
          </el-table>
        </el-tab-pane>

        <!-- 扩展：360度评价体系 - 8个视图 -->
        <el-tab-pane label="360度评价" name="evaluation">
          <el-tabs v-model="evaluationView" type="card">
            <!-- 1. 基础属性视图 -->
            <el-tab-pane label="基础属性" name="basic-attr">
              <div class="evaluation-view">
                <el-descriptions :column="3" border>
                  <el-descriptions-item label="企业名称">{{ currentEnterprise.name }}</el-descriptions-item>
                  <el-descriptions-item label="统一社会信用代码">{{ currentEnterprise.creditCode || '91110000XXXXXXXXXX' }}</el-descriptions-item>
                  <el-descriptions-item label="企业层级">
                    <el-tag type="primary">L{{ currentEnterprise.level }}</el-tag>
                  </el-descriptions-item>
                  <el-descriptions-item label="法定代表人">{{ currentEnterprise.legalPerson || '张三' }}</el-descriptions-item>
                  <el-descriptions-item label="成立时间">{{ currentEnterprise.establishDate }}</el-descriptions-item>
                  <el-descriptions-item label="注册资本">{{ currentEnterprise.registeredCapital }}</el-descriptions-item>
                  <el-descriptions-item label="所属行业">{{ currentEnterprise.industry || '制造业' }}</el-descriptions-item>
                  <el-descriptions-item label="企业规模">{{ currentEnterprise.companySize || '大型企业' }}</el-descriptions-item>
                  <el-descriptions-item label="经营状态">
                    <el-tag type="success">存续</el-tag>
                  </el-descriptions-item>
                  <el-descriptions-item label="注册地址" :span="3">{{ currentEnterprise.address || '北京市XX区XX路XX号' }}</el-descriptions-item>
                  <el-descriptions-item label="经营范围" :span="3">{{ currentEnterprise.businessScope }}</el-descriptions-item>
                </el-descriptions>

                <el-divider content-position="left">组织架构</el-divider>
                <el-row :gutter="20">
                  <el-col :span="8">
                    <el-card shadow="hover">
                      <template #header><span>股权结构</span></template>
                      <div ref="equityStructureRef" style="height: 300px"></div>
                    </el-card>
                  </el-col>
                  <el-col :span="8">
                    <el-card shadow="hover">
                      <template #header><span>子公司分布</span></template>
                      <div ref="subsidiaryDistRef" style="height: 300px"></div>
                    </el-card>
                  </el-col>
                  <el-col :span="8">
                    <el-card shadow="hover">
                      <template #header><span>组织架构图</span></template>
                      <div class="org-tree">
                        <el-tree :data="orgTreeData" :props="{ label: 'name', children: 'children' }" default-expand-all></el-tree>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
              </div>
            </el-tab-pane>

            <!-- 2. 业务行为视图 -->
            <el-tab-pane label="业务行为" name="business-behavior">
              <div class="evaluation-view">
                <el-row :gutter="20" class="stats-row">
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="年度业务笔数" :value="basicAttrStats.totalTransactions || 1258" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="业务响应率" :value="basicAttrStats.responseRate || 96.8" suffix="%" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="业务合规率" :value="basicAttrStats.complianceRate || 98.5" suffix="%" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="客户满意度" :value="basicAttrStats.satisfaction || 4.7" :precision="1" :max="5" />
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header>
                    <span>业务类型分布</span>
                  </template>
                  <div ref="businessTypeDistRef" style="height: 350px"></div>
                </el-card>

                <el-row :gutter="20" style="margin-top: 20px;">
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>月度业务量趋势</span></template>
                      <div ref="monthlyBusinessRef" style="height: 300px"></div>
                    </el-card>
                  </el-col>
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>业务时段分布</span></template>
                      <div ref="businessTimeDistRef" style="height: 300px"></div>
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header><span>近期业务记录</span></template>
                  <el-table :data="businessBehaviorData.recentTransactions || []" stripe>
                    <el-table-column prop="date" label="业务日期" width="120" />
                    <el-table-column prop="type" label="业务类型" width="150" />
                    <el-table-column prop="amount" label="金额(万元)" width="150" />
                    <el-table-column prop="counterparty" label="交易对手" width="200" />
                    <el-table-column prop="status" label="状态" width="100">
                      <template #default="{ row }">
                        <el-tag :type="row.status === '完成' ? 'success' : 'warning'">{{ row.status }}</el-tag>
                      </template>
                    </el-table-column>
                  </el-table>
                </el-card>
              </div>
            </el-tab-pane>

            <!-- 3. 财务信息视图 -->
            <el-tab-pane label="财务信息" name="financial-info">
              <div class="evaluation-view">
                <el-row :gutter="20" class="stats-row">
                  <el-col :span="6">
                    <el-card class="stat-card gradient-blue">
                      <el-statistic title="总资产" :value="financialInfo.totalAssets || 125600" suffix="万元" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card gradient-green">
                      <el-statistic title="净资产" :value="financialInfo.netAssets || 42800" suffix="万元" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card gradient-orange">
                      <el-statistic title="营业收入" :value="financialInfo.revenue || 35600" suffix="万元" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card gradient-purple">
                      <el-statistic title="净利润" :value="financialInfo.profit || 5280" suffix="万元" />
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header><span>财务指标趋势</span></template>
                  <div ref="financialTrendRef" style="height: 400px"></div>
                </el-card>

                <el-row :gutter="20" style="margin-top: 20px;">
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>资产负债表结构</span></template>
                      <div ref="balanceSheetRef" style="height: 350px"></div>
                    </el-card>
                  </el-col>
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>利润表结构</span></template>
                      <div ref="incomeStatementRef" style="height: 350px"></div>
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header><span>关键财务指标</span></template>
                  <el-table :data="financialInfo.keyIndicators || []" stripe>
                    <el-table-column prop="indicator" label="指标名称" width="200" />
                    <el-table-column prop="value" label="指标值" width="150" />
                    <el-table-column prop="industryAvg" label="行业平均" width="150" />
                    <el-table-column prop="ranking" label="行业排名" width="120" />
                    <el-table-column prop="trend" label="趋势" width="100">
                      <template #default="{ row }">
                        <el-tag :type="row.trend === '上升' ? 'success' : row.trend === '下降' ? 'danger' : 'info'">
                          {{ row.trend }}
                        </el-tag>
                      </template>
                    </el-table-column>
                  </el-table>
                </el-card>
              </div>
            </el-tab-pane>

            <!-- 4. 价值贡献视图 -->
            <el-tab-pane label="价值贡献" name="value-contribution">
              <div class="evaluation-view">
                <el-row :gutter="20" class="stats-row">
                  <el-col :span="8">
                    <el-card class="contribution-card">
                      <div class="contribution-header">
                        <el-icon color="#67c23a" :size="40"><Money /></el-icon>
                        <span class="title">经济贡献</span>
                      </div>
                      <div class="contribution-body">
                        <div class="contribution-item">
                          <span class="label">纳税总额</span>
                          <span class="value">8,520万元</span>
                        </div>
                        <div class="contribution-item">
                          <span class="label">GDP贡献</span>
                          <span class="value">12.6亿元</span>
                        </div>
                        <div class="contribution-item">
                          <span class="label">就业人数</span>
                          <span class="value">1,258人</span>
                        </div>
                      </div>
                    </el-card>
                  </el-col>
                  <el-col :span="8">
                    <el-card class="contribution-card">
                      <div class="contribution-header">
                        <el-icon color="#409eff" :size="40"><TrendCharts /></el-icon>
                        <span class="title">业务贡献</span>
                      </div>
                      <div class="contribution-body">
                        <div class="contribution-item">
                          <span class="label">集团业务占比</span>
                          <span class="value">18.5%</span>
                        </div>
                        <div class="contribution-item">
                          <span class="label">核心业务量</span>
                          <span class="value">125.8亿</span>
                        </div>
                        <div class="contribution-item">
                          <span class="label">业务增长率</span>
                          <span class="value">+12.3%</span>
                        </div>
                      </div>
                    </el-card>
                  </el-col>
                  <el-col :span="8">
                    <el-card class="contribution-card">
                      <div class="contribution-header">
                        <el-icon color="#e6a23c" :size="40"><Trophy /></el-icon>
                        <span class="title">创新贡献</span>
                      </div>
                      <div class="contribution-body">
                        <div class="contribution-item">
                          <span class="label">专利数量</span>
                          <span class="value">128项</span>
                        </div>
                        <div class="contribution-item">
                          <span class="label">研发投入</span>
                          <span class="value">5,280万</span>
                        </div>
                        <div class="contribution-item">
                          <span class="label">创新项目</span>
                          <span class="value">25个</span>
                        </div>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header><span>价值贡献趋势</span></template>
                  <div ref="valueContributionTrendRef" style="height: 350px"></div>
                </el-card>

                <el-row :gutter="20" style="margin-top: 20px;">
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>贡献度排名</span></template>
                      <div class="ranking-list">
                        <div v-for="(item, index) in valueContributionData.rankings || []" :key="index" class="ranking-item-contribution">
                          <span class="rank">{{ index + 1 }}</span>
                          <span class="name">{{ item.name }}</span>
                          <el-progress :percentage="item.value" :color="getContributionColor(item.value)" />
                        </div>
                      </div>
                    </el-card>
                  </el-col>
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>多维贡献雷达图</span></template>
                      <div ref="contributionRadarRef" style="height: 400px"></div>
                    </el-card>
                  </el-col>
                </el-row>
              </div>
            </el-tab-pane>

            <!-- 5. 交易行为视图 -->
            <el-tab-pane label="交易行为" name="transaction-behavior">
              <div class="evaluation-view">
                <el-row :gutter="20" class="stats-row">
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="年度交易次数" :value="transactionStats.totalCount || 3580" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="交易总额" :value="transactionStats.totalAmount || 125.8" suffix="亿元" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="平均交易额" :value="transactionStats.avgAmount || 351.5" suffix="万元" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="异常交易率" :value="transactionStats.abnormalRate || 0.8" suffix="%" />
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header><span>交易金额趋势</span></template>
                  <div ref="transactionTrendRef" style="height: 350px"></div>
                </el-card>

                <el-row :gutter="20" style="margin-top: 20px;">
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>交易对手分布</span></template>
                      <div ref="counterpartyDistRef" style="height: 350px"></div>
                    </el-card>
                  </el-col>
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>交易类型分布</span></template>
                      <div ref="transactionTypeDistRef" style="height: 350px"></div>
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header><span>大额交易记录</span></template>
                  <el-table :data="transactionBehaviorData.largeTransactions || []" stripe>
                    <el-table-column prop="date" label="交易日期" width="120" />
                    <el-table-column prop="counterparty" label="交易对手" width="200" />
                    <el-table-column prop="type" label="交易类型" width="150" />
                    <el-table-column prop="amount" label="金额(万元)" width="150" sortable>
                      <template #default="{ row }">
                        <span class="amount-highlight">{{ row.amount }}</span>
                      </template>
                    </el-table-column>
                    <el-table-column prop="purpose" label="交易用途" show-overflow-tooltip />
                    <el-table-column prop="riskLevel" label="风险等级" width="100">
                      <template #default="{ row }">
                        <el-tag :type="getRiskType(row.riskLevel)">{{ row.riskLevel }}</el-tag>
                      </template>
                    </el-table-column>
                  </el-table>
                </el-card>
              </div>
            </el-tab-pane>

            <!-- 6. 客户管理视图 -->
            <el-tab-pane label="客户管理" name="customer-management">
              <div class="evaluation-view">
                <el-row :gutter="20" class="stats-row">
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="客户总数" :value="customerStats.totalCount || 256" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="活跃客户" :value="customerStats.activeCount || 198" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="新增客户" :value="customerStats.newCount || 38" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="流失客户" :value="customerStats.lostCount || 5" />
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header><span>客户增长趋势</span></template>
                  <div ref="customerGrowthRef" style="height: 350px"></div>
                </el-card>

                <el-row :gutter="20" style="margin-top: 20px;">
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>客户类型分布</span></template>
                      <div ref="customerTypeDistRef" style="height: 350px"></div>
                    </el-card>
                  </el-col>
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>客户等级分布</span></template>
                      <div ref="customerLevelDistRef" style="height: 350px"></div>
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header><span>主要客户列表</span></template>
                  <el-table :data="customerManagementData.topCustomers || []" stripe>
                    <el-table-column prop="name" label="客户名称" width="250" />
                    <el-table-column prop="type" label="客户类型" width="120" />
                    <el-table-column prop="level" label="客户等级" width="100">
                      <template #default="{ row }">
                        <el-tag :type="getCustomerLevelTag(row.level)">{{ row.level }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="businessVolume" label="业务量(万元)" width="150" sortable />
                    <el-table-column prop="cooperationYears" label="合作年限" width="100" />
                    <el-table-column prop="satisfaction" label="满意度" width="100">
                      <template #default="{ row }">
                        <el-rate v-model="row.satisfaction" disabled />
                      </template>
                    </el-table-column>
                    <el-table-column prop="status" label="状态" width="100">
                      <template #default="{ row }">
                        <el-tag :type="row.status === '活跃' ? 'success' : 'info'">{{ row.status }}</el-tag>
                      </template>
                    </el-table-column>
                  </el-table>
                </el-card>
              </div>
            </el-tab-pane>

            <!-- 7. 营销记录视图 -->
            <el-tab-pane label="营销记录" name="marketing-records">
              <div class="evaluation-view">
                <el-row :gutter="20" class="stats-row">
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="营销活动总数" :value="marketingStats.totalActivities || 45" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="进行中活动" :value="marketingStats.ongoingActivities || 12" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="营销投入" :value="marketingStats.investment || 580" suffix="万元" />
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <el-statistic title="转化率" :value="marketingStats.conversionRate || 23.5" suffix="%" />
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header><span>营销效果趋势</span></template>
                  <div ref="marketingEffectRef" style="height: 350px"></div>
                </el-card>

                <el-row :gutter="20" style="margin-top: 20px;">
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>营销渠道分布</span></template>
                      <div ref="marketingChannelRef" style="height: 350px"></div>
                    </el-card>
                  </el-col>
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>活动类型分布</span></template>
                      <div ref="activityTypeRef" style="height: 350px"></div>
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header>
                    <div class="card-header">
                      <span>营销活动记录</span>
                      <el-button type="primary" size="small">新增活动</el-button>
                    </div>
                  </template>
                  <el-table :data="marketingRecordsData.activities || []" stripe>
                    <el-table-column prop="date" label="活动日期" width="120" />
                    <el-table-column prop="name" label="活动名称" width="200" show-overflow-tooltip />
                    <el-table-column prop="type" label="活动类型" width="120" />
                    <el-table-column prop="channel" label="营销渠道" width="120" />
                    <el-table-column prop="investment" label="投入(万元)" width="120" />
                    <el-table-column prop="leads" label="线索数" width="100" />
                    <el-table-column prop="conversionRate" label="转化率" width="100">
                      <template #default="{ row }">
                        {{ row.conversionRate }}%
                      </template>
                    </el-table-column>
                    <el-table-column prop="status" label="状态" width="100">
                      <template #default="{ row }">
                        <el-tag :type="getMarketingStatusTag(row.status)">{{ row.status }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="150" fixed="right">
                      <template #default="{ row }">
                        <el-button link type="primary" size="small">查看详情</el-button>
                        <el-button link type="primary" size="small">编辑</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </el-card>
              </div>
            </el-tab-pane>

            <!-- 8. 风险预警视图 -->
            <el-tab-pane label="风险预警" name="risk-warning">
              <div class="evaluation-view">
                <el-row :gutter="20" class="stats-row">
                  <el-col :span="6">
                    <el-card class="stat-card" style="background: linear-gradient(135deg, #fee 0%, #fcc 100%);">
                      <el-statistic title="高风险预警" :value="riskWarningStats.highRisk || 3">
                        <template #suffix>
                          <el-tag type="danger" size="large">紧急</el-tag>
                        </template>
                      </el-statistic>
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card" style="background: linear-gradient(135deg, #fef3e7 0%, #fce8b6 100%);">
                      <el-statistic title="中风险预警" :value="riskWarningStats.mediumRisk || 8">
                        <template #suffix>
                          <el-tag type="warning" size="large">关注</el-tag>
                        </template>
                      </el-statistic>
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card" style="background: linear-gradient(135deg, #f0f9ff 0%, #cbebff 100%);">
                      <el-statistic title="低风险预警" :value="riskWarningStats.lowRisk || 15">
                        <template #suffix>
                          <el-tag type="info" size="large">提示</el-tag>
                        </template>
                      </el-statistic>
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card" style="background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);">
                      <el-statistic title="已处置预警" :value="riskWarningStats.resolved || 128">
                        <template #suffix>
                          <el-tag type="success" size="large">完成</el-tag>
                        </template>
                      </el-statistic>
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header><span>预警趋势分析</span></template>
                  <div ref="warningTrendRef" style="height: 350px"></div>
                </el-card>

                <el-row :gutter="20" style="margin-top: 20px;">
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>预警类型分布</span></template>
                      <div ref="warningTypeDistRef" style="height: 350px"></div>
                    </el-card>
                  </el-col>
                  <el-col :span="12">
                    <el-card shadow="hover">
                      <template #header><span>预警处置率</span></template>
                      <div ref="warningResolutionRef" style="height: 350px"></div>
                    </el-card>
                  </el-col>
                </el-row>

                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header>
                    <div class="card-header">
                      <span>风险预警列表</span>
                      <div>
                        <el-select v-model="warningFilter.level" placeholder="风险等级" size="small" style="width: 120px; margin-right: 10px;">
                          <el-option label="全部" value="" />
                          <el-option label="高风险" value="高" />
                          <el-option label="中风险" value="中" />
                          <el-option label="低风险" value="低" />
                        </el-select>
                        <el-select v-model="warningFilter.status" placeholder="处置状态" size="small" style="width: 120px;">
                          <el-option label="全部" value="" />
                          <el-option label="待处置" value="待处置" />
                          <el-option label="处置中" value="处置中" />
                          <el-option label="已完成" value="已完成" />
                        </el-select>
                      </div>
                    </div>
                  </template>
                  <el-table :data="filteredWarnings" stripe>
                    <el-table-column prop="warningId" label="预警编号" width="150" />
                    <el-table-column prop="type" label="预警类型" width="150" />
                    <el-table-column prop="description" label="预警描述" show-overflow-tooltip />
                    <el-table-column prop="level" label="风险等级" width="100">
                      <template #default="{ row }">
                        <el-tag :type="getRiskType(row.level)" effect="dark">{{ row.level }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column prop="occurDate" label="发生时间" width="180" />
                    <el-table-column prop="handler" label="处置人" width="100" />
                    <el-table-column prop="status" label="状态" width="100">
                      <template #default="{ row }">
                        <el-tag :type="getWarningStatusTag(row.status)">{{ row.status }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="150" fixed="right">
                      <template #default="{ row }">
                        <el-button link type="primary" size="small" @click="handleViewWarning(row)">查看</el-button>
                        <el-button link type="primary" size="small" @click="handleDisposeWarning(row)">处置</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </el-card>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  Search, Download, OfficeBuilding, TrendCharts, Warning, Money,
  Trophy, ArrowRight, PieChart, DataLine, ArrowUp, ArrowDown
} from '@element-plus/icons-vue'

const searchKey = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(156)
const detailVisible = ref(false)
const activeTab = ref('basic')
const evaluationView = ref('basic-attr')
const currentEnterprise = ref({})
const financialChartRef = ref(null)
const trendChartRef = ref(null)
const scoreDistChartRef = ref(null)

// 新增：360评价 - 基础属性视图 refs
const equityStructureRef = ref(null)
const subsidiaryDistRef = ref(null)

// 新增：360评价 - 业务行为视图 refs
const businessTypeDistRef = ref(null)
const monthlyBusinessRef = ref(null)
const businessTimeDistRef = ref(null)

// 新增：360评价 - 财务信息视图 refs
const financialTrendRef = ref(null)
const balanceSheetRef = ref(null)
const incomeStatementRef = ref(null)

// 新增：360评价 - 价值贡献视图 refs
const valueContributionTrendRef = ref(null)
const contributionRadarRef = ref(null)

// 新增：360评价 - 交易行为视图 refs
const transactionTrendRef = ref(null)
const counterpartyDistRef = ref(null)
const transactionTypeDistRef = ref(null)

// 新增：360评价 - 客户管理视图 refs
const customerGrowthRef = ref(null)
const customerTypeDistRef = ref(null)
const customerLevelDistRef = ref(null)

// 新增：360评价 - 营销记录视图 refs
const marketingEffectRef = ref(null)
const marketingChannelRef = ref(null)
const activityTypeRef = ref(null)

// 新增：360评价 - 风险预警视图 refs
const warningTrendRef = ref(null)
const warningTypeDistRef = ref(null)
const warningResolutionRef = ref(null)

const filterForm = ref({
  level: null,
  riskLevel: null,
  scoreRange: [0, 100]
})

const statistics = ref({
  total: 156,
  avgScore: 82.5,
  highRisk: 12,
  totalRevenue: '358.6'
})

const defaultDimensions = [
  { name: '资本充足', score: 88, rank: 5 },
  { name: '信用风险', score: 92, rank: 3 },
  { name: '经营状况', score: 85, rank: 7 },
  { name: '合规管理', score: 90, rank: 4 },
  { name: '发展能力', score: 82, rank: 8 },
  { name: '风险控制', score: 87, rank: 6 }
]

const mockIndicators = ref([
  { category: '资本充足', name: '资本充足率', value: '12.5%', target: '10%', status: '达成', trend: 'up' },
  { category: '资本充足', name: '杠杆率', value: '6.8%', target: '6%', status: '达成', trend: 'up' },
  { category: '信用风险', name: '不良贷款率', value: '1.2%', target: '2%', status: '达成', trend: 'up' },
  { category: '信用风险', name: '拨备覆盖率', value: '180%', target: '150%', status: '达成', trend: 'up' },
  { category: '经营状况', name: '资产收益率', value: '1.1%', target: '1%', status: '达成', trend: 'up' },
  { category: '经营状况', name: '成本收入比', value: '32%', target: '35%', status: '达成', trend: 'down' },
  { category: '合规管理', name: '合规检查通过率', value: '98%', target: '95%', status: '达成', trend: 'up' },
  { category: '风险控制', name: '风险预警处置率', value: '95%', target: '90%', status: '达成', trend: 'up' }
])

const enterprises = ref([
  {
    id: 1,
    name: 'XX集团有限公司',
    level: 1,
    revenue: '125,600',
    profit: '8,920',
    profitMargin: 7.1,
    debtRatio: 65.8,
    riskLevel: '低',
    score: 88,
    trend: 'up',
    establishDate: '2005-03-15',
    registeredCapital: '50000万元',
    businessScope: '实业投资、资产管理、进出口贸易',
    dimensions: defaultDimensions
  },
  {
    id: 2,
    name: 'YY科技有限公司',
    level: 2,
    revenue: '45,200',
    profit: '3,560',
    profitMargin: 7.9,
    debtRatio: 58.2,
    riskLevel: '低',
    score: 92,
    trend: 'up',
    establishDate: '2010-08-20',
    registeredCapital: '10000万元',
    businessScope: '软件开发、技术服务',
    dimensions: defaultDimensions.map(d => ({ ...d, score: d.score + 5 }))
  },
  {
    id: 3,
    name: 'ZZ实业股份有限公司',
    level: 2,
    revenue: '32,800',
    profit: '-560',
    profitMargin: -1.7,
    debtRatio: 78.5,
    riskLevel: '中',
    score: 75,
    trend: 'down',
    establishDate: '2008-05-10',
    registeredCapital: '8000万元',
    businessScope: '制造业、销售',
    dimensions: defaultDimensions.map(d => ({ ...d, score: d.score - 10 }))
  },
  {
    id: 4,
    name: 'AA进出口贸易有限公司',
    level: 3,
    revenue: '28,500',
    profit: '1,280',
    profitMargin: 4.5,
    debtRatio: 72.3,
    riskLevel: '中',
    score: 80,
    trend: 'up',
    establishDate: '2012-11-25',
    registeredCapital: '5000万元',
    businessScope: '进出口贸易、国内贸易',
    dimensions: defaultDimensions.map(d => ({ ...d, score: d.score - 5 }))
  },
  {
    id: 5,
    name: 'BB投资有限公司',
    level: 1,
    revenue: '89,500',
    profit: '12,300',
    profitMargin: 13.7,
    debtRatio: 45.2,
    riskLevel: '低',
    score: 95,
    trend: 'up',
    establishDate: '2003-06-18',
    registeredCapital: '30000万元',
    businessScope: '投资管理、资产管理',
    dimensions: defaultDimensions.map(d => ({ ...d, score: d.score + 10 }))
  },
  {
    id: 6,
    name: 'CC物流有限公司',
    level: 3,
    revenue: '18,900',
    profit: '-230',
    profitMargin: -1.2,
    debtRatio: 82.6,
    riskLevel: '高',
    score: 68,
    trend: 'down',
    establishDate: '2015-03-22',
    registeredCapital: '3000万元',
    businessScope: '物流服务、仓储',
    dimensions: defaultDimensions.map(d => ({ ...d, score: d.score - 15 }))
  }
])

const mockAlerts = ref([
  {
    alertId: 'ALT20240115001',
    type: '财务预警',
    description: '资产负债率超过70%，需关注',
    level: '中',
    date: '2024-01-15 10:30:00'
  },
  {
    alertId: 'ALT20240115002',
    type: '经营预警',
    description: '净利润为负，经营状况不佳',
    level: '高',
    date: '2024-01-14 09:15:00'
  }
])

// ===== 360评价体系数据 =====

// 1. 基础属性数据
const basicAttrStats = ref({
  totalTransactions: 1258,
  responseRate: 96.8,
  complianceRate: 98.5,
  satisfaction: 4.7
})

const orgTreeData = ref([
  {
    name: 'XX集团有限公司',
    children: [
      {
        name: '财务部',
        children: [
          { name: '会计核算组' },
          { name: '资金管理组' },
          { name: '预算管理组' }
        ]
      },
      {
        name: '业务部',
        children: [
          { name: '对公业务组' },
          { name: '零售业务组' },
          { name: '国际业务组' }
        ]
      },
      {
        name: '风险管理部',
        children: [
          { name: '信用风险组' },
          { name: '市场风险组' },
          { name: '操作风险组' }
        ]
      }
    ]
  }
])

// 2. 业务行为数据
const businessBehaviorData = ref({
  recentTransactions: [
    { date: '2024-01-18', type: '贷款发放', amount: '5,000', counterparty: 'YY科技有限公司', status: '完成' },
    { date: '2024-01-17', type: '存款业务', amount: '2,500', counterparty: 'ZZ实业股份', status: '完成' },
    { date: '2024-01-16', type: '票据贴现', amount: '1,200', counterparty: 'AA进出口贸易', status: '处理中' },
    { date: '2024-01-15', type: '保理业务', amount: '3,800', counterparty: 'BB投资有限公司', status: '完成' },
    { date: '2024-01-14', type: '信用证开立', amount: '6,500', counterparty: 'CC物流有限公司', status: '完成' }
  ]
})

// 3. 财务信息数据
const financialInfo = ref({
  totalAssets: 125600,
  netAssets: 42800,
  revenue: 35600,
  profit: 5280,
  keyIndicators: [
    { indicator: '资产收益率', value: '4.2%', industryAvg: '3.8%', ranking: 'Top 15%', trend: '上升' },
    { indicator: '净资产收益率', value: '12.3%', industryAvg: '10.5%', ranking: 'Top 20%', trend: '上升' },
    { indicator: '资产负债率', value: '65.9%', industryAvg: '68.2%', ranking: 'Top 30%', trend: '下降' },
    { indicator: '流动比率', value: '1.85', industryAvg: '1.65', ranking: 'Top 25%', trend: '上升' },
    { indicator: '速动比率', value: '1.25', industryAvg: '1.12', ranking: 'Top 28%', trend: '稳定' },
    { indicator: '毛利率', value: '28.5%', industryAvg: '25.8%', ranking: 'Top 22%', trend: '上升' },
    { indicator: '净利率', value: '14.8%', industryAvg: '12.2%', ranking: 'Top 18%', trend: '上升' },
    { indicator: '收入增长率', value: '15.6%', industryAvg: '11.2%', ranking: 'Top 15%', trend: '上升' }
  ]
})

// 4. 价值贡献数据
const valueContributionData = ref({
  rankings: [
    { name: '经济贡献', value: 85 },
    { name: '业务贡献', value: 92 },
    { name: '创新贡献', value: 78 },
    { name: '社会贡献', value: 88 },
    { name: '品牌贡献', value: 75 },
    { name: '战略贡献', value: 82 }
  ]
})

// 5. 交易行为数据
const transactionStats = ref({
  totalCount: 3580,
  totalAmount: 125.8,
  avgAmount: 351.5,
  abnormalRate: 0.8
})

const transactionBehaviorData = ref({
  largeTransactions: [
    { date: '2024-01-18', counterparty: 'YY科技有限公司', type: '大额贷款', amount: '15,000', purpose: '项目融资', riskLevel: '低' },
    { date: '2024-01-16', counterparty: 'ZZ实业股份', type: '大额转账', amount: '8,500', purpose: '设备采购', riskLevel: '中' },
    { date: '2024-01-14', counterparty: 'BB投资公司', type: '投资理财', amount: '25,000', purpose: '资金增值', riskLevel: '中' },
    { date: '2024-01-12', counterparty: 'AA进出口', type: '信用证开立', amount: '12,000', purpose: '国际贸易', riskLevel: '低' },
    { date: '2024-01-10', counterparty: 'CC物流公司', type: '保理业务', amount: '6,800', purpose: '应收账款', riskLevel: '低' }
  ]
})

// 6. 客户管理数据
const customerStats = ref({
  totalCount: 256,
  activeCount: 198,
  newCount: 38,
  lostCount: 5
})

const customerManagementData = ref({
  topCustomers: [
    { name: 'YY科技有限公司', type: '企业客户', level: 'VIP', businessVolume: '15,600', cooperationYears: 5, satisfaction: 5, status: '活跃' },
    { name: 'ZZ实业股份', type: '企业客户', level: '重要', businessVolume: '12,800', cooperationYears: 3, satisfaction: 4.5, status: '活跃' },
    { name: 'AA进出口贸易', type: '企业客户', level: '普通', businessVolume: '8,500', cooperationYears: 2, satisfaction: 4, status: '活跃' },
    { name: 'BB投资', type: '机构客户', level: 'VIP', businessVolume: '22,000', cooperationYears: 6, satisfaction: 5, status: '活跃' },
    { name: 'CC物流', type: '企业客户', level: '重要', businessVolume: '6,200', cooperationYears: 1, satisfaction: 3.5, status: '休眠' }
  ]
})

// 7. 营销记录数据
const marketingStats = ref({
  totalActivities: 45,
  ongoingActivities: 12,
  investment: 580,
  conversionRate: 23.5
})

const marketingRecordsData = ref({
  activities: [
    { date: '2024-01-18', name: '春节客户回馈活动', type: '客户维系', channel: '线下活动', investment: '80', leads: 256, conversionRate: 18.5, status: '进行中' },
    { date: '2024-01-15', name: '新产品推广', type: '产品推广', channel: '数字营销', investment: '50', leads: 180, conversionRate: 25.3, status: '进行中' },
    { date: '2024-01-12', name: 'VIP客户沙龙', type: '客户维系', channel: '线下活动', investment: '120', leads: 85, conversionRate: 45.2, status: '已完成' },
    { date: '2024-01-10', name: '行业研讨会', type: '品牌建设', channel: '线下活动', investment: '60', leads: 120, conversionRate: 15.8, status: '进行中' },
    { date: '2024-01-08', name: '线上直播推广', type: '产品推广', channel: '数字营销', investment: '30', leads: 320, conversionRate: 12.5, status: '已完成' }
  ]
})

// 8. 风险预警数据
const riskWarningStats = ref({
  highRisk: 3,
  mediumRisk: 8,
  lowRisk: 15,
  resolved: 128
})

const warningFilter = ref({
  level: '',
  status: ''
})

const riskWarnings = ref([
  { warningId: 'RISK2024011801', type: '流动性风险', description: '未来7日内大额支出预警，资金缺口5000万', level: '高', occurDate: '2024-01-18 09:30', handler: '张经理', status: '处置中' },
  { warningId: 'RISK2024011702', type: '信用风险', description: 'YY公司信用评级下调，需关注贷款风险', level: '中', occurDate: '2024-01-17 14:20', handler: '李主管', status: '待处置' },
  { warningId: 'RISK2024011603', type: '合规风险', description: 'AA公司业务合规检查发现3项问题', level: '中', occurDate: '2024-01-16 11:15', handler: '王总监', status: '处置中' },
  { warningId: 'RISK2024011504', type: '市场风险', description: '利率上行预期强烈，债券组合存在估值压力', level: '高', occurDate: '2024-01-15 16:45', handler: '赵经理', status: '处置中' },
  { warningId: 'RISK2024011405', type: '操作风险', description: '系统运行异常，交易延迟增加', level: '低', occurDate: '2024-01-14 10:20', handler: '刘工程师', status: '已完成' },
  { warningId: 'RISK2024011306', type: '流动性风险', description: '存款流失率上升，需加强客户维系', level: '中', occurDate: '2024-01-13 13:50', handler: '陈经理', status: '待处置' },
  { warningId: 'RISK2024011207', type: '信用风险', description: 'BB公司贷款逾期，已启动催收程序', level: '高', occurDate: '2024-01-12 09:25', handler: '周主管', status: '处置中' },
  { warningId: 'RISK2024011108', type: '合规风险', description: '监管检查发现问题，需限期整改', level: '高', occurDate: '2024-01-11 15:30', handler: '吴总监', status: '处置中' }
])

const filteredWarnings = computed(() => {
  let result = [...riskWarnings.value]
  if (warningFilter.value.level) {
    result = result.filter(item => item.level === warningFilter.value.level)
  }
  if (warningFilter.value.status) {
    result = result.filter(item => item.status === warningFilter.value.status)
  }
  return result
})

// 最佳企业TOP5
const topEnterprises = computed(() => {
  return [...enterprises.value]
    .sort((a, b) => b.score - a.score)
    .slice(0, 5)
})

// 最差企业TOP5
const bottomEnterprises = computed(() => {
  return [...enterprises.value]
    .sort((a, b) => a.score - b.score)
    .slice(0, 5)
})

const filteredEnterprises = computed(() => {
  let result = [...enterprises.value]

  if (searchKey.value) {
    result = result.filter(item =>
      item.name.toLowerCase().includes(searchKey.value.toLowerCase())
    )
  }

  if (filterForm.value.level) {
    result = result.filter(item => item.level === filterForm.value.level)
  }

  if (filterForm.value.riskLevel) {
    result = result.filter(item => item.riskLevel === filterForm.value.riskLevel)
  }

  if (filterForm.value.scoreRange) {
    const [min, max] = filterForm.value.scoreRange
    result = result.filter(item => item.score >= min && item.score <= max)
  }

  return result
})

const getLevelColor = (level) => {
  const colorMap = {
    1: 'primary',
    2: 'success',
    3: 'warning',
    4: 'info'
  }
  return colorMap[level] || 'info'
}

const getDebtRatioColor = (ratio) => {
  if (ratio >= 70) return '#f56c6c'
  if (ratio >= 50) return '#e6a23c'
  return '#67c23a'
}

const getRiskColor = (level) => {
  const colorMap = {
    '高': 'danger',
    '中': 'warning',
    '低': 'success'
  }
  return colorMap[level] || 'info'
}

const getRiskType = (level) => {
  const typeMap = {
    '高': 'danger',
    '中': 'warning',
    '低': 'success'
  }
  return typeMap[level] || 'info'
}

const getScoreColor = (score) => {
  if (score >= 90) return '#67c23a'
  if (score >= 80) return '#409eff'
  if (score >= 70) return '#e6a23c'
  return '#f56c6c'
}

const getProfitClass = (profit) => {
  const num = parseFloat(profit.replace(/,/g, ''))
  return num >= 0 ? 'profit-positive' : 'profit-negative'
}

// 新增：360评价辅助函数
const getCustomerLevelTag = (level) => {
  const tags = { 'VIP': 'danger', '重要': 'warning', '普通': 'info' }
  return tags[level] || 'info'
}

const getMarketingStatusTag = (status) => {
  const tags = { '进行中': 'warning', '已完成': 'success', '计划中': 'info' }
  return tags[status] || 'info'
}

const getWarningStatusTag = (status) => {
  const tags = { '待处置': 'danger', '处置中': 'warning', '已完成': 'success' }
  return tags[status] || 'info'
}

const getContributionColor = (value) => {
  if (value >= 90) return '#67c23a'
  if (value >= 80) return '#409eff'
  if (value >= 70) return '#e6a23c'
  return '#f56c6c'
}

const handleViewWarning = (row) => {
  ElMessage.info(`查看预警详情: ${row.warningId}`)
}

const handleDisposeWarning = (row) => {
  ElMessage.success(`开始处置预警: ${row.warningId}`)
}

const handleSearch = () => {
  ElMessage.success('搜索完成')
}

const handleFilter = () => {
  ElMessage.success('筛选完成')
}

const handleReset = () => {
  filterForm.value = {
    level: null,
    riskLevel: null,
    scoreRange: [0, 100]
  }
  ElMessage.info('筛选条件已重置')
}

const handleExport = () => {
  ElMessage.success('正在导出数据...')
}

const handleViewDetail = (row) => {
  currentEnterprise.value = row
  detailVisible.value = true
  activeTab.value = 'basic'
  nextTick(() => {
    initFinancialChart()
  })
}

const handleAnalyze = (row) => {
  ElMessage.info(`开始深度分析: ${row.name}`)
}

const initFinancialChart = () => {
  if (!financialChartRef.value) return

  const chart = echarts.init(financialChartRef.value)
  const option = {
    title: {
      text: '财务指标趋势'
    },
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['营业收入', '净利润', '资产负债率']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['Q1', 'Q2', 'Q3', 'Q4']
    },
    yAxis: [
      {
        type: 'value',
        name: '金额(万元)'
      },
      {
        type: 'value',
        name: '比率(%)'
      }
    ],
    series: [
      {
        name: '营业收入',
        type: 'line',
        data: [28000, 31000, 32500, 34000],
        smooth: true
      },
      {
        name: '净利润',
        type: 'line',
        data: [1800, 2100, 2300, 2560],
        smooth: true
      },
      {
        name: '资产负债率',
        type: 'line',
        yAxisIndex: 1,
        data: [72, 70, 69, 68],
        smooth: true
      }
    ]
  }
  chart.setOption(option)

  window.addEventListener('resize', () => {
    chart.resize()
  })
}

const initTrendChart = () => {
  if (!trendChartRef.value) return

  const chart = echarts.init(trendChartRef.value)
  const option = {
    title: {
      text: '企业评分趋势对比'
    },
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['平均评分', '最佳企业', '关注企业']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['2023-07', '2023-08', '2023-09', '2023-10', '2023-11', '2023-12', '2024-01']
    },
    yAxis: {
      type: 'value',
      name: '评分',
      min: 60,
      max: 100
    },
    series: [
      {
        name: '平均评分',
        type: 'line',
        data: [80, 81, 81.5, 82, 82.3, 82.5, 82.5],
        smooth: true,
        lineStyle: { width: 3 }
      },
      {
        name: '最佳企业',
        type: 'line',
        data: [88, 90, 91, 92, 93, 94, 95],
        smooth: true,
        lineStyle: { type: 'dashed' }
      },
      {
        name: '关注企业',
        type: 'line',
        data: [72, 71, 70, 69, 69, 68, 68],
        smooth: true,
        lineStyle: { type: 'dashed' }
      }
    ]
  }
  chart.setOption(option)

  window.addEventListener('resize', () => {
    chart.resize()
  })
}

const initScoreDistChart = () => {
  if (!scoreDistChartRef.value) return

  const chart = echarts.init(scoreDistChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}家 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        name: '评分分布',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}\n{c}家'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        data: [
          { value: 45, name: '90-100分 (优秀)', itemStyle: { color: '#67c23a' } },
          { value: 68, name: '80-89分 (良好)', itemStyle: { color: '#409eff' } },
          { value: 31, name: '70-79分 (中等)', itemStyle: { color: '#e6a23c' } },
          { value: 12, name: '60-69分 (较差)', itemStyle: { color: '#f56c6c' } }
        ]
      }
    ]
  }
  chart.setOption(option)

  window.addEventListener('resize', () => {
    chart.resize()
  })
}

watch(activeTab, (newVal) => {
  if (newVal === 'evaluation') {
    nextTick(() => {
      initTrendChart()
      initEquityStructureChart()
      initBusinessTypeDistChart()
      initFinancialTrendChart()
      initValueContributionTrendChart()
      initTransactionTrendChart()
      initCustomerGrowthChart()
      initMarketingEffectChart()
      initWarningTrendChart()
    })
  }
})

// 新增：360评价图表初始化函数

// 1. 基础属性 - 股权结构图
const initEquityStructureChart = () => {
  if (!equityStructureRef.value) return
  const chart = echarts.init(equityStructureRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 45, name: '集团总部' },
        { value: 25, name: '机构投资者' },
        { value: 20, name: '管理层持股' },
        { value: 10, name: '公众股东' }
      ]
    }]
  })
}

// 2. 基础属性 - 子公司分布
const initSubsidiaryDistChart = () => {
  if (!subsidiaryDistRef.value) return
  const chart = echarts.init(subsidiaryDistRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['华东', '华北', '华南', '华中', '西南', '西北', '东北'] },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: [45, 32, 38, 25, 18, 12, 8],
      itemStyle: { color: '#409eff' }
    }]
  })
}

// 3. 业务行为 - 业务类型分布
const initBusinessTypeDistChart = () => {
  if (!businessTypeDistRef.value) return
  const chart = echarts.init(businessTypeDistRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'value' },
    yAxis: {
      type: 'category',
      data: ['贷款业务', '存款业务', '票据业务', '保理业务', '信用证', '投资理财']
    },
    series: [{
      type: 'bar',
      data: [45000, 32000, 18500, 12000, 8500, 25000],
      itemStyle: {
        color: (params) => {
          const colors = ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272']
          return colors[params.dataIndex]
        }
      }
    }]
  })
}

// 3. 业务行为 - 月度业务量
const initMonthlyBusinessChart = () => {
  if (!monthlyBusinessRef.value) return
  const chart = echarts.init(monthlyBusinessRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'] },
    yAxis: { type: 'value' },
    series: [{
      name: '业务量',
      type: 'line',
      smooth: true,
      data: [850, 920, 1050, 1150, 1080, 1200, 1350, 1280, 1420, 1550, 1480, 1650],
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(84, 112, 198, 0.5)' }, { offset: 1, color: 'rgba(84, 112, 198, 0.1)' }]) }
    }]
  })
}

// 3. 业务行为 - 业务时段分布
const initBusinessTimeDistChart = () => {
  if (!businessTimeDistRef.value) return
  const chart = echarts.init(businessTimeDistRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['0-4时', '4-8时', '8-12时', '12-16时', '16-20时', '20-24时'] },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: [25, 45, 280, 350, 320, 120],
      itemStyle: { color: '#91cc75' }
    }]
  })
}

// 4. 财务信息 - 财务趋势
const initFinancialTrendChart = () => {
  if (!financialTrendRef.value) return
  const chart = echarts.init(financialTrendRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    xAxis: { type: 'category', data: ['Q1', 'Q2', 'Q3', 'Q4'] },
    yAxis: [
      { type: 'value', name: '金额(万元)' },
      { type: 'value', name: '比率(%)' }
    ],
    series: [
      { name: '营业收入', type: 'line', data: [28000, 31000, 32500, 35600], smooth: true },
      { name: '净利润', type: 'line', data: [3800, 4200, 4800, 5280], smooth: true },
      { name: '资产负债率', type: 'line', yAxisIndex: 1, data: [72, 70, 68, 65.9], smooth: true }
    ]
  })
}

// 4. 财务信息 - 资产负债表
const initBalanceSheetChart = () => {
  if (!balanceSheetRef.value) return
  const chart = echarts.init(balanceSheetRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: [
        { value: 45000, name: '流动资产' },
        { value: 35600, name: '固定资产' },
        { value: 25000, name: '无形资产' },
        { value: 20000, name: '其他资产' }
      ]
    }]
  })
}

// 4. 财务信息 - 利润表
const initIncomeStatementChart = () => {
  if (!incomeStatementRef.value) return
  const chart = echarts.init(incomeStatementRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: ['营业收入', '营业成本', '营业利润', '净利润'] },
    series: [{
      type: 'bar',
      data: [35600, 25000, 8500, 5280],
      itemStyle: {
        color: (params) => ['#67c23a', '#f56c6c', '#409eff', '#91cc75'][params.dataIndex]
      }
    }]
  })
}

// 5. 价值贡献 - 趋势图
const initValueContributionTrendChart = () => {
  if (!valueContributionTrendRef.value) return
  const chart = echarts.init(valueContributionTrendRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    xAxis: { type: 'category', data: ['2020', '2021', '2022', '2023', '2024'] },
    yAxis: { type: 'value' },
    series: [
      { name: '经济贡献', type: 'line', data: [6.2, 7.5, 9.8, 11.2, 12.6], smooth: true },
      { name: '业务贡献', type: 'line', data: [8.5, 10.2, 12.5, 15.8, 18.5], smooth: true },
      { name: '创新贡献', type: 'line', data: [2.5, 3.2, 4.5, 5.8, 7.2], smooth: true }
    ]
  })
}

// 5. 价值贡献 - 雷达图
const initContributionRadarChart = () => {
  if (!contributionRadarRef.value) return
  const chart = echarts.init(contributionRadarRef.value)
  chart.setOption({
    tooltip: {},
    radar: {
      indicator: [
        { name: '经济贡献', max: 100 },
        { name: '业务贡献', max: 100 },
        { name: '创新贡献', max: 100 },
        { name: '社会贡献', max: 100 },
        { name: '品牌贡献', max: 100 },
        { name: '战略贡献', max: 100 }
      ]
    },
    series: [{
      type: 'radar',
      data: [{ value: [85, 92, 78, 88, 75, 82], name: '贡献度' }]
    }]
  })
}

// 6. 交易行为 - 趋势图
const initTransactionTrendChart = () => {
  if (!transactionTrendRef.value) return
  const chart = echarts.init(transactionTrendRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: [
      { type: 'value', name: '金额(亿元)' },
      { type: 'value', name: '次数' }
    ],
    series: [
      { name: '交易金额', type: 'bar', data: [8.5, 9.2, 10.8, 11.5, 12.2, 13.8] },
      { name: '交易次数', type: 'line', yAxisIndex: 1, data: [480, 520, 580, 620, 650, 730] }
    ]
  })
}

// 6. 交易行为 - 交易对手分布
const initCounterpartyDistChart = () => {
  if (!counterpartyDistRef.value) return
  const chart = echarts.init(counterpartyDistRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 45, name: 'YY科技' },
        { value: 25, name: 'ZZ实业' },
        { value: 20, name: 'AA进出口' },
        { value: 10, name: '其他' }
      ]
    }]
  })
}

// 6. 交易行为 - 交易类型分布
const initTransactionTypeDistChart = () => {
  if (!transactionTypeDistRef.value) return
  const chart = echarts.init(transactionTypeDistRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 35, name: '贷款业务' },
        { value: 28, name: '存款业务' },
        { value: 18, name: '票据业务' },
        { value: 12, name: '保理业务' },
        { value: 7, name: '其他' }
      ]
    }]
  })
}

// 7. 客户管理 - 增长趋势
const initCustomerGrowthChart = () => {
  if (!customerGrowthRef.value) return
  const chart = echarts.init(customerGrowthRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'] },
    yAxis: { type: 'value' },
    series: [
      { name: '新增客户', type: 'bar', data: [8, 12, 15, 10, 18, 14, 20, 16, 22, 18, 25, 20], stack: 'total' },
      { name: '流失客户', type: 'bar', data: [2, 1, 3, 2, 1, 2, 3, 1, 2, 1, 3, 2], stack: 'total', itemStyle: { color: '#f56c6c' } },
      { name: '客户总数', type: 'line', data: [180, 191, 203, 211, 228, 240, 257, 272, 292, 309, 331, 349] }
    ]
  })
}

// 7. 客户管理 - 客户类型分布
const initCustomerTypeDistChart = () => {
  if (!customerTypeDistRef.value) return
  const chart = echarts.init(customerTypeDistRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 125, name: '企业客户' },
        { value: 58, name: '个人客户' },
        { value: 45, name: '机构客户' },
        { value: 28, name: '其他' }
      ]
    }]
  })
}

// 7. 客户管理 - 客户等级分布
const initCustomerLevelDistChart = () => {
  if (!customerLevelDistRef.value) return
  const chart = echarts.init(customerLevelDistRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: ['VIP', '重要', '普通', '潜在'] },
    series: [{
      type: 'bar',
      data: [65, 85, 95, 35],
      itemStyle: {
        color: (params) => ['#f56c6c', '#e6a23c', '#409eff', '#909399'][params.dataIndex]
      }
    }]
  })
}

// 8. 营销记录 - 营销效果
const initMarketingEffectChart = () => {
  if (!marketingEffectRef.value) return
  const chart = echarts.init(marketingEffectRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: [
      { type: 'value', name: '投入(万元)' },
      { type: 'value', name: '转化率(%)' }
    ],
    series: [
      { name: '营销投入', type: 'bar', data: [45, 52, 68, 75, 88, 95] },
      { name: '转化率', type: 'line', yAxisIndex: 1, data: [18.5, 20.2, 22.8, 21.5, 24.2, 26.5] }
    ]
  })
}

// 8. 营销记录 - 营销渠道分布
const initMarketingChannelChart = () => {
  if (!marketingChannelRef.value) return
  const chart = echarts.init(marketingChannelRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 35, name: '数字营销' },
        { value: 28, name: '线下活动' },
        { value: 22, name: '客户推荐' },
        { value: 15, name: '电话营销' }
      ]
    }]
  })
}

// 8. 营销记录 - 活动类型分布
const initActivityTypeChart = () => {
  if (!activityTypeRef.value) return
  const chart = echarts.init(activityTypeRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: ['客户维系', '产品推广', '品牌建设', '市场调研'] },
    series: [{
      type: 'bar',
      data: [18, 15, 8, 4],
      itemStyle: {
        color: (params) => ['#67c23a', '#409eff', '#e6a23c', '#909399'][params.dataIndex]
      }
    }]
  })
}

// 9. 风险预警 - 预警趋势
const initWarningTrendChart = () => {
  if (!warningTrendRef.value) return
  const chart = echarts.init(warningTrendRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value' },
    series: [
      { name: '高风险', type: 'line', data: [5, 4, 6, 4, 3, 3], itemStyle: { color: '#f56c6c' } },
      { name: '中风险', type: 'line', data: [12, 10, 11, 9, 8, 8], itemStyle: { color: '#e6a23c' } },
      { name: '低风险', type: 'line', data: [20, 18, 16, 17, 15, 15], itemStyle: { color: '#409eff' } }
    ]
  })
}

// 9. 风险预警 - 预警类型分布
const initWarningTypeDistChart = () => {
  if (!warningTypeDistRef.value) return
  const chart = echarts.init(warningTypeDistRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 8, name: '流动性风险' },
        { value: 12, name: '信用风险' },
        { value: 6, name: '市场风险' },
        { value: 10, name: '操作风险' },
        { value: 15, name: '合规风险' }
      ]
    }]
  })
}

// 9. 风险预警 - 预警处置率
const initWarningResolutionChart = () => {
  if (!warningResolutionRef.value) return
  const chart = echarts.init(warningResolutionRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '处置率(%)', max: 100 },
    series: [{
      name: '预警处置率',
      type: 'line',
      data: [85, 88, 92, 90, 94, 95],
      markLine: { data: [{ yAxis: 90, label: { formatter: '目标: 90%' } }] },
      itemStyle: { color: '#67c23a' }
    }]
  })
}

// ==================== 财务预警检测功能 ====================

// 导入财务预警规则
import { financialAlertRules } from '@/config/alertRules.js'

/**
 * 检测财务预警
 * @param {Object} financialData - 财务数据
 * @returns {Array} 触发的预警列表
 */
const detectFinancialAlerts = (financialData) => {
  const warnings = []
  let warningId = 1

  // 遍历所有29项财务预警规则
  for (const [ruleKey, rule] of Object.entries(financialAlertRules)) {
    const triggered = checkFinancialRule(rule, financialData)
    if (triggered) {
      warnings.push({
        id: `warning-${Date.now()}-${warningId++}`,
        ruleCode: rule.code,
        title: rule.name,
        description: generateWarningDescription(rule, financialData),
        severity: rule.alertLevel,
        detectTime: new Date().toLocaleString('zh-CN'),
        ruleKey: ruleKey
      })
    }
  }
  return warnings
}

/**
 * 检查单个财务规则是否触发
 */
const checkFinancialRule = (rule, data) => {
  const conditions = rule.conditions || {}
  const current = data.currentYear || {}
  const lastYear = data.lastYear || {}
  const quarters = data.quarters || []

  switch (rule.code) {
    case 'F001':
      return checkConsecutiveDecline(quarters, conditions)
    case 'F002':
      return checkCreditImpairment(current, lastYear, conditions)
    case 'F003':
      return checkSalesGrowthMarginDecline(current, lastYear, conditions)
    case 'F004':
      return checkSalesGrowthCashFlowNegative(current, lastYear, conditions)
    case 'F005':
      return checkRevenueGrowthARIncrease(current, lastYear, conditions)
    case 'F006':
      return checkARTurnoverDecline(quarters, conditions)
    case 'F007':
      return checkInventoryTurnoverDecline(quarters, conditions)
    case 'F008':
      return checkGrossMarginDecline(quarters, conditions)
    case 'F009':
      return checkPeriodExpenseIncrease(current, lastYear, conditions)
    case 'F010':
      return checkDebtRatioIncrease(quarters, conditions)
    case 'F011':
      return checkLiquidityRatioLow(current, conditions)
    case 'F012':
      return checkOperatingCashFlowNegative(quarters, conditions)
    case 'F013':
      return checkInvestingCashFlowAbnormal(current, lastYear, conditions)
    case 'F014':
      return checkFinancingCashFlowMismatch(current, conditions)
    case 'F015':
      return checkProfitCashFlowDivergence(current, conditions)
    case 'F016':
      return checkOtherReceivablesAbnormal(current, lastYear, conditions)
    case 'F017':
      return checkPrepaymentsAbnormal(current, lastYear, conditions)
    case 'F018':
      return checkFixedAssetAbnormal(current, lastYear, conditions)
    case 'F019':
      return checkIntangibleAssetAbnormal(current, lastYear, conditions)
    case 'F020':
      return checkGoodwillImpairment(current, conditions)
    case 'F021':
      return checkShortTermBorrowingIncrease(current, lastYear, conditions)
    case 'F022':
      return checkDueWithinOneYearIncrease(current, lastYear, conditions)
    case 'F023':
      return checkContingenciesIncrease(current, lastYear, conditions)
    case 'F024':
      return checkRelatedTransactionAbnormal(current, lastYear, conditions)
    case 'F025':
      return checkExternalGuaranteeHigh(current, conditions)
    case 'F026':
      return checkRetainedEarningsNegative(quarters, conditions)
    case 'F027':
      return checkTaxAbnormal(current, lastYear, conditions)
    case 'F028':
      return checkFinanceExpenseMismatch(current, conditions)
    case 'F029':
      return checkRevenueDecline(current, lastYear, conditions)
    default:
      return false
  }
}

// 29项具体规则检查函数（精简版）
const checkConsecutiveDecline = (quarters, cond) => {
  if (!quarters || quarters.length < (cond.consecutiveQuarters || 3)) return false
  let count = 0
  for (let i = 0; i < quarters.length - 1; i++) {
    const salesDown = quarters[i].revenue < quarters[i + 1].revenue * (1 - cond.salesDeclineRate / 100)
    const profitDown = quarters[i].netProfit < quarters[i + 1].netProfit * (1 - cond.profitDeclineRate / 100)
    if (salesDown && profitDown) count++
  }
  return count >= (cond.consecutiveQuarters || 3)
}

const checkCreditImpairment = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const impairment = current.creditImpairment || 0
  return (impairment / (current.revenue || 1)) * 100 >= cond.impairmentRatio
}

const checkSalesGrowthMarginDecline = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const salesGrowth = ((current.revenue - lastYear.revenue) / lastYear.revenue) * 100
  const marginDown = (lastYear.profitMargin || 0) - (current.profitMargin || 0)
  return salesGrowth >= cond.salesGrowthRate && marginDown >= cond.marginDeclineRate
}

const checkSalesGrowthCashFlowNegative = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const salesGrowth = ((current.revenue - lastYear.revenue) / lastYear.revenue) * 100
  return salesGrowth >= cond.salesGrowthRate && (current.operatingCashFlow || 0) < 0
}

const checkRevenueGrowthARIncrease = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const revenueGrowth = ((current.revenue - lastYear.revenue) / lastYear.revenue) * 100
  const arGrowth = ((current.accountsReceivable || 0) - (lastYear.accountsReceivable || 0)) / (lastYear.accountsReceivable || 1) * 100
  return revenueGrowth >= cond.revenueGrowthRate && arGrowth >= cond.arGrowthRate
}

const checkARTurnoverDecline = (quarters, cond) => {
  if (!quarters || quarters.length < (cond.consecutiveQuarters || 3)) return false
  let count = 0
  for (let i = 0; i < quarters.length - 1; i++) {
    if ((quarters[i].arTurnover || 0) < (quarters[i + 1].arTurnover || 0)) count++
  }
  return count >= (cond.consecutiveQuarters || 3)
}

const checkInventoryTurnoverDecline = (quarters, cond) => {
  if (!quarters || quarters.length < (cond.consecutiveQuarters || 3)) return false
  let count = 0
  for (let i = 0; i < quarters.length - 1; i++) {
    if ((quarters[i].inventoryTurnover || 0) < (quarters[i + 1].inventoryTurnover || 0)) count++
  }
  return count >= (cond.consecutiveQuarters || 3)
}

const checkGrossMarginDecline = (quarters, cond) => {
  if (!quarters || quarters.length < 1) return false
  return quarters[0].grossMargin < 0 || quarters[0].grossMargin < cond.minGrossMargin
}

const checkPeriodExpenseIncrease = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const currentRatio = ((current.periodExpense || 0) / current.revenue) * 100
  const lastRatio = ((lastYear.periodExpense || 0) / lastYear.revenue) * 100
  return (currentRatio - lastRatio) >= cond.increaseRate
}

const checkDebtRatioIncrease = (quarters, cond) => {
  if (!quarters || quarters.length < (cond.consecutiveQuarters || 3)) return false
  let count = 0
  for (let i = 0; i < quarters.length - 1; i++) {
    if (quarters[i].debtRatio > quarters[i + 1].debtRatio && quarters[i].debtRatio >= cond.warningThreshold) count++
  }
  return count >= (cond.consecutiveQuarters || 3)
}

const checkLiquidityRatioLow = (current, cond) => {
  if (!current) return false
  return (current.currentRatio || 0) < cond.minCurrentRatio || (current.quickRatio || 0) < cond.minQuickRatio
}

const checkOperatingCashFlowNegative = (quarters, cond) => {
  if (!quarters || quarters.length < (cond.consecutivePeriods || 3)) return false
  let count = 0
  for (const q of quarters) {
    if ((q.operatingCashFlow || 0) < 0) count++
  }
  return count >= (cond.consecutivePeriods || 3)
}

const checkInvestingCashFlowAbnormal = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const currentInvesting = Math.abs(current.investingCashFlow || 0)
  const lastInvesting = Math.abs(lastYear.investingCashFlow || 0)
  return lastInvesting > 0 && (currentInvesting / lastInvesting) >= (1 + cond.growthRate / 100)
}

const checkFinancingCashFlowMismatch = (current, cond) => {
  if (!current) return false
  const financingCashFlow = current.financingCashFlow || 0
  const debtChange = (current.totalDebt || 0) - (current.lastYearDebt || 0)
  return Math.sign(financingCashFlow) !== Math.sign(debtChange)
}

const checkProfitCashFlowDivergence = (current, cond) => {
  if (!current) return false
  const netProfit = current.netProfit || 0
  const operatingCashFlow = current.operatingCashFlow || 0
  return (netProfit > 0 && operatingCashFlow < 0) ||
    (netProfit > 0 && Math.abs(netProfit - operatingCashFlow) / netProfit > cond.divergenceRatio)
}

const checkOtherReceivablesAbnormal = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const currentOR = current.otherReceivables || 0
  const lastOR = lastYear.otherReceivables || 0
  return lastOR > 0 && (currentOR - lastOR) / lastYear.revenue > cond.growthRatio
}

const checkPrepaymentsAbnormal = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const currentPre = current.prepayments || 0
  const lastPre = lastYear.prepayments || 0
  return lastPre > 0 && (currentPre - lastPre) / lastPre > cond.growthRate
}

const checkFixedAssetAbnormal = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const assetGrowth = ((current.fixedAssets || 0) - (lastYear.fixedAssets || 0)) / (lastYear.fixedAssets || 1) * 100
  const revenueGrowth = ((current.revenue || 0) - (lastYear.revenue || 0)) / (lastYear.revenue || 1) * 100
  return assetGrowth >= cond.assetGrowthRate && revenueGrowth < cond.matchRevenueGrowthRate
}

const checkIntangibleAssetAbnormal = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const currentIA = current.intangibleAssets || 0
  const lastIA = lastYear.intangibleAssets || 0
  const totalAssets = current.totalAssets || 1
  return lastIA > 0 && (currentIA - lastIA) / lastIA > cond.growthRate && currentIA / totalAssets > cond.maxRatio
}

const checkGoodwillImpairment = (current, cond) => {
  if (!current) return false
  const goodwill = current.goodwill || 0
  const netAssets = current.netAssets || 1
  const impairment = current.goodwillImpairment || 0
  return goodwill / netAssets > cond.maxGoodwillRatio || impairment > 0
}

const checkShortTermBorrowingIncrease = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const currentST = current.shortTermBorrowing || 0
  const lastST = lastYear.shortTermBorrowing || 0
  const workingCapital = current.workingCapital || 1
  return lastST > 0 && (currentST - lastST) / lastST > cond.growthRate && currentST / workingCapital > cond.maxToWorkingCapitalRatio
}

const checkDueWithinOneYearIncrease = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const currentDue = current.dueWithinOneYear || 0
  const lastDue = lastYear.dueWithinOneYear || 0
  const operatingCashFlow = Math.abs(current.operatingCashFlow || 1)
  return lastDue > 0 && (currentDue - lastDue) / lastDue > cond.growthRate && currentDue / operatingCashFlow > cond.maxToCashFlowRatio
}

const checkContingenciesIncrease = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const currentContingencies = current.contingencies || 0
  const lastContingencies = lastYear.contingencies || 0
  const netAssets = current.netAssets || 1
  return (currentContingencies - lastContingencies) / netAssets > cond.increaseRatio
}

const checkRelatedTransactionAbnormal = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const currentRelated = current.relatedTransactions || 0
  const lastRelated = lastYear.relatedTransactions || 0
  const revenue = current.revenue || 1
  return (currentRelated / revenue) > cond.maxToRevenueRatio && (currentRelated - lastRelated) / lastRelated > cond.growthRate
}

const checkExternalGuaranteeHigh = (current, cond) => {
  if (!current) return false
  const externalGuarantee = current.externalGuarantee || 0
  const netAssets = current.netAssets || 1
  return externalGuarantee / netAssets > cond.maxToNetAssetsRatio
}

const checkRetainedEarningsNegative = (quarters, cond) => {
  if (!quarters || quarters.length < 1) return false
  const current = quarters[0]
  return (current.retainedEarnings || 0) < 0
}

const checkTaxAbnormal = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const currentTaxRatio = (current.incomeTax || 0) / (current.profitBeforeTax || 1) * 100
  return currentTaxRatio < cond.minTaxRate
}

const checkFinanceExpenseMismatch = (current, cond) => {
  if (!current) return false
  const financeExpense = current.financeExpense || 0
  const totalDebt = current.totalDebt || 1
  const interestRate = financeExpense / totalDebt * 100
  return interestRate < cond.minInterestRate || interestRate > cond.maxInterestRate
}

const checkRevenueDecline = (current, lastYear, cond) => {
  if (!current || !lastYear) return false
  const declineRate = ((lastYear.revenue - current.revenue) / lastYear.revenue) * 100
  return declineRate >= cond.declineRate
}

/**
 * 生成预警描述
 */
const generateWarningDescription = (rule, data) => {
  return rule.description || rule.name
}

/**
 * 执行财务检测
 */
const handleRunFinancialCheck = async () => {
  if (!currentEnterprise.value.id) {
    ElMessage.warning('请先选择企业')
    return
  }

  // 生成模拟财务数据
  const financialData = generateMockFinancialData()
  const warnings = detectFinancialAlerts(financialData)
  currentEnterprise.value.warnings = warnings
  updateStatistics()
  ElMessage.success(`检测完成，发现${warnings.length}项预警`)
}

/**
 * 生成模拟财务数据
 */
const generateMockFinancialData = () => {
  const baseRevenue = 100000000
  const declineFactor = Math.random() * 0.3 + 0.1

  return {
    currentYear: {
      revenue: baseRevenue * (1 - declineFactor),
      netProfit: baseRevenue * 0.05 * (1 - declineFactor * 1.5),
      profitMargin: 0.05 * (1 - declineFactor),
      grossMargin: 0.15 * (1 - declineFactor * 0.8),
      operatingCashFlow: -5000000,
      accountsReceivable: baseRevenue * 0.3 * (1 + declineFactor),
      creditImpairment: baseRevenue * 0.08,
      periodExpense: baseRevenue * 0.12,
      currentRatio: 1.1,
      quickRatio: 0.6,
      debtRatio: 0.65,
      otherReceivables: baseRevenue * 0.15,
      fixedAssets: baseRevenue * 0.75,
      goodwill: baseRevenue * 0.1,
      netAssets: baseRevenue * 0.5,
      shortTermBorrowing: baseRevenue * 0.3,
      workingCapital: baseRevenue * 0.2,
      incomeTax: baseRevenue * 0.01,
      profitBeforeTax: baseRevenue * 0.06,
      financeExpense: baseRevenue * 0.05,
      totalDebt: baseRevenue * 0.8,
      investingCashFlow: -20000000,
      financingCashFlow: 10000000,
      intangibleAssets: baseRevenue * 0.12,
      totalAssets: baseRevenue * 1.5
    },
    lastYear: {
      revenue: baseRevenue,
      netProfit: baseRevenue * 0.06,
      profitMargin: 0.06,
      grossMargin: 0.20,
      operatingCashFlow: 8000000,
      accountsReceivable: baseRevenue * 0.2,
      periodExpense: baseRevenue * 0.08,
      otherReceivables: baseRevenue * 0.05,
      fixedAssets: baseRevenue * 0.4,
      contingencies: baseRevenue * 0.02,
      relatedTransactions: baseRevenue * 0.1,
      incomeTax: baseRevenue * 0.015,
      profitBeforeTax: baseRevenue * 0.08,
      totalDebt: baseRevenue * 0.6,
      investingCashFlow: -10000000,
      intangibleAssets: baseRevenue * 0.06
    },
    quarters: [
      { revenue: baseRevenue * 0.22, netProfit: baseRevenue * 0.04, profitMargin: 0.18, grossMargin: 0.12, operatingCashFlow: -5000000, arTurnover: 3.5, inventoryTurnover: 4.0, debtRatio: 0.65, retainedEarnings: -10000000 },
      { revenue: baseRevenue * 0.24, netProfit: baseRevenue * 0.045, profitMargin: 0.19, grossMargin: 0.13, operatingCashFlow: -4000000, arTurnover: 3.6, inventoryTurnover: 4.1, debtRatio: 0.63, retainedEarnings: -8000000 },
      { revenue: baseRevenue * 0.21, netProfit: baseRevenue * 0.035, profitMargin: 0.17, grossMargin: 0.11, operatingCashFlow: -6000000, arTurnover: 3.4, inventoryTurnover: 3.9, debtRatio: 0.66, retainedEarnings: -12000000 }
    ]
  }
}

/**
 * 更新统计数据
 */
const updateStatistics = () => {
  const warnings = currentEnterprise.value.warnings || []
  const warningStats = { critical: 0, major: 0, minor: 0 }

  warnings.forEach(w => {
    if (w.severity === 'critical') warningStats.critical++
    else if (w.severity === 'major') warningStats.major++
    else warningStats.minor++
  })

  statistics.value.warningStats = warningStats

  let warningLevel = 1
  if (warningStats.critical > 0) warningLevel = 5
  else if (warningStats.major >= 3) warningLevel = 4
  else if (warningStats.major >= 1) warningLevel = 3
  else if (warningStats.minor >= 3) warningLevel = 2

  statistics.value.warningLevel = warningLevel
}

const getWarningLevel = (level) => {
  const levels = { 1: 'low', 2: 'minor', 3: 'moderate', 4: 'major', 5: 'critical' }
  return levels[level] || 'low'
}

const getWarningAlertType = (severity) => {
  const types = { critical: 'error', major: 'warning', minor: 'info' }
  return types[severity] || 'info'
}

watch(activeTab, (newVal) => {
  if (newVal === 'evaluation') {
    nextTick(() => {
      initTrendChart()
    })
  }
})

onMounted(() => {
  nextTick(() => {
    initTrendChart()
    initScoreDistChart()
  })
})
</script>

<style scoped lang="scss">
.member-enterprise {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;

    .search-section {
      .search-main {
        margin-bottom: 20px;
        padding-bottom: 20px;
        border-bottom: 1px solid #ebeef5;

        .search-title {
          display: flex;
          align-items: center;
          gap: 12px;
          font-size: 20px;
          font-weight: 600;
          color: #303133;
          margin-bottom: 20px;
        }

        .search-input-wrapper {
          :deep(.el-input-group__append) {
            background: var(--el-color-primary);
            color: #fff;
            border: none;
            padding: 0 30px;

            .el-button {
              background: transparent;
              color: #fff;
              border: none;
              font-size: 16px;
            }
          }
        }
      }

      .search-filters {
        :deep(.el-form-item) {
          margin-bottom: 0;
        }
      }
    }
  }

  .stats-row {
    margin-bottom: 20px;

    .stat-card {
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      }

      .stat-content {
        display: flex;
        align-items: center;
        gap: 16px;

        .stat-icon {
          width: 60px;
          height: 60px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #fff;
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 28px;
            font-weight: bold;
            color: #303133;
            line-height: 1;
            margin-bottom: 8px;
          }

          .stat-label {
            font-size: 14px;
            color: #909399;
          }
        }
      }

      &.gradient-blue .stat-icon {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }

      &.gradient-green .stat-icon {
        background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
      }

      &.gradient-orange .stat-icon {
        background: linear-gradient(135deg, #e6a23c 0%, #f0a020 100%);
      }

      &.gradient-purple .stat-icon {
        background: linear-gradient(135deg, #409eff 0%, #53b8ff 100%);
      }
    }
  }

  .charts-row {
    margin-bottom: 20px;

    .ranking-card {
      height: 100%;

      .ranking-list {
        .ranking-item {
          display: flex;
          align-items: center;
          gap: 12px;
          padding: 12px;
          border-radius: 8px;
          cursor: pointer;
          transition: all 0.3s;
          margin-bottom: 8px;

          &:hover {
            background: #f5f7fa;
            transform: translateX(4px);
          }

          &.top {
            border-left: 3px solid #67c23a;
          }

          &.bottom {
            border-left: 3px solid #f56c6c;
          }

          .ranking-badge {
            width: 32px;
            height: 32px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-weight: bold;
            font-size: 16px;
            flex-shrink: 0;

            .top & {
              background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
              color: #fff;
            }

            .bottom & {
              background: linear-gradient(135deg, #f56c6c 0%, #ff7875 100%);
              color: #fff;
            }
          }

          .ranking-info {
            flex: 1;

            .ranking-name {
              font-weight: 600;
              color: #303133;
              margin-bottom: 4px;
            }

            .ranking-meta {
              display: flex;
              align-items: center;
              gap: 8px;
              font-size: 12px;
              color: #909399;
            }
          }

          .ranking-arrow {
            color: #c0c4cc;
          }
        }
      }
    }

    .chart-card {
      height: 100%;
    }
  }

  .trend-card {
    margin-bottom: 20px;
  }

  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .enterprise-name {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #303133;
    }

    .number-highlight {
      font-weight: 600;
      color: #409eff;
    }

    .profit-positive {
      color: #67c23a;
      font-weight: 600;
    }

    .profit-negative {
      color: #f56c6c;
      font-weight: 600;
    }

    .progress-wrapper {
      padding: 0 8px;
    }

    .score-display {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 4px;
      font-size: 18px;
      font-weight: bold;
    }

    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }

  .card-header-with-icon {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 16px;
    font-weight: 600;
  }

  .evaluation-container {
    padding: 20px 0;

    .score-section {
      display: flex;
      justify-content: space-around;
      align-items: center;
      padding: 40px 0;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: 8px;
      margin-bottom: 30px;

      .score-circle-wrapper {
        text-align: center;

        .score-circle {
          width: 180px;
          height: 180px;
          border-radius: 50%;
          border: 8px solid;
          display: flex;
          flex-direction: column;
          justify-content: center;
          align-items: center;
          background: white;
          margin: 0 auto;

          .score-value {
            font-size: 56px;
            font-weight: bold;
            color: #303133;
          }

          .score-label {
            font-size: 14px;
            color: #909399;
            margin-top: 8px;
          }
        }
      }

      .score-info {
        color: white;

        .info-item {
          margin: 15px 0;
          font-size: 16px;
          display: flex;
          align-items: center;

          .label {
            margin-right: 10px;
            opacity: 0.9;
          }
        }
      }
    }

    .dimensions-section {
      margin-bottom: 30px;

      h3 {
        margin-bottom: 20px;
        color: #303133;
        font-size: 18px;
        border-left: 4px solid #409eff;
        padding-left: 12px;
      }

      .dimension-card {
        background: #f5f7fa;
        padding: 20px;
        border-radius: 8px;
        margin-bottom: 20px;

        .dimension-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 12px;

          .dimension-name {
            font-size: 16px;
            font-weight: 600;
            color: #303133;
          }

          .dimension-score {
            font-size: 20px;
            font-weight: bold;
          }
        }

        .dimension-rank {
          margin-top: 12px;
          font-size: 14px;
          color: #909399;
        }
      }
    }

    .trend-section {
      margin-bottom: 30px;

      h3 {
        margin-bottom: 20px;
        color: #303133;
        font-size: 18px;
        border-left: 4px solid #67c23a;
        padding-left: 12px;
      }
    }

    .indicators-section {
      h3 {
        margin-bottom: 20px;
        color: #303133;
        font-size: 18px;
        border-left: 4px solid #e6a23c;
        padding-left: 12px;
      }
    }
  }

  // 新增：360评价视图样式
  .evaluation-view {
    padding: 20px 0;

    .stats-row {
      margin-bottom: 20px;

      .stat-card {
        text-align: center;
        transition: all 0.3s;

        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        }
      }
    }

    .contribution-card {
      height: 100%;

      .contribution-header {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 20px;
        padding-bottom: 15px;
        border-bottom: 1px solid #ebeef5;

        .title {
          font-size: 18px;
          font-weight: 600;
          color: #303133;
        }
      }

      .contribution-body {
        .contribution-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 12px 0;
          border-bottom: 1px dashed #ebeef5;

          &:last-child {
            border-bottom: none;
          }

          .label {
            font-size: 14px;
            color: #606266;
          }

          .value {
            font-size: 20px;
            font-weight: 600;
            color: #409eff;
          }
        }
      }
    }

    .ranking-list-contribution {
      padding: 10px 0;

      .ranking-item-contribution {
        display: flex;
        align-items: center;
        gap: 15px;
        padding: 15px 0;
        border-bottom: 1px solid #ebeef5;

        &:last-child {
          border-bottom: none;
        }

        .rank {
          width: 32px;
          height: 32px;
          border-radius: 50%;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: white;
          display: flex;
          align-items: center;
          justify-content: center;
          font-weight: bold;
          flex-shrink: 0;
        }

        .name {
          width: 100px;
          font-weight: 500;
        }

        .el-progress {
          flex: 1;
        }
      }
    }

    .amount-highlight {
      font-weight: 600;
      color: #e6a23c;
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .org-tree {
      padding: 20px;
      max-height: 300px;
      overflow-y: auto;
    }
  }
}
</style>
