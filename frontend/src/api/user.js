import request from './request'

export function register(data) {
  return request.post('/user/register', data)
}

export function login(data) {
  return request.post('/user/login', data)
}

export function adminLogin(data) {
  return request.post('/admin/login', data)
}

export function getProfile() {
  return request.get('/user/profile')
}

export function getMyArticles(params) {
  return request.get('/user/my-articles', { params })
}

export function getMyCollects(params) {
  return request.get('/user/my-collects', { params })
}

export function getHistory(params) {
  return request.get('/user/history', { params })
}

export function clearHistory(type = 'all') {
  return request.delete('/user/history', { params: { type } })
}

export function getPrivacy() {
  return request.get('/user/privacy')
}
