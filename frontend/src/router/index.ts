import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    component: () => import('src/pages/auth/LoginPage.vue'),
    meta: { guest: true },
  },
  {
    path: '/',
    component: () => import('src/layouts/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: '/companies' },
      {
        path: 'companies',
        component: () => import('src/pages/CompaniesPage.vue'),
        meta: { title: 'Companies' },
      },
      {
        path: 'products',
        component: () => import('src/pages/admin/ProductsPage.vue'),
        meta: { title: 'Products', requiresAdmin: true },
      },
      {
        path: 'inventory',
        component: () => import('src/pages/admin/InventoryPage.vue'),
        meta: { title: 'Inventory', requiresAdmin: true },
      },
    ],
  },
  {
    path: '/:catchAll(.*)*',
    component: () => import('src/pages/ErrorNotFound.vue'),
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// Read auth state directly from localStorage — no Pinia dependency, no require()
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  const userRaw = localStorage.getItem('user')
  const user = userRaw ? JSON.parse(userRaw) : null
  const isAuthenticated = !!token
  const isAdmin = user?.role === 'ADMIN'

  if (to.meta.requiresAuth && !isAuthenticated) { next('/login'); return }
  if (to.meta.guest && isAuthenticated)          { next('/');      return }
  if (to.meta.requiresAdmin && !isAdmin)         { next('/companies'); return }
  next()
})

export default router
