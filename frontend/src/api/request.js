import axios from 'axios'
import { ElMessage } from 'element-plus'
import { clearAuth, getToken } from '../utils/auth'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

request.interceptors.response.use(
  response => {
    const result = response.data
    if (!result || typeof result.code === 'undefined') {
      ElMessage.error('后端返回格式不正确，请检查 Result 封装')
      return result
    }

    if (result.code === 401) {
      clearAuth()
      ElMessage.warning(result.msg || '登录已失效，请重新登录')
      const current = window.location.pathname + window.location.search
      if (!current.startsWith('/login') && !current.startsWith('/admin/login')) {
        const loginPath = current.startsWith('/admin') ? '/admin/login' : '/login'
        window.location.href = `${loginPath}?redirect=${encodeURIComponent(current)}`
      }
      return result
    }

    if (result.code !== 200) {
      ElMessage.error(result.msg || '操作失败')
    }
    return result
  },
  error => {
    if (error.response && error.response.status === 401) {
      clearAuth()
      ElMessage.warning('登录已失效，请重新登录')
      window.location.href = '/login'
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请稍后重试')
    } else {
      ElMessage.error('网络异常，请检查后端服务是否启动')
    }
    return Promise.reject(error)
  }
)

export default request
