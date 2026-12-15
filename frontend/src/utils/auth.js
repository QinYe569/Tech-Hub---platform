const TOKEN_KEY = 'token'
const USER_KEY = 'userInfo'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token)
  }
}

export function getUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch (e) {
    return null
  }
}

export function setUser(user) {
  if (user) {
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  }
}

export function setAuth(token, user) {
  setToken(token)
  setUser(user)
}

export function clearAuth() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export function isLoggedIn() {
  return Boolean(getToken())
}

export function isAdmin() {
  const user = getUser()
  return Boolean(user && Number(user.role) === 1)
}

export function currentUserId() {
  const user = getUser()
  return user ? Number(user.userId) : null
}

/**
 * 头像文字：管理员固定显示“管”，普通用户取昵称（或用户名）首字。
 * 避免“平台管理员”只显示成“平”，把角色身份显性化。
 */
export function avatarText(user) {
  if (user && Number(user.role) === 1) return '管'
  const name = (user && (user.nickname || user.username)) || 'U'
  return String(name).slice(0, 1).toUpperCase()
}
