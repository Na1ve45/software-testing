/**
 * 路由配置，包含仪表盘与管理页
 */
import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from '../views/Dashboard.vue'
import Manage from '../views/Manage.vue'
import Login from '../views/Login.vue'
import Upload from '../views/Upload.vue'

const routes = [
  { path: '/login', name: 'login', component: Login, meta: { public: true } },
  { path: '/', name: 'dashboard', component: Dashboard, meta: { requiresAuth: true } },
  { path: '/manage', name: 'manage', component: Manage, meta: { requiresAuth: true } },
  { path: '/upload', name: 'upload', component: Upload, meta: { requiresAuth: true } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta && to.meta.public) return next()
  if (!token) return next({ path: '/login', query: { redirect: to.fullPath } })
  if (to.path === '/login' && token) return next('/')
  next()
})

export default router
