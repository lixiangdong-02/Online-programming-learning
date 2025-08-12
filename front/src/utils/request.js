import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建axios实例
const request = axios.create({
  baseURL: '/api', // 使用代理前缀
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    console.log('发送请求:', config.method?.toUpperCase(), config.url, config.data)
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    console.log('收到响应:', response.status, response.data)
    const res = response.data

    // 根据后端的Result格式处理响应
    if (res.success || res.code === 200) {
      return res
    } else {
      const errorMsg = res.message || '请求失败'
      ElMessage.error(errorMsg)
      return Promise.reject(new Error(errorMsg))
    }
  },
  error => {
    console.error('响应错误:', error)
    console.error('错误详情:', error.response?.data)
    console.error('错误状态:', error.response?.status)

    let errorMsg = '网络错误'

    if (error.response) {
      // 服务器返回了错误状态码
      const status = error.response.status
      const data = error.response.data

      switch (status) {
        case 400:
          errorMsg = data?.message || '请求参数错误'
          break
        case 401:
          errorMsg = '未授权，请重新登录'
          break
        case 403:
          errorMsg = '拒绝访问'
          break
        case 404:
          errorMsg = '请求地址不存在'
          break
        case 500:
          errorMsg = data?.message || '服务器内部错误'
          break
        default:
          errorMsg = data?.message || `请求失败 (${status})`
      }
    } else if (error.request) {
      // 请求已发出但没有收到响应
      errorMsg = '服务器无响应'
    } else {
      // 请求配置出错
      errorMsg = error.message || '请求配置错误'
    }

    ElMessage.error(errorMsg)
    return Promise.reject(error)
  }
)

export default request
