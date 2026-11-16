import request from './request'

// 后端分页参数为 page/size，前端页面传 pageNum/pageSize，这里统一转换并归一化为 list/total
function pageParams(params = {}) {
  const { pageNum = 1, pageSize = 10, ...rest } = params
  return { ...rest, page: pageNum, size: pageSize }
}

function pageResult(promise) {
  return promise.then(res => {
    if (res && res.code === 200 && res.data) {
      res.data = {
        list: res.data.records || [],
        total: Number(res.data.total) || 0
      }
    }
    return res
  })
}

export function getAdminArticles(params) {
  return pageResult(request.get('/admin/articles', { params: pageParams(params) }))
}

export function auditArticle(articleId, data) {
  const body = { status: data.status }
  if (data.rejectReason) body.reason = data.rejectReason
  if (data.reason) body.reason = data.reason
  return request.put(`/admin/articles/${articleId}/audit`, body)
}

export function getAdminUsers(params) {
  return pageResult(request.get('/admin/users', { params: pageParams(params) }))
}

export function updateUserStatus(userId, accountStatus) {
  return request.put(`/admin/users/${userId}/status`, { status: accountStatus })
}

export function getStatistics() {
  return request.get('/admin/stats')
}

export function getAdminComments(params) {
  return pageResult(request.get('/admin/comments', { params: pageParams(params) }))
}

export function deleteAdminComment(commentId) {
  return request.delete(`/admin/comments/${commentId}`)
}
