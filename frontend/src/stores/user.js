import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi, getUserInfo } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const role = ref(localStorage.getItem('role') || '')
  
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => role.value === 'ADMIN')
  
  async function login(loginForm) {
    try {
      const res = await loginApi(loginForm)
      token.value = res.data.token
      role.value = res.data.role || 'USER'
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('role', role.value)
      await fetchUserInfo()
      return true
    } catch (error) {
      return false
    }
  }
  
  async function logout() {
    try {
      await logoutApi()
    } catch (e) {
      console.log('Logout API failed, but continuing with local logout')
    }
    token.value = ''
    userInfo.value = null
    role.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('role')
  }
  
  async function fetchUserInfo() {
    try {
      const res = await getUserInfo()
      userInfo.value = res.data
      if (res.data.role) {
        role.value = res.data.role
        localStorage.setItem('role', res.data.role)
      }
      return res.data
    } catch (error) {
      throw error
    }
  }
  
  return {
    token,
    userInfo,
    role,
    isLoggedIn,
    isAdmin,
    login,
    logout,
    fetchUserInfo
  }
})
