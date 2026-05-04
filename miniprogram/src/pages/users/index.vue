<template>
  <view class="page-container">
    <view class="page-header">
      <text class="page-title">{{ store.userIsAdmin ? '用户管理' : '查找用户' }}</text>
    </view>

    <view class="search-bar">
      <input class="search-input" v-model="targetId" placeholder="请输入用户ID" type="number" @confirm="fetchUser" />
      <button class="btn-search" :loading="loading" @click="fetchUser">查询</button>
    </view>

    <template v-if="userInfo">
      <view class="user-card">
        <view class="user-header">
          <view class="user-avatar">
            <text>{{ (userInfo.nickname || 'U').charAt(0) }}</text>
          </view>
          <view class="user-info">
            <text class="user-name">{{ userInfo.nickname || '未设置昵称' }}</text>
            <view class="tag" :class="'tag-' + roleInfo.type">{{ roleInfo.text }}</view>
          </view>
        </view>

        <view class="user-details">
          <view class="detail-row">
            <text class="detail-label">用户ID</text>
            <text class="detail-value">{{ userInfo.id }}</text>
          </view>
          <view class="detail-row">
            <text class="detail-label">昵称</text>
            <text class="detail-value">{{ userInfo.nickname || '-' }}</text>
          </view>
          <view class="detail-row">
            <text class="detail-label">角色</text>
            <view class="tag" :class="'tag-' + roleInfo.type">{{ roleInfo.text }}</view>
          </view>
          <view class="detail-row">
            <text class="detail-label">注册时间</text>
            <text class="detail-value">{{ formatDate(userInfo.createdAt) }}</text>
          </view>
        </view>
      </view>

      <!-- Admin Actions -->
      <template v-if="store.userIsAdmin">
        <view class="section-title" style="margin-top: 24rpx;">权限操作</view>
        <view class="action-grid">
          <view class="action-item" :class="{ disabled: userInfo.role === -1 }" @click="doAction('ban')">
            <view class="action-icon-wrap ban"><text>🚫</text></view>
            <text class="action-name">封禁用户</text>
          </view>
          <view class="action-item" :class="{ disabled: userInfo.role !== -1 }" @click="doAction('unban')">
            <view class="action-icon-wrap unban"><text>✅</text></view>
            <text class="action-name">解封用户</text>
          </view>
          <view class="action-item" v-if="store.userIsSuperAdmin" :class="{ disabled: userInfo.role >= 1 }" @click="doAction('promote')">
            <view class="action-icon-wrap promote"><text>⬆️</text></view>
            <text class="action-name">提升管理员</text>
          </view>
          <view class="action-item" v-if="store.userIsSuperAdmin" :class="{ disabled: userInfo.role !== 1 }" @click="doAction('demote')">
            <view class="action-icon-wrap demote"><text>⬇️</text></view>
            <text class="action-name">取消管理员</text>
          </view>
        </view>
      </template>
    </template>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { userApi } from '../../api'
import { useUserStore } from '../../store/user'
import { getRoleInfo } from '../../utils/permission'

const store = useUserStore()
const targetId = ref('')
const loading = ref(false)
const userInfo = ref(null)

const roleInfo = computed(() => getRoleInfo(Number(userInfo.value?.role ?? 0)))

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleString('zh-CN')
}

async function fetchUser() {
  if (!targetId.value) { uni.showToast({ title: '请输入用户ID', icon: 'none' }); return }
  loading.value = true
  try {
    const res = await userApi.getUser(targetId.value)
    userInfo.value = res.data
  } catch { userInfo.value = null } finally { loading.value = false }
}

function doAction(action) {
  const u = userInfo.value
  if (!u) return

  const checks = {
    ban: { cond: u.role !== -1, msg: `确定封禁用户【${u.nickname || u.id}】？` },
    unban: { cond: u.role === -1, msg: `确定解封用户【${u.nickname || u.id}】？` },
    promote: { cond: u.role < 1, msg: `确定将【${u.nickname || u.id}】提升为管理员？` },
    demote: { cond: u.role === 1, msg: `确定取消【${u.nickname || u.id}】的管理员权限？` },
  }

  const check = checks[action]
  if (!check.cond) return

  uni.showModal({
    title: '确认操作', content: check.msg,
    success: async (res) => {
      if (!res.confirm) return
      loading.value = true
      try {
        const apiMap = {
          ban: () => userApi.banUser(u.id),
          unban: () => userApi.unbanUser(u.id),
          promote: () => userApi.promoteToAdmin(u.id),
          demote: () => userApi.demoteAdmin(u.id),
        }
        await apiMap[action]()
        uni.showToast({ title: '操作成功', icon: 'success' })
        fetchUser()
      } catch {} finally { loading.value = false }
    }
  })
}
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.search-bar {
  display: flex;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.search-input {
  flex: 1;
  height: 88rpx;
  background: $bg-card;
  border: 2rpx solid $border;
  border-radius: $radius-full;
  padding: 0 32rpx;
  font-size: 28rpx;
  color: $text-primary;
  box-shadow: $shadow-sm;
  box-sizing: border-box;
}

.btn-search {
  height: 88rpx;
  line-height: 88rpx;
  padding: 0 40rpx;
  @include gradient-gold;
  color: $primary-dark;
  font-size: 28rpx;
  font-weight: 700;
  border: none;
  border-radius: $radius-full;
  box-shadow: $shadow-gold;
}

.user-card {
  @include card-elevated;
  margin-bottom: 24rpx;
}

.user-header {
  display: flex;
  align-items: center;
  gap: 24rpx;
  margin-bottom: 24rpx;
}

.user-avatar {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  @include gradient-primary;
  @include flex-center;
  color: #fff;
  font-size: 40rpx;
  font-weight: 800;
  border: 3rpx solid $accent;
}

.user-info {
  flex: 1;
}

.user-name {
  display: block;
  font-size: 34rpx;
  font-weight: 700;
  color: $text-primary;
  margin-bottom: 8rpx;
}

.user-details {
  background: $bg-page;
  border-radius: $radius-lg;
  padding: 4rpx 0;
}

.detail-row {
  @include flex-between;
  padding: 20rpx 24rpx;
  border-bottom: 1rpx solid $border-light;

  &:last-child { border-bottom: none; }
}

.detail-label {
  font-size: 26rpx;
  color: $text-secondary;
}

.detail-value {
  font-size: 26rpx;
  color: $text-primary;
  font-weight: 500;
}

.action-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.action-item {
  width: calc(50% - 8rpx);
  @include card-base;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 28rpx 16rpx;
  margin-bottom: 0;

  &.disabled { opacity: 0.3; pointer-events: none; }
  &:active { transform: scale(0.97); }
}

.action-icon-wrap {
  width: 80rpx;
  height: 80rpx;
  border-radius: $radius-lg;
  @include flex-center;
  font-size: 32rpx;

  &.ban { background: $danger-light; }
  &.unban { background: $success-light; }
  &.promote { background: $accent-glow; border: 1rpx solid $border-gold; }
  &.demote { background: $info-light; }
}

.action-name {
  font-size: 26rpx;
  font-weight: 600;
  color: $text-primary;
}
</style>
