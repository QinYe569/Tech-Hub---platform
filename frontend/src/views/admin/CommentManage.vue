<template>
  <div class="panel admin-page">
    <div class="toolbar">
      <el-input
        v-model="query.keyword"
        placeholder="按评论内容 / 用户名搜索"
        clearable
        style="width: 260px"
        @keyup.enter="reload"
      />
      <el-input
        v-model="query.articleId"
        placeholder="文章 ID"
        clearable
        style="width: 130px"
        @keyup.enter="reload"
      />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px" @change="reload">
        <el-option label="待审核" :value="0" />
        <el-option label="正常" :value="1" />
        <el-option label="已屏蔽" :value="2" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
      <el-button text @click="reset">重置</el-button>
    </div>

    <el-table v-loading="loading" :data="list" row-key="commentId" style="width: 100%">
      <el-table-column prop="commentId" label="ID" width="80" align="center" />
      <el-table-column label="所属文章" min-width="180">
        <template #default="{ row }">
          <router-link :to="`/article/${row.articleId}`" class="title-link" target="_blank">
            {{ row.articleTitle || `文章 #${row.articleId}` }}
          </router-link>
        </template>
      </el-table-column>
      <el-table-column label="评论用户" width="130">
        <template #default="{ row }">{{ row.username || `用户 #${row.userId}` }}</template>
      </el-table-column>
      <el-table-column label="评论内容" min-width="260">
        <template #default="{ row }">
          <span class="comment-text">{{ row.content }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="commentStatusMeta(row.status).type" size="small">
            {{ commentStatusMeta(row.status).label }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="评论时间" width="170" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && list.length === 0" description="没有符合条件的评论" />

    <div v-if="total > query.pageSize" class="pager">
      <el-pagination
        v-model:current-page="query.pageNum"
        :page-size="query.pageSize"
        :total="total"
        layout="prev, pager, next"
        background
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteAdminComment, getAdminComments } from '../../api/admin'
import { commentStatusMeta } from '../../constants'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ keyword: '', articleId: '', status: undefined, pageNum: 1, pageSize: 10 })

async function load() {
  loading.value = true
  try {
    const res = await getAdminComments({
      keyword: query.keyword.trim() || undefined,
      articleId: query.articleId ? Number(query.articleId) : undefined,
      status: query.status,
      pageNum: query.pageNum,
      pageSize: query.pageSize
    })
    if (res.code !== 200 || !res.data) return
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function reload() {
  query.pageNum = 1
  load()
}

function reset() {
  query.keyword = ''
  query.articleId = ''
  query.status = undefined
  reload()
}

async function remove(row) {
  try {
    await ElMessageBox.confirm('删除后该评论将不再展示，确定继续吗？', '删除评论', { type: 'warning' })
  } catch (e) {
    return
  }
  const res = await deleteAdminComment(row.commentId)
  if (res.code !== 200) return
  ElMessage.success('评论已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 14px;
}

.title-link {
  color: var(--ink);
}

.title-link:hover {
  color: var(--brand);
}

.comment-text {
  font-size: 13px;
  color: #374151;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
