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

import AdminLayout from '../views/admin/AdminLayout.vue'
import Dashboard from '../views/admin/Dashboard.vue'
import ArticleAudit from '../views/admin/ArticleAudit.vue'
import UserManage from '../views/admin/UserManage.vue'
import CommentManage from '../views/admin/CommentManage.vue'
import CategorySourceManage from '../views/admin/CategorySourceManage.vue'

const routes = [
  { path: '/', name: 'home', component: Home },
  { path: '/search', name: 'search', component: Search },
  { path: '/article/:id', name: 'article-detail', component: ArticleDetail },
  { path: '/login', name: 'login', component: Login, meta: { fullscreen: true } },
  { path: '/register', name: 'register', component: Register, meta: { fullscreen: true } },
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
    redirect: to => ({ path: '/login', query: to.query })
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, requiresAdmin: true, fullscreen: true },
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'admin-dashboard', component: Dashboard },
      { path: 'articles', name: 'admin-articles', component: ArticleAudit },
      { path: 'users', name: 'admin-users', component: UserManage },
      { path: 'comments', name: 'admin-comments', component: CommentManage },
      { path: 'taxonomy', name: 'admin-taxonomy', component: CategorySourceManage }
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

  if (requiresAuth && !token) {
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
