<template>
  <div class="metric-edit-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-button :icon="ArrowLeft" @click="handleBack">返回</el-button>
        <h2 class="page-title">{{ isEdit ? '编辑指标' : '新建指标' }}</h2>
        <el-tag v-if="form.publishStatus === 'published'" type="success">已发布</el-tag>
        <el-tag v-else-if="form.publishStatus === 'offline'" type="danger">已下线</el-tag>
        <el-tag v-else type="info">草稿</el-tag>
      </div>
      <div class="header-right">
        <el-button @click="handleBack">取消</el-button>
        <el-button type="primary" @click="handleSaveDraft">保存草稿</el-button>
        <el-button v-if="!isEdit || form.publishStatus === 'draft'" type="success" @click="handlePublish">发布</el-button>
      </div>
    </div>

    <div class="content-layout">
      <!-- 左侧表单区域 -->
      <div class="form-sections">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
          <!-- 1. 基础信息 -->
          <div class="form-section">
            <div class="section-header">
              <h3>基础信息</h3>
              <el-icon class="section-icon"><InfoFilled /></el-icon>
            </div>
            <div class="section-body">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="指标名称" prop="metricName">
                    <el-input v-model="form.metricName" placeholder="请输入指标名称" maxlength="50" show-word-limit />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="指标编码" prop="metricCode">
                    <el-input v-model="form.metricCode" placeholder="请输入英文编码" maxlength="30" show-word-limit>
                      <template #append>
                        <el-button :icon="Refresh" @click="generateCode">自动生成</el-button>
                      </template>
                    </el-input>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="指标类型" prop="metricType">
                    <el-radio-group v-model="form.metricType" @change="handleMetricTypeChange" :disabled="isEdit">
                      <el-radio value="basic">基础型</el-radio>
                      <el-radio value="aggregated">聚合型</el-radio>
                      <el-radio value="formula">公式型</el-radio>
                    </el-radio-group>
                    <div class="form-tip" v-if="form.metricType">
                      <el-icon><InfoFilled /></el-icon>
                      <span>{{ getTypeTip(form.metricType) }}</span>
                      <span v-if="isEdit" style="color: #f59e0b; margin-left: 8px;">（编辑模式下不可修改）</span>
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="所属分类" prop="categoryId">
                    <el-cascader
                      v-model="form.categoryId"
                      :options="categoryOptions"
                      :props="cascaderProps"
                      placeholder="选择分类"
                      clearable
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="指标别名">
                <el-input v-model="form.metricAlias" placeholder="多个别名用逗号分隔，如：GMV,交易额" />
              </el-form-item>

              <el-form-item label="指标描述">
                <el-input
                  v-model="form.description"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入指标描述，说明指标的业务含义"
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>
            </div>
          </div>

          <!-- 2. 管理属性 -->
          <div class="form-section">
            <div class="section-header">
              <h3>管理属性</h3>
              <el-icon class="section-icon"><User /></el-icon>
            </div>
            <div class="section-body">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="业务负责人" prop="businessOwner">
                    <el-select
                      v-model="form.businessOwner"
                      placeholder="选择业务负责人"
                      filterable
                      remote
                      :remote-method="searchUser"
                      :loading="userLoading"
                      style="width: 100%"
                    >
                      <el-option
                        v-for="user in userList"
                        :key="user.id"
                        :label="user.name"
                        :value="user.name"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="技术负责人" prop="techOwner">
                    <el-select
                      v-model="form.techOwner"
                      placeholder="选择技术负责人"
                      filterable
                      remote
                      :remote-method="searchUser"
                      :loading="userLoading"
                      style="width: 100%"
                    >
                      <el-option
                        v-for="user in userList"
                        :key="user.id"
                        :label="user.name"
                        :value="user.name"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="所属部门">
                    <el-cascader
                      v-model="form.department"
                      :options="departmentTree"
                      placeholder="选择部门"
                      clearable
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="业务域">
                    <el-select v-model="form.businessDomain" placeholder="选择业务域">
                      <el-option label="销售域" value="sales" />
                      <el-option label="用户域" value="user" />
                      <el-option label="商品域" value="product" />
                      <el-option label="财务域" value="finance" />
                      <el-option label="供应链域" value="supply" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="优先级">
                    <el-select v-model="form.priority" placeholder="选择优先级">
                      <el-option label="P0-核心" value="P0" />
                      <el-option label="P1-重要" value="P1" />
                      <el-option label="P2-一般" value="P2" />
                      <el-option label="P3-低" value="P3" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="安全级别">
                    <el-select v-model="form.securityLevel" placeholder="选择安全级别">
                      <el-option label="公开" value="public" />
                      <el-option label="内部" value="internal" />
                      <el-option label="机密" value="confidential" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="标签">
                <el-select
                  v-model="form.tags"
                  multiple
                  filterable
                  allow-create
                  placeholder="输入标签，按回车添加"
                  style="width: 100%"
                >
                  <el-option label="核心指标" value="核心" />
                  <el-option label="考核指标" value="考核" />
                  <el-option label="实时指标" value="实时" />
                  <el-option label="财务指标" value="财务" />
                </el-select>
              </el-form-item>
            </div>
          </div>

          <!-- 3. 基础型指标配置 -->
          <div class="form-section" v-if="form.metricType === 'basic'">
            <div class="section-header">
              <h3>数据来源配置</h3>
              <el-icon class="section-icon"><Management /></el-icon>
              <el-tag size="small" type="success">基础型指标模式</el-tag>
            </div>
            <div class="section-body">
              <div class="mode-description">
                <el-icon><InfoFilled /></el-icon>
                <span>基础型指标直接展示字段值，不做任何聚合计算。适用于展示订单状态、用户等级等维度属性。</span>
              </div>

              <!-- 宽表选择 -->
              <el-form-item label="选择宽表" prop="tableId">
                <el-select
                  v-model="form.tableId"
                  placeholder="请选择宽表"
                  filterable
                  @change="handleTableChange"
                  style="width: 100%"
                >
                  <el-option-group
                    v-for="ds in datasourceList"
                    :key="ds.id"
                    :label="ds.name"
                  >
                    <el-option
                      v-for="table in ds.tables"
                      :key="table.id"
                      :label="table.name"
                      :value="table.id"
                    >
                      <div class="table-option">
                        <span class="table-name">{{ table.name }}</span>
                        <span class="table-desc">{{ table.description }}</span>
                      </div>
                    </el-option>
                  </el-option-group>
                </el-select>
                <div class="form-tip" v-if="selectedTable">
                  <el-icon><InfoFilled /></el-icon>
                  <span>已选宽表包含 {{ selectedTable.fields }} 个字段</span>
                </div>
              </el-form-item>

              <!-- 展示字段选择 -->
              <el-form-item label="展示字段" prop="sourceField" v-if="form.tableId">
                <el-select
                  v-model="form.sourceField"
                  placeholder="选择要展示的字段"
                  filterable
                  style="width: 100%"
                >
                  <el-option
                    v-for="field in allFields"
                    :key="field.name"
                    :label="field.name + ' - ' + field.comment"
                    :value="field.name"
                  >
                    <div class="field-option">
                      <span class="field-name">{{ field.name }}</span>
                      <el-tag size="small" :type="getFieldTypeTag(field.type)">{{ field.type }}</el-tag>
                      <span class="field-comment">{{ field.comment }}</span>
                    </div>
                  </el-option>
                </el-select>
              </el-form-item>

              <!-- 数据格式配置 -->
              <el-form-item label="数据格式" v-if="form.sourceField">
                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="format-item">
                      <label class="format-label">数据类型</label>
                      <el-select v-model="formatConfig.dataType" placeholder="选择数据类型" @change="handleDataTypeChange" style="width: 100%">
                        <el-option label="数值" value="decimal" />
                        <el-option label="整数" value="integer" />
                        <el-option label="字符串" value="string" />
                        <el-option label="日期" value="date" />
                        <el-option label="百分比" value="percent" />
                      </el-select>
                    </div>
                  </el-col>
                  <el-col :span="12" v-if="formatConfig.dataType === 'decimal' || formatConfig.dataType === 'percent'">
                    <div class="format-item">
                      <label class="format-label">小数位数</label>
                      <el-input-number v-model="formatConfig.decimalPlaces" :min="0" :max="6" placeholder="0-6" style="width: 100%" />
                    </div>
                  </el-col>
                  <el-col :span="12" v-if="formatConfig.dataType === 'decimal' || formatConfig.dataType === 'integer'">
                    <div class="format-item">
                      <label class="format-label">显示单位</label>
                      <el-select v-model="formatConfig.unit" placeholder="选择单位" clearable style="width: 100%">
                        <el-option label="无" value="" />
                        <el-option label="元" value="元" />
                        <el-option label="万元" value="万元" />
                        <el-option label="亿元" value="亿元" />
                        <el-option label="人" value="人" />
                        <el-option label="单" value="单" />
                        <el-option label="次" value="次" />
                      </el-select>
                    </div>
                  </el-col>
                  <el-col :span="12" v-if="formatConfig.dataType === 'date'">
                    <div class="format-item">
                      <label class="format-label">日期格式</label>
                      <el-select v-model="formatConfig.dateFormat" placeholder="选择格式" style="width: 100%">
                        <el-option label="YYYY-MM-DD" value="YYYY-MM-DD" />
                        <el-option label="YYYY/MM/DD" value="YYYY/MM/DD" />
                        <el-option label="YYYY年MM月DD日" value="YYYY年MM月DD日" />
                        <el-option label="YYYY-MM" value="YYYY-MM" />
                        <el-option label="YYYY年MM月" value="YYYY年MM月" />
                      </el-select>
                    </div>
                  </el-col>
                </el-row>
              </el-form-item>

              <!-- 币种配置 -->
              <el-form-item label="币种配置" v-if="form.sourceField && (formatConfig.dataType === 'decimal' || formatConfig.dataType === 'integer')">
                <div class="currency-config">
                  <el-radio-group v-model="form.currencyMode" @change="handleCurrencyModeChange">
                    <el-radio value="fixed">固定币种</el-radio>
                    <el-radio value="field">字段币种</el-radio>
                  </el-radio-group>

                  <!-- 固定币种 -->
                  <div v-if="form.currencyMode === 'fixed'" class="currency-fixed">
                    <el-select
                      v-model="form.fixedCurrency"
                      placeholder="选择币种"
                      filterable
                      style="width: 100%"
                    >
                      <el-option
                        v-for="currency in currencyList"
                        :key="currency.code"
                        :label="currency.symbol + ' ' + currency.name"
                        :value="currency.code"
                      />
                    </el-select>
                  </div>

                  <!-- 字段币种 -->
                  <div v-else class="currency-field">
                    <el-select
                      v-model="form.currencyField"
                      placeholder="选择币种字段"
                      filterable
                      style="width: 100%"
                    >
                      <el-option
                        v-for="field in currencyFields"
                        :key="field.name"
                        :label="field.name + ' - ' + field.comment"
                        :value="field.name"
                      >
                        <div class="field-option">
                          <span class="field-name">{{ field.name }}</span>
                          <el-tag size="small" :type="getFieldTypeTag(field.type)">{{ field.type }}</el-tag>
                          <span class="field-comment">{{ field.comment }}</span>
                        </div>
                      </el-option>
                    </el-select>
                    <div class="form-tip">
                      <el-icon><InfoFilled /></el-icon>
                      <span>币种值将从表中该字段读取，支持订单级别的币种转换</span>
                    </div>
                  </div>
                </div>
              </el-form-item>

              <!-- 完整SQL预览 -->
              <el-form-item label="SQL预览" v-if="form.sourceField">
                <div class="sql-preview-box">
                  <div class="sql-header">
                    <span>查询SQL</span>
                    <el-button text size="small" @click="handleCopySql">
                      <el-icon><DocumentCopy /></el-icon> 复制
                    </el-button>
                  </div>
                  <pre class="sql-content">{{ generateBasicSql() }}</pre>
                </div>
              </el-form-item>
            </div>
          </div>

          <!-- 3. 聚合型指标配置 -->
          <div class="form-section" v-if="form.metricType === 'aggregated'">
            <div class="section-header">
              <h3>聚合配置</h3>
              <el-icon class="section-icon"><Management /></el-icon>
              <el-tag size="small" type="warning">聚合型指标模式</el-tag>
            </div>
            <div class="section-body">
              <div class="mode-description">
                <el-icon><InfoFilled /></el-icon>
                <span>聚合型指标针对维度进行分组聚合计算。适用于统计销售额、订单数等需要聚合的指标。</span>
              </div>

              <!-- 宽表选择 -->
              <el-form-item label="选择宽表" prop="tableId">
                <el-select
                  v-model="form.tableId"
                  placeholder="请选择宽表"
                  filterable
                  @change="handleTableChange"
                  style="width: 100%"
                >
                  <el-option-group
                    v-for="ds in datasourceList"
                    :key="ds.id"
                    :label="ds.name"
                  >
                    <el-option
                      v-for="table in ds.tables"
                      :key="table.id"
                      :label="table.name"
                      :value="table.id"
                    >
                      <div class="table-option">
                        <span class="table-name">{{ table.name }}</span>
                        <span class="table-desc">{{ table.description }}</span>
                      </div>
                    </el-option>
                  </el-option-group>
                </el-select>
                <div class="form-tip" v-if="selectedTable">
                  <el-icon><InfoFilled /></el-icon>
                  <span>已选宽表包含 {{ selectedTable.fields }} 个字段，{{ (selectedTable.publicDimensions?.length || 0) + (selectedTable.normalDimensions?.length || 0) }} 个维度</span>
                </div>
              </el-form-item>

              <!-- 聚合字段选择 -->
              <el-form-item label="聚合字段" prop="metricField" v-if="form.tableId">
                <el-select
                  v-model="form.metricField"
                  placeholder="选择作为聚合对象的字段"
                  filterable
                  @change="handleMetricFieldChange"
                  style="width: 100%"
                >
                  <el-option
                    v-for="field in metricFields"
                    :key="field.name"
                    :label="field.name + ' - ' + field.comment"
                    :value="field.name"
                  >
                    <div class="field-option">
                      <span class="field-name">{{ field.name }}</span>
                      <el-tag size="small" :type="getFieldTypeTag(field.type)">{{ field.type }}</el-tag>
                      <span class="field-comment">{{ field.comment }}</span>
                    </div>
                  </el-option>
                </el-select>
              </el-form-item>

              <!-- 聚合方式 -->
              <el-form-item label="聚合方式" prop="aggregation" v-if="form.tableId">
                <el-radio-group v-model="form.aggregation">
                  <el-radio value="SUM">求和</el-radio>
                  <el-radio value="COUNT">计数</el-radio>
                  <el-radio value="AVG">平均</el-radio>
                  <el-radio value="MAX">最大值</el-radio>
                  <el-radio value="MIN">最小值</el-radio>
                  <el-radio value="COUNT_DISTINCT">去重计数</el-radio>
                </el-radio-group>
                <div class="sql-preview" v-if="form.metricField && form.aggregation">
                  <code>{{ generateSqlPreview() }}</code>
                </div>
              </el-form-item>

              <!-- 数据格式配置 -->
              <el-form-item label="数据格式" v-if="form.metricField">
                <el-row :gutter="20">
                  <el-col :span="8">
                    <div class="format-item">
                      <label class="format-label">数据类型</label>
                      <el-select v-model="formatConfig.dataType" placeholder="选择数据类型" @change="handleDataTypeChange" style="width: 100%">
                        <el-option label="数值" value="decimal" />
                        <el-option label="整数" value="integer" />
                        <el-option label="字符串" value="string" />
                        <el-option label="日期" value="date" />
                        <el-option label="百分比" value="percent" />
                      </el-select>
                    </div>
                  </el-col>
                  <el-col :span="8" v-if="formatConfig.dataType === 'decimal' || formatConfig.dataType === 'percent'">
                    <div class="format-item">
                      <label class="format-label">小数位数</label>
                      <el-input-number v-model="formatConfig.decimalPlaces" :min="0" :max="6" placeholder="0-6" style="width: 100%" />
                    </div>
                  </el-col>
                  <el-col :span="8" v-if="formatConfig.dataType === 'decimal' || formatConfig.dataType === 'integer'">
                    <div class="format-item">
                      <label class="format-label">显示单位</label>
                      <el-select v-model="formatConfig.unit" placeholder="选择单位" clearable style="width: 100%">
                        <el-option label="无" value="" />
                        <el-option label="元" value="元" />
                        <el-option label="万元" value="万元" />
                        <el-option label="亿元" value="亿元" />
                        <el-option label="人" value="人" />
                        <el-option label="单" value="单" />
                        <el-option label="次" value="次" />
                      </el-select>
                    </div>
                  </el-col>
                  <el-col :span="8" v-if="formatConfig.dataType === 'date'">
                    <div class="format-item">
                      <label class="format-label">日期格式</label>
                      <el-select v-model="formatConfig.dateFormat" placeholder="选择格式" style="width: 100%">
                        <el-option label="YYYY-MM-DD" value="YYYY-MM-DD" />
                        <el-option label="YYYY/MM/DD" value="YYYY/MM/DD" />
                        <el-option label="YYYY年MM月DD日" value="YYYY年MM月DD日" />
                        <el-option label="YYYY-MM" value="YYYY-MM" />
                        <el-option label="YYYY年MM月" value="YYYY年MM月" />
                      </el-select>
                    </div>
                  </el-col>
                </el-row>
              </el-form-item>

              <!-- 币种配置 -->
              <el-form-item label="币种配置" v-if="form.metricField && (formatConfig.dataType === 'decimal' || formatConfig.dataType === 'integer')">
                <div class="currency-config">
                  <el-radio-group v-model="form.currencyMode" @change="handleCurrencyModeChange">
                    <el-radio value="fixed">固定币种</el-radio>
                    <el-radio value="field">字段币种</el-radio>
                  </el-radio-group>

                  <!-- 固定币种 -->
                  <div v-if="form.currencyMode === 'fixed'" class="currency-fixed">
                    <el-select
                      v-model="form.fixedCurrency"
                      placeholder="选择币种"
                      filterable
                      style="width: 100%"
                    >
                      <el-option
                        v-for="currency in currencyList"
                        :key="currency.code"
                        :label="currency.symbol + ' ' + currency.name"
                        :value="currency.code"
                      />
                    </el-select>
                  </div>

                  <!-- 字段币种 -->
                  <div v-else class="currency-field">
                    <el-select
                      v-model="form.currencyField"
                      placeholder="选择币种字段"
                      filterable
                      style="width: 100%"
                    >
                      <el-option
                        v-for="field in currencyFields"
                        :key="field.name"
                        :label="field.name + ' - ' + field.comment"
                        :value="field.name"
                      >
                        <div class="field-option">
                          <span class="field-name">{{ field.name }}</span>
                          <el-tag size="small" :type="getFieldTypeTag(field.type)">{{ field.type }}</el-tag>
                          <span class="field-comment">{{ field.comment }}</span>
                        </div>
                      </el-option>
                    </el-select>
                    <div class="form-tip">
                      <el-icon><InfoFilled /></el-icon>
                      <span>币种值将从表中该字段读取，支持订单级别的币种转换</span>
                    </div>
                  </div>
                </div>
              </el-form-item>

              <!-- 分组维度 -->
              <el-form-item label="分组维度" prop="groupDimensions" v-if="form.aggregation">
                <div class="dimension-selector">
                  <div class="dimension-list" v-if="form.groupDimensions && form.groupDimensions.length > 0">
                    <el-tag
                      v-for="(dimension, index) in form.groupDimensions"
                      :key="index"
                      closable
                      @close="removeGroupDimension(index)"
                      style="margin-right: 8px; margin-bottom: 8px;"
                    >
                      {{ getDimensionName(dimension) }}
                    </el-tag>
                  </div>
                  <el-select
                    v-model="tempDimension"
                    placeholder="选择分组维度"
                    filterable
                    style="width: 100%"
                    @change="addGroupDimension"
                  >
                    <el-option
                      v-for="dim in availableDimensions"
                      :key="dim.alias"
                      :label="dim.name + ' (' + dim.alias + ')'"
                      :value="dim.alias"
                    />
                  </el-select>
                </div>
                <div class="form-tip">
                  <el-icon><InfoFilled /></el-icon>
                  <span>选择维度后，指标将按照这些维度进行分组聚合</span>
                </div>
              </el-form-item>

              <!-- 过滤条件 -->
              <el-form-item label="过滤条件">
                <div class="filter-builder">
                  <div class="filter-list" v-if="form.filters && form.filters.length > 0">
                    <div v-for="(filter, index) in form.filters" :key="index" class="filter-item">
                      <el-select v-model="filter.field" placeholder="选择字段" style="width: 200px">
                        <el-option
                          v-for="field in allFields"
                          :key="field.name"
                          :label="field.comment || field.name"
                          :value="field.name"
                        />
                      </el-select>
                      <el-select v-model="filter.operator" placeholder="操作符" style="width: 120px">
                        <el-option label="等于" value="=" />
                        <el-option label="不等于" value="!=" />
                        <el-option label="大于" value=">" />
                        <el-option label="大于等于" value=">=" />
                        <el-option label="小于" value="<" />
                        <el-option label="小于等于" value="<=" />
                        <el-option label="包含" value="LIKE" />
                        <el-option label="为空" value="IS NULL" />
                        <el-option label="不为空" value="IS NOT NULL" />
                      </el-select>
                      <el-input v-model="filter.value" placeholder="值" style="width: 180px" />
                      <el-button :icon="Delete" circle size="small" @click="removeFilter(index)" />
                    </div>
                  </div>
                  <el-button type="primary" plain :icon="Plus" @click="addFilter" size="small">
                    添加条件
                  </el-button>
                </div>
              </el-form-item>

              <!-- 完整SQL预览 -->
              <el-form-item label="SQL预览">
                <div class="sql-preview-box">
                  <div class="sql-header">
                    <span>定义SQL</span>
                    <el-button text size="small" @click="handleCopySql">
                      <el-icon><DocumentCopy /></el-icon> 复制
                    </el-button>
                  </div>
                  <pre class="sql-content">{{ generateFullSql() }}</pre>
                </div>
              </el-form-item>
            </div>
          </div>

          <!-- 3. 公式型指标配置 -->
          <div class="form-section" v-if="form.metricType === 'formula'">
            <div class="section-header">
              <h3>公式配置</h3>
              <el-icon class="section-icon"><Management /></el-icon>
              <el-tag size="small" type="danger">公式型指标模式</el-tag>
            </div>
            <div class="section-body">
              <div class="mode-description">
                <el-icon><InfoFilled /></el-icon>
                <span>公式型指标通过公式组合其他指标计算。支持多层下钻分析，可查看组成该指标的明细数据。</span>
              </div>

              <el-form-item label="计算公式" prop="formula">
                <div class="formula-builder">
                  <div class="formula-input">
                    <el-input
                      v-model="form.formula"
                      placeholder="输入计算公式，如：[销售额] / [订单数]"
                    >
                      <template #prepend>
                        <el-button @click="showMetricSelector = true">选择指标</el-button>
                      </template>
                    </el-input>
                  </div>
                  <div class="formula-toolbar">
                    <el-button-group>
                      <el-button @click="insertOperator('+')">+</el-button>
                      <el-button @click="insertOperator('-')">-</el-button>
                      <el-button @click="insertOperator('*')">×</el-button>
                      <el-button @click="insertOperator('/')">÷</el-button>
                      <el-button @click="insertOperator('(')">(</el-button>
                      <el-button @click="insertOperator(')')">)</el-button>
                    </el-button-group>
                    <el-button type="primary" plain @click="validateFormula">验证公式</el-button>
                  </div>
                </div>
              </el-form-item>

              <!-- 可引用的指标 -->
              <el-form-item label="可选指标">
                <div class="metric-selector-container">
                  <!-- 搜索框和统计 -->
                  <div class="selector-header">
                    <el-input
                      v-model="formulaMetricSearchKeyword"
                      placeholder="搜索指标名称或编码"
                      prefix-icon="Search"
                      clearable
                      class="search-input"
                    />
                    <div class="selector-stats">
                      共 <strong>{{ filteredFormulaMetrics.length }}</strong> 个可用指标（基础型 + 聚合型 + 公式型）
                    </div>
                  </div>

                  <!-- 指标列表容器 -->
                  <div class="metrics-list-container" v-if="filteredFormulaMetrics.length > 0">
                    <div class="available-metrics">
                      <div
                        v-for="metric in paginatedFormulaMetrics"
                        :key="metric.id"
                        class="metric-select-item"
                        @click="addMetricToFormulaDirect(metric)"
                      >
                        <div class="metric-item-info">
                          <div class="metric-item-header">
                            <div class="metric-item-name">{{ metric.name }}</div>
                            <el-tag :type="getTypeColor(metric.type)" size="small">{{ getTypeName(metric.type) }}</el-tag>
                          </div>
                          <div class="metric-item-code">{{ metric.code }}</div>
                          <div class="metric-item-desc">{{ metric.description }}</div>
                        </div>
                      </div>
                    </div>

                    <!-- 分页 -->
                    <div v-if="filteredFormulaMetrics.length > formulaMetricPageSize" class="metric-pagination">
                      <el-pagination
                        v-model:current-page="formulaMetricCurrentPage"
                        :page-size="formulaMetricPageSize"
                        :total="filteredFormulaMetrics.length"
                        layout="prev, pager, next, total"
                        small
                      />
                    </div>
                  </div>

                  <!-- 空状态 -->
                  <el-empty
                    v-else
                    description="未找到匹配的指标"
                    :image-size="100"
                  />
                </div>
              </el-form-item>

              <!-- 已引用的指标 -->
              <el-form-item label="已选指标" v-if="form.relatedMetrics && form.relatedMetrics.length > 0">
                <div class="related-metrics">
                  <el-tag
                    v-for="metric in form.relatedMetrics"
                    :key="metric.id"
                    closable
                    @close="removeRelatedMetric(metric.id)"
                    class="metric-tag"
                  >
                    <el-icon class="metric-type-icon"><component :is="getTypeIcon(metric.type)" /></el-icon>
                    {{ metric.name }}
                  </el-tag>
                </div>
              </el-form-item>

              <!-- 下钻配置 -->
              <el-form-item label="下钻配置">
                <div class="drill-down-config">
                  <el-checkbox v-model="form.enableDrillDown">启用下钻分析</el-checkbox>
                  <div class="form-tip">
                    <el-icon><InfoFilled /></el-icon>
                    <span>启用后，用户可以点击指标值查看组成该指标的明细数据和计算过程</span>
                  </div>
                </div>

                <!-- 下钻层级配置 -->
                <div v-if="form.enableDrillDown" class="drill-levels" style="margin-top: 16px;">
                  <div class="level-header">
                    <span>下钻层级配置</span>
                    <el-button type="primary" plain size="small" :icon="Plus" @click="addDrillLevel">添加层级</el-button>
                  </div>
                  <div class="level-list" v-if="form.drillLevels && form.drillLevels.length > 0">
                    <div v-for="(level, index) in form.drillLevels" :key="index" class="level-item">
                      <div class="level-order">{{ index + 1 }}</div>
                      <el-select v-model="level.metricId" placeholder="选择下钻指标" style="width: 300px">
                        <el-option
                          v-for="metric in form.relatedMetrics"
                          :key="metric.id"
                          :label="metric.name"
                          :value="metric.id"
                        />
                      </el-select>
                      <el-button :icon="Delete" circle size="small" @click="removeDrillLevel(index)" />
                    </div>
                  </div>
                  <el-empty v-else description="暂无下钻层级，点击上方按钮添加" :image-size="80" />
                </div>
              </el-form-item>
            </div>
          </div>

          <!-- 4. 维度配置 -->
          <div class="form-section" v-if="form.tableId && selectedTable">
            <div class="section-header">
              <h3>关联维度</h3>
              <el-icon class="section-icon"><Grid /></el-icon>
              <span class="section-tip">已从宽表自动识别</span>
            </div>
            <div class="section-body">
              <!-- 公共维度 -->
              <div class="dimension-group" v-if="publicDimensions.length > 0">
                <div class="group-header">
                  <h4>公共维度</h4>
                  <el-tag size="small" type="success">已绑定公共维度表</el-tag>
                  <span class="dimension-count">{{ publicDimensions.length }} 个</span>
                </div>
                <div class="dimension-grid">
                  <div
                    v-for="dimension in publicDimensions"
                    :key="dimension.id"
                    class="dimension-item readonly"
                  >
                    <div class="dimension-info">
                      <el-icon class="dimension-icon"><component :is="dimension.icon" /></el-icon>
                      <div class="dimension-content">
                        <div class="dimension-name">{{ dimension.name }}</div>
                        <div class="dimension-alias">{{ dimension.alias }}</div>
                      </div>
                    </div>
                    <el-tag size="small" type="success">已关联</el-tag>
                  </div>
                </div>
              </div>

              <!-- 普通维度 -->
              <div class="dimension-group" v-if="normalDimensions.length > 0" style="margin-top: 20px;">
                <div class="group-header">
                  <h4>普通维度</h4>
                  <el-tag size="small" type="info">宽表字段</el-tag>
                  <span class="dimension-count">{{ normalDimensions.length }} 个</span>
                </div>
                <div class="dimension-grid">
                  <div
                    v-for="dimension in normalDimensions"
                    :key="dimension.id"
                    class="dimension-item readonly normal"
                  >
                    <div class="dimension-info">
                      <el-icon class="dimension-icon"><Key /></el-icon>
                      <div class="dimension-content">
                        <div class="dimension-name">{{ dimension.name }}</div>
                        <div class="dimension-alias">{{ dimension.alias }}</div>
                        <el-tag size="small" :type="getFieldTypeTag(dimension.type)">{{ dimension.type }}</el-tag>
                      </div>
                    </div>
                    <el-tag size="small" type="info">可用</el-tag>
                  </div>
                </div>
              </div>

              <div class="dimension-summary" v-if="publicDimensions.length > 0 || normalDimensions.length > 0">
                <el-icon><InfoFilled /></el-icon>
                <span>该宽表共关联 <strong>{{ publicDimensions.length }}</strong> 个公共维度，<strong>{{ normalDimensions.length }}</strong> 个普通维度，指标创建后可按这些维度进行聚合分析</span>
              </div>
            </div>
          </div>
        </el-form>
      </div>

      <!-- 右侧信息面板 -->
      <div class="info-panel">
        <!-- 指标预览卡片 -->
        <div class="info-card">
          <div class="card-header">
            <h4>指标预览</h4>
          </div>
          <div class="card-body">
            <div class="metric-preview">
              <div class="preview-name">{{ form.metricName || '未命名指标' }}</div>
              <div class="preview-code">{{ form.metricCode || 'metric_code' }}</div>
              <div class="preview-type">
                <el-tag :type="getTypeColor(form.metricType)">
                  {{ getTypeName(form.metricType) }}
                </el-tag>
              </div>
              <div class="preview-content">
                <!-- 基础型指标预览 -->
                <div v-if="form.metricType === 'basic' && form.sourceField" class="preview-basic">
                  <div class="line">
                    <span class="label">展示字段:</span>
                    <code>{{ form.sourceField }}</code>
                  </div>
                </div>
                <!-- 聚合型指标预览 -->
                <div v-else-if="form.metricType === 'aggregated' && form.metricField && form.aggregation" class="preview-aggregated">
                  <div class="line">
                    <span class="label">聚合:</span>
                    <code>{{ form.aggregation }}({{ form.metricField }})</code>
                  </div>
                  <div class="line" v-if="form.groupDimensions && form.groupDimensions.length > 0">
                    <span class="label">分组:</span>
                    <el-tag size="small" v-for="dim in form.groupDimensions" :key="dim" style="margin-right: 4px;">
                      {{ getDimensionName(dim) }}
                    </el-tag>
                  </div>
                </div>
                <!-- 公式型指标预览 -->
                <div v-else-if="form.metricType === 'formula' && form.formula" class="preview-formula">
                  <code>{{ form.formula }}</code>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 引用关系 -->
        <div class="info-card" v-if="form.metricType === 'formula'">
          <div class="card-header">
            <h4>指标依赖</h4>
          </div>
          <div class="card-body">
            <div class="dependency-list" v-if="form.relatedMetrics && form.relatedMetrics.length > 0">
              <div v-for="metric in form.relatedMetrics" :key="metric.id" class="dependency-item">
                <el-icon><Link /></el-icon>
                <span>{{ metric.name }}</span>
              </div>
            </div>
            <el-empty v-else description="暂无依赖指标" :image-size="80" />
          </div>
        </div>

        <!-- 操作历史 -->
        <div class="info-card" v-if="isEdit">
          <div class="card-header">
            <h4>变更记录</h4>
            <el-button text @click="showVersionHistory = true">查看全部</el-button>
          </div>
          <div class="card-body">
            <div class="history-list">
              <div v-for="item in history" :key="item.id" class="history-item">
                <div class="history-version">{{ item.version }}</div>
                <div class="history-content">
                  <div class="history-desc">{{ item.description }}</div>
                  <div class="history-meta">
                    <span>{{ item.operator }}</span>
                    <span>{{ item.time }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 选择指标对话框 -->
    <el-dialog v-model="showMetricSelector" :title="metricSelectorTitle" width="800px">
      <div class="metric-selector">
        <el-alert
          v-if="form.metricType === 'formula'"
          title="公式型指标可以基于基础型、聚合型、公式型指标进行组合计算"
          type="info"
          :closable="false"
          style="margin-bottom: 16px"
        />
        <el-input
          v-model="metricSearchKeyword"
          placeholder="搜索指标名称或编码"
          prefix-icon="Search"
          clearable
          style="margin-bottom: 16px"
        />
        <el-table
          :data="availableMetricList"
          @selection-change="handleMetricSelection"
          height="400"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="name" label="指标名称" />
          <el-table-column prop="code" label="编码" width="150" />
          <el-table-column label="类型" width="100">
            <template #default="{ row }">
              <el-tag :type="getTypeColor(row.type)" size="small">{{ getTypeName(row.type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" show-overflow-tooltip />
        </el-table>
      </div>
      <template #footer>
        <el-button @click="showMetricSelector = false">取消</el-button>
        <el-button type="primary" @click="confirmMetricSelection">确定</el-button>
      </template>
    </el-dialog>

    <!-- 指标详情对话框 -->
    <el-dialog v-model="showMetricDetailDialog" :title="currentMetric?.name" width="1200px" class="metric-detail-dialog">
      <el-tabs v-model="detailActiveTab" type="border-card">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="basic">
          <template #label>
            <span>基本信息</span>
          </template>
          <div class="detail-basic">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="指标名称">{{ currentMetric?.name }}</el-descriptions-item>
              <el-descriptions-item label="指标编码">{{ currentMetric?.code }}</el-descriptions-item>
              <el-descriptions-item label="指标类型">
                <el-tag :type="getTypeColor(currentMetric?.type)">{{ getTypeName(currentMetric?.type) }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="数据类型">DECIMAL(18,2)</el-descriptions-item>
              <el-descriptions-item label="单位">元</el-descriptions-item>
              <el-descriptions-item label="币种">CNY</el-descriptions-item>
              <el-descriptions-item label="描述" :span="2">{{ currentMetric?.description }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-tab-pane>

        <!-- 数据预览 -->
        <el-tab-pane label="数据预览" name="preview">
          <div class="detail-preview">
            <!-- 图表类型切换 -->
            <div class="chart-type-selector">
              <el-select v-model="previewChartType" size="small" style="width: 150px">
                <el-option label="表格" value="table">
                  <el-icon><Grid /></el-icon> 表格
                </el-option>
                <el-option label="柱状图" value="bar">
                  <el-icon><Histogram /></el-icon> 柱状图
                </el-option>
                <el-option label="折线图" value="line">
                  <el-icon><TrendCharts /></el-icon> 折线图
                </el-option>
                <el-option label="饼图" value="pie">
                  <el-icon><PieChart /></el-icon> 饼图
                </el-option>
              </el-select>
            </div>

            <!-- 表格预览 -->
            <div v-if="previewChartType === 'table'" class="preview-table">
              <el-table :data="mockPreviewData" border stripe height="400">
                <el-table-column prop="date" label="日期" width="120" />
                <el-table-column prop="region" label="地区" width="100" />
                <el-table-column prop="value" label="指标值" width="150" />
                <el-table-column prop="dimension1" label="维度1" width="120" />
                <el-table-column prop="dimension2" label="维度2" width="120" />
              </el-table>
            </div>

            <!-- 图表预览 -->
            <div v-else class="preview-chart">
              <div class="chart-container" id="previewChartContainer" style="height: 400px"></div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 血缘分析 -->
        <el-tab-pane label="血缘分析" name="lineage">
          <div class="detail-lineage">
            <el-alert
              title="血缘关系说明"
              type="info"
              :closable="false"
              style="margin-bottom: 16px"
            >
              从上游数据源到下游应用的全链路血缘关系
            </el-alert>

            <!-- 血缘图 -->
            <div class="lineage-graph">
              <div class="lineage-node" v-for="node in lineageData" :key="node.id" :class="`node-${node.type}`">
                <div class="node-header">
                  <el-icon v-if="node.type === 'source'"><Connection /></el-icon>
                  <el-icon v-else-if="node.type === 'table'"><Grid /></el-icon>
                  <el-icon v-else-if="node.type === 'field'"><Key /></el-icon>
                  <el-icon v-else><Management /></el-icon>
                  <span>{{ node.label }}</span>
                </div>
                <div class="node-content">
                  <div class="node-name">{{ node.name }}</div>
                  <div class="node-detail">{{ node.detail }}</div>
                </div>
              </div>
              <div class="lineage-connections">
                <div v-for="(conn, index) in lineageConnections" :key="index" class="connection-arrow">
                  ↓
                </div>
              </div>
            </div>

            <!-- 详细信息表格 -->
            <div class="lineage-detail-table">
              <h4>血缘详细信息</h4>
              <el-table :data="lineageDetailData" border>
                <el-table-column prop="level" label="层级" width="100" />
                <el-table-column prop="type" label="类型" width="120">
                  <template #default="{ row }">
                    <el-tag :type="getLineageTypeColor(row.type)" size="small">{{ row.type }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="name" label="名称" />
                <el-table-column prop="code" label="编码" width="200" />
                <el-table-column prop="description" label="说明" />
              </el-table>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <div style="flex: 1"></div>
        <el-button @click="showMetricDetailDialog = false">关闭</el-button>
        <!-- 只在创建公式型指标时显示添加按钮 -->
        <el-button
          v-if="form.metricType === 'formula'"
          type="primary"
          @click="addMetricToFormula"
          :disabled="isMetricAdded"
        >
          <el-icon v-if="!isMetricAdded"><CirclePlus /></el-icon>
          <el-icon v-else><Check /></el-icon>
          {{ isMetricAdded ? '已添加到公式' : '添加到公式' }}
        </el-button>
        <el-button v-else type="primary" @click="editMetric(currentMetric)">
          <el-icon><Edit /></el-icon> 编辑此指标
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  ArrowLeft, Plus, Refresh, InfoFilled, QuestionFilled, User, Management,
  Grid, Connection, Link, Delete, DocumentCopy, WarningFilled, Key,
  Star, StarFilled, Edit, Histogram, TrendCharts, PieChart, CirclePlus, Check
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
// 根据路由判断是否为编辑模式
const isEdit = computed(() => !!route.params.id)
const formRef = ref(null)
const showMetricSelector = ref(false)
const userLoading = ref(false)

// 表单数据
const form = ref({
  // 基础信息
  metricName: '',
  metricCode: '',
  metricType: 'basic',
  categoryId: null,
  metricAlias: '',
  description: '',

  // 管理属性
  businessOwner: '',
  techOwner: '',
  department: [],
  businessDomain: '',
  priority: 'P1',
  securityLevel: 'internal',
  tags: [],

  // 计算口径
  tableId: null,
  sourceField: '', // 基础型：展示字段
  metricField: '', // 聚合型：聚合字段
  aggregation: 'SUM',
  groupDimensions: [], // 聚合型：分组维度
  filters: [],
  formula: '',
  relatedMetrics: [],
  enableDrillDown: true, // 公式型：是否启用下钻
  drillLevels: [], // 公式型：下钻层级配置
  currencyMode: 'fixed', // fixed: 固定币种, field: 字段币种
  fixedCurrency: 'CNY', // 固定币种值
  currencyField: '', // 币种字段名

  // 状态
  publishStatus: 'draft'
})

// 数据格式配置（新增）
const formatConfig = ref({
  dataType: 'decimal', // decimal, integer, string, date, percent
  decimalPlaces: 2,
  unit: '',
  dateFormat: 'YYYY-MM-DD'
})

// 表单验证规则
const rules = {
  metricName: [
    { required: true, message: '请输入指标名称', trigger: 'blur' }
  ],
  metricCode: [
    { required: true, message: '请输入指标编码', trigger: 'blur' },
    { pattern: /^[a-z][a-z0-9_]*$/, message: '编码只能包含小写字母、数字和下划线，且以字母开头', trigger: 'blur' }
  ],
  metricType: [
    { required: true, message: '请选择指标类型', trigger: 'change' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  businessOwner: [
    { required: true, message: '请选择业务负责人', trigger: 'change' }
  ],
  techOwner: [
    { required: true, message: '请选择技术负责人', trigger: 'change' }
  ],
  tableId: [
    { required: true, message: '请选择宽表', trigger: 'change' }
  ],
  metricField: [
    { required: true, message: '请选择指标字段', trigger: 'change' }
  ]
}

// 分类选项（树形结构）
const categoryOptions = ref([
  {
    value: 'sales',
    label: '销售分析',
    children: [
      { value: 'sales_amount', label: '销售额相关' },
      { value: 'sales_order', label: '订单相关' }
    ]
  },
  {
    value: 'user',
    label: '用户分析',
    children: [
      { value: 'user_growth', label: '用户增长' },
      { value: 'user_active', label: '用户活跃' }
    ]
  }
])

const cascaderProps = {
  value: 'value',
  label: 'label',
  children: 'children',
  checkStrictly: false,
  emitPath: false
}

// 币种列表
const currencyList = ref([
  { code: 'CNY', name: '人民币', symbol: '¥' },
  { code: 'USD', name: '美元', symbol: '$' },
  { code: 'EUR', name: '欧元', symbol: '€' },
  { code: 'GBP', name: '英镑', symbol: '£' },
  { code: 'JPY', name: '日元', symbol: '¥' },
  { code: 'HKD', name: '港币', symbol: 'HK$' }
])

// 用户列表
const userList = ref([])

// 部门树
const departmentTree = ref([
  {
    value: 'sales',
    label: '销售部',
    children: [
      { value: 'sales-east', label: '华东大区' },
      { value: 'sales-south', label: '华南大区' }
    ]
  },
  {
    value: 'product',
    label: '产品部'
  },
  {
    value: 'tech',
    label: '技术部'
  }
])

// 数据源列表
const datasourceList = ref([
  {
    id: 'mysql',
    name: 'MySQL-业务库',
    tables: [
      {
        id: 1,
        name: 'dw_sales_order_fact',
        description: '销售订单事实表',
        fields: 45,
        // 币种字段
        currencyFields: [
          { name: 'currency_code', type: 'varchar(8)', comment: '币种编码' },
          { name: 'order_currency', type: 'varchar(16)', comment: '订单币种' }
        ],
        // 公共维度（已绑定公共维度表）
        publicDimensions: [
          { id: 1, name: '日期维度', alias: 'report_date', icon: 'Calendar', isPublic: true },
          { id: 2, name: '地区维度', alias: 'region_code', icon: 'Location', isPublic: true },
          { id: 3, name: '商品类别维度', alias: 'category_id', icon: 'Goods', isPublic: true }
        ],
        // 普通维度（宽表中的其他维度字段）
        normalDimensions: [
          { id: 101, name: '店铺ID', alias: 'shop_id', type: 'bigint', isPublic: false },
          { id: 102, name: '渠道类型', alias: 'channel_type', type: 'varchar(32)', isPublic: false },
          { id: 103, name: '订单状态', alias: 'order_status', type: 'tinyint', isPublic: false }
        ],
        // 兼容旧数据结构（合并所有维度）
        dimensions: [
          { id: 1, name: '日期维度', alias: 'report_date', icon: 'Calendar', isPublic: true },
          { id: 2, name: '地区维度', alias: 'region_code', icon: 'Location', isPublic: true },
          { id: 3, name: '商品类别维度', alias: 'category_id', icon: 'Goods', isPublic: true },
          { id: 101, name: '店铺ID', alias: 'shop_id', type: 'bigint', isPublic: false },
          { id: 102, name: '渠道类型', alias: 'channel_type', type: 'varchar(32)', isPublic: false },
          { id: 103, name: '订单状态', alias: 'order_status', type: 'tinyint', isPublic: false }
        ]
      },
      {
        id: 2,
        name: 'dw_user_behavior_fact',
        description: '用户行为事实表',
        fields: 38,
        currencyFields: [
          { name: 'currency_code', type: 'varchar(8)', comment: '币种编码' }
        ],
        publicDimensions: [
          { id: 1, name: '日期维度', alias: 'behavior_date', icon: 'Calendar', isPublic: true },
          { id: 4, name: '用户维度', alias: 'user_id', icon: 'User', isPublic: true }
        ],
        normalDimensions: [
          { id: 201, name: '行为类型', alias: 'action_type', type: 'varchar(32)', isPublic: false },
          { id: 202, name: '设备类型', alias: 'device_type', type: 'varchar(16)', isPublic: false },
          { id: 203, name: '页面来源', alias: 'page_source', type: 'varchar(64)', isPublic: false }
        ],
        dimensions: [
          { id: 1, name: '日期维度', alias: 'behavior_date', icon: 'Calendar', isPublic: true },
          { id: 4, name: '用户维度', alias: 'user_id', icon: 'User', isPublic: true },
          { id: 201, name: '行为类型', alias: 'action_type', type: 'varchar(32)', isPublic: false },
          { id: 202, name: '设备类型', alias: 'device_type', type: 'varchar(16)', isPublic: false },
          { id: 203, name: '页面来源', alias: 'page_source', type: 'varchar(64)', isPublic: false }
        ]
      }
    ]
  },
  {
    id: 'hive',
    name: 'Hive-数仓',
    tables: [
      {
        id: 3,
        name: 'dwd_order_detail',
        description: 'DWD层订单明细表',
        fields: 56,
        currencyFields: [
          { name: 'currency_code', type: 'varchar(8)', comment: '币种编码' },
          { name: 'order_currency', type: 'varchar(16)', comment: '订单币种' },
          { name: 'settlement_currency', type: 'varchar(16)', comment: '结算币种' }
        ],
        publicDimensions: [
          { id: 1, name: '日期维度', alias: 'order_date', icon: 'Calendar', isPublic: true },
          { id: 2, name: '地区维度', alias: 'region_id', icon: 'Location', isPublic: true },
          { id: 3, name: '商品类别维度', alias: 'product_id', icon: 'Goods', isPublic: true }
        ],
        normalDimensions: [
          { id: 301, name: '品牌ID', alias: 'brand_id', type: 'bigint', isPublic: false },
          { id: 302, name: '供应商ID', alias: 'supplier_id', type: 'bigint', isPublic: false },
          { id: 303, name: '仓库ID', alias: 'warehouse_id', type: 'bigint', isPublic: false }
        ],
        dimensions: [
          { id: 1, name: '日期维度', alias: 'order_date', icon: 'Calendar', isPublic: true },
          { id: 2, name: '地区维度', alias: 'region_id', icon: 'Location', isPublic: true },
          { id: 3, name: '商品类别维度', alias: 'product_id', icon: 'Goods', isPublic: true },
          { id: 301, name: '品牌ID', alias: 'brand_id', type: 'bigint', isPublic: false },
          { id: 302, name: '供应商ID', alias: 'supplier_id', type: 'bigint', isPublic: false },
          { id: 303, name: '仓库ID', alias: 'warehouse_id', type: 'bigint', isPublic: false }
        ]
      }
    ]
  }
])

// 选中的宽表
const selectedTable = computed(() => {
  if (!form.value.tableId) return null
  for (const ds of datasourceList.value) {
    const table = ds.tables.find(t => t.id === form.value.tableId)
    if (table) return table
  }
  return null
})

// 可选的指标字段（数值类型）
const metricFields = computed(() => {
  if (!selectedTable.value) return []
  // 模拟字段数据
  return [
    { name: 'order_amount', type: 'decimal(18,2)', comment: '订单金额' },
    { name: 'pay_amount', type: 'decimal(18,2)', comment: '实付金额' },
    { name: 'discount_amount', type: 'decimal(18,2)', comment: '优惠金额' },
    { name: 'quantity', type: 'int', comment: '商品数量' },
    { name: 'order_count', type: 'int', comment: '订单数' }
  ]
})

// 所有字段（用于过滤条件）
const allFields = computed(() => {
  if (!selectedTable.value) return []
  return [
    ...metricFields.value,
    { name: 'report_date', type: 'date', comment: '报表日期' },
    { name: 'region_code', type: 'varchar(20)', comment: '地区编码' },
    { name: 'category_id', type: 'bigint', comment: '商品分类ID' },
    { name: 'status', type: 'tinyint', comment: '订单状态' }
  ]
})

// 公共维度列表（已绑定公共维度表）
const publicDimensions = computed(() => {
  if (!selectedTable.value) return []
  return selectedTable.value.publicDimensions || []
})

// 普通维度列表（宽表中的其他维度字段）
const normalDimensions = computed(() => {
  if (!selectedTable.value) return []
  return selectedTable.value.normalDimensions || []
})

// 可用的维度列表（合并公共维度和普通维度，用于聚合型指标）
const availableDimensions = computed(() => {
  if (!selectedTable.value) return []
  const dims = []
  // 添加公共维度
  if (selectedTable.value.publicDimensions) {
    selectedTable.value.publicDimensions.forEach(dim => {
      dims.push({
        name: dim.name,
        alias: dim.alias,
        type: 'public'
      })
    })
  }
  // 添加普通维度
  if (selectedTable.value.normalDimensions) {
    selectedTable.value.normalDimensions.forEach(dim => {
      dims.push({
        name: dim.name,
        alias: dim.alias,
        type: 'normal'
      })
    })
  }
  return dims
})

// 币种字段（从表模型中提取）
const currencyFields = computed(() => {
  if (!selectedTable.value || !selectedTable.value.currencyFields) return []
  return selectedTable.value.currencyFields
})

// 可引用的指标列表（模拟数据，实际应该从接口获取）
const metricList = ref(generateMockMetrics(100))

// 生成模拟指标数据
function generateMockMetrics(count) {
  const basicMetrics = [
    { name: '订单状态', code: 'order_status', desc: '订单当前状态字段直接展示' },
    { name: '用户等级', code: 'user_level', desc: '用户等级字段直接展示' },
    { name: '商品类型', code: 'product_type', desc: '商品类型字段直接展示' },
    { name: '支付方式', code: 'payment_method', desc: '支付方式字段直接展示' },
    { name: '配送方式', code: 'delivery_method', desc: '配送方式字段直接展示' },
    { name: '订单来源', code: 'order_source', desc: '订单来源字段直接展示' }
  ]

  const aggregatedMetrics = [
    { name: '销售额', code: 'sales_amount', desc: 'SUM(订单金额) 按日期分组' },
    { name: '订单数', code: 'order_count', desc: 'COUNT(订单ID) 按日期分组' },
    { name: '支付金额', code: 'pay_amount', desc: 'SUM(实付金额) 按日期分组' },
    { name: '退款金额', code: 'refund_amount', desc: 'SUM(退款金额) 按日期分组' },
    { name: '新增用户数', code: 'new_users', desc: 'COUNT(用户ID) 按日期分组' },
    { name: '活跃用户数', code: 'active_users', desc: 'COUNT_DISTINCT(用户ID) 按日期分组' },
    { name: '访问用户数', code: 'visit_users', desc: 'COUNT_DISTINCT(访客ID) 按日期分组' },
    { name: '付费用户数', code: 'paid_users', desc: 'COUNT_DISTINCT(付费用户ID) 按日期分组' }
  ]

  const formulaMetrics = [
    { name: '客单价', code: 'customer_price', desc: '销售额 / 订单数' },
    { name: '人均消费', code: 'avg_spend', desc: '销售额 / 付费用户数' },
    { name: '件单价', code: 'price_per_item', desc: '销售额 / 销售件数' },
    { name: '折扣率', code: 'discount_rate', desc: '优惠金额 / 原价金额' },
    { name: '转化率', code: 'conversion', desc: '转化用户 / 访问用户' },
    { name: '获客成本', code: 'cac', desc: '营销费用 / 新增用户数' },
    { name: '复购率', code: 'repurchase_rate', desc: '复购用户数 / 总用户数' },
    { name: '毛利率', code: 'gross_margin', desc: '(销售额 - 成本) / 销售额' },
    { name: 'ROI', code: 'roi', desc: '收入 / 成本' }
  ]

  const metrics = []
  let id = 1

  // 添加基础型指标
  for (let i = 0; i < 20; i++) {
    const basic = basicMetrics[i % basicMetrics.length]
    metrics.push({
      id: id++,
      name: i < basicMetrics.length ? basic.name : `${basic.name}_${Math.floor(i / basicMetrics.length) + 1}`,
      code: i < basicMetrics.length ? basic.code : `${basic.code}_${Math.floor(i / basicMetrics.length) + 1}`,
      type: 'basic',
      description: basic.desc
    })
  }

  // 添加聚合型指标
  for (let i = 0; i < 50; i++) {
    const aggregated = aggregatedMetrics[i % aggregatedMetrics.length]
    metrics.push({
      id: id++,
      name: i < aggregatedMetrics.length ? aggregated.name : `${aggregated.name}_${Math.floor(i / aggregatedMetrics.length) + 1}`,
      code: i < aggregatedMetrics.length ? aggregated.code : `${aggregated.code}_${Math.floor(i / aggregatedMetrics.length) + 1}`,
      type: 'aggregated',
      description: aggregated.desc
    })
  }

  // 添加公式型指标
  for (let i = 0; i < 30; i++) {
    const formula = formulaMetrics[i % formulaMetrics.length]
    metrics.push({
      id: id++,
      name: i < formulaMetrics.length ? formula.name : `${formula.name}_${Math.floor(i / formulaMetrics.length) + 1}`,
      code: i < formulaMetrics.length ? formula.code : `${formula.code}_${Math.floor(i / formulaMetrics.length) + 1}`,
      type: 'formula',
      description: formula.desc
    })
  }

  return metrics
}

// 公式型指标选择相关
const formulaMetricSearchKeyword = ref('')
const formulaMetricCurrentPage = ref(1)
const formulaMetricPageSize = ref(9) // 每页显示9个（3列 x 3行）

// 聚合型指标维度选择相关
const tempDimension = ref('')

// 指标详情对话框相关
const showMetricDetailDialog = ref(false)
const currentMetric = ref(null)
const detailActiveTab = ref('basic')
const previewChartType = ref('table')

// 收藏的指标ID列表
const favoriteMetrics = ref([1, 3, 5]) // 模拟已收藏的指标

// 模拟数据预览数据
const mockPreviewData = ref([
  { date: '2024-01-01', region: '华东', value: 1250000, dimension1: '线上', dimension2: '天猫' },
  { date: '2024-01-01', region: '华北', value: 980000, dimension1: '线上', dimension2: '京东' },
  { date: '2024-01-01', region: '华南', value: 1560000, dimension1: '线下', dimension2: '门店' },
  { date: '2024-01-02', region: '华东', value: 1180000, dimension1: '线上', dimension2: '天猫' },
  { date: '2024-01-02', region: '华北', value: 1020000, dimension1: '线上', dimension2: '京东' },
  { date: '2024-01-02', region: '华南', value: 1340000, dimension1: '线下', dimension2: '门店' },
  { date: '2024-01-03', region: '华东', value: 1320000, dimension1: '线上', dimension2: '天猫' },
  { date: '2024-01-03', region: '华北', value: 1150000, dimension1: '线上', dimension2: '京东' },
  { date: '2024-01-03', region: '华南', value: 1420000, dimension1: '线下', dimension2: '门店' }
])

// 血缘数据
const lineageData = ref([
  {
    id: 1,
    type: 'source',
    label: '数据源',
    name: 'MySQL-业务库',
    detail: '数据库实例'
  },
  {
    id: 2,
    type: 'table',
    label: '数据表',
    name: 'dw_sales_order_fact',
    detail: '销售订单事实表'
  },
  {
    id: 3,
    type: 'field',
    label: '字段',
    name: 'order_amount',
    detail: '订单金额字段'
  },
  {
    id: 4,
    type: 'metric',
    label: '指标',
    name: '销售额',
    detail: '基础指标'
  }
])

const lineageConnections = ref([1, 2, 3]) // 连接箭头数量

// 血缘详细信息
const lineageDetailData = ref([
  { level: 'L1', type: '数据源', name: 'MySQL-业务库', code: 'mysql_business_db', description: '业务系统数据库' },
  { level: 'L2', type: '数据表', name: 'dw_sales_order_fact', code: 't_sales_order_fact', description: '销售订单事实宽表' },
  { level: 'L3', type: '字段', name: 'order_amount', code: 'order_amount', description: '订单金额 DECIMAL(18,2)' },
  { level: 'L4', type: '指标', name: '销售额', code: 'sales_amount', description: 'SUM(order_amount) GROUP BY date' }
])

const metricSearchKeyword = ref('')

// 指标选择器标题
const metricSelectorTitle = computed(() => {
  if (form.value.metricType === 'formula') {
    return '选择引用指标'
  }
  return '选择指标'
})

// 可用的指标列表（根据当前指标类型筛选）
const availableMetricList = computed(() => {
  let list = metricList.value

  // 公式型指标可以选择所有类型的基础型、聚合型、公式型指标
  if (form.value.metricType === 'formula') {
    list = list.filter(m => m.type === 'basic' || m.type === 'aggregated' || m.type === 'formula')
  }

  // 关键词搜索
  if (metricSearchKeyword.value) {
    const keyword = metricSearchKeyword.value.toLowerCase()
    list = list.filter(m =>
      m.name.toLowerCase().includes(keyword) ||
      m.code.toLowerCase().includes(keyword) ||
      m.description.toLowerCase().includes(keyword)
    )
  }

  return list
})

// 可选指标列表（用于公式型指标选择）
const formulaMetricsList = computed(() => {
  return metricList.value.filter(m => m.type === 'basic' || m.type === 'aggregated' || m.type === 'formula')
})

// 过滤后的公式型指标列表（支持搜索）
const filteredFormulaMetrics = computed(() => {
  if (!formulaMetricSearchKeyword.value) return formulaMetricsList.value
  const keyword = formulaMetricSearchKeyword.value.toLowerCase()
  return formulaMetricsList.value.filter(m =>
    m.name.toLowerCase().includes(keyword) ||
    m.code.toLowerCase().includes(keyword) ||
    m.description.toLowerCase().includes(keyword)
  )
})

// 分页后的公式型指标列表
const paginatedFormulaMetrics = computed(() => {
  const start = (formulaMetricCurrentPage.value - 1) * formulaMetricPageSize.value
  const end = start + formulaMetricPageSize.value
  return filteredFormulaMetrics.value.slice(start, end)
})

// 检查指标是否已选中
const isMetricSelected = (metricId) => {
  return form.value.relatedMetrics.some(m => m.id === metricId)
}

// 切换指标选中状态
const toggleMetricSelection = (metric) => {
  const index = form.value.relatedMetrics.findIndex(m => m.id === metric.id)
  if (index > -1) {
    // 取消选中
    form.value.relatedMetrics.splice(index, 1)
  } else {
    // 选中指标
    form.value.relatedMetrics.push(metric)
    // 自动将指标插入到公式中
    const metricRef = `[${metric.name}]`
    if (!form.value.formula) {
      form.value.formula = metricRef
    } else {
      form.value.formula += ' + ' + metricRef
    }
  }
}

// 变更历史
const history = ref([
  { id: 1, version: 'v1.2', description: '修改过滤条件', operator: '张三', time: '2024-01-10 14:30' },
  { id: 2, version: 'v1.1', description: '修改聚合方式', operator: '李四', time: '2024-01-05 10:00' },
  { id: 3, version: 'v1.0', description: '创建指标', operator: '王五', time: '2023-12-01 09:00' }
])

// 方法
const handleBack = () => {
  router.back()
}

const handleSaveDraft = () => {
  console.log('保存草稿', form.value)
}

const handlePublish = () => {
  console.log('发布指标', form.value)
}

const generateCode = () => {
  // 简单的拼音转换映射
  const pinyinMap = {
    '销': 'xiao', '售': 'shou', '额': 'e', '订': 'ding', '单': 'dan',
    '用': 'yong', '户': 'hu', '新': 'xin', '增': 'zeng', '数': 'shu',
    '留': 'liu', '存': 'cun', '率': 'lv', '毛': 'mao', '利': 'li',
    '成': 'cheng', '本': 'ben', '价': 'jia', '均': 'jun', '环': 'huan',
    '比': 'bi', '同': 'tong', '期': 'qi', '增': 'zhang', '长': 'chang'
  }

  let code = ''
  for (let i = 0; i < form.value.metricName.length; i++) {
    const char = form.value.metricName[i]
    if (pinyinMap[char]) {
      code += pinyinMap[char] + '_'
    }
  }
  form.value.metricCode = code.replace(/_+$/, '_') + 'metric'
}

const getTypeTip = (type) => {
  const tips = {
    basic: '直接展示字段值，不做聚合。适用于订单状态、用户等级等维度属性。',
    aggregated: '按维度分组聚合计算。适用于销售额、订单数等需要聚合的指标。',
    formula: '通过公式组合其他指标计算。支持多层下钻查看明细数据。'
  }
  return tips[type] || ''
}

// 指标类型变化处理
const handleMetricTypeChange = (newType) => {
  // 切换类型时清空相关字段
  if (newType === 'basic') {
    // 基础型：清空聚合和公式相关
    form.value.metricField = ''
    form.value.aggregation = 'SUM'
    form.value.groupDimensions = []
    form.value.formula = ''
    form.value.relatedMetrics = []
  } else if (newType === 'aggregated') {
    // 聚合型：清空公式相关
    form.value.sourceField = ''
    form.value.formula = ''
    form.value.relatedMetrics = []
  } else if (newType === 'formula') {
    // 公式型：清空表和字段选择
    form.value.tableId = null
    form.value.sourceField = ''
    form.value.metricField = ''
    form.value.aggregation = 'SUM'
    form.value.groupDimensions = []
    form.value.filters = []
  }
}

const getTypeName = (type) => {
  const names = { basic: '基础型', aggregated: '聚合型', formula: '公式型' }
  return names[type] || type
}

const getTypeColor = (type) => {
  const colors = { basic: 'success', aggregated: 'warning', formula: 'danger' }
  return colors[type] || ''
}

const getTypeIcon = (type) => {
  const icons = { basic: Grid, aggregated: Histogram, formula: Management }
  return icons[type] || Grid
}

const getFieldTypeTag = (type) => {
  if (type.includes('int')) return 'primary'
  if (type.includes('decimal')) return 'success'
  if (type.includes('varchar')) return 'info'
  if (type.includes('date')) return 'warning'
  return ''
}

const searchUser = (query) => {
  // 模拟用户搜索
  userLoading.value = true
  setTimeout(() => {
    userList.value = [
      { id: 1, name: '张三' },
      { id: 2, name: '李四' },
      { id: 3, name: '王五' }
    ]
    userLoading.value = false
  }, 300)
}

// 宽表变化处理
const handleTableChange = (tableId) => {
  // 重置相关字段
  form.value.metricField = ''
  form.value.sourceField = ''
  form.value.currencyMode = 'fixed'
  form.value.fixedCurrency = 'CNY'
  form.value.currencyField = ''
  // 维度会自动从宽表识别，无需手动选择
}

// 币种模式变化处理
const handleCurrencyModeChange = (mode) => {
  if (mode === 'fixed') {
    form.value.currencyField = ''
  } else {
    form.value.fixedCurrency = 'CNY'
  }
}

const handleDataTypeChange = (dataType) => {
  // 根据数据类型重置相关配置
  if (dataType === 'decimal' || dataType === 'percent') {
    formatConfig.value.decimalPlaces = 2
  } else if (dataType === 'integer') {
    formatConfig.value.decimalPlaces = 0
  }

  if (dataType === 'date') {
    formatConfig.value.dateFormat = 'YYYY-MM-DD'
    formatConfig.value.unit = ''
  }
}

const handleMetricFieldChange = () => {
  // 根据选择的字段自动推断聚合方式
  if (form.value.metricField.includes('count')) {
    form.value.aggregation = 'COUNT'
  } else if (form.value.metricField.includes('amount')) {
    form.value.aggregation = 'SUM'
  } else if (form.value.metricField.includes('price') || form.value.metricField.includes('rate')) {
    form.value.aggregation = 'AVG'
  }
}

const addFilter = () => {
  if (!form.value.filters) {
    form.value.filters = []
  }
  form.value.filters.push({
    field: '',
    operator: '=',
    value: ''
  })
}

const removeFilter = (index) => {
  form.value.filters.splice(index, 1)
}

const generateSqlPreview = () => {
  if (!form.value.metricField || !form.value.aggregation) return ''
  return `SELECT ${form.value.aggregation}(${form.value.metricField})`
}

// 生成基础型指标的SQL
const generateBasicSql = () => {
  if (!form.value.sourceField) return '-- 请先选择表和字段'
  const tableName = selectedTable.value?.name || 'table_name'
  return `SELECT\n    ${form.value.sourceField}\nFROM ${tableName}\nLIMIT 1000`
}

// 获取维度名称
const getDimensionName = (alias) => {
  const dim = availableDimensions.value.find(d => d.alias === alias)
  return dim ? dim.name : alias
}

// 聚合型指标 - 维度操作
const addGroupDimension = () => {
  if (tempDimension.value && !form.value.groupDimensions.includes(tempDimension.value)) {
    form.value.groupDimensions.push(tempDimension.value)
    tempDimension.value = ''
  }
}

const removeGroupDimension = (index) => {
  form.value.groupDimensions.splice(index, 1)
}

// 公式型指标 - 下钻层级操作
const addDrillLevel = () => {
  if (!form.value.drillLevels) form.value.drillLevels = []
  form.value.drillLevels.push({ metricId: null })
}

const removeDrillLevel = (index) => {
  form.value.drillLevels.splice(index, 1)
}

const generateFullSql = () => {
  if (!form.value.metricField || !form.value.aggregation) return '-- 请先选择宽表和指标字段'

  let sql = `SELECT\n    ${form.value.aggregation}(${form.value.metricField}) AS ${form.value.metricCode}\nFROM ${selectedTable.value.name}`

  if (form.value.filters && form.value.filters.length > 0) {
    const conditions = form.value.filters
      .filter(f => f.field && f.operator)
      .map(f => {
        if (f.operator === 'IS NULL' || f.operator === 'IS NOT NULL') {
          return `${f.field} ${f.operator}`
        }
        return `${f.field} ${f.operator} ${f.value}`
      })
      .join('\n    AND ')
    if (conditions) {
      sql += `\nWHERE\n    ${conditions}`
    }
  }

  return sql
}

const handleCopySql = () => {
  navigator.clipboard.writeText(generateFullSql())
}

const insertOperator = (op) => {
  form.value.formula += op
}

const validateFormula = () => {
  // 验证公式逻辑
  console.log('验证公式:', form.value.formula)
}

const handleMetricSelection = (selection) => {
  // 暂存选中的指标
  window.tempMetricSelection = selection
}

const confirmMetricSelection = () => {
  if (window.tempMetricSelection) {
    form.value.relatedMetrics = [...window.tempMetricSelection]
    // 生成公式
    const metricRefs = window.tempMetricSelection.map(m => `[${m.name}]`)
    form.value.formula = metricRefs.join(' + ')
  }
  showMetricSelector.value = false
}

const removeRelatedMetric = (metricId) => {
  form.value.relatedMetrics = form.value.relatedMetrics.filter(m => m.id !== metricId)
}

// 判断指标是否已收藏
const isMetricFavorited = (metricId) => {
  return favoriteMetrics.value.includes(metricId)
}

// 切换指标收藏状态
const toggleMetricFavorite = (metric) => {
  const index = favoriteMetrics.value.indexOf(metric.id)
  if (index > -1) {
    favoriteMetrics.value.splice(index, 1)
  } else {
    favoriteMetrics.value.push(metric.id)
  }
  // TODO: 调用API保存收藏状态
}

// 显示指标详情
const showMetricDetail = (metric) => {
  currentMetric.value = metric
  detailActiveTab.value = 'basic'
  previewChartType.value = 'table'
  showMetricDetailDialog.value = true
}

// 判断当前查看的指标是否已添加到公式
const isMetricAdded = computed(() => {
  if (!currentMetric.value) return false
  return form.value.relatedMetrics.some(m => m.id === currentMetric.value.id)
})

// 添加指标到公式
const addMetricToFormula = () => {
  if (!currentMetric.value) return

  const metric = currentMetric.value
  const exists = form.value.relatedMetrics.some(m => m.id === metric.id)

  if (!exists) {
    form.value.relatedMetrics.push(metric)
    // 自动添加到公式
    const metricRef = `[${metric.name}]`
    if (!form.value.formula) {
      form.value.formula = metricRef
    } else {
      form.value.formula += ` + ${metricRef}`
    }
  }

  showMetricDetailDialog.value = false
}

// 直接添加指标到公式（不弹出对话框）
const addMetricToFormulaDirect = (metric) => {
  if (!metric) return

  const exists = form.value.relatedMetrics.some(m => m.id === metric.id)

  if (!exists) {
    form.value.relatedMetrics.push(metric)
    // 自动添加到公式
    const metricRef = `[${metric.name}]`
    if (!form.value.formula) {
      form.value.formula = metricRef
    } else {
      form.value.formula += ` + ${metricRef}`
    }
  }
}

// 编辑指标 - 将指标数据加载到表单
const editMetric = (metric) => {
  // 关闭详情对话框
  showMetricDetailDialog.value = false

  // 将指标数据加载到表单（模拟数据）
  form.value.metricName = metric.name
  form.value.metricCode = metric.code
  form.value.metricType = metric.type
  form.value.description = metric.description

  // TODO: 从接口加载完整的指标数据
  // 实际应该调用接口获取完整的指标数据

  // 滚动到顶部
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

// 获取血缘类型颜色
const getLineageTypeColor = (type) => {
  const colors = {
    '数据源': 'danger',
    '数据表': 'warning',
    '字段': 'info',
    '指标': 'success'
  }
  return colors[type] || ''
}

onMounted(() => {
  // 加载表单数据（如果是编辑模式）
  if (isEdit.value) {
    // TODO: 从接口加载指标数据
  }
})

// 监听公式型指标搜索，重置页码
watch(formulaMetricSearchKeyword, () => {
  formulaMetricCurrentPage.value = 1
})
</script>

<style scoped>
.metric-edit-container {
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

.content-layout {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 20px;
  flex: 1;
  overflow: hidden;
}

/* 左侧表单区域 */
.form-sections {
  overflow-y: auto;
  padding-right: 8px;
}

.form-section {
  background: #fff;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 20px;
  border-bottom: 1px solid #f1f5f9;
}

.section-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.section-icon {
  font-size: 18px;
  color: #64748b;
}

.section-tip {
  margin-left: auto;
  font-size: 12px;
  color: #10b981;
}

.section-body {
  padding: 20px;
}

/* 模式描述 */
.mode-description {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  margin-bottom: 20px;
  background: #f0f9ff;
  border: 1px solid #bae6fd;
  border-radius: 6px;
  font-size: 13px;
  color: #0369a1;
}

.form-tip {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

/* SQL预览 */
.sql-preview {
  margin-top: 8px;
  padding: 8px 12px;
  background: #f8fafc;
  border-radius: 4px;
}

.sql-preview code {
  font-family: 'Courier New', monospace;
  font-size: 13px;
  color: #0f766e;
}

.sql-preview-box {
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  overflow: hidden;
}

.sql-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
  font-size: 13px;
  font-weight: 500;
}

.sql-content {
  margin: 0;
  padding: 12px;
  background: #1e293b;
  color: #e2e8f0;
  font-family: 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.6;
  overflow-x: auto;
}

/* 数据格式配置 */
.format-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.format-label {
  font-size: 13px;
  color: #64748b;
  font-weight: 500;
}

/* 过滤条件构建器 */
.filter-builder {
  width: 100%;
}

.filter-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 8px;
}

.filter-item {
  display: flex;
  gap: 8px;
}

/* 公式构建器 */
.formula-builder {
  width: 100%;
}

.formula-input {
  margin-bottom: 8px;
}

.formula-toolbar {
  display: flex;
  justify-content: space-between;
}

/* 维度配置 */
.dimension-config {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

/* 维度组 */
.dimension-group {
  margin-bottom: 16px;
}

.group-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e2e8f0;
}

.group-header h4 {
  font-size: 14px;
  font-weight: 600;
  color: #475569;
  margin: 0;
}

.dimension-count {
  margin-left: auto;
  font-size: 12px;
  color: #64748b;
}

/* 维度网格 */
.dimension-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 12px;
}

.dimension-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: #fff;
  transition: all 0.2s;
}

.dimension-item.readonly {
  cursor: default;
}

.dimension-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.dimension-item.normal {
  background: #f8fafc;
}

.dimension-info {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
}

.dimension-icon {
  font-size: 20px;
  color: #64748b;
}

.dimension-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.dimension-name {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}

.dimension-alias {
  font-size: 12px;
  color: #94a3b8;
  font-family: 'Courier New', monospace;
}

/* 维度汇总提示 */
.dimension-summary {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 12px 16px;
  margin-top: 16px;
  background: #f0fdf4;
  border: 1px solid #bbf7d0;
  border-radius: 6px;
  font-size: 13px;
  color: #166534;
}

.dimension-summary strong {
  color: #15803d;
  font-weight: 600;
}

/* 关联指标 */
.related-metrics {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.metric-tag {
  padding: 6px 12px;
}

/* 指标选择器容器 */
.metric-selector-container {
  width: 100%;
}

/* 搜索和统计区域 */
.selector-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.search-input {
  flex: 1;
}

.selector-stats {
  font-size: 13px;
  color: #64748b;
  white-space: nowrap;
}

.selector-stats strong {
  color: #1e293b;
  font-weight: 600;
}

/* 指标列表容器 */
.metrics-list-container {
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 16px;
  background: #f8fafc;
}

/* 可选指标列表 */
.available-metrics {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

@media (min-width: 1400px) {
  .available-metrics {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 768px) {
  .available-metrics {
    grid-template-columns: repeat(2, 1fr);
  }
  .selector-header {
    flex-direction: column;
    align-items: stretch;
  }
}

.metric-select-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  background: #fff;
  min-height: 80px;
}

.metric-select-item:hover {
  border-color: #cbd5e1;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transform: translateY(-1px);
}

.metric-select-item.selected {
  border-color: #3b82f6;
  background: #eff6ff;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.metric-item-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
  min-width: 0;
}

.metric-item-name {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  line-height: 1.4;
}

.metric-item-code {
  font-size: 12px;
  color: #64748b;
  font-family: 'Courier New', monospace;
  word-break: break-all;
}

.metric-item-desc {
  font-size: 11px;
  color: #94a3b8;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 指标分页 */
.metric-pagination {
  display: flex;
  justify-content: center;
  padding-top: 16px;
  border-top: 1px solid #e2e8f0;
  margin-top: 0;
}

.metric-pagination :deep(.el-pagination) {
  justify-content: center;
}

/* 下拉选项样式 */
.table-option {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.table-name {
  font-weight: 500;
}

.table-desc {
  font-size: 12px;
  color: #94a3b8;
}

.field-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.field-name {
  font-weight: 500;
  font-family: 'Courier New', monospace;
}

.field-comment {
  margin-left: auto;
  font-size: 12px;
  color: #94a3b8;
}

/* 右侧信息面板 */
.info-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow-y: auto;
}

.info-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f1f5f9;
}

.card-header h4 {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.card-body {
  padding: 16px;
}

/* 指标预览 */
.metric-preview {
  text-align: center;
}

.preview-name {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 4px;
}

.preview-code {
  font-size: 12px;
  color: #94a3b8;
  font-family: 'Courier New', monospace;
  margin-bottom: 12px;
}

.preview-formula code,
.preview-sql code {
  display: block;
  padding: 8px;
  background: #f8fafc;
  border-radius: 4px;
  font-size: 12px;
  color: #0f766e;
  text-align: left;
  margin-top: 8px;
}

/* 预览内容区域 */
.preview-content {
  margin-top: 12px;
  text-align: left;
}

.preview-basic,
.preview-aggregated,
.preview-formula {
  padding: 12px;
  background: #f8fafc;
  border-radius: 6px;
}

.preview-basic .line,
.preview-aggregated .line {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.preview-basic .line:last-child,
.preview-aggregated .line:last-child {
  margin-bottom: 0;
}

.preview-basic .label,
.preview-aggregated .label {
  font-size: 12px;
  color: #64748b;
  margin-right: 8px;
  min-width: 80px;
}

.preview-basic code,
.preview-aggregated code {
  padding: 4px 8px;
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  font-size: 12px;
  color: #0f766e;
  font-family: 'Courier New', monospace;
}

/* 依赖列表 */
.dependency-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dependency-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #64748b;
}

/* 历史记录 */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-item {
  display: flex;
  gap: 12px;
}

.history-version {
  padding: 4px 8px;
  background: #f1f5f9;
  border-radius: 4px;
  font-size: 12px;
  color: #64748b;
  font-weight: 500;
}

.history-content {
  flex: 1;
}

.history-desc {
  font-size: 13px;
  color: #1e293b;
  margin-bottom: 4px;
}

.history-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #94a3b8;
}

/* 指标选择器 */
.metric-selector {
  height: 100%;
}

/* 指标卡片操作按钮 */
.metric-item-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
  margin-left: 8px;
}

.action-icon {
  font-size: 18px;
  color: #94a3b8;
  cursor: pointer;
  transition: all 0.2s;
  padding: 4px;
  border-radius: 4px;
}

.action-icon:hover {
  color: #64748b;
  background: #f1f5f9;
}

.action-icon.favorited {
  color: #f59e0b;
}

.action-icon.edit-icon {
  color: #3b82f6;
}

.action-icon.edit-icon:hover {
  color: #2563eb;
  background: #dbeafe;
}

.metric-item-actions .check-icon {
  font-size: 20px;
  color: #10b981;
  margin-left: 0;
}

.metric-item-actions .uncheck-icon {
  font-size: 20px;
  color: #cbd5e1;
  margin-left: 0;
}

/* 指标详情对话框 */
.detail-basic,
.detail-preview,
.detail-lineage {
  padding: 16px;
}

.chart-type-selector {
  margin-bottom: 16px;
  display: flex;
  gap: 8px;
}

.preview-table {
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  overflow: hidden;
}

.chart-container {
  background: #fff;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
}

/* 血缘图样式 */
.lineage-graph {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24px;
  margin-bottom: 32px;
  padding: 24px;
  background: #f8fafc;
  border-radius: 8px;
}

.lineage-node {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 24px;
  background: #fff;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  min-width: 400px;
  transition: all 0.3s;
}

.lineage-node:hover {
  border-color: #3b82f6;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.15);
  transform: translateY(-2px);
}

.lineage-node.node-source {
  border-color: #ef4444;
}

.lineage-node.node-table {
  border-color: #f59e0b;
}

.lineage-node.node-field {
  border-color: #6366f1;
}

.lineage-node.node-metric {
  border-color: #10b981;
}

.node-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #64748b;
  font-weight: 500;
}

.node-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.node-name {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.node-detail {
  font-size: 12px;
  color: #94a3b8;
}

.connection-arrow {
  font-size: 32px;
  color: #cbd5e1;
  line-height: 1;
}

.lineage-detail-table {
  margin-top: 24px;
}

.lineage-detail-table h4 {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 16px 0;
}

/* 维度选择器样式 */
.dimension-selector {
  width: 100%;
}

/* 下钻配置样式 */
.drill-down-config {
  padding: 12px;
  background: #f8fafc;
  border-radius: 6px;
}

.drill-levels {
  padding: 16px;
  background: #f1f5f9;
  border-radius: 6px;
}

.level-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-weight: 500;
}

.level-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.level-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.level-order {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #3b82f6;
  color: #fff;
  border-radius: 50%;
  font-weight: 600;
}

/* 指标标签中的图标 */
.metric-type-icon {
  font-size: 14px;
}

/* 指标项头部 */
.metric-item-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 币种配置样式 */
.currency-config {
  width: 100%;
}

.currency-fixed,
.currency-field {
  margin-top: 12px;
}

</style>
