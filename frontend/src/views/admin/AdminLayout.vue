<template>
  <div class="admin-shell">
    <aside class="admin-aside">
      <div class="aside-brand">
        <span class="mark">TS</span>
        <div>
          <strong>技术知识分享</strong>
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
      </el-menu>

      <div class="aside-foot">
        <router-link to="/">← 返回平台首页</router-link>
      </div>
    </aside>

    <div class="admin-body">
      <header class="admin-header">
        <div class="header-left">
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
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { clearAuth, getUser } from '../../utils/auth'

const route = useRoute()
const router = useRouter()
const user = computed(() => getUser() || {})
const today = new Date().toLocaleDateString('zh-CN')

const titles = {
  '/admin/dashboard': '平台数据看板',
  '/admin/articles': '文章审核管理',
  '/admin/users': '用户账号管理',
  '/admin/comments': '评论内容管理'
}
const currentTitle = computed(() => titles[route.path] || '管理后台')

function logout() {
  clearAuth()
  ElMessage.success('已退出后台')
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-shell {
  display: flex;
  min-height: 100vh;
  background: #f5f7fa;
}

.admin-aside {
  width: 220px;
  flex-shrink: 0;
  background: #0f172a;
  display: flex;
  flex-direction: column;
}

.aside-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 18px;
  color: #fff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.mark {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: var(--brand);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
}

.aside-brand strong {
  display: block;
  font-size: 14px;
}

.aside-brand small {
  color: #94a3b8;
  font-size: 11px;
}

.admin-menu {
  border-right: none;
  flex: 1;
}

.admin-menu :deep(.el-menu-item.is-active) {
  background: #1f6feb;
}

.aside-foot {
  padding: 16px 18px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.aside-foot a {
  color: #94a3b8;
  font-size: 12px;
}

.admin-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.admin-header {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid var(--line);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.header-left {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.header-left strong {
  font-size: 15px;
}

.small {
  font-size: 12px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.admin-name {
  font-size: 13px;
}

.admin-main {
  padding: 20px 24px 40px;
  overflow-x: hidden;
}

@media (max-width: 900px) {
  .admin-aside {
    width: 170px;
  }
}
</style>
