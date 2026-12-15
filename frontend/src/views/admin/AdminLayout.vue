<template>
  <div class="admin-shell">
    <aside class="admin-aside">
      <router-link to="/" class="back-home">
        <span class="back-arrow">←</span>
        <span>返回平台首页</span>
      </router-link>

      <div class="aside-brand">
        <span class="mark">TS</span>
        <div>
          <strong>技术汇 V1.0.0</strong>
          <small>管理后台</small>
        </div>
      </div>

      <el-menu :default-active="route.path" router class="admin-menu" background-color="#0f172a" text-color="#cbd5e1" active-text-color="#ffffff">
        <el-menu-item index="/admin/dashboard">
          <span>数据看板</span>
        </el-menu-item>
        <el-menu-item index="/admin/articles">
          <span>文章审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/comments">
          <span>评论管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/taxonomy">
          <span>分类与来源</span>
        </el-menu-item>
      </el-menu>

    </aside>

    <div class="admin-body">
      <header class="admin-header">
        <div class="header-left">
          <BackButton />
          <strong>{{ currentTitle }}</strong>
          <span class="muted small">{{ today }}</span>
        </div>
        <div class="header-right">
          <span class="admin-name">{{ user.nickname || user.username }}</span>
          <el-tag type="warning" size="small" effect="light">管理员</el-tag>
          <el-button size="small" @click="logout">退出登录</el-button>
        </div>
      </header>

      <main class="admin-main">
        <router-view v-slot="{ Component }">
          <transition name="admin-page" mode="out-in">
            <component :is="Component" :key="route.path" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import BackButton from '../../components/BackButton.vue'
import { useUserStore } from '../../store/user'
import { getUser } from '../../utils/auth'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const user = computed(() => getUser() || {})
const today = new Date().toLocaleDateString('zh-CN')

const titles = {
  '/admin/dashboard': '平台数据看板',
  '/admin/articles': '文章审核管理',
  '/admin/users': '用户账号管理',
  '/admin/comments': '评论内容管理',
  '/admin/taxonomy': '分类与来源管理'
}
const currentTitle = computed(() => titles[route.path] || '管理后台')

function logout() {
  userStore.logout()
  ElMessage.success('已退出后台')
  router.push('/login')
}
</script>

<style scoped>
.admin-shell {
  display: flex;
  min-height: 100vh;
  background:
    radial-gradient(circle at 82% 0%, rgba(99, 102, 241, 0.08), transparent 28%),
    radial-gradient(circle at 28% 92%, rgba(59, 130, 246, 0.07), transparent 30%),
    #f4f7fc;
}

.admin-aside {
  position: sticky;
  top: 0;
  z-index: 20;
  width: 224px;
  height: 100vh;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  background:
    radial-gradient(circle at 0% 0%, rgba(59, 130, 246, 0.16), transparent 30%),
    linear-gradient(180deg, #0f172a 0%, #11182d 58%, #0b1122 100%);
  box-shadow: 12px 0 36px rgba(15, 23, 42, 0.08);
}

.aside-brand {
  display: flex;
  align-items: center;
  gap: 11px;
  margin: 0 14px;
  padding: 22px 4px 20px;
  color: #fff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.mark {
  width: 36px;
  height: 36px;
  flex: none;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 11px;
  background: var(--brand-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 20px rgba(59, 130, 246, 0.26), inset 0 1px 0 rgba(255, 255, 255, 0.25);
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.04em;
}

.aside-brand strong {
  display: block;
  font-size: 14px;
  letter-spacing: 0.02em;
}

.aside-brand small {
  display: block;
  margin-top: 2px;
  color: #94a3b8;
  font-size: 11px;
  letter-spacing: 0.08em;
}

.admin-menu {
  flex: 1;
  padding: 14px 10px 20px;
  border-right: none;
  background: transparent !important;
}

.admin-menu :deep(.el-menu-item) {
  position: relative;
  height: 46px;
  margin: 5px 0;
  padding: 0 16px !important;
  border: 1px solid transparent;
  border-radius: 11px;
  color: #aebbd0;
  transition: transform 0.22s var(--ease-out), background-color 0.22s ease,
    border-color 0.22s ease, color 0.22s ease;
}

.admin-menu :deep(.el-menu-item:hover) {
  transform: translateX(3px);
  border-color: rgba(148, 163, 184, 0.09);
  background: rgba(148, 163, 184, 0.08);
  color: #f8fafc;
}

.admin-menu :deep(.el-menu-item.is-active) {
  border-color: rgba(129, 140, 248, 0.24);
  background: linear-gradient(105deg, rgba(59, 130, 246, 0.92), rgba(99, 102, 241, 0.82));
  color: #fff;
  box-shadow: 0 8px 22px rgba(37, 99, 235, 0.24), inset 0 1px 0 rgba(255, 255, 255, 0.14);
}

.back-home {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 9px;
  margin: 16px 16px 2px;
  padding: 12px 14px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  background: var(--brand-gradient);
  color: #fff;
  font-size: 14px;
  font-weight: 650;
  text-decoration: none;
  box-shadow: 0 8px 24px rgba(59, 130, 246, 0.3), inset 0 1px 0 rgba(255, 255, 255, 0.2);
  transition: transform 0.22s var(--ease-out), box-shadow 0.22s ease;
}

.back-home:hover {
  transform: translateY(-2px);
  color: #fff;
  box-shadow: 0 12px 28px rgba(59, 130, 246, 0.38), inset 0 1px 0 rgba(255, 255, 255, 0.24);
}

.back-home:active { transform: translateY(0) scale(0.98); }

.back-arrow {
  font-size: 20px;
  line-height: 1;
  transition: transform 0.22s var(--ease-out);
}

.back-home:hover .back-arrow { transform: translateX(-3px); }

.admin-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.admin-header {
  position: sticky;
  top: 0;
  z-index: 10;
  min-height: 66px;
  background: rgba(255, 255, 255, 0.76);
  border-bottom: 1px solid rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 10px 28px;
  box-shadow: 0 6px 24px rgba(51, 65, 85, 0.04);
  backdrop-filter: blur(20px) saturate(145%);
  -webkit-backdrop-filter: blur(20px) saturate(145%);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left strong {
  position: relative;
  padding-left: 13px;
  color: var(--ink);
  font-size: 16px;
  letter-spacing: -0.01em;
}

.header-left strong::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  width: 4px;
  height: 18px;
  border-radius: 4px;
  background: var(--brand-gradient);
  transform: translateY(-50%);
}

.small { font-size: 12px; }

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.admin-name {
  color: var(--text-regular);
  font-size: 13px;
  font-weight: 550;
}

.admin-main {
  width: 100%;
  padding: 24px 28px 48px;
  overflow-x: hidden;
}

.admin-page-enter-active { transition: opacity 120ms ease; }
.admin-page-leave-active { transition: opacity 70ms ease; }
.admin-page-enter-from,
.admin-page-leave-to { opacity: 0; }

@media (max-width: 1100px) {
  .admin-aside { width: 200px; }
  .admin-main { padding: 20px 20px 40px; }
  .admin-header { padding-inline: 20px; }
}

@media (max-width: 900px) {
  .admin-aside { width: 176px; }
  .back-home { margin-inline: 12px; padding-inline: 10px; font-size: 13px; }
  .aside-brand { margin-inline: 12px; }
  .aside-brand strong { font-size: 13px; }
  .admin-menu { padding-inline: 8px; }
  .admin-menu :deep(.el-menu-item) { padding-inline: 12px !important; }
  .admin-name { display: none; }
}

@media (max-width: 720px) {
  .admin-shell { display: block; }
  .admin-aside {
    position: relative;
    width: 100%;
    height: auto;
    overflow: visible;
  }
  .back-home { margin: 12px 12px 0; }
  .aside-brand { padding: 14px 4px; }
  .admin-menu {
    display: flex;
    width: 100%;
    padding: 4px 10px 10px;
    overflow-x: auto;
  }
  .admin-menu :deep(.el-menu-item) {
    height: 40px;
    flex: none;
    margin: 4px;
    padding-inline: 14px !important;
  }
  .admin-menu :deep(.el-menu-item:hover) { transform: none; }
  .admin-header { min-height: 58px; padding: 9px 14px; }
  .header-left .small { display: none; }
  .header-left strong { font-size: 15px; }
  .header-right { gap: 6px; }
  .admin-main { padding: 14px 12px 32px; }
}
</style>
