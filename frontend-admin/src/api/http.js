import axios from 'axios'
import { useAuthStore } from '../stores/auth'

const http = axios.create({
  baseURL: '/api',
  timeout: 10000
})

http.interceptors.request.use((config) => {
  const authStore = useAuthStore()
  if (authStore.token) {
    config.headers.Authorization = `Bearer ${authStore.token}`
  }
  return config
})

http.interceptors.response.use((response) => {
  const body = response.data
  if (body.code !== 0) {
    if ([4010, 4011, 4012].includes(body.code)) {
      const authStore = useAuthStore()
      authStore.logout()
      if (window.location.pathname !== '/admin/login') {
        window.location.href = '/admin/login'
      }
    }
    return Promise.reject(new Error(body.message || '请求失败'))
  }
  return body.data
}, (error) => {
  const status = error?.response?.status
  if (status === 401) {
    const authStore = useAuthStore()
    authStore.logout()
    if (window.location.pathname !== '/admin/login') {
      window.location.href = '/admin/login'
    }
  }
  return Promise.reject(error)
})

export default http
