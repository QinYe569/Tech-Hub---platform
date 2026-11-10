import request from './request'

// 公开接口
export const publicApi = {
  categories: () => request.get('/api/public/categories'),
  sources: () => request.get('/api/public/sources'),
  articles: (params) => request.get('/api/public/articles', { params }),
  search: (params) => request.get('/api/public/search', { params }),
  detail: (id) => request.get(`/api/public/articles/${id}`),
  recommendations: (limit = 5) => request.get('/api/public/recommendations', { params: { limit } }),
  hot: (limit = 10) => request.get('/api/public/hot', { params: { limit } })
}

// 文章操作
export const articleApi = {
  create: (data) => request.post('/api/article', data),
  update: (data) => request.put('/api/article', data),
  delete: (id) => request.delete(`/api/article/${id}`),
  mine: (params) => request.get('/api/article/mine', { params }),
  pdfUrl: (id) => `${request.defaults.baseURL}/api/article/${id}/pdf`
}

// 互动
export const interactionApi = {
  toggleCollect: (id) => request.post(`/api/interaction/collect/${id}`),
  toggleLike: (id) => request.post(`/api/interaction/like/${id}`),
  addComment: (data) => request.post('/api/interaction/comment', data),
  deleteComment: (id) => request.delete(`/api/interaction/comment/${id}`),
  comments: (id) => request.get(`/api/interaction/comments/${id}`),
  myCollects: () => request.get('/api/interaction/collects/mine'),
  status: (id) => request.get(`/api/interaction/status/${id}`)
}

// 行为日志
export const behaviorApi = {
  mine: () => request.get('/api/behavior/mine'),
  clear: () => request.delete('/api/behavior/mine')
}

// 管理员
export const adminApi = {
  stats: () => request.get('/api/admin/stats'),
  users: (params) => request.get('/api/admin/users', { params }),
  updateUserStatus: (id, status) => request.put(`/api/admin/users/${id}/status`, { status }),
  deleteUser: (id) => request.delete(`/api/admin/users/${id}`),
  articles: (params) => request.get('/api/admin/articles', { params }),
  audit: (id, status, reason) => request.put(`/api/admin/articles/${id}/audit`, { status, reason }),
  aggregate: (data) => request.post('/api/admin/articles/aggregate', data),
  categories: () => request.get('/api/admin/categories'),
  createCategory: (data) => request.post('/api/admin/categories', data),
  updateCategory: (data) => request.put('/api/admin/categories', data),
  deleteCategory: (id) => request.delete(`/api/admin/categories/${id}`),
  sources: () => request.get('/api/admin/sources'),
  createSource: (data) => request.post('/api/admin/sources', data),
  updateSource: (data) => request.put('/api/admin/sources', data),
  deleteSource: (id) => request.delete(`/api/admin/sources/${id}`)
}
