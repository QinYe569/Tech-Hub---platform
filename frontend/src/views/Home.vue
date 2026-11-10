<template>
  <div>
    <AppHeader />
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
            <ArticleCard v-for="item in list" :key="item.articleId" :article="item" />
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
                <span class="keyword-count">{{ item.searchCount }}</span>
              </button>
            </div>
            <p v-else class="muted small">暂无热门搜索数据</p>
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
import AppHeader from '../components/AppHeader.vue'
import ArticleCard from '../components/ArticleCard.vue'
import { getHotKeywords, getRecommend } from '../api/article'
import { CATEGORIES, DIFFICULTIES } from '../constants'
import { isLoggedIn } from '../utils/auth'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const personalized = ref(false)
const hotKeywords = ref([])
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
})
</script>

<style scoped>
.hero {
  display: grid;
  grid-template-columns: 1fr 240px;
  gap: 24px;
  padding: 36px;
  margin-bottom: 18px;
  border-radius: 16px;
  background:
    linear-gradient(120deg, rgba(31, 111, 235, 0.1), rgba(15, 118, 110, 0.06)),
    #fff;
  border: 1px solid #dbe5f5;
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
</style>
