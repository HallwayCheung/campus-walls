<template>
  <view class="page-container">
    <view class="detail-header">
      <text class="detail-header-title" v-if="event.id">{{ event.title }}</text>
    </view>

    <view class="detail-card" v-if="event.id">
      <view class="detail-info-rows">
        <view class="info-row">
          <text class="info-label">📍 地点</text>
          <text class="info-value">{{ event.location || '待定' }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">🕐 时间</text>
          <text class="info-value">{{ formatDate(event.startTime) }}</text>
        </view>
      </view>
      <view class="divider"></view>
      <text class="event-content">{{ event.description }}</text>
    </view>
    <EmptyState v-if="!event.id && !loading" icon="🎉" text="活动不存在" />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { eventsApi } from '../../api'
import EmptyState from '../../components/EmptyState.vue'

const event = ref({})
const loading = ref(false)

function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  const pad = (n) => String(n).padStart(2, '0')
  return `${dt.getFullYear()}-${pad(dt.getMonth()+1)}-${pad(dt.getDate())} ${pad(dt.getHours())}:${pad(dt.getMinutes())}`
}

onMounted(async () => {
  const pages = getCurrentPages()
  const current = pages[pages.length - 1]
  const id = current.options?.id || ''
  loading.value = true
  try { const r = await eventsApi.getEvent(id); event.value = r.data } catch {} finally { loading.value = false }
})
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.detail-header {
  @include gradient-dark;
  padding: 48rpx 36rpx 40rpx;
  margin: -24rpx -24rpx 24rpx;
  border-radius: 0 0 $radius-xl $radius-xl;
}

.detail-header-title {
  font-size: 40rpx;
  font-weight: 800;
  color: $text-on-dark;
  display: block;
}

.detail-card {
  @include card-elevated;
}

.detail-info-rows {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.info-row {
  @include flex-between;
}

.info-label {
  font-size: 26rpx;
  color: $accent;
  font-weight: 600;
}

.info-value {
  font-size: 26rpx;
  color: $text-regular;
  font-weight: 500;
}

.divider {
  height: 1rpx;
  background: $border-light;
  margin: 28rpx 0;
}

.event-content {
  font-size: 28rpx;
  line-height: 1.8;
  color: $text-regular;
  white-space: pre-wrap;
}
</style>
