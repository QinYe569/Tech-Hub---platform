export const ARTICLE_STATUS = {
  '-1': { label: '草稿', type: 'info' },
  0: { label: '待审核', type: 'warning' },
  1: { label: '审核通过', type: 'success' },
  2: { label: '已驳回', type: 'danger' }
}

export const ACCOUNT_STATUS = {
  0: { label: '启用', type: 'success' },
  1: { label: '禁用', type: 'danger' }
}

export const ROLE = {
  0: { label: '普通用户', type: 'info' },
  1: { label: '管理员', type: 'warning' }
}

export const COMMENT_STATUS = {
  0: { label: '待审核', type: 'warning' },
  1: { label: '正常', type: 'success' },
  2: { label: '已屏蔽', type: 'danger' }
}

export const VISIBILITY = {
  0: { label: '私密', type: 'info' },
  1: { label: '公开', type: 'success' }
}

export const BEHAVIOR_TYPE = {
  1: { label: '浏览', type: 'info' },
  2: { label: '搜索', type: 'warning' },
  3: { label: '收藏', type: 'success' },
  4: { label: '外链跳转', type: 'primary' }
}

export const CATEGORIES = [
  { id: 1, name: '前端' },
  { id: 2, name: '后端' },
  { id: 3, name: '操作系统' },
  { id: 4, name: '数据库' },
  { id: 5, name: '算法' },
  { id: 6, name: '计算机网络' },
  { id: 7, name: '软件工程' },
  { id: 8, name: '人工智能' },
  { id: 9, name: '大数据' },
  { id: 10, name: '云原生与运维' },
  { id: 11, name: '信息安全' },
  { id: 12, name: '移动开发' },
  { id: 13, name: '测试与质量' }
]

export const DIFFICULTIES = [
  { id: 1, name: '入门' },
  { id: 2, name: '进阶' },
  { id: 3, name: '高阶' }
]

export const SORT_OPTIONS = [
  { value: 'latest', label: '最新优先' },
  { value: 'hot', label: '热度优先' }
]

export function categoryName(id) {
  const item = CATEGORIES.find(c => Number(c.id) === Number(id))
  return item ? item.name : '未分类'
}

export function difficultyName(id) {
  const item = DIFFICULTIES.find(d => Number(d.id) === Number(id))
  return item ? item.name : '未设置'
}

export function statusMeta(status) {
  return ARTICLE_STATUS[String(status)] || { label: '未知状态', type: 'info' }
}

export function accountStatusMeta(status) {
  return ACCOUNT_STATUS[String(status)] || { label: '未知', type: 'info' }
}

export function roleMeta(role) {
  return ROLE[String(role)] || { label: '未知', type: 'info' }
}

export function commentStatusMeta(status) {
  return COMMENT_STATUS[String(status)] || { label: '未知', type: 'info' }
}

export function visibilityMeta(value) {
  return VISIBILITY[String(value)] || { label: '未知', type: 'info' }
}

export function behaviorMeta(type) {
  return BEHAVIOR_TYPE[String(type)] || { label: '其他', type: 'info' }
}
