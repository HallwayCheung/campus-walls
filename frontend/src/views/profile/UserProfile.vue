<template>
  <div class="user-profile animate-fade-in" v-loading="loading">
    <div class="profile-card">
      <div class="profile-card-header">
        <div class="profile-header-left">
          <div class="profile-header-icon">
            <el-icon :size="22"><User /></el-icon>
          </div>
          <div>
            <h2 class="profile-title">个人中心</h2>
            <p class="profile-subtitle">查看和管理个人信息</p>
          </div>
        </div>
        <el-button
          v-if="!isSelf && userStore.userIsAdmin"
          type="primary"
          size="small"
          round
          @click="$router.push({ name: 'Users' })"
        >
          用户管理
        </el-button>
      </div>

      <div v-if="userInfo" class="profile-content">
        <div class="avatar-section">
          <el-avatar :size="88" :src="userInfo.avatar" class="profile-avatar">
            {{ (userInfo.nickname || 'U').charAt(0) }}
          </el-avatar>
          <h3 class="nickname">{{ userInfo.nickname || '未设置昵称' }}</h3>
          <el-tag :type="roleTagType" size="large" effect="light" round>{{ roleText }}</el-tag>
        </div>

        <el-descriptions :column="1" border class="info-section">
          <el-descriptions-item label="用户ID">{{ userInfo.id }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ userInfo.nickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag :type="roleTagType" size="small">{{ roleText }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item v-if="isSelf" label="邮箱">{{ userInfo.email || '-' }}</el-descriptions-item>
          <el-descriptions-item v-if="isSelf" label="手机号">{{ userInfo.phoneNumber || '-' }}</el-descriptions-item>
          <el-descriptions-item v-if="userInfo.createdAt" label="注册时间">
            {{ formatDate(userInfo.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item v-if="userInfo.updatedAt" label="最后更新">
            {{ formatDate(userInfo.updatedAt) }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <el-empty v-else-if="!loading" description="未找到用户信息" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { userApi } from '@/api/index'
import { useUserStore } from '@/stores/user'
import { User } from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const userInfo = ref(null)

const targetUserId = computed(() => route.query.userId || '')
const isSelf = computed(() => {
  if (!targetUserId.value) return true
  return userInfo.value?.id === userStore.userId
})

const roleMap = { '-1': '已封禁', '0': '普通用户', '1': '管理员', '2': '超级管理员' }
const roleTagMap = { '-1': 'danger', '0': 'info', '1': 'warning', '2': 'success' }

const roleText = computed(() => roleMap[String(userInfo.value?.role ?? '')] || '未知')
const roleTagType = computed(() => roleTagMap[String(userInfo.value?.role ?? '')] || 'info')

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleString('zh-CN')
}

async function loadProfile() {
  loading.value = true
  try {
    const id = targetUserId.value || undefined
    const res = await userApi.getUser(id)
    userInfo.value = res.data
  } finally { loading.value = false }
}

onMounted(() => { loadProfile() })
</script>

<style scoped>
.user-profile {
  max-width: 680px;
  margin: 0 auto;
  padding: 4px;
}

.profile-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border-light);
  padding: 32px;
  box-shadow: var(--shadow-sm);
}

.profile-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--color-border-light);
}

.profile-header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.profile-header-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(124, 58, 237, 0.3);
}

.profile-title {
  margin: 0 0 4px;
  font-size: 22px;
  font-weight: 800;
  color: var(--color-text-primary);
  letter-spacing: -0.02em;
}

.profile-subtitle {
  margin: 0;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.profile-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  padding: 24px 0;
}

.profile-avatar {
  border: 4px solid var(--color-primary-bg);
  box-shadow: 0 4px 16px rgba(124, 58, 237, 0.15);
}

.nickname {
  margin: 0;
  font-size: 22px;
  font-weight: 800;
  color: var(--color-text-primary);
  letter-spacing: -0.02em;
}

.info-section { margin-top: 8px; }
</style>
