<template>
  <view class="page-container">
    <view class="gradient-header" style="text-align: center; padding: 60rpx 40rpx;">
      <text class="points-label">我的积分</text>
      <text class="points-value">{{ total }}</text>
    </view>

    <view class="page-container" style="padding-top: 24rpx;">
      <view class="section-title">积分记录</view>
      <view v-if="records.length">
        <view class="record-card" v-for="r in records" :key="r.id">
          <view class="record-header">
            <text class="record-desc">{{ r.description || '积分变动' }}</text>
            <text class="record-amount" :class="{ positive: r.amount > 0 }">{{ r.amount > 0 ? '+' : '' }}{{ r.amount }}</text>
          </view>
          <text class="record-time">{{ formatDate(r.createdAt) }}</text>
        </view>
      </view>
      <EmptyState v-else-if="!loading" icon="🪙" text="暂无积分记录" />
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { pointsApi } from '../../api'
import EmptyState from '../../components/EmptyState.vue'

const total = ref(0)
const records = ref([])
const loading = ref(false)

function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  const pad = (n) => String(n).padStart(2, '0')
  return `${dt.getFullYear()}-${pad(dt.getMonth()+1)}-${pad(dt.getDate())} ${pad(dt.getHours())}:${pad(dt.getMinutes())}`
}

onMounted(async () => {
  loading.value = true
  try { const r = await pointsApi.total(); total.value = r.data ?? 0 } catch {}
  try { const r = await pointsApi.records({ current: 1, size: 50 }); records.value = r.data?.data || r.data || [] } catch {}
  loading.value = false
})
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.gradient-header {
  @include gradient-dark;
  margin: -24rpx -24rpx 0;
  border-radius: 0 0 $radius-xl $radius-xl;
}

.points-label {
  display: block;
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 12rpx;
  letter-spacing: 4rpx;
}

.points-value {
  display: block;
  font-size: 88rpx;
  font-weight: 800;
  color: $accent;
  font-variant-numeric: tabular-nums;
  text-shadow: 0 2rpx 12rpx rgba(201, 162, 39, 0.3);
}

.record-card {
  @include card-base;
  margin-bottom: 16rpx;
  padding: 24rpx 28rpx;
}

.record-header {
  @include flex-between;
  margin-bottom: 8rpx;
}

.record-desc {
  font-size: 28rpx;
  color: $text-regular;
}

.record-amount {
  font-size: 32rpx;
  font-weight: 700;
  color: $text-placeholder;

  &.positive {
    color: $accent;
  }
}

.record-time {
  font-size: 22rpx;
  color: $text-placeholder;
}
</style>
