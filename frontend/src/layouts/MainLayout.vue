<template>
  <el-container class="layout-container">
    <!-- 顶部导航栏 -->
    <el-header class="header" height="64px">
      <div class="header-left">
        <div class="logo" @click="$router.push('/dashboard')">
          <div class="logo-icon">
            <el-icon :size="20"><School /></el-icon>
          </div>
          <span class="logo-text">校园墙</span>
        </div>
      </div>

      <div class="header-center">
        <el-breadcrumb separator="/" class="breadcrumb">
          <el-breadcrumb-item :to="{ path: '/dashboard' }">工作台</el-breadcrumb-item>
          <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <div class="header-right">
        <!-- 通知铃铛 -->
        <el-popover placement="bottom-end" :width="340" trigger="click">
          <template #reference>
            <div class="header-icon-btn">
              <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
                <el-icon :size="18"><Bell /></el-icon>
              </el-badge>
            </div>
          </template>
          <div class="notification-popover">
            <div class="notification-popover-header">
              <span class="notification-popover-title">消息通知</span>
              <el-button text type="primary" size="small" @click="$router.push('/notifications')">
                查看全部
              </el-button>
            </div>
            <el-empty v-if="unreadCount === 0" description="暂无未读消息" :image-size="60" />
            <div v-else class="notification-popover-hint">
              你有 <strong>{{ unreadCount }}</strong> 条未读消息
            </div>
          </div>
        </el-popover>

        <!-- 用户信息 -->
        <el-dropdown @command="handleCommand" trigger="click">
          <div class="user-info">
            <el-avatar :size="36" :src="userStore.userInfo?.avatar" class="user-avatar">
              {{ (userStore.userInfo?.nickname || 'U').charAt(0) }}
            </el-avatar>
            <div class="user-details">
              <span class="user-name">{{ userStore.username || '用户' }}</span>
              <el-tag :type="userStore.roleInfo.type" size="small" effect="light" round class="role-tag">
                {{ userStore.roleInfo.text }}
              </el-tag>
            </div>
            <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>个人中心
              </el-dropdown-item>
              <el-dropdown-item command="points">
                <el-icon><Coin /></el-icon>我的积分
              </el-dropdown-item>
              <el-dropdown-item command="collections">
                <el-icon><Star /></el-icon>我的收藏
              </el-dropdown-item>
              <el-dropdown-item command="users" divided>
                <el-icon><Search /></el-icon>查找用户
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <el-container class="body-container">
      <!-- 侧边栏 -->
      <el-aside :width="isCollapse ? '68px' : '240px'" class="aside">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :router="true"
          :collapse-transition="false"
          class="side-menu"
        >
          <template v-for="item in menuItems" :key="item.path">
            <div v-if="item.divider" class="sidebar-divider">
              <span v-if="!isCollapse" class="divider-label">管理功能</span>
            </div>
            <el-menu-item v-else :index="item.path" class="menu-item">
              <div class="menu-icon-wrapper">
                <el-icon :size="18"><component :is="item.icon" /></el-icon>
              </div>
              <template #title>
                <span>{{ item.title }}</span>
                <el-badge
                  v-if="item.badge && item.badge > 0"
                  :value="item.badge"
                  class="menu-badge"
                />
              </template>
            </el-menu-item>
          </template>
        </el-menu>

        <!-- 收起按钮 -->
        <div class="collapse-toggle" @click="isCollapse = !isCollapse">
          <el-icon v-if="isCollapse" :size="16"><DArrowRight /></el-icon>
          <el-icon v-else :size="16"><DArrowLeft /></el-icon>
          <span v-if="!isCollapse" class="collapse-text">收起菜单</span>
        </div>
      </el-aside>

      <!-- 主内容区 -->
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { userApi, notificationsApi } from '../api'
import {
  Bell, School, ArrowDown, User, Coin, Star, SwitchButton,
  DArrowLeft, DArrowRight, ChatDotRound, List, Calendar,
  WarningFilled, Setting, Monitor, Search
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)
const unreadCount = ref(0)

const allMenuItems = [
  { path: '/dashboard', title: '工作台', icon: 'Monitor', admin: false },
  { path: '/posts', title: '帖子管理', icon: 'ChatDotRound', admin: false },
  { path: '/tasks', title: '任务大厅', icon: 'List', admin: false },
  { path: '/events', title: '校园活动', icon: 'Calendar', admin: false },
  { path: '/collections', title: '我的收藏', icon: 'Star', admin: false },
  { path: '/notifications', title: '消息通知', icon: 'Bell', admin: false, badge: unreadCount },
  { path: '/points', title: '我的积分', icon: 'Coin', admin: false },
  { path: '/users', title: '查找用户', icon: 'Search', admin: false },
  { path: 'divider', title: '', admin: true, divider: true },
  { path: '/reports', title: '举报管理', icon: 'WarningFilled', admin: true },
]

const menuItems = computed(() => {
  return allMenuItems.filter(item => {
    if (item.admin) return userStore.userIsAdmin
    return true
  })
})

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/dashboard')) return '/dashboard'
  if (path.startsWith('/posts')) return '/posts'
  if (path.startsWith('/tasks')) return '/tasks'
  if (path.startsWith('/events')) return '/events'
  if (path.startsWith('/collections')) return '/collections'
  if (path.startsWith('/notifications')) return '/notifications'
  if (path.startsWith('/points')) return '/points'
  if (path.startsWith('/reports')) return '/reports'
  if (path.startsWith('/users')) return '/users'
  return path
})

const currentTitle = computed(() => {
  const matched = route.matched
  for (let i = matched.length - 1; i >= 0; i--) {
    if (matched[i].meta?.title) return matched[i].meta.title
  }
  return ''
})

async function fetchUserInfo() {
  try {
    const token = localStorage.getItem('token')
    if (token) {
      const payload = JSON.parse(atob(token.split('.')[1]))
      const userId = payload.sub
      const res = await userApi.getUser(userId)
      userStore.setUserInfo(res.data)
    }
  } catch (e) {
    console.error('获取用户信息失败', e)
  }
}

async function fetchUnreadCount() {
  try {
    const res = await notificationsApi.unreadCount()
    unreadCount.value = res.data || 0
  } catch (e) {
    // ignore
  }
}

async function handleCommand(command) {
  switch (command) {
    case 'profile': router.push('/profile'); break
    case 'points': router.push('/points'); break
    case 'collections': router.push('/collections'); break
    case 'users': router.push('/users'); break
    case 'logout':
      try { await userApi.logout() } catch (e) { /* ignore */ }
      userStore.logout()
      router.push('/login')
      ElMessage.success('已退出登录')
      break
  }
}

// 定时刷新未读数
let unreadTimer = null
onMounted(() => {
  fetchUserInfo()
  fetchUnreadCount()
  unreadTimer = setInterval(fetchUnreadCount, 60000)
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  background: var(--color-bg-page);
}

/* ===== 顶部导航 ===== */
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--color-bg-header);
  color: #fff;
  padding: 0 28px;
  box-shadow: 0 2px 16px rgba(79, 70, 229, 0.25), 0 1px 3px rgba(0, 0, 0, 0.08);
  z-index: 10;
  position: relative;
}

.header::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
}

.header-left {
  display: flex;
  align-items: center;
  min-width: 200px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.logo:hover {
  opacity: 0.9;
}

.logo-icon {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.logo-text {
  font-size: 19px;
  font-weight: 800;
  letter-spacing: 1px;
  text-shadow: 0 1px 2px rgba(0,0,0,0.1);
}

.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
}

.breadcrumb :deep(.el-breadcrumb__inner),
.breadcrumb :deep(.el-breadcrumb__separator) {
  color: rgba(255, 255, 255, 0.8) !important;
  font-weight: 400 !important;
}

.breadcrumb :deep(.el-breadcrumb__inner.is-link:hover) {
  color: #fff !important;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 200px;
  justify-content: flex-end;
}

.header-icon-btn {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background 0.2s;
  color: rgba(255, 255, 255, 0.9);
}

.header-icon-btn:hover {
  background: rgba(255, 255, 255, 0.15);
}

.notification-badge :deep(.el-badge__content) {
  border: none;
  background: var(--color-danger);
  box-shadow: 0 2px 6px rgba(220, 38, 38, 0.4);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  color: #fff;
  padding: 6px 12px;
  border-radius: 12px;
  transition: background 0.2s;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.12);
}

.user-avatar {
  border: 2px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  font-size: 13px;
  font-weight: 600;
  line-height: 1.2;
}

.role-tag {
  transform: scale(0.85);
  transform-origin: left center;
  margin-left: -2px;
}

.dropdown-arrow {
  font-size: 12px;
  opacity: 0.6;
  transition: transform 0.2s;
}

/* ===== 侧边栏 ===== */
.body-container {
  height: calc(100vh - 64px);
}

.aside {
  background: var(--color-bg-sidebar);
  transition: width 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  position: relative;
  z-index: 5;
}

.aside::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 1px;
  background: linear-gradient(180deg, rgba(79,70,229,0.3) 0%, rgba(79,70,229,0.05) 100%);
}

.side-menu {
  border-right: none !important;
  flex: 1;
  padding: 10px 8px;
  background: transparent !important;
}

.side-menu :deep(.el-menu-item) {
  border-radius: 10px;
  margin-bottom: 2px;
  height: 44px;
  line-height: 44px;
  color: rgba(255, 255, 255, 0.55);
  transition: all 0.2s ease;
}

.side-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.06) !important;
  color: rgba(255, 255, 255, 0.85);
}

.side-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light)) !important;
  color: #fff !important;
  box-shadow: 0 4px 12px rgba(124, 58, 237, 0.35);
}

.side-menu :deep(.el-menu-item .el-icon) {
  margin-right: 10px;
}

.menu-icon-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
}

.sidebar-divider {
  height: 1px;
  background: rgba(255, 255, 255, 0.06);
  margin: 10px 16px;
  position: relative;
}

.divider-label {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: var(--color-bg-sidebar);
  padding: 0 8px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.25);
  white-space: nowrap;
}

.menu-badge {
  margin-left: 8px;
}

.collapse-toggle {
  padding: 14px 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: rgba(255, 255, 255, 0.35);
  cursor: pointer;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
  transition: all 0.2s;
}

.collapse-toggle:hover {
  color: rgba(255, 255, 255, 0.7);
  background: rgba(255, 255, 255, 0.03);
}

.collapse-text {
  font-size: 12px;
}

/* ===== 主内容区 ===== */
.main-content {
  background: var(--color-bg-page);
  padding: 28px;
  overflow-y: auto;
}

/* ===== 路由过渡动画 ===== */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(8px);
}

.fade-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

/* ===== 通知弹出框 ===== */
.notification-popover {
  padding: 4px 0;
}

.notification-popover-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.notification-popover-title {
  font-size: 15px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.notification-popover-hint {
  text-align: center;
  padding: 20px 0;
  color: var(--color-text-secondary);
  font-size: 14px;
}

.notification-popover-hint strong {
  color: var(--color-primary);
  font-weight: 700;
}
</style>
