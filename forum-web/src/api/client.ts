import axios from 'axios'
import { ElMessage } from 'element-plus'
import { createClient } from '@hey-api/client-axios'
import router from '@/router'

// 统一 axios 实例，供手写请求和生成的 SDK 共用
export const axiosInstance = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

axiosInstance.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

axiosInstance.interceptors.response.use(
  (response) => {
    const res = response.data
    // 后端统一响应体：{ code, message, data }
    if (res.code !== undefined && res.code !== 0) {
      ElMessage.error(res.description || res.message || '请求失败')
      if (res.code === 40100) {
        localStorage.removeItem('token')
        router.push('/login')
      }
      return Promise.reject(new Error(res.message))
    }
    return response
  },
  (error) => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  },
)

// hey-api 生成的 SDK 使用同一个实例
export const apiClient = createClient({ axios: axiosInstance as any })

export default axiosInstance
