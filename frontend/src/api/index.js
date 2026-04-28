import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export const userApi = {
  login(username, password) {
    return request.post('/user/login', { username, password })
  },
  register(username, password) {
    return request.post('/user/register', { username, password })
  },
  getUsers() {
    return request.get('/user/list')
  },
  deactivateUser(userId) {
    return request.put(`/user/deactivate/${userId}`)
  }
}

export const foodApi = {
  getAllFoods() {
    return request.get('/food/list')
  },
  randomSelect() {
    return request.get('/food/random')
  },
  randomSelectByCategory(category) {
    return request.get(`/food/random/${category}`)
  },
  selectFood(userId, food) {
    return request.post(`/food/select?userId=${userId}`, food)
  }
}

export const historyApi = {
  getUserHistory(userId) {
    return request.get(`/history/user/${userId}`)
  },
  getAllHistory() {
    return request.get('/history/all')
  }
}
