<template>
  <div class="system-config">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>系统配置</span>
          <el-button type="primary" @click="handleSave">
            <el-icon><Check /></el-icon>
            保存配置
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本配置" name="basic">
          <el-form :model="config" label-width="150px">
            <el-form-item label="系统名称">
              <el-input v-model="config.systemName" style="width: 400px" />
            </el-form-item>
            <el-form-item label="系统简称">
              <el-input v-model="config.systemShortName" style="width: 400px" />
            </el-form-item>
            <el-form-item label="系统Logo">
              <el-upload
                action="#"
                :auto-upload="false"
                :show-file-list="false"
                :on-change="handleLogoChange"
              >
                <el-button>选择图片</el-button>
              </el-upload>
              <div v-if="config.logo" style="margin-top: 10px">
                <img :src="config.logo" style="max-height: 60px" />
              </div>
            </el-form-item>
            <el-form-item label="系统描述">
              <el-input v-model="config.description" type="textarea" :rows="3" style="width: 500px" />
            </el-form-item>
            <el-form-item label="版权信息">
              <el-input v-model="config.copyright" style="width: 400px" />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="安全配置" name="security">
          <el-form :model="config.security" label-width="200px">
            <el-form-item label="密码最小长度">
              <el-input-number v-model="config.security.minPasswordLength" :min="6" :max="20" />
            </el-form-item>
            <el-form-item label="密码过期天数">
              <el-input-number v-model="config.security.passwordExpireDays" :min="0" :max="365" />
              <span style="margin-left: 10px; color: #909399">设置为0表示永不过期</span>
            </el-form-item>
            <el-form-item label="登录失败锁定次数">
              <el-input-number v-model="config.security.lockoutThreshold" :min="3" :max="10" />
            </el-form-item>
            <el-form-item label="会话超时时间(分钟)">
              <el-input-number v-model="config.security.sessionTimeout" :min="15" :max="480" />
            </el-form-item>
            <el-form-item label="启用验证码">
              <el-switch v-model="config.security.enableCaptcha" />
            </el-form-item>
            <el-form-item label="启用双因素认证">
              <el-switch v-model="config.security.enableTwoFactor" />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="邮件配置" name="email">
          <el-form :model="config.email" label-width="150px">
            <el-form-item label="SMTP服务器">
              <el-input v-model="config.email.smtpHost" style="width: 400px" />
            </el-form-item>
            <el-form-item label="SMTP端口">
              <el-input-number v-model="config.email.smtpPort" :min="1" :max="65535" />
            </el-form-item>
            <el-form-item label="发件人邮箱">
              <el-input v-model="config.email.fromAddress" style="width: 400px" />
            </el-form-item>
            <el-form-item label="用户名">
              <el-input v-model="config.email.username" style="width: 300px" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="config.email.password" type="password" style="width: 300px" />
            </el-form-item>
            <el-form-item label="启用SSL">
              <el-switch v-model="config.email.enableSsl" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleTestEmail">发送测试邮件</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="其他配置" name="other">
          <el-form :model="config.other" label-width="200px">
            <el-form-item label="数据保留天数">
              <el-input-number v-model="config.other.dataRetentionDays" :min="30" :max="3650" />
              <span style="margin-left: 10px; color: #909399">日志、历史数据保留时间</span>
            </el-form-item>
            <el-form-item label="最大上传文件大小(MB)">
              <el-input-number v-model="config.other.maxUploadSize" :min="1" :max="500" />
            </el-form-item>
            <el-form-item label="启用系统日志">
              <el-switch v-model="config.other.enableSystemLog" />
            </el-form-item>
            <el-form-item label="启用操作审计">
              <el-switch v-model="config.other.enableAuditLog" />
            </el-form-item>
            <el-form-item label="系统维护模式">
              <el-switch v-model="config.other.maintenanceMode" />
              <span style="margin-left: 10px; color: #f56c6c">开启后普通用户无法访问</span>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Check } from '@element-plus/icons-vue'

const activeTab = ref('basic')

const config = ref({
  systemName: '企业集团穿透式监管智能分析平台',
  systemShortName: '监管平台',
  logo: '',
  description: '企业集团穿透式监管智能分析平台',
  copyright: '© 2024 XX集团',
  security: {
    minPasswordLength: 8,
    passwordExpireDays: 90,
    lockoutThreshold: 5,
    sessionTimeout: 120,
    enableCaptcha: true,
    enableTwoFactor: false
  },
  email: {
    smtpHost: 'smtp.example.com',
    smtpPort: 465,
    fromAddress: 'noreply@example.com',
    username: '',
    password: '',
    enableSsl: true
  },
  other: {
    dataRetentionDays: 365,
    maxUploadSize: 100,
    enableSystemLog: true,
    enableAuditLog: true,
    maintenanceMode: false
  }
})

const handleSave = () => {
  ElMessage.success('配置保存成功')
}

const handleLogoChange = (file) => {
  ElMessage.success('Logo上传成功')
}

const handleTestEmail = () => {
  ElMessage.success('测试邮件已发送')
}
</script>

<style scoped lang="scss">
.system-config {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
