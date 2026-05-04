<template>
  <div class="notification-container animate-fade-in">
    <div class="page-header">
      <div class="page-title">消息通知</div>
      <el-button type="primary" size="small" :loading="readingAll" @click="handleReadAll">
        全部已读
      </el-button>
    </div>

    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="5" animated />
    </div>

    <div v-else-if="notifications.length === 0" class="empty-state">
      <el-empty description="暂无通知" />
    </div>

    <el-timeline v-else class="notification-timeline">
      <el-timeline-item
        v-for="item in notifications"
        :key="item.id"
        :timestamp="formatTime(item.createdAt)"
        placement="top"
        :type="item.isRead ? 'info' : 'primary'"
        :hollow="item.isRead"
      >
        <el-card
          :class="{ 'unread-card': !item.isRead }"
          shadow="hover"
          @click="handleClick(item)"
          style="cursor: pointer"
        >
          <div class="notification-item">
            <el-tag :type="tagType(item.type)" size="small" class="type-tag" effect="plain">
              {{ typeLabel(item.type) }}
            </el-tag>
            <span class="notification-content">{{ item.content }}</span>
            <el-tag v-if="!item.isRead" type="danger" size="small" effect="plain" round>未读</el-tag>
          </div>
        </el-card>
      </el-timeline-item>
    </el-timeline>

    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="page"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="fetchNotifications"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { notificationsApi } from '../../api'

const router = useRouter()

const notifications = ref([])
const loading = ref(false)
const readingAll = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const typeMap = {
  LIKE: '点赞了你的帖子',
  COMMENT: '评论了你的帖子',
  COLLECT: '收藏了你的帖子',
  SYSTEM: '系统通知',
  TASK: '任务相关',
  REPORT: '举报处理'
}

function typeLabel(type) { return typeMap[type] || type }

function tagType(type) {
  const map = { LIKE: 'danger', COMMENT: 'warning', COLLECT: 'success', SYSTEM: 'info', TASK: '', REPORT: 'danger' }
  return map[type] || 'info'
}

function formatTime(time) { return time ? new Date(time).toLocaleString('zh-CN') : '' }

async function fetchNotifications() {
  loading.value = true
  try {
    const res = await notificationsApi.list({ current: page.value, size: pageSize.value })
    const data = res.data
    notifications.value = data?.data || []
    total.value = Number(data?.total) || 0
  } catch {} finally { loading.value = false }
}

async function handleReadAll() {
  readingAll.value = true
  try {
    await notificationsApi.readAll()
    ElMessage.success('已全部标记为已读')
    notifications.value.forEach(item => { item.isRead = true })
  } catch {} finally { readingAll.value = false }
}

async function handleClick(item) {
  if (!item.isRead) {
    try { await notificationsApi.read(item.id); item.isRead = true } catch {}
  }
  if (item.postId) router.push({ name: 'PostDetail', params: { id: item.postId } })
  else if (item.taskId) router.push({ name: 'TaskDetail', params: { id: item.taskId } })
  else if (item.reportId) router.push({ name: 'ReportList' })
}

onMounted(() => { fetchNotifications() })
</script>

<style scoped>
.notification-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 4px;
}

.loading-wrapper, .empty-state { padding: 40px 0; }

.notification-timeline :deep(.el-timeline-item__tail) {
  border-left-color: var(--color-border);
}

.unread-card {
  border-left: 3px solid var(--color-primary) !important;
}

.unread-card:hover {
  background: var(--color-primary-bg) !important;
}

.notification-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.type-tag { flex-shrink: 0; }

.notification-content {
  flex: 1;
  font-size: 14px;
  color: var(--color-text-regular);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
