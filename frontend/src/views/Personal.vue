<template>
  <div>
    <main class="page-container">
      <div class="personal-nav">
        <router-link to="/" class="back-home">← 返回首页</router-link>
      </div>

      <section class="profile-card panel reveal-item" v-loading="profileLoading">
        <div class="avatar">{{ avatarText }}</div>
        <div class="profile-main">
          <div class="name-row">
            <h1>{{ profile.nickname || profile.username || '未登录' }}</h1>
            <el-tag :type="roleMeta(profile.role).type" effect="light" size="small">
              {{ roleMeta(profile.role).label }}
            </el-tag>
            <el-tag :type="accountStatusMeta(profile.accountStatus).type" effect="plain" size="small">
              {{ accountStatusMeta(profile.accountStatus).label }}
            </el-tag>
          </div>
          <p class="profile-sub">
            账号 {{ profile.username }} · 注册于 {{ (profile.createTime || '').slice(0, 10) }}
          </p>
        </div>
        <div class="profile-stats">
          <div class="stat">
            <strong>{{ profile.articleCount || 0 }}</strong>
            <span>全部文章</span>
          </div>
          <div class="stat">
            <strong>{{ profile.publishedArticleCount || 0 }}</strong>
            <span>已发布</span>
          </div>
          <div class="stat">
            <strong>{{ profile.collectCount || 0 }}</strong>
            <span>收藏</span>
          </div>
          <div class="stat">
            <strong>{{ profile.commentCount || 0 }}</strong>
            <span>评论</span>
          </div>
          <div class="stat">
            <strong>{{ profile.receivedLikeCount || 0 }}</strong>
            <span>获赞</span>
          </div>
          <div class="stat">
            <strong>{{ profile.totalViewCount || 0 }}</strong>
            <span>文章浏览</span>
          </div>
        </div>
      </section>

      <el-tabs v-model="activeTab" class="personal-tabs" @tab-change="handleTabChange">
        <el-tab-pane label="账号信息" name="profile">
          <div class="panel tab-panel">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="用户 ID">{{ profile.userId }}</el-descriptions-item>
              <el-descriptions-item label="用户名">{{ profile.username }}</el-descriptions-item>
              <el-descriptions-item label="昵称">{{ profile.nickname || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="邮箱">{{ profile.email || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="角色">{{ roleMeta(profile.role).label }}</el-descriptions-item>
              <el-descriptions-item label="账号状态">{{ accountStatusMeta(profile.accountStatus).label }}</el-descriptions-item>
              <el-descriptions-item label="注册时间">{{ profile.createTime }}</el-descriptions-item>
              <el-descriptions-item label="发布文章">{{ profile.publishedArticleCount || 0 }} 篇</el-descriptions-item>
            </el-descriptions>
            <div class="edit-grid">
              <div class="edit-card">
                <h3 class="edit-title">修改资料</h3>
                <el-form label-width="64px" @submit.prevent>
                  <el-form-item label="昵称">
                    <el-input v-model="profileForm.nickname" maxlength="20" show-word-limit placeholder="2-20 个字符" />
                  </el-form-item>
                  <el-form-item label="邮箱">
                    <el-input v-model="profileForm.email" maxlength="50" placeholder="选填，用于联系" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" :loading="profileSaving" @click="saveProfile">保存资料</el-button>
                  </el-form-item>
                </el-form>
              </div>
              <div class="edit-card">
                <h3 class="edit-title">修改密码</h3>
                <el-form label-width="64px" @submit.prevent>
                  <el-form-item label="原密码">
                    <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="当前登录密码" />
                  </el-form-item>
                  <el-form-item label="新密码">
                    <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="不少于 6 位" />
                  </el-form-item>
                  <el-form-item label="确认">
                    <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" :loading="pwdSaving" @click="savePassword">修改密码</el-button>
                  </el-form-item>
                </el-form>
              </div>
            </div>
            <div class="quick-actions">
              <el-button type="primary" @click="router.push('/editor')">写新文章</el-button>
              <el-button @click="activeTab = 'articles'">管理我的文章</el-button>
              <el-button @click="activeTab = 'privacy'">隐私与历史</el-button>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="我的文章" name="articles">
          <div class="panel tab-panel">
            <div class="toolbar">
              <el-select v-model="articleQuery.status" placeholder="全部状态" clearable style="width: 150px" @change="reloadArticles">
                <el-option label="草稿" :value="-1" />
                <el-option label="待审核" :value="0" />
                <el-option label="审核通过" :value="1" />
                <el-option label="已驳回" :value="2" />
              </el-select>
              <el-button text type="primary" @click="loadArticles">刷新</el-button>
            </div>

            <el-table v-loading="articleLoading" :data="articles" row-key="articleId" style="width: 100%">
              <el-table-column prop="title" label="标题" min-width="240">
                <template #default="{ row }">
                  <router-link :to="`/article/${row.articleId}`" class="title-link">{{ row.title }}</router-link>
                  <p v-if="row.status === 2 && row.rejectReason" class="reject-text">驳回：{{ row.rejectReason }}</p>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="statusMeta(row.status).type" size="small">{{ statusMeta(row.status).label }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="可见性" width="90">
                <template #default="{ row }">
                  <el-tag :type="visibilityMeta(row.visibility).type" size="small" effect="plain">
                    {{ visibilityMeta(row.visibility).label }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="数据" width="160">
                <template #default="{ row }">
                  <span class="muted small">浏览 {{ row.viewCount || 0 }} · 赞 {{ row.likeCount || 0 }}</span>
                </template>
              </el-table-column>
              <el-table-column label="更新时间" width="190">
                <template #default="{ row }">
                  <span class="time-text">{{ formatDateTime(row.updateTime) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="380">
                <template #default="{ row }">
                  <div class="row-actions">
                    <el-button text type="primary" size="small" @click="router.push(`/article/${row.articleId}`)">查看</el-button>
                    <el-button
                      text
                      type="primary"
                      size="small"
                      @click="router.push(`/editor/${row.articleId}`)"
                    >
                      编辑
                    </el-button>
                    <el-button
                      text
                      type="warning"
                      size="small"
                      @click="toggleVisibility(row)"
                    >
                      {{ Number(row.visibility) === 1 ? '设为私密' : '设为公开' }}
                    </el-button>
                    <el-button v-if="Number(row.status) === 1" text type="success" size="small" @click="handleExport(row)">导出</el-button>
                    <el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>

            <el-empty v-if="!articleLoading && articles.length === 0" description="还没有文章，去创作第一篇吧">
              <el-button type="primary" @click="router.push('/editor')">写文章</el-button>
            </el-empty>

            <div v-if="articleTotal > articleQuery.pageSize" class="pager">
              <el-pagination
                v-model:current-page="articleQuery.pageNum"
                :page-size="articleQuery.pageSize"
                :total="articleTotal"
                layout="prev, pager, next"
                background
                @current-change="loadArticles"
              />
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="我的收藏" name="collects">
          <div class="panel tab-panel">
            <div v-loading="collectLoading" class="card-grid">
              <ArticleCard
                v-for="(item, index) in collects"
                :key="item.articleId"
                :article="item"
                class="reveal-item"
                :style="{ '--stagger': Math.min(index, 7) }"
              />
            </div>
            <el-empty v-if="!collectLoading && collects.length === 0" description="还没有收藏内容，去首页逛逛吧">
              <el-button type="primary" @click="router.push('/')">去首页</el-button>
            </el-empty>
            <div v-if="collectTotal > collectQuery.pageSize" class="pager">
              <el-pagination
                v-model:current-page="collectQuery.pageNum"
                :page-size="collectQuery.pageSize"
                :total="collectTotal"
                layout="prev, pager, next"
                background
                @current-change="loadCollects"
              />
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="隐私与历史" name="privacy">
          <div class="panel tab-panel">
            <h2 class="block-title">隐私概览</h2>
            <p class="muted small">行为数据仅你自己可见，管理员无法查看个人历史明细。</p>

            <div class="privacy-stats">
              <div class="privacy-card">
                <span>搜索历史</span>
                <strong>{{ privacy.searchHistoryCount || 0 }}</strong>
                <el-button size="small" @click="clearHistory('search')">清空搜索历史</el-button>
              </div>
              <div class="privacy-card">
                <span>浏览历史</span>
                <strong>{{ privacy.browseHistoryCount || 0 }}</strong>
                <el-button size="small" @click="clearHistory('browse')">清空浏览历史</el-button>
              </div>
              <div class="privacy-card">
                <span>收藏内容</span>
                <strong>{{ privacy.collectCount || 0 }}</strong>
                <el-button size="small" @click="activeTab = 'collects'">查看收藏</el-button>
              </div>
            </div>

            <div class="history-head">
              <h2 class="block-title">历史记录</h2>
              <div class="history-actions">
                <el-select v-model="historyQuery.behaviorType" placeholder="全部行为" clearable style="width: 140px" @change="reloadHistory">
                  <el-option label="浏览" :value="1" />
                  <el-option label="搜索" :value="2" />
                  <el-option label="收藏" :value="3" />
                  <el-option label="外链跳转" :value="4" />
                </el-select>
                <el-button type="danger" plain @click="clearHistory('all')">清空全部历史</el-button>
              </div>
            </div>

            <div v-loading="historyLoading" class="history-list">
              <div
                v-for="(item, index) in historyList"
                :key="item.behaviorId"
                class="history-item reveal-item"
                :style="{ '--stagger': Math.min(index, 7) }"
              >
                <el-tag :type="behaviorMeta(item.behaviorType).type" size="small" effect="light">
                  {{ behaviorMeta(item.behaviorType).label }}
                </el-tag>
                <div class="history-main">
                  <router-link
                    v-if="item.articleId"
                    :to="`/article/${item.articleId}`"
                    class="history-link"
                  >
                    {{ item.articleTitle || '文章已删除' }}
                  </router-link>
                  <span v-else class="history-keyword">关键词：{{ item.searchKeyword }}</span>
                </div>
                <span class="muted small">{{ item.behaviorTime }}</span>
              </div>
              <el-empty v-if="!historyLoading && historyList.length === 0" description="暂无历史记录" />
            </div>

            <div v-if="historyTotal > historyQuery.pageSize" class="pager">
              <el-pagination
                v-model:current-page="historyQuery.pageNum"
                :page-size="historyQuery.pageSize"
                :total="historyTotal"
                layout="prev, pager, next"
                background
                @current-change="loadHistory"
              />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import ArticleCard from '../components/ArticleCard.vue'
import { deleteArticle, exportArticlePdf, setArticleVisibility } from '../api/article'
import {
  clearHistory as clearHistoryApi,
  getHistory,
  getMyArticles,
  getMyCollects,
  getPrivacy,
  getProfile,
  updatePassword,
  updateProfile
} from '../api/user'
import {
  accountStatusMeta,
  behaviorMeta,
  roleMeta,
  statusMeta,
  visibilityMeta
} from '../constants'
import { downloadBase64File } from '../utils/download'
import { getUser, setUser } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const activeTab = ref(typeof route.query.tab === 'string' ? route.query.tab : 'profile')

const profile = ref({})
const profileLoading = ref(false)
const profileForm = reactive({ nickname: '', email: '' })
const profileSaving = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdSaving = ref(false)

const articles = ref([])
const articleTotal = ref(0)
const articleLoading = ref(false)
const articleQuery = reactive({ status: undefined, pageNum: 1, pageSize: 10 })

const collects = ref([])
const collectTotal = ref(0)
const collectLoading = ref(false)
const collectQuery = reactive({ pageNum: 1, pageSize: 12 })

const privacy = ref({})
const historyList = ref([])
const historyTotal = ref(0)
const historyLoading = ref(false)
const historyQuery = reactive({ behaviorType: undefined, pageNum: 1, pageSize: 10 })

const avatarText = computed(() => {
  const name = profile.value.nickname || profile.value.username || 'U'
  return name.slice(0, 1).toUpperCase()
})

async function loadProfile() {
  profileLoading.value = true
  try {
    const res = await getProfile()
    if (res.code === 200 && res.data) {
      profile.value = res.data
      profileForm.nickname = res.data.nickname || ''
      profileForm.email = res.data.email || ''
    }
  } finally {
    profileLoading.value = false
  }
}

async function saveProfile() {
  const nickname = String(profileForm.nickname || '').trim()
  if (!nickname) {
    ElMessage.warning('昵称不能为空')
    return
  }
  if (nickname.length > 20) {
    ElMessage.warning('昵称不能超过 20 个字符')
    return
  }
  profileSaving.value = true
  try {
    const res = await updateProfile({ nickname, email: String(profileForm.email || '').trim() })
    if (res.code !== 200) return
    ElMessage.success('资料已更新')
    await loadProfile()
    const current = getUser() || {}
    setUser({ ...current, nickname })
  } finally {
    profileSaving.value = false
  }
}

async function savePassword() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    ElMessage.warning('请填写原密码和新密码')
    return
  }
  if (pwdForm.newPassword.length < 6) {
    ElMessage.warning('新密码不少于 6 位')
    return
  }
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  pwdSaving.value = true
  try {
    const res = await updatePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    if (res.code !== 200) return
    ElMessage.success('密码已修改，下次登录请使用新密码')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
  } finally {
    pwdSaving.value = false
  }
}

async function loadArticles() {
  articleLoading.value = true
  try {
    const res = await getMyArticles({
      status: articleQuery.status,
      pageNum: articleQuery.pageNum,
      pageSize: articleQuery.pageSize
    })
    if (res.code !== 200 || !res.data) return
    articles.value = res.data.list || []
    articleTotal.value = res.data.total || 0
  } finally {
    articleLoading.value = false
  }
}

function reloadArticles() {
  articleQuery.pageNum = 1
  loadArticles()
}

async function loadCollects() {
  collectLoading.value = true
  try {
    const res = await getMyCollects({ pageNum: collectQuery.pageNum, pageSize: collectQuery.pageSize })
    if (res.code !== 200 || !res.data) return
    collects.value = res.data.list || []
    collectTotal.value = res.data.total || 0
  } finally {
    collectLoading.value = false
  }
}

async function loadPrivacy() {
  const res = await getPrivacy()
  if (res.code === 200 && res.data) {
    privacy.value = res.data
  }
}

async function loadHistory() {
  historyLoading.value = true
  try {
    const res = await getHistory({
      behaviorType: historyQuery.behaviorType,
      pageNum: historyQuery.pageNum,
      pageSize: historyQuery.pageSize
    })
    if (res.code !== 200 || !res.data) return
    historyList.value = res.data.list || []
    historyTotal.value = res.data.total || 0
  } finally {
    historyLoading.value = false
  }
}

function reloadHistory() {
  historyQuery.pageNum = 1
  loadHistory()
}

async function toggleVisibility(row) {
  const target = Number(row.visibility) === 1 ? 0 : 1
  const res = await setArticleVisibility(row.articleId, target)
  if (res.code !== 200) return
  row.visibility = res.data.visibility
  ElMessage.success(target === 1 ? '已设为公开' : '已设为私密')
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除《${row.title}》吗？删除后不可恢复。`, '删除文章', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  const res = await deleteArticle(row.articleId)
  if (res.code !== 200) return
  ElMessage.success('文章已删除')
  if (articles.value.length === 1 && articleQuery.pageNum > 1) {
    articleQuery.pageNum -= 1
  }
  await Promise.all([loadArticles(), loadProfile()])
}

function formatDateTime(time) {
  if (!time) return '-'
  return String(time).replace('T', ' ').slice(0, 19)
}

async function handleExport(row) {
  const res = await exportArticlePdf(row.articleId)
  if (res.code !== 200 || !res.data) return
  const ok = downloadBase64File(res.data.contentBase64, res.data.fileName, res.data.contentType)
  if (ok) ElMessage.success('PDF 已开始下载')
}

async function clearHistory(type) {
  try {
    await ElMessageBox.confirm('确定清空所选历史记录吗？该操作不可恢复。', '清空历史', { type: 'warning' })
  } catch (e) {
    return
  }
  const res = await clearHistoryApi(type)
  if (res.code !== 200) return
  ElMessage.success(`已清空 ${res.data ? res.data.deletedCount : 0} 条记录`)
  historyQuery.pageNum = 1
  await Promise.all([loadPrivacy(), loadHistory()])
}

function handleTabChange(name) {
  if (name === 'articles') loadArticles()
  if (name === 'collects') loadCollects()
  if (name === 'privacy') {
    loadPrivacy()
    loadHistory()
  }
}

onMounted(() => {
  loadProfile()
  if (activeTab.value === 'articles') loadArticles()
  if (activeTab.value === 'collects') loadCollects()
  if (activeTab.value === 'privacy') {
    loadPrivacy()
    loadHistory()
  }
})
</script>

<style scoped>
.personal-nav {
  margin-bottom: 12px;
}

.back-home {
  display: inline-flex;
  align-items: center;
  padding: 8px 14px;
  border: 1px solid rgba(255, 255, 255, 0.85);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.72);
  color: var(--brand-dark);
  font-size: 13px;
  font-weight: 600;
  box-shadow: 0 4px 14px rgba(51, 65, 85, 0.05);
  transition: background-color 0.2s ease, transform 0.2s var(--ease-out);
}

.back-home:hover {
  background: #fff;
  transform: translateX(-2px);
}

.profile-card {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 18px;
  flex-wrap: wrap;
}

.avatar {
  width: 72px;
  height: 72px;
  flex: 0 0 72px;
  border-radius: 50%;
  background: var(--brand-gradient);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 27px;
  font-weight: 700;
  box-shadow: 0 0 0 5px rgba(255, 255, 255, 0.8), 0 0 0 7px rgba(99, 102, 241, 0.16),
    0 10px 25px rgba(79, 70, 229, 0.2);
}

.profile-main {
  flex: 1;
  min-width: 220px;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.name-row h1 {
  font-size: 22px;
  margin: 0;
}

.profile-sub {
  margin: 6px 0 0;
  font-size: 13px;
  color: var(--muted);
}

.profile-stats {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}

.stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 64px;
}

.stat strong {
  font-size: 22px;
  color: var(--brand);
}

.stat span {
  font-size: 12px;
  color: var(--muted);
}

.personal-tabs {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  padding: 8px 20px 20px;
}

.tab-panel {
  border: none;
  padding: 8px 0 0;
}

.quick-actions {
  margin-top: 20px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.edit-grid {
  margin-top: 18px;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.edit-card {
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 14px 16px 4px;
  background: rgba(255, 255, 255, 0.7);
}

.edit-title {
  margin: 0 0 10px;
  font-size: 14px;
  font-weight: 600;
}

@media (max-width: 900px) {
  .edit-grid {
    grid-template-columns: 1fr;
  }
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
}

.row-actions {
  display: flex;
  flex-wrap: nowrap;
  align-items: center;
  gap: 2px;
}

.row-actions :deep(.el-button) {
  margin-left: 0;
  padding: 4px 6px;
}

.time-text {
  white-space: nowrap;
  color: #6b7280;
  font-size: 13px;
}

.title-link {
  color: var(--ink);
  font-weight: 500;
}

.title-link:hover {
  color: var(--brand);
}

.reject-text {
  margin: 4px 0 0;
  font-size: 12px;
  color: #b42318;
}

.small {
  font-size: 12px;
}

.block-title {
  font-size: 16px;
  margin: 6px 0 8px;
}

.privacy-stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin: 16px 0 26px;
}

.privacy-card {
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
  background: #fafbfc;
}

.privacy-card strong {
  font-size: 24px;
  color: var(--brand);
}

.history-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 10px;
}

.history-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 0;
  border-top: 1px solid #f0f2f5;
  font-size: 13px;
}

.history-main {
  flex: 1;
  min-width: 0;
}

.history-link {
  color: var(--ink);
}

.history-link:hover {
  color: var(--brand);
}

.history-keyword {
  color: #4b5563;
}

@media (max-width: 720px) {
  .privacy-stats {
    grid-template-columns: 1fr;
  }

  .profile-stats {
    width: 100%;
    justify-content: space-between;
  }
}

.profile-card {
  position: relative;
  padding: 26px 28px;
  overflow: hidden;
}

.profile-card::after {
  content: '';
  position: absolute;
  width: 260px;
  height: 260px;
  top: -180px;
  right: -40px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(99, 102, 241, 0.14), transparent 68%);
  pointer-events: none;
}

.profile-card > * { position: relative; z-index: 1; }
.name-row h1 { letter-spacing: -0.025em; color: var(--ink); }
.profile-stats {
  flex: 0 1 340px;
  display: grid;
  grid-template-columns: repeat(3, minmax(76px, 1fr));
  gap: 10px;
}
.stat {
  min-width: 0;
  padding: 10px 8px;
  border: 1px solid rgba(255, 255, 255, 0.78);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.5);
  box-shadow: inset 0 1px 0 #fff;
}
.stat strong { font-variant-numeric: tabular-nums; color: var(--brand-dark); }
.personal-tabs {
  background: rgba(255, 255, 255, 0.64);
  border: 1px solid rgba(255, 255, 255, 0.8);
  border-radius: var(--radius);
  padding: 8px 20px 20px;
  box-shadow: 0 10px 32px rgba(51, 65, 85, 0.055);
  backdrop-filter: blur(var(--glass-blur));
  -webkit-backdrop-filter: blur(var(--glass-blur));
}
.personal-tabs :deep(.el-tabs__header) { margin-bottom: 18px; }
.personal-tabs :deep(.el-tab-pane) { animation: fadeIn 0.25s ease both; }
.tab-panel {
  background: transparent;
  box-shadow: none;
  backdrop-filter: none;
  -webkit-backdrop-filter: none;
  overflow: hidden;
}
.privacy-card {
  border-color: rgba(255, 255, 255, 0.8);
  border-radius: 14px;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.76), rgba(248, 250, 252, 0.54));
  box-shadow: inset 0 1px 0 #fff;
  transition: transform 0.22s var(--ease-out), box-shadow 0.22s ease;
}
.privacy-card:hover { transform: translateY(-2px); box-shadow: 0 10px 24px rgba(51, 65, 85, 0.08); }
.privacy-card strong { font-variant-numeric: tabular-nums; color: var(--brand-dark); }
.history-list { min-height: 80px; }
.history-item {
  padding: 12px 8px;
  border-color: rgba(148, 163, 184, 0.15);
  border-radius: 10px;
  transition: background-color 0.2s ease;
}
.history-item:hover { background: rgba(239, 246, 255, 0.54); }

@media (max-width: 1100px) {
  .profile-stats { flex-basis: 100%; grid-template-columns: repeat(6, minmax(0, 1fr)); }
}

@media (max-width: 960px) {
  .profile-stats { grid-template-columns: repeat(3, minmax(0, 1fr)); }
}

@media (max-width: 720px) {
  .profile-card { padding: 22px 18px; gap: 18px; }
  .avatar { width: 60px; height: 60px; flex-basis: 60px; font-size: 23px; }
  .profile-main { min-width: calc(100% - 90px); }
  .profile-stats { width: 100%; }
  .personal-tabs { padding: 6px 12px 14px; }
  .history-actions { width: 100%; flex-wrap: wrap; }
  .history-item { flex-wrap: wrap; gap: 8px; }
  .history-main { flex-basis: calc(100% - 80px); }
  .tab-panel :deep(.el-descriptions__body) { display: block; overflow-x: auto; }
  .tab-panel :deep(.el-descriptions__table) { min-width: 560px; }
}
</style>
