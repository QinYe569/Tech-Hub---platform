import request from './request'

export function getAdminArticles(params) {
  return request.get('/admin/articles', { params })
}

export function auditArticle(articleId, data) {
  return request.put(`/admin/articles/${articleId}/audit`, data)
}

export function getAdminUsers(params) {
  return request.get('/admin/users', { params })
}

export function updateUserStatus(userId, accountStatus) {
  return request.put(`/admin/users/${userId}/status`, { accountStatus })
}

export function getStatistics() {
  return request.get('/admin/statistics/overview')
}

export function getAdminComments(params) {
  return request.get('/admin/comments', { params })
}

export function deleteAdminComment(commentId) {
  return request.delete(`/admin/comments/${commentId}`)
}
