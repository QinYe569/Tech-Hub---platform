<template>
  <div>
    <main class="page-container">
      <div class="search-head panel">
        <h1 class="page-title">搜索技术内容</h1>
        <p class="page-subtitle">支持标题、摘要与正文检索，可组合技术分类与学习难度筛选</p>

        <div class="search-box">
          <el-input
            v-model="keyword"
            size="large"
            placeholder="输入关键词，例如 JWT、索引优化、Vue3"
            clearable
            @keyup.enter="handleSearch"
            @focus="historyVisible = true"
            @blur="hideHistory"
          >
            <template #append>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>

          <div v-if="historyVisible && searchHistory.length" class="history-panel">
            <div class="history-head">
              <span>搜索历史</span>
              <button type="button" class="history-clear" @mousedown.prevent @click="clearHistory">清空</button>
            </div>
            <div class="history-tags">
              <button
                v-for="item in searchHistory"
                :key="item"
                type="button"
                class="history-tag"
                @mousedown.prevent="applyHistory(item)"
              >
                {{ item }}
              </button>
            </div>
          </div>
        </div>

        <div class="filter-row">
          <el-select v-model="filters.categoryId" placeholder="全部分类" clearable style="width: 150px" @change="reload">
            <el-option v-for="item in CATEGORIES" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
          <el-select v-model="filters.difficulty" placeholder="全部难度" clearable style="width: 130px" @change="reload">
            <el-option v-for="item in DIFFICULTIES" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
          <el-radio-group v-model="filters.sort" @change="reload">
            <el-radio-button v-for="item in SORT_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-radio-group>
        </div>
      </div>

      <div class="result-head">
        <h2>{{ hasKeyword ? `“${activeKeyword}” 的搜索结果` : '全部内容' }}</h2>
        <span class="result-count">共 {{ total }} 条</span>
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
        <h3>平台尚未收录相关内容</h3>
        <p>可以在下方直接跳转到技术社区，用同一关键词继续检索原站内容</p>
      </div>

      <div v-if="hasKeyword && externalSources.length" class="external-search panel">
        <div class="external-head">
          <h3>站外搜索：到原文站点继续找</h3>
          <p>平台只保留标题、摘要与原文链接，未收录的知识可直接到下列站点检索，完整内容仍在原站阅读。</p>
        </div>
        <div class="external-links">
          <a
            v-for="item in externalSources"
            :key="item.sourceId"
            class="external-link"
            :href="item.searchUrl"
            target="_blank"
            rel="noopener noreferrer"
          >
            <span class="ext-name">{{ item.sourceName }}</span>
            <span class="ext-domain">{{ item.sourceDomain }}</span>
          </a>
        </div>
      </div>

      <div v-if="total > filters.pageSize" class="pager">
        <el-pagination
          v-model:current-page="filters.pageNum"
          :page-size="filters.pageSize"
          :total="total"
          layout="prev, pager, next"
          background
          @current-change="loadList"
        />
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ArticleCard from '../components/ArticleCard.vue'
import { searchArticles } from '../api/article'
import { publicApi } from '../api/index'
import { CATEGORIES, DIFFICULTIES, SORT_OPTIONS } from '../constants'

const route = useRoute()
const router = useRouter()
const keyword = ref('')
const activeKeyword = ref('')
const loading = ref(false)
const list = ref([])
const total = ref(0)
const externalSources = ref([])

const filters = reactive({
  pageNum: 1,
  pageSize: 12,
  categoryId: undefined,
  difficulty: undefined,
  sort: 'latest'
})

const hasKeyword = computed(() => Boolean(activeKeyword.value))

/** 搜索历史：本地保存最近 8 条，二次聚焦搜索框时展示 */
const HISTORY_KEY = 'techshare_search_history'
const HISTORY_MAX = 8
const searchHistory = ref(readHistory())
const historyVisible = ref(false)

function readHistory() {
  try {
    const raw = JSON.parse(localStorage.getItem(HISTORY_KEY) || '[]')
    return Array.isArray(raw) ? raw.filter((item) => typeof item === 'string').slice(0, HISTORY_MAX) : []
  } catch (e) {
    return []
  }
}

function rememberKeyword(value) {
  const word = value.trim()
  if (!word) return
  const next = [word, ...searchHistory.value.filter((item) => item !== word)].slice(0, HISTORY_MAX)
  searchHistory.value = next
  localStorage.setItem(HISTORY_KEY, JSON.stringify(next))
}

function hideHistory() {
  // 延迟收起，避免点击历史项时先触发 blur 导致点不到
  window.setTimeout(() => {
    historyVisible.value = false
  }, 120)
}

function applyHistory(word) {
  keyword.value = word
  historyVisible.value = false
  router.push({ path: '/search', query: { keyword: word } })
}

function clearHistory() {
  searchHistory.value = []
  localStorage.removeItem(HISTORY_KEY)
  historyVisible.value = false
}

function syncKeyword() {
  const value = typeof route.query.keyword === 'string' ? route.query.keyword : ''
  keyword.value = value
}

async function loadList() {
  if (!activeKeyword.value.trim()) {
    list.value = []
    total.value = 0
    externalSources.value = []
    return
  }
  loading.value = true
  try {
    await loadExternal()
    const res = await searchArticles({
      keyword: activeKeyword.value.trim(),
      categoryId: filters.categoryId,
      difficulty: filters.difficulty,
      sort: filters.sort,
      pageNum: filters.pageNum,
      pageSize: filters.pageSize
    })
    if (res.code !== 200 || !res.data) return
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function loadExternal() {
  const kw = activeKeyword.value.trim()
  if (!kw) {
    externalSources.value = []
    return
  }
  try {
    const data = await publicApi.sourceSearch(kw)
    externalSources.value = (data && data.list) || []
  } catch (e) {
    externalSources.value = []
  }
}

function handleSearch() {
  const value = keyword.value.trim()
  if (!value) {
    router.push('/search')
    return
  }
  rememberKeyword(value)
  historyVisible.value = false
  router.push({ path: '/search', query: { keyword: value } })
}

function reload() {
  filters.pageNum = 1
  loadList()
}

watch(
  () => route.query.keyword,
  () => {
    syncKeyword()
    activeKeyword.value = keyword.value
    filters.pageNum = 1
    loadList()
  }
)

onMounted(() => {
  syncKeyword()
  activeKeyword.value = keyword.value
  loadList()
})
</script>

<style scoped>
.search-head {
  position: relative;
  padding: 32px;
  margin-bottom: 24px;
  overflow: hidden;
  animation: fadeInUp 0.32s var(--ease-out) both;
}

.search-head::after {
  content: '';
  position: absolute;
  width: 240px;
  height: 240px;
  top: -150px;
  right: -60px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(99, 102, 241, 0.14), transparent 68%);
  pointer-events: none;
}

.search-head > * { position: relative; z-index: 1; }

.search-box {
  max-width: 720px;
  margin-bottom: 16px;
  position: relative;
}

.history-panel {
  position: absolute;
  z-index: 20;
  left: 0;
  right: 0;
  top: calc(100% + 6px);
  padding: 12px 14px 14px;
  border-radius: 12px;
  background: #fff;
  border: 1px solid rgba(148, 163, 184, 0.22);
  box-shadow: 0 14px 34px rgba(15, 23, 42, 0.12);
}

.history-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: var(--muted);
  margin-bottom: 8px;
}

.history-clear {
  border: none;
  background: none;
  padding: 0;
  font-size: 12px;
  color: var(--muted);
  cursor: pointer;
}

.history-clear:hover { color: var(--brand); }

.history-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.history-tag {
  border: 1px solid rgba(148, 163, 184, 0.28);
  background: #f8fafc;
  color: #334155;
  font-size: 12.5px;
  padding: 5px 12px;
  border-radius: 999px;
  cursor: pointer;
  transition: all 0.15s ease;
}

.history-tag:hover {
  border-color: var(--brand);
  color: var(--brand);
  background: #eef2ff;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.result-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 14px;
}

.result-head h2 {
  font-size: 17px;
  margin: 0;
  color: var(--ink);
}

.empty-box h3 {
  font-size: 16px;
  margin: 0 0 6px;
  color: var(--ink);
}

.external-search {
  margin-top: 20px;
  padding: 22px 24px;
  animation: fadeInUp 0.3s var(--ease-out) both;
}

.external-head h3 {
  margin: 0 0 6px;
  font-size: 16px;
  color: var(--ink);
}

.external-head p {
  margin: 0 0 14px;
  font-size: 13px;
  color: var(--muted);
  line-height: 1.7;
}

.external-links {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.external-link {
  display: inline-flex;
  align-items: baseline;
  gap: 8px;
  padding: 8px 14px;
  border-radius: 10px;
  border: 1px solid rgba(79, 70, 229, 0.18);
  background: rgba(79, 70, 229, 0.06);
  text-decoration: none;
  transition: transform 0.18s var(--ease-out), box-shadow 0.18s var(--ease-out);
}

.external-link:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 18px rgba(79, 70, 229, 0.16);
}

.ext-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--brand, #4f46e5);
}

.ext-domain {
  font-size: 11px;
  color: var(--muted);
}

.search-box :deep(.el-input__wrapper) { background: rgba(255, 255, 255, 0.88); }
.search-box :deep(.el-input-group__append) {
  padding: 0 22px;
  border: none;
  background: var(--brand-gradient);
  color: #fff;
  box-shadow: 0 6px 18px rgba(79, 70, 229, 0.16);
}
.search-box :deep(.el-input-group__append .el-button) { color: #fff; }

.filter-row {
  padding-top: 18px;
  border-top: 1px solid rgba(148, 163, 184, 0.16);
}
.result-head {
  padding: 0 4px;
  animation: fadeInUp 0.3s 0.04s var(--ease-out) both;
}
.result-head h2 { font-size: 19px; letter-spacing: -0.02em; overflow-wrap: anywhere; }
.result-count {
  flex: 0 0 auto;
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.62);
  border: 1px solid rgba(255, 255, 255, 0.8);
  color: var(--muted);
  font-size: 12px;
}
.empty-box { animation: fadeInUp 0.3s var(--ease-out) both; }

@media (max-width: 720px) {
  .search-head { padding: 22px 18px; }
  .filter-row { gap: 10px; }
  .filter-row :deep(.el-radio-group) { max-width: 100%; overflow-x: auto; }
  .result-head { gap: 12px; }
}
</style>
