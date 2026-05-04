<template>
  <view class="login-page">
    <view class="login-bg">
      <view class="bg-circle c1"></view>
      <view class="bg-circle c2"></view>
      <view class="bg-circle c3"></view>
      <view class="bg-circle c4"></view>
    </view>

    <view class="login-content">
      <view class="login-logo">
        <view class="logo-icon-wrap">
          <text class="logo-icon">🎓</text>
        </view>
        <text class="logo-title">校园墙</text>
        <view class="logo-divider"></view>
        <text class="logo-sub">分享校园生活</text>
      </view>

      <view class="login-form">
        <view class="form-group">
          <text class="form-label">用户名</text>
          <input class="form-input" v-model="form.username" placeholder="请输入用户名" />
        </view>
        <view class="form-group">
          <text class="form-label">密码</text>
          <input class="form-input" v-model="form.password" type="password" placeholder="请输入密码" />
        </view>

        <button class="btn-primary login-btn" :loading="loading" @click="handleLogin">登 录</button>

        <view class="register-link" @click="goRegister">
          <text>还没有账号？</text>
          <text class="link">立即注册</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { userApi } from '../../api'
import { useUserStore } from '../../store/user'

const store = useUserStore()
const loading = ref(false)
const form = ref({ username: '', password: '' })

async function handleLogin() {
  if (!form.value.username || !form.value.password) {
    uni.showToast({ title: '请填写完整', icon: 'none' })
    return
  }
  loading.value = true
  try {
    const res = await userApi.login(form.value)
    store.setToken(res.data.token || res.data)
    const tokenPayload = JSON.parse(atob((res.data.token || res.data).split('.')[1]))
    const userRes = await userApi.getUser(tokenPayload.sub)
    store.setUserInfo(userRes.data)
    uni.switchTab({ url: '/pages/index/index' })
  } catch (e) {
    // handled by request util
  } finally {
    loading.value = false
  }
}

function goRegister() {
  uni.navigateTo({ url: '/pages/register/index' })
}
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.login-page {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  @include gradient-primary;
}

.login-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;

  .bg-circle {
    position: absolute;
    border-radius: 50%;
  }
  .c1 {
    width: 600rpx;
    height: 600rpx;
    top: -160rpx;
    right: -140rpx;
    background: radial-gradient(circle, rgba(201, 162, 39, 0.12) 0%, rgba(201, 162, 39, 0.02) 70%);
  }
  .c2 {
    width: 400rpx;
    height: 400rpx;
    bottom: 120rpx;
    left: -120rpx;
    background: radial-gradient(circle, rgba(201, 162, 39, 0.1) 0%, rgba(201, 162, 39, 0.01) 70%);
  }
  .c3 {
    width: 260rpx;
    height: 260rpx;
    top: 28%;
    right: 10%;
    background: radial-gradient(circle, rgba(232, 213, 163, 0.08) 0%, transparent 70%);
  }
  .c4 {
    width: 180rpx;
    height: 180rpx;
    bottom: 30%;
    left: 15%;
    background: radial-gradient(circle, rgba(201, 162, 39, 0.06) 0%, transparent 70%);
  }
}

.login-content {
  position: relative;
  z-index: 2;
  padding: 180rpx 60rpx 0;
}

.login-logo {
  text-align: center;
  margin-bottom: 72rpx;

  .logo-icon-wrap {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 120rpx;
    height: 120rpx;
    border-radius: 50%;
    background: rgba(201, 162, 39, 0.1);
    border: 2rpx solid rgba(201, 162, 39, 0.2);
    margin-bottom: 20rpx;
  }

  .logo-icon {
    font-size: 60rpx;
  }

  .logo-title {
    display: block;
    font-size: 56rpx;
    font-weight: 800;
    color: $text-on-dark;
    letter-spacing: 8rpx;
  }

  .logo-divider {
    display: block;
    width: 80rpx;
    height: 4rpx;
    margin: 16rpx auto;
    border-radius: 2rpx;
    background: linear-gradient(90deg, transparent, $accent, transparent);
  }

  .logo-sub {
    display: block;
    font-size: 26rpx;
    color: $accent-light;
    letter-spacing: 2rpx;
    margin-top: 4rpx;
  }
}

.login-form {
  @include glass-card;
  background: rgba(255, 255, 255, 0.06);
  border: 1rpx solid rgba(201, 162, 39, 0.2);
  border-radius: $radius-xl;
  padding: 48rpx 40rpx;
  box-shadow: 0 8rpx 40rpx rgba(0, 0, 0, 0.3), inset 0 1rpx 0 rgba(201, 162, 39, 0.08);
}

.form-group {
  margin-bottom: 32rpx;
}

.form-label {
  display: block;
  font-size: 26rpx;
  font-weight: 600;
  color: $accent-light;
  margin-bottom: 12rpx;
  letter-spacing: 1rpx;
}

.form-input {
  width: 100%;
  height: 88rpx;
  background: rgba(255, 255, 255, 0.05);
  border: 2rpx solid rgba(255, 255, 255, 0.1);
  border-bottom: 2rpx solid rgba(255, 255, 255, 0.15);
  border-radius: $radius-md;
  padding: 0 24rpx;
  font-size: 28rpx;
  color: $text-on-dark;
  box-sizing: border-box;
  transition: border-color 0.3s, background 0.3s;

  &::placeholder {
    color: rgba(255, 255, 255, 0.35);
  }

  &:focus {
    border-color: $accent;
    border-bottom-color: $accent;
    background: rgba(255, 255, 255, 0.08);
    box-shadow: 0 2rpx 0 $accent;
  }
}

.login-btn {
  margin-top: 20rpx;
  width: 100%;
  height: 92rpx;
  line-height: 92rpx;
  background: linear-gradient(135deg, $accent-dark, $accent, $accent-light);
  border: none;
  border-radius: $radius-md;
  font-size: 30rpx;
  font-weight: 700;
  color: $primary-dark;
  letter-spacing: 8rpx;
  box-shadow: $shadow-gold;
  transition: all 0.2s;

  &:active {
    transform: scale(0.98);
    box-shadow: 0 2rpx 10rpx rgba(201, 162, 39, 0.3);
  }
}

.register-link {
  text-align: center;
  margin-top: 36rpx;
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.5);

  .link {
    color: $accent;
    font-weight: 600;
    margin-left: 8rpx;
  }
}
</style>
