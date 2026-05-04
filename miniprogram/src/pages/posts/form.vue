<template>
  <view class="page-container">
    <view class="page-header">
      <text class="page-title">{{ isEdit ? '编辑帖子' : '发布帖子' }}</text>
    </view>

    <view class="card">
      <view class="form-group">
        <text class="form-label">标题</text>
        <input class="form-input" v-model="form.title" placeholder="请输入帖子标题" maxlength="100" />
      </view>

      <view class="form-group">
        <text class="form-label">内容</text>
        <textarea class="form-textarea" v-model="form.content" placeholder="请输入帖子内容..." maxlength="5000" />
      </view>

      <view class="form-group">
        <text class="form-label">标签</text>
        <view class="tag-select">
          <view
            v-for="tag in presetTags" :key="tag"
            class="tag-option"
            :class="{ active: form.tags.includes(tag) }"
            @click="toggleTag(tag)"
          >{{ tag }}</view>
        </view>
      </view>

      <button class="btn-primary submit-btn" :loading="submitting" @click="handleSubmit">
        {{ isEdit ? '保存修改' : '发布帖子' }}
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { postsApi } from '../../api'

const form = ref({ title: '', content: '', tags: [] })
const presetTags = ['吐槽', '求助', '分享', '讨论', '表白', '失物招领']
const submitting = ref(false)
const editId = ref('')

const isEdit = computed(() => !!editId.value)

function toggleTag(tag) {
  const idx = form.value.tags.indexOf(tag)
  if (idx >= 0) form.value.tags.splice(idx, 1)
  else form.value.tags.push(tag)
}

async function loadPost() {
  if (!editId.value) return
  try {
    const res = await postsApi.getOnePost(editId.value)
    const d = res.data
    let tags = []
    if (d.tags) {
      if (Array.isArray(d.tags)) tags = d.tags
      else try { const p = JSON.parse(d.tags); tags = Array.isArray(p) ? p : [] } catch { tags = d.tags.split(',').map(s=>s.trim()).filter(Boolean) }
    }
    form.value = { title: d.title || '', content: d.content || '', tags }
  } catch { uni.navigateBack() }
}

async function handleSubmit() {
  if (!form.value.title.trim()) { uni.showToast({ title: '请输入标题', icon: 'none' }); return }
  if (!form.value.content.trim()) { uni.showToast({ title: '请输入内容', icon: 'none' }); return }
  submitting.value = true
  try {
    const payload = { title: form.value.title.trim(), content: form.value.content.trim(), tags: JSON.stringify(form.value.tags) }
    if (isEdit.value) {
      payload.id = editId.value
      await postsApi.updatePosts(payload)
      uni.showToast({ title: '修改成功', icon: 'success' })
    } else {
      await postsApi.addNewPost(payload)
      uni.showToast({ title: '发布成功', icon: 'success' })
    }
    setTimeout(() => uni.navigateBack(), 1000)
  } catch {} finally { submitting.value = false }
}

onMounted(() => {
  const pages = getCurrentPages()
  const current = pages[pages.length - 1]
  editId.value = current.options?.id || ''
  loadPost()
})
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
  height: 300rpx;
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

.tag-select {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.tag-option {
  padding: 12rpx 28rpx;
  border-radius: $radius-full;
  background: $bg-page;
  border: 2rpx solid $border;
  font-size: 26rpx;
  color: $text-secondary;
  transition: all 0.2s;

  &.active {
    @include gradient-gold;
    border-color: $accent;
    color: $primary-dark;
    font-weight: 700;
    box-shadow: $shadow-gold;
  }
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
