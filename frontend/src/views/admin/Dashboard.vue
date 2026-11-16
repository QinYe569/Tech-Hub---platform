<template>
  <div v-loading="loading">
    <section class="stat-grid">
      <div class="stat-card">
        <span class="stat-label">注册用户</span>
        <strong>{{ stats.totalUserCount || 0 }}</strong>
        <small>今日新增 {{ stats.todayNewUserCount || 0 }}</small>
      </div>
      <div class="stat-card">
        <span class="stat-label">文章总数</span>
        <strong>{{ stats.totalArticleCount || 0 }}</strong>
        <small>今日新增 {{ stats.todayNewArticleCount || 0 }}</small>
      </div>
      <div class="stat-card highlight">
        <span class="stat-label">已发布文章</span>
        <strong>{{ stats.publishedArticleCount || 0 }}</strong>
        <small>审核通过并对外可见</small>
      </div>
      <div class="stat-card warning">
        <span class="stat-label">待审核文章</span>
        <strong>{{ stats.pendingAuditCount || 0 }}</strong>
        <small>
          <router-link to="/admin/articles" class="link">去审核 →</router-link>
        </small>
      </div>
    </section>

    <section class="stat-grid secondary">
      <div class="stat-card">
        <span class="stat-label">累计浏览</span>
        <strong>{{ stats.totalVisitCount || 0 }}</strong>
      </div>
      <div class="stat-card">
        <span class="stat-label">累计搜索</span>
        <strong>{{ stats.totalSearchCount || 0 }}</strong>
      </div>
      <div class="stat-card">
        <span class="stat-label">累计收藏</span>
        <strong>{{ stats.totalCollectCount || 0 }}</strong>
      </div>
      <div class="stat-card">
        <span class="stat-label">累计评论</span>
        <strong>{{ stats.totalCommentCount || 0 }}</strong>
      </div>
    </section>

    <section class="panel hot-panel">
      <div class="panel-head">
        <h2>热门搜索词</h2>
        <span class="muted small">来自用户搜索行为统计</span>
      </div>
      <el-table :data="stats.hotSearchList || []" style="width: 100%">
        <el-table-column type="index" label="排名" width="80" align="center" />
        <el-table-column prop="keyword" label="关键词" min-width="200" />
        <el-table-column prop="count" label="搜索次数" width="120" align="right" />
      </el-table>
      <el-empty v-if="!(stats.hotSearchList || []).length" description="暂无搜索行为数据" />
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getStatistics } from '../../api/admin'

const loading = ref(false)
const stats = ref({})

async function load() {
  loading.value = true
  try {
    const res = await getStatistics()
    if (res.code === 200 && res.data) {
      stats.value = res.data
    }
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.stat-grid.secondary { margin-bottom: 22px; }

.stat-card {
  position: relative;
  min-height: 132px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 7px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.86);
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.7);
  box-shadow: 0 10px 28px rgba(51, 65, 85, 0.055), inset 0 1px 0 rgba(255, 255, 255, 0.8);
  animation: fadeInUp 0.32s var(--ease-out) both;
  transition: transform 0.24s var(--ease-out), box-shadow 0.24s ease, border-color 0.24s ease;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 20px;
  right: 20px;
  height: 3px;
  border-radius: 0 0 4px 4px;
  background: linear-gradient(90deg, #60a5fa, #818cf8);
  opacity: 0.72;
}

.stat-card:nth-child(2) { animation-delay: 40ms; }
.stat-card:nth-child(3) { animation-delay: 80ms; }
.stat-card:nth-child(4) { animation-delay: 120ms; }

.stat-card:hover {
  transform: translateY(-3px);
  border-color: rgba(147, 197, 253, 0.5);
  box-shadow: 0 16px 34px rgba(59, 130, 246, 0.1), inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

.stat-card.highlight {
  border-color: rgba(147, 197, 253, 0.5);
  background: linear-gradient(145deg, rgba(239, 246, 255, 0.88), rgba(255, 255, 255, 0.7));
}

.stat-card.warning {
  border-color: rgba(253, 230, 138, 0.66);
  background: linear-gradient(145deg, rgba(255, 251, 235, 0.9), rgba(255, 255, 255, 0.72));
}

.stat-card.warning::before { background: linear-gradient(90deg, #f59e0b, #fbbf24); }

.stat-label {
  color: var(--muted);
  font-size: 12px;
  font-weight: 550;
  letter-spacing: 0.03em;
}

.stat-card strong {
  color: var(--ink);
  font-size: 30px;
  line-height: 1.2;
  font-weight: 750;
  font-variant-numeric: tabular-nums;
  letter-spacing: -0.035em;
}

.stat-card.highlight strong {
  background: var(--brand-gradient);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.stat-card.warning strong { color: #b45309; }

.stat-card small {
  margin-top: auto;
  color: #8a96a8;
  font-size: 12px;
}

.link {
  color: var(--brand);
  font-weight: 600;
  transition: color 0.2s ease;
}
.link:hover { color: var(--brand-dark); }

.hot-panel {
  padding: 20px;
  animation: fadeInUp 0.32s var(--ease-out) 160ms both;
}

.panel-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.panel-head h2 {
  margin: 0;
  color: var(--ink);
  font-size: 17px;
}

.small { font-size: 12px; }

@media (max-width: 1100px) {
  .stat-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}

@media (max-width: 520px) {
  .stat-grid { grid-template-columns: 1fr; gap: 12px; }
  .stat-card { min-height: 116px; padding: 17px 18px; }
  .stat-card strong { font-size: 27px; }
  .panel-head { align-items: flex-start; flex-direction: column; gap: 4px; }
  .hot-panel { padding: 16px 12px; }
}
</style>
