<template>
  <div class="page">
    <el-card shadow="never" class="filter-card">
      <el-form inline :model="filters" @submit.prevent="handleSearch">
        <el-form-item label="关键词">
          <el-input
            v-model="filters.keyword"
            placeholder="按评论内容搜索"
            clearable
            style="width: 260px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" clearable placeholder="全部" style="width: 140px">
            <el-option label="正常" :value="1" />
            <el-option label="已删除" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>&nbsp;搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="list" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="评论者" width="200">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="32" :src="row.userAvatar">
                {{ (row.userName || 'U').charAt(0) }}
              </el-avatar>
              <span>{{ row.userName || '用户' + row.userId }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评论内容" min-width="300" show-overflow-tooltip />
        <el-table-column label="作品 ID" width="100">
          <template #default="{ row }">
            <router-link
              :to="`/literature/${row.literatureId}`"
              target="_blank"
              class="link"
            >#{{ row.literatureId }}</router-link>
          </template>
        </el-table-column>
        <el-table-column label="回复" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.parentId" size="small" type="info">回复</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '正常' : '已删除' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发表时间" width="160" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="danger" size="small" @click="handleDelete(row)">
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { adminListComments, adminDeleteComment } from '@/api/admin'

const loading = ref(false)
const list = ref([])
const total = ref(0)

const filters = reactive({ keyword: '', status: null })
const pagination = reactive({ page: 1, size: 10 })

const fetchList = async () => {
  loading.value = true
  try {
    const res = await adminListComments({
      page: pagination.page,
      size: pagination.size,
      keyword: filters.keyword || undefined,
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

const handleReset = () => {
  filters.keyword = ''
  filters.status = null
  handleSearch()
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定删除该评论吗？此操作不可恢复！`,
      '危险操作', { type: 'error' }
    )
    await adminDeleteComment(row.id)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

onMounted(fetchList)
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 16px; }
.filter-card, .table-card { border: none; border-radius: 12px; }

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.link { color: #6366f1; text-decoration: none; }
.link:hover { text-decoration: underline; }

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
