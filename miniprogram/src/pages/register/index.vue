<template>
  <view class="register-page">
    <view class="register-bg">
      <view class="bg-circle c1"></view>
      <view class="bg-circle c2"></view>
      <view class="bg-circle c3"></view>
    </view>

    <view class="register-content">
      <view class="register-header">
        <view class="header-icon-wrap">
          <text class="header-icon">🎓</text>
        </view>
        <text class="header-title">创建账号</text>
        <view class="header-divider"></view>
        <text class="header-sub">加入校园墙社区</text>
      </view>

      <view class="register-form">
        <view class="form-group">
          <text class="form-label">用户名</text>
          <input class="form-input" v-model="form.username" placeholder="请输入用户名" />
        </view>
        <view class="form-group">
          <text class="form-label">昵称</text>
          <input class="form-input" v-model="form.nickname" placeholder="请输入昵称" />
        </view>
        <view class="form-group">
          <text class="form-label">密码</text>
          <input class="form-input" v-model="form.password" type="password" placeholder="请输入密码" />
        </view>
        <view class="form-group">
          <text class="form-label">确认密码</text>
          <input class="form-input" v-model="form.confirmPassword" type="password" placeholder="再次输入密码" />
        </view>

        <button class="btn-primary register-btn" :loading="loading" @click="handleRegister">注 册</button>

        <view class="login-link" @click="goLogin">
          <text>已有账号？</text>
          <text class="link">去登录</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { userApi } from '../../api'

const loading = ref(false)
const form = ref({ username: '', nickname: '', password: '', confirmPassword: '' })

async function handleRegister() {
  const f = form.value
  if (!f.username || !f.password) {
    uni.showToast({ title: '请填写完整', icon: 'none' })
    return
  }
  if (f.password !== f.confirmPassword) {
    uni.showToast({ title: '两次密码不一致', icon: 'none' })
    return
  }
  loading.value = true
  try {
    await userApi.register({ username: f.username, nickname: f.nickname, password: f.password })
    uni.showToast({ title: '注册成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 1000)
  } catch (e) {
    // handled
  } finally {
    loading.value = false
  }
}

function goLogin() {
  uni.navigateBack()
}
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.register-page {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  @include gradient-primary;
}

.register-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;

  .bg-circle {
    position: absolute;
    border-radius: 50%;
  }
  .c1 {
    width: 500rpx;
    height: 500rpx;
    top: -100rpx;
    left: -80rpx;
    background: radial-gradient(circle, rgba(201, 162, 39, 0.12) 0%, rgba(201, 162, 39, 0.02) 70%);
  }
  .c2 {
    width: 360rpx;
    height: 360rpx;
    bottom: 80rpx;
    right: -100rpx;
    background: radial-gradient(circle, rgba(201, 162, 39, 0.1) 0%, rgba(201, 162, 39, 0.01) 70%);
  }
  .c3 {
    width: 200rpx;
    height: 200rpx;
    top: 40%;
    right: 15%;
    background: radial-gradient(circle, rgba(232, 213, 163, 0.08) 0%, transparent 70%);
  }
}

.register-content {
  position: relative;
  z-index: 2;
  padding: 140rpx 60rpx 60rpx;
}

.register-header {
  text-align: center;
  margin-bottom: 56rpx;

  .header-icon-wrap {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 110rpx;
    height: 110rpx;
    border-radius: 50%;
    background: rgba(201, 162, 39, 0.1);
    border: 2rpx solid rgba(201, 162, 39, 0.2);
    margin-bottom: 20rpx;
  }

  .header-icon {
    font-size: 54rpx;
  }

  .header-title {
    display: block;
    font-size: 48rpx;
    font-weight: 800;
    color: $text-on-dark;
    letter-spacing: 6rpx;
  }

  .header-divider {
    display: block;
    width: 72rpx;
    height: 4rpx;
    margin: 14rpx auto;
    border-radius: 2rpx;
    background: linear-gradient(90deg, transparent, $accent, transparent);
  }

  .header-sub {
    display: block;
    font-size: 26rpx;
    color: $accent-light;
    letter-spacing: 2rpx;
    margin-top: 4rpx;
  }
}

.register-form {
  @include glass-card;
  background: rgba(255, 255, 255, 0.06);
  border: 1rpx solid rgba(201, 162, 39, 0.2);
  border-radius: $radius-xl;
  padding: 44rpx 40rpx;
  box-shadow: 0 8rpx 40rpx rgba(0, 0, 0, 0.3), inset 0 1rpx 0 rgba(201, 162, 39, 0.08);
}

.form-group {
  margin-bottom: 28rpx;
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
  height: 84rpx;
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

.register-btn {
  margin-top: 16rpx;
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

.login-link {
  text-align: center;
  margin-top: 32rpx;
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.5);

  .link {
    color: $accent;
    font-weight: 600;
    margin-left: 8rpx;
  }
}
</style>
