/**
 * Axios请求封装
 * 统一处理请求拦截、响应拦截、错误处理和token管理
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

// 创建axios实例，配置基础URL和超时时间
const request = axios.create({
  baseURL: '',
  timeout: 30000
})

// 请求拦截器：自动附加JWT令牌到请求头
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器：统一处理响应结果和错误
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 401) {
      ElMessage.error(res.message || '登录已过期')
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
      return Promise.reject(new Error(res.message))
    }
    return res
  },
  error => {
    ElMessage.error('网络请求失败，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
