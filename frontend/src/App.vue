<template>
  <el-container v-if="!isFullscreen" class="layout">
    <el-header class="header">
      <div class="header-inner">
        <router-link to="/home" class="logo">
          <el-icon :size="24"><Collection /></el-icon>
          <span>技术汇</span>
        </router-link>

        <div class="search-bar">
          <el-input
            v-model="keyword"
            placeholder="搜索技术关键词，如 Vue3、Spring Boot、MySQL..."
            size="large"
            @keyup.enter="doSearch"
            @clear="doSearch"
            clearable
          >
            <template #append>
              <el-button @click="doSearch">
                <el-icon><Search /></el-icon>
              </el-button>
            </template>
          </el-input>
        </div>

        <div class="nav">
          <template v-if="userStore.token">
            <el-button type="primary" @click="$router.push('/create')">
              <el-icon><EditPen /></el-icon>
              发表文章
            </el-button>
            <el-dropdown trigger="click">
              <span class="user-info">
                <el-avatar :size="32">{{ userStore.userInfo?.nickname?.[0] || 'U' }}</el-avatar>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="$router.push('/my')">
                    <el-icon><User /></el-icon>我的主页
                  </el-dropdown-item>
                  <el-dropdown-item v-if="userStore.userInfo?.role === 1" @click="$router.push('/admin')">
                    <el-icon><Setting /></el-icon>管理后台
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <el-main class="main">
      <router-view />
    </el-main>

    <el-footer class="footer">
      <p>计算机技术知识聚合与创作分享平台 © 2026 TechShare</p>
    </el-footer>
  </el-container>

  <router-view v-else />
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from './store/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const keyword = ref('')
const isFullscreen = computed(() => !!route.meta.fullscreen)

function doSearch() {
  const kw = keyword.value.trim()
  if (kw) {
    router.push({ path: '/search', query: { keyword: kw } })
  } else {
    router.push('/home')
  }
}

function handleLogout() {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/home')
}
</script>

<style>
* { margin: 0; padding: 0; }
.layout { min-height: 100vh; display: flex; flex-direction: column; }

/* Header — 毛玻璃 + 悬浮阴影 */
.header {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-bottom: 1px solid rgba(0,0,0,0.04);
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 1px 8px rgba(0,0,0,0.04);
}
.header-inner {
  max-width: 1600px;
  margin: 0 auto;
  height: 64px;
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 0 32px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 700;
  text-decoration: none;
  min-width: 140px;
  background: var(--brand-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  transition: transform 0.2s;
}
.logo .el-icon {
  -webkit-text-fill-color: initial;
  background: var(--brand-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.logo:hover { transform: scale(1.03); }

.search-bar { flex: 1; max-width: 640px; }
.search-bar .el-input-group__append {
  background: var(--brand-gradient);
  border: none;
  color: #fff;
  padding: 0 16px;
}
.search-bar .el-input-group__append .el-button {
  background: transparent; border: none; color: #fff;
}

.nav { display: flex; align-items: center; gap: 10px; }

.user-info {
  display: flex; align-items: center; gap: 6px;
  cursor: pointer; padding: 6px 10px 6px 6px; border-radius: 24px;
  transition: background 0.2s;
}
.user-info:hover { background: var(--bg-muted); }

.main {
  max-width: 1600px;
  margin: 0 auto;
  padding: 28px 32px;
  flex: 1;
  width: 100%;
}

/* Footer */
.footer {
  text-align: center;
  color: var(--text-muted);
  padding: 28px 20px;
  border-top: 1px solid var(--border);
  background: #fff;
  font-size: 13px;
}
.footer p { margin: 4px 0; }
.footer .footer-links { display: flex; gap: 20px; justify-content: center; margin-bottom: 8px; }
.footer .footer-links a {
  color: var(--text-secondary);
  font-size: 13px;
  transition: color 0.2s;
}
.footer .footer-links a:hover { color: var(--primary); }
</style>
