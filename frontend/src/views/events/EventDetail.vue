<template>
  <div class="event-detail animate-fade-in" v-loading="loading">
    <template v-if="event">
      <div class="detail-card">
        <div class="detail-header">
          <h2 class="detail-title">{{ event.title }}</h2>
          <div class="header-actions" v-if="canEdit">
            <el-button type="primary" size="small" @click="showEditDialog = true">编辑</el-button>
            <el-button type="danger" size="small" plain @click="handleDelete">删除</el-button>
          </div>
        </div>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="活动日期">{{ formatDate(event.date) }}</el-descriptions-item>
          <el-descriptions-item label="活动地点">{{ event.location || '待定' }}</el-descriptions-item>
          <el-descriptions-item label="发布时间">{{ formatDate(event.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="发布者">{{ event.userId }}</el-descriptions-item>
        </el-descriptions>

        <div class="section">
          <h3 class="section-title">活动描述</h3>
          <p class="section-text">{{ event.description || '无' }}</p>
        </div>
      </div>
    </template>

    <el-dialog v-model="showEditDialog" title="编辑活动" width="600px">
      <el-form ref="editFormRef" :model="editForm" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="editForm.title" />
        </el-form-item>
        <el-form-item label="活动日期" prop="date">
          <el-date-picker v-model="editForm.date" type="datetime" style="width: 100%" />
        </el-form-item>
        <el-form-item label="地点" prop="location">
          <el-input v-model="editForm.location" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="editForm.description" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleUpdate" :loading="updating">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { eventsApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const updating = ref(false)
const event = ref(null)
const showEditDialog = ref(false)
const editFormRef = ref(null)

const editForm = reactive({ title: '', date: '', location: '', description: '' })

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  date: [{ required: true, message: '请选择活动日期', trigger: 'change' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }]
}

const canEdit = computed(() => {
  if (!userStore.userIsAdmin) return false
  return event.value?.userId === userStore.userId
})

function formatDate(d) { return d ? new Date(d).toLocaleString('zh-CN') : '-' }

async function loadEvent() {
  loading.value = true
  try {
    const res = await eventsApi.getEvent(route.params.id)
    event.value = res.data
  } finally { loading.value = false }
}

function openEditForm() {
  Object.assign(editForm, { title: event.value.title, date: event.value.date, location: event.value.location || '', description: event.value.description || '' })
}

async function handleUpdate() {
  await editFormRef.value.validate()
  updating.value = true
  try {
    await eventsApi.updateEvent({ ...editForm, id: event.value.id })
    ElMessage.success('修改成功')
    showEditDialog.value = false
    loadEvent()
  } finally { updating.value = false }
}

async function handleDelete() {
  await ElMessageBox.confirm('确认删除此活动？', '提示', { type: 'warning' })
  await eventsApi.deleteEvent(event.value.id)
  ElMessage.success('删除成功')
  router.push('/events')
}

watch(showEditDialog, (val) => { if (val) openEditForm() })
onMounted(() => { loadEvent() })
</script>

<style scoped>
.event-detail {
  padding: 4px;
  max-width: 900px;
  margin: 0 auto;
}

.detail-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  padding: 28px;
  border: 1px solid var(--color-border-light);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.detail-title {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.section { margin-top: 20px; }

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 8px;
}

.section-text {
  color: var(--color-text-regular);
  line-height: 1.7;
  white-space: pre-wrap;
}
</style>
