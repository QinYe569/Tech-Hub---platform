import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '../api/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  function setAuth(t, info) {
    token.value = t
    userInfo.value = info
    localStorage.setItem('token', t)
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  async function login(username, password) {
    const data = await request.post('/api/user/login', { username, password })
    setAuth(data.token, {
      userId: data.userId,
      username: data.username,
      nickname: data.nickname,
      role: data.role
    })
    return data
  }

  async function register(user) {
    return request.post('/api/user/register', user)
  }

  async function getProfile() {
    return request.get('/api/user/profile')
  }

  async function checkLogin() {
    try {
      const data = await request.get('/api/user/check')
      if (!data.loggedIn) {
        logout()
      }
      return data
    } catch {
      return null
    }
  }

  return { token, userInfo, setAuth, login, register, logout, getProfile, checkLogin }
})
