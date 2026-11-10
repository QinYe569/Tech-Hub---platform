<template>
  <div class="admin-login-page">
    <div class="login-card">
      <div class="head">
        <div class="badge">ADMIN</div>
        <h1>管理后台登录</h1>
        <p>仅平台管理员可进入，普通用户账号无法登录后台</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="管理员账号" prop="username">
          <el-input v-model="form.username" size="large" placeholder="请输入管理员账号" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            size="large"
            show-password
            placeholder="请输入管理员密码"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="handleLogin">
          登录后台
        </el-button>
      </el-form>

      <div class="foot">
        <router-link to="/">返回平台首页</router-link>
        <router-link to="/login">普通用户登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminLogin } from '../../api/user'
import { clearAuth, setAuth } from '../../utils/auth'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入管理员账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入管理员密码', trigger: 'blur' }]
}

async function handleLogin() {
  if (!formRef.value) return
  await formRef.value.validate(async valid => {
    if (!valid) return
    loading.value = true
    try {
      const res = await adminLogin({ username: form.username.trim(), password: form.password })
      if (res.code !== 200 || !res.data) return
      if (Number(res.data.role) !== 1) {
        clearAuth()
        ElMessage.error('非管理员账号，禁止登录后台')
        return
      }
      setAuth(res.data.token, {
        userId: res.data.userId,
        username: res.data.username,
        nickname: res.data.nickname,
        role: res.data.role
      })
      ElMessage.success('登录成功')
      const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/admin/dashboard'
      router.replace(redirect)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.admin-login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background:
    linear-gradient(rgba(17, 24, 39, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(17, 24, 39, 0.04) 1px, transparent 1px),
    #f5f7fa;
  background-size: 28px 28px;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 20px 55px rgba(15, 23, 42, 0.1);
}

.head {
  margin-bottom: 22px;
}

.badge {
  display: inline-block;
  font-size: 11px;
  letter-spacing: 2px;
  color: var(--teal);
  background: #f0faf8;
  border: 1px solid #cce7e2;
  padding: 3px 8px;
  border-radius: 4px;
  margin-bottom: 14px;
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

.submit {
  width: 100%;
}

.foot {
  display: flex;
  justify-content: space-between;
  margin-top: 18px;
  font-size: 13px;
}

.foot a {
  color: var(--brand);
}
</style>
