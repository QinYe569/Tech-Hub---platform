<template>
  <div class="search-page">
    <div class="search-header">
      <h2>搜索：{{ keyword }}</h2>
      <div class="filter-row">
        <el-select v-model="categoryId" placeholder="技术分类" clearable style="width: 160px;" @change="doSearch">
          <el-option v-for="c in categories" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" />
        </el-select>
        <el-select v-model="difficulty" placeholder="难度" clearable style="width: 140px;" @change="doSearch">
          <el-option label="入门" :value="1" />
          <el-option label="进阶" :value="2" />
          <el-option label="高阶" :value="3" />
        </el-select>
      </div>
    </div>

    <div v-if="articles.length === 0" class="empty">
      <el-empty description="没有找到相关结果">
        <el-button type="primary" @click="$router.push('/home')">返回首页</el-button>
      </el-empty>
    </div>

    <el-card
      v-for="item in articles"
      :key="item.articleId"
      class="result-card"
      shadow="hover"
      @click="goDetail(item.articleId)"
    >
      <h3 class="title">{{ item.title }}</h3>
      <p class="summary">{{ item.summary }}</p>
      <div class="meta">
        <el-tag size="small" type="info">{{ getCategoryName(item.categoryId) }}</el-tag>
        <span class="stat"><el-icon><View /></el-icon> {{ item.viewCount }}</span>
        <span class="stat">{{ formatTime(item.createTime) }}</span>
      </div>
    </el-card>

    <div v-if="total > 0" class="pagination">
      <el-pagination
        v-model:current-page="page"
        :page-size="10"
        :total="total"
        layout="prev, pager, next, jumper"
        @current-change="doSearch"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { publicApi } from '../api'

const router = useRouter()
const route = useRoute()
const keyword = ref(route.query.keyword || '')
const categories = ref([])
const articles = ref([])
const total = ref(0)
const page = ref(1)
const categoryId = ref(null)
const difficulty = ref(null)

async function doSearch() {
  const data = await publicApi.search({
    keyword: keyword.value,
    categoryId: categoryId.value,
    difficulty: difficulty.value,
    page: page.value
  })
  articles.value = data.records || []
  total.value = data.total || 0
}

function getCategoryName(id) {
  const c = categories.value.find(c => c.categoryId === id)
  return c ? c.categoryName : '-'
}
function formatTime(t) { return t ? t.substring(0, 16).replace('T', ' ') : '' }
function goDetail(id) { router.push(`/article/${id}`) }

onMounted(async () => {
  categories.value = await publicApi.categories()
  await doSearch()
})
</script>

<style scoped>
.search-header {
  margin-bottom: 20px;
  padding: 20px 24px;
  background: #fff;
  border-radius: var(--radius-lg);
  border: 1px solid var(--border);
  box-shadow: var(--shadow-sm);
}
.search-header h2 {
  margin: 0 0 12px 0;
  font-size: 20px;
  color: var(--text-primary);
  font-weight: 600;
}
.filter-row { display: flex; gap: 12px; }
.empty {
  background: #fff; border-radius: var(--radius-lg);
  padding: 60px 20px; border: 1px solid var(--border);
}
.result-card {
  position: relative;
  margin-bottom: 14px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  border-radius: var(--radius-lg) !important;
}
.result-card::before {
  content: '';
  position: absolute; top: 0; left: 0; right: 0;
  height: 3px; background: var(--brand-gradient);
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
  opacity: 0; transition: opacity 0.2s;
}
.result-card:hover { transform: translateY(-2px); border-color: transparent !important; }
.result-card:hover::before { opacity: 1; }
.result-card:hover .title { color: var(--primary); }
.title {
  margin: 0 0 8px 0; font-size: 17px;
  color: var(--text-primary); font-weight: 600;
  transition: color 0.2s;
}
.summary { color: var(--text-secondary); margin: 0 0 10px 0; font-size: 13.5px; line-height: 1.65; }
.meta {
  display: flex; gap: 14px; align-items: center;
  color: var(--text-muted); font-size: 12.5px;
  padding-top: 10px;
  border-top: 1px dashed var(--border);
}
.stat { display: inline-flex; align-items: center; gap: 3px; }
.pagination { text-align: center; margin-top: 28px; }
</style>
