<template>
  <div class="create-page">
    <el-card>
      <template #header><strong>{{ isEdit ? '编辑文章' : '发表新文章' }}</strong></template>
      <el-form :model="form" label-width="100px" ref="formRef">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="请输入标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 200px;">
            <el-option v-for="c in categories" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="form.difficulty" placeholder="选择难度" clearable style="width: 200px;">
            <el-option label="入门" :value="1" />
            <el-option label="进阶" :value="2" />
            <el-option label="高阶" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="可见性">
          <el-radio-group v-model="form.visibility">
            <el-radio :label="1">公开分享</el-radio>
            <el-radio :label="0">仅自己可见</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="正文内容" required>
          <div style="border: 1px solid #dcdfe6; border-radius: 4px; width: 100%;">
            <Toolbar :editor="editorRef" :default-config="toolbarConfig" :mode="'default'" style="border-bottom: 1px solid #dcdfe6;" />
            <Editor
              v-model="form.content"
              :default-config="editorConfig"
              :mode="'default'"
              style="height: 420px; overflow-y: auto;"
              @on-created="handleCreated"
            />
          </div>
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="form.summary" type="textarea" :rows="3" placeholder="自动截取正文前200字，也可手动填写" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit" :loading="saving">发布</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, shallowRef, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import { publicApi, articleApi } from '../api'

const route = useRoute()
const router = useRouter()
const isEdit = !!route.query.id
const categories = ref([])
const saving = ref(false)
const formRef = ref(null)

const form = reactive({
  articleId: null,
  title: '',
  categoryId: null,
  difficulty: null,
  visibility: 1,
  content: '',
  contentFormat: 1,
  summary: ''
})

// 富文本编辑器配置
const editorRef = shallowRef()
const toolbarConfig = { excludeKeys: ['uploadVideo', 'uploadImage'] }
const editorConfig = { placeholder: '开始撰写你的技术文章...', MENU_CONF: {} }

function handleCreated(editor) { editorRef.value = editor }

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) editor.destroy()
})

async function load() {
  categories.value = await publicApi.categories()
  if (isEdit) {
    const detail = await publicApi.detail(route.query.id)
    form.articleId = detail.articleId
    form.title = detail.title
    form.categoryId = detail.categoryId
    form.difficulty = detail.difficulty
    form.visibility = detail.visibility
    form.content = detail.content || ''
    form.summary = detail.summary || ''
  }
}

async function submit() {
  if (!form.title.trim()) { ElMessage.warning('请输入标题'); return }
  if (!form.content.trim()) { ElMessage.warning('请输入正文'); return }
  saving.value = true
  try {
    if (isEdit) {
      await articleApi.update({ ...form, articleId: Number(form.articleId) })
      ElMessage.success('更新成功')
    } else {
      const created = await articleApi.create({ ...form })
      ElMessage.success('发布成功')
    }
    router.push('/my')
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
:deep(.w-e-text-container) {
  background: #fff !important;
  border-radius: 0 0 var(--radius-sm) var(--radius-sm);
}
:deep(.w-e-toolbar) { background: #f8fafc !important; }
.create-page :deep(.el-card__header) {
  background: linear-gradient(135deg, rgba(59,130,246,0.04), rgba(139,92,246,0.04));
  font-weight: 600;
}
</style>
