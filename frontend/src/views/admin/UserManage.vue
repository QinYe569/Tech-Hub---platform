<template>
  <div class="panel admin-page">
    <div class="toolbar">
      <el-input
        v-model="query.keyword"
        placeholder="按用户名 / 昵称 / 邮箱搜索"
        clearable
        style="width: 260px"
        @keyup.enter="reload"
      />
      <el-select v-model="query.accountStatus" placeholder="全部账号状态" clearable style="width: 150px" @change="reload">
        <el-option label="启用" :value="0" />
        <el-option label="禁用" :value="1" />
      </el-select>
      <el-select v-model="query.role" placeholder="全部角色" clearable style="width: 140px" @change="reload">
        <el-option label="普通用户" :value="0" />
        <el-option label="管理员" :value="1" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
      <el-button text @click="reset">重置</el-button>
    </div>

    <el-table v-loading="loading" :data="list" row-key="userId" style="width: 100%">
      <el-table-column prop="userId" label="ID" width="80" align="center" />
      <el-table-column prop="username" label="用户名" width="140" />
      <el-table-column label="昵称" width="130">
        <template #default="{ row }">{{ row.nickname || '—' }}</template>
      </el-table-column>
      <el-table-column label="邮箱" min-width="170">
        <template #default="{ row }">{{ row.email || '—' }}</template>
      </el-table-column>
      <el-table-column label="角色" width="110">
        <template #default="{ row }">
          <el-tag :type="roleMeta(row.role).type" size="small" effect="plain">{{ roleMeta(row.role).label }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="账号状态" width="100">
        <template #default="{ row }">
          <el-tag :type="accountStatusMeta(row.accountStatus).type" size="small">
            {{ accountStatusMeta(row.accountStatus).label }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="articleCount" label="文章数" width="90" align="right" />
      <el-table-column prop="createTime" label="注册时间" width="170" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="Number(row.role) !== 1"
            text
            :type="Number(row.accountStatus) === 0 ? 'danger' : 'success'"
            size="small"
            @click="toggleStatus(row)"
          >
            {{ Number(row.accountStatus) === 0 ? '禁用账号' : '启用账号' }}
          </el-button>
          <span v-else class="muted small">管理员账号</span>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && list.length === 0" description="没有符合条件的用户" />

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
import { getAdminUsers, updateUserStatus } from '../../api/admin'
import { accountStatusMeta, roleMeta } from '../../constants'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ keyword: '', accountStatus: undefined, role: undefined, pageNum: 1, pageSize: 10 })

async function load() {
  loading.value = true
  try {
    const res = await getAdminUsers({
      keyword: query.keyword.trim() || undefined,
      accountStatus: query.accountStatus,
      role: query.role,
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
  query.accountStatus = undefined
  query.role = undefined
  reload()
}

onMounted(load)

async function toggleStatus(row) {
  const target = Number(row.accountStatus) === 0 ? 1 : 0
  const actionText = target === 1 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(
      `确认${actionText}用户「${row.username}」吗？${target === 1 ? '禁用后该用户将无法登录和发表内容。' : ''}`,
      `${actionText}账号`,
      { type: 'warning' }
    )
  } catch (e) {
    return
  }
  const res = await updateUserStatus(row.userId, target)
  if (res.code !== 200) return
  row.accountStatus = res.data.accountStatus
  ElMessage.success(`已${actionText}该账号`)
}
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 14px;
}

.small {
  font-size: 12px;
}
</style>
