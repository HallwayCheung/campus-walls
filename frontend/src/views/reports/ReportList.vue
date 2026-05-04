<template>
  <div class="report-container animate-fade-in">
    <div class="page-header">
      <div class="page-title">举报管理</div>
    </div>

    <el-card>
      <el-table
        :data="reports"
        v-loading="loading"
        stripe
        empty-text="暂无举报记录"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.postId ? '' : 'warning'" size="small" effect="plain">
              {{ row.postId ? '帖子' : '任务' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="举报原因" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small" effect="plain">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              type="primary"
              size="small"
              @click="openHandleDialog(row)"
            >
              处理
            </el-button>
            <span v-else class="handled-text">已处理</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="fetchReports"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="处理举报" width="420px" :close-on-click-modal="false">
      <div class="dialog-info">
        <p class="dialog-reason"><strong>举报原因：</strong>{{ currentReport?.reason }}</p>
      </div>
      <div class="dialog-actions">
        <el-button type="success" :loading="handling" @click="handleReport('RESOLVED')">
          通过处理
        </el-button>
        <el-button type="danger" :loading="handling" plain @click="handleReport('REJECTED')">
          驳回举报
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { reportsApi } from '../../api'

const reports = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const currentReport = ref(null)
const handling = ref(false)

const statusMap = { PENDING: '待处理', RESOLVED: '已处理', REJECTED: '已驳回' }
const statusColorMap = { PENDING: 'warning', RESOLVED: 'success', REJECTED: 'danger' }

function statusLabel(status) { return statusMap[status] || status }
function statusTagType(status) { return statusColorMap[status] || 'info' }
function formatTime(time) { return time ? new Date(time).toLocaleString('zh-CN') : '' }

async function fetchReports() {
  loading.value = true
  try {
    const res = await reportsApi.list({ current: page.value, size: pageSize.value })
    const data = res.data
    reports.value = data?.data || []
    total.value = Number(data?.total) || 0
  } catch {} finally { loading.value = false }
}

function openHandleDialog(report) {
  currentReport.value = report
  dialogVisible.value = true
}

async function handleReport(status) {
  handling.value = true
  try {
    await reportsApi.handle(currentReport.value.id, status)
    ElMessage.success(status === 'RESOLVED' ? '举报已通过处理' : '举报已驳回')
    dialogVisible.value = false
    currentReport.value = null
    fetchReports()
  } catch {} finally { handling.value = false }
}

onMounted(() => { fetchReports() })
</script>

<style scoped>
.report-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 4px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border-light);
}

.handled-text {
  color: var(--color-text-placeholder);
  font-size: 13px;
}

.dialog-info {
  margin-bottom: 20px;
}

.dialog-reason {
  margin: 0;
  color: var(--color-text-regular);
  font-size: 14px;
  line-height: 1.6;
}

.dialog-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}
</style>
