<template>
  <header class="app-header">
    <div class="header-inner">
      <router-link to="/" class="brand">
        <span class="brand-mark">TS</span>
        <span class="brand-text">技术知识分享</span>
      </router-link>

      <nav class="nav-links">
        <router-link to="/" class="nav-link">首页</router-link>
        <router-link to="/search" class="nav-link">搜索</router-link>
        <router-link v-if="loggedIn" to="/editor" class="nav-link">写文章</router-link>
        <router-link v-if="loggedIn" to="/personal" class="nav-link">个人中心</router-link>
        <router-link v-if="admin" to="/admin/dashboard" class="nav-link admin-link">管理后台</router-link>
      </nav>

      <div class="header-actions">
        <el-input
          v-model="keyword"
          class="header-search"
          size="default"
          placeholder="搜索技术文章"
          clearable
          @keyup.enter="goSearch"
        />
        <template v-if="loggedIn">
          <el-dropdown @command="handleCommand">
            <span class="user-entry">
              {{ user.nickname || user.username }}
              <span class="caret">▾</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item v-if="admin" command="admin">管理后台</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <router-link to="/login" class="plain-btn">登录</router-link>
          <router-link to="/register" class="primary-btn">注册</router-link>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { clearAuth, getUser, isAdmin, isLoggedIn } from '../utils/auth'

const router = useRouter()
const route = useRoute()
const keyword = ref(route.query.keyword || '')
const loggedIn = computed(() => isLoggedIn())
const admin = computed(() => isAdmin())
const user = computed(() => getUser() || {})

function goSearch() {
  const value = keyword.value.trim()
  router.push({ path: '/search', query: value ? { keyword: value } : {} })
}

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/personal')
    return
  }
  if (command === 'admin') {
    router.push('/admin/dashboard')
    return
  }
  if (command === 'logout') {
    clearAuth()
    ElMessage.success('已退出登录')
    router.push('/')
  }
}
</script>

<style scoped>
.app-header {
  position: sticky;
  top: 0;
  z-index: 50;
  background: rgba(255, 255, 255, 0.96);
  border-bottom: 1px solid var(--line);
  backdrop-filter: blur(8px);
}

.header-inner {
  width: min(1200px, calc(100% - 40px));
  height: 64px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 28px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 700;
  color: var(--ink);
  white-space: nowrap;
}

.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  border-radius: 8px;
  background: var(--brand);
  color: #fff;
  font-size: 12px;
  letter-spacing: 0.5px;
}

.brand-text {
  font-size: 15px;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
}

.nav-link {
  padding: 6px 10px;
  border-radius: 6px;
  color: #4b5563;
  font-size: 14px;
}

.nav-link:hover,
.nav-link.router-link-active {
  color: var(--brand);
  background: #eff5ff;
}

.admin-link {
  color: var(--teal);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-search {
  width: 210px;
}

.user-entry {
  cursor: pointer;
  font-size: 14px;
  color: var(--ink);
  padding: 6px 8px;
  border-radius: 6px;
}

.user-entry:hover {
  background: #f3f4f6;
}

.caret {
  color: var(--muted);
  font-size: 10px;
}

.plain-btn,
.primary-btn {
  font-size: 13px;
  padding: 7px 14px;
  border-radius: 6px;
}

.plain-btn {
  border: 1px solid var(--line);
  color: var(--ink);
}

.primary-btn {
  background: var(--brand);
  color: #fff;
}

.primary-btn:hover {
  background: var(--brand-dark);
}

@media (max-width: 960px) {
  .header-search {
    display: none;
  }
}

@media (max-width: 720px) {
  .brand-text {
    display: none;
  }

  .nav-links {
    gap: 0;
  }

  .nav-link {
    padding: 6px;
    font-size: 13px;
  }
}
</style>
