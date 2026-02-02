import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    // Auth routes (public)
    {
      path: '/login',
      name: 'login',
      component: () => import('@/pages/auth/LoginPage.vue'),
      meta: { requiresAuth: false },
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/pages/auth/UserRegisterPage.vue'),
      meta: { requiresAuth: false },
    },
    {
      path: '/register/company',
      name: 'register-company',
      component: () => import('@/pages/auth/CompanyRegisterPage.vue'),
      meta: { requiresAuth: false },
    },
    // Protected routes
    {
      path: '/',
      name: 'home',
      redirect: '/articles',
    },
    {
      path: '/articles',
      name: 'articles',
      component: () => import('@/pages/article/ArticleListPage.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/articles/new',
      name: 'article-create',
      component: () => import('@/pages/article/ArticleFormPage.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/articles/:id',
      name: 'article-view',
      component: () => import('@/pages/article/ArticleViewPage.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/articles/:id/edit',
      name: 'article-edit',
      component: () => import('@/pages/article/ArticleFormPage.vue'),
      meta: { requiresAuth: true },
    },
  ],
})

// Navigation Guard
router.beforeEach((to, _from, next) => {
  const authStore = useAuthStore()
  const requiresAuth = to.meta.requiresAuth !== false

  if (requiresAuth && !authStore.isAuthenticated) {
    // 인증이 필요한 페이지인데 로그인 안됨 → 로그인 페이지로
    next({ name: 'login', query: { redirect: to.fullPath } })
  } else if (!requiresAuth && authStore.isAuthenticated && to.name === 'login') {
    // 로그인 상태에서 로그인 페이지 접근 시 메인으로
    next({ name: 'home' })
  } else {
    next()
  }
})

export default router
