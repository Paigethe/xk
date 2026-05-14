import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import axios from 'axios'

export const useUserStore = defineStore('user', () => {
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const token = ref(localStorage.getItem('token') || '')

  // 初始化时设置 axios 默认请求头
  if (token.value) {
    axios.defaults.headers.common['Authorization'] = `Bearer ${token.value}`
  }

  const isLoggedIn = computed(() => !!token.value)

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
    axios.defaults.headers.common['Authorization'] = `Bearer ${newToken}`
  }

  const setUser = (userData) => {
    user.value = userData
    if (userData) {
      localStorage.setItem('user', JSON.stringify(userData))
    } else {
      localStorage.removeItem('user')
    }
  }

  const logout = () => {
    user.value = null
    token.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    delete axios.defaults.headers.common['Authorization']
  }

  const getUserInfo = async () => {
    if (!token.value) return null

    try {
      const response = await axios.get('/api/user/info')
      if (response.data.code === 200) {
        user.value = response.data.data
        localStorage.setItem('user', JSON.stringify(user.value))
        return user.value
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
      logout()
    }
    return null
  }

  const register = async (data) => {
    try {
      const response = await axios.post('/api/user/register', data)
      if (response.data.code === 200) {
        // 注册成功后自动登录
        const loginResponse = await axios.post('/api/user/login', {
          username: data.username,
          password: data.password
        })
        if (loginResponse.data.code === 200) {
          setToken(loginResponse.data.data.token)
          setUser(loginResponse.data.data)
          return loginResponse.data.data
        }
      }
      throw new Error(response.data.message)
    } catch (error) {
      console.error('注册失败:', error)
      throw error
    }
  }

  const updateProfile = async (data) => {
    try {
      const response = await axios.put('/api/user/update', data)
      if (response.data.code === 200) {
        // 更新本地用户信息
        user.value = { ...user.value, ...data }
        localStorage.setItem('user', JSON.stringify(user.value))
        return response.data.data
      }
      throw new Error(response.data.message)
    } catch (error) {
      console.error('更新失败:', error)
      throw error
    }
  }

  return {
    user,
    token,
    isLoggedIn,
    setToken,
    setUser,
    logout,
    getUserInfo,
    register,
    updateProfile
  }
})
