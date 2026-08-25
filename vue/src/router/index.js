import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/LoginView.vue')
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('../views/RegisterView.vue')
  },
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/home',
    name: 'home',
    component: () => import('../views/HomeView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/about',
    name: 'about',
    component: () => import('../views/AboutView.vue'),
    meta: { requiresAuth: true }
  },
  {
  path: '/borrow-records',
  name: 'BorrowRecords',
  component: () => import('@/views/BorrowRecordsView.vue'),
  meta: { requiresAuth: true }
},
{
  path: '/borrow-record/:id',
  name: 'BorrowRecordDetail',
  component: () => import('@/views/BorrowRecordDetailView.vue'),
  meta: { requiresAuth: true }
},
{
  path:'/upload',
  name:'Upload',
  component: () => import('@/views/UploadView.vue'),
  meta:{requiresAuth:true}
}

]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  const user = localStorage.getItem('user')
  if (to.meta.requiresAuth && !user) {
    next('/login')
  } else {
    next()
  }
})

export default router
