<template>
  <div class="auth-page">
    <div class="bg-shapes">
      <div class="shape s1"></div>
      <div class="shape s2"></div>
      <div class="shape s3"></div>
      <div class="shape s4"></div>
      <div class="shape s5"></div>
    </div>
    <div class="bg-grid"></div>

    <div class="auth-container register-container">
      <!-- 左侧品牌区 -->
      <div class="brand-panel">
        <div class="brand-logo">
          <el-icon :size="28"><Collection /></el-icon>
          <span>技术汇</span>
        </div>
        <h1 class="brand-title">加入我们<br>开启技术旅程</h1>
        <p class="brand-desc">注册账号后即可收藏感兴趣的技术资源、发表原创博客、与同学交流学习心得。</p>
        <div class="back-link">
          <router-link to="/login">← 已有账号，去登录</router-link>
        </div>
      </div>

      <!-- 右侧注册卡片 -->
      <div class="auth-panel">
        <div class="auth-card">
          <div class="auth-header">
            <h2>创建新账号 ✨</h2>
            <p>只需几秒，开始你的探索之旅</p>
          </div>

          <el-form :model="form" :rules="rules" ref="formRef" size="large" class="auth-form" label-position="top">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="用户名（登录账号）" :prefix-icon="User" clearable maxlength="20" />
            </el-form-item>
            <el-form-item prop="nickname">
              <el-input v-model="form.nickname" placeholder="昵称（可选）" :prefix-icon="Postcard" clearable maxlength="20" />
            </el-form-item>
            <el-form-item prop="email">
              <el-input v-model="form.email" placeholder="邮箱（可选）" :prefix-icon="Message" clearable />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" show-password placeholder="密码（至少6位）" :prefix-icon="Lock" />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次确认密码" :prefix-icon="Lock" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submit" :loading="loading" class="auth-btn">
                {{ loading ? '注册中...' : '立即注册' }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'
import { User, Lock, Postcard, Message } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', nickname: '', email: '', password: '', confirmPassword: '' })
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名 3-20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (_, value, cb) => {
        if (value !== form.password) cb(new Error('两次密码不一致'))
        else cb()
      },
      trigger: 'blur'
    }
  ]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.register({
      username: form.username,
      nickname: form.nickname,
      email: form.email,
      password: form.password
    })
    ElMessage.success('注册成功！请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 40%, #0c4a6e 100%);
}

.bg-shapes { position: absolute; inset: 0; overflow: hidden; pointer-events: none; }
.shape {
  position: absolute; border-radius: 50%;
  opacity: 0.08; filter: blur(1px);
  animation: float 20s ease-in-out infinite;
}
.shape.s1 { width: 350px; height: 350px; background: #ec4899; top: -80px; left: -80px; }
.shape.s2 { width: 280px; height: 280px; background: #06b6d4; top: 60%; left: 10%; animation-duration: 25s; }
.shape.s3 { width: 220px; height: 220px; background: #8b5cf6; top: 20%; right: 15%; animation-duration: 22s; }
.shape.s4 { width: 420px; height: 420px; background: #3b82f6; bottom: -180px; right: -80px; animation-duration: 28s; }
.shape.s5 {
  width: 150px; height: 150px; background: #f59e0b;
  top: 45%; right: 35%;
  border-radius: 30% 70% 70% 30%;
}
@keyframes float {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  25% { transform: translate(40px, -30px) rotate(5deg); }
  50% { transform: translate(-30px, 20px) rotate(-5deg); }
  75% { transform: translate(20px, 40px) rotate(3deg); }
}

.bg-grid {
  position: absolute; inset: 0;
  background-image:
    linear-gradient(rgba(255,255,255,0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255,255,255,0.03) 1px, transparent 1px);
  background-size: 40px 40px;
  pointer-events: none;
}

.auth-container {
  position: relative; z-index: 2;
  display: flex; align-items: stretch;
  width: 900px; max-width: 95vw; min-height: 580px;
  background: rgba(255,255,255,0.05);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 24px;
  border: 1px solid rgba(255,255,255,0.12);
  box-shadow: 0 32px 64px rgba(0,0,0,0.4), 0 0 0 1px rgba(255,255,255,0.05) inset;
  animation: cardIn 0.6s ease-out;
  overflow: hidden;
}
@keyframes cardIn {
  from { opacity: 0; transform: translateY(30px) scale(0.97); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

.brand-panel {
  flex: 1;
  padding: 48px 40px;
  background: linear-gradient(135deg, rgba(236,72,153,0.15) 0%, rgba(139,92,246,0.15) 100%);
  border-right: 1px solid rgba(255,255,255,0.08);
  display: flex; flex-direction: column;
  color: #fff;
}
.brand-logo {
  display: flex; align-items: center; gap: 10px;
  font-size: 22px; font-weight: 700; color: #fff;
}
.brand-logo .el-icon { color: #f472b6; }
.brand-title {
  font-size: 30px; line-height: 1.3; margin: 40px 0 16px 0; font-weight: 700;
  background: linear-gradient(90deg, #fff, #f9a8d4);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
}
.brand-desc {
  font-size: 14px; line-height: 1.7;
  color: rgba(255,255,255,0.65); margin-bottom: auto;
}
.back-link { margin-top: 32px; }
.back-link a { color: #f9a8d4; text-decoration: none; font-size: 14px; }
.back-link a:hover { text-decoration: underline; color: #fbcfe8; }

.auth-panel {
  width: 440px; padding: 40px 36px;
  display: flex; flex-direction: column; justify-content: center;
}
.auth-card h2 { color: #fff; font-size: 24px; margin: 0 0 6px 0; }
.auth-card p { color: rgba(255,255,255,0.55); font-size: 13px; margin: 0 0 24px 0; }

.auth-form :deep(.el-input__wrapper) {
  background: rgba(255,255,255,0.08);
  border: 1px solid rgba(255,255,255,0.12);
  border-radius: 10px;
  box-shadow: none;
  transition: all 0.2s;
}
.auth-form :deep(.el-input__wrapper:hover),
.auth-form :deep(.el-input__wrapper.is-focus) {
  background: rgba(255,255,255,0.12);
  border-color: #ec4899;
  box-shadow: 0 0 0 3px rgba(236,72,153,0.2);
}
.auth-form :deep(.el-input__inner) { color: #fff; }
.auth-form :deep(.el-input__inner::placeholder) { color: rgba(255,255,255,0.4); }
.auth-form :deep(.el-input__prefix .el-icon),
.auth-form :deep(.el-input__suffix .el-icon) { color: rgba(255,255,255,0.45); }

.auth-btn {
  width: 100%; height: 44px;
  font-size: 15px; font-weight: 600;
  border-radius: 10px; border: none; letter-spacing: 4px;
  background: linear-gradient(135deg, #ec4899, #8b5cf6);
  transition: all 0.2s;
}
.auth-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(236,72,153,0.4);
}

@media (max-width: 768px) {
  .auth-container { flex-direction: column; width: 95vw; min-height: auto; }
  .brand-panel { display: none; }
  .auth-panel { width: 100%; padding: 32px 24px; }
}
</style>
