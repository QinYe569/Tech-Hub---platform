<template>
  <div>
    <AppHeader />
    <main class="page-container">
      <div class="search-head">
        <h1 class="page-title">搜索技术内容</h1>
        <p class="page-subtitle">支持标题、摘要与正文检索，可组合技术分类与学习难度筛选</p>

        <div class="search-box">
          <el-input
            v-model="keyword"
            size="large"
            placeholder="输入关键词，例如 JWT、索引优化、Vue3"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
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
        <span class="muted">共 {{ total }} 条</span>
      </div>

      <div v-loading="loading" class="card-grid">
        <ArticleCard v-for="item in list" :key="item.articleId" :article="item" />
      </div>

      <div v-if="!loading && list.length === 0" class="empty-box">
        <h3>未搜索到相关内容</h3>
        <p>换一个关键词，或清除分类与难度筛选后再试</p>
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
import AppHeader from '../components/AppHeader.vue'
import ArticleCard from '../components/ArticleCard.vue'
import { searchArticles } from '../api/article'
import { CATEGORIES, DIFFICULTIES, SORT_OPTIONS } from '../constants'

const route = useRoute()
const router = useRouter()
const keyword = ref('')
const activeKeyword = ref('')
const loading = ref(false)
const list = ref([])
const total = ref(0)

const filters = reactive({
  pageNum: 1,
  pageSize: 12,
  categoryId: undefined,
  difficulty: undefined,
  sort: 'latest'
})

const hasKeyword = computed(() => Boolean(activeKeyword.value))

function syncKeyword() {
  const value = typeof route.query.keyword === 'string' ? route.query.keyword : ''
  keyword.value = value
}

async function loadList() {
  if (!activeKeyword.value.trim()) {
    list.value = []
    total.value = 0
    return
  }
  loading.value = true
  try {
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

function handleSearch() {
  const value = keyword.value.trim()
  if (!value) {
    router.push('/search')
    return
  }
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
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 14px;
  padding: 26px;
  margin-bottom: 22px;
}

.search-box {
  max-width: 720px;
  margin-bottom: 16px;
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
</style>
