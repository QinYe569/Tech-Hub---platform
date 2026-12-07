import request from './request'

// request 的 baseURL 已是 /api，这里不能再带 /api 前缀
const unwrap = promise => promise.then(res => (res && res.code === 200 ? res.data : null))

// 公开接口
export const publicApi = {
  categories: () => unwrap(request.get('/public/categories')),
  sources: () => unwrap(request.get('/public/sources')),
  sourceSearch: (keyword) => unwrap(request.get('/public/source-search', { params: { keyword } })),
  articles: (params) => unwrap(request.get('/public/articles', { params })),
  search: (params) => unwrap(request.get('/public/search', { params })),
  detail: (id) => unwrap(request.get(`/public/articles/${id}`)),
  recommendations: (limit = 5) => unwrap(request.get('/public/recommendations', { params: { limit } })),
  hot: (limit = 10) => unwrap(request.get('/public/hot', { params: { limit } }))
}

// 文章操作
export const articleApi = {
  create: (data) => unwrap(request.post('/article', data)),
  update: (data) => unwrap(request.put('/article', data)),
  delete: (id) => unwrap(request.delete(`/article/${id}`)),
  mine: (params) => unwrap(request.get('/article/mine', { params })),
  pdfUrl: (id) => `/api/article/${id}/pdf`
}

// 互动
export const interactionApi = {
  toggleCollect: (id) => unwrap(request.post(`/interaction/collect/${id}`)),
  toggleLike: (id) => unwrap(request.post(`/interaction/like/${id}`)),
  addComment: (data) => unwrap(request.post('/interaction/comment', data)),
  deleteComment: (id) => unwrap(request.delete(`/interaction/comment/${id}`)),
  comments: (id) => unwrap(request.get(`/interaction/comments/${id}`)),
  myCollects: () => unwrap(request.get('/interaction/collects/mine')),
  status: (id) => unwrap(request.get(`/interaction/status/${id}`))
}

// 行为日志
export const behaviorApi = {
  mine: () => unwrap(request.get('/behavior/mine')),
  clear: () => unwrap(request.delete('/behavior/mine'))
}

// 管理员
export const adminApi = {
  stats: () => unwrap(request.get('/admin/stats')),
  users: (params) => unwrap(request.get('/admin/users', { params })),
  updateUserStatus: (id, accountStatus) => unwrap(request.put(`/admin/users/${id}/status`, { status: accountStatus })),
  deleteUser: (id) => unwrap(request.delete(`/admin/users/${id}`)),
  articles: (params) => unwrap(request.get('/admin/articles', { params })),
  audit: (id, status, reason) => unwrap(request.put(`/admin/articles/${id}/audit`, { status, reason })),
  aggregate: (data) => unwrap(request.post('/admin/articles/aggregate', data)),
  categories: () => unwrap(request.get('/admin/categories')),
  createCategory: (data) => unwrap(request.post('/admin/categories', data)),
  updateCategory: (data) => unwrap(request.put('/admin/categories', data)),
  deleteCategory: (id) => unwrap(request.delete(`/admin/categories/${id}`)),
  sources: () => unwrap(request.get('/admin/sources')),
  createSource: (data) => unwrap(request.post('/admin/sources', data)),
  updateSource: (data) => unwrap(request.put('/admin/sources', data)),
  deleteSource: (id) => unwrap(request.delete(`/admin/sources/${id}`))
}
