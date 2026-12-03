import axios from 'axios'
import request from './request'
import { getToken } from '../utils/auth'

function withList(res) {
  if (res && res.code === 200 && res.data) {
    res.data = {
      list: res.data.records || [],
      total: Number(res.data.total) || 0
    }
  }
  return res
}

function paginate(array, pageNum = 1, pageSize = 10) {
  const all = Array.isArray(array) ? array : []
  const start = (Number(pageNum) - 1) * Number(pageSize)
  return {
    list: all.slice(start, start + Number(pageSize)),
    total: all.length
  }
}

export function getRecommend(params = {}) {
  const { pageNum = 1, pageSize = 12, categoryId, difficulty } = params
  return request.get('/public/feed', {
    params: { page: pageNum, size: pageSize, categoryId, difficulty }
  })
}

export function searchArticles(params = {}) {
  const { keyword, categoryId, difficulty, sort, pageNum = 1, pageSize = 10 } = params
  return request
    .get('/public/search', {
      params: { keyword, categoryId, difficulty, sort, page: pageNum, size: pageSize }
    })
    .then(withList)
}

export function getHotKeywords(limit = 10) {
  return request.get('/public/hot-keywords', { params: { limit } })
}

export function getHotArticles(limit = 8) {
  return request.get('/public/hot', { params: { limit } })
}

export function getArticleDetail(articleId) {
  return request.get(`/public/articles/${articleId}`)
}

export function recordSourceClick(articleId) {
  return request.post(`/article/${articleId}/source-click`).catch(() => null)
}

export function recordDwell(articleId, duration) {
  return request.post('/behavior/dwell', { articleId, duration }).catch(() => null)
}

export function getComments(articleId, params = {}) {
  const { pageNum = 1, pageSize = 10 } = params
  return request.get(`/interaction/comments/${articleId}`).then(res => {
    if (res && res.code === 200) {
      res.data = paginate(res.data, pageNum, pageSize)
    }
    return res
  })
}

export function saveDraft(data) {
  const payload = { ...data, status: -1 }
  if (payload.articleId) {
    return request.put('/article', payload).then(res => {
      if (res && res.code === 200) {
        res.data = { articleId: payload.articleId }
      }
      return res
    })
  }
  return request.post('/article', payload).then(res => {
    if (res && res.code === 200 && res.data) {
      res.data = { articleId: res.data.articleId }
    }
    return res
  })
}

export function publishArticle(data) {
  const payload = { ...data, status: 0 }
  if (payload.articleId) {
    return request.put('/article', payload).then(res => {
      if (res && res.code === 200) {
        res.data = { articleId: payload.articleId }
      }
      return res
    })
  }
  return request.post('/article', payload).then(res => {
    if (res && res.code === 200 && res.data) {
      res.data = { articleId: res.data.articleId }
    }
    return res
  })
}

export function setArticleVisibility(articleId, visibility) {
  return request.put(`/article/${articleId}/visibility`, { visibility })
}

export function deleteArticle(articleId) {
  return request.delete(`/article/${articleId}`)
}

function parseFileName(disposition, fallback) {
  if (!disposition) return fallback
  const utf8 = /filename\*=UTF-8''([^;]+)/i.exec(disposition)
  if (utf8) return decodeURIComponent(utf8[1])
  const plain = /filename="?([^";]+)"?/i.exec(disposition)
  return plain ? plain[1] : fallback
}

function blobToBase64(blob) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => {
      const result = String(reader.result || '')
      resolve(result.substring(result.indexOf(',') + 1))
    }
    reader.onerror = reject
    reader.readAsDataURL(blob)
  })
}

export async function exportArticlePdf(articleId) {
  const token = getToken()
  const res = await axios.get(`/api/article/${articleId}/pdf`, {
    responseType: 'blob',
    headers: token ? { Authorization: `Bearer ${token}` } : {}
  })
  const contentType = res.headers['content-type'] || 'application/pdf'
  if (contentType.includes('application/json')) {
    const text = await res.data.text()
    let message = '导出失败'
    try {
      const parsed = JSON.parse(text)
      message = parsed.msg || parsed.message || message
    } catch (e) {
      // 忽略解析失败
    }
    return { code: 500, message, data: null }
  }
  const fileName = parseFileName(res.headers['content-disposition'], `article-${articleId}.pdf`)
  const contentBase64 = await blobToBase64(res.data)
  return {
    code: 200,
    message: 'success',
    data: { contentBase64, fileName, contentType }
  }
}
