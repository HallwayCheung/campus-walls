<template>
  <div class="page-container animate-fade-in">
    <div class="page-header">
      <div class="page-title">我的收藏</div>
    </div>

    <div class="card-grid" v-loading="loading">
      <el-card
        v-for="item in collectionList"
        :key="item.id"
        class="collection-card"
        shadow="hover"
        @click="$router.push(`/posts/${item.postId || item.id}`)"
      >
        <div class="card-body">
          <h3 class="card-title">{{ item.title }}</h3>
          <p class="card-content">{{ truncate(item.content, 120) }}</p>
          <div class="card-footer">
            <span class="card-meta">
              <el-icon><Pointer /></el-icon>
              {{ item.likes || 0 }} 点赞
            </span>
            <span class="card-meta">
              <el-icon><Clock /></el-icon>
              {{ formatDate(item.createdAt) }}
            </span>
          </div>
        </div>
      </el-card>
    </div>

    <el-empty v-if="!loading && !collectionList.length" description="暂无收藏" />

    <div class="pagination-wrapper" v-if="pagination.total > 0">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[8, 16, 24]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="loadCollections"
        @current-change="loadCollections"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { collectsApi } from '../../api'
import { Pointer, Clock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const collectionList = ref([])

const pagination = ref({ page: 1, size: 8, total: 0 })

function truncate(str, len) {
  if (!str) return ''
  return str.length > len ? str.slice(0, len) + '...' : str
}

function formatDate(dateStr) {
  if (!dateStr) return '--'
  const d = new Date(dateStr)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

async function loadCollections() {
  loading.value = true
  try {
    const res = await collectsApi.myCollections({ current: pagination.value.page, size: pagination.value.size })
    const data = res.data
    if (data && Array.isArray(data.data)) {
      collectionList.value = data.data
      pagination.value.total = Number(data.total) || 0
    } else if (Array.isArray(data)) {
      collectionList.value = data
    }
  } catch (e) {
    ElMessage.error('加载收藏列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => { loadCollections() })
</script>

<style scoped>
.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.collection-card {
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all 0.25s ease;
}

.collection-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg) !important;
}

.card-body {
  display: flex;
  flex-direction: column;
  min-height: 120px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 10px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-content {
  font-size: 14px;
  color: var(--color-text-secondary);
  line-height: 1.6;
  margin: 0;
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  gap: 16px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--color-border-light);
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--color-text-placeholder);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
