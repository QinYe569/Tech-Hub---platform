import request from './request'

export function likeArticle(articleId) {
  return request.post(`/article/${articleId}/like`)
}

export function unlikeArticle(articleId) {
  return request.delete(`/article/${articleId}/like`)
}

export function collectArticle(articleId) {
  return request.post(`/article/${articleId}/collect`)
}

export function uncollectArticle(articleId) {
  return request.delete(`/article/${articleId}/collect`)
}

export function addComment(articleId, content) {
  return request.post(`/article/${articleId}/comments`, { content })
}

export function deleteComment(commentId) {
  return request.delete(`/comment/${commentId}`)
}
