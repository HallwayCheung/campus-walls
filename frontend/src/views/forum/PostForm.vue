<template>
  <div class="post-form-container animate-fade-in">
    <div class="back-bar">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <div class="form-card" v-loading="loading">
      <div class="form-header">
        <div class="form-header-icon">
          <el-icon :size="22"><EditPen /></el-icon>
        </div>
        <div>
          <h2 class="form-title">{{ isEdit ? '编辑帖子' : '发布帖子' }}</h2>
          <p class="form-subtitle">{{ isEdit ? '修改帖子内容' : '分享你的想法和见闻' }}</p>
        </div>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="0"
        class="post-form"
      >
        <div class="form-section">
          <label class="form-label">标题</label>
          <el-form-item prop="title">
            <el-input
              v-model="form.title"
              placeholder="请输入帖子标题"
              maxlength="100"
              show-word-limit
              size="large"
            />
          </el-form-item>
        </div>

        <div class="form-section">
          <label class="form-label">内容</label>
          <el-form-item prop="content">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="10"
              placeholder="请输入帖子内容..."
              maxlength="5000"
              show-word-limit
            />
          </el-form-item>
        </div>

        <div class="form-section">
          <label class="form-label">标签</label>
          <el-form-item prop="tags">
            <el-select
              v-model="form.tags"
              multiple
              placeholder="请选择标签（可多选）"
              style="width: 100%"
              size="large"
            >
              <el-option v-for="tag in presetTags" :key="tag" :label="tag" :value="tag" />
            </el-select>
          </el-form-item>
        </div>

        <div class="form-actions">
          <el-button size="large" round @click="$router.back()">取消</el-button>
          <el-button type="primary" size="large" round @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '保存修改' : '发布帖子' }}
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { postsApi } from '../../api'
import { useUserStore } from '../../stores/user'
import { ArrowLeft, EditPen } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)

const isEdit = computed(() => !!route.params.id)
const loading = ref(false)
const submitting = ref(false)

const form = ref({ title: '', content: '', tags: [] })
const presetTags = ['吐槽', '求助', '分享', '讨论', '表白', '失物招领']

const rules = {
  title: [
    { required: true, message: '请输入帖子标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在2-100个字符之间', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入帖子内容', trigger: 'blur' },
    { min: 5, message: '内容至少5个字符', trigger: 'blur' }
  ]
}

async function loadPost() {
  if (!isEdit.value) return
  loading.value = true
  try {
    const res = await postsApi.getOnePost(route.params.id)
    const data = res.data
    form.value = { title: data.title || '', content: data.content || '', tags: parseTags(data.tags) }
  } catch (e) {
    ElMessage.error('加载帖子失败')
    router.back()
  } finally {
    loading.value = false
  }
}

function parseTags(tags) {
  if (!tags) return []
  if (Array.isArray(tags)) return tags
  try {
    const parsed = JSON.parse(tags)
    if (Array.isArray(parsed)) return parsed
  } catch {}
  return tags.split(',').map(t => t.trim()).filter(Boolean)
}

async function handleSubmit() {
  try { await formRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const payload = { title: form.value.title.trim(), content: form.value.content.trim(), tags: JSON.stringify(form.value.tags) }
    if (isEdit.value) {
      payload.id = route.params.id
      await postsApi.updatePosts(payload)
      ElMessage.success('修改成功')
    } else {
      await postsApi.addNewPost(payload)
      ElMessage.success('发布成功')
    }
    router.push('/posts')
  } catch (e) {
    ElMessage.error(isEdit.value ? '修改失败' : '发布失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => { loadPost() })
</script>

<style scoped>
.post-form-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 4px;
}

.back-bar { margin-bottom: 16px; }

.form-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-xl);
  padding: 36px;
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
}

.form-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--color-border-light);
}

.form-header-icon {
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

.form-title {
  margin: 0 0 4px;
  font-size: 22px;
  font-weight: 800;
  color: var(--color-text-primary);
  letter-spacing: -0.02em;
}

.form-subtitle {
  margin: 0;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.form-section {
  margin-bottom: 24px;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 8px;
}

.post-form :deep(.el-textarea__inner) {
  border-radius: var(--radius-md) !important;
  padding: 14px 16px !important;
  line-height: 1.7 !important;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 24px;
  border-top: 1px solid var(--color-border-light);
}
</style>
