import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/home' },
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue'), meta: { fullscreen: true } },
  { path: '/register', name: 'Register', component: () => import('../views/Register.vue'), meta: { fullscreen: true } },
  { path: '/home', name: 'Home', component: () => import('../views/Home.vue') },
  { path: '/search', name: 'Search', component: () => import('../views/Search.vue') },
  { path: '/article/:id', name: 'ArticleDetail', component: () => import('../views/ArticleDetail.vue') },
  { path: '/create', name: 'Create', component: () => import('../views/Create.vue'), meta: { requiresAuth: true } },
  { path: '/my', name: 'My', component: () => import('../views/My.vue'), meta: { requiresAuth: true } },
  { path: '/admin', name: 'Admin', component: () => import('../views/Admin.vue'), meta: { requiresAdmin: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.meta.requiresAdmin && (!token || userInfo.role !== 1)) {
    next('/login')
  } else {
    next()
  }
})

export default router
