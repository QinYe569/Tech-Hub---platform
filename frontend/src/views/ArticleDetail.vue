<template>
  <div>
    <main class="page-container">
      <div v-loading="loading" class="detail-wrap">
        <template v-if="article">
          <section class="article-head panel reveal-item">
            <div class="tag-row">
              <span class="category">{{ article.categoryName || categoryName(article.categoryId) }}</span>
              <span v-if="article.resourceMode === 2" class="external">{{ article.sourceName || '外部资源' }}</span>
              <el-tag v-if="article.isAuthor" :type="statusMeta(article.status).type" effect="light" size="small">
                {{ statusMeta(article.status).label }}
              </el-tag>
              <el-tag v-if="article.isAuthor" :type="visibilityMeta(article.visibility).type" effect="plain" size="small">
                {{ visibilityMeta(article.visibility).label }}
              </el-tag>
            </div>

            <h1 class="article-title">{{ article.title }}</h1>

            <div class="article-meta">
              <span>{{ article.authorName || '平台精选' }}</span>
              <span>{{ article.createTime }}</span>
              <span>浏览 {{ article.viewCount || 0 }}</span>
              <span>评论 {{ article.commentCount || 0 }}</span>
            </div>

            <div class="action-bar">
              <el-button :type="article.liked ? 'primary' : 'default'" @click="toggleLike">
                {{ article.liked ? '已点赞' : '点赞' }} {{ article.likeCount || 0 }}
              </el-button>
              <el-button :type="article.collected ? 'success' : 'default'" @click="toggleCollect">
                {{ article.collected ? '已收藏' : '收藏' }} {{ article.collectCount || 0 }}
              </el-button>
              <el-button v-if="article.isAuthor" @click="handleExport">导出 PDF</el-button>
              <el-button v-if="article.isAuthor" @click="goEdit">编辑文章</el-button>
            </div>
          </section>

          <section class="article-body panel reveal-item" style="--stagger: 1">
            <div v-if="article.resourceMode === 2" class="external-box">
              <h2>外部聚合资源</h2>
              <p>{{ article.summary || '该资源仅收录标题、摘要与原文链接。' }}</p>
              <p v-if="article.sourceAuthor" class="muted">原文作者：{{ article.sourceAuthor }}</p>

              <div v-if="notePoints.length" class="content-note">
                <div class="note-title">内容速览</div>
                <ul class="note-list">
                  <li v-for="(point, index) in notePoints" :key="index">{{ point }}</li>
                </ul>
              </div>

              <div class="source-action">
                <a
                  v-if="article.sourceUrl"
                  class="source-link"
                  :href="article.sourceUrl"
                  target="_blank"
                  rel="noopener noreferrer"
                  @click="onSourceOpen"
                >
                  阅读原文 <span aria-hidden="true">→</span>
                </a>
                <el-button v-else type="primary" @click="goSourceSearch">原文链接缺失，去站外搜索</el-button>
                <span class="source-hint">将在新标签页打开 {{ article.sourceName || '原站' }}</span>
              </div>
            </div>
            <div v-else class="article-content" v-html="safeContent"></div>

            <div v-if="article.resourceMode !== 2" class="extend-box">
              <div class="extend-title">延伸阅读 · 到原站检索完整内容</div>
              <p class="extend-desc">本文为平台整理的学习笔记，可在以下站点用文章标题检索原文与相关讨论：</p>
              <div class="extend-sources">
                <a
                  v-for="s in searchableSources"
                  :key="s.sourceId"
                  :href="buildSourceSearchUrl(s)"
                  target="_blank"
                  rel="noopener noreferrer"
                  @click="onSourceOpen"
                >{{ s.sourceName }}</a>
              </div>
            </div>

            <div v-if="article.status !== 1 && article.isAuthor" class="author-tip">
              <el-alert
                :title="article.status === -1 ? '当前为草稿，仅自己可见' : article.status === 0 ? '当前待审核，审核通过后其他用户才可见' : '文章已被驳回，请修改后重新提交'"
                :type="article.status === 2 ? 'error' : 'warning'"
                :closable="false"
                show-icon
              />
              <p v-if="article.rejectReason" class="reject-reason">驳回理由：{{ article.rejectReason }}</p>
            </div>
          </section>

          <section class="comment-section panel reveal-item" style="--stagger: 2">
            <div class="comment-head">
              <h2>评论 {{ article.commentCount || 0 }}</h2>
            </div>

            <div v-if="loggedIn" class="comment-form">
              <el-input
                v-model="commentText"
                type="textarea"
                :rows="3"
                maxlength="500"
                show-word-limit
                placeholder="写下你的问题或想法，评论内容会经过过滤后展示"
              />
              <div class="comment-form-foot">
                <el-button type="primary" :loading="submitting" @click="submitComment">发表评论</el-button>
              </div>
            </div>
            <div v-else class="login-tip">
              <span>登录后才能发表评论</span>
              <el-button text type="primary" @click="goLogin">去登录</el-button>
            </div>

            <div v-loading="commentLoading" class="comment-list">
              <div
                v-for="(item, index) in comments"
                :key="item.commentId"
                class="comment-item reveal-item"
                :style="{ '--stagger': Math.min(index, 7) }"
              >
                <div class="comment-meta">
                  <span class="comment-user">{{ item.username }}</span>
                  <span class="muted">{{ item.createTime }}</span>
                  <el-button
                    v-if="item.userId === currentUserId()"
                    text
                    type="danger"
                    size="small"
                    @click="removeComment(item)"
                  >
                    删除
                  </el-button>
                </div>
                <p class="comment-content">{{ item.content }}</p>
              </div>
              <el-empty v-if="!commentLoading && comments.length === 0" description="还没有评论，来抢沙发" />
            </div>

            <div v-if="commentTotal > commentQuery.pageSize" class="pager">
              <el-pagination
                v-model:current-page="commentQuery.pageNum"
                :page-size="commentQuery.pageSize"
                :total="commentTotal"
                layout="prev, pager, next"
                background
                @current-change="loadComments"
              />
            </div>
          </section>
        </template>

        <div v-else-if="!loading" class="empty-box panel">
          <h2>文章不存在或不可访问</h2>
          <p>可能已被删除、未通过审核，或作者将其设为私密。</p>
          <el-button type="primary" @click="router.push('/')">返回首页</el-button>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { exportArticlePdf, getArticleDetail, getComments, recordDwell, recordSourceClick } from '../api/article'
import { addComment, collectArticle, deleteComment, likeArticle, uncollectArticle, unlikeArticle } from '../api/interaction'
import { categoryName, statusMeta, visibilityMeta } from '../constants'
import { publicApi } from '../api/index'
import { currentUserId, isLoggedIn } from '../utils/auth'
import { sanitizeHtml } from '../utils/sanitize'
import { downloadBase64File } from '../utils/download'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const article = ref(null)
const loggedIn = computed(() => isLoggedIn())

const comments = ref([])
const commentTotal = ref(0)
const commentLoading = ref(false)
const commentText = ref('')
const submitting = ref(false)
const commentQuery = reactive({ pageNum: 1, pageSize: 10 })

const safeContent = computed(() => sanitizeHtml(article.value ? article.value.content : ''))

/** 内容速览：后台按行录入，前台拆分成要点列表 */
const notePoints = computed(() => {
  const raw = article.value && article.value.contentNote ? article.value.contentNote : ''
  return raw
    .split(/\r?\n/)
    .map((line) => line.replace(/^[-*·\s]+/, '').trim())
    .filter(Boolean)
})

/** 原创文章没有原文链接时，用各来源的检索模板生成“到原站搜索”入口 */
const sources = ref([])
const searchableSources = computed(() =>
  sources.value.filter((s) => (!s.status || Number(s.status) === 1) && s.searchUrl)
)

function buildSourceSearchUrl(source) {
  const keyword = encodeURIComponent(article.value ? article.value.title : '')
  return String(source.searchUrl || '').replace('{keyword}', keyword)
}

async function loadSources() {
  try {
    const list = await publicApi.sources()
    sources.value = Array.isArray(list) ? list : []
  } catch (e) {
    sources.value = []
  }
}

async function loadDetail() {
  loading.value = true
  try {
    const res = await getArticleDetail(route.params.id)
    if (res.code === 200 && res.data) {
      article.value = res.data
    } else {
      article.value = null
    }
  } finally {
    loading.value = false
  }
}

async function loadComments() {
  if (!article.value) return
  commentLoading.value = true
  try {
    const res = await getComments(article.value.articleId, {
      pageNum: commentQuery.pageNum,
      pageSize: commentQuery.pageSize
    })
    if (res.code === 200 && res.data) {
      comments.value = res.data.list || []
      commentTotal.value = res.data.total || 0
    }
  } finally {
    commentLoading.value = false
  }
}

function requireLogin() {
  if (isLoggedIn()) return true
  ElMessage.warning('请先登录')
  router.push({ path: '/login', query: { redirect: route.fullPath } })
  return false
}

async function toggleLike() {
  if (!requireLogin() || !article.value) return
  const id = article.value.articleId
  const res = article.value.liked ? await unlikeArticle(id) : await likeArticle(id)
  if (res.code !== 200 || !res.data) return
  article.value.liked = res.data.liked
  article.value.likeCount = res.data.likeCount
}

async function toggleCollect() {
  if (!requireLogin() || !article.value) return
  const id = article.value.articleId
  const res = article.value.collected ? await uncollectArticle(id) : await collectArticle(id)
  if (res.code !== 200 || !res.data) return
  article.value.collected = res.data.collected
  article.value.collectCount = res.data.collectCount
  ElMessage.success(res.data.collected ? '已加入收藏' : '已取消收藏')
}

async function submitComment() {
  if (!requireLogin() || !article.value) return
  const content = commentText.value.trim()
  if (!content) {
    ElMessage.warning('评论内容不能为空')
    return
  }
  submitting.value = true
  try {
    const res = await addComment(article.value.articleId, content)
    if (res.code !== 200) return
    commentText.value = ''
    commentQuery.pageNum = 1
    await loadComments()
    article.value.commentCount = (article.value.commentCount || 0) + 1
    ElMessage.success('评论成功')
  } finally {
    submitting.value = false
  }
}

async function removeComment(item) {
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？', '删除评论', { type: 'warning' })
  } catch (e) {
    return
  }
  const res = await deleteComment(item.commentId)
  if (res.code !== 200) return
  article.value.commentCount = Math.max((article.value.commentCount || 1) - 1, 0)
  await loadComments()
  ElMessage.success('评论已删除')
}

async function handleExport() {
  if (!article.value) return
  const res = await exportArticlePdf(article.value.articleId)
  if (res.code !== 200 || !res.data) return
  const ok = downloadBase64File(res.data.contentBase64, res.data.fileName, res.data.contentType)
  if (ok) ElMessage.success('PDF 已开始下载')
}

/**
 * 阅读原文改为原生 <a> 链接：跳转由浏览器直接完成，
 * 既不会被弹窗拦截，也不会因为埋点接口失败而打不开原站。
 */
function onSourceOpen() {
  if (!article.value) return
  recordSourceClick(article.value.articleId).catch(() => {})
}

/** 原文链接缺失时的兜底：带着标题去站外搜索 */
function goSourceSearch() {
  const keyword = article.value ? article.value.title : ''
  router.push({ path: '/search', query: keyword ? { keyword } : {} })
}

function goEdit() {
  if (!article.value) return
  router.push(`/editor/${article.value.articleId}`)
}

function goLogin() {
  router.push({ path: '/login', query: { redirect: route.fullPath } })
}

let dwellStart = 0

function flushDwell() {
  if (!dwellStart) return
  const seconds = Math.floor((Date.now() - dwellStart) / 1000)
  dwellStart = Date.now()
  if (seconds < 3 || !article.value || !isLoggedIn()) return
  if (Number(article.value.status) !== 1 || Number(article.value.visibility) !== 1) return
  recordDwell(article.value.articleId, Math.min(seconds, 7200))
}

function handleVisibility() {
  if (document.visibilityState === 'hidden') {
    flushDwell()
  } else {
    dwellStart = Date.now()
  }
}

watch(
  () => route.params.id,
  () => {
    flushDwell()
    commentQuery.pageNum = 1
    article.value = null
    loadDetail().then(loadComments)
    dwellStart = Date.now()
  }
)

onMounted(() => {
  dwellStart = Date.now()
  document.addEventListener('visibilitychange', handleVisibility)
  loadDetail().then(loadComments)
  loadSources()
})

onBeforeUnmount(() => {
  flushDwell()
  document.removeEventListener('visibilitychange', handleVisibility)
})
</script>

<style scoped>
.detail-wrap {
  max-width: 920px;
  margin: 0 auto;
}

.tag-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.category {
  font-size: 12px;
  color: var(--brand);
  background: #eff5ff;
  padding: 3px 9px;
  border-radius: 4px;
}

.difficulty,
.external {
  font-size: 12px;
  color: var(--muted);
  border: 1px solid var(--line);
  padding: 3px 9px;
  border-radius: 4px;
}

.external {
  color: var(--teal);
  background: #f0faf8;
  border-color: #cce7e2;
}

.extend-box {
  margin-top: 22px;
  padding: 18px 20px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: #f8fafc;
}

.extend-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 6px;
}

.extend-desc {
  font-size: 13px;
  color: var(--muted);
  margin: 0 0 14px;
  line-height: 1.7;
}

.extend-sources {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.extend-sources a {
  font-size: 13px;
  color: var(--brand);
  background: #fff;
  border: 1px solid var(--line);
  padding: 6px 14px;
  border-radius: 999px;
  text-decoration: none;
  transition: all 0.15s ease;
}

.extend-sources a:hover {
  border-color: var(--brand);
  background: #eef2ff;
}

.article-title {
  font-size: 26px;
  line-height: 1.45;
  margin: 16px 0 12px;
  color: #111827;
}

.article-meta {
  display: flex;
  gap: 18px;
  flex-wrap: wrap;
  color: var(--muted);
  font-size: 13px;
}

.action-bar {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid var(--line);
}

.article-head {
  margin-bottom: 16px;
}

.article-body {
  margin-bottom: 16px;
  padding: 28px 32px;
}

.external-box h2 {
  font-size: 17px;
  margin: 0 0 10px;
}

.external-box p {
  color: #4b5563;
  line-height: 1.8;
}

.content-note {
  margin: 14px 0 0;
  padding: 14px 16px;
  border-radius: 10px;
  background: #fff;
  border: 1px solid rgba(59, 130, 246, 0.14);
}

.note-title {
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.04em;
  color: var(--brand);
  margin-bottom: 8px;
}

.note-list {
  margin: 0;
  padding-left: 18px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.note-list li {
  font-size: 13.5px;
  line-height: 1.75;
  color: #374151;
}

.source-action {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 16px;
}

.source-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 9px 20px;
  border-radius: 8px;
  background: var(--brand);
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.source-link:hover {
  transform: translateY(-1px);
  box-shadow: 0 8px 18px rgba(59, 130, 246, 0.25);
}

.source-hint {
  font-size: 12px;
  color: var(--muted);
}

.author-tip {
  margin-top: 24px;
}

.reject-reason {
  margin: 10px 0 0;
  color: #b42318;
  font-size: 13px;
}

.comment-section {
  padding: 24px 28px;
}

.comment-head h2 {
  font-size: 17px;
  margin: 0 0 14px;
}

.comment-form-foot {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}

.login-tip {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 12px 0 16px;
  color: var(--muted);
  font-size: 13px;
}

.comment-list {
  min-height: 60px;
}

.comment-item {
  padding: 14px 0;
  border-top: 1px solid #f0f2f5;
}

.comment-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
}

.comment-user {
  color: var(--brand);
  font-weight: 600;
}

.comment-content {
  margin: 7px 0 0;
  font-size: 14px;
  line-height: 1.75;
  color: #374151;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

@media (max-width: 720px) {
  .article-body,
  .comment-section {
    padding: 18px;
  }

  .article-title {
    font-size: 21px;
  }
}

.detail-wrap { min-height: 420px; }
.article-head {
  position: relative;
  padding: 30px 32px;
  overflow: hidden;
}
.article-head::before {
  content: '';
  position: absolute;
  inset: 0 0 auto;
  height: 3px;
  background: var(--brand-gradient);
  opacity: 0.78;
}
.category,
.difficulty,
.external { border-radius: 999px; }
.category { background: rgba(59, 130, 246, 0.09); }
.article-title {
  font-size: clamp(25px, 3.2vw, 34px);
  letter-spacing: -0.035em;
  color: var(--ink);
}
.article-meta { gap: 0; align-items: center; }
.article-meta span + span::before { content: '·'; margin: 0 10px; color: #c0c7d1; }
.action-bar {
  padding: 14px;
  border: 1px solid rgba(148, 163, 184, 0.14);
  border-radius: 12px;
  background: rgba(248, 250, 252, 0.62);
}
.action-bar .el-button { margin-left: 0; }
.article-body {
  background: var(--glass-bg-strong);
  box-shadow: 0 14px 40px rgba(51, 65, 85, 0.07), inset 0 1px 0 #fff;
}
.external-box {
  padding: 20px;
  border-radius: 14px;
  background: linear-gradient(135deg, rgba(239, 246, 255, 0.82), rgba(240, 253, 250, 0.68));
  border: 1px solid rgba(59, 130, 246, 0.1);
}
.comment-form {
  padding: 16px;
  border-radius: 12px;
  background: rgba(248, 250, 252, 0.66);
  border: 1px solid rgba(148, 163, 184, 0.14);
}
.comment-item { border-color: rgba(148, 163, 184, 0.15); }
.comment-item:first-child { border-top: none; }

@media (max-width: 720px) {
  .article-head { padding: 24px 18px 18px; }
  .article-meta span + span::before { margin: 0 7px; }
  .action-bar { padding: 10px; gap: 8px; }
}
</style>
