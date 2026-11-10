<template>
  <div class="auth-page">
    <!-- 动态几何背景 -->
    <div class="bg-shapes">
      <div class="shape s1"></div>
      <div class="shape s2"></div>
      <div class="shape s3"></div>
      <div class="shape s4"></div>
      <div class="shape s5"></div>
      <div class="shape s6"></div>
    </div>
    <div class="bg-grid"></div>

    <!-- 主容器 -->
    <div class="auth-container">
      <!-- 左侧品牌宣传 -->
      <div class="brand-panel">
        <div class="brand-logo">
          <el-icon :size="28"><Collection /></el-icon>
          <span>技术汇</span>
        </div>
        <h1 class="brand-title">计算机技术<br>知识聚合平台</h1>
        <p class="brand-desc">一站式检索 CSDN、掘金、博客园等技术社区资源，基于行为智能推荐，支持原创博客发布与多维度筛选。</p>

        <ul class="feature-list">
          <li>
            <div class="feature-icon"><el-icon><Search /></el-icon></div>
            <div class="feature-text">
              <strong>聚合检索</strong>
              <span>多站同步搜索，一站式查阅</span>
            </div>
          </li>
          <li>
            <div class="feature-icon"><el-icon><MagicStick /></el-icon></div>
            <div class="feature-text">
              <strong>智能推荐</strong>
              <span>基于行为分析，精准推送</span>
            </div>
          </li>
          <li>
            <div class="feature-icon"><el-icon><EditPen /></el-icon></div>
            <div class="feature-text">
              <strong>原创发布</strong>
              <span>富文本编辑器，自由创作</span>
            </div>
          </li>
          <li>
            <div class="feature-icon"><el-icon><Lock /></el-icon></div>
            <div class="feature-text">
              <strong>隐私保护</strong>
              <span>数据隔离，一键清空</span>
            </div>
          </li>
        </ul>
      </div>

      <!-- 右侧登录卡片 -->
      <div class="auth-panel">
        <div class="auth-card">
          <div class="auth-header">
            <h2>欢迎回来 👋</h2>
            <p>登录后继续你的技术学习之旅</p>
          </div>

          <el-form :model="form" :rules="rules" ref="formRef" size="large" class="auth-form">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" clearable />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" :prefix-icon="Lock" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submit" :loading="loading" class="auth-btn">
                {{ loading ? '登录中...' : '登 录' }}
              </el-button>
            </el-form-item>
          </el-form>

          <div class="auth-footer">
            <span>还没有账号？</span>
            <router-link to="/register" class="link-primary">立即注册 →</router-link>
          </div>

          <div class="debug-tip">
            <el-alert type="info" :closable="false" show-icon>
              <template #title>
                测试账号：<b>admin</b>/admin123（管理员）｜ <b>demo</b>/123456（普通用户）
              </template>
            </el-alert>
          </div>
        </div>

        <div class="copyright">© 2026 TechShare · 课程设计项目</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form.username, form.password)
    ElMessage.success('登录成功，欢迎回来！')
    router.push('/home')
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

/* 动态几何背景 */
.bg-shapes { position: absolute; inset: 0; overflow: hidden; pointer-events: none; }
.shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.08;
  filter: blur(1px);
  animation: float 20s ease-in-out infinite;
}
.shape.s1 { width: 400px; height: 400px; background: #3b82f6; top: -100px; left: -100px; animation-delay: 0s; }
.shape.s2 { width: 300px; height: 300px; background: #8b5cf6; top: 60%; left: 10%; animation-delay: -4s; animation-duration: 25s; }
.shape.s3 { width: 250px; height: 250px; background: #06b6d4; top: 20%; right: 15%; animation-delay: -8s; animation-duration: 22s; }
.shape.s4 { width: 500px; height: 500px; background: #6366f1; bottom: -200px; right: -100px; animation-delay: -12s; animation-duration: 28s; }
.shape.s5 {
  width: 180px; height: 180px;
  background: #f472b6;
  top: 50%; right: 40%;
  border-radius: 20% 80% 50% 50%;
  animation-delay: -16s; animation-duration: 18s;
}
.shape.s6 {
  width: 120px; height: 120px;
  background: #22d3ee;
  top: 30%; left: 45%;
  border-radius: 30% 70% 70% 30%;
  animation-delay: -10s; animation-duration: 15s;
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

/* 主容器 */
.auth-container {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: stretch;
  width: 960px;
  max-width: 95vw;
  min-height: 560px;
  background: rgba(255,255,255,0.05);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 24px;
  border: 1px solid rgba(255,255,255,0.12);
  box-shadow:
    0 32px 64px rgba(0,0,0,0.4),
    0 0 0 1px rgba(255,255,255,0.05) inset;
  animation: cardIn 0.6s ease-out;
  overflow: hidden;
}

@keyframes cardIn {
  from { opacity: 0; transform: translateY(30px) scale(0.97); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

/* 左侧品牌区 */
.brand-panel {
  flex: 1;
  padding: 48px 40px;
  background: linear-gradient(135deg, rgba(59,130,246,0.15) 0%, rgba(139,92,246,0.15) 100%);
  border-right: 1px solid rgba(255,255,255,0.08);
  display: flex;
  flex-direction: column;
  color: #fff;
}
.brand-logo {
  display: flex; align-items: center; gap: 10px;
  font-size: 22px; font-weight: 700;
  color: #fff;
}
.brand-logo .el-icon { color: #60a5fa; }
.brand-title {
  font-size: 32px;
  line-height: 1.3;
  margin: 32px 0 16px 0;
  font-weight: 700;
  background: linear-gradient(90deg, #fff, #93c5fd);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.brand-desc {
  font-size: 14px;
  line-height: 1.7;
  color: rgba(255,255,255,0.65);
  margin-bottom: 36px;
}
.feature-list { list-style: none; padding: 0; margin: 0; }
.feature-list li {
  display: flex; align-items: center; gap: 14px;
  padding: 12px 0;
  border-bottom: 1px solid rgba(255,255,255,0.06);
}
.feature-list li:last-child { border-bottom: none; }
.feature-icon {
  width: 40px; height: 40px;
  border-radius: 10px;
  background: rgba(96,165,250,0.2);
  display: flex; align-items: center; justify-content: center;
  color: #60a5fa;
  font-size: 18px;
  flex-shrink: 0;
}
.feature-text strong { display: block; font-size: 14px; color: #fff; font-weight: 600; }
.feature-text span { font-size: 12px; color: rgba(255,255,255,0.55); }

/* 右侧登录区 */
.auth-panel {
  width: 440px;
  padding: 48px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.auth-card h2 {
  color: #fff;
  font-size: 26px;
  margin: 0 0 8px 0;
}
.auth-card p {
  color: rgba(255,255,255,0.55);
  font-size: 14px;
  margin: 0 0 32px 0;
}

/* 表单 - 覆盖 Element Plus 深色样式 */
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
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59,130,246,0.2);
}
.auth-form :deep(.el-input__inner) { color: #fff; }
.auth-form :deep(.el-input__inner::placeholder) { color: rgba(255,255,255,0.4); }
.auth-form :deep(.el-input__prefix .el-icon) { color: rgba(255,255,255,0.5); }
.auth-form :deep(.el-input__suffix .el-icon) { color: rgba(255,255,255,0.4); }
.auth-form :deep(.el-input__clear) { color: rgba(255,255,255,0.4); }

.auth-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 10px;
  background: linear-gradient(135deg, #3b82f6, #8b5cf6);
  border: none;
  letter-spacing: 4px;
  transition: all 0.2s;
}
.auth-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(59,130,246,0.4);
}

.auth-footer {
  text-align: center;
  color: rgba(255,255,255,0.5);
  font-size: 13px;
  margin-top: 8px;
}
.link-primary {
  color: #60a5fa;
  text-decoration: none;
  font-weight: 500;
  margin-left: 4px;
}
.link-primary:hover { color: #93c5fd; text-decoration: underline; }

.debug-tip { margin-top: 20px; }
.debug-tip :deep(.el-alert) {
  background: rgba(255,255,255,0.06);
  border: 1px solid rgba(255,255,255,0.1);
}
.debug-tip :deep(.el-alert__title) { color: rgba(255,255,255,0.65); font-size: 12px; }
.debug-tip :deep(.el-alert__title b) { color: #93c5fd; }
.debug-tip :deep(.el-alert-icon) { color: #60a5fa; }

.copyright {
  text-align: center;
  color: rgba(255,255,255,0.3);
  font-size: 12px;
  margin-top: 24px;
}

/* 响应式 */
@media (max-width: 768px) {
  .auth-container { flex-direction: column; width: 95vw; min-height: auto; }
  .brand-panel { display: none; }
  .auth-panel { width: 100%; padding: 32px 24px; }
}
</style>
