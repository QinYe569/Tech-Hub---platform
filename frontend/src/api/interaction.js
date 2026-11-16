import request from './request'

export function likeArticle(articleId) {
  return request.post(`/interaction/like/${articleId}`)
}

export function unlikeArticle(articleId) {
  return request.post(`/interaction/like/${articleId}`)
}

export function collectArticle(articleId) {
  return request.post(`/interaction/collect/${articleId}`)
}

export function uncollectArticle(articleId) {
  return request.post(`/interaction/collect/${articleId}`)
}

export function addComment(articleId, content) {
  return request.post('/interaction/comment', { articleId, content })
}

export function deleteComment(commentId) {
  return request.delete(`/interaction/comment/${commentId}`)
}
