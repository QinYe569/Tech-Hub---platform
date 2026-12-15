<template>
  <div class="panel admin-page">
    <div class="toolbar">
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px" @change="reload">
        <el-option label="待审核" :value="0" />
        <el-option label="审核通过" :value="1" />
        <el-option label="已驳回" :value="2" />
      </el-select>
      <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 140px" @change="reload">
        <el-option v-for="item in CATEGORIES" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-input
        v-model="query.keyword"
        placeholder="按标题关键词筛选"
        clearable
        style="width: 240px"
        @keyup.enter="reload"
      />
      <el-button type="primary" @click="reload">查询</el-button>
      <el-button text @click="reset">重置</el-button>
      <el-button type="success" plain class="push-right" @click="openAggregate">录入外部资源</el-button>
    </div>

    <el-table v-loading="loading" :data="list" row-key="articleId" empty-text="暂无符合条件的文章" style="width: 100%">
      <el-table-column prop="title" label="标题" min-width="240">
        <template #default="{ row }">
          <router-link :to="`/article/${row.articleId}`" class="title-link" target="_blank">{{ row.title }}</router-link>
          <p class="summary">{{ row.summary || '暂无摘要' }}</p>
        </template>
      </el-table-column>
      <el-table-column label="作者" width="110">
        <template #default="{ row }">{{ row.authorName || '未知' }}</template>
      </el-table-column>
      <el-table-column label="分类/难度" width="130">
        <template #default="{ row }">
          <span class="muted small">{{ row.categoryName || categoryName(row.categoryId) }} · {{ difficultyName(row.difficulty) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="来源" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.resourceMode === 2" size="small" type="success" effect="plain">外链</el-tag>
          <el-tag v-else size="small" effect="plain">原创</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusMeta(row.status).type" size="small">{{ statusMeta(row.status).label }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" width="170" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="row.status === 0"
            text
            type="success"
            size="small"
            @click="approve(row)"
          >
            通过
          </el-button>
          <el-button
            v-if="row.status === 0"
            text
            type="danger"
            size="small"
            @click="openReject(row)"
          >
            驳回
          </el-button>
          <el-button text type="primary" size="small" @click="router.push(`/article/${row.articleId}`)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && list.length === 0" description="当前没有符合条件的文章" />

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

    <el-dialog v-model="aggregateVisible" title="录入外部聚合资源" width="620px">
      <p class="dialog-tip">
        链接型收录只保存标题、摘要与原文链接，用户阅读时跳转到原站，不复制原文，避免版权与篇幅限制问题。
      </p>
      <el-form :model="aggregateForm" label-width="100px">
        <el-form-item label="标题" required>
          <el-input v-model="aggregateForm.title" maxlength="120" show-word-limit placeholder="与原站标题保持一致" />
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="aggregateForm.summary" type="textarea" :rows="3" maxlength="200" show-word-limit placeholder="可选；留空时自动生成提示语" />
        </el-form-item>
        <el-form-item label="内容速览">
          <el-input
            v-model="aggregateForm.contentNote"
            type="textarea"
            :rows="4"
            maxlength="1000"
            show-word-limit
            placeholder="每行一条要点，详情页会以列表展示在“阅读原文”上方，例如：&#10;讲清 Vue3 setup 语法糖与响应式原理&#10;给出组合式函数复用逻辑的完整示例"
          />
        </el-form-item>
        <el-form-item label="原文链接" required>
          <el-input v-model="aggregateForm.sourceUrl" placeholder="https://..." />
        </el-form-item>
        <el-form-item label="来源站点">
          <el-select v-model="aggregateForm.sourceId" clearable style="width: 100%" placeholder="请选择来源">
            <el-option v-for="s in sources" :key="s.sourceId" :label="s.sourceName" :value="s.sourceId" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="aggregateForm.categoryId" style="width: 100%" placeholder="请选择分类">
            <el-option v-for="c in CATEGORIES" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="aggregateForm.difficulty" clearable style="width: 100%" placeholder="请选择难度">
            <el-option v-for="d in DIFFICULTIES" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="原作者">
          <el-input v-model="aggregateForm.sourceAuthor" maxlength="40" placeholder="选填，如：张三" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="aggregateVisible = false">取消</el-button>
        <el-button type="primary" :loading="aggregateSubmitting" @click="submitAggregate">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rejectVisible" title="驳回文章" width="460px">
      <p class="dialog-tip">驳回后作者会在个人中心看到驳回理由，请填写具体、可修改的建议。</p>
      <el-input
        v-model="rejectReason"
        type="textarea"
        :rows="4"
        maxlength="200"
        show-word-limit
        placeholder="例如：正文排版混乱，代码块未标注语言；请补充可运行示例后重新提交"
      />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" :loading="submitting" @click="submitReject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { auditArticle, getAdminArticles } from '../../api/admin'
import { adminApi, publicApi } from '../../api'
import { CATEGORIES, DIFFICULTIES, categoryName, difficultyName, statusMeta } from '../../constants'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ status: 0, categoryId: undefined, keyword: '', pageNum: 1, pageSize: 10 })

const rejectVisible = ref(false)
const rejectReason = ref('')
const rejectRow = ref(null)
const submitting = ref(false)

const aggregateVisible = ref(false)
const aggregateSubmitting = ref(false)
const sources = ref([])
const aggregateForm = reactive({
  title: '',
  summary: '',
  contentNote: '',
  sourceUrl: '',
  sourceId: null,
  categoryId: null,
  difficulty: null,
  sourceAuthor: ''
})

async function openAggregate() {
  aggregateVisible.value = true
  if (!sources.value.length) {
    const list = await publicApi.sources()
    sources.value = Array.isArray(list) ? list : []
  }
}

async function submitAggregate() {
  if (!aggregateForm.title.trim() || !aggregateForm.sourceUrl.trim()) {
    ElMessage.warning('请填写标题和原文链接')
    return
  }
  aggregateSubmitting.value = true
  try {
    const data = await adminApi.aggregate({ ...aggregateForm })
    if (!data) return
    ElMessage.success('录入成功，已进入列表')
    aggregateVisible.value = false
    Object.assign(aggregateForm, {
      title: '',
      summary: '',
      contentNote: '',
      sourceUrl: '',
      sourceId: null,
      categoryId: null,
      difficulty: null,
      sourceAuthor: ''
    })
    query.status = 1
    reload()
  } finally {
    aggregateSubmitting.value = false
  }
}

async function load() {
  loading.value = true
  try {
    const res = await getAdminArticles({
      status: query.status,
      categoryId: query.categoryId,
      keyword: query.keyword.trim() || undefined,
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
  query.status = 0
  query.categoryId = undefined
  query.keyword = ''
  reload()
}

async function approve(row) {
  try {
    await ElMessageBox.confirm(`确认通过《${row.title}》的审核吗？`, '审核通过', { type: 'success' })
  } catch (e) {
    return
  }
  const res = await auditArticle(row.articleId, { status: 1 })
  if (res.code !== 200) return
  ElMessage.success('已通过审核')
  load()
}

function openReject(row) {
  rejectRow.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

async function submitReject() {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请填写驳回理由')
    return
  }
  submitting.value = true
  try {
    const res = await auditArticle(rejectRow.value.articleId, {
      status: 2,
      rejectReason: rejectReason.value.trim()
    })
    if (res.code !== 200) return
    ElMessage.success('已驳回')
    rejectVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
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

.push-right {
  margin-left: auto;
}

.title-link {
  color: var(--ink);
  font-weight: 500;
}

.title-link:hover {
  color: var(--brand);
}

.summary {
  margin: 4px 0 0;
  font-size: 12px;
  color: var(--muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.small {
  font-size: 12px;
}

.dialog-tip {
  margin: 0 0 10px;
  font-size: 13px;
  color: var(--muted);
  line-height: 1.7;
}
</style>
