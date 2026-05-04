<template>
  <div class="task-form animate-fade-in">
    <div class="back-bar">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <el-card class="form-card">
      <template #header>
        <span class="section-title">
          <el-icon><List /></el-icon>
          发布任务
        </span>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        class="post-form"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入任务标题" />
        </el-form-item>

        <el-form-item label="任务描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入任务描述" />
        </el-form-item>

        <el-form-item label="任务要求" prop="requirements">
          <el-input v-model="form.requirements" type="textarea" :rows="4" placeholder="请输入任务要求" />
        </el-form-item>

        <el-form-item label="报酬" prop="reward">
          <el-input v-model="form.reward" placeholder="请输入报酬" />
        </el-form-item>

        <el-form-item label="标签" prop="tags">
          <el-select v-model="form.tags" multiple placeholder="请选择标签" style="width: 100%">
            <el-option label="学习" value="学习" />
            <el-option label="工作" value="工作" />
            <el-option label="生活" value="生活" />
            <el-option label="技术" value="技术" />
            <el-option label="设计" value="设计" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>

        <el-form-item label="截止时间" prop="deadline">
          <el-date-picker v-model="form.deadline" type="datetime" placeholder="请选择截止时间" style="width: 100%" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">发布</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { tasksApi } from '../../api'
import { ArrowLeft, List } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({ title: '', description: '', requirements: '', reward: '', tags: [], deadline: '' })

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入任务描述', trigger: 'blur' }],
  reward: [{ required: true, message: '请输入报酬', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择截止时间', trigger: 'change' }]
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    await tasksApi.addNewTask({ ...form, tags: form.tags.join(',') })
    ElMessage.success('发布成功')
    router.push('/tasks')
  } finally { submitting.value = false }
}
</script>

<style scoped>
.task-form {
  max-width: 800px;
  margin: 0 auto;
  padding: 4px;
}

.back-bar { margin-bottom: 16px; }

.form-card { border-radius: var(--radius-lg); }

.post-form { margin-top: 8px; }
</style>
