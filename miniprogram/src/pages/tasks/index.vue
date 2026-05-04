<template>
  <view class="page-container">
    <view class="page-header">
      <text class="page-title">任务大厅</text>
      <button class="btn-publish btn-sm" @click="goCreate" v-if="!store.userIsBanned">发布</button>
    </view>

    <view class="search-bar">
      <view class="search-card">
        <text class="search-icon">搜索</text>
        <input class="search-input" v-model="keyword" placeholder="搜索任务..." @confirm="loadTasks(true)" />
      </view>
    </view>

    <view v-if="list.length">
      <view class="task-card card" v-for="t in list" :key="t.id" @click="goDetail(t.id)">
        <view class="task-card-inner" :class="'status-border-' + t.status">
          <view class="task-header">
            <text class="task-title">{{ t.title }}</text>
            <view class="tag" :class="statusTag(t.status)">{{ statusText(t.status) }}</view>
          </view>
          <text class="task-desc">{{ t.description }}</text>
          <view class="task-footer">
            <text class="task-reward">🪙 {{ t.points || 0 }} 积分</text>
            <text class="task-time">{{ formatDate(t.createdAt) }}</text>
          </view>
        </view>
      </view>
    </view>
    <EmptyState v-else-if="!loading" icon="📋" text="暂无任务" />

    <view class="loading-more" v-if="loading">加载中...</view>
    <view class="loading-more" v-else-if="finished && list.length">没有更多了</view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { tasksApi } from '../../api'
import { useUserStore } from '../../store/user'
import EmptyState from '../../components/EmptyState.vue'

const store = useUserStore()
const list = ref([])
const keyword = ref('')
const page = ref(1)
const loading = ref(false)
const finished = ref(false)

function statusText(s) { return ({ 0: '待接单', 1: '进行中', 2: '已完成', 3: '已取消' })[s] || '未知' }
function statusTag(s) { return ({ 0: 'tag-info', 1: 'tag-primary', 2: 'tag-success', 3: 'tag-warning' })[s] || 'tag-info' }

function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(dt.getMonth()+1)}-${pad(dt.getDate())} ${pad(dt.getHours())}:${pad(dt.getMinutes())}`
}

async function loadTasks(reset = false) {
  if (loading.value) return
  if (reset) { page.value = 1; finished.value = false; list.value = [] }
  if (finished.value) return
  loading.value = true
  try {
    const res = await tasksApi.selectPageTask({ current: page.value, size: 10, searchParam: keyword.value || undefined })
    const data = res.data
    const items = data?.data || data || []
    if (reset) list.value = items
    else list.value.push(...items)
    if (items.length < 10) finished.value = true
    else page.value++
  } catch {} finally { loading.value = false }
}

function goDetail(id) { uni.navigateTo({ url: '/pages/tasks/detail?id=' + id }) }
function goCreate() { uni.navigateTo({ url: '/pages/tasks/form' }) }

onMounted(() => loadTasks(true))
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

.task-card {
  @include card-base;
  margin-bottom: 20rpx;
  padding: 0;
  overflow: hidden;

  &:active {
    transform: scale(0.99);
  }
}

.task-card-inner {
  padding: 32rpx;
  border-left: 6rpx solid transparent;
}

.status-border-0 {
  border-left-color: $accent;
}

.status-border-1 {
  border-left-color: $success;
}

.status-border-2 {
  border-left-color: $text-placeholder;
}

.status-border-3 {
  border-left-color: $border;
}

.task-header {
  @include flex-between;
  margin-bottom: 12rpx;
}

.task-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $text-primary;
  flex: 1;
  @include text-ellipsis;
  margin-right: 16rpx;
}

.tag {
  padding: 6rpx 20rpx;
  border-radius: $radius-full;
  font-size: 22rpx;
  font-weight: 600;
}

.tag-info {
  background: $accent-glow;
  color: $accent;
}

.tag-primary {
  background: $success-light;
  color: $success;
}

.tag-success {
  background: $bg-page;
  color: $text-placeholder;
}

.tag-warning {
  background: $border-light;
  color: $text-secondary;
}

.task-desc {
  font-size: 26rpx;
  color: $text-secondary;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 16rpx;
}

.task-footer {
  @include flex-between;
  padding-top: 16rpx;
  border-top: 1rpx solid $border-light;
}

.task-reward {
  font-size: 26rpx;
  font-weight: 700;
  color: $accent;
}

.task-time {
  font-size: 22rpx;
  color: $text-placeholder;
}
</style>
