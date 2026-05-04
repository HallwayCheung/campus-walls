<template>
  <view class="dashboard">
    <!-- Header -->
    <view class="gradient-header">
      <view class="header-deco"></view>
      <view class="header-content">
        <view class="header-left">
          <text class="greeting">{{ greeting }}，</text>
          <text class="greeting-name">{{ store.username || '同学' }}</text>
          <view class="header-meta">
            <view class="tag" :class="'tag-' + store.roleInfo.type">{{ store.roleInfo.text }}</view>
            <text class="date-text">{{ currentDate }}</text>
          </view>
        </view>
        <view class="header-stats">
          <view class="stat-box">
            <text class="stat-num">{{ pointsTotal }}</text>
            <text class="stat-lbl">积分</text>
          </view>
          <view class="stat-box">
            <text class="stat-num">{{ unreadCount }}</text>
            <text class="stat-lbl">通知</text>
          </view>
        </view>
      </view>
    </view>

    <view class="page-container" style="padding-top: 0; margin-top: -24rpx; position: relative; z-index: 2;">
      <!-- Quick Actions -->
      <view class="section-title">快捷操作</view>
      <view class="actions-grid">
        <view class="action-item" v-for="a in actions" :key="a.label" @click="navigate(a.path)">
          <view class="action-icon" :style="{ background: a.gradient }">
            <text>{{ a.emoji }}</text>
          </view>
          <text class="action-label">{{ a.label }}</text>
        </view>
      </view>

      <!-- Stats -->
      <view class="section-title" style="margin-top: 32rpx;">数据概览</view>
      <view class="stats-cards">
        <view class="stat-card" v-for="s in stats" :key="s.label">
          <view class="stat-card-header">
            <view class="stat-card-icon" :style="{ background: s.bg }">
              <text>{{ s.emoji }}</text>
            </view>
          </view>
          <text class="stat-card-value">{{ s.value }}</text>
          <text class="stat-card-label">{{ s.label }}</text>
          <view class="stat-bar">
            <view class="stat-bar-fill" :style="{ width: s.bar + '%', background: s.barColor }"></view>
          </view>
        </view>
      </view>

      <!-- Admin Panel -->
      <template v-if="store.userIsAdmin">
        <view class="section-title" style="margin-top: 32rpx;">管理面板</view>
        <view class="admin-list">
          <view class="admin-item" @click="navigate('/pages/reports/index')">
            <view class="admin-icon" style="background: linear-gradient(135deg, #dc2626, #f87171);">
              <text>⚠️</text>
            </view>
            <view class="admin-info">
              <text class="admin-title">举报管理</text>
              <text class="admin-desc">处理用户举报内容</text>
            </view>
            <text class="arrow">›</text>
          </view>
          <view class="admin-item" @click="navigate('/pages/users/index')">
            <view class="admin-icon" style="background: linear-gradient(135deg, #4f46e5, #818cf8);">
              <text>👥</text>
            </view>
            <view class="admin-info">
              <text class="admin-title">用户管理</text>
              <text class="admin-desc">封禁、解封、权限分配</text>
            </view>
            <text class="arrow">›</text>
          </view>
        </view>
      </template>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../../store/user'
import { pointsApi, notificationsApi } from '../../api'

const store = useUserStore()
const pointsTotal = ref(0)
const unreadCount = ref(0)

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

const currentDate = computed(() => {
  const d = new Date()
  const days = ['日', '一', '二', '三', '四', '五', '六']
  return `${d.getMonth() + 1}月${d.getDate()}日 星期${days[d.getDay()]}`
})

const actions = [
  { label: '发布帖子', emoji: '✏️', path: '/pages/posts/form', gradient: 'linear-gradient(135deg, #4f46e5, #818cf8)' },
  { label: '浏览帖子', emoji: '💬', path: '/pages/posts/index', gradient: 'linear-gradient(135deg, #6366f1, #a5b4fc)' },
  { label: '发布任务', emoji: '📋', path: '/pages/tasks/form', gradient: 'linear-gradient(135deg, #0d9488, #2dd4bf)' },
  { label: '校园活动', emoji: '🎉', path: '/pages/events/index', gradient: 'linear-gradient(135deg, #d97706, #fbbf24)' },
  { label: '我的收藏', emoji: '⭐', path: '/pages/collections/index', gradient: 'linear-gradient(135deg, #dc2626, #f87171)' },
  { label: '消息通知', emoji: '🔔', path: '/pages/notifications/index', gradient: 'linear-gradient(135deg, #7c3aed, #a78bfa)' },
  { label: '我的积分', emoji: '🪙', path: '/pages/points/index', gradient: 'linear-gradient(135deg, #059669, #34d399)' },
  { label: '查找用户', emoji: '🔍', path: '/pages/users/index', gradient: 'linear-gradient(135deg, #0ea5e9, #38bdf8)' },
]

const stats = computed(() => [
  { label: '累计积分', value: pointsTotal.value, emoji: '🪙', bg: 'linear-gradient(135deg, #fef3c7, #fde68a)', bar: Math.min(pointsTotal.value, 100), barColor: 'linear-gradient(90deg, #d97706, #fbbf24)' },
  { label: '未读通知', value: unreadCount.value, emoji: '🔔', bg: 'linear-gradient(135deg, #eef2ff, #e0e7ff)', bar: Math.min(unreadCount.value * 5, 100), barColor: 'linear-gradient(90deg, #4f46e5, #818cf8)' },
])

function navigate(path) {
  if (path.includes('form') || path.includes('detail') || path.includes('collections') || path.includes('notifications') || path.includes('points') || path.includes('users') || path.includes('reports') || path.includes('events')) {
    uni.navigateTo({ url: path })
  } else {
    uni.switchTab({ url: path })
  }
}

onMounted(async () => {
  try { const r = await pointsApi.total(); pointsTotal.value = r.data ?? 0 } catch {}
  try { const r = await notificationsApi.unreadCount(); unreadCount.value = r.data ?? 0 } catch {}
})
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.dashboard {
  min-height: 100vh;
  background: $bg-page;
}

.gradient-header {
  @include gradient-primary;
  padding: 60rpx 36rpx 48rpx;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    width: 320rpx;
    height: 320rpx;
    border-radius: 50%;
    top: -80rpx;
    right: -60rpx;
    background: radial-gradient(circle, rgba(201, 162, 39, 0.15) 0%, rgba(201, 162, 39, 0.02) 70%);
    pointer-events: none;
  }

  &::after {
    content: '';
    position: absolute;
    width: 200rpx;
    height: 200rpx;
    border-radius: 50%;
    bottom: -40rpx;
    left: -40rpx;
    background: radial-gradient(circle, rgba(201, 162, 39, 0.1) 0%, transparent 70%);
    pointer-events: none;
  }
}

.header-content {
  @include flex-between;
  position: relative;
  z-index: 2;
}

.greeting {
  font-size: 40rpx;
  font-weight: 800;
  color: $text-on-dark;
  display: inline;
  text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.1);
}

.greeting-name {
  font-size: 40rpx;
  font-weight: 800;
  color: $accent;
  display: inline;
}

.header-meta {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-top: 12rpx;
}

.date-text {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.7);
}

.header-stats {
  display: flex;
  gap: 20rpx;
}

.stat-box {
  text-align: center;
  @include glass-card;
  background: rgba(255, 255, 255, 0.08);
  border: 1rpx solid rgba(201, 162, 39, 0.15);
  border-radius: $radius-md;
  padding: 16rpx 24rpx;
  min-width: 100rpx;

  .stat-num {
    display: block;
    font-size: 40rpx;
    font-weight: 800;
    color: $accent;
  }
  .stat-lbl {
    display: block;
    font-size: 20rpx;
    color: rgba(255, 255, 255, 0.6);
    margin-top: 4rpx;
  }
}

.page-container {
  padding: 0 28rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $text-primary;
  margin-bottom: 20rpx;
  padding-left: 4rpx;
}

.actions-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.action-item {
  width: calc(25% - 15rpx);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 24rpx 0;
  background: $bg-card;
  border-radius: $radius-lg;
  box-shadow: $shadow-sm;
  border-left: 4rpx solid transparent;
  transition: all 0.2s;

  &:active {
    transform: scale(0.95);
  }
}

.action-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 24rpx;
  @include flex-center;
  font-size: 36rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.15);
}

.action-label {
  font-size: 22rpx;
  font-weight: 600;
  color: $text-primary;
}

.stats-cards {
  display: flex;
  gap: 20rpx;
}

.stat-card {
  flex: 1;
  @include card-base;
  padding: 24rpx;
  border-top: 4rpx solid $accent;

  .stat-card-header {
    margin-bottom: 16rpx;
  }
  .stat-card-icon {
    width: 72rpx;
    height: 72rpx;
    border-radius: 20rpx;
    @include flex-center;
    font-size: 32rpx;
  }
  .stat-card-value {
    display: block;
    font-size: 44rpx;
    font-weight: 800;
    color: $accent-dark;
    font-variant-numeric: tabular-nums;
  }
  .stat-card-label {
    display: block;
    font-size: 24rpx;
    color: $text-secondary;
    margin: 6rpx 0 16rpx;
  }
  .stat-bar {
    height: 8rpx;
    background: $border-light;
    border-radius: 8rpx;
    overflow: hidden;
  }
  .stat-bar-fill {
    height: 100%;
    border-radius: 8rpx;
    transition: width 0.6s ease;
  }
}

.admin-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.admin-item {
  @include flex-between;
  @include card-base;
  padding: 28rpx;
  margin-bottom: 0;
  border-left: 4rpx solid $accent;

  &:active {
    transform: scale(0.99);
  }
}

.admin-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 24rpx;
  @include flex-center;
  font-size: 36rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
  margin-right: 20rpx;
}

.admin-info {
  flex: 1;
}

.admin-title {
  display: block;
  font-size: 30rpx;
  font-weight: 700;
  color: $text-primary;
}

.admin-desc {
  display: block;
  font-size: 24rpx;
  color: $text-secondary;
  margin-top: 4rpx;
}

.arrow {
  font-size: 36rpx;
  color: $text-placeholder;
}
</style>
