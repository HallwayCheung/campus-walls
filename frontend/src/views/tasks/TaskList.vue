<template>
  <div class="page-container animate-fade-in">
    <div class="page-header">
      <div class="page-title">任务大厅</div>
      <div class="header-actions">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索任务标题..."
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
          v-if="!userStore.userIsBanned"
          type="primary"
          @click="$router.push('/tasks/create')"
        >
          <el-icon><Plus /></el-icon>
          发布任务
        </el-button>
      </div>
    </div>

    <el-card class="table-card">
      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        highlight-current-row
        @row-click="handleRowClick"
        class="task-table"
      >
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="task-title-cell">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reward" label="报酬" width="120">
          <template #default="{ row }">
            <span class="reward-text">{{ row.reward }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small" effect="plain">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="截止时间" width="170">
          <template #default="{ row }">
            <span :class="{ 'deadline-warning': isNearDeadline(row.deadline) }">
              {{ formatDate(row.deadline) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="发布时间" width="170">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click.stop="$router.push(`/tasks/${row.id}`)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="searchForm.current"
          v-model:page-size="searchForm.size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Plus } from '@element-plus/icons-vue'
import { tasksApi } from '../../api'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const searchForm = reactive({ keyword: '', current: 1, size: 10 })

const statusMap = {
  0: { label: '待接取', type: 'success' },
  1: { label: '进行中', type: '' },
  2: { label: '已完成', type: 'info' },
  3: { label: '已取消', type: 'danger' }
}

function statusLabel(s) { return statusMap[s]?.label ?? '未知' }
function statusTagType(s) { return statusMap[s]?.type ?? '' }

function formatDate(dateStr) {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function isNearDeadline(deadline) {
  if (!deadline) return false
  const d = new Date(deadline)
  return d.getTime() - Date.now() < 24 * 60 * 60 * 1000 && d.getTime() > Date.now()
}

async function loadData() {
  loading.value = true
  try {
    const res = await tasksApi.selectPageTask({
      current: searchForm.current,
      size: searchForm.size,
      searchParam: searchForm.keyword || undefined
    })
    const data = res.data
    tableData.value = data?.data || []
    total.value = Number(data?.total) || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() { searchForm.current = 1; loadData() }
function handleRowClick(row) { router.push(`/tasks/${row.id}`) }

onMounted(() => { loadData() })
</script>

<style scoped>
.search-input { width: 260px; }

.table-card { border-radius: var(--radius-lg); }

.task-table { cursor: pointer; }

.task-title-cell {
  font-weight: 500;
  color: var(--color-text-primary);
}

.reward-text {
  font-weight: 600;
  color: var(--color-primary);
}

.deadline-warning {
  color: var(--color-warning);
  font-weight: 500;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border-light);
}
</style>
