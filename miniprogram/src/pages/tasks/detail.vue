<template>
  <view class="task-detail">
    <view class="gradient-header">
      <view class="header-inner">
        <view class="task-header">
          <text class="task-title">{{ task.title }}</text>
          <view class="tag" :class="statusTag(task.status)">{{ statusText(task.status) }}</view>
        </view>

        <view class="task-meta">
          <text class="meta-item">🪙 {{ task.points || 0 }} 积分</text>
          <text class="meta-item">👤 发布者#{{ task.userId }}</text>
          <text class="meta-item">{{ formatDate(task.createdAt) }}</text>
        </view>
      </view>
    </view>

    <view class="page-container content-area" v-if="task.id">
      <view class="card content-card">
        <view class="divider"></view>
        <text class="task-desc-full">{{ task.description }}</text>

        <view class="task-actions">
          <button class="btn-apply" v-if="canApply" @click="handleApply">申请接单</button>
          <button class="btn-apply" v-if="isOwner && task.status === 1" @click="handleComplete">标记完成</button>
          <button class="btn-cancel" v-if="isOwner && task.status === 0" @click="handleCancel">取消任务</button>
        </view>
      </view>

      <!-- Applications (owner only) -->
      <view class="card app-card" v-if="isOwner && applications.length">
        <text class="section-title">申请列表</text>
        <view class="app-item" v-for="app in applications" :key="app.id">
          <view class="app-info">
            <text class="app-user">用户#{{ app.userId }}</text>
            <text class="app-msg">{{ app.message || '无留言' }}</text>
          </view>
          <view class="app-actions" v-if="app.status === 0">
            <text class="app-btn accept" @click="manageApp(app.id, 'accept')">✓</text>
            <text class="app-btn reject" @click="manageApp(app.id, 'reject')">✗</text>
          </view>
        </view>
      </view>
    </view>

    <EmptyState v-if="!task.id && !loading" icon="📋" text="任务不存在" />
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { tasksApi, taskAppApi } from '../../api'
import { useUserStore } from '../../store/user'
import EmptyState from '../../components/EmptyState.vue'

const store = useUserStore()
const task = ref({})
const applications = ref([])
const loading = ref(false)

let taskId = ''

const isOwner = computed(() => task.value.userId === store.userId)
const canApply = computed(() => !store.userIsBanned && task.value.status === 0 && !isOwner.value)

function statusText(s) { return ({ 0: '待接单', 1: '进行中', 2: '已完成', 3: '已取消' })[s] || '未知' }
function statusTag(s) { return ({ 0: 'tag-info', 1: 'tag-primary', 2: 'tag-success', 3: 'tag-warning' })[s] || 'tag-info' }
function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  const pad = (n) => String(n).padStart(2, '0')
  return `${dt.getFullYear()}-${pad(dt.getMonth()+1)}-${pad(dt.getDate())} ${pad(dt.getHours())}:${pad(dt.getMinutes())}`
}

async function loadTask() {
  loading.value = true
  try { const r = await tasksApi.getOneTask(taskId); task.value = r.data } catch {} finally { loading.value = false }
}

async function loadApplications() {
  if (!isOwner.value) return
  try { const r = await taskAppApi.viewApplications(taskId); applications.value = Array.isArray(r.data) ? r.data : [] } catch {}
}

async function handleApply() {
  try {
    await taskAppApi.apply({ taskId: Number(taskId), message: '' })
    uni.showToast({ title: '申请已提交', icon: 'success' })
  } catch {}
}

async function handleComplete() {
  uni.showModal({ title: '确认', content: '标记任务为已完成？', success: async (r) => {
    if (r.confirm) { try { await tasksApi.markComplete(taskId); loadTask() } catch {} }
  }})
}

async function handleCancel() {
  uni.showModal({ title: '确认', content: '取消该任务？', success: async (r) => {
    if (r.confirm) { try { await tasksApi.cancelTask(taskId); loadTask() } catch {} }
  }})
}

async function manageApp(appId, action) {
  try { await tasksApi.manageApplication(appId, action); loadApplications() } catch {}
}

onMounted(() => {
  const pages = getCurrentPages()
  const current = pages[pages.length - 1]
  taskId = current.options?.id || ''
  loadTask()
  loadApplications()
})
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.gradient-header {
  @include gradient-dark;
  padding: 48rpx 36rpx 40rpx;
  position: relative;
}

.header-inner {
  position: relative;
  z-index: 2;
}

.task-header {
  @include flex-between;
  margin-bottom: 20rpx;
}

.task-title {
  font-size: 40rpx;
  font-weight: 800;
  color: $text-on-dark;
  flex: 1;
  margin-right: 16rpx;
  line-height: 1.4;
}

.tag {
  padding: 8rpx 24rpx;
  border-radius: $radius-full;
  font-size: 24rpx;
  font-weight: 600;
  flex-shrink: 0;
}

.tag-info {
  background: rgba(201, 162, 39, 0.25);
  color: $accent-light;
  border: 1rpx solid rgba(201, 162, 39, 0.3);
}

.tag-primary {
  background: rgba(45, 138, 78, 0.25);
  color: #6ee7a0;
  border: 1rpx solid rgba(45, 138, 78, 0.3);
}

.tag-success {
  background: rgba(255, 255, 255, 0.15);
  color: rgba(255, 255, 255, 0.7);
  border: 1rpx solid rgba(255, 255, 255, 0.2);
}

.tag-warning {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.5);
  border: 1rpx solid rgba(255, 255, 255, 0.15);
}

.task-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.meta-item {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.7);
}

.content-area {
  margin-top: -16rpx;
  position: relative;
  z-index: 2;
}

.content-card {
  @include card-elevated;
}

.divider {
  height: 1rpx;
  background: $border-light;
  margin: 0 0 24rpx 0;
}

.task-desc-full {
  font-size: 28rpx;
  line-height: 1.8;
  color: $text-regular;
  white-space: pre-wrap;
  display: block;
  margin-bottom: 32rpx;
}

.task-actions {
  display: flex;
  gap: 16rpx;
}

.btn-apply {
  flex: 1;
  @include gradient-gold;
  color: $primary-dark;
  border: none;
  border-radius: $radius-md;
  height: 80rpx;
  font-size: 28rpx;
  font-weight: 700;
  box-shadow: $shadow-gold;
  letter-spacing: 2rpx;
}

.btn-cancel {
  flex: 1;
  background: $bg-page;
  color: $text-secondary;
  border: 2rpx solid $border;
  border-radius: $radius-md;
  height: 80rpx;
  font-size: 28rpx;
  font-weight: 600;
}

.app-card {
  @include card-base;
  margin-top: 24rpx;
}

.app-item {
  @include flex-between;
  padding: 20rpx 0;
  border-bottom: 1rpx solid $border-light;

  &:last-child {
    border-bottom: none;
  }
}

.app-info {
  flex: 1;
}

.app-user {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: $text-primary;
}

.app-msg {
  display: block;
  font-size: 24rpx;
  color: $text-secondary;
  margin-top: 4rpx;
}

.app-actions {
  display: flex;
  gap: 16rpx;
}

.app-btn {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  @include flex-center;
  font-size: 28rpx;
  font-weight: 700;
  transition: all 0.2s;

  &.accept {
    background: linear-gradient(135deg, $accent, $accent-light);
    color: $primary-dark;
    box-shadow: $shadow-gold;
  }

  &.reject {
    background: $bg-page;
    color: $text-placeholder;
    border: 2rpx solid $border;
  }
}
</style>
