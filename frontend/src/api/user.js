import request from './request'

function paginate(array, pageNum = 1, pageSize = 10) {
  const all = Array.isArray(array) ? array : []
  const start = (Number(pageNum) - 1) * Number(pageSize)
  return {
    list: all.slice(start, start + Number(pageSize)),
    total: all.length
  }
}

export function register(data) {
  return request.post('/user/register', data)
}

export function login(data) {
  return request.post('/user/login', data)
}

export function getProfile() {
  return request.get('/user/profile')
}

export function updateProfile(data) {
  return request.put('/user/profile', data)
}

export function updatePassword(data) {
  return request.put('/user/password', data)
}

export function getMyArticles(params = {}) {
  const { status, pageNum = 1, pageSize = 10 } = params
  return request
    .get('/article/mine', { params: { page: pageNum, size: pageSize, status } })
    .then(res => {
      if (res && res.code === 200 && res.data) {
        res.data = {
          list: res.data.records || [],
          total: Number(res.data.total) || 0
        }
      }
      return res
    })
}

export function getMyCollects(params = {}) {
  const { pageNum = 1, pageSize = 10 } = params
  return request.get('/interaction/collects/mine').then(res => {
    if (res && res.code === 200) {
      res.data = paginate(res.data, pageNum, pageSize)
    }
    return res
  })
}

export function getHistory(params = {}) {
  const { behaviorType, pageNum = 1, pageSize = 10 } = params
  return request.get('/behavior/mine').then(res => {
    if (res && res.code === 200) {
      const all = Array.isArray(res.data) ? res.data : []
      const filtered = behaviorType
        ? all.filter(item => Number(item.behaviorType) === Number(behaviorType))
        : all
      res.data = paginate(filtered, pageNum, pageSize)
    }
    return res
  })
}

export function clearHistory(type = 'all') {
  return request.delete('/behavior/mine', { params: { type } })
}

export function getPrivacy() {
  return request.get('/user/privacy')
}
