<template>
  <div class="dashboard animate-fade-in">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="welcome-bg-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
        <div class="shape shape-4"></div>
      </div>
      <div class="welcome-content">
        <div class="welcome-left">
          <h1 class="welcome-title">{{ greeting }}，{{ userStore.username || '同学' }}</h1>
          <p class="welcome-subtitle">
            <el-tag :type="userStore.roleInfo.type" size="small" effect="dark" round>
              {{ userStore.roleInfo.text }}
            </el-tag>
            <span class="welcome-date">{{ currentTime }}</span>
          </p>
        </div>
        <div class="welcome-right">
          <div class="welcome-stat" v-for="ws in welcomeStats" :key="ws.label">
            <div class="welcome-stat-value">{{ ws.value }}</div>
            <div class="welcome-stat-label">{{ ws.label }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 快捷操作 -->
    <div class="section-label">
      <span class="section-label-text">快捷操作</span>
    </div>
    <div class="quick-actions">
      <div
        v-for="action in filteredActions"
        :key="action.label"
        class="action-card"
        @click="$router.push(action.path)"
      >
        <div class="action-icon" :style="{ background: action.gradient }">
          <el-icon :size="22"><component :is="action.icon" /></el-icon>
        </div>
        <div class="action-info">
          <span class="action-label">{{ action.label }}</span>
          <span class="action-desc">{{ action.desc }}</span>
        </div>
        <el-icon class="action-arrow"><ArrowRight /></el-icon>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="section-label">
      <span class="section-label-text">数据概览</span>
    </div>
    <div class="stats-grid">
      <div class="stat-card" v-for="stat in stats" :key="stat.label">
        <div class="stat-card-header">
          <div class="stat-icon" :style="{ background: stat.bg }">
            <el-icon :size="20" :color="stat.color"><component :is="stat.icon" /></el-icon>
          </div>
          <span class="stat-trend" v-if="stat.trend" :class="stat.trend > 0 ? 'up' : 'down'">
            {{ stat.trend > 0 ? '+' : '' }}{{ stat.trend }}%
          </span>
        </div>
        <div class="stat-value">{{ stat.value }}</div>
        <div class="stat-label">{{ stat.label }}</div>
        <div class="stat-bar">
          <div class="stat-bar-fill" :style="{ width: stat.bar + '%', background: stat.barColor }"></div>
        </div>
      </div>
    </div>

    <!-- 管理员专区 -->
    <template v-if="userStore.userIsAdmin">
      <div class="section-label">
        <span class="section-label-text">管理面板</span>
      </div>
      <div class="admin-grid">
        <div
          v-for="item in adminItems"
          :key="item.label"
          class="admin-card"
          @click="$router.push(item.path)"
        >
          <div class="admin-card-icon" :style="{ background: item.gradient }">
            <el-icon :size="24" color="#fff"><component :is="item.icon" /></el-icon>
          </div>
          <div class="admin-card-body">
            <span class="admin-card-title">{{ item.label }}</span>
            <span class="admin-card-desc">{{ item.desc }}</span>
          </div>
          <el-icon class="admin-card-arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { pointsApi, notificationsApi, collectsApi } from '../api'
import {
  EditPen, List, Calendar, Star, Bell, Coin, User,
  WarningFilled, Setting, ArrowRight, ChatDotRound,
  Stamp, Promotion, Document
} from '@element-plus/icons-vue'

const userStore = useUserStore()

const pointsTotal = ref(0)
const unreadNoti = ref(0)
const collectCount = ref(0)

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 9) return '早上好'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  if (h < 22) return '晚上好'
  return '夜深了'
})

const currentTime = computed(() => {
  const d = new Date()
  const days = ['日', '一', '二', '三', '四', '五', '六']
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 星期${days[d.getDay()]}`
})

const welcomeStats = computed(() => [
  { value: pointsTotal.value, label: '积分' },
  { value: unreadNoti.value, label: '通知' },
  { value: collectCount.value, label: '收藏' },
])

const allActions = [
  { label: '发布帖子', desc: '分享你的想法', icon: 'EditPen', path: '/posts/create', gradient: 'linear-gradient(135deg, #4f46e5, #818cf8)', admin: false },
  { label: '浏览帖子', desc: '发现校园动态', icon: 'ChatDotRound', path: '/posts', gradient: 'linear-gradient(135deg, #6366f1, #a5b4fc)', admin: false },
  { label: '发布任务', desc: '寻找帮手', icon: 'List', path: '/tasks/create', gradient: 'linear-gradient(135deg, #0d9488, #2dd4bf)', admin: false },
  { label: '校园活动', desc: '精彩不容错过', icon: 'Calendar', path: '/events', gradient: 'linear-gradient(135deg, #d97706, #fbbf24)', admin: false },
  { label: '我的收藏', desc: '珍藏的好内容', icon: 'Star', path: '/collections', gradient: 'linear-gradient(135deg, #dc2626, #f87171)', admin: false },
]

const filteredActions = computed(() => allActions.filter(a => !a.admin || userStore.userIsAdmin))

const stats = computed(() => [
  { label: '累计积分', value: pointsTotal.value, icon: 'Coin', color: '#d97706', bg: 'linear-gradient(135deg, #fef3c7, #fde68a)', bar: Math.min(pointsTotal.value / 100 * 100, 100), barColor: 'linear-gradient(90deg, #d97706, #fbbf24)' },
  { label: '未读通知', value: unreadNoti.value, icon: 'Bell', color: '#4f46e5', bg: 'linear-gradient(135deg, #eef2ff, #e0e7ff)', bar: Math.min(unreadNoti.value / 20 * 100, 100), barColor: 'linear-gradient(90deg, #4f46e5, #818cf8)' },
  { label: '收藏数量', value: collectCount.value, icon: 'Star', color: '#dc2626', bg: 'linear-gradient(135deg, #fef2f2, #fecaca)', bar: Math.min(collectCount.value / 50 * 100, 100), barColor: 'linear-gradient(90deg, #dc2626, #f87171)' },
])

const adminItems = [
  { label: '举报管理', desc: '处理用户举报内容', icon: 'WarningFilled', path: '/reports', gradient: 'linear-gradient(135deg, #dc2626, #f87171)' },
]

async function loadStats() {
  try {
    const res = await pointsApi.total()
    pointsTotal.value = res.data ?? 0
  } catch { pointsTotal.value = 0 }
  try {
    const res = await notificationsApi.unreadCount()
    unreadNoti.value = res.data ?? 0
  } catch { unreadNoti.value = 0 }
  try {
    const res = await collectsApi.myCollections({ current: 1, size: 1 })
    collectCount.value = res.data?.total ?? 0
  } catch { collectCount.value = 0 }
}

onMounted(() => { loadStats() })
</script>

<style scoped>
.dashboard {
  max-width: 1100px;
  margin: 0 auto;
}

/* ===== 欢迎横幅 ===== */
.welcome-banner {
  position: relative;
  border-radius: var(--radius-xl);
  padding: 36px 40px;
  margin-bottom: 32px;
  background: linear-gradient(135deg, #4f46e5 0%, #6366f1 50%, #818cf8 100%);
  color: white;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(79, 70, 229, 0.3);
}

.welcome-bg-shapes {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
}

.shape-1 { width: 280px; height: 280px; top: -100px; right: -60px; }
.shape-2 { width: 160px; height: 160px; bottom: -50px; right: 120px; }
.shape-3 { width: 100px; height: 100px; top: 20px; right: 240px; }
.shape-4 { width: 60px; height: 60px; top: 60%; left: 60%; background: rgba(255,255,255,0.04); }

.welcome-content {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-left {
  flex: 1;
}

.welcome-title {
  font-size: 28px;
  font-weight: 800;
  margin-bottom: 12px;
  letter-spacing: -0.03em;
  text-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.welcome-subtitle {
  display: flex;
  align-items: center;
  gap: 14px;
}

.welcome-date {
  font-size: 14px;
  opacity: 0.85;
  font-weight: 400;
}

.welcome-right {
  display: flex;
  gap: 28px;
}

.welcome-stat {
  text-align: center;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: var(--radius-md);
  backdrop-filter: blur(8px);
  min-width: 72px;
}

.welcome-stat-value {
  font-size: 26px;
  font-weight: 800;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}

.welcome-stat-label {
  font-size: 12px;
  opacity: 0.75;
  margin-top: 6px;
}

/* ===== Section Labels ===== */
.section-label {
  margin-bottom: 16px;
  margin-top: 4px;
}

.section-label-text {
  font-size: 15px;
  font-weight: 700;
  color: var(--color-text-secondary);
  letter-spacing: -0.01em;
  text-transform: uppercase;
  font-size: 12px;
}

/* ===== 快捷操作 ===== */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 14px;
  margin-bottom: 32px;
}

.action-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 20px;
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border-light);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.action-card:hover {
  border-color: var(--color-primary-light);
  box-shadow: var(--shadow-card-hover);
  transform: translateY(-3px);
}

.action-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.action-info {
  flex: 1;
  min-width: 0;
}

.action-label {
  display: block;
  font-weight: 700;
  font-size: 14px;
  color: var(--color-text-primary);
}

.action-desc {
  display: block;
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: 3px;
}

.action-arrow {
  color: var(--color-text-placeholder);
  font-size: 16px;
  transition: all 0.2s;
}

.action-card:hover .action-arrow {
  transform: translateX(4px);
  color: var(--color-primary);
}

/* ===== 统计卡片 ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
  margin-bottom: 32px;
}

.stat-card {
  padding: 22px;
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border-light);
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.stat-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.stat-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-value {
  font-size: 28px;
  font-weight: 800;
  color: var(--color-text-primary);
  line-height: 1;
  font-variant-numeric: tabular-nums;
  letter-spacing: -0.02em;
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-top: 6px;
  margin-bottom: 14px;
}

.stat-bar {
  height: 4px;
  background: var(--color-border-light);
  border-radius: 4px;
  overflow: hidden;
}

.stat-bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.6s cubic-bezier(0.16, 1, 0.3, 1);
}

/* ===== 管理面板 ===== */
.admin-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.admin-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 22px;
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border-light);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.admin-card:hover {
  box-shadow: var(--shadow-card-hover);
  transform: translateY(-2px);
  border-color: var(--color-primary-light);
}

.admin-card-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.admin-card-body {
  flex: 1;
}

.admin-card-title {
  display: block;
  font-weight: 700;
  font-size: 15px;
  color: var(--color-text-primary);
}

.admin-card-desc {
  display: block;
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-top: 3px;
}

.admin-card-arrow {
  color: var(--color-text-placeholder);
  transition: all 0.2s;
}

.admin-card:hover .admin-card-arrow {
  transform: translateX(4px);
  color: var(--color-primary);
}
</style>
