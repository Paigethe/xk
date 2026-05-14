<template>
  <div class="my-works-container">
    <!-- 导航栏 -->
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="router.push('/home')">文学创作系统</div>
        <nav class="nav">
          <router-link to="/home">首页</router-link>
          <router-link to="/literature">作品库</router-link>
          <router-link to="/create">创作</router-link>
          <router-link to="/my">我的作品</router-link>
        </nav>
        <div class="user-actions">
          <MessageNotification />
          <el-dropdown @command="handleCommand">
            <span class="user-name">
              {{ userStore.user?.nickname || userStore.user?.username }}
              <el-icon><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item
                  v-if="userStore.user?.role === 'ADMIN'"
                  command="admin"
                  divided
                >管理后台</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 主内容 -->
    <main class="main-content">
      <div class="content-section">
        <div class="page-header">
          <h1>我的作品</h1>
          <el-button type="primary" :icon="Plus" @click="router.push('/create')">
            创建新作品
          </el-button>
        </div>

        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="已发布" name="published">
            <div v-loading="loading">
              <el-table :data="worksList" stripe>
                <el-table-column prop="title" label="作品标题" min-width="200" />
                <el-table-column prop="author" label="作者" width="120" />
                <el-table-column prop="category" label="分类" width="100">
                  <template #default="{ row }">
                    <el-tag size="small">{{ row.category }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="type" label="类型" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.type === 'CLASSIC' ? 'danger' : 'primary'" size="small">
                      {{ row.type === 'CLASSIC' ? '经典' : '原创' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="viewCount" label="浏览" width="80" align="center" />
                <el-table-column prop="likeCount" label="点赞" width="80" align="center" />
                <el-table-column prop="commentCount" label="评论" width="80" align="center" />
                <el-table-column label="状态" width="140" align="center">
                  <template #default="{ row }">
                    <el-tooltip
                      v-if="row.auditStatus === 'REJECTED'"
                      :content="row.rejectReason || '未通过审核'"
                      placement="top"
                    >
                      <el-tag type="danger" size="small">审核未通过</el-tag>
                    </el-tooltip>
                    <el-tag
                      v-else-if="row.auditStatus === 'PENDING'"
                      type="warning"
                      size="small"
                    >待审核</el-tag>
                    <el-tag
                      v-else-if="row.isPublished === 1"
                      type="success"
                      size="small"
                    >已发布</el-tag>
                    <el-tag v-else type="info" size="small">草稿</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="创建时间" width="180">
                  <template #default="{ row }">
                    {{ formatTime(row.createTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200" fixed="right">
                  <template #default="{ row }">
                    <el-button link type="primary" @click="viewWork(row.id)">
                      查看
                    </el-button>
                    <el-button link type="primary" @click="editWork(row.id)">
                      编辑
                    </el-button>
                    <el-button link type="danger" @click="deleteWork(row.id)">
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>

              <el-empty v-if="!loading && worksList.length === 0" description="暂无作品" />

              <div class="pagination" v-if="total > 0">
                <el-pagination
                  v-model:current-page="pagination.page"
                  v-model:page-size="pagination.size"
                  :total="total"
                  :page-sizes="[10, 20, 50]"
                  layout="total, sizes, prev, pager, next, jumper"
                  @size-change="fetchWorksList"
                  @current-change="fetchWorksList"
                />
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="草稿箱" name="draft">
            <div v-loading="loading">
              <el-table :data="worksList" stripe>
                <el-table-column prop="title" label="作品标题" min-width="200" />
                <el-table-column prop="author" label="作者" width="120" />
                <el-table-column prop="category" label="分类" width="100">
                  <template #default="{ row }">
                    <el-tag size="small">{{ row.category }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="创建时间" width="180">
                  <template #default="{ row }">
                    {{ formatTime(row.createTime) }}
                  </template>
                </el-table-column>
                <el-table-column prop="updateTime" label="更新时间" width="180">
                  <template #default="{ row }">
                    {{ formatTime(row.updateTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200" fixed="right">
                  <template #default="{ row }">
                    <el-button link type="primary" @click="editWork(row.id)">
                      继续编辑
                    </el-button>
                    <el-button link type="danger" @click="deleteWork(row.id)">
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>

              <el-empty v-if="!loading && worksList.length === 0" description="暂无草稿" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </main>

    <!-- 页脚 -->
    <footer class="footer">
      <p>&copy; 2026 文学创作系统. All rights reserved.</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getMyLiteratureList, deleteLiterature } from '@/api/literature'
import MessageNotification from '@/components/MessageNotification.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const worksList = ref([])
const total = ref(0)
const activeTab = ref('published')

const pagination = reactive({
  page: 1,
  size: 10
})

const fetchWorksList = async () => {
  if (!userStore.user?.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const res = await getMyLiteratureList({
      page: pagination.page,
      size: pagination.size,
      creatorId: userStore.user.userId
    })

    let records = res.data.records || []
    // 根据当前tab过滤数据
    if (activeTab.value === 'published') {
      records = records.filter(item => item.isPublished === 1)
    } else {
      records = records.filter(item => item.isPublished === 0)
    }

    worksList.value = records
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('获取作品列表失败')
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  pagination.page = 1
  fetchWorksList()
}

const viewWork = (id) => {
  router.push(`/literature/${id}`)
}

const editWork = (id) => {
  router.push(`/create?id=${id}`)
}

const deleteWork = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个作品吗？删除后无法恢复', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteLiterature(id)
    ElMessage.success('删除成功')
    fetchWorksList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('退出成功')
      router.push('/home')
      break
  }
}

onMounted(() => {
  fetchWorksList()
})
</script>

<style scoped>
.my-works-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  cursor: pointer;
}

.nav {
  display: flex;
  gap: 30px;
}

.nav a {
  color: #666;
  text-decoration: none;
  transition: color 0.3s;
}

.nav a:hover,
.nav a.router-link-active {
  color: #667eea;
}

.user-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.user-name {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
}

.main-content {
  flex: 1;
}

.content-section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 28px;
  color: #333;
  margin: 0;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.footer {
  background: #f5f5f5;
  padding: 30px 20px;
  text-align: center;
  color: #999;
  margin-top: auto;
}
</style>
