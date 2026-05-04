<template>
  <div class="task-detail animate-fade-in" v-loading="loading">
    <template v-if="task">
      <div class="detail-card">
        <div class="detail-header">
          <h2 class="detail-title">{{ task.title }}</h2>
          <el-tag :type="statusTagType(task.status)" effect="light" round>{{ statusLabel(task.status) }}</el-tag>
        </div>

        <el-descriptions :column="2" border class="info-descriptions">
          <el-descriptions-item label="报酬">{{ task.reward }}</el-descriptions-item>
          <el-descriptions-item label="截止时间">{{ formatDate(task.deadline) }}</el-descriptions-item>
          <el-descriptions-item label="发布者">用户#{{ task.userId }}</el-descriptions-item>
          <el-descriptions-item label="发布时间">{{ formatDate(task.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="地点" :span="2">{{ task.location || '-' }}</el-descriptions-item>
          <el-descriptions-item label="标签" :span="2">
            <el-tag v-for="tag in taskTags" :key="tag" size="small" effect="light" style="margin-right: 4px">{{ tag }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <div class="section">
          <h3 class="section-title">任务描述</h3>
          <p class="section-text">{{ task.description || '无' }}</p>
        </div>

        <div class="section">
          <h3 class="section-title">任务要求</h3>
          <p class="section-text">{{ task.requirements || '无' }}</p>
        </div>

        <div class="actions" v-if="userStore.userInfo">
          <template v-if="!isOwner">
            <el-button
              v-if="task.status === 0 && canApply"
              type="primary"
              round
              @click="showApplyDialog = true"
            >
              申请任务
            </el-button>
            <el-button
              v-if="!userStore.userIsBanned"
              type="danger"
              plain
              round
              @click="showReportDialog = true"
            >
              <el-icon><WarningFilled /></el-icon>
              举报任务
            </el-button>
          </template>
          <template v-if="isOwner || userStore.userIsAdmin">
            <el-button
              v-if="task.status === 1"
              type="success"
              round
              @click="handleMarkComplete"
            >
              标记完成
            </el-button>
            <el-button
              v-if="task.status === 0"
              type="danger"
              plain
              round
              @click="handleCancelTask"
            >
              取消任务
            </el-button>
            <el-button round @click="showApplicationsDialog = true">查看申请</el-button>
          </template>
        </div>
      </div>

      <!-- Rating section -->
      <div class="detail-card">
        <h3 class="section-title">评价</h3>
        <div v-if="ratings.length" class="rating-list">
          <div v-for="r in ratings" :key="r.id" class="rating-item">
            <el-rate v-model="r.score" disabled />
            <p class="rating-comment">{{ r.comment }}</p>
          </div>
        </div>
        <el-empty v-else description="暂无评价" :image-size="80" />

        <div v-if="task.status === 2" class="rating-form">
          <h4 class="section-title" style="font-size: 15px">提交评价</h4>
          <el-form :model="ratingForm" label-width="60px">
            <el-form-item label="评分">
              <el-rate v-model="ratingForm.score" />
            </el-form-item>
            <el-form-item label="评论">
              <el-input v-model="ratingForm.comment" type="textarea" :rows="3" placeholder="请输入评论" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" round @click="submitRating">提交评价</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </template>

    <!-- Apply Dialog -->
    <el-dialog v-model="showApplyDialog" title="申请任务" width="500px">
      <el-form :model="applyForm" label-width="80px">
        <el-form-item label="申请说明">
          <el-input v-model="applyForm.description" type="textarea" :rows="4" placeholder="请输入申请说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button round @click="showApplyDialog = false">取消</el-button>
        <el-button type="primary" round @click="handleApply">确认申请</el-button>
      </template>
    </el-dialog>

    <!-- Applications Dialog -->
    <el-dialog v-model="showApplicationsDialog" title="任务申请列表" width="600px">
      <el-table :data="applications" v-loading="appsLoading" empty-text="暂无申请">
        <el-table-column prop="userId" label="申请者" />
        <el-table-column prop="description" label="申请说明" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="申请时间" width="170">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center">
          <template #default="{ row }">
            <el-button type="success" size="small" round @click="handleManageApp(row.id, 1)">接受</el-button>
            <el-button type="danger" size="small" plain round @click="handleManageApp(row.id, 2)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 举报对话框 -->
    <el-dialog v-model="showReportDialog" title="举报任务" width="480px">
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
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { tasksApi, taskAppApi, taskRatingApi, reportsApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { WarningFilled } from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const task = ref(null)
const ratings = ref([])
const applications = ref([])
const appsLoading = ref(false)
const showApplyDialog = ref(false)
const showApplicationsDialog = ref(false)

const applyForm = reactive({ description: '' })
const ratingForm = reactive({ score: 5, comment: '' })

// 举报
const showReportDialog = ref(false)
const reporting = ref(false)
const reportForm = reactive({ reason: '' })

const isOwner = computed(() => task.value && userStore.userId && task.value.userId === userStore.userId)
const canApply = computed(() => !userStore.userIsBanned && task.value?.userId !== userStore.userId)

const taskTags = computed(() => {
  if (!task.value?.tags) return []
  return Array.isArray(task.value.tags) ? task.value.tags : task.value.tags.split(',')
})

const statusMap = {
  0: { label: '待接取', type: 'success' },
  1: { label: '进行中', type: '' },
  2: { label: '已完成', type: 'info' },
  3: { label: '已取消', type: 'danger' }
}

function statusLabel(s) { return statusMap[s]?.label ?? '未知' }
function statusTagType(s) { return statusMap[s]?.type ?? '' }
function formatDate(d) { return d ? new Date(d).toLocaleString('zh-CN') : '-' }

async function loadTask() {
  loading.value = true
  try {
    const res = await tasksApi.getOneTask(route.params.id)
    task.value = res.data
  } finally { loading.value = false }
}

async function loadRatings() {
  try { const res = await taskRatingApi.getByTask(route.params.id); ratings.value = res.data || [] } catch {}
}

async function loadApplications() {
  appsLoading.value = true
  try {
    const res = await taskAppApi.viewApplications(route.params.id)
    applications.value = res.data || []
  } finally { appsLoading.value = false }
}

async function handleApply() {
  await taskAppApi.apply({ taskId: route.params.id, description: applyForm.description })
  ElMessage.success('申请成功')
  showApplyDialog.value = false
  applyForm.description = ''
}

async function handleMarkComplete() {
  await ElMessageBox.confirm('确认标记此任务为已完成？', '提示')
  await tasksApi.markComplete(route.params.id)
  ElMessage.success('操作成功')
  loadTask()
}

async function handleCancelTask() {
  await ElMessageBox.confirm('确认取消此任务？', '提示')
  await tasksApi.cancelTask(route.params.id)
  ElMessage.success('操作成功')
  loadTask()
}

async function handleManageApp(applicationId, action) {
  await tasksApi.manageApplication(applicationId, action)
  ElMessage.success(action === 1 ? '已接受' : '已拒绝')
  loadApplications()
}

async function submitRating() {
  await taskRatingApi.add({ taskId: Number(route.params.id), rateeId: task.value?.userId, score: ratingForm.score, comment: ratingForm.comment })
  ElMessage.success('评价成功')
  ratingForm.score = 5
  ratingForm.comment = ''
  loadRatings()
}

async function submitReport() {
  if (!reportForm.reason.trim()) return
  reporting.value = true
  try {
    await reportsApi.submit({ taskId: Number(route.params.id), reason: reportForm.reason.trim() })
    ElMessage.success('举报已提交')
    showReportDialog.value = false
    reportForm.reason = ''
  } catch (e) {
    ElMessage.error('举报提交失败')
  } finally { reporting.value = false }
}

watch(showApplicationsDialog, (val) => { if (val) loadApplications() })
onMounted(() => { loadTask(); loadRatings() })
</script>

<style scoped>
.task-detail {
  padding: 4px;
  max-width: 900px;
  margin: 0 auto;
}

.detail-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-xl);
  padding: 32px;
  margin-bottom: 20px;
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.detail-title {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
  color: var(--color-text-primary);
  letter-spacing: -0.02em;
}

.section { margin-top: 24px; }

.section-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 10px;
}

.section-text {
  color: var(--color-text-regular);
  line-height: 1.75;
  white-space: pre-wrap;
}

.actions {
  margin-top: 28px;
  padding-top: 20px;
  border-top: 1px solid var(--color-border-light);
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.rating-list { margin: 14px 0; }

.rating-item {
  padding: 12px 0;
  border-bottom: 1px solid var(--color-border-light);
}

.rating-comment {
  margin: 6px 0 0;
  color: var(--color-text-secondary);
}

.rating-form {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--color-border-light);
}
</style>
