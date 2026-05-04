<template>
  <div class="post-detail-container animate-fade-in">
    <div class="back-bar">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
    </div>

    <!-- Post Content -->
    <div class="post-card" v-loading="loading">
      <template v-if="post">
        <h1 class="post-title">{{ post.title }}</h1>

        <div class="post-meta">
          <span class="meta-item">
            <el-icon><User /></el-icon>
            用户#{{ post.userId }}
          </span>
          <span class="meta-item">
            <el-icon><Clock /></el-icon>
            {{ formatDate(post.createdAt) }}
          </span>
          <span class="meta-item likes">
            <el-icon><Pointer /></el-icon>
            {{ post.likes || 0 }}
          </span>
          <span class="meta-item collects">
            <el-icon><Star /></el-icon>
            {{ post.collects || 0 }}
          </span>
        </div>

        <div class="post-tags" v-if="parseTags(post.tags).length">
          <el-tag v-for="tag in parseTags(post.tags)" :key="tag" size="small" effect="light">
            {{ tag }}
          </el-tag>
        </div>

        <div class="post-content">{{ post.content }}</div>

        <div class="post-images" v-if="parseImages(post.images).length">
          <el-image
            v-for="(img, idx) in parseImages(post.images)"
            :key="idx"
            :src="img"
            fit="cover"
            class="post-image"
            :preview-src-list="parseImages(post.images)"
            :initial-index="idx"
          />
        </div>

        <!-- Action Buttons -->
        <div class="post-actions">
          <el-button
            :type="isLiked ? 'primary' : 'default'"
            round
            @click="toggleLike"
          >
            <el-icon><Pointer /></el-icon>
            {{ isLiked ? '已点赞' : '点赞' }} ({{ post.likes || 0 }})
          </el-button>
          <el-button
            :type="isCollected ? 'warning' : 'default'"
            round
            @click="toggleCollect"
          >
            <el-icon><Star /></el-icon>
            {{ isCollected ? '已收藏' : '收藏' }} ({{ post.collects || 0 }})
          </el-button>
          <el-button
            v-if="canEditPost"
            round
            @click="$router.push(`/posts/${route.params.id}/edit`)"
          >
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button
            v-if="canDeletePost"
            type="danger"
            plain
            round
            @click="handleDelete"
          >
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
          <el-button
            v-if="!isOwner && !userStore.userIsBanned"
            type="danger"
            plain
            round
            @click="showReportDialog = true"
          >
            <el-icon><WarningFilled /></el-icon>
            举报
          </el-button>
        </div>
      </template>
    </div>

    <!-- Comments Section -->
    <div class="comments-card">
      <div class="comments-header">
        <span class="section-title">
          <el-icon><ChatDotRound /></el-icon>
          评论 ({{ comments.length }})
        </span>
      </div>

      <div class="comment-input-wrapper" v-if="!userStore.userIsBanned">
        <el-input
          v-model="newComment"
          type="textarea"
          :rows="3"
          placeholder="写下你的评论..."
          maxlength="500"
          show-word-limit
        />
        <div class="comment-input-actions">
          <el-button type="primary" round @click="submitComment" :disabled="!newComment.trim()">
            发表评论
          </el-button>
        </div>
      </div>

      <div class="comments-list" v-loading="commentsLoading">
        <template v-if="comments.length">
          <div v-for="comment in topLevelComments" :key="comment.id" class="comment-item">
            <div class="comment-main">
              <el-avatar :size="38" class="comment-avatar">
                {{ (comment.username || 'U').charAt(0) }}
              </el-avatar>
              <div class="comment-body">
                <div class="comment-header">
                  <span class="comment-author">{{ comment.username || '匿名用户' }}</span>
                  <span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
                </div>
                <div class="comment-text">{{ comment.content }}</div>
                <div class="comment-actions">
                  <el-button text type="primary" size="small" @click="toggleReply(comment)">
                    <el-icon><ChatDotRound /></el-icon>
                    回复
                  </el-button>
                  <el-button
                    v-if="canDeleteComment(comment)"
                    text
                    type="danger"
                    size="small"
                    @click="handleDeleteComment(comment)"
                  >
                    删除
                  </el-button>
                </div>

                <div v-if="replyingTo === comment.id" class="reply-input-wrapper">
                  <el-input
                    v-model="replyContent"
                    type="textarea"
                    :rows="2"
                    :placeholder="`回复 ${comment.username || '匿名用户'}...`"
                    maxlength="500"
                    show-word-limit
                  />
                  <div class="reply-actions">
                    <el-button size="small" round @click="replyingTo = null">取消</el-button>
                    <el-button size="small" type="primary" round @click="submitReply(comment)" :disabled="!replyContent.trim()">
                      回复
                    </el-button>
                  </div>
                </div>

                <div v-if="getChildren(comment.id).length" class="child-comments">
                  <div v-for="child in getChildren(comment.id)" :key="child.id" class="comment-item child">
                    <div class="comment-main">
                      <el-avatar :size="30" class="comment-avatar small">
                        {{ (child.username || 'U').charAt(0) }}
                      </el-avatar>
                      <div class="comment-body">
                        <div class="comment-header">
                          <span class="comment-author">{{ child.username || '匿名用户' }}</span>
                          <template v-if="comment.username">
                            <span class="reply-to"> 回复 </span>
                            <span class="comment-author">{{ comment.username }}</span>
                          </template>
                          <span class="comment-time">{{ formatDate(child.createdAt) }}</span>
                        </div>
                        <div class="comment-text">{{ child.content }}</div>
                        <div class="comment-actions">
                          <el-button text type="primary" size="small" @click="toggleReply(child)">
                            <el-icon><ChatDotRound /></el-icon>
                            回复
                          </el-button>
                          <el-button
                            v-if="canDeleteComment(child)"
                            text
                            type="danger"
                            size="small"
                            @click="handleDeleteComment(child)"
                          >
                            删除
                          </el-button>
                        </div>

                        <div v-if="replyingTo === child.id" class="reply-input-wrapper">
                          <el-input
                            v-model="replyContent"
                            type="textarea"
                            :rows="2"
                            :placeholder="`回复 ${child.username || '匿名用户'}...`"
                            maxlength="500"
                            show-word-limit
                          />
                          <div class="reply-actions">
                            <el-button size="small" round @click="replyingTo = null">取消</el-button>
                            <el-button size="small" type="primary" round @click="submitReply(child)" :disabled="!replyContent.trim()">
                              回复
                            </el-button>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </template>
        <el-empty v-else description="暂无评论，来抢沙发吧~" />
      </div>
    </div>

    <!-- 举报对话框 -->
    <el-dialog v-model="showReportDialog" title="举报帖子" width="480px">
      <el-form :model="reportForm" label-width="80px">
        <el-form-item label="举报原因" required>
          <el-input
            v-model="reportForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入举报原因..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button round @click="showReportDialog = false">取消</el-button>
        <el-button type="danger" round @click="submitReport" :loading="reporting" :disabled="!reportForm.reason.trim()">
          提交举报
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { postsApi, commentsApi, likesApi, collectsApi, reportsApi } from '../../api'
import { useUserStore } from '../../stores/user'
import { canEditPost as canEditPostPerm, canDeletePost as canDeletePostPerm, canDeleteComment as canDeleteCommentPerm } from '../../utils/permission'
import {
  ArrowLeft, User, Clock, Star, Pointer, Edit, Delete, ChatDotRound, WarningFilled
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const commentsLoading = ref(false)
const post = ref(null)
const comments = ref([])
const isLiked = ref(false)
const isCollected = ref(false)

const newComment = ref('')
const replyingTo = ref(null)
const replyContent = ref('')

// 举报
const showReportDialog = ref(false)
const reporting = ref(false)
const reportForm = reactive({ reason: '' })

const isOwner = computed(() => post.value && post.value.userId === userStore.userId)

const canEditPost = computed(() => {
  if (!post.value) return false
  return canEditPostPerm(userStore.role, post.value.userId, userStore.userId)
})

const canDeletePost = computed(() => {
  if (!post.value) return false
  return canDeletePostPerm(userStore.role, post.value.userId, userStore.userId)
})

function canDeleteComment(comment) {
  return canDeleteCommentPerm(userStore.role, comment.userId, userStore.userId)
}

const topLevelComments = computed(() => comments.value.filter(c => !c.parentId))

function getChildren(parentId) {
  return comments.value.filter(c => c.parentId === parentId)
}

function parseTags(tags) {
  if (!tags) return []
  if (Array.isArray(tags)) return tags
  try {
    const parsed = JSON.parse(tags)
    if (Array.isArray(parsed)) return parsed
  } catch {}
  return tags.split(',').map(t => t.trim()).filter(Boolean)
}

function parseImages(images) {
  if (!images) return []
  if (Array.isArray(images)) return images
  try { return JSON.parse(images) } catch { return [images] }
}

function formatDate(dateStr) {
  if (!dateStr) return '--'
  const d = new Date(dateStr)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

async function loadPost() {
  loading.value = true
  try {
    const res = await postsApi.getOnePost(route.params.id)
    post.value = res.data
  } catch (e) {
    ElMessage.error('加载帖子失败')
  } finally { loading.value = false }
}

async function loadComments() {
  commentsLoading.value = true
  try {
    const res = await commentsApi.getComments(route.params.id)
    comments.value = Array.isArray(res.data) ? res.data : []
  } catch (e) {
    console.error('加载评论失败', e)
  } finally { commentsLoading.value = false }
}

async function toggleLike() {
  try {
    if (isLiked.value) {
      await likesApi.unlike(route.params.id)
      isLiked.value = false
      if (post.value) post.value.likes = Math.max(0, (post.value.likes || 0) - 1)
    } else {
      await likesApi.like(route.params.id)
      isLiked.value = true
      if (post.value) post.value.likes = (post.value.likes || 0) + 1
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

async function toggleCollect() {
  try {
    if (isCollected.value) {
      await collectsApi.cancel(route.params.id)
      isCollected.value = false
      if (post.value) post.value.collects = Math.max(0, (post.value.collects || 0) - 1)
    } else {
      await collectsApi.add(route.params.id)
      isCollected.value = true
      if (post.value) post.value.collects = (post.value.collects || 0) + 1
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

async function handleDelete() {
  try {
    await ElMessageBox.confirm('确定删除该帖子吗？此操作不可撤销。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await postsApi.removePost(route.params.id)
    ElMessage.success('删除成功')
    router.push('/posts')
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

async function submitComment() {
  if (!newComment.value.trim()) return
  try {
    await commentsApi.addComment({ postId: route.params.id, content: newComment.value.trim(), parentId: null })
    newComment.value = ''
    ElMessage.success('评论成功')
    loadComments()
  } catch (e) {
    ElMessage.error('评论失败')
  }
}

function toggleReply(comment) {
  if (replyingTo.value === comment.id) {
    replyingTo.value = null
    replyContent.value = ''
  } else {
    replyingTo.value = comment.id
    replyContent.value = ''
  }
}

async function submitReply(parentComment) {
  if (!replyContent.value.trim()) return
  try {
    const parentId = parentComment.parentId || parentComment.id
    await commentsApi.addComment({ postId: route.params.id, content: replyContent.value.trim(), parentId })
    replyContent.value = ''
    replyingTo.value = null
    ElMessage.success('回复成功')
    loadComments()
  } catch (e) {
    ElMessage.error('回复失败')
  }
}

async function handleDeleteComment(comment) {
  try {
    await ElMessageBox.confirm('确定删除该评论吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    await commentsApi.deleteComment(comment.id)
    ElMessage.success('删除成功')
    loadComments()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

async function submitReport() {
  if (!reportForm.reason.trim()) return
  reporting.value = true
  try {
    await reportsApi.submit({ postId: Number(route.params.id), reason: reportForm.reason.trim() })
    ElMessage.success('举报已提交')
    showReportDialog.value = false
    reportForm.reason = ''
  } catch (e) {
    ElMessage.error('举报提交失败')
  } finally { reporting.value = false }
}

onMounted(() => {
  loadPost()
  loadComments()
})
</script>

<style scoped>
.post-detail-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 4px;
}

.back-bar { margin-bottom: 16px; }

.post-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-xl);
  padding: 32px;
  margin-bottom: 20px;
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
}

.post-title {
  font-size: 28px;
  font-weight: 800;
  color: var(--color-text-primary);
  margin: 0 0 20px;
  line-height: 1.35;
  letter-spacing: -0.03em;
}

.post-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 20px;
  color: var(--color-text-secondary);
  font-size: 13px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 4px 10px;
  background: var(--color-border-light);
  border-radius: var(--radius-full);
}

.meta-item.likes { color: var(--color-primary); background: var(--color-primary-bg); }
.meta-item.collects { color: var(--color-warning); background: var(--color-warning-light); }

.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 24px;
}

.post-content {
  font-size: 16px;
  line-height: 1.85;
  color: var(--color-text-regular);
  white-space: pre-wrap;
  word-break: break-word;
  margin-bottom: 24px;
}

.post-images {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 24px;
}

.post-image {
  width: 200px;
  height: 150px;
  border-radius: var(--radius-md);
  cursor: pointer;
}

.post-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding-top: 24px;
  border-top: 1px solid var(--color-border-light);
}

/* ===== Comments ===== */
.comments-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-xl);
  padding: 28px;
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
}

.comments-header { margin-bottom: 20px; }

.section-title {
  font-size: 17px;
  font-weight: 700;
  color: var(--color-text-primary);
  display: flex;
  align-items: center;
  gap: 8px;
}

.comment-input-wrapper { margin-bottom: 24px; }

.comment-input-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}

.comments-list { min-height: 100px; }

.comment-item {
  padding: 18px 0;
  border-bottom: 1px solid var(--color-border-light);
}

.comment-item:last-child { border-bottom: none; }
.comment-item.child { padding: 14px 0; }

.comment-main { display: flex; gap: 12px; }

.comment-avatar {
  flex-shrink: 0;
  background: linear-gradient(135deg, var(--color-primary-bg), #e0e7ff);
  color: var(--color-primary);
  font-weight: 600;
}

.comment-body { flex: 1; min-width: 0; }

.comment-header {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 8px;
}

.comment-author {
  font-weight: 600;
  font-size: 14px;
  color: var(--color-text-primary);
}

.comment-time {
  font-size: 12px;
  color: var(--color-text-placeholder);
}

.reply-to { font-size: 12px; color: var(--color-text-secondary); }

.comment-text {
  font-size: 14px;
  line-height: 1.65;
  color: var(--color-text-regular);
  margin-bottom: 10px;
  word-break: break-word;
}

.comment-actions { display: flex; gap: 4px; }

.reply-input-wrapper {
  margin-top: 14px;
  margin-bottom: 10px;
  padding: 14px;
  background: var(--color-bg-page);
  border-radius: var(--radius-md);
}

.reply-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 10px;
}

.child-comments {
  margin-top: 10px;
  padding-left: 12px;
  border-left: 2px solid var(--color-primary-bg);
}
</style>
