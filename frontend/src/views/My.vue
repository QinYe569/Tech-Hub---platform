<template>
  <div class="my-page">
    <el-row :gutter="20">
      <el-col :span="7">
        <el-card class="profile-card">
          <div class="profile">
            <el-avatar :size="72">{{ userStore.userInfo?.nickname?.[0] || userStore.userInfo?.username?.[0] || 'U' }}</el-avatar>
            <h3>{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</h3>
            <p class="role-tag">
              <el-tag v-if="userStore.userInfo?.role === 1" type="danger">管理员</el-tag>
              <el-tag v-else type="primary">普通用户</el-tag>
            </p>
            <p class="user-name">@{{ userStore.userInfo?.username }}</p>
          </div>

          <el-divider />

          <h4>🔒 隐私管理</h4>
          <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px;">
            <template #title>
              你的个人资料、搜索与浏览行为均严格权限隔离，仅本人可见。
            </template>
          </el-alert>
          <el-button type="warning" @click="handleClearBehavior">
            <el-icon><Delete /></el-icon> 一键清空行为日志
          </el-button>
        </el-card>
      </el-col>

      <el-col :span="17">
        <el-tabs v-model="tab">
          <el-tab-pane label="📝 我的文章" name="articles">
            <el-button type="primary" style="margin-bottom: 12px;" @click="$router.push('/create')">
              <el-icon><Plus /></el-icon> 发表新文章
            </el-button>
            <el-table :data="myArticles" v-loading="loading">
              <el-table-column prop="title" label="标题" min-width="220">
                <template #default="{ row }">
                  <el-link type="primary" @click="$router.push(`/article/${row.articleId}`)">{{ row.title }}</el-link>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 1" type="success">已发布</el-tag>
                  <el-tag v-else-if="row.status === 0" type="warning">待审核</el-tag>
                  <el-tag v-else-if="row.status === -1">草稿</el-tag>
                  <el-tag v-else type="danger">已驳回</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="visibility" label="可见性" width="90">
                <template #default="{ row }">
                  <el-tag v-if="row.visibility === 1">公开</el-tag>
                  <el-tag v-else type="info">私密</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="viewCount" label="浏览" width="80" />
              <el-table-column label="操作" width="180">
                <template #default="{ row }">
                  <el-button link type="primary" @click="$router.push({ path: '/create', query: { id: row.articleId } })">编辑</el-button>
                  <el-button link type="success" @click="exportPdf(row)">导出PDF</el-button>
                  <el-popconfirm title="确认删除？" @confirm="handleDelete(row)">
                    <template #reference>
                      <el-button link type="danger">删除</el-button>
                    </template>
                  </el-popconfirm>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="⭐ 我的收藏" name="collects">
            <el-table :data="collects" v-loading="loadingCollects">
              <el-table-column prop="title" label="标题" min-width="220">
                <template #default="{ row }">
                  <el-link type="primary" @click="$router.push(`/article/${row.articleId}`)">{{ row.title }}</el-link>
                </template>
              </el-table-column>
              <el-table-column label="类型" width="100">
                <template #default="{ row }">
                  <el-tag v-if="row.contentType === 1" type="success">原创</el-tag>
                  <el-tag v-else type="warning">聚合</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="时间" width="180">
                <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
              </el-table-column>
            </el-table>
            <el-empty v-if="collects.length === 0" description="暂无收藏" />
          </el-tab-pane>

          <el-tab-pane label="📊 行为日志" name="behavior">
            <el-table :data="behaviors" v-loading="loadingBehavior">
              <el-table-column prop="behaviorType" label="行为类型" width="120">
                <template #default="{ row }">
                  <el-tag v-if="row.behaviorType === 1">浏览</el-tag>
                  <el-tag v-else-if="row.behaviorType === 2" type="warning">搜索</el-tag>
                  <el-tag v-else-if="row.behaviorType === 3" type="success">收藏</el-tag>
                  <el-tag v-else type="info">外链跳转</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="详情" min-width="200">
                <template #default="{ row }">
                  <span v-if="row.searchKeyword">搜索关键词：<strong>{{ row.searchKeyword }}</strong></span>
                  <span v-else-if="row.articleId">文章ID：{{ row.articleId }}</span>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column prop="behaviorTime" label="时间" width="180">
                <template #default="{ row }">{{ formatTime(row.behaviorTime) }}</template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'
import { articleApi, interactionApi, behaviorApi } from '../api'

const userStore = useUserStore()
const tab = ref('articles')
const loading = ref(false)
const loadingCollects = ref(false)
const loadingBehavior = ref(false)
const myArticles = ref([])
const collects = ref([])
const behaviors = ref([])

async function loadArticles() {
  loading.value = true
  try {
    const data = await articleApi.mine({ page: 1, size: 50 })
    myArticles.value = data.records || []
  } finally { loading.value = false }
}

async function loadCollects() {
  loadingCollects.value = true
  try { collects.value = await interactionApi.myCollects() }
  finally { loadingCollects.value = false }
}

async function loadBehavior() {
  loadingBehavior.value = true
  try { behaviors.value = await behaviorApi.mine() }
  finally { loadingBehavior.value = false }
}

async function handleClearBehavior() {
  await ElMessageBox.confirm('确认要清空所有个人行为日志？此操作不可恢复', '警告', { type: 'warning' })
  await behaviorApi.clear()
  behaviors.value = []
  ElMessage.success('已清空行为日志')
}

async function handleDelete(row) {
  await articleApi.delete(row.articleId)
  ElMessage.success('已删除')
  loadArticles()
}

function exportPdf(row) {
  const url = `http://localhost:8080/api/article/${row.articleId}/pdf`
  const token = localStorage.getItem('token')
  import('axios').then(async ({ default: axios }) => {
    const res = await axios.get(url, { responseType: 'blob', headers: token ? { Authorization: 'Bearer ' + token } : {} })
    const blob = new Blob([res.data], { type: 'application/pdf' })
    const a = document.createElement('a')
    a.href = URL.createObjectURL(blob)
    a.download = row.title + '.pdf'
    a.click()
  })
}

function formatTime(t) { return t ? t.substring(0, 16).replace('T', ' ') : '' }

onMounted(() => { loadArticles(); loadCollects(); loadBehavior() })
</script>

<style scoped>
.profile-card { text-align: center; animation: fadeInUp 0.5s ease-out both; }
.profile { padding: 24px 0; }
.profile :deep(.el-avatar) {
  box-shadow: 0 4px 14px rgba(59,130,246,0.25);
  border: 3px solid #fff;
}
.profile h3 { margin: 14px 0 6px 0; font-size: 19px; font-weight: 700; color: var(--text-primary); }
.profile .user-name { color: var(--text-muted); font-size: 13px; margin: 0; }
.profile .role-tag { margin: 6px 0 0 0; }
.profile-card h4 { color: var(--text-primary); font-size: 14px; margin-bottom: 10px; }

:deep(.el-tabs__header) {
  margin-bottom: 20px;
  background: #fff;
  border-radius: var(--radius-md);
  padding: 4px;
  border: 1px solid var(--border);
}
:deep(.el-tabs__item) {
  height: 38px; line-height: 38px;
  font-size: 14px; font-weight: 500;
}
:deep(.el-tabs__item.is-active) { color: var(--primary); }
:deep(.el-tabs__active-bar) {
  height: 2px;
  background: var(--brand-gradient);
  border-radius: 2px;
}
</style>
