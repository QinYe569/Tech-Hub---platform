<template>
  <div class="panel taxonomy-panel admin-page">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="技术分类" name="categories">
        <div class="toolbar">
          <el-button type="primary" @click="openCategoryDialog()">新增分类</el-button>
        </div>
        <el-table v-loading="categoryLoading" :data="categories" row-key="categoryId" style="width: 100%">
          <el-table-column prop="categoryId" label="ID" width="80" align="center" />
          <el-table-column prop="categoryName" label="分类名称" min-width="180" />
          <el-table-column prop="sortNo" label="排序" width="100" align="right" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="Number(row.status) === 1 ? 'success' : 'info'" size="small">
                {{ Number(row.status) === 1 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button text type="primary" size="small" @click="openCategoryDialog(row)">编辑</el-button>
              <el-button text type="danger" size="small" @click="removeCategory(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!categoryLoading && categories.length === 0" description="暂无分类" />
      </el-tab-pane>

      <el-tab-pane label="内容来源" name="sources">
        <div class="toolbar">
          <el-button type="primary" @click="openSourceDialog()">新增来源</el-button>
          <span class="muted small">来源仅用于人工录入外部资源，不启用自动抓取。</span>
        </div>
        <el-table v-loading="sourceLoading" :data="sources" row-key="sourceId" style="width: 100%">
          <el-table-column prop="sourceId" label="ID" width="70" align="center" />
          <el-table-column prop="sourceName" label="来源名称" width="120" />
          <el-table-column prop="sourceDomain" label="站点域名" min-width="140" />
          <el-table-column prop="baseUrl" label="站点首页" min-width="190" show-overflow-tooltip />
          <el-table-column prop="searchUrl" label="站内检索模板" min-width="210" show-overflow-tooltip>
            <template #default="{ row }">{{ row.searchUrl || '—' }}</template>
          </el-table-column>
          <el-table-column label="图标" min-width="130" show-overflow-tooltip>
            <template #default="{ row }">{{ row.icon || '—' }}</template>
          </el-table-column>
          <el-table-column label="描述" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">{{ row.description || '—' }}</template>
          </el-table-column>
          <el-table-column prop="sortNo" label="排序" width="80" align="right" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="Number(row.status) === 1 ? 'success' : 'info'" size="small">
                {{ Number(row.status) === 1 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button text type="primary" size="small" @click="openSourceDialog(row)">编辑</el-button>
              <el-button text type="danger" size="small" @click="removeSource(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!sourceLoading && sources.length === 0" description="暂无内容来源" />
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="categoryDialogVisible" :title="categoryForm.categoryId ? '编辑分类' : '新增分类'" width="440px">
      <el-form :model="categoryForm" label-width="90px">
        <el-form-item label="分类名称" required>
          <el-input v-model="categoryForm.categoryName" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="排序号">
          <el-input-number v-model="categoryForm.sortNo" :min="0" :max="9999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="categoryForm.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCategory">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="sourceDialogVisible" :title="sourceForm.sourceId ? '编辑来源' : '新增来源'" width="620px">
      <el-form :model="sourceForm" label-width="100px">
        <el-form-item label="来源名称" required>
          <el-input v-model="sourceForm.sourceName" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="站点域名" required>
          <el-input v-model="sourceForm.sourceDomain" maxlength="100" placeholder="例如 juejin.cn" />
        </el-form-item>
        <el-form-item label="站点首页">
          <el-input v-model="sourceForm.baseUrl" maxlength="500" placeholder="https://" />
        </el-form-item>
        <el-form-item label="检索模板">
          <el-input
            v-model="sourceForm.searchUrl"
            maxlength="500"
            placeholder="https://so.csdn.net/so/search?q={keyword}"
          />
          <div class="muted small" style="line-height: 1.6">
            用 {keyword} 作为关键词占位符，搜索页会据此生成“站外搜索”跳转链接；站点无检索页可留空。
          </div>
        </el-form-item>
        <el-form-item label="图标地址">
          <el-input v-model="sourceForm.icon" maxlength="500" placeholder="来源图标 URL（选填）" />
        </el-form-item>
        <el-form-item label="来源描述">
          <el-input v-model="sourceForm.description" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="排序号">
          <el-input-number v-model="sourceForm.sortNo" :min="0" :max="9999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="sourceForm.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sourceDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitSource">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '../../api'

const activeTab = ref('categories')
const categories = ref([])
const sources = ref([])
const categoryLoading = ref(false)
const sourceLoading = ref(false)
const submitting = ref(false)
const categoryDialogVisible = ref(false)
const sourceDialogVisible = ref(false)

const categoryForm = reactive({ categoryId: null, categoryName: '', parentId: 0, sortNo: 0, status: 1 })
const sourceForm = reactive({
  sourceId: null,
  sourceName: '',
  sourceDomain: '',
  sourceType: 1,
  baseUrl: '',
  searchUrl: '',
  icon: '',
  description: '',
  sortNo: 0,
  allowAutoFetch: 0,
  policyNote: '',
  status: 1
})

async function loadCategories() {
  categoryLoading.value = true
  try {
    categories.value = await adminApi.categories() || []
  } finally {
    categoryLoading.value = false
  }
}

async function loadSources() {
  sourceLoading.value = true
  try {
    sources.value = await adminApi.sources() || []
  } finally {
    sourceLoading.value = false
  }
}

function openCategoryDialog(row) {
  Object.assign(categoryForm, row || { categoryId: null, categoryName: '', parentId: 0, sortNo: 0, status: 1 })
  categoryDialogVisible.value = true
}

async function submitCategory() {
  if (!categoryForm.categoryName.trim()) {
    ElMessage.warning('请输入分类名称')
    return
  }
  submitting.value = true
  try {
    const payload = { ...categoryForm, categoryName: categoryForm.categoryName.trim() }
    await (payload.categoryId ? adminApi.updateCategory(payload) : adminApi.createCategory(payload))
    ElMessage.success('分类已保存')
    categoryDialogVisible.value = false
    await loadCategories()
  } finally {
    submitting.value = false
  }
}

async function removeCategory(row) {
  try {
    await ElMessageBox.confirm(`确认删除分类“${row.categoryName}”吗？`, '删除分类', { type: 'warning' })
  } catch (e) {
    return
  }
  await adminApi.deleteCategory(row.categoryId)
  ElMessage.success('分类已删除')
  await loadCategories()
}

function openSourceDialog(row) {
  Object.assign(sourceForm, row || {
    sourceId: null,
    sourceName: '',
    sourceDomain: '',
    sourceType: 1,
    baseUrl: '',
    searchUrl: '',
    icon: '',
    description: '',
    sortNo: 0,
    allowAutoFetch: 0,
    policyNote: '',
    status: 1
  })
  sourceDialogVisible.value = true
}

async function submitSource() {
  if (!sourceForm.sourceName.trim() || !sourceForm.sourceDomain.trim()) {
    ElMessage.warning('请输入来源名称和站点域名')
    return
  }
  submitting.value = true
  try {
    const payload = {
      ...sourceForm,
      sourceName: sourceForm.sourceName.trim(),
      sourceDomain: sourceForm.sourceDomain.trim(),
      allowAutoFetch: 0
    }
    await (payload.sourceId ? adminApi.updateSource(payload) : adminApi.createSource(payload))
    ElMessage.success('来源已保存')
    sourceDialogVisible.value = false
    await loadSources()
  } finally {
    submitting.value = false
  }
}

async function removeSource(row) {
  try {
    await ElMessageBox.confirm(`确认删除来源“${row.sourceName}”吗？`, '删除来源', { type: 'warning' })
  } catch (e) {
    return
  }
  await adminApi.deleteSource(row.sourceId)
  ElMessage.success('来源已删除')
  await loadSources()
}

onMounted(() => {
  loadCategories()
  loadSources()
})
</script>

<style scoped>
.taxonomy-panel {
  padding: 8px 20px 20px;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.small {
  font-size: 12px;
}
</style>
