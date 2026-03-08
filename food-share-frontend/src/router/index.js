import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    component: () => import('@/views/home/HomePage.vue'),
    meta: { title: '首页 - 食谱分享平台' }
  },
  {
    path: '/login',
    component: () => import('@/views/user/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/forgot-password',
    component: () => import('@/views/user/ForgotPassword.vue'),
    meta: { title: '忘记密码' }
  },
  {
    path: '/register',
    component: () => import('@/views/user/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/food/list',
    component: () => import('@/views/food/FoodList.vue'),
    meta: { title: '食谱列表' }
  },
  {
    path: '/food/detail/:id',
    component: () => import('@/views/food/FoodDetail.vue'),
    meta: { title: '食谱详情' }
  },
  {
    path: '/food/publish',
    component: () => import('@/views/food/FoodPublish.vue'),
    meta: { title: '发布食谱', requiresAuth: true }
  },
  {
    path: '/food/edit/:id',
    component: () => import('@/views/food/FoodPublish.vue'),
    meta: { title: '修改食谱', requiresAuth: true }
  },
  {
    path: '/user/center',
    component: () => import('@/views/user/UserCenter.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requiresAdmin: true },
    children: [
      { path: 'dashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { title: '数据看板' } },
      { path: 'food', component: () => import('@/views/admin/FoodManage.vue'), meta: { title: '食谱管理' } },
      { path: 'category', component: () => import('@/views/admin/CategoryManage.vue'), meta: { title: '分类管理' } },
      { path: 'background', component: () => import('@/views/admin/BackgroundManage.vue'), meta: { title: '背景管理' } },
      { path: 'user', component: () => import('@/views/admin/UserManage.vue'), meta: { title: '用户管理' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = to.meta.title
  }

  const userStore = useUserStore()
  const isAuthenticated = !!userStore.token

  if (to.meta.requiresAuth && !isAuthenticated) {
    next('/login')
    return
  }

  if (to.meta.requiresAdmin && (!isAuthenticated || userStore.user.role !== 1)) {
    next('/')
    return
  }

  next()
})

export default router