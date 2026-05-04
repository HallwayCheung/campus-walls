<template>
  <view class="post-detail">
    <view class="gradient-header">
      <view class="header-inner">
        <view class="detail-nav">
          <text class="nav-back" @click="uni.navigateBack()">← 返回</text>
        </view>
        <text class="detail-title">{{ post.title }}</text>
        <view class="detail-meta">
          <text class="meta-item">用户#{{ post.userId }}</text>
          <text class="meta-item">{{ formatDate(post.createdAt) }}</text>
        </view>
        <view class="detail-tags" v-if="tags.length">
          <text class="tag-gold" v-for="t in tags" :key="t">{{ t }}</text>
        </view>
      </view>
    </view>

    <view class="page-container content-area">
      <view class="card content-card">
        <text class="post-content-text">{{ post.content }}</text>
      </view>

      <!-- Actions -->
      <view class="action-bar">
        <view class="action-btn" :class="{ active: isLiked }" @click="toggleLike">
          <text>👍 {{ post.likes || 0 }}</text>
        </view>
        <view class="action-btn" :class="{ active: isCollected }" @click="toggleCollect">
          <text>⭐ {{ post.collects || 0 }}</text>
        </view>
        <view class="action-btn" v-if="canEdit" @click="goEdit">
          <text>✏️ 编辑</text>
        </view>
        <view class="action-btn danger" v-if="canDelete" @click="handleDelete">
          <text>🗑️ 删除</text>
        </view>
      </view>

      <!-- Comments -->
      <view class="card comment-card">
        <text class="section-title">评论 ({{ comments.length }})</text>

        <view class="comment-input" v-if="!store.userIsBanned">
          <input class="input-field" v-model="newComment" placeholder="写下你的评论..." />
          <button class="btn-comment btn-sm" @click="submitComment" :disabled="!newComment.trim()">发表</button>
        </view>

        <view v-if="comments.length" class="comment-list">
          <view class="comment-item" v-for="c in comments" :key="c.id">
            <view class="comment-avatar">
              <text>{{ (c.username || 'U').charAt(0) }}</text>
            </view>
            <view class="comment-body">
              <view class="comment-header">
                <text class="comment-author">{{ c.username || '匿名用户' }}</text>
                <text class="comment-time">{{ formatDate(c.createdAt) }}</text>
              </view>
              <text class="comment-text">{{ c.content }}</text>
              <text class="comment-delete" v-if="canDeleteComment(c)" @click="handleDeleteComment(c)">删除</text>
            </view>
          </view>
        </view>
        <EmptyState v-else icon="💬" text="暂无评论" />
      </view>

      <!-- Report -->
      <view class="report-section" v-if="!isOwner && !store.userIsBanned">
        <text class="report-link" @click="showReport = true">⚠️ 举报此帖子</text>
      </view>
    </view>

    <!-- Report Dialog -->
    <view class="modal-mask" v-if="showReport" @click="showReport = false">
      <view class="modal-content" @click.stop>
        <text class="modal-title">举报帖子</text>
        <textarea class="report-input" v-model="reportReason" placeholder="请输入举报原因..." />
        <view class="modal-actions">
          <button class="btn-outline btn-half" @click="showReport = false">取消</button>
          <button class="btn-primary btn-half" @click="submitReport" :disabled="!reportReason.trim()">提交</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { postsApi, commentsApi, likesApi, collectsApi, reportsApi } from '../../api'
import { useUserStore } from '../../store/user'
import { canEditPost, canDeletePost, canDeleteComment as canDeleteCommentPerm } from '../../utils/permission'
import EmptyState from '../../components/EmptyState.vue'

const store = useUserStore()
const post = ref({})
const comments = ref([])
const isLiked = ref(false)
const isCollected = ref(false)
const newComment = ref('')
const showReport = ref(false)
const reportReason = ref('')

let postId = ''

const tags = computed(() => {
  const t = post.value.tags
  if (!t) return []
  if (Array.isArray(t)) return t
  try { const p = JSON.parse(t); return Array.isArray(p) ? p : [] } catch {}
  return t.split(',').map(s => s.trim()).filter(Boolean)
})

const isOwner = computed(() => post.value.userId === store.userId)
const canEdit = computed(() => canEditPost(store.role, post.value.userId, store.userId))
const canDelete = computed(() => canDeletePost(store.role, post.value.userId, store.userId))

function canDeleteComment(c) { return canDeleteCommentPerm(store.role, c.userId, store.userId) }

function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  const pad = (n) => String(n).padStart(2, '0')
  return `${dt.getFullYear()}-${pad(dt.getMonth()+1)}-${pad(dt.getDate())} ${pad(dt.getHours())}:${pad(dt.getMinutes())}`
}

async function loadPost() {
  try { const r = await postsApi.getOnePost(postId); post.value = r.data } catch {}
}

async function loadComments() {
  try { const r = await commentsApi.getComments(postId); comments.value = Array.isArray(r.data) ? r.data : [] } catch {}
}

async function toggleLike() {
  try {
    if (isLiked.value) { await likesApi.unlike(postId); isLiked.value = false; post.value.likes = Math.max(0, (post.value.likes||0)-1) }
    else { await likesApi.like(postId); isLiked.value = true; post.value.likes = (post.value.likes||0)+1 }
  } catch {}
}

async function toggleCollect() {
  try {
    if (isCollected.value) { await collectsApi.cancel(postId); isCollected.value = false; post.value.collects = Math.max(0, (post.value.collects||0)-1) }
    else { await collectsApi.add(postId); isCollected.value = true; post.value.collects = (post.value.collects||0)+1 }
  } catch {}
}

async function submitComment() {
  if (!newComment.value.trim()) return
  try {
    await commentsApi.addComment({ postId, content: newComment.value.trim(), parentId: null })
    newComment.value = ''
    uni.showToast({ title: '评论成功', icon: 'success' })
    loadComments()
  } catch {}
}

async function handleDeleteComment(c) {
  uni.showModal({
    title: '确认', content: '删除该评论？',
    success: async (res) => {
      if (res.confirm) {
        try { await commentsApi.deleteComment(c.id); loadComments() } catch {}
      }
    }
  })
}

function goEdit() { uni.navigateTo({ url: '/pages/posts/form?id=' + postId }) }

function handleDelete() {
  uni.showModal({
    title: '确认', content: '确定删除该帖子？此操作不可撤销。',
    success: async (res) => {
      if (res.confirm) {
        try { await postsApi.removePost(postId); uni.showToast({ title: '删除成功', icon: 'success' }); setTimeout(() => uni.navigateBack(), 1000) } catch {}
      }
    }
  })
}

async function submitReport() {
  if (!reportReason.value.trim()) return
  try {
    await reportsApi.submit({ postId: Number(postId), reason: reportReason.value.trim() })
    uni.showToast({ title: '举报已提交', icon: 'success' })
    showReport.value = false
    reportReason.value = ''
  } catch {}
}

onMounted(() => {
  const pages = getCurrentPages()
  const current = pages[pages.length - 1]
  postId = current.options?.id || ''
  loadPost()
  loadComments()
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

.detail-nav {
  margin-bottom: 24rpx;
}

.nav-back {
  font-size: 28rpx;
  color: $text-on-dark;
  opacity: 0.9;
  font-weight: 500;
  letter-spacing: 2rpx;
}

.detail-title {
  font-size: 40rpx;
  font-weight: 800;
  color: $text-on-dark;
  display: block;
  margin-bottom: 16rpx;
  line-height: 1.4;
}

.detail-meta {
  display: flex;
  gap: 24rpx;
  margin-bottom: 16rpx;

  .meta-item {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.7);
  }
}

.detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.tag-gold {
  padding: 6rpx 20rpx;
  border-radius: $radius-full;
  background: rgba(201, 162, 39, 0.2);
  color: $accent-light;
  font-size: 22rpx;
  font-weight: 600;
  border: 1rpx solid rgba(201, 162, 39, 0.3);
}

.content-area {
  margin-top: -16rpx;
  position: relative;
  z-index: 2;
}

.content-card {
  @include card-elevated;
}

.post-content-text {
  font-size: 30rpx;
  line-height: 1.8;
  color: $text-regular;
  white-space: pre-wrap;
}

.action-bar {
  display: flex;
  gap: 16rpx;
  padding: 24rpx 0;
}

.action-btn {
  flex: 1;
  text-align: center;
  padding: 20rpx 0;
  background: $bg-card;
  border-radius: $radius-md;
  border: 2rpx solid $border-light;
  font-size: 26rpx;
  color: $text-secondary;
  box-shadow: $shadow-sm;

  &.active {
    color: $accent;
    border-color: $accent-light;
    background: $accent-glow;
    box-shadow: $shadow-gold;
  }

  &.danger {
    color: $danger;
  }

  &:active {
    transform: scale(0.97);
  }
}

.comment-card {
  @include card-base;
  margin-top: 24rpx;
}

.comment-input {
  display: flex;
  gap: 16rpx;
  margin-bottom: 24rpx;
  align-items: center;

  .input-field {
    flex: 1;
    height: 72rpx;
    background: $bg-page;
    border: 2rpx solid $border;
    border-radius: $radius-full;
    padding: 0 24rpx;
    font-size: 26rpx;
    box-sizing: border-box;
  }
}

.btn-comment {
  font-size: 26rpx;
  height: 68rpx;
  line-height: 68rpx;
  padding: 0 32rpx;
  @include gradient-gold;
  color: $primary-dark;
  border: none;
  border-radius: $radius-full;
  font-weight: 700;
  box-shadow: $shadow-gold;
}

.comment-list {
  margin-top: 16rpx;
}

.comment-item {
  display: flex;
  gap: 16rpx;
  padding: 20rpx 0;
  border-bottom: 1rpx solid $border-light;

  &:last-child {
    border-bottom: none;
  }
}

.comment-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, $accent-light, $accent);
  @include flex-center;
  color: $primary-dark;
  font-weight: 700;
  font-size: 26rpx;
  flex-shrink: 0;
  box-shadow: $shadow-gold;
}

.comment-body {
  flex: 1;
}

.comment-header {
  @include flex-between;
  margin-bottom: 8rpx;
}

.comment-author {
  font-size: 26rpx;
  font-weight: 600;
  color: $text-primary;
}

.comment-time {
  font-size: 22rpx;
  color: $text-placeholder;
}

.comment-text {
  font-size: 26rpx;
  line-height: 1.6;
  color: $text-regular;
  display: block;
  margin-bottom: 8rpx;
}

.comment-delete {
  font-size: 22rpx;
  color: $danger;
}

.report-section {
  text-align: center;
  padding: 24rpx 0;
}

.report-link {
  font-size: 26rpx;
  color: $danger;
}

.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 15, 26, 0.7);
  @include flex-center;
  z-index: 999;
}

.modal-content {
  width: 80%;
  @include glass-card;
  padding: 40rpx;
}

.modal-title {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: $text-on-dark;
  margin-bottom: 24rpx;
  text-align: center;
}

.report-input {
  width: 100%;
  height: 200rpx;
  background: rgba(255, 255, 255, 0.1);
  border: 1rpx solid rgba(255, 255, 255, 0.2);
  border-radius: $radius-md;
  padding: 16rpx 24rpx;
  font-size: 28rpx;
  color: $text-on-dark;
  box-sizing: border-box;
  margin-bottom: 24rpx;
}

.modal-actions {
  display: flex;
  gap: 16rpx;
}

.btn-half {
  flex: 1;
  font-size: 26rpx;
  height: 76rpx;
  line-height: 76rpx;
}
</style>
