<template>
  <AuthLayout
    eyebrow="CREATE ACCOUNT"
    title="注册账号"
    subtitle="创建你的知识空间，收藏、交流并分享技术灵感"
    aside-title="从检索、阅读到原创，记录每一步技术成长"
    aside-description="收藏优质资源、参与评论互动，并撰写自己的博客、课程论文与实验笔记。"
    :features="features"
    note="注册即表示同意平台的内容规范与隐私说明"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
      <el-form-item label="用户名" prop="username">
        <el-input
          v-model="form.username"
          placeholder="4-20 位字母、数字或下划线"
          size="large"
          clearable
          :prefix-icon="User"
        />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          placeholder="6-20 位，至少包含字母和数字"
          size="large"
          show-password
          :prefix-icon="Lock"
        />
      </el-form-item>
      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input
          v-model="form.confirmPassword"
          type="password"
          placeholder="请再次输入密码"
          size="large"
          show-password
          :prefix-icon="Key"
          @keyup.enter="handleRegister"
        />
      </el-form-item>

      <el-button type="primary" size="large" class="auth-submit" :loading="loading" @click="handleRegister">
        <span>创建账号</span>
        <el-icon><ArrowRight /></el-icon>
      </el-button>
    </el-form>

    <ul class="auth-rules">
      <li><el-icon><CircleCheck /></el-icon>用户名 4-20 位字母、数字或下划线</li>
      <li><el-icon><CircleCheck /></el-icon>密码 6-20 位，同时包含字母与数字</li>
    </ul>

    <div class="auth-foot">
      <span>已有账号？</span>
      <router-link to="/login" class="auth-link">返回登录</router-link>
    </div>
  </AuthLayout>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight, CircleCheck, Document, Key, Lock, Star, User } from '@element-plus/icons-vue'
import AuthLayout from '../components/AuthLayout.vue'
import { register } from '../api/user'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

const features = [
  { icon: Star, title: '收藏与互动', description: '收藏、点赞、评论，沉淀你的知识清单' },
  { icon: Lock, title: '隐私可控', description: '密码加密存储，行为记录仅本人可见' },
  { icon: Document, title: '原创与导出', description: '在线撰写文章，一键导出 PDF 保存' }
]

const validateConfirm = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_]{4,20}$/, message: '用户名为 4-20 位字母、数字或下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d\W_]{6,20}$/, message: '密码为 6-20 位，至少包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [{ validator: validateConfirm, trigger: 'blur' }]
}

async function handleRegister() {
  if (!formRef.value || loading.value) return
  await formRef.value.validate(async valid => {
    if (!valid) return
    loading.value = true
    try {
      const res = await register({ username: form.username.trim(), password: form.password })
      if (res.code !== 200) return
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } finally {
      loading.value = false
    }
  })
}
</script>
