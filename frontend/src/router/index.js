import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const Layout = () => import('@/layout/index.vue')

const constantRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { hidden: true }
  },
  {
    path: '/search-page',
    name: 'SearchPage',
    component: () => import('@/views/search-page/index.vue'),
    meta: { hidden: true }
  },
  
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'house', hidden: false }
      },
{
    path: 'profile',
    name: 'Profile',
    component: () => import('@/views/profile/index.vue'),
    meta: { title: '个人中心', icon: 'user', hidden: false }
  },
  {
    path: 'system/user',
    name: 'SystemUser',
    component: () => import('@/views/system/user/index.vue'),
    meta: { title: '用户管理', icon: 'user', hidden: false }
  },
  {
    path: 'system/role',
    name: 'SystemRole',
    component: () => import('@/views/system/role/index.vue'),
    meta: { title: '角色管理', icon: 'user', hidden: false }
  },
  {
    path: 'system/menu',
    name: 'SystemMenu',
    component: () => import('@/views/system/menu/index.vue'),
    meta: { title: '菜单管理', icon: 'menu', hidden: false }
  },
  {
    path: 'search/source',
    name: 'SearchSource',
    component: () => import('@/views/search/source/index.vue'),
    meta: { title: '数据源管理', icon: 'data-board', hidden: false }
  },
  {
    path: 'search/config',
    name: 'SearchConfig',
    component: () => import('@/views/search/config/index.vue'),
    meta: { title: '搜索配置', icon: 'setting', hidden: false }
  },
  {
    path: 'search/task',
    name: 'SearchTask',
    component: () => import('@/views/search/task/index.vue'),
    meta: { title: '搜索任务', icon: 'timer', hidden: false }
  },
  {
    path: 'monitor/operlog',
    name: 'MonitorOperLog',
    component: () => import('@/views/monitor/operlog/index.vue'),
    meta: { title: '操作日志', icon: 'document', hidden: false }
  },
  {
    path: 'monitor/loginlog',
    name: 'MonitorLoginLog',
    component: () => import('@/views/monitor/loginlog/index.vue'),
    meta: { title: '登录日志', icon: 'document-checked', hidden: false }
  }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes
})

const extendComponentMap = {
  'dashboard/index': () => import('@/views/dashboard/index.vue'),
  'system/user/index': () => import('@/views/system/user/index.vue'),
  'system/role/index': () => import('@/views/system/role/index.vue'),
  'system/menu/index': () => import('@/views/system/menu/index.vue'),
  'profile/index': () => import('@/views/profile/index.vue'),
  'search/source/index': () => import('@/views/search/source/index.vue'),
  'search/config/index': () => import('@/views/search/config/index.vue'),
  'search/task/index': () => import('@/views/search/task/index.vue'),
  'monitor/operlog/index': () => import('@/views/monitor/operlog/index.vue'),
  'monitor/loginlog/index': () => import('@/views/monitor/loginlog/index.vue'),
}

let hasAddedDynamicRoutes = false

const generateDynamicRoute = (menu) => {
  const componentPath = menu.component
  const component = extendComponentMap[componentPath]
if (!component) {
    return null
  }

  let routeName = menu.path
  routeName = routeName.replace(/^\//, '')
  routeName = routeName.replace(/\//g, '_')
  routeName = routeName || 'root'

  return {
    path: menu.path,
    name: routeName,
    component,
    meta: {
      title: menu.name,
      icon: menu.icon,
      hidden: menu.visible !== 1
    }
  }
}

export const addDynamicRoutes = (menus) => {
  if (hasAddedDynamicRoutes) return
  hasAddedDynamicRoutes = true

  menus.forEach(menu => {
    if (menu.type === 1 && menu.visible === 1) {
      const route = generateDynamicRoute(menu)
      if (route && !router.hasRoute(route.name)) {
        router.addRoute(route)
      }
    }
  })
}

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const token = localStorage.getItem('Authorization')
  const isWhiteList = to.path.includes('/login') || to.path.includes('/search-page')
  if (token) {
    if (isWhiteList) {
      if (to.path === '/login') {
        next()
      } else {
        next()
      }
    } else if (!userStore.userInfo || userStore.menus.length === 0) {
      try {
        await userStore.getUserInfo()
        addDynamicRoutes(userStore.menus)
        next({ path: to.fullPath, replace: true })
      } catch (e) {
        console.error('Route guard error:', e)
        userStore.logout()
        next('/login')
        return
      }
    } else {
      next()
    }
  } else {
    if (isWhiteList) {
      next()
    } else {
      next('/login')
    }
  }
})

export const resetRouter = () => {
  hasAddedDynamicRoutes = false
}

export default router