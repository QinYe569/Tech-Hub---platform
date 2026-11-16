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
  position: relative;
  display: flex;
  flex-direction: column;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.88), rgba(255, 255, 255, 0.66));
  border: 1px solid rgba(255, 255, 255, 0.82);
  border-radius: var(--radius);
  padding: 18px;
  min-height: 224px;
  overflow: hidden;
  color: var(--ink);
  box-shadow: 0 8px 24px rgba(51, 65, 85, 0.055), inset 0 1px 0 #fff;
  transition: transform 0.25s var(--ease-out), box-shadow 0.25s ease, border-color 0.25s ease;
}

.article-card::before {
  content: '';
  position: absolute;
  inset: 0 18px auto;
  height: 2px;
  border-radius: 2px;
  background: var(--brand-gradient);
  opacity: 0;
  transform: scaleX(0.7);
  transition: opacity 0.25s ease, transform 0.25s var(--ease-out);
  pointer-events: none;
}

.article-card:hover {
  transform: translateY(-4px);
  border-color: rgba(199, 210, 254, 0.9);
  box-shadow: 0 18px 38px rgba(79, 70, 229, 0.13), inset 0 1px 0 #fff;
}

.article-card:hover::before { opacity: 1; transform: scaleX(1); }
.article-card:hover .card-title { color: var(--brand-dark); }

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

.category {
  border-radius: 999px;
  background: rgba(59, 130, 246, 0.09);
  font-weight: 500;
}
.difficulty,
.external { border-radius: 999px; }
.card-title {
  font-size: 17px;
  letter-spacing: -0.015em;
  transition: color 0.2s ease;
}
.card-summary { color: #667085; }
.card-meta { align-items: center; }
.author { color: #4b5563; font-weight: 500; }
.card-stats {
  gap: 10px;
  flex-wrap: wrap;
  color: #8a94a6;
  font-variant-numeric: tabular-nums;
}

@media (max-width: 720px) {
  .article-card { min-height: 210px; padding: 16px; }
  .card-stats { justify-content: space-between; gap: 6px; font-size: 11px; }
}
</style>
