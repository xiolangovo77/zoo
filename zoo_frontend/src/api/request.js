import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000,
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      // 后端从请求头 token 读取 JWT（与 application.yml 中 admin-token-name 一致）
      config.headers.token = token
    }
    return config
  },
  (err) => Promise.reject(err)
)

request.interceptors.response.use(
  (res) => {
    const { code, msg, data } = res.data ?? {}
    // 后端 code=1 表示成功，code=0 表示业务失败，其他非成功码也视为失败
    if (code === 0 || (code !== undefined && code !== 1 && code !== 200)) {
      return Promise.reject(new Error(msg || '请求失败'))
    }
    return res.data
  },
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/#/login'
    }
    const msg = err.response?.data?.msg || err.message || '网络错误'
    return Promise.reject(new Error(msg))
  }
)

export default request
