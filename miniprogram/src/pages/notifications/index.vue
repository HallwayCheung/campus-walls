<template>
  <view class="page-container">
    <view class="page-header">
      <text class="page-title">消息通知</text>
      <text class="read-all" @click="handleReadAll" v-if="list.length">全部已读</text>
    </view>

    <view v-if="list.length">
      <view class="noti-card" v-for="n in list" :key="n.id" :class="{ unread: !n.read }" @click="handleRead(n)">
        <view class="noti-dot" v-if="!n.read"></view>
        <text class="noti-content">{{ n.content }}</text>
        <text class="noti-time">{{ formatDate(n.createdAt) }}</text>
      </view>
    </view>
    <EmptyState v-else-if="!loading" icon="🔔" text="暂无通知" />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { notificationsApi } from '../../api'
import EmptyState from '../../components/EmptyState.vue'

const list = ref([])
const loading = ref(false)

function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(dt.getMonth()+1)}-${pad(dt.getDate())} ${pad(dt.getHours())}:${pad(dt.getMinutes())}`
}

async function loadNotifications() {
  loading.value = true
  try {
    const res = await notificationsApi.list({ current: 1, size: 50 })
    const data = res.data
    list.value = data?.data || data || []
  } catch {} finally { loading.value = false }
}

async function handleRead(n) {
  if (n.read) return
  try { await notificationsApi.read(n.id); n.read = true } catch {}
}

async function handleReadAll() {
  try { await notificationsApi.readAll(); list.value.forEach(n => n.read = true); uni.showToast({ title: '已全部标记', icon: 'success' }) } catch {}
}

onMounted(() => loadNotifications())
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.read-all {
  font-size: 26rpx;
  color: $accent;
  font-weight: 600;
}

.noti-card {
  @include card-base;
  position: relative;
  padding-left: 48rpx;
  margin-bottom: 16rpx;

  &.unread {
    background: $warning-light;
    border-left: 4rpx solid $accent;
  }
}

.noti-dot {
  position: absolute;
  left: 20rpx;
  top: 40rpx;
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: $accent;
}

.noti-content {
  font-size: 28rpx;
  color: $text-regular;
  line-height: 1.5;
  display: block;
  margin-bottom: 8rpx;
}

.noti-time {
  font-size: 22rpx;
  color: $text-placeholder;
  display: block;
}
</style>
