<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-head">
        <router-link to="/" class="brand">
          <span class="brand-mark">TS</span>
          <span>技术知识分享平台</span>
        </router-link>
        <h1>登录</h1>
        <p>登录后可收藏、评论、创作并获取个性化推荐</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" size="large" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleLogin">
          登录
        </el-button>
      </el-form>

      <div class="auth-foot">
        <span>还没有账号？</span>
        <router-link to="/register" class="text-link">立即注册</router-link>
      </div>
      <div class="auth-foot secondary">
        <router-link to="/admin/login" class="text-link">管理员后台入口</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api/user'
import { setAuth } from '../utils/auth'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  if (!formRef.value) return
  await formRef.value.validate(async valid => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login({ username: form.username.trim(), password: form.password })
      if (res.code !== 200 || !res.data) return
      const data = res.data
      setAuth(data.token, {
        userId: data.userId,
        username: data.username,
        nickname: data.nickname,
        role: data.role
      })
      ElMessage.success('登录成功')
      const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
      router.replace(redirect)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background:
    radial-gradient(circle at 15% 20%, rgba(31, 111, 235, 0.12), transparent 32%),
    radial-gradient(circle at 85% 80%, rgba(15, 118, 110, 0.1), transparent 36%),
    #f5f7fa;
}

.auth-card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 18px 50px rgba(15, 23, 42, 0.08);
}

.auth-head {
  margin-bottom: 22px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--muted);
  margin-bottom: 18px;
}

.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 26px;
  height: 26px;
  border-radius: 6px;
  background: var(--brand);
  color: #fff;
  font-size: 11px;
}

h1 {
  font-size: 24px;
  margin: 0 0 6px;
}

p {
  margin: 0;
  font-size: 13px;
  color: var(--muted);
}

.submit-btn {
  width: 100%;
  margin-top: 6px;
}

.auth-foot {
  margin-top: 18px;
  text-align: center;
  font-size: 13px;
  color: var(--muted);
}

.auth-foot.secondary {
  margin-top: 8px;
}

.text-link {
  color: var(--brand);
  margin-left: 4px;
}
</style>
