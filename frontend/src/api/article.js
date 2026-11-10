import request from './request'

export function getRecommend(params) {
  return request.get('/article/recommend', { params })
}

export function searchArticles(params) {
  return request.get('/article/search', { params })
}

export function getHotKeywords(limit = 10) {
  return request.get('/article/hot-keywords', { params: { limit } })
}

export function getArticleDetail(articleId) {
  return request.get(`/article/${articleId}`)
}

export function recordSourceClick(articleId) {
  return request.post(`/article/${articleId}/source-click`)
}

export function getComments(articleId, params) {
  return request.get(`/article/${articleId}/comments`, { params })
}

export function saveDraft(data) {
  return request.post('/article/draft', data)
}

export function publishArticle(data) {
  return request.post('/article/publish', data)
}

export function setArticleVisibility(articleId, visibility) {
  return request.put(`/article/${articleId}/visibility`, { visibility })
}

export function exportArticlePdf(articleId) {
  return request.get(`/article/${articleId}/export-pdf`)
}
