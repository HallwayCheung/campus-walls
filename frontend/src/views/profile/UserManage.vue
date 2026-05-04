<template>
  <div class="user-manage animate-fade-in">
    <div class="page-header">
      <div class="page-title">{{ userStore.userIsAdmin ? '用户管理' : '查找用户' }}</div>
    </div>

    <div class="manage-card">
      <div class="search-section">
        <span class="section-title">
          <el-icon><Search /></el-icon>
          查询用户
        </span>

        <el-form :inline="true" class="search-form">
          <el-form-item label="目标用户ID">
            <el-input
              v-model="targetUserId"
              placeholder="请输入用户ID"
              clearable
              style="width: 240px"
              @keyup.enter="fetchUser"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" round :loading="loading" @click="fetchUser">
              查询用户
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <template v-if="userInfo">
        <el-divider content-position="left">用户信息</el-divider>

        <div class="user-card">
          <div class="user-card-left">
            <el-avatar :size="60" :src="userInfo.avatar">
              {{ (userInfo.nickname || 'U').charAt(0) }}
            </el-avatar>
          </div>
          <div class="user-card-right">
            <div class="user-card-name">{{ userInfo.nickname || '未设置昵称' }}</div>
            <el-tag :type="roleTagType" size="small" effect="light">{{ roleText }}</el-tag>
          </div>
        </div>

        <el-descriptions :column="2" border style="margin-top: 20px">
          <el-descriptions-item label="用户ID">{{ userInfo.id }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ userInfo.nickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag :type="roleTagType" size="small">{{ roleText }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatDate(userInfo.createdAt) }}</el-descriptions-item>
        </el-descriptions>

        <!-- 管理员操作区域 -->
        <template v-if="userStore.userIsAdmin">
          <el-divider content-position="left">权限操作</el-divider>

          <div class="action-grid">
            <div
              class="action-card action-ban"
              :class="{ disabled: userInfo.role === -1 }"
              @click="userInfo.role !== -1 && confirmAction('ban', '封禁用户', `确定要封禁用户【${userInfo.nickname || userInfo.id}】吗？封禁后该用户将无法登录。`)"
            >
              <div class="action-icon-wrapper ban">
                <el-icon :size="24"><CircleClose /></el-icon>
              </div>
              <span class="action-label">封禁用户</span>
              <span class="action-desc">禁止该用户登录</span>
            </div>
            <div
              class="action-card action-unban"
              :class="{ disabled: userInfo.role !== -1 }"
              @click="userInfo.role === -1 && confirmAction('unban', '解封用户', `确定要解封用户【${userInfo.nickname || userInfo.id}】吗？`)"
            >
              <div class="action-icon-wrapper unban">
                <el-icon :size="24"><CircleCheck /></el-icon>
              </div>
              <span class="action-label">解封用户</span>
              <span class="action-desc">恢复该用户权限</span>
            </div>
            <div
              v-if="userStore.userIsSuperAdmin"
              class="action-card action-promote"
              :class="{ disabled: userInfo.role >= 1 }"
              @click="userInfo.role < 1 && confirmAction('promote', '提升管理员', `确定将用户【${userInfo.nickname || userInfo.id}】提升为管理员吗？`)"
            >
              <div class="action-icon-wrapper promote">
                <el-icon :size="24"><Top /></el-icon>
              </div>
              <span class="action-label">提升管理员</span>
              <span class="action-desc">赋予管理员权限</span>
            </div>
            <div
              v-if="userStore.userIsSuperAdmin"
              class="action-card action-demote"
              :class="{ disabled: userInfo.role !== 1 }"
              @click="userInfo.role === 1 && confirmAction('demote', '取消管理员', `确定取消用户【${userInfo.nickname || userInfo.id}】的管理员权限吗？`)"
            >
              <div class="action-icon-wrapper demote">
                <el-icon :size="24"><Bottom /></el-icon>
              </div>
              <span class="action-label">取消管理员</span>
              <span class="action-desc">撤销管理员权限</span>
            </div>
          </div>
        </template>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userApi } from '@/api/index'
import { useUserStore } from '@/stores/user'
import { Search, CircleClose, CircleCheck, Top, Bottom } from '@element-plus/icons-vue'

const userStore = useUserStore()
const targetUserId = ref('')
const loading = ref(false)
const userInfo = ref(null)

const roleMap = { '-1': '已封禁', '0': '普通用户', '1': '管理员', '2': '超级管理员' }
const roleTagMap = { '-1': 'danger', '0': 'info', '1': 'warning', '2': 'success' }

const roleText = computed(() => roleMap[String(userInfo.value?.role ?? '')] || '未知')
const roleTagType = computed(() => roleTagMap[String(userInfo.value?.role ?? '')] || 'info')

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleString('zh-CN')
}

async function fetchUser() {
  if (!targetUserId.value) { ElMessage.warning('请输入用户ID'); return }
  loading.value = true
  try {
    const res = await userApi.getUser(targetUserId.value)
    userInfo.value = res.data
    ElMessage.success('查询成功')
  } catch { userInfo.value = null } finally { loading.value = false }
}

function confirmAction(action, title, message) {
  ElMessageBox.confirm(message, title, { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(() => executeAction(action))
    .catch(() => {})
}

async function executeAction(action) {
  const id = userInfo.value.id
  loading.value = true
  try {
    switch (action) {
      case 'ban': await userApi.banUser(id); ElMessage.success('已封禁该用户'); break
      case 'unban': await userApi.unbanUser(id); ElMessage.success('已解封该用户'); break
      case 'promote': await userApi.promoteToAdmin(id); ElMessage.success('已提升为管理员'); break
      case 'demote': await userApi.demoteAdmin(id); ElMessage.success('已取消管理员权限'); break
    }
    await fetchUser()
  } finally { loading.value = false }
}
</script>

<style scoped>
.user-manage {
  max-width: 900px;
  margin: 0 auto;
  padding: 4px;
}

.manage-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border-light);
  padding: 32px;
  box-shadow: var(--shadow-sm);
}

.search-section { margin-bottom: 12px; }

.section-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.search-form { margin-bottom: 12px; }

.user-card {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 20px;
  background: var(--color-bg-page);
  border-radius: var(--radius-lg);
}

.user-card-name {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 6px;
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.action-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 24px 16px;
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border-light);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  text-align: center;
}

.action-card:not(.disabled):hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-md);
}

.action-card.disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.action-icon-wrapper {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.action-icon-wrapper.ban { background: var(--color-danger-light); color: var(--color-danger); }
.action-icon-wrapper.unban { background: var(--color-success-light); color: var(--color-success); }
.action-icon-wrapper.promote { background: var(--color-warning-light); color: var(--color-warning); }
.action-icon-wrapper.demote { background: var(--color-info-light); color: var(--color-info); }

.action-label {
  font-weight: 700;
  font-size: 14px;
  color: var(--color-text-primary);
}

.action-desc {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.action-ban:not(.disabled):hover { border-color: var(--color-danger); }
.action-unban:not(.disabled):hover { border-color: var(--color-success); }
.action-promote:not(.disabled):hover { border-color: var(--color-warning); }
.action-demote:not(.disabled):hover { border-color: var(--color-info); }
</style>
