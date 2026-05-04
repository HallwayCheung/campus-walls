<template>
  <view class="page-container">
    <view class="page-header">
      <text class="page-title">校园活动</text>
    </view>

    <view v-if="list.length">
      <view class="event-card" v-for="e in list" :key="e.id" @click="goDetail(e.id)">
        <view class="event-banner">
          <text class="event-banner-title">{{ e.title }}</text>
        </view>
        <view class="event-body">
          <text class="event-desc">{{ e.description }}</text>
          <view class="event-footer">
            <text class="event-location">📍 {{ e.location || '待定' }}</text>
            <text class="event-time">{{ formatDate(e.startTime) }}</text>
          </view>
        </view>
      </view>
    </view>
    <EmptyState v-else-if="!loading" icon="🎉" text="暂无活动" />

    <view class="loading-more" v-if="loading">加载中...</view>
    <view class="loading-more" v-else-if="finished && list.length">没有更多了</view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { eventsApi } from '../../api'
import EmptyState from '../../components/EmptyState.vue'

const list = ref([])
const page = ref(1)
const loading = ref(false)
const finished = ref(false)

function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(dt.getMonth()+1)}-${pad(dt.getDate())} ${pad(dt.getHours())}:${pad(dt.getMinutes())}`
}

async function loadEvents(reset = false) {
  if (loading.value) return
  if (reset) { page.value = 1; finished.value = false; list.value = [] }
  if (finished.value) return
  loading.value = true
  try {
    const res = await eventsApi.selectPageEvents({ current: page.value, size: 10 })
    const data = res.data
    const items = data?.data || data || []
    if (reset) list.value = items
    else list.value.push(...items)
    if (items.length < 10) finished.value = true
    else page.value++
  } catch {} finally { loading.value = false }
}

function goDetail(id) { uni.navigateTo({ url: '/pages/events/detail?id=' + id }) }

onMounted(() => loadEvents(true))
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.event-card {
  background: $bg-card;
  border-radius: $radius-lg;
  overflow: hidden;
  box-shadow: $shadow-md;
  margin-bottom: 24rpx;
  transition: transform 0.15s ease;

  &:active { transform: scale(0.99); }
}

.event-banner {
  @include gradient-primary;
  padding: 32rpx 36rpx;
}

.event-banner-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $text-on-dark;
  display: block;
}

.event-body {
  padding: 28rpx 36rpx;
}

.event-desc {
  font-size: 26rpx;
  color: $text-secondary;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 20rpx;
}

.event-footer {
  @include flex-between;
  padding-top: 16rpx;
  border-top: 1rpx solid $border-light;
}

.event-location {
  font-size: 24rpx;
  color: $accent;
  font-weight: 600;
}

.event-time {
  font-size: 22rpx;
  color: $text-placeholder;
}
</style>
