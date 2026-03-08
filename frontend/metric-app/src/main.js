import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import 'element-plus/dist/index.css'
import '@/styles/element-theme.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import router from './router'
import App from './App.vue'

// 样式配置系统
import { useStyleConfigStore } from '@/stores/styleConfig'

const app = createApp(App)
const pinia = createPinia()

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(pinia)
app.use(router)
app.use(ElementPlus, { locale: zhCn })

// 初始化样式配置系统
// 必须在mount之前执行，确保CSS变量在组件渲染前应用
const initStyleConfig = async () => {
  try {
    const styleConfigStore = useStyleConfigStore()
    console.log('[Main] 正在初始化样式配置系统...')
    await styleConfigStore.loadConfigs()
    console.log('[Main] 样式配置系统初始化完成')
  } catch (err) {
    console.error('[Main] 样式配置系统初始化失败:', err)
    // 失败时继续运行，使用默认样式
  }
}

// 同步初始化样式配置
await initStyleConfig()

app.mount('#app')
