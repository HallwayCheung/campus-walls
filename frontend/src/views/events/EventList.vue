<template>
  <div class="page-container animate-fade-in">
    <div class="page-header">
      <div class="page-title">校园活动</div>
      <div class="header-actions">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索活动标题..."
          clearable
          class="search-input"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button
          v-if="userStore.userIsAdmin"
          type="primary"
          @click="showCreateDialog = true"
        >
          <el-icon><Plus /></el-icon>
          发布活动
        </el-button>
      </div>
    </div>

    <div class="card-grid" v-loading="loading">
      <el-card
        v-for="event in events"
        :key="event.id"
        class="event-card"
        shadow="hover"
        @click="$router.push(`/events/${event.id}`)"
      >
        <div class="event-card-top">
          <div class="event-date-badge">
            <span class="event-date-day">{{ getDay(event.date) }}</span>
            <span class="event-date-month">{{ getMonth(event.date) }}</span>
          </div>
          <div class="event-card-body">
            <h3 class="event-title">{{ event.title }}</h3>
            <div class="event-meta">
              <p><el-icon><Calendar /></el-icon> {{ formatDate(event.date) }}</p>
              <p><el-icon><Location /></el-icon> {{ event.location || '待定' }}</p>
            </div>
            <p class="event-desc">{{ truncate(event.description) }}</p>
          </div>
        </div>
      </el-card>
      <el-empty v-if="!loading && !events.length" description="暂无活动" />
    </div>

    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="searchForm.current"
        v-model:page-size="searchForm.size"
        :page-sizes="[8, 12, 24]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- Create Event Dialog -->
    <el-dialog v-model="showCreateDialog" title="发布活动" width="600px">
      <el-form ref="formRef" :model="eventForm" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="eventForm.title" placeholder="请输入活动标题" />
        </el-form-item>
        <el-form-item label="活动日期" prop="date">
          <el-date-picker v-model="eventForm.date" type="datetime" placeholder="请选择活动日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="地点" prop="location">
          <el-input v-model="eventForm.location" placeholder="请输入活动地点" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="eventForm.description" type="textarea" :rows="4" placeholder="请输入活动描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="creating">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import { Search, Plus, Calendar, Location } from '@element-plus/icons-vue'
import { eventsApi } from '../../api'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const creating = ref(false)
const events = ref([])
const total = ref(0)
const showCreateDialog = ref(false)
const formRef = ref(null)

const searchForm = reactive({ keyword: '', current: 1, size: 8 })
const eventForm = reactive({ title: '', date: '', location: '', description: '' })

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  date: [{ required: true, message: '请选择活动日期', trigger: 'change' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }]
}

function formatDate(d) { return d ? new Date(d).toLocaleString('zh-CN') : '-' }
function truncate(str) { return str ? (str.length > 80 ? str.slice(0, 80) + '...' : str) : '' }

function getDay(d) {
  if (!d) return '--'
  return new Date(d).getDate()
}

function getMonth(d) {
  if (!d) return ''
  const months = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
  return months[new Date(d).getMonth()]
}

async function loadData() {
  loading.value = true
  try {
    const res = await eventsApi.selectPageEvents({ current: searchForm.current, size: searchForm.size, searchParam: searchForm.keyword || undefined })
    const data = res.data
    events.value = data?.data || []
    total.value = Number(data?.total) || 0
  } finally { loading.value = false }
}

function handleSearch() { searchForm.current = 1; loadData() }

async function handleCreate() {
  await formRef.value.validate()
  creating.value = true
  try {
    await eventsApi.addEvent(eventForm)
    ElMessage.success('发布成功')
    showCreateDialog.value = false
    Object.assign(eventForm, { title: '', date: '', location: '', description: '' })
    loadData()
  } finally { creating.value = false }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.search-input { width: 260px; }

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}

.event-card {
  cursor: pointer;
  transition: all 0.25s ease;
  border-radius: var(--radius-lg);
}

.event-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg) !important;
}

.event-card-top {
  display: flex;
  gap: 16px;
}

.event-date-badge {
  width: 52px;
  height: 56px;
  border-radius: var(--radius-md);
  background: var(--color-primary-bg);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.event-date-day {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-primary);
  line-height: 1;
}

.event-date-month {
  font-size: 11px;
  color: var(--color-primary-light);
  margin-top: 2px;
}

.event-card-body { flex: 1; min-width: 0; }

.event-title {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.event-meta p {
  margin: 3px 0;
  font-size: 13px;
  color: var(--color-text-secondary);
  display: flex;
  align-items: center;
  gap: 4px;
}

.event-desc {
  margin-top: 8px;
  font-size: 13px;
  color: var(--color-text-secondary);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
