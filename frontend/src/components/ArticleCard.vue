<template>
  <router-link :to="`/article/${article.articleId}`" class="article-card">
    <div class="card-top">
      <span class="category">{{ article.categoryName || categoryName(article.categoryId) }}</span>
      <span class="difficulty">{{ difficultyName(article.difficulty) }}</span>
      <span v-if="article.resourceMode === 2" class="external">外链资源</span>
      <el-tag v-if="showStatus" :type="statusMeta(article.status).type" size="small" effect="light">
        {{ statusMeta(article.status).label }}
      </el-tag>
    </div>

    <h3 class="card-title">{{ article.title }}</h3>
    <p class="card-summary">{{ article.summary || '暂无摘要' }}</p>

    <div class="card-meta">
      <span class="author">{{ article.authorName || '平台精选' }}</span>
      <span class="time">{{ (article.createTime || '').slice(0, 10) }}</span>
    </div>

    <div class="card-stats">
      <span>浏览 {{ article.viewCount || 0 }}</span>
      <span>点赞 {{ article.likeCount || 0 }}</span>
      <span>收藏 {{ article.collectCount || 0 }}</span>
      <span>评论 {{ article.commentCount || 0 }}</span>
    </div>
  </router-link>
</template>

<script setup>
import { categoryName, difficultyName, statusMeta } from '../constants'

defineProps({
  article: {
    type: Object,
    required: true
  },
  showStatus: {
    type: Boolean,
    default: false
  }
})
</script>

<style scoped>
.article-card {
  display: flex;
  flex-direction: column;
  background: var(--card);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  padding: 16px;
  min-height: 210px;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.article-card:hover {
  transform: translateY(-2px);
  border-color: #c7d9f7;
  box-shadow: 0 8px 24px rgba(31, 111, 235, 0.08);
}

.card-top {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.category {
  font-size: 12px;
  color: var(--brand);
  background: #eff5ff;
  padding: 2px 8px;
  border-radius: 4px;
}

.difficulty,
.external {
  font-size: 12px;
  color: var(--muted);
  border: 1px solid var(--line);
  padding: 2px 8px;
  border-radius: 4px;
}

.external {
  color: var(--teal);
  border-color: #cce7e2;
  background: #f0faf8;
}

.card-title {
  font-size: 16px;
  line-height: 1.5;
  margin: 12px 0 8px;
  color: var(--ink);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-summary {
  font-size: 13px;
  line-height: 1.7;
  color: var(--muted);
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-meta {
  margin-top: auto;
  padding-top: 12px;
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--muted);
}

.card-stats {
  display: flex;
  gap: 12px;
  padding-top: 8px;
  font-size: 12px;
  color: #9ca3af;
  border-top: 1px dashed var(--line);
  margin-top: 10px;
}
</style>
