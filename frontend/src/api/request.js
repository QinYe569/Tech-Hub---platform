import axios from 'axios'

// 统一的 axios 实例，baseURL 走 vite 代理到后端 8080
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.response.use(
  (response) => response.data,
  (error) => Promise.reject(error)
)

export default request
