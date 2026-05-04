<template>
  <view class="page-container">
    <view class="page-header">
      <text class="page-title">我的收藏</text>
    </view>

    <view v-if="list.length">
      <view class="collection-card" v-for="item in list" :key="item.id" @click="goPost(item.postId || item.id)">
        <view class="coll-card-inner">
          <text class="coll-star">⭐</text>
          <view class="coll-body">
            <text class="coll-title">{{ item.title }}</text>
            <text class="coll-content">{{ truncate(item.content, 100) }}</text>
            <view class="coll-footer">
              <text class="coll-stat">👍 {{ item.likes || 0 }}</text>
              <text class="coll-time">{{ formatDate(item.createdAt) }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>
    <EmptyState v-else-if="!loading" icon="⭐" text="暂无收藏" />

    <view class="loading-more" v-if="loading">加载中...</view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { collectsApi } from '../../api'
import EmptyState from '../../components/EmptyState.vue'

const list = ref([])
const loading = ref(false)
const page = ref(1)

function truncate(s, l) { return s?.length > l ? s.slice(0, l) + '...' : s || '' }
function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(dt.getMonth()+1)}-${pad(dt.getDate())}`
}

async function loadCollections() {
  loading.value = true
  try {
    const res = await collectsApi.myCollections({ current: page.value, size: 20 })
    const data = res.data
    list.value = data?.data || data || []
  } catch {} finally { loading.value = false }
}

function goPost(id) { uni.navigateTo({ url: '/pages/posts/detail?id=' + id }) }

onMounted(() => loadCollections())
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.collection-card {
  @include card-base;
  margin-bottom: 20rpx;
  transition: transform 0.15s ease;

  &:active { transform: scale(0.99); }
}

.coll-card-inner {
  display: flex;
  gap: 20rpx;
}

.coll-star {
  font-size: 36rpx;
  flex-shrink: 0;
  margin-top: 4rpx;
}

.coll-body {
  flex: 1;
  min-width: 0;
}

.coll-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $text-primary;
  display: block;
  margin-bottom: 12rpx;
  @include text-ellipsis;
}

.coll-content {
  font-size: 26rpx;
  color: $text-secondary;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 16rpx;
}

.coll-footer {
  @include flex-between;
  padding-top: 12rpx;
  border-top: 1rpx solid $border-light;
}

.coll-stat {
  font-size: 24rpx;
  color: $text-placeholder;
}

.coll-time {
  font-size: 22rpx;
  color: $text-placeholder;
}
</style>
