import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

/**
 * 应用全局状态Store
 * 管理应用级别的UI状态，如loading、sidebar、theme等
 */
export const useAppStore = defineStore('app', () => {
  // 状态
  const isLoading = ref(false)
  const globalLoading = ref(false) // 全局loading（页面切换）
  const sidebarCollapsed = ref(false)
  const breadcrumb = ref([])
  const pageTitle = ref('')
  const notifications = ref([])

  // 计算属性
  const hasBreadcrumb = computed(() => breadcrumb.value.length > 0)
  const unreadNotificationCount = computed(() =>
    notifications.value.filter(n => !n.read).length
  )

  /**
   * 设置全局loading状态
   */
  function setGlobalLoading(loading) {
    globalLoading.value = loading
  }

  /**
   * 设置页面loading状态
   */
  function setLoading(loading) {
    isLoading.value = loading
  }

  /**
   * 切换sidebar折叠状态
   */
  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  /**
   * 设置sidebar折叠状态
   */
  function setSidebarCollapsed(collapsed) {
    sidebarCollapsed.value = collapsed
  }

  /**
   * 设置面包屑导航
   */
  function setBreadcrumb(items) {
    breadcrumb.value = items || []
  }

  /**
   * 添加面包屑项
   */
  function pushBreadcrumb(item) {
    breadcrumb.value.push(item)
  }

  /**
   * 设置页面标题
   */
  function setPageTitle(title) {
    pageTitle.value = title
    // 更新document title
    if (title) {
      document.title = `${title} - PRS指标定义系统`
    } else {
      document.title = 'PRS指标定义系统'
    }
  }

  /**
   * 添加通知
   */
  function addNotification(notification) {
    const id = Date.now()
    notifications.value.push({
      id,
      read: false,
      timestamp: new Date(),
      ...notification
    })
    return id
  }

  /**
   * 标记通知为已读
   */
  function markNotificationRead(id) {
    const notification = notifications.value.find(n => n.id === id)
    if (notification) {
      notification.read = true
    }
  }

  /**
   * 删除通知
   */
  function removeNotification(id) {
    const index = notifications.value.findIndex(n => n.id === id)
    if (index > -1) {
      notifications.value.splice(index, 1)
    }
  }

  /**
   * 清除所有通知
   */
  function clearNotifications() {
    notifications.value = []
  }

  /**
   * 标记所有通知为已读
   */
  function markAllNotificationsRead() {
    notifications.value.forEach(n => {
      n.read = true
    })
  }

  return {
    // 状态
    isLoading,
    globalLoading,
    sidebarCollapsed,
    breadcrumb,
    pageTitle,
    notifications,

    // 计算属性
    hasBreadcrumb,
    unreadNotificationCount,

    // 方法
    setGlobalLoading,
    setLoading,
    toggleSidebar,
    setSidebarCollapsed,
    setBreadcrumb,
    pushBreadcrumb,
    setPageTitle,
    addNotification,
    markNotificationRead,
    removeNotification,
    clearNotifications,
    markAllNotificationsRead
  }
})
