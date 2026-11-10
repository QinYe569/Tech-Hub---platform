import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getToken, getUser } from '../utils/auth'

import Home from '../views/Home.vue'
import Search from '../views/Search.vue'
import ArticleDetail from '../views/ArticleDetail.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Editor from '../views/Editor.vue'
import Personal from '../views/Personal.vue'

import AdminLogin from '../views/admin/AdminLogin.vue'
import AdminLayout from '../views/admin/AdminLayout.vue'
import Dashboard from '../views/admin/Dashboard.vue'
import ArticleAudit from '../views/admin/ArticleAudit.vue'
import UserManage from '../views/admin/UserManage.vue'
import CommentManage from '../views/admin/CommentManage.vue'

const routes = [
  { path: '/', name: 'home', component: Home },
  { path: '/search', name: 'search', component: Search },
  { path: '/article/:id', name: 'article-detail', component: ArticleDetail },
  { path: '/login', name: 'login', component: Login },
  { path: '/register', name: 'register', component: Register },
  {
    path: '/editor/:id?',
    name: 'editor',
    component: Editor,
    meta: { requiresAuth: true }
  },
  {
    path: '/personal',
    name: 'personal',
    component: Personal,
    meta: { requiresAuth: true }
  },
  {
    path: '/admin/login',
    name: 'admin-login',
    component: AdminLogin
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, requiresAdmin: true },
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'admin-dashboard', component: Dashboard },
      { path: 'articles', name: 'admin-articles', component: ArticleAudit },
      { path: 'users', name: 'admin-users', component: UserManage },
      { path: 'comments', name: 'admin-comments', component: CommentManage }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach(to => {
  const token = getToken()
  const user = getUser()
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const requiresAdmin = to.matched.some(record => record.meta.requiresAdmin)

  if (to.path === '/admin/login' && token && user && Number(user.role) === 1) {
    return '/admin/dashboard'
  }

  if (requiresAuth && !token) {
    if (to.path.startsWith('/admin')) {
      return { path: '/admin/login', query: { redirect: to.fullPath } }
    }
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (requiresAdmin) {
    if (!user || Number(user.role) !== 1) {
      ElMessage.error('无权限访问后台管理')
      return '/'
    }
  }

  return true
})

export default router
