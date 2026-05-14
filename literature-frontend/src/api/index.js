import axios from 'axios'
import { useUserStore } from '@/store/user'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const res = response.data

    // 如果响应码不是200，认为是错误
    if (res.code !== 200) {
      // 401: 未授权，跳转登录页
      if (res.code === 401) {
        const userStore = useUserStore()
        userStore.logout()
        window.location.href = '/login'
      }

      // 创建错误对象并附加响应数据
      const error = new Error(res.message || '请求失败')
      error.response = { data: res }
      error.code = res.code
      return Promise.reject(error)
    }

    return res
  },
  (error) => {
    console.error('响应错误:', error)

    let message = error.message || '网络错误'

    if (error.response) {
      switch (error.response.status) {
        case 400:
          message = error.response.data?.message || '请求参数错误'
          break
        case 401:
          message = '未授权，请先登录'
          break
        case 403:
          message = '拒绝访问'
          break
        case 404:
          message = '请求的资源不存在'
          break
        case 500:
          message = error.response.data?.message || '服务器内部错误'
          break
        default:
          message = error.response.data?.message || '请求失败'
      }
    }

    // 创建错误对象并附加消息
    const errorObj = new Error(message)
    errorObj.response = error.response
    return Promise.reject(errorObj)
  }
)

export default request
