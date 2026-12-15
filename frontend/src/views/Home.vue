<template>
  <div>
    <main class="page-container">
      <section class="hero">
        <div class="hero-copy">
          <p class="eyebrow">一站式技术知识聚合</p>
          <h1>找到适合你当前水平的技术内容</h1>
          <p class="hero-desc">
            聚合优质技术资源，结合你的浏览、搜索与收藏行为推荐文章，也支持发布自己的原创笔记。
          </p>
          <div class="hero-search">
            <el-input
              v-model="heroKeyword"
              size="large"
              placeholder="搜索 SpringBoot、Vue3、MySQL 索引……"
              clearable
              @keyup.enter="goSearch"
            >
              <template #append>
                <el-button @click="goSearch">搜索</el-button>
              </template>
            </el-input>
          </div>
        </div>
        <div class="hero-side">
          <div class="hero-stat">
            <strong>{{ total }}</strong>
            <span>篇可读内容</span>
          </div>
          <div class="hero-stat">
            <strong>{{ hotKeywords.length }}</strong>
            <span>个热门搜索词</span>
          </div>
        </div>
      </section>

      <section class="filter-bar panel">
        <div class="filter-left">
          <span class="filter-label">技术分类</span>
          <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 150px" @change="reload">
            <el-option v-for="item in CATEGORIES" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
          <span class="filter-label">学习难度</span>
          <el-select v-model="query.difficulty" placeholder="全部难度" clearable style="width: 130px" @change="reload">
            <el-option v-for="item in DIFFICULTIES" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
          <el-button text type="primary" @click="resetFilter">重置</el-button>
        </div>
        <el-tag v-if="personalized" type="success" effect="light">已按你的兴趣排序</el-tag>
        <el-tag v-else type="info" effect="light">游客展示平台精选</el-tag>
      </section>

      <div class="content-layout">
        <section class="list-area">
          <div class="section-head">
            <h2>{{ personalized ? '为你推荐' : '精选内容' }}</h2>
            <span class="muted">共 {{ total }} 篇</span>
          </div>

          <div v-loading="loading" class="card-grid">
            <ArticleCard
              v-for="(item, index) in list"
              :key="item.articleId"
              :article="item"
              class="reveal-item"
              :style="{ '--stagger': Math.min(index, 7) }"
            />
          </div>

          <div v-if="!loading && list.length === 0" class="empty-box">
            <p>当前筛选条件下还没有内容</p>
            <el-button text type="primary" @click="resetFilter">清除筛选条件</el-button>
          </div>

          <div v-if="total > query.pageSize" class="pager">
            <el-pagination
              v-model:current-page="query.pageNum"
              :page-size="query.pageSize"
              :total="total"
              layout="prev, pager, next"
              background
              @current-change="loadList"
            />
          </div>
        </section>

        <aside class="side-area">
          <div class="panel side-panel">
            <div class="side-title">热门搜索</div>
            <div v-if="hotKeywords.length" class="keyword-list">
              <button
                v-for="(item, index) in hotKeywords"
                :key="item.keyword"
                class="keyword-item"
                type="button"
                @click="searchKeyword(item.keyword)"
              >
                <span class="keyword-rank" :class="{ top: index < 3 }">{{ index + 1 }}</span>
                <span class="keyword-text">{{ item.keyword }}</span>
                <span class="keyword-count">{{ item.hitCount || item.count }}</span>
                <span class="keyword-arrow" aria-hidden="true">→</span>
              </button>
            </div>
            <p v-else class="muted small">暂无热门搜索数据</p>
          </div>

          <div class="panel side-panel">
            <div class="side-title">热门内容榜</div>
            <div v-if="hotArticles.length" class="hot-list">
              <router-link
                v-for="(item, index) in hotArticles"
                :key="item.articleId"
                :to="`/article/${item.articleId}`"
                class="hot-item"
              >
                <span class="hot-rank" :class="{ top: index < 3 }">{{ index + 1 }}</span>
                <span class="hot-main">
                  <span class="hot-title">{{ item.title }}</span>
                  <span class="hot-meta">浏览 {{ item.viewCount || 0 }} · 赞 {{ item.likeCount || 0 }}</span>
                </span>
              </router-link>
            </div>
            <p v-else class="muted small">暂无热门内容</p>
          </div>

          <div class="panel side-panel">
            <div class="side-title">开始创作</div>
            <p class="side-desc">把你的学习笔记发布出来，审核通过后即可被其他同学看到。</p>
            <el-button type="primary" class="side-btn" @click="goCreate">写一篇文章</el-button>
            <el-button class="side-btn" @click="goPersonal">进入个人中心</el-button>
          </div>
        </aside>
      </div>
    </main>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import ArticleCard from '../components/ArticleCard.vue'
import { getHotArticles, getHotKeywords, getRecommend } from '../api/article'
import { CATEGORIES, DIFFICULTIES } from '../constants'
import { isLoggedIn } from '../utils/auth'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const personalized = ref(false)
const hotKeywords = ref([])
const hotArticles = ref([])
const heroKeyword = ref('')

const query = reactive({
  pageNum: 1,
  pageSize: 12,
  categoryId: undefined,
  difficulty: undefined
})

async function loadList() {
  loading.value = true
  try {
    const res = await getRecommend({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      categoryId: query.categoryId,
      difficulty: query.difficulty
    })
    if (res.code !== 200 || !res.data) return
    list.value = res.data.list || []
    total.value = res.data.total || 0
    personalized.value = Boolean(res.data.personalized) && isLoggedIn()
  } finally {
    loading.value = false
  }
}

async function loadHot() {
  const res = await getHotKeywords(10)
  if (res.code === 200 && res.data) {
    hotKeywords.value = res.data.list || []
  }
}

async function loadHotArticles() {
  const res = await getHotArticles(8)
  if (res.code === 200 && Array.isArray(res.data)) {
    hotArticles.value = res.data
  }
}

function reload() {
  query.pageNum = 1
  loadList()
}

function resetFilter() {
  query.categoryId = undefined
  query.difficulty = undefined
  query.pageNum = 1
  loadList()
}

function goSearch() {
  const value = heroKeyword.value.trim()
  router.push({ path: '/search', query: value ? { keyword: value } : {} })
}

function searchKeyword(keyword) {
  router.push({ path: '/search', query: { keyword } })
}

function goCreate() {
  if (!isLoggedIn()) {
    router.push({ path: '/login', query: { redirect: '/editor' } })
    return
  }
  router.push('/editor')
}

function goPersonal() {
  if (!isLoggedIn()) {
    router.push({ path: '/login', query: { redirect: '/personal' } })
    return
  }
  router.push('/personal')
}

onMounted(() => {
  loadList()
  loadHot()
  loadHotArticles()
})
</script>

<style scoped>
.hero {
  position: relative;
  isolation: isolate;
  display: grid;
  grid-template-columns: 1fr 240px;
  gap: 28px;
  padding: 42px;
  margin-bottom: 20px;
  border-radius: 22px;
  background:
    linear-gradient(120deg, rgba(255, 255, 255, 0.86), rgba(244, 239, 255, 0.66)),
    var(--glass-bg);
  border: 1px solid rgba(255, 255, 255, 0.86);
  box-shadow: 0 20px 55px rgba(79, 70, 229, 0.09), inset 0 1px 0 #fff;
  overflow: hidden;
  animation: fadeInUp 0.34s var(--ease-out) both;
}

.hero::before,
.hero::after {
  content: '';
  position: absolute;
  z-index: -1;
  width: 280px;
  height: 280px;
  border-radius: 50%;
  filter: blur(8px);
  pointer-events: none;
  animation: heroFloat 9s ease-in-out infinite alternate;
}

.hero::before {
  top: -150px;
  right: 12%;
  background: radial-gradient(circle, rgba(59, 130, 246, 0.2), transparent 68%);
}

.hero::after {
  right: -100px;
  bottom: -170px;
  background: radial-gradient(circle, rgba(139, 92, 246, 0.2), transparent 68%);
  animation-delay: -4s;
}

.eyebrow {
  font-size: 12px;
  letter-spacing: 1px;
  color: var(--brand);
  margin: 0 0 10px;
  font-weight: 600;
}

.hero h1 {
  font-size: 30px;
  line-height: 1.35;
  margin: 0 0 12px;
  color: #111827;
}

.hero-desc {
  font-size: 14px;
  line-height: 1.8;
  color: var(--muted);
  margin: 0 0 22px;
  max-width: 640px;
}

.hero-search {
  max-width: 620px;
}

.hero-side {
  display: flex;
  flex-direction: column;
  gap: 12px;
  justify-content: center;
}

.hero-stat {
  background: rgba(255, 255, 255, 0.75);
  border: 1px solid #dbe5f5;
  border-radius: 10px;
  padding: 14px 16px;
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.hero-stat strong {
  font-size: 24px;
  color: var(--brand);
}

.hero-stat span {
  font-size: 12px;
  color: var(--muted);
}

.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 18px;
  margin-bottom: 22px;
}

.filter-left {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.filter-label {
  font-size: 13px;
  color: var(--muted);
}

.content-layout {
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: 20px;
}

.section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 14px;
}

.section-head h2 {
  font-size: 18px;
  margin: 0;
}

.side-area {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.side-panel {
  padding: 18px;
}

.side-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 12px;
}

.keyword-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.keyword-item {
  display: flex;
  align-items: center;
  gap: 8px;
  border: none;
  background: transparent;
  padding: 6px 4px;
  border-radius: 6px;
  cursor: pointer;
  text-align: left;
}

.keyword-item:hover {
  background: #f3f7ff;
}

.keyword-rank {
  width: 18px;
  font-size: 12px;
  color: #9ca3af;
  text-align: center;
}

.keyword-rank.top {
  color: var(--brand);
  font-weight: 700;
}

.hot-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.hot-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 6px 4px;
  border-radius: 6px;
  text-decoration: none;
  color: inherit;
}

.hot-item:hover {
  background: #f3f7ff;
  transform: translateX(3px);
}

.hot-rank {
  width: 18px;
  flex: none;
  font-size: 12px;
  line-height: 20px;
  color: #9ca3af;
  text-align: center;
}

.hot-rank.top {
  color: var(--brand);
  font-weight: 700;
}

.hot-main {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.hot-title {
  font-size: 13px;
  color: var(--ink);
  line-height: 20px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.hot-meta {
  font-size: 11px;
  color: #9ca3af;
}

.keyword-text {
  flex: 1;
  font-size: 13px;
  color: var(--ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.keyword-count {
  font-size: 12px;
  color: #9ca3af;
}

.side-desc {
  font-size: 13px;
  line-height: 1.7;
  color: var(--muted);
  margin: 0 0 14px;
}

.side-btn {
  width: 100%;
  margin: 0 0 8px;
}

.small {
  font-size: 12px;
}

@media (max-width: 960px) {
  .hero {
    grid-template-columns: 1fr;
    padding: 24px;
  }

  .hero-side {
    flex-direction: row;
  }

  .content-layout {
    grid-template-columns: 1fr;
  }
}

@keyframes heroFloat {
  from { transform: translate3d(0, 0, 0) scale(1); }
  to { transform: translate3d(12px, 14px, 0) scale(1.06); }
}

.eyebrow {
  display: inline-flex;
  padding: 4px 10px;
  border: 1px solid rgba(59, 130, 246, 0.12);
  border-radius: 999px;
  background: rgba(239, 246, 255, 0.72);
  color: var(--brand-dark);
  letter-spacing: 1.5px;
}

.hero h1 {
  max-width: 700px;
  font-size: clamp(28px, 3vw, 40px);
  letter-spacing: -0.035em;
  background: linear-gradient(120deg, #172033 20%, #4054c7 72%, #7c3aed);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.hero-search :deep(.el-input__wrapper) { background: rgba(255, 255, 255, 0.88); }
.hero-search :deep(.el-input-group__append) {
  padding: 0 22px;
  border: none;
  background: var(--brand-gradient);
  color: #fff;
  box-shadow: 0 6px 18px rgba(79, 70, 229, 0.18);
}
.hero-search :deep(.el-input-group__append .el-button) { color: #fff; }

.hero-stat {
  background: rgba(255, 255, 255, 0.58);
  border: 1px solid rgba(255, 255, 255, 0.82);
  border-radius: 14px;
  box-shadow: inset 0 1px 0 #fff;
  transition: transform 0.25s var(--ease-out), background-color 0.25s ease;
}
.hero-stat:hover { transform: translateY(-2px); background: rgba(255, 255, 255, 0.82); }
.hero-stat strong {
  font-variant-numeric: tabular-nums;
  background: var(--brand-gradient);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.filter-bar {
  animation: fadeInUp 0.32s 0.04s var(--ease-out) both;
  background: rgba(255, 255, 255, 0.62);
}
.section-head { padding: 0 4px; }
.section-head h2 { font-size: 20px; letter-spacing: -0.02em; }
.side-panel { background: rgba(255, 255, 255, 0.64); }
.side-title { color: var(--ink); font-size: 16px; }

.keyword-item {
  width: 100%;
  padding: 8px;
  transition: transform 0.2s var(--ease-out), background-color 0.2s ease;
}
.keyword-item:hover { background: rgba(239, 246, 255, 0.88); transform: translateX(3px); }
.keyword-rank.top { color: var(--brand-dark); }
.keyword-arrow {
  color: var(--brand);
  opacity: 0;
  transform: translateX(-4px);
  transition: opacity 0.2s ease, transform 0.2s var(--ease-out);
}
.keyword-item:hover .keyword-arrow { opacity: 1; transform: translateX(0); }
.side-btn + .side-btn { margin-left: 0; }

@media (max-width: 1100px) {
  .content-layout { grid-template-columns: minmax(0, 1fr) 250px; }
  .hero { padding: 34px; }
}

@media (max-width: 960px) {
  .content-layout { grid-template-columns: minmax(0, 1fr); }
  .side-area { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); }
}

@media (max-width: 720px) {
  .hero { padding: 26px 20px; border-radius: 18px; gap: 22px; }
  .hero h1 { font-size: 27px; }
  .hero-side { gap: 10px; }
  .hero-stat { flex: 1; flex-direction: column; gap: 0; padding: 12px; }
  .filter-bar { flex-direction: column; align-items: stretch; padding: 14px; }
  .side-area { display: flex; }
  .section-head h2 { font-size: 18px; }
}
</style>
