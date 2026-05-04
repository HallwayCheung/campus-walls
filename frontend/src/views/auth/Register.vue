<template>
  <div class="register-wrapper">
    <div class="bg-decoration">
      <div class="bg-circle c1"></div>
      <div class="bg-circle c2"></div>
      <div class="bg-circle c3"></div>
      <div class="bg-circle c4"></div>
      <div class="bg-grid"></div>
    </div>

    <div class="register-card animate-fade-in">
      <div class="card-header">
        <div class="app-logo">
          <el-icon :size="28"><School /></el-icon>
        </div>
        <h2 class="app-title">加入校园墙</h2>
        <p class="app-subtitle">创建你的账号，开始探索校园</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        @keyup.enter="handleRegister"
        class="register-form"
        size="large"
      >
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名（至少3位）"
            :prefix-icon="User"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码（至少6位）"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            class="register-btn"
            @click="handleRegister"
          >
            {{ loading ? '注册中...' : '注 册' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="card-footer">
        <span class="footer-text">已有账号？</span>
        <router-link to="/login" class="footer-link">立即登录</router-link>
      </div>
    </div>

    <div class="copyright">
      Campus Wall &copy; {{ new Date().getFullYear() }}
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, School } from '@element-plus/icons-vue'
import { userApi } from '@/api/index'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, message: '用户名长度不少于3位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userApi.register({
      username: form.username,
      password: form.password
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-wrapper {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f0a2e 0%, #1a1145 25%, #2d1b69 50%, #4c1d95 75%, #7c3aed 100%);
  position: relative;
  overflow: hidden;
}

.bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.bg-circle {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
}

.c1 { width: 600px; height: 600px; top: -200px; right: -100px; background: rgba(124, 58, 237, 0.3); }
.c2 { width: 400px; height: 400px; bottom: -100px; left: -80px; background: rgba(6, 182, 212, 0.2); }
.c3 { width: 300px; height: 300px; top: 30%; left: 20%; background: rgba(168, 85, 247, 0.15); }
.c4 { width: 200px; height: 200px; bottom: 20%; right: 15%; background: rgba(124, 58, 237, 0.2); }

.bg-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255,255,255,0.02) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255,255,255,0.02) 1px, transparent 1px);
  background-size: 60px 60px;
}

.register-card {
  width: 420px;
  padding: 48px 40px 40px;
  background: rgba(255, 255, 255, 0.97);
  border-radius: 24px;
  box-shadow:
    0 25px 50px rgba(0, 0, 0, 0.2),
    0 0 0 1px rgba(255, 255, 255, 0.1) inset;
  backdrop-filter: blur(20px);
  position: relative;
  z-index: 1;
}

.card-header {
  text-align: center;
  margin-bottom: 36px;
}

.app-logo {
  width: 60px;
  height: 60px;
  border-radius: 18px;
  background: linear-gradient(135deg, #7c3aed, #a855f7);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 18px;
  box-shadow: 0 12px 24px rgba(124, 58, 237, 0.35);
}

.app-title {
  font-size: 24px;
  font-weight: 800;
  color: #0f172a;
  margin: 0 0 8px;
  letter-spacing: -0.03em;
}

.app-subtitle {
  font-size: 14px;
  color: #94a3b8;
  margin: 0;
}

.register-form {
  margin-bottom: 4px;
}

.register-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.register-form :deep(.el-input__wrapper) {
  padding: 10px 14px;
  border-radius: 12px !important;
  box-shadow: 0 0 0 1px #e2e8f0 inset !important;
  transition: all 0.2s;
  background: #f8fafc;
}

.register-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #cbd5e1 inset !important;
  background: #fff;
}

.register-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #7c3aed inset !important;
  background: #fff;
}

.register-form :deep(.el-input__inner) {
  font-size: 14px;
  font-weight: 500;
}

.register-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.5px;
  margin-top: 8px;
  background: linear-gradient(135deg, #7c3aed, #a855f7) !important;
  border: none !important;
  box-shadow: 0 4px 14px rgba(124, 58, 237, 0.35) !important;
  transition: all 0.3s !important;
}

.register-btn:hover {
  box-shadow: 0 6px 20px rgba(124, 58, 237, 0.45) !important;
  transform: translateY(-1px);
}

.register-btn:active {
  transform: translateY(0);
}

.card-footer {
  text-align: center;
  padding-top: 8px;
}

.footer-text {
  font-size: 14px;
  color: #94a3b8;
}

.footer-link {
  font-size: 14px;
  color: #7c3aed;
  font-weight: 600;
  text-decoration: none;
  margin-left: 4px;
  transition: color 0.2s;
}

.footer-link:hover {
  color: #6d28d9;
}

.copyright {
  position: absolute;
  bottom: 28px;
  color: rgba(255, 255, 255, 0.3);
  font-size: 13px;
  z-index: 1;
}
</style>
