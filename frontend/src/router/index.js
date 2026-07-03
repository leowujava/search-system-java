import { createRouter, createWebHashHistory } from 'vue-router'

const Layout = () => import('@/layout/index.vue')

const constantRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { hidden: true }
  },
  {
    path: '/',
    redirect: '/dashboard',
    hidden: true
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes: constantRoutes
})

export const resetRouter = () => {
  const resetWhiteList = ['dashboard', 'login', 'profile']
  resetWhiteList.forEach(name => {
    const route = router.getRoutes().find(({ name }) => name === name)
    if (route) {
      router.removeRoute(name)
    }
  })
}

export default router