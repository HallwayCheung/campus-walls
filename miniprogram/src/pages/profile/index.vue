<template>
  <view class="profile-page">
    <view class="gradient-header">
      <view class="profile-header">
        <view class="profile-avatar">
          <text class="avatar-text">{{ (store.username || 'U').charAt(0) }}</text>
        </view>
        <text class="profile-name">{{ store.username || '未登录' }}</text>
        <view class="tag" :class="'tag-' + store.roleInfo.type">{{ store.roleInfo.text }}</view>
      </view>
    </view>

    <view class="page-container" style="margin-top: -16rpx; position: relative; z-index: 2;">
      <view class="menu-card">
        <view class="menu-item" @click="go('/pages/collections/index')">
          <view class="menu-icon-wrap"><text class="menu-icon">⭐</text></view>
          <text class="menu-label">我的收藏</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="go('/pages/notifications/index')">
          <view class="menu-icon-wrap"><text class="menu-icon">🔔</text></view>
          <text class="menu-label">消息通知</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="go('/pages/points/index')">
          <view class="menu-icon-wrap"><text class="menu-icon">🪙</text></view>
          <text class="menu-label">我的积分</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="go('/pages/users/index')">
          <view class="menu-icon-wrap"><text class="menu-icon">🔍</text></view>
          <text class="menu-label">查找用户</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>

      <view class="menu-card" v-if="store.userIsAdmin">
        <view class="menu-item" @click="go('/pages/reports/index')">
          <view class="menu-icon-wrap admin"><text class="menu-icon">⚠️</text></view>
          <text class="menu-label">举报管理</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="go('/pages/users/index')">
          <view class="menu-icon-wrap admin"><text class="menu-icon">👥</text></view>
          <text class="menu-label">用户管理</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>

      <button class="logout-btn" @click="handleLogout">退出登录</button>
    </view>
  </view>
</template>

<script setup>
import { useUserStore } from '../../store/user'
import { userApi } from '../../api'

const store = useUserStore()

function go(url) { uni.navigateTo({ url }) }

function handleLogout() {
  uni.showModal({
    title: '确认', content: '确定退出登录？',
    success: async (res) => {
      if (res.confirm) {
        try { await userApi.logout() } catch {}
        store.logout()
        uni.reLaunch({ url: '/pages/login/index' })
      }
    }
  })
}
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.gradient-header {
  @include gradient-dark;
  margin: -24rpx -24rpx 0;
  padding: 60rpx 40rpx 48rpx;
  border-radius: 0 0 $radius-xl $radius-xl;
}

.profile-header {
  text-align: center;
  position: relative;
  z-index: 2;
}

.profile-avatar {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  background: $primary-dark;
  @include flex-center;
  margin: 0 auto 20rpx;
  border: 4rpx solid $accent;
  box-shadow: 0 0 24rpx rgba(201, 162, 39, 0.3);
}

.avatar-text {
  font-size: 56rpx;
  font-weight: 800;
  color: $accent;
}

.profile-name {
  display: block;
  font-size: 36rpx;
  font-weight: 800;
  color: $text-on-dark;
  margin-bottom: 12rpx;
}

.menu-card {
  @include card-base;
  padding: 0;
  overflow: hidden;
  margin-bottom: 20rpx;
}

.menu-item {
  @include flex-between;
  padding: 28rpx 32rpx;
  border-bottom: 1rpx solid $border-light;

  &:last-child { border-bottom: none; }
  &:active { background: $bg-page; }
}

.menu-icon-wrap {
  width: 64rpx;
  height: 64rpx;
  border-radius: $radius-md;
  background: $accent-glow;
  @include flex-center;
  margin-right: 20rpx;

  &.admin {
    background: rgba($primary, 0.08);
  }
}

.menu-icon {
  font-size: 32rpx;
}

.menu-label {
  flex: 1;
  font-size: 28rpx;
  color: $text-primary;
  font-weight: 500;
}

.menu-arrow {
  font-size: 32rpx;
  color: $text-placeholder;
}

.logout-btn {
  margin-top: 32rpx;
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  font-size: 28rpx;
  font-weight: 600;
  color: $text-secondary;
  background: transparent;
  border: 2rpx solid $border;
  border-radius: $radius-full;

  &:active {
    background: $bg-page;
  }
}
</style>
