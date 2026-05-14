<template>
  <div class="page">
    <el-card shadow="never" class="filter-card">
      <el-form inline :model="filters" @submit.prevent="handleSearch">
        <el-form-item label="关键词">
          <el-input
            v-model="filters.keyword"
            placeholder="用户名/昵称/邮箱"
            clearable
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="filters.role" clearable placeholder="全部" style="width: 140px">
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" clearable placeholder="全部" style="width: 140px">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>&nbsp;搜索
          </el-button>
          <el-button @click="handleResetFilters">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="list" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="用户" min-width="220">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="36" :src="row.avatar">
                {{ (row.nickname || row.username || 'U').charAt(0) }}
              </el-avatar>
              <div>
                <div class="name">{{ row.nickname || row.username }}</div>
                <div class="sub">@{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" size="small">
              {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="160" />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 1"
              link
              type="warning"
              size="small"
              :disabled="row.id === userStore.user?.userId"
              @click="handleStatus(row, 0)"
            >
              禁用
            </el-button>
            <el-button
              v-else
              link
              type="success"
              size="small"
              @click="handleStatus(row, 1)"
            >
              启用
            </el-button>
            <el-button
              link
              type="primary"
              size="small"
              :disabled="row.id === userStore.user?.userId"
              @click="handleRole(row)"
            >
              {{ row.role === 'ADMIN' ? '降为用户' : '升为管理员' }}
            </el-button>
            <el-button link type="info" size="small" @click="handleResetPassword(row)">
              重置密码
            </el-button>
            <el-button
              link
              type="danger"
              size="small"
              :disabled="row.id === userStore.user?.userId || row.role === 'ADMIN'"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="fetchList"
          @current-change="fetchList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  adminListUsers, adminUpdateUserStatus,
  adminUpdateUserRole, adminResetPassword, adminDeleteUser
} from '@/api/admin'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const list = ref([])
const total = ref(0)

const filters = reactive({
  keyword: '',
  role: '',
  status: null
})

const pagination = reactive({ page: 1, size: 10 })

const fetchList = async () => {
  loading.value = true
  try {
    const res = await adminListUsers({
      page: pagination.page,
      size: pagination.size,
      keyword: filters.keyword || undefined,
      role: filters.role || undefined,
      status: filters.status
    })
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchList()
}

const handleResetFilters = () => {
  filters.keyword = ''
  filters.role = ''
  filters.status = null
  handleSearch()
}

const handleStatus = async (row, status) => {
  try {
    await ElMessageBox.confirm(
      `确定要${status === 1 ? '启用' : '禁用'}用户「${row.nickname || row.username}」吗？`,
      '确认', { type: 'warning' }
    )
    await adminUpdateUserStatus(row.id, status)
    ElMessage.success('操作成功')
    fetchList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

const handleRole = async (row) => {
  const newRole = row.role === 'ADMIN' ? 'USER' : 'ADMIN'
  try {
    await ElMessageBox.confirm(
      `确定要将用户「${row.nickname || row.username}」${newRole === 'ADMIN' ? '升级为管理员' : '降级为普通用户'}吗？`,
      '确认', { type: 'warning' }
    )
    await adminUpdateUserRole(row.id, newRole)
    ElMessage.success('角色更新成功')
    fetchList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

const handleResetPassword = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要重置用户「${row.nickname || row.username}」的密码吗？将重置为默认密码。`,
      '确认', { type: 'warning' }
    )
    const res = await adminResetPassword(row.id)
    ElMessageBox.alert(
      `密码已重置为：${res.data.newPassword}`,
      '重置成功', { type: 'success' }
    )
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户「${row.nickname || row.username}」吗？此操作不可恢复！`,
      '危险操作', { type: 'error' }
    )
    await adminDeleteUser(row.id)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

// 上面的 handleReset 变量重名了，分开命名
watch(() => route.query.status, (v) => {
  if (v !== undefined) {
    filters.status = v === '' ? null : Number(v)
    handleSearch()
  }
}, { immediate: true })

onMounted(() => {
  // 支持 URL query 预设过滤
  if (route.query.status !== undefined) {
    filters.status = Number(route.query.status)
  }
  fetchList()
})
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 16px; }
.filter-card, .table-card { border: none; border-radius: 12px; }

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.user-cell .name { font-weight: 500; color: #111827; }
.user-cell .sub { font-size: 12px; color: #9ca3af; }

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
