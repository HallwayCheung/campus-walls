<template>
  <div class="page-container animate-fade-in">
    <!-- Header -->
    <div class="page-header">
      <div class="page-title">帖子管理</div>
      <div class="header-actions">
        <el-input
          v-model="searchParam"
          placeholder="搜索帖子标题..."
          clearable
          class="search-input"
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button
          v-if="!userStore.userIsBanned"
          type="primary"
          round
          @click="$router.push('/posts/create')"
        >
          <el-icon><EditPen /></el-icon>
          发布帖子
        </el-button>
      </div>
    </div>

    <!-- Table Card -->
    <div class="table-card">
      <el-table
        :data="postList"
        v-loading="loading"
        highlight-current-row
        @row-click="handleRowClick"
        class="post-table"
      >
        <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="post-title-cell">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column label="标签" width="200">
          <template #default="{ row }">
            <el-tag
              v-for="tag in parseTags(row.tags)"
              :key="tag"
              size="small"
              effect="light"
              class="tag-item"
            >
              {{ tag }}
            </el-tag>
            <span v-if="!row.tags" class="no-tag">暂无标签</span>
          </template>
        </el-table-column>
        <el-table-column prop="likes" label="点赞" width="80" align="center">
          <template #default="{ row }">
            <span class="stat-num">{{ row.likes || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="collects" label="收藏" width="80" align="center">
          <template #default="{ row }">
            <span class="stat-num">{{ row.collects || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click.stop="$router.push(`/posts/${row.id}`)">
              查看
            </el-button>
            <el-button
              v-if="canEditPost(row)"
              type="warning"
              link
              size="small"
              @click.stop="$router.push(`/posts/${row.id}/edit`)"
            >
              编辑
            </el-button>
            <el-button
              v-if="canDeletePost(row)"
              type="danger"
              link
              size="small"
              @click.stop="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadPosts"
          @current-change="loadPosts"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { postsApi } from '../../api'
import { useUserStore } from '../../stores/user'
import { canEditPost as canEditPostPerm, canDeletePost as canDeletePostPerm } from '../../utils/permission'
import { Search, EditPen } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const searchParam = ref('')
const postList = ref([])

const pagination = ref({
  page: 1,
  size: 10,
  total: 0
})

function canEditPost(post) {
  return canEditPostPerm(userStore.role, post.userId, userStore.userId)
}

function canDeletePost(post) {
  return canDeletePostPerm(userStore.role, post.userId, userStore.userId)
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

function formatDate(dateStr) {
  if (!dateStr) return '--'
  const d = new Date(dateStr)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

async function loadPosts() {
  loading.value = true
  try {
    const res = await postsApi.selectPagePosts({
      current: pagination.value.page,
      size: pagination.value.size,
      searchParam: searchParam.value || undefined
    })
    const data = res.data
    if (data && Array.isArray(data.data)) {
      postList.value = data.data
      pagination.value.total = Number(data.total) || 0
    } else if (Array.isArray(data)) {
      postList.value = data
    }
  } catch (e) {
    ElMessage.error('加载帖子列表失败')
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.value.page = 1
  loadPosts()
}

function handleRowClick(row) {
  router.push(`/posts/${row.id}`)
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该帖子吗？此操作不可撤销。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await postsApi.removePost(row.id)
    ElMessage.success('删除成功')
    loadPosts()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped>
.table-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border-light);
  padding: 4px;
  box-shadow: var(--shadow-sm);
}

.search-input {
  width: 280px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: var(--radius-full) !important;
  padding: 4px 16px !important;
}

.post-table {
  cursor: pointer;
}

.post-table :deep(.el-table__row) {
  transition: background 0.15s;
}

.post-title-cell {
  font-weight: 600;
  color: var(--color-text-primary);
}

.tag-item {
  margin-right: 6px;
  margin-bottom: 4px;
}

.no-tag {
  color: var(--color-text-placeholder);
  font-size: 12px;
}

.stat-num {
  font-weight: 700;
  color: var(--color-primary);
  font-variant-numeric: tabular-nums;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
  padding: 16px 16px 8px;
  border-top: 1px solid var(--color-border-light);
}
</style>
