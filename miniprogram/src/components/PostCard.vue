<template>
  <view class="post-card" @click="$emit('click')">
    <view class="post-card-header">
      <text class="post-title">{{ post.title }}</text>
      <view class="post-tags" v-if="tags.length">
        <text class="tag tag-primary" v-for="t in tags" :key="t">{{ t }}</text>
      </view>
    </view>
    <text class="post-content">{{ post.content }}</text>
    <view class="post-footer">
      <view class="post-stats">
        <text class="stat-item stat-likes">👍 {{ post.likes || 0 }}</text>
        <text class="stat-item">⭐ {{ post.collects || 0 }}</text>
      </view>
      <text class="post-time">{{ formatDate(post.createdAt) }}</text>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  post: { type: Object, default: () => ({}) },
})

defineEmits(['click'])

const tags = computed(() => {
  const t = props.post.tags
  if (!t) return []
  if (Array.isArray(t)) return t
  try { const p = JSON.parse(t); return Array.isArray(p) ? p : [] } catch {}
  return t.split(',').map(s => s.trim()).filter(Boolean)
})

function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(dt.getMonth() + 1)}-${pad(dt.getDate())} ${pad(dt.getHours())}:${pad(dt.getMinutes())}`
}
</script>

<style lang="scss" scoped>
@import '../uni.scss';

.post-card {
  @include card-base;
  margin-bottom: 20rpx;
  border-left: 4rpx solid $accent;
  transition: transform 0.15s ease, box-shadow 0.15s ease;

  &:active { transform: scale(0.99); opacity: 0.95; }
}

.post-card-header {
  margin-bottom: 16rpx;
}

.post-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $text-primary;
  display: block;
  margin-bottom: 12rpx;
  @include text-ellipsis;
}

.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
  margin-bottom: 8rpx;

  .tag {
    height: 38rpx;
    line-height: 38rpx;
    font-size: 20rpx;
    padding: 0 14rpx;
    background: $accent-glow;
    color: $accent-dark;
    border: 1rpx solid $border-gold;
    border-radius: $radius-full;
  }
}

.post-content {
  font-size: 26rpx;
  color: $text-secondary;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 20rpx;
}

.post-footer {
  @include flex-between;
  border-top: 1rpx solid $border-light;
  padding-top: 16rpx;
}

.post-stats {
  display: flex;
  gap: 24rpx;
}

.stat-item {
  font-size: 24rpx;
  color: $text-placeholder;

  &.stat-likes {
    color: $accent-dark;
    font-weight: 600;
  }
}

.post-time {
  font-size: 22rpx;
  color: $text-placeholder;
}
</style>
