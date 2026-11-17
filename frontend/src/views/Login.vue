<template>
  <AuthLayout
    eyebrow="WELCOME BACK"
    title="登录"
    subtitle="一个入口，继续你的技术探索与知识创作"
    aside-title="把散落的技术知识，聚合成清晰的学习路径"
    aside-description="聚合掘金、博客园、CSDN 等公开技术博客与教程，按你的搜索与浏览偏好自动推荐。"
    :features="features"
    note="浏览与搜索记录仅本人可见，支持一键清空"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
      <el-form-item label="用户名" prop="username">
        <el-input
          v-model="form.username"
          placeholder="请输入用户名"
          size="large"
          clearable
          :prefix-icon="User"
        />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          placeholder="请输入密码"
          size="large"
          show-password
          :prefix-icon="Lock"
          @keyup.enter="handleLogin"
        />
      </el-form-item>

      <el-button type="primary" size="large" class="auth-submit" :loading="loading" @click="handleLogin">
        <span>登录</span>
        <el-icon><ArrowRight /></el-icon>
      </el-button>
    </el-form>

    <div class="auth-assist">
      <span>体验账号 <code>demo</code> / <code>123456</code></span>
      <button type="button" class="auth-fill" @click="fillDemo">一键填入</button>
    </div>

    <div class="auth-foot">
      <span>还没有账号？</span>
      <router-link to="/register" class="auth-link">立即注册</router-link>
    </div>
  </AuthLayout>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight, EditPen, Lock, MagicStick, Search, User } from '@element-plus/icons-vue'
import AuthLayout from '../components/AuthLayout.vue'
import { login } from '../api/user'
import { useUserStore } from '../store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const features = [
  { icon: Search, title: '一站式检索', description: '关键词搜索，多来源统一整理展示' },
  { icon: MagicStick, title: '个性化推荐', description: '依据搜索与浏览行为匹配学习资源' },
  { icon: EditPen, title: '原创与导出', description: '撰写博客、论文并导出 PDF' }
]

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fillDemo() {
  form.username = 'demo'
  form.password = '123456'
}

function getLoginTarget(isAdmin) {
  const value = typeof route.query.redirect === 'string' ? route.query.redirect : ''
  const redirect = value.startsWith('/') && !value.startsWith('//') ? value : ''
  const isAdminPath = redirect === '/admin' || redirect.startsWith('/admin/')

  if (isAdmin) {
    return isAdminPath && redirect !== '/admin/login' ? redirect : '/admin/dashboard'
  }
  return redirect && !isAdminPath ? redirect : '/'
}

async function handleLogin() {
  if (!formRef.value || loading.value) return
  await formRef.value.validate(async valid => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login({ username: form.username.trim(), password: form.password })
      if (res.code !== 200 || !res.data) return
      const data = res.data
      userStore.setAuth(data.token, {
        userId: data.userId,
        username: data.username,
        nickname: data.nickname,
        role: data.role
      })
      ElMessage.success('登录成功')
      router.replace(getLoginTarget(Number(data.role) === 1))
    } finally {
      loading.value = false
    }
  })
}
</script>
