import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getToken, setToken, removeToken, getUserInfo, setUserInfo, removeUserInfo } from '../utils/storage'
import { isAdmin, isSuperAdmin, isBanned, getRoleInfo } from '../utils/permission'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const userInfo = ref(getUserInfo())

  const role = computed(() => Number(userInfo.value?.role ?? 0))
  const userId = computed(() => userInfo.value?.id)
  const username = computed(() => userInfo.value?.nickname || userInfo.value?.username || '')
  const userIsAdmin = computed(() => isAdmin(role.value))
  const userIsSuperAdmin = computed(() => isSuperAdmin(role.value))
  const userIsBanned = computed(() => isBanned(role.value))
  const roleInfo = computed(() => getRoleInfo(role.value))

  function setTokenAction(t) {
    token.value = t
    setToken(t)
  }

  function setUserInfoAction(info) {
    userInfo.value = info
    setUserInfo(info)
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    removeToken()
    removeUserInfo()
  }

  return {
    token, userInfo, role, userId, username,
    userIsAdmin, userIsSuperAdmin, userIsBanned, roleInfo,
    setToken: setTokenAction,
    setUserInfo: setUserInfoAction,
    logout,
  }
})
