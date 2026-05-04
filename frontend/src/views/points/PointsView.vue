<template>
  <div class="points-container animate-fade-in">
    <div class="total-card gradient-card">
      <div class="total-content">
        <div class="total-icon">
          <el-icon :size="28"><Coin /></el-icon>
        </div>
        <span class="total-label">当前积分</span>
        <span class="total-value">{{ totalPoints }}</span>
      </div>
    </div>

    <div class="records-section">
      <div class="section-title">
        <el-icon><Document /></el-icon>
        积分明细
      </div>

      <el-card>
        <el-table
          :data="records"
          v-loading="loading"
          stripe
          empty-text="暂无积分记录"
        >
          <el-table-column label="变动" width="120">
            <template #default="{ row }">
              <span :class="row.amount >= 0 ? 'amount-positive' : 'amount-negative'" class="amount-value">
                {{ row.amount >= 0 ? '+' : '' }}{{ row.amount }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="source" label="来源" min-width="200" />
          <el-table-column label="时间" width="180">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrapper" v-if="total > 0">
          <el-pagination
            v-model:current-page="page"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            @current-change="fetchRecords"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { pointsApi } from '../../api'
import { Coin, Document } from '@element-plus/icons-vue'

const totalPoints = ref(0)
const records = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

function formatTime(time) { return time ? new Date(time).toLocaleString('zh-CN') : '' }

async function fetchTotal() {
  try { const res = await pointsApi.total(); totalPoints.value = res.data ?? 0 } catch {}
}

async function fetchRecords() {
  loading.value = true
  try {
    const res = await pointsApi.records({ current: page.value, size: pageSize.value })
    const data = res.data
    records.value = data?.data || []
    total.value = Number(data?.total) || 0
  } catch {} finally { loading.value = false }
}

onMounted(() => { fetchTotal(); fetchRecords() })
</script>

<style scoped>
.points-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 4px;
}

.total-card {
  margin-bottom: 28px;
  border-radius: var(--radius-xl) !important;
}

.total-card :deep(.el-card__body) {
  padding: 36px;
}

.total-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #fff;
}

.total-icon {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 14px;
}

.total-label {
  font-size: 15px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.total-value {
  font-size: 48px;
  font-weight: 700;
  letter-spacing: 2px;
  font-variant-numeric: tabular-nums;
}

.amount-value {
  font-weight: 700;
  font-size: 15px;
  font-variant-numeric: tabular-nums;
}

.amount-positive { color: var(--color-success); }
.amount-negative { color: var(--color-danger); }

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border-light);
}
</style>
