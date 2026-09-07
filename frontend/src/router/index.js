import { createRouter, createWebHashHistory } from 'vue-router'
import { isLoggedIn } from '@/store/auth'

const routes = [
  { path: '/', name: 'market', component: () => import('@/views/MarketView.vue') },
  { path: '/login', name: 'login', component: () => import('@/views/LoginView.vue') },
  {
    path: '/publish',
    name: 'publish',
    component: () => import('@/views/PublishView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/mine/products',
    name: 'myProducts',
    component: () => import('@/views/MyProductsView.vue'),
    meta: { requiresAuth: true, title: '我发布的' }
  },
  {
    path: '/mine/orders',
    name: 'myOrders',
    component: () => import('@/views/MyOrdersView.vue'),
    meta: { requiresAuth: true, title: '我买到的' }
  },
  {
    path: '/mine/sales',
    name: 'mySales',
    component: () => import('@/views/MySalesView.vue'),
    meta: { requiresAuth: true, title: '我卖出的' }
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to) => {
  if (to.meta.requiresAuth && !isLoggedIn()) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
