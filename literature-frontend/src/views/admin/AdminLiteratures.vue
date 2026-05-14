<template>
  <div class="page">
    <!-- 审核状态 Tab -->
    <el-card shadow="never" class="tab-card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="ALL" />
        <el-tab-pane name="PENDING">
          <template #label>
            待审核
            <el-badge v-if="pendingCount > 0" :value="pendingCount" :max="99" class="tab-badge" />
          </template>
        </el-tab-pane>
        <el-tab-pane label="已通过" name="APPROVED" />
        <el-tab-pane label="已拒绝" name="REJECTED" />
      </el-tabs>
    </el-card>

    <!-- 过滤器 -->
    <el-card shadow="never" class="filter-card">
      <el-form inline :model="filters" @submit.prevent="handleSearch">
        <el-form-item label="关键词">
          <el-input
            v-model="filters.keyword"
            placeholder="标题/作者/简介"
            clearable
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="filters.type" clearable placeholder="全部" style="width: 140px">
            <el-option label="经典" value="CLASSIC" />
            <el-option label="原创" value="ORIGINAL" />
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

    <!-- 列表 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="list" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="封面" width="80">
          <template #default="{ row }">
            <el-image
              v-if="row.coverImage"
              :src="row.coverImage"
              style="width: 44px; height: 60px; border-radius: 4px"
              fit="cover"
            />
            <span v-else class="placeholder">-</span>
          </template>
        </el-table-column>
        <el-table-column label="标题" min-width="200">
          <template #default="{ row }">
            <div class="title-cell">
              <div class="t">{{ row.title }}</div>
              <div class="sub">{{ row.author }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.type === 'CLASSIC' ? 'warning' : 'success'">
              {{ row.type === 'CLASSIC' ? '经典' : '原创' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="90" />
        <el-table-column label="审核状态" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="statusColor(row.auditStatus)">
              {{ statusLabel(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="数据" width="160">
          <template #default="{ row }">
            <div class="stats">
              <span>👁 {{ row.viewCount || 0 }}</span>
              <span>👍 {{ row.likeCount || 0 }}</span>
              <span>💬 {{ row.commentCount || 0 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button
              v-if="row.auditStatus === 'PENDING'"
              link
              type="success"
              size="small"
              @click="handleApprove(row)"
            >通过</el-button>
            <el-button
              v-if="row.auditStatus === 'PENDING'"
              link
              type="warning"
              size="small"
              @click="handleReject(row)"
            >拒绝</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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

    <!-- 查看详情 -->
    <el-dialog v-model="viewVisible" title="作品详情" width="800px">
      <div v-if="current" class="detail">
        <h2>{{ current.title }}</h2>
        <p class="meta">
          <span>作者：{{ current.author }}</span>
          <el-divider direction="vertical" />
          <span>分类：{{ current.category }}</span>
          <el-divider direction="vertical" />
          <span>{{ current.createTime }}</span>
        </p>
        <el-alert
          v-if="current.auditStatus === 'REJECTED'"
          :title="'拒绝原因：' + current.rejectReason"
          type="error"
          :closable="false"
        />
        <p class="desc">{{ current.description }}</p>
        <div class="content-preview">{{ current.content }}</div>
      </div>
    </el-dialog>

    <!-- 拒绝对话框 -->
    <el-dialog v-model="rejectVisible" title="拒绝作品" width="500px">
      <el-form :model="rejectForm" label-width="80px">
        <el-form-item label="作品">
          <span>{{ rejectTarget?.title }}</span>
        </el-form-item>
        <el-form-item label="拒绝原因" required>
          <el-input
            v-model="rejectForm.rejectReason"
            type="textarea"
            :rows="4"
            placeholder="请填写拒绝原因，将发送给作者"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="warning" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import {
  adminListLiteratures, adminAuditLiterature,
  adminDeleteLiterature, adminOverview
} from '@/api/admin'

const route = useRoute()

const activeTab = ref('PENDING')
const pendingCount = ref(0)
const loading = ref(false)
const list = ref([])
const total = ref(0)

const filters = reactive({ keyword: '', type: '' })
const pagination = reactive({ page: 1, size: 10 })

const viewVisible = ref(false)
const current = ref(null)

const rejectVisible = ref(false)
const rejectTarget = ref(null)
const rejectForm = reactive({ rejectReason: '' })

const statusLabel = (s) => ({ PENDING: '待审核', APPROVED: '已通过', REJECTED: '已拒绝' }[s] || s)
const statusColor = (s) => ({ PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }[s] || 'info')

const fetchList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      keyword: filters.keyword || undefined,
      type: filters.type || undefined
    }
    if (activeTab.value !== 'ALL') params.auditStatus = activeTab.value
    const res = await adminListLiteratures(params)
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadPendingCount = async () => {
  try {
    const res = await adminOverview()
    pendingCount.value = res.data.pendingLiteratures || 0
  } catch (e) {}
}

const handleTabChange = () => {
  pagination.page = 1
  fetchList()
}

const handleSearch = () => {
  pagination.page = 1
  fetchList()
}

const handleReset = () => {
  filters.keyword = ''
  filters.type = ''
  handleSearch()
}

const handleView = (row) => {
  current.value = row
  viewVisible.value = true
}

const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm(`确定通过作品「${row.title}」的审核吗？`, '审核通过', { type: 'success' })
    await adminAuditLiterature(row.id, { decision: 'APPROVED' })
    ElMessage.success('审核通过')
    fetchList()
    loadPendingCount()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

const handleReject = (row) => {
  rejectTarget.value = row
  rejectForm.rejectReason = ''
  rejectVisible.value = true
}

const confirmReject = async () => {
  if (!rejectForm.rejectReason.trim()) {
    ElMessage.warning('请填写拒绝原因')
    return
  }
  try {
    await adminAuditLiterature(rejectTarget.value.id, {
      decision: 'REJECTED',
      rejectReason: rejectForm.rejectReason
    })
    ElMessage.success('已拒绝')
    rejectVisible.value = false
    fetchList()
    loadPendingCount()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定删除作品「${row.title}」吗？此操作不可恢复！`,
      '危险操作', { type: 'error' }
    )
    await adminDeleteLiterature(row.id)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

onMounted(() => {
  if (route.query.auditStatus) {
    activeTab.value = route.query.auditStatus
  }
  fetchList()
  loadPendingCount()
})
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 16px; }
.tab-card, .filter-card, .table-card { border: none; border-radius: 12px; }
.tab-card :deep(.el-card__body) { padding-bottom: 0; }

.tab-badge { margin-left: 6px; }

.placeholder { color: #d1d5db; }
.title-cell .t { font-weight: 500; color: #111827; }
.title-cell .sub { font-size: 12px; color: #9ca3af; margin-top: 2px; }

.stats { display: flex; gap: 10px; font-size: 12px; color: #6b7280; }

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.detail h2 { margin: 0 0 10px; color: #111827; }
.detail .meta { color: #6b7280; margin-bottom: 12px; }
.detail .desc {
  background: #f9fafb;
  padding: 12px;
  border-radius: 8px;
  margin: 12px 0;
  color: #374151;
}
.content-preview {
  max-height: 400px;
  overflow-y: auto;
  padding: 16px;
  background: #f9fafb;
  border-radius: 8px;
  white-space: pre-wrap;
  line-height: 1.8;
  color: #374151;
}
</style>
