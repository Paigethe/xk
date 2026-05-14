<template>
  <div class="literature-container">
    <!-- 导航栏 -->
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="router.push('/home')">
          <span class="logo-text">文学</span>
          <span class="logo-highlight">创作</span>
        </div>
        <nav class="nav">
          <router-link to="/home">首页</router-link>
          <router-link to="/literature">作品库</router-link>
          <router-link v-if="userStore.isLoggedIn" to="/create">创作</router-link>
          <router-link v-if="userStore.isLoggedIn" to="/my">我的作品</router-link>
        </nav>
        <div class="user-actions">
          <template v-if="userStore.isLoggedIn">
            <MessageNotification />
            <el-dropdown @command="handleCommand">
              <span class="user-name">
                <el-avatar :size="32" :src="userStore.user?.avatar">
                  {{ (userStore.user?.nickname || userStore.user?.username)?.charAt(0) }}
                </el-avatar>
                <span class="name-text">{{ userStore.user?.nickname || userStore.user?.username }}</span>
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
          </template>
          <template v-else>
            <router-link to="/login" class="login-btn">登录</router-link>
            <router-link to="/register" class="register-btn">注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容 -->
    <main class="main-content">
      <!-- Banner Section -->
      <div class="banner">
        <div class="banner-background"></div>
        <div class="banner-content">
          <h1 class="banner-title">
            <span class="title-text">探索</span>
            <span class="title-highlight">作品库</span>
          </h1>
          <p class="banner-subtitle">发现经典与原创的精彩作品</p>
        </div>
        <div class="banner-wave">
          <svg viewBox="0 0 1440 120" xmlns="http://www.w3.org/2000/svg">
            <path d="M0,64L48,69.3C96,75,192,85,288,80C384,75,480,53,576,48C672,43,768,53,864,58.7C960,64,1056,64,1152,58.7C1248,53,1344,43,1392,37.3L1440,32L1440,120L1392,120C1344,120,1248,120,1152,120C1056,120,960,120,864,120C768,120,672,120,576,120C480,120,384,120,288,120C192,120,96,120,48,120L0,120Z" fill="white"/>
          </svg>
        </div>
      </div>

      <div class="content-section">
        <div class="filter-bar">
          <h1>精选作品</h1>
          <div class="filters">
            <el-select v-model="filters.type" placeholder="作品类型" clearable @change="handleSearch" class="filter-select">
              <el-option label="全部" value=""></el-option>
              <el-option label="经典名著" value="CLASSIC"></el-option>
              <el-option label="原创作品" value="ORIGINAL"></el-option>
            </el-select>
            <el-select v-model="filters.category" placeholder="作品分类" clearable @change="handleSearch" class="filter-select">
              <el-option label="全部" value=""></el-option>
              <el-option label="小说" value="小说"></el-option>
              <el-option label="散文" value="散文"></el-option>
              <el-option label="诗歌" value="诗歌"></el-option>
              <el-option label="戏剧" value="戏剧"></el-option>
            </el-select>
            <el-input
              v-model="filters.keyword"
              placeholder="搜索作品标题、作者"
              clearable
              @clear="handleSearch"
              @keyup.enter="handleSearch"
              class="search-input"
            >
              <template #prefix>
                <el-icon><search /></el-icon>
              </template>
            </el-input>
          </div>
        </div>

        <div v-loading="loading" class="literature-grid">
          <div
            v-for="item in literatureList"
            :key="item.id"
            class="literature-card"
            @click="viewDetail(item.id)"
          >
            <div class="card-image-wrapper">
              <img :src="item.coverImage || 'https://via.placeholder.com/300x400'" :alt="item.title" class="card-image">
              <div class="card-overlay">
                <el-button type="primary" circle size="large" class="view-btn">
                  <el-icon><view /></el-icon>
                </el-button>
              </div>
              <div class="card-type-badge" :class="item.type.toLowerCase()">
                {{ item.type === 'ORIGINAL' ? '原创' : '经典' }}
              </div>
            </div>
            <div class="card-body">
              <h3 class="card-title">{{ item.title }}</h3>
              <p class="card-author"><el-icon><user /></el-icon> {{ item.author }}</p>
              <p class="card-description">{{ item.description }}</p>
              <div class="card-stats">
                <span class="stat-item">
                  <el-icon><view /></el-icon>
                  {{ formatNumber(item.viewCount) }}
                </span>
                <span class="stat-item">
                  <el-icon><star /></el-icon>
                  {{ formatNumber(item.likeCount) }}
                </span>
                <span class="stat-item">
                  <el-icon><chat-line-round /></el-icon>
                  {{ formatNumber(item.commentCount) }}
                </span>
              </div>
              <div class="card-tags">
                <el-tag size="small" type="info">{{ item.category }}</el-tag>
              </div>
            </div>
          </div>

          <el-empty v-if="!loading && literatureList.length === 0" description="暂无作品" />

          <div class="pagination" v-if="total > 0">
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.size"
              :total="total"
              :page-sizes="[12, 24, 48]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchLiteratureList"
              @current-change="fetchLiteratureList"
              background
            />
          </div>
        </div>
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
import { ElMessage } from 'element-plus'
import { ArrowDown, Search, View, Star, ChatLineRound, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getLiteratureList } from '@/api/literature'
import MessageNotification from '@/components/MessageNotification.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const literatureList = ref([])
const total = ref(0)

const filters = reactive({
  type: '',
  category: '',
  keyword: ''
})

const pagination = reactive({
  page: 1,
  size: 12
})

const formatNumber = (num) => {
  if (!num) return 0
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  } else if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return num
}

const fetchLiteratureList = async () => {
  loading.value = true
  try {
    const res = await getLiteratureList({
      page: pagination.page,
      size: pagination.size,
      type: filters.type,
      category: filters.category,
      keyword: filters.keyword
    })
    literatureList.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('获取作品列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchLiteratureList()
}

const viewDetail = (id) => {
  router.push(`/literature/${id}`)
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
  fetchLiteratureList()
})
</script>

<style scoped>
.literature-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* Header */
.header {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 30px;
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  font-size: 24px;
  font-weight: bold;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
}

.logo-text {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.logo-highlight {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.nav {
  display: flex;
  gap: 40px;
}

.nav a {
  color: #666;
  text-decoration: none;
  font-size: 16px;
  font-weight: 500;
  transition: all 0.3s;
  position: relative;
}

.nav a::after {
  content: '';
  position: absolute;
  bottom: -5px;
  left: 0;
  width: 0;
  height: 2px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  transition: width 0.3s;
}

.nav a:hover::after,
.nav a.router-link-active::after {
  width: 100%;
}

.nav a:hover,
.nav a.router-link-active {
  color: #667eea;
}

.user-actions {
  display: flex;
  gap: 20px;
  align-items: center;
}

.login-btn,
.register-btn {
  padding: 8px 24px;
  border-radius: 20px;
  text-decoration: none;
  transition: all 0.3s;
  font-weight: 500;
}

.login-btn {
  color: #667eea;
  border: 2px solid #667eea;
}

.login-btn:hover {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: transparent;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.register-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.user-name {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 5px 15px;
  border-radius: 20px;
  transition: all 0.3s;
}

.user-name:hover {
  background: #f5f5f5;
}

.name-text {
  font-weight: 500;
  color: #333;
}

/* Main Content */
.main-content {
  flex: 1;
}

/* Banner */
.banner {
  position: relative;
  height: 300px;
  overflow: hidden;
}

.banner-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  background-size: 200% 200%;
  animation: bgShift 10s ease infinite;
}

@keyframes bgShift {
  0%, 100% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

.banner-content {
  position: relative;
  z-index: 1;
  max-width: 1400px;
  margin: 0 auto;
  padding: 80px 30px 0;
  text-align: center;
  color: white;
}

.banner-title {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 15px;
  animation: fadeInUp 0.8s ease;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.title-text {
  display: inline-block;
  animation: slideInLeft 0.8s ease;
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.title-highlight {
  display: inline-block;
  margin-left: 15px;
  animation: slideInRight 0.8s ease;
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.banner-subtitle {
  font-size: 20px;
  opacity: 0.9;
  animation: fadeInUp 1s ease;
}

.banner-wave {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  line-height: 0;
  animation: wave 8s ease-in-out infinite;
}

@keyframes wave {
  0%, 100% {
    transform: translateX(0);
  }
  50% {
    transform: translateX(-20px);
  }
}

/* Content Section */
.content-section {
  max-width: 1400px;
  margin: 0 auto;
  padding: 40px 30px;
}

.filter-bar {
  margin-bottom: 40px;
}

.filter-bar h1 {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 25px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.filters {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
  align-items: center;
}

.filter-select {
  width: 180px;
}

.search-input {
  width: 300px;
}

/* Literature Grid */
.literature-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 30px;
  min-height: 400px;
}

.literature-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  cursor: pointer;
}

.literature-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 15px 35px rgba(102, 126, 234, 0.2);
}

.card-image-wrapper {
  position: relative;
  width: 100%;
  height: 360px;
  overflow: hidden;
}

.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.literature-card:hover .card-image {
  transform: scale(1.1);
}

.card-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, rgba(0, 0, 0, 0.3), rgba(0, 0, 0, 0.6));
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.4s ease;
}

.literature-card:hover .card-overlay {
  opacity: 1;
}

.view-btn {
  transform: scale(0.8);
  transition: transform 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.literature-card:hover .view-btn {
  transform: scale(1);
}

.card-type-badge {
  position: absolute;
  top: 15px;
  right: 15px;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: bold;
  color: white;
  backdrop-filter: blur(10px);
}

.card-type-badge.classic {
  background: linear-gradient(135deg, rgba(240, 147, 251, 0.9), rgba(245, 87, 108, 0.9));
}

.card-type-badge.original {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.9), rgba(118, 75, 162, 0.9));
}

.card-body {
  padding: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 10px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-author {
  color: #999;
  font-size: 14px;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.card-description {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 15px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  min-height: 44px;
}

.card-stats {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #999;
  font-size: 14px;
  transition: all 0.3s;
}

.literature-card:hover .stat-item {
  color: #667eea;
}

.card-tags {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

/* Pagination */
.pagination {
  margin-top: 50px;
  display: flex;
  justify-content: center;
}

/* Footer */
.footer {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 20px;
  text-align: center;
  color: white;
  margin-top: auto;
}

.footer p {
  opacity: 0.9;
}

/* Responsive */
@media (max-width: 768px) {
  .banner {
    height: 250px;
  }

  .banner-title {
    font-size: 36px;
  }

  .banner-subtitle {
    font-size: 16px;
  }

  .literature-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: 20px;
  }

  .filters {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-select,
  .search-input {
    width: 100%;
  }
}
</style>
