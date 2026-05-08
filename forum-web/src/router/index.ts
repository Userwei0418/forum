import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import MainLayout from '@/layouts/MainLayout.vue'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: MainLayout,
    children: [
      { path: '', name: 'Home', component: () => import('@/views/home/HomePage.vue') },
      { path: 'category/:id', name: 'Category', component: () => import('@/views/category/CategoryPage.vue') },
      { path: 'search', name: 'Search', component: () => import('@/views/search/SearchPage.vue') },
      { path: 'post/:id', name: 'PostDetail', component: () => import('@/views/post/PostDetail.vue') },
      { path: 'post/create', name: 'PostCreate', component: () => import('@/views/post/PostCreate.vue'), meta: { requiresAuth: true } },
      { path: 'user/:id/follows', name: 'FollowList', component: () => import('@/views/user/FollowListPage.vue') },
      { path: 'user/:id', name: 'UserProfile', component: () => import('@/views/user/UserProfile.vue') },
      { path: 'drafts', name: 'Drafts', component: () => import('@/views/post/DraftsPage.vue'), meta: { requiresAuth: true } },
      { path: 'favorites', name: 'Favorites', component: () => import('@/views/user/FavoritesPage.vue'), meta: { requiresAuth: true } },
      { path: 'message', name: 'Message', component: () => import('@/views/message/MessageCenter.vue'), meta: { requiresAuth: true } },
      { path: 'admin', name: 'Admin', component: () => import('@/views/admin/AdminPanel.vue'), meta: { requiresAuth: true, requiresStaff: true } },
    ],
  },
  { path: '/login', name: 'Login', component: () => import('@/views/auth/LoginPage.vue') },
  { path: '/register', name: 'Register', component: () => import('@/views/auth/RegisterPage.vue') },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }
  if (to.meta.requiresStaff) {
    const userStore = useUserStore()
    if (!userStore.isAdmin && !userStore.isModerator) {
      next({ name: 'Home' })
      return
    }
  }
  next()
})

export default router
