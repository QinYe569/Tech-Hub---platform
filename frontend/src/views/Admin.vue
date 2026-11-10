<template>
  <div class="admin-page">
    <el-card class="stats-card">
      <template #header><strong>📊 数据概览</strong></template>
      <el-row :gutter="20">
        <el-col :span="4"><div class="stat-box"><div class="stat-num">{{ stats.userCount || 0 }}</div><div class="stat-label">注册用户</div></div></el-col>
        <el-col :span="4"><div class="stat-box"><div class="stat-num">{{ stats.articleCount || 0 }}</div><div class="stat-label">文章总数</div></div></el-col>
        <el-col :span="4"><div class="stat-box"><div class="stat-num">{{ stats.publishedCount || 0 }}</div><div class="stat-label">已发布</div></div></el-col>
        <el-col :span="4"><div class="stat-box"><div class="stat-num">{{ stats.pendingCount || 0 }}</div><div class="stat-label">待审核</div></div></el-col>
        <el-col :span="4"><div class="stat-box"><div class="stat-num">{{ stats.behaviorCount || 0 }}</div><div class="stat-label">行为记录</div></div></el-col>
        <el-col :span="4"><div class="stat-box"><div class="stat-num">{{ stats.avgPerUser || 0 }}</div><div class="stat-label">人均文章</div></div></el-col>
      </el-row>
    </el-card>

    <el-tabs v-model="tab">
      <el-tab-pane label="📝 文章审核" name="articles">
        <div style="margin-bottom: 12px; display: flex; gap: 12px;">
          <el-input v-model="searchKeyword" placeholder="搜索标题/摘要" style="width: 240px;" clearable @clear="loadArticles" @keyup.enter="loadArticles">
            <template #append><el-button @click="loadArticles"><el-icon><Search /></el-icon></el-button></template>
          </el-input>
          <el-select v-model="filterStatus" placeholder="状态筛选" clearable style="width: 140px;" @change="loadArticles">
            <el-option label="待审核" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已驳回" :value="2" />
          </el-select>
          <el-button type="primary" @click="showAggregateDialog = true">
            <el-icon><Plus /></el-icon> 录入外部资源
          </el-button>
        </div>
        <el-table :data="articles" v-loading="loading">
          <el-table-column prop="title" label="标题" min-width="220" />
          <el-table-column prop="contentType" label="类型" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.contentType === 1" type="success">原创</el-tag>
              <el-tag v-else type="warning">聚合</el-tag>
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
          <el-table-column prop="viewCount" label="浏览" width="80" />
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button v-if="row.status !== 1" link type="success" @click="auditArticle(row, 1)">通过</el-button>
              <el-button v-if="row.status !== 2" link type="danger" @click="auditArticle(row, 2)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          v-model:current-page="page"
          :page-size="10"
          :total="total"
          layout="prev, pager, next"
          style="margin-top: 16px; justify-content: center; display: flex;"
          @current-change="loadArticles"
        />
      </el-tab-pane>

      <el-tab-pane label="👥 用户管理" name="users">
        <el-table :data="users" v-loading="loadingUsers">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="username" label="用户名" width="150" />
          <el-table-column prop="nickname" label="昵称" width="150" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column prop="role" label="角色" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.role === 1" type="danger">管理员</el-tag>
              <el-tag v-else>普通用户</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="accountStatus" label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.accountStatus === 0" type="success">启用</el-tag>
              <el-tag v-else type="info">禁用</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button v-if="row.accountStatus === 0" link type="warning" @click="toggleUserStatus(row, 1)">禁用</el-button>
              <el-button v-else link type="success" @click="toggleUserStatus(row, 0)">启用</el-button>
              <el-popconfirm title="确认删除？" @confirm="deleteUser(row)">
                <template #reference><el-button link type="danger">删除</el-button></template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="📁 分类管理" name="categories">
        <div style="margin-bottom: 12px;">
          <el-button type="primary" @click="openCategoryDialog()"><el-icon><Plus /></el-icon> 新增分类</el-button>
        </div>
        <el-table :data="categories" row-key="categoryId">
          <el-table-column prop="categoryId" label="ID" width="80" />
          <el-table-column prop="categoryName" label="分类名称" width="200" />
          <el-table-column prop="sortNo" label="排序" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 1" type="success">启用</el-tag>
              <el-tag v-else type="info">停用</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button link type="primary" @click="openCategoryDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="deleteCategory(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 录入外部资源对话框 -->
    <el-dialog v-model="showAggregateDialog" title="录入外部聚合资源" width="600px">
      <el-form :model="aggregateForm" label-width="100px">
        <el-form-item label="标题" required><el-input v-model="aggregateForm.title" /></el-form-item>
        <el-form-item label="摘要"><el-input v-model="aggregateForm.summary" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="原文链接" required><el-input v-model="aggregateForm.sourceUrl" /></el-form-item>
        <el-form-item label="来源站点">
          <el-select v-model="aggregateForm.sourceId" style="width: 100%;">
            <el-option v-for="s in sources" :key="s.sourceId" :label="s.sourceName" :value="s.sourceId" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="aggregateForm.categoryId" style="width: 100%;">
            <el-option v-for="c in categories" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="aggregateForm.difficulty" clearable style="width: 100%;">
            <el-option label="入门" :value="1" /><el-option label="进阶" :value="2" /><el-option label="高阶" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="作者"><el-input v-model="aggregateForm.sourceAuthor" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAggregateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAggregate">提交</el-button>
      </template>
    </el-dialog>

    <!-- 分类编辑对话框 -->
    <el-dialog v-model="showCategoryDialog" title="编辑分类" width="400px">
      <el-form :model="categoryForm" label-width="80px">
        <el-form-item label="名称"><el-input v-model="categoryForm.categoryName" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="categoryForm.sortNo" /></el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="categoryForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCategoryDialog = false">取消</el-button>
        <el-button type="primary" @click="submitCategory">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi, publicApi } from '../api'

const tab = ref('articles')
const stats = ref({})
const articles = ref([])
const page = ref(1)
const total = ref(0)
const loading = ref(false)
const filterStatus = ref(null)
const searchKeyword = ref('')
const users = ref([])
const loadingUsers = ref(false)
const categories = ref([])
const sources = ref([])

const showAggregateDialog = ref(false)
const aggregateForm = reactive({ title: '', summary: '', sourceUrl: '', sourceId: null, categoryId: null, difficulty: null, sourceAuthor: '' })

const showCategoryDialog = ref(false)
const categoryForm = reactive({ categoryId: null, categoryName: '', sortNo: 0, status: 1 })

async function loadStats() { stats.value = await adminApi.stats() }

async function loadArticles() {
  loading.value = true
  try {
    const data = await adminApi.articles({ page: page.value, status: filterStatus.value, keyword: searchKeyword.value })
    articles.value = data.records || []
    total.value = data.total || 0
  } finally { loading.value = false }
}

async function loadUsers() {
  loadingUsers.value = true
  try {
    const data = await adminApi.users({ page: 1, size: 100 })
    users.value = data.records || []
  } finally { loadingUsers.value = false }
}

async function loadCategories() {
  categories.value = await adminApi.categories()
}
async function loadSources() {
  sources.value = await adminApi.sources()
}

async function auditArticle(row, status) {
  let reason = ''
  if (status === 2) {
    try {
      reason = await ElMessageBox.prompt('请输入驳回理由', '驳回')
    } catch { return }
    reason = reason.value
  }
  await adminApi.audit(row.articleId, status, reason)
  ElMessage.success('操作成功')
  loadArticles()
}

async function toggleUserStatus(row, status) {
  await adminApi.updateUserStatus(row.id, status)
  ElMessage.success('操作成功')
  loadUsers()
}

async function deleteUser(row) {
  await adminApi.deleteUser(row.id)
  ElMessage.success('已删除')
  loadUsers()
}

async function submitAggregate() {
  if (!aggregateForm.title || !aggregateForm.sourceUrl) { ElMessage.warning('请填写标题和原文链接'); return }
  try {
    await adminApi.aggregate({ ...aggregateForm })
    ElMessage.success('录入成功')
    showAggregateDialog.value = false
    Object.assign(aggregateForm, { title: '', summary: '', sourceUrl: '', sourceId: null, categoryId: null, difficulty: null, sourceAuthor: '' })
    loadArticles()
  } catch {}
}

function openCategoryDialog(row) {
  if (row) Object.assign(categoryForm, row)
  else Object.assign(categoryForm, { categoryId: null, categoryName: '', sortNo: 0, status: 1 })
  showCategoryDialog.value = true
}

async function submitCategory() {
  if (!categoryForm.categoryName) { ElMessage.warning('请输入分类名'); return }
  if (categoryForm.categoryId) {
    await adminApi.updateCategory({ ...categoryForm })
  } else {
    await adminApi.createCategory({ ...categoryForm })
  }
  ElMessage.success('保存成功')
  showCategoryDialog.value = false
  loadCategories()
}

async function deleteCategory(row) {
  await ElMessageBox.confirm(`确认删除分类"${row.categoryName}"？`, '警告', { type: 'warning' })
  await adminApi.deleteCategory(row.categoryId)
  ElMessage.success('已删除')
  loadCategories()
}

onMounted(() => {
  loadStats()
  loadArticles()
  loadUsers()
  loadCategories()
  loadSources()
})
</script>

<style scoped>
.stats-card { margin-bottom: 20px; }
.stat-box {
  text-align: center;
  padding: 32px 20px;
  background: var(--brand-gradient);
  color: #fff;
  border-radius: var(--radius-md);
  box-shadow: 0 4px 16px rgba(59,130,246,0.25);
  transition: transform 0.2s, box-shadow 0.2s;
  position: relative; overflow: hidden;
  min-height: 130px;
  display: flex; flex-direction: column; justify-content: center;
}
.stat-box::after {
  content: ''; position: absolute;
  width: 140px; height: 140px; border-radius: 50%;
  background: rgba(255,255,255,0.12);
  top: -45px; right: -45px;
}
.stat-box:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(59,130,246,0.35);
}
.stat-num { font-size: 36px; font-weight: 700; position: relative; z-index: 1; letter-spacing: 1px; }
.stat-label { font-size: 14px; opacity: 0.92; margin-top: 8px; position: relative; z-index: 1; }

:deep(.el-tabs__header) {
  margin-bottom: 16px;
  background: #fff; padding: 4px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border);
}
:deep(.el-tabs__item) { height: 38px; line-height: 38px; font-weight: 500; }
:deep(.el-tabs__item.is-active) { color: var(--primary); }
:deep(.el-tabs__active-bar) { height: 2px; background: var(--brand-gradient); border-radius: 2px; }

/* 表格行距放大，不再挤在一起 */
.admin-page :deep(.el-table th.el-table__cell),
.admin-page :deep(.el-table td.el-table__cell) {
  padding: 14px 0 !important;
  font-size: 14px;
}
.admin-page :deep(.el-table .cell) {
  line-height: 1.6;
}
</style>
