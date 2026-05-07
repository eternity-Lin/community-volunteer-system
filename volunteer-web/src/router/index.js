import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/admin',
    component: () => import('../views/admin/Layout.vue'),
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'volunteers', component: () => import('../views/admin/Volunteers.vue') },
      { path: 'activities', component: () => import('../views/admin/Activities.vue') },
      { path: 'records', component: () => import('../views/admin/Records.vue') },
      { path: 'service-records', component: () => import('../views/admin/ServiceRecords.vue') },
      { path: 'profile', component: () => import('../views/Profile.vue') }
    ]
  },
  {
    path: '/volunteer',
    component: () => import('../views/volunteer/Layout.vue'),
    children: [
      { path: '', redirect: '/volunteer/activities' },
      { path: 'activities', component: () => import('../views/volunteer/Activities.vue') },
      { path: 'my-records', component: () => import('../views/volunteer/MyRecords.vue') },
      { path: 'my-services', component: () => import('../views/volunteer/MyServices.vue') },
      { path: 'profile', component: () => import('../views/Profile.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  if (to.path === '/login') {
    next()
  } else if (!user) {
    next('/login')
  } else if (to.path.startsWith('/admin') && user.role !== 1) {
    next('/volunteer')
  } else if (to.path.startsWith('/volunteer') && user.role !== 0) {
    next('/admin')
  } else {
    next()
  }
})

export default router
