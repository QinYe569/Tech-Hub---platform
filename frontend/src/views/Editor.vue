<template>
  <div>
    <AppHeader />
    <main class="page-container">
      <div class="editor-head">
        <div>
          <h1 class="page-title">{{ form.articleId ? '编辑文章' : '写文章' }}</h1>
          <p class="page-subtitle">支持富文本排版与代码块，保存草稿后可随时继续编辑</p>
        </div>
        <el-button @click="router.push('/personal?tab=articles')">返回我的文章</el-button>
      </div>

      <el-alert
        v-if="readonly"
        title="当前文章处于待审核或已发布状态，不能直接编辑。待审核请等待审核结果；已发布文章如需修改，请先联系管理员或新建文章。"
        type="warning"
        :closable="false"
        show-icon
        class="readonly-tip"
      />

      <div v-loading="loading" class="panel editor-panel">
        <el-form label-position="top">
          <el-form-item label="文章标题" required>
            <el-input
              v-model="form.title"
              maxlength="200"
              show-word-limit
              size="large"
              placeholder="请输入文章标题"
              :disabled="readonly"
            />
          </el-form-item>

          <div class="meta-row">
            <el-form-item label="技术分类" required>
              <el-select v-model="form.categoryId" placeholder="请选择分类" :disabled="readonly" style="width: 160px">
                <el-option v-for="item in CATEGORIES" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="学习难度" required>
              <el-select v-model="form.difficulty" placeholder="请选择难度" :disabled="readonly" style="width: 140px">
                <el-option v-for="item in DIFFICULTIES" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="可见范围" required>
              <el-radio-group v-model="form.visibility" :disabled="readonly">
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
            <el-button :loading="saving" :disabled="readonly" @click="handleSaveDraft">保存草稿</el-button>
            <el-button type="primary" :loading="publishing" :disabled="readonly" @click="handlePublish">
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
import AppHeader from '../components/AppHeader.vue'
import { getArticleDetail, publishArticle, saveDraft } from '../api/article'
import { CATEGORIES, DIFFICULTIES } from '../constants'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const publishing = ref(false)
const readonly = ref(false)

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
    form.articleId = data.articleId
    form.title = data.title || ''
    form.content = data.content || ''
    form.categoryId = data.categoryId || 2
    form.difficulty = data.difficulty || 2
    form.visibility = Number(data.visibility) === 0 ? 0 : 1
    readonly.value = Number(data.status) === 0 || Number(data.status) === 1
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
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
}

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
</style>
