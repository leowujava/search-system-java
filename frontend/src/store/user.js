import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('Authorization') || '')
  const userInfo = ref(null)
  const roles = ref([])
  const permissions = ref(new Set())
  const menus = ref([])

  const login = async (loginForm) => {
    const res = await request.post('/auth/login', loginForm)
    token.value = res.data.token
    roles.value = res.data.roles || []
    permissions.value = new Set(res.data.permissions || [])
    localStorage.setItem('Authorization', res.data.token)
    return res
  }

  const logout = async () => {
    try {
      await request.post('/auth/logout')
    } finally {
      token.value = ''
      userInfo.value = null
      roles.value = []
      permissions.value = new Set()
      menus.value = []
      localStorage.removeItem('Authorization')
    }
  }

  const getUserInfo = async () => {
    const res = await request.get('/user/info')
    userInfo.value = res.data
    roles.value = res.data.roles || []
    permissions.value = new Set(res.data.permissions || [])
    menus.value = res.data.menus || []
    return res
  }

  const hasPermi = (perm) => {
    return permissions.value.has(perm)
  }

  const hasRole = (role) => {
    return roles.value.includes(role)
  }

  return {
    token, userInfo, roles, permissions, menus,
    login, logout, getUserInfo, hasPermi, hasRole
  }
})