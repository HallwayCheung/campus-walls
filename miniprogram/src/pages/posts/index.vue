<template>
  <view class="page-container">
    <view class="page-header">
      <text class="page-title">帖子</text>
      <button class="btn-publish btn-sm" @click="goCreate" v-if="!store.userIsBanned">发布</button>
    </view>

    <view class="search-bar">
      <view class="search-card">
        <text class="search-icon">搜索</text>
        <input class="search-input" v-model="keyword" placeholder="搜索帖子标题..." @confirm="onSearch" />
      </view>
    </view>

    <view v-if="list.length">
      <PostCard v-for="item in list" :key="item.id" :post="item" @click="goDetail(item.id)" />
    </view>
    <EmptyState v-else-if="!loading" icon="📝" text="暂无帖子" />

    <view class="loading-more" v-if="loading">加载中...</view>
    <view class="loading-more" v-else-if="finished && list.length">没有更多了</view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { postsApi } from '../../api'
import { useUserStore } from '../../store/user'
import PostCard from '../../components/PostCard.vue'
import EmptyState from '../../components/EmptyState.vue'

const store = useUserStore()
const list = ref([])
const keyword = ref('')
const page = ref(1)
const loading = ref(false)
const finished = ref(false)

async function loadPosts(reset = false) {
  if (loading.value) return
  if (reset) { page.value = 1; finished.value = false; list.value = [] }
  if (finished.value) return
  loading.value = true
  try {
    const res = await postsApi.selectPagePosts({ current: page.value, size: 10, searchParam: keyword.value || undefined })
    const data = res.data
    const items = data?.data || data || []
    if (reset) list.value = items
    else list.value.push(...items)
    if (items.length < 10) finished.value = true
    else page.value++
  } catch {} finally { loading.value = false }
}

function onSearch() { loadPosts(true) }
function goDetail(id) { uni.navigateTo({ url: '/pages/posts/detail?id=' + id }) }
function goCreate() { uni.navigateTo({ url: '/pages/posts/form' }) }

onMounted(() => loadPosts(true))
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.page-header {
  @include flex-between;
  margin-bottom: 32rpx;
}

.page-title {
  font-size: 44rpx;
  font-weight: 800;
  color: $text-primary;
  letter-spacing: 2rpx;
}

.btn-publish {
  font-size: 26rpx;
  height: 68rpx;
  line-height: 68rpx;
  padding: 0 36rpx;
  @include gradient-gold;
  color: $primary-dark;
  border: none;
  border-radius: $radius-full;
  font-weight: 700;
  box-shadow: $shadow-gold;
  letter-spacing: 2rpx;
}

.search-bar {
  margin-bottom: 28rpx;
}

.search-card {
  display: flex;
  align-items: center;
  background: $bg-card;
  border-radius: $radius-full;
  box-shadow: $shadow-md;
  padding: 0 32rpx;
  height: 80rpx;
}

.search-icon {
  font-size: 28rpx;
  color: $accent;
  margin-right: 16rpx;
  font-weight: 600;
}

.search-input {
  flex: 1;
  height: 80rpx;
  background: transparent;
  border: none;
  font-size: 28rpx;
  color: $text-primary;
  box-sizing: border-box;

  &::placeholder {
    color: $text-placeholder;
  }
}
</style>
