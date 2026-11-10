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
        <el-table-column prop="searchCount" label="搜索次数" width="120" align="right" />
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
  gap: 14px;
  margin-bottom: 14px;
}

.stat-grid.secondary {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 16px 18px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat-card.highlight {
  border-color: #bfdbfe;
  background: #f8fbff;
}

.stat-card.warning {
  border-color: #fde68a;
  background: #fffdf5;
}

.stat-label {
  font-size: 12px;
  color: var(--muted);
}

.stat-card strong {
  font-size: 27px;
  line-height: 1.2;
  color: var(--ink);
}

.stat-card.highlight strong {
  color: var(--brand);
}

.stat-card.warning strong {
  color: #b45309;
}

.stat-card small {
  font-size: 12px;
  color: #9ca3af;
}

.link {
  color: var(--brand);
}

.hot-panel {
  padding: 18px 20px;
}

.panel-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 8px;
}

.panel-head h2 {
  font-size: 16px;
  margin: 0;
}

.small {
  font-size: 12px;
}

@media (max-width: 1100px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
