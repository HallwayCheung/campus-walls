import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { isBanned, isAdmin, isSuperAdmin, getRoleInfo } from '../utils/permission'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  const role = computed(() => {
    const r = userInfo.value?.role
    // role 可能是字符串或数字，统一转为数字
    if (r === undefined || r === null) return 0
    return Number(r)
  })
  const roleInfo = computed(() => getRoleInfo(role.value))
  const userIsAdmin = computed(() => isAdmin(role.value))
  const userIsSuperAdmin = computed(() => isSuperAdmin(role.value))
  const userIsBanned = computed(() => isBanned(role.value))
  const userId = computed(() => userInfo.value?.id)
  // 后端 nickname 即前端 username
  const username = computed(() => userInfo.value?.nickname || '')

  function setToken(t) {
    token.value = t
    if (t) {
      localStorage.setItem('token', t)
    } else {
      localStorage.removeItem('token')
    }
  }

  function setUserInfo(info) {
    userInfo.value = info
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  return {
    token, userInfo, role, roleInfo, username,
    userIsAdmin, userIsSuperAdmin, userIsBanned, userId,
    setToken, setUserInfo, logout
  }
})
