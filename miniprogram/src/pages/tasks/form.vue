<template>
  <view class="page-container">
    <view class="page-header">
      <text class="page-title">发布任务</text>
    </view>
    <view class="card">
      <view class="form-group">
        <text class="form-label">任务标题</text>
        <input class="form-input" v-model="form.title" placeholder="请输入任务标题" />
      </view>
      <view class="form-group">
        <text class="form-label">任务描述</text>
        <textarea class="form-textarea" v-model="form.description" placeholder="请描述任务内容..." />
      </view>
      <view class="form-group">
        <text class="form-label">积分奖励</text>
        <view class="points-input-wrap">
          <text class="points-icon">🪙</text>
          <input class="form-input points-input" v-model="form.points" type="number" placeholder="请输入积分数量" />
        </view>
      </view>
      <button class="btn-primary submit-btn" :loading="submitting" @click="handleSubmit">发布任务</button>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { tasksApi } from '../../api'

const form = ref({ title: '', description: '', points: '' })
const submitting = ref(false)

async function handleSubmit() {
  if (!form.value.title.trim()) { uni.showToast({ title: '请输入标题', icon: 'none' }); return }
  if (!form.value.description.trim()) { uni.showToast({ title: '请输入描述', icon: 'none' }); return }
  submitting.value = true
  try {
    await tasksApi.addNewTask({
      title: form.value.title.trim(),
      description: form.value.description.trim(),
      points: Number(form.value.points) || 0,
    })
    uni.showToast({ title: '发布成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 1000)
  } catch {} finally { submitting.value = false }
}
</script>

<style lang="scss" scoped>
@import '../../uni.scss';

.page-header {
  margin-bottom: 32rpx;
}

.page-title {
  font-size: 44rpx;
  font-weight: 800;
  color: $text-primary;
  letter-spacing: 2rpx;
}

.card {
  @include card-elevated;
}

.form-group {
  margin-bottom: 28rpx;
}

.form-label {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 12rpx;
}

.form-input {
  width: 100%;
  height: 88rpx;
  background: $bg-card;
  border: 2rpx solid $border;
  border-radius: $radius-md;
  padding: 0 24rpx;
  font-size: 28rpx;
  color: $text-primary;
  box-sizing: border-box;
  transition: border-color 0.2s;

  &:focus {
    border-color: $accent;
  }
}

.form-textarea {
  width: 100%;
  height: 240rpx;
  background: $bg-card;
  border: 2rpx solid $border;
  border-radius: $radius-md;
  padding: 20rpx 24rpx;
  font-size: 28rpx;
  color: $text-primary;
  box-sizing: border-box;
  transition: border-color 0.2s;

  &:focus {
    border-color: $accent;
  }
}

.points-input-wrap {
  display: flex;
  align-items: center;
  background: $bg-card;
  border: 2rpx solid $border;
  border-radius: $radius-md;
  padding: 0 24rpx;
  height: 88rpx;
  box-sizing: border-box;
  transition: border-color 0.2s;

  &:focus-within {
    border-color: $accent;
  }
}

.points-icon {
  font-size: 32rpx;
  margin-right: 12rpx;
  flex-shrink: 0;
}

.points-input {
  border: none;
  background: transparent;
  padding: 0;
  height: 100%;
  flex: 1;
}

.submit-btn {
  margin-top: 16rpx;
  width: 100%;
  @include gradient-gold;
  color: $primary-dark;
  font-weight: 700;
  border: none;
  border-radius: $radius-md;
  height: 88rpx;
  font-size: 30rpx;
  box-shadow: $shadow-gold;
  letter-spacing: 2rpx;
}
</style>
