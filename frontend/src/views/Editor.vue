<template>
  <div>
    <main class="page-container">
      <div class="editor-head panel reveal-item">
        <div>
          <h1 class="page-title">{{ form.articleId ? '编辑文章' : '写文章' }}</h1>
          <p class="page-subtitle">支持富文本排版与代码块，保存草稿后可随时继续编辑</p>
        </div>
        <el-button @click="router.push('/personal?tab=articles')">返回我的文章</el-button>
      </div>

      <el-alert
        v-if="form.articleId && (originalStatus === 0 || originalStatus === 1)"
        title="当前文章可以继续修改；保存草稿会转为草稿，提交发布后将重新进入审核，审核期间不再公开展示。"
        type="warning"
        :closable="false"
        show-icon
        class="readonly-tip"
      />

      <div v-loading="loading" class="panel editor-panel reveal-item" style="--stagger: 1">
        <el-form label-position="top">
          <el-form-item label="文章标题" required>
            <el-input
              v-model="form.title"
              maxlength="200"
              show-word-limit
              size="large"
              placeholder="请输入文章标题"
              
            />
          </el-form-item>

          <div class="meta-row">
            <el-form-item label="技术分类" required>
              <el-select v-model="form.categoryId" placeholder="请选择分类"  style="width: 160px">
                <el-option v-for="item in CATEGORIES" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="学习难度" required>
              <el-select v-model="form.difficulty" placeholder="请选择难度"  style="width: 140px">
                <el-option v-for="item in DIFFICULTIES" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="可见范围" required>
              <el-radio-group v-model="form.visibility" >
                <el-radio :value="1">公开</el-radio>
                <el-radio :value="0">私密</el-radio>
              </el-radio-group>
            </el-form-item>
          </div>

          <el-form-item label="文章正文" required>
            <div class="editor-shell">
              <Toolbar :editor="editorRef" :defaultConfig="toolbarConfig" mode="default" class="editor-toolbar" />
              <Editor
                v-model="form.content"
                :defaultConfig="editorConfig"
                mode="default"
                class="editor-content"
                @onCreated="handleCreated"
              />
            </div>
          </el-form-item>
        </el-form>

        <div class="editor-foot">
          <span class="muted">提交发布后文章进入待审核状态，审核通过后才会对外展示。</span>
          <div class="foot-buttons">
            <el-button :loading="saving"  @click="handleSaveDraft">保存草稿</el-button>
            <el-button type="primary" :loading="publishing"  @click="handlePublish">
              提交发布
            </el-button>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref, shallowRef } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import { getArticleDetail, publishArticle, saveDraft } from '../api/article'
import { CATEGORIES, DIFFICULTIES } from '../constants'
import { currentUserId, isAdmin } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const publishing = ref(false)
const originalStatus = ref(null)

const editorRef = shallowRef()
const toolbarConfig = {
  excludeKeys: ['group-video', 'insertVideo', 'uploadVideo']
}
const editorConfig = {
  placeholder: '开始写作：支持标题、列表、表格、代码块等富文本格式……',
  MENU_CONF: {}
}

const form = reactive({
  articleId: null,
  title: '',
  content: '',
  categoryId: 2,
  difficulty: 2,
  visibility: 1
})

function handleCreated(editor) {
  editorRef.value = editor
}

function htmlIsEmpty(html) {
  return !String(html || '')
    .replace(/<[^>]+>/g, '')
    .replace(/&nbsp;/g, '')
    .trim()
}

async function loadArticle(id) {
  loading.value = true
  try {
    const res = await getArticleDetail(id)
    if (res.code !== 200 || !res.data) {
      ElMessage.error('文章不存在或无权访问')
      router.push('/personal?tab=articles')
      return
    }
    const data = res.data
    if (Number(data.authorId) !== currentUserId() && !isAdmin()) {
      ElMessage.error('只能编辑自己的文章')
      router.push('/personal?tab=articles')
      return
    }
    form.articleId = data.articleId
    form.title = data.title || ''
    form.content = data.content || ''
    form.categoryId = data.categoryId || 2
    form.difficulty = data.difficulty || 2
    form.visibility = Number(data.visibility) === 0 ? 0 : 1
    originalStatus.value = Number(data.status)
  } finally {
    loading.value = false
  }
}

function buildPayload() {
  return {
    articleId: form.articleId,
    title: form.title.trim(),
    content: form.content,
    categoryId: form.categoryId,
    difficulty: form.difficulty,
    visibility: form.visibility
  }
}

async function handleSaveDraft() {
  if (!form.title.trim()) {
    ElMessage.warning('文章标题不能为空')
    return
  }
  saving.value = true
  try {
    const res = await saveDraft(buildPayload())
    if (res.code !== 200 || !res.data) return
    form.articleId = res.data.articleId
    ElMessage.success('草稿已保存')
  } finally {
    saving.value = false
  }
}

async function handlePublish() {
  if (!form.title.trim()) {
    ElMessage.warning('文章标题不能为空')
    return
  }
  if (htmlIsEmpty(form.content)) {
    ElMessage.warning('文章正文不能为空')
    return
  }
  if (!form.categoryId || !form.difficulty) {
    ElMessage.warning('请选择技术分类与学习难度')
    return
  }
  publishing.value = true
  try {
    const res = await publishArticle(buildPayload())
    if (res.code !== 200) return
    ElMessage.success('提交成功，等待管理员审核')
    router.push('/personal?tab=articles')
  } finally {
    publishing.value = false
  }
}

onMounted(() => {
  if (route.params.id) {
    loadArticle(route.params.id)
  }
})

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) editor.destroy()
})
</script>

<style scoped>
.editor-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 20px 24px;
  margin-bottom: 16px;
  background: linear-gradient(120deg, rgba(255, 255, 255, 0.82), rgba(239, 246, 255, 0.68));
}

.editor-head .page-subtitle { margin-bottom: 0; }

.readonly-tip {
  margin-bottom: 14px;
}

.editor-panel {
  padding: 22px;
}

.meta-row {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}

.editor-shell {
  width: 100%;
  border: 1px solid var(--line);
  border-radius: 8px;
  overflow: hidden;
}

.editor-toolbar {
  border-bottom: 1px solid var(--line);
  background: #fafafa;
}

.editor-content {
  height: 440px;
  overflow-y: auto;
}

.editor-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--line);
  flex-wrap: wrap;
}

.foot-buttons {
  display: flex;
  gap: 10px;
}

@media (max-width: 720px) {
  .editor-content {
    height: 360px;
  }
}

.editor-panel { padding: 26px; }
.editor-panel :deep(.el-form-item__label) { color: var(--ink); font-weight: 600; }
.meta-row {
  gap: 22px;
  padding: 16px 18px 0;
  margin-bottom: 20px;
  border: 1px solid rgba(148, 163, 184, 0.14);
  border-radius: 14px;
  background: rgba(248, 250, 252, 0.58);
}
.meta-row .el-form-item { margin-bottom: 16px; }
.editor-shell {
  border: 1px solid rgba(148, 163, 184, 0.24);
  border-radius: 12px;
  box-shadow: 0 10px 28px rgba(51, 65, 85, 0.06);
}
.editor-toolbar {
  position: relative;
  z-index: 2;
  background: rgba(248, 250, 252, 0.92);
  backdrop-filter: blur(12px);
}
.editor-content { background: rgba(255, 255, 255, 0.9); }
.editor-content :deep(.w-e-text-container) { background: rgba(255, 255, 255, 0.9); }
.editor-foot {
  margin-top: 22px;
  padding: 16px;
  border: 1px solid rgba(148, 163, 184, 0.14);
  border-radius: 12px;
  background: rgba(248, 250, 252, 0.64);
}
.editor-foot .el-button { min-width: 104px; }
.readonly-tip { border-radius: 12px; }

@media (max-width: 720px) {
  .editor-head { align-items: flex-start; padding: 18px; }
  .editor-panel { padding: 16px; }
  .meta-row { gap: 12px; padding: 14px 14px 0; }
  .foot-buttons { width: 100%; }
  .foot-buttons .el-button { flex: 1; }
}
</style>
