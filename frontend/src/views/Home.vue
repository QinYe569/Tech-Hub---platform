<template>
  <div class="home">
    <!-- Banner -->
    <div class="banner">
      <div class="banner-inner">
        <h1>计算机技术知识聚合与创作分享平台</h1>
        <p>一站式汇总 CSDN、掘金、博客园等社区技术资源，基于行为智能推荐，支持原创博客/论文发布</p>
      </div>
    </div>

    <el-row :gutter="20">
      <!-- 左侧：文章列表 -->
      <el-col :span="17">
        <!-- 分类筛选 -->
        <div class="filter-bar">
          <el-tag
            v-for="c in categories"
            :key="c.categoryId"
            :type="selectedCategory === c.categoryId ? 'primary' : 'info'"
            effect="light"
            style="cursor: pointer; margin-right: 8px;"
            @click="toggleCategory(c.categoryId)"
          >{{ c.categoryName }}</el-tag>
          <el-tag
            :type="selectedCategory === null ? 'primary' : 'info'"
            effect="light"
            style="cursor: pointer;"
            @click="toggleCategory(null)"
          >全部</el-tag>

          <el-divider direction="vertical" />

          <el-radio-group v-model="selectedDifficulty" size="small" @change="loadArticles">
            <el-radio-button :label="null">全部难度</el-radio-button>
            <el-radio-button :label="1">入门</el-radio-button>
            <el-radio-button :label="2">进阶</el-radio-button>
            <el-radio-button :label="3">高阶</el-radio-button>
          </el-radio-group>
        </div>

        <!-- 文章卡片 -->
        <div class="article-list">
          <el-card
            v-for="item in articles"
            :key="item.articleId"
            class="article-card"
            shadow="hover"
            @click="goDetail(item.articleId)"
          >
            <div class="article-header">
              <h3 class="title">{{ item.title }}</h3>
              <div class="tags">
                <el-tag size="small" :type="item.contentType === 1 ? 'success' : 'warning'">
                  {{ item.contentType === 1 ? '原创' : '聚合' }}
                </el-tag>
                <el-tag size="small" type="info">{{ getCategoryName(item.categoryId) }}</el-tag>
                <el-tag v-if="item.difficulty" size="small" :type="difficultyType(item.difficulty)">
                  {{ difficultyLabel(item.difficulty) }}
                </el-tag>
              </div>
            </div>
            <p class="summary">{{ item.summary }}</p>
            <div class="article-footer">
              <span class="source" v-if="item.sourceUrl">
                <el-icon><Link /></el-icon> 来源：外部链接
              </span>
              <span class="source" v-else>
                <el-icon><Edit /></el-icon> 平台原创
              </span>
              <span class="stats">
                <el-icon><View /></el-icon>{{ item.viewCount }}
                <el-icon><Star /></el-icon>{{ item.likeCount }}
                <el-icon><Collection /></el-icon>{{ item.collectCount }}
              </span>
            </div>
          </el-card>

          <el-empty v-if="articles.length === 0" description="暂无文章" />

          <div v-if="total > 0" class="pagination">
            <el-pagination
              v-model:current-page="page"
              :page-size="10"
              :total="total"
              layout="prev, pager, next"
              @current-change="loadArticles"
            />
          </div>
        </div>
      </el-col>

      <!-- 右侧边栏 -->
      <el-col :span="7">
        <el-card class="sidebar-card">
          <template #header><strong>🔥 为你推荐</strong></template>
          <ul class="hot-list">
            <li v-for="(item, idx) in recommendations" :key="item.articleId" @click="goDetail(item.articleId)">
              <span class="rank" :class="{ top3: idx < 3 }">{{ idx + 1 }}</span>
              <span class="hot-title">{{ item.title }}</span>
            </li>
          </ul>
        </el-card>

        <el-card class="sidebar-card">
          <template #header><strong>📈 热门文章</strong></template>
          <ul class="hot-list">
            <li v-for="(item, idx) in hotArticles" :key="item.articleId" @click="goDetail(item.articleId)">
              <span class="rank" :class="{ top3: idx < 3 }">{{ idx + 1 }}</span>
              <span class="hot-title">{{ item.title }}</span>
            </li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { publicApi } from '../api'

const router = useRouter()
const categories = ref([])
const articles = ref([])
const total = ref(0)
const page = ref(1)
const selectedCategory = ref(null)
const selectedDifficulty = ref(null)
const recommendations = ref([])
const hotArticles = ref([])

function toggleCategory(id) {
  selectedCategory.value = selectedCategory.value === id ? null : id
  page.value = 1
  loadArticles()
}

async function loadCategories() {
  categories.value = await publicApi.categories()
}

async function loadArticles() {
  const data = await publicApi.articles({
    page: page.value,
    categoryId: selectedCategory.value,
    difficulty: selectedDifficulty.value
  })
  articles.value = data.records || []
  total.value = data.total || 0
}

async function loadRecommendations() {
  recommendations.value = await publicApi.recommendations(5)
}

async function loadHot() {
  hotArticles.value = await publicApi.hot(10)
}

function getCategoryName(id) {
  const c = categories.value.find(c => c.categoryId === id)
  return c ? c.categoryName : '-'
}

function difficultyLabel(d) { return { 1: '入门', 2: '进阶', 3: '高阶' }[d] || '-' }
function difficultyType(d) { return { 1: 'success', 2: 'warning', 3: 'danger' }[d] || 'info' }

function goDetail(id) { router.push(`/article/${id}`) }

onMounted(() => {
  loadCategories()
  loadArticles()
  loadRecommendations()
  loadHot()
})
</script>

<style scoped>
/* Banner — 蓝紫渐变 + 光晕 + 漂浮装饰 */
.banner {
  position: relative;
  background: var(--brand-gradient);
  color: #fff;
  border-radius: var(--radius-xl);
  padding: 44px 36px;
  margin-bottom: 24px;
  overflow: hidden;
  box-shadow: var(--shadow-float);
  animation: fadeInUp 0.5s ease-out both;
}
.banner::before,
.banner::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  background: rgba(255,255,255,0.12);
}
.banner::before {
  width: 240px; height: 240px;
  top: -80px; right: -60px;
  animation: float 12s ease-in-out infinite;
}
.banner::after {
  width: 140px; height: 140px;
  bottom: -50px; left: 30%;
  background: rgba(255,255,255,0.08);
  animation: float 15s ease-in-out infinite reverse;
}
@keyframes float {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(20px, -15px); }
}
.banner-inner { position: relative; z-index: 2; max-width: 640px; }
.banner h1 {
  font-size: 30px;
  margin-bottom: 10px;
  font-weight: 700;
  letter-spacing: 0.5px;
}
.banner p {
  opacity: 0.92;
  font-size: 15px;
  line-height: 1.7;
  margin: 0;
}

/* 筛选栏 */
.filter-bar {
  background: #fff;
  border-radius: var(--radius-lg);
  padding: 14px 20px;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border);
  animation: fadeInUp 0.5s 0.08s ease-out both;
}
.filter-bar .el-divider { margin: 0 8px; }
.filter-bar :deep(.el-tag) {
  transition: all 0.2s;
  font-weight: 500;
}
.filter-bar :deep(.el-tag:hover) { transform: translateY(-1px); }

/* 文章卡片 — 顶部渐变条 + 悬浮阴影 */
.article-card {
  position: relative;
  margin-bottom: 16px;
  cursor: pointer;
  animation: fadeInUp 0.5s ease-out both;
}
.article-card::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0;
  height: 3px;
  background: var(--brand-gradient);
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
  opacity: 0;
  transition: opacity 0.2s;
}
.article-card:hover { transform: translateY(-3px); }
.article-card:hover::before { opacity: 1; }
.article-header {
  display: flex; justify-content: space-between; align-items: flex-start; gap: 12px;
  margin-bottom: 8px;
}
.article-header .title {
  font-size: 17px;
  margin: 0;
  color: var(--text-primary);
  font-weight: 600;
  line-height: 1.4;
  transition: color 0.2s;
}
.article-card:hover .title { color: var(--primary); }
.tags { display: flex; gap: 6px; flex-shrink: 0; }
.summary {
  color: var(--text-secondary); font-size: 13.5px; line-height: 1.7;
  margin: 4px 0 14px 0; overflow: hidden; display: -webkit-box;
  -webkit-line-clamp: 2; -webkit-box-orient: vertical;
}
.article-footer {
  display: flex; justify-content: space-between; align-items: center;
  font-size: 12.5px; color: var(--text-muted);
  padding-top: 12px;
  border-top: 1px dashed var(--border);
}
.article-footer .stats { display: flex; gap: 14px; }
.article-footer .stats span { display: inline-flex; align-items: center; gap: 3px; }
.article-footer .stats .el-icon { font-size: 14px; }

/* 侧边栏卡片 */
.sidebar-card { margin-bottom: 16px; animation: fadeInUp 0.5s 0.12s ease-out both; }
.sidebar-card :deep(.el-card__header) {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  padding: 14px 18px;
  border-bottom: 1px solid var(--border);
  background: linear-gradient(135deg, rgba(59,130,246,0.04), rgba(139,92,246,0.04));
}
.hot-list { list-style: none; padding: 4px 0; margin: 0; }
.hot-list li {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 14px;
  border-bottom: 1px solid #f4f6fa;
  cursor: pointer;
  transition: background 0.15s;
}
.hot-list li:last-child { border-bottom: none; }
.hot-list li:hover { background: var(--bg-muted); }
.hot-list li:hover .hot-title { color: var(--primary); }
.rank {
  width: 22px; height: 22px;
  display: inline-flex; align-items: center; justify-content: center;
  background: #eef0f4; color: var(--text-muted);
  border-radius: 6px;
  font-size: 12px; font-weight: 700;
  flex-shrink: 0;
}
.rank.top3 {
  background: var(--brand-gradient);
  color: #fff;
  box-shadow: 0 2px 6px rgba(59,130,246,0.3);
}
.hot-title {
  flex: 1; font-size: 13.5px; color: var(--text-regular);
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
  transition: color 0.15s;
}

.pagination { text-align: center; margin-top: 28px; }
</style>
