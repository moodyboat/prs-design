import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

/**
 * 用户状态管理Store
 * 管理当前登录用户信息和权限
 */
export const useUserStore = defineStore('user', () => {
  // 状态
  const currentUser = ref(null)
  const username = ref('admin') // 默认用户
  const permissions = ref([])
  const isLoading = ref(false)

  // 计算属性
  const isAuthenticated = computed(() => !!username.value)
  const displayName = computed(() => {
    return currentUser.value?.displayName || username.value || '访客'
  })

  /**
   * 设置当前用户
   */
  function setUser(user) {
    currentUser.value = user
    if (user?.username) {
      username.value = user.username
    }
  }

  /**
   * 设置用户名
   */
  function setUsername(name) {
    username.value = name
  }

  /**
   * 设置权限列表
   */
  function setPermissions(perms) {
    permissions.value = perms
  }

  /**
   * 检查是否有指定权限
   */
  function hasPermission(permission) {
    return permissions.value.includes(permission)
  }

  /**
   * 登出
   */
  function logout() {
    currentUser.value = null
    username.value = 'admin'
    permissions.value = []
  }

  return {
    // 状态
    currentUser,
    username,
    permissions,
    isLoading,

    // 计算属性
    isAuthenticated,
    displayName,

    // 方法
    setUser,
    setUsername,
    setPermissions,
    hasPermission,
    logout
  }
})
