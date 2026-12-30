import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/dashboard' },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginView.vue'),
      meta: { guest: true },
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/RegisterView.vue'),
      meta: { guest: true },
    },
    {
      path: '/dashboard',
      name: 'dashboard',
      component: () => import('@/views/DashboardView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/perfil',
      name: 'perfil',
      component: () => import('@/views/ProfileView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/calculadora',
      name: 'calculadora',
      component: () => import('@/views/PricingView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/orcamentos',
      name: 'orcamentos',
      component: () => import('@/views/QuotesView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/recibos',
      name: 'recibos',
      component: () => import('@/views/ReceiptsView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/financeiro',
      name: 'financeiro',
      component: () => import('@/views/FinanceView.vue'),
      meta: { requiresAuth: true },
    },
  ],
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.guest && auth.isAuthenticated) {
    return { name: 'dashboard' }
  }
  return true
})

export default router
