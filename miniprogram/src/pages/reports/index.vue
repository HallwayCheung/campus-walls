<template>
  <view class="page-container">
    <view class="page-header">
      <text class="page-title">举报管理</text>
    </view>

    <view v-if="list.length">
      <view class="report-card" v-for="r in list" :key="r.id">
        <view class="report-header">
          <text class="report-reason">{{ r.reason }}</text>
          <view class="tag" :class="statusTag(r.status)">{{ statusText(r.status) }}</view>
        </view>
        <view class="report-meta">
          <text class="meta-item">帖子#{{ r.postId }}</text>
          <text class="meta-item">{{ formatDate(r.createdAt) }}</text>
        </view>
        <view class="report-actions" v-if="r.status === 0">
          <button class="btn-sm resolve" @click="handleReport(r.id, 1)">通过</button>
          <button class="btn-sm reject" @click="handleReport(r.id, 2)">驳回</button>
        </view>
      </view>
    </view>
    <EmptyState v-else-if="!loading" icon="⚠️" text="暂无举报" />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { reportsApi } from '../../api'
import EmptyState from '../../components/EmptyState.vue'

const list = ref([])
const loading = ref(false)

function statusText(s) { return ({ 0: '待处理', 1: '已通过', 2: '已驳回' })[s] || '未知' }
function statusTag(s) { return ({ 0: 'tag-warning', 1: 'tag-success', 2: 'tag-danger' })[s] || 'tag-info' }

function formatDate(d) {
  if (!d) return ''
  return new Date(d).toLocaleString('zh-CN')
}

async function loadReports() {
  loading.value = true
  try {
    const res = await reportsApi.list({ current: 1, size: 50 })
    const data = res.data
    list.value = data?.data || data || []
  } catch {} finally { loading.value = false }
}

async function handleReport(id, status) {
  try {
    await reportsApi.handle(id, status)
    uni.showToast({ title: '操作成功', icon: 'success' })
    loadReports()
  } catch {}
}

onMounted(() => loadReports())
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.report-card {
  @include card-base;
  margin-bottom: 20rpx;
}

.report-header {
  @include flex-between;
  margin-bottom: 12rpx;
}

.report-reason {
  font-size: 28rpx;
  font-weight: 600;
  color: $text-primary;
  flex: 1;
  margin-right: 16rpx;
}

.report-meta {
  display: flex;
  gap: 24rpx;
  margin-bottom: 16rpx;
}

.meta-item {
  font-size: 24rpx;
  color: $text-secondary;
}

.report-actions {
  display: flex;
  gap: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid $border-light;
}

.btn-sm {
  font-size: 24rpx;
  height: 64rpx;
  line-height: 64rpx;
  padding: 0 32rpx;
  border: none;
  border-radius: $radius-full;
  font-weight: 700;

  &.resolve {
    @include gradient-gold;
    color: $primary-dark;
    box-shadow: $shadow-gold;
  }

  &.reject {
    background: $bg-page;
    color: $text-secondary;
    border: 1rpx solid $border;
  }
}
</style>
