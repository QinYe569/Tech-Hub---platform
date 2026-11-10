<template>
  <div v-if="article" class="article-detail">
    <el-card class="content-card">
      <h1 class="title">{{ article.title }}</h1>

      <div class="meta">
        <el-tag size="small" :type="article.contentType === 1 ? 'success' : 'warning'">
          {{ article.contentType === 1 ? '站内原创' : '外部聚合' }}
        </el-tag>
        <el-tag v-if="article.categoryId" size="small" type="info">{{ getCategoryName(article.categoryId) }}</el-tag>
        <el-tag v-if="article.difficulty" size="small" :type="diffType(article.difficulty)">{{ diffLabel(article.difficulty) }}</el-tag>
        <span class="author" v-if="article.contentType === 2 && article.sourceAuthor">作者：{{ article.sourceAuthor }}</span>
        <span class="time">发布于 {{ formatTime(article.createTime) }}</span>
        <span class="views"><el-icon><View /></el-icon> {{ article.viewCount }}</span>
      </div>

      <div v-if="article.summary" class="summary">
        <strong>摘要：</strong>{{ article.summary }}
      </div>

      <!-- 外部聚合资源：显示跳转按钮 -->
      <div v-if="article.contentType === 2 && article.resourceMode === 2" class="aggregate-box">
        <el-alert type="info" :closable="false">
          <template #title>
            这是一篇外部聚合资源，完整内容请访问原文链接：
            <a :href="article.sourceUrl" target="_blank" style="color: #409eff;">{{ article.sourceUrl }}</a>
          </template>
        </el-alert>
        <el-button type="primary" @click="openSource">
          <el-icon><Link /></el-icon> 前往原文阅读
        </el-button>
      </div>

      <!-- 全文内容 -->
      <div v-else class="article-body" v-html="article.content" />

      <div class="actions" v-if="article.contentType === 1">
        <el-button @click="toggleCollect" :type="interaction.collected ? 'primary' : 'default'">
          <el-icon><Collection /></el-icon> {{ interaction.collected ? '已收藏' : '收藏' }}
        </el-button>
        <el-button @click="toggleLike" :type="interaction.liked ? 'danger' : 'default'">
          <el-icon><Star /></el-icon> {{ interaction.liked ? '已点赞' : '点赞' }} ({{ article.likeCount }})
        </el-button>
        <el-button type="success" @click="exportPdf">
          <el-icon><Download /></el-icon> 导出 PDF
        </el-button>
      </div>
    </el-card>

    <!-- 评论 -->
    <el-card class="comment-card">
      <template #header><strong>💬 评论 ({{ comments.length }})</strong></template>
      <div v-if="userStore.token" class="comment-input">
        <el-input v-model="commentText" type="textarea" :rows="3" placeholder="写下你的评论..." maxlength="500" show-word-limit />
        <div style="text-align: right; margin-top: 8px;">
          <el-button type="primary" @click="submitComment">发表评论</el-button>
        </div>
      </div>
      <div v-else class="comment-input">
        <el-alert type="info" :closable="false" show-icon>
          <template #title><router-link to="/login">登录</router-link>后可发表评论</template>
        </el-alert>
      </div>

      <div class="comment-list" v-if="comments.length">
        <div v-for="c in comments" :key="c.commentId" class="comment-item">
          <el-avatar :size="32">{{ c.nickname?.[0] || c.username?.[0] || 'U' }}</el-avatar>
          <div class="comment-body">
            <div class="comment-meta">
              <strong>{{ c.nickname || c.username }}</strong>
              <span class="comment-time">{{ formatTime(c.createTime) }}</span>
            </div>
            <p class="comment-text">{{ c.content }}</p>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无评论" :image-size="80" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { publicApi, interactionApi } from '../api'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()
const article = ref(null)
const categories = ref([])
const comments = ref([])
const commentText = ref('')
const interaction = reactive({ collected: false, liked: false })

async function load() {
  article.value = await publicApi.detail(route.params.id)
  categories.value = await publicApi.categories()
  comments.value = await interactionApi.comments(route.params.id)
  if (userStore.token) {
    const s = await interactionApi.status(route.params.id)
    interaction.collected = s.collected
    interaction.liked = s.liked
  }
}

function getCategoryName(id) {
  const c = categories.value.find(c => c.categoryId === id)
  return c ? c.categoryName : '-'
}
function diffLabel(d) { return { 1: '入门', 2: '进阶', 3: '高阶' }[d] || '' }
function diffType(d) { return { 1: 'success', 2: 'warning', 3: 'danger' }[d] || 'info' }
function formatTime(t) { return t ? t.substring(0, 16).replace('T', ' ') : '' }

function openSource() { window.open(article.value.sourceUrl, '_blank') }

async function toggleCollect() {
  if (!userStore.token) { ElMessage.warning('请先登录'); return }
  const r = await interactionApi.toggleCollect(article.value.articleId)
  interaction.collected = r.collected
  article.value.collectCount = (article.value.collectCount || 0) + (r.collected ? 1 : -1)
  ElMessage.success(r.collected ? '已收藏' : '已取消收藏')
}
async function toggleLike() {
  if (!userStore.token) { ElMessage.warning('请先登录'); return }
  const r = await interactionApi.toggleLike(article.value.articleId)
  interaction.liked = r.liked
  article.value.likeCount = (article.value.likeCount || 0) + (r.liked ? 1 : -1)
  ElMessage.success(r.liked ? '已点赞' : '已取消点赞')
}
function exportPdf() {
  const url = `http://localhost:8080/api/article/${article.value.articleId}/pdf`
  const token = localStorage.getItem('token')
  const link = document.createElement('a')
  link.href = url + (token ? '?token=' + token : '')
  link.setAttribute('download', '')
  // 直接创建带 header 的 fetch 方式太麻烦，这里使用 axios 方式
  import('axios').then(async ({ default: axios }) => {
    const res = await axios.get(url, {
      responseType: 'blob',
      headers: token ? { Authorization: 'Bearer ' + token } : {}
    })
    const blob = new Blob([res.data], { type: 'application/pdf' })
    const a = document.createElement('a')
    a.href = URL.createObjectURL(blob)
    a.download = article.value.title + '.pdf'
    a.click()
  })
}

async function submitComment() {
  if (!commentText.value.trim()) { ElMessage.warning('评论内容不能为空'); return }
  await interactionApi.addComment({ articleId: article.value.articleId, content: commentText.value.trim() })
  commentText.value = ''
  comments.value = await interactionApi.comments(article.value.articleId)
  ElMessage.success('评论成功')
}

onMounted(load)
</script>

<style scoped>
.content-card { margin-bottom: 16px; animation: fadeInUp 0.5s ease-out both; }
.title {
  font-size: 28px; margin: 0 0 16px 0; line-height: 1.4;
  color: var(--text-primary); font-weight: 700;
}
.meta {
  display: flex; gap: 12px; align-items: center; flex-wrap: wrap;
  margin-bottom: 18px; font-size: 13px; color: var(--text-muted);
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border);
}
.summary {
  background: linear-gradient(135deg, rgba(59,130,246,0.05), rgba(139,92,246,0.05));
  padding: 14px 18px; border-radius: var(--radius-md);
  margin: 16px 0; color: var(--text-regular);
  font-size: 14px; line-height: 1.7;
  border-left: 3px solid var(--primary);
}
.aggregate-box {
  margin: 16px 0;
  padding: 20px;
  border-radius: var(--radius-md);
  background: #f8fafc;
  text-align: center;
  border: 1px dashed var(--border-strong);
}
.aggregate-box .el-button { margin-top: 14px; }
.article-body {
  font-size: 15px; line-height: 1.95; color: var(--text-primary);
}
.article-body :deep(h1) { font-size: 24px; margin: 28px 0 14px 0; font-weight: 700; }
.article-body :deep(h2) { font-size: 20px; margin: 24px 0 12px 0; font-weight: 700; padding-bottom: 8px; border-bottom: 1px solid var(--border); }
.article-body :deep(h3) { font-size: 17px; margin: 20px 0 10px 0; font-weight: 600; color: var(--text-primary); }
.article-body :deep(p) { margin-bottom: 14px; }
.article-body :deep(pre) {
  background: #0f172a; color: #e2e8f0;
  padding: 16px 18px; border-radius: var(--radius-md);
  overflow-x: auto; font-size: 13px; line-height: 1.6;
  margin: 14px 0;
}
.article-body :deep(code) {
  background: rgba(59,130,246,0.1); color: #2563eb;
  padding: 2px 7px; border-radius: 4px; font-size: 13px;
  font-family: 'JetBrains Mono', Consolas, monospace;
}
.article-body :deep(pre code) {
  background: transparent; color: inherit; padding: 0;
}
.article-body :deep(img) { max-width: 100%; border-radius: var(--radius-sm); margin: 8px 0; }
.article-body :deep(blockquote) {
  border-left: 4px solid var(--primary);
  background: var(--bg-muted);
  padding: 10px 16px; margin: 14px 0;
  color: var(--text-secondary); border-radius: 0 var(--radius-sm) var(--radius-sm) 0;
}
.article-body :deep(ul), .article-body :deep(ol) { padding-left: 22px; margin-bottom: 14px; }
.article-body :deep(li) { margin-bottom: 6px; }

.actions {
  display: flex; gap: 12px; margin-top: 28px;
  padding-top: 20px; border-top: 1px solid var(--border);
}
.actions .el-button { transition: all 0.2s; }
.actions .el-button:hover { transform: translateY(-1px); }

.comment-input { margin-bottom: 20px; }
.comment-item {
  display: flex; gap: 12px; padding: 16px 0;
  border-bottom: 1px solid #f4f6fa;
}
.comment-body { flex: 1; }
.comment-meta { font-size: 13px; margin-bottom: 6px; }
.comment-meta .comment-time { color: var(--text-muted); margin-left: 10px; font-size: 12px; }
.comment-text { color: var(--text-regular); margin: 0; font-size: 14px; line-height: 1.7; }
</style>
