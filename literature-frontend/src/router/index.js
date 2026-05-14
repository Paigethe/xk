import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/literature',
    name: 'Literature',
    component: () => import('@/views/Literature.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/literature/:id',
    name: 'LiteratureDetail',
    component: () => import('@/views/LiteratureDetail.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/literature/:id/read',
    name: 'LiteratureRead',
    component: () => import('@/views/LiteratureRead.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/create',
    name: 'Create',
    component: () => import('@/views/Create.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/my',
    name: 'MyWorks',
    component: () => import('@/views/MyWorks.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { requiresAuth: true }
  },

  // ========== 管理后台 ==========
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/AdminDashboard.vue')
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/AdminUsers.vue')
      },
      {
        path: 'literatures',
        name: 'AdminLiteratures',
        component: () => import('@/views/admin/AdminLiteratures.vue')
      },
      {
        path: 'comments',
        name: 'AdminComments',
        component: () => import('@/views/admin/AdminComments.vue')
      },
      {
        path: 'announcements',
        name: 'AdminAnnouncements',
        component: () => import('@/views/admin/AdminAnnouncements.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return next('/login')
  }

  if (to.meta.requiresAdmin && userStore.user?.role !== 'ADMIN') {
    ElMessage.error('此页面仅限管理员访问')
    return next('/home')
  }

  next()
})

export default router
