<template>
  <div class="home-container">
    <!-- 导航栏 -->
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="router.push('/home')">文学创作系统</div>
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
                  >
                    <el-icon><Setting /></el-icon>&nbsp;管理后台
                  </el-dropdown-item>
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
      <!-- Banner 区域 -->
      <div class="banner">
        <div class="banner-background"></div>
        <div class="banner-content">
          <h1 class="banner-title">
            <span class="title-text">发现</span>
            <span class="title-highlight">文学之美</span>
          </h1>
          <p class="banner-subtitle">阅读、创作、交流，一站式文学平台</p>
          <div class="banner-actions">
            <el-button
              v-if="!userStore.isLoggedIn"
              type="primary"
              size="large"
              @click="router.push('/register')"
              class="banner-btn primary"
            >
              开始创作
            </el-button>
            <el-button
              v-if="userStore.isLoggedIn"
              type="primary"
              size="large"
              @click="router.push('/create')"
              class="banner-btn primary"
            >
              创作新作品
            </el-button>
            <el-button
              size="large"
              @click="router.push('/literature')"
              class="banner-btn secondary"
            >
              浏览作品库
            </el-button>
          </div>
        </div>
        <div class="banner-wave">
          <svg viewBox="0 0 1440 320" xmlns="http://www.w3.org/2000/svg">
            <path
              fill="#ffffff"
              fill-opacity="0.2"
              d="M0,192L48,197.3C96,203 192,213 288,229.3C384,245 480,267 576,250.7C672,235 768,181 864,181.3C960,181 1056,235 1152,234.7C1248,235 1344,181 1392,154.7L1440,128L1440,320L1392,320C1344,320 1248,320 1152,320C1056,320 960,320 864,320C768,320 672,320 576,320C480,320 384,320 288,320C192,320 96,320 48,320L0,320Z"
            ></path>
          </svg>
        </div>
      </div>

      <!-- 为你推荐区域（登录用户可见） -->
      <div class="content-section" v-if="userStore.isLoggedIn">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-icon">🎯</span>
            为你推荐
          </h2>
          <p class="section-subtitle">基于你的阅读喜好，智能推荐适合你的作品</p>
        </div>

        <div v-loading="recommendLoading" element-loading-text="加载中...">
          <el-row :gutter="24" v-if="recommendWorks.length > 0" class="works-grid">
            <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in recommendWorks" :key="item.id">
              <div class="literature-card" @click="viewDetail(item.id)">
                <div class="card-image-wrapper">
                  <img
                    :src="item.coverImage || 'https://via.placeholder.com/300x400'"
                    :alt="item.title"
                    class="card-image"
                  >
                  <div class="card-overlay">
                    <el-button type="primary" circle size="large" class="view-btn">
                      <el-icon><View /></el-icon>
                    </el-button>
                  </div>
                  <div class="card-type-badge" :class="item.type.toLowerCase()">
                    {{ item.type === 'ORIGINAL' ? '原创' : '经典' }}
                  </div>
                  <div class="recommend-badge">推荐</div>
                </div>
                <div class="card-body">
                  <h3 class="card-title">{{ item.title }}</h3>
                  <p class="card-author">
                    <el-icon><User /></el-icon>
                    {{ item.author }}
                  </p>
                  <p class="card-description">{{ item.description }}</p>
                  <div class="card-stats">
                    <div class="stat-item">
                      <el-icon><View /></el-icon>
                      <span>{{ formatNumber(item.viewCount) }}</span>
                    </div>
                    <div class="stat-item">
                      <el-icon><Star /></el-icon>
                      <span>{{ formatNumber(item.likeCount) }}</span>
                    </div>
                    <div class="stat-item">
                      <el-icon><ChatLineRound /></el-icon>
                      <span>{{ formatNumber(item.commentCount) }}</span>
                    </div>
                  </div>
                  <div class="card-tags" v-if="item.tags">
                    <el-tag
                      v-for="tag in item.tags.split(',').slice(0, 3)"
                      :key="tag"
                      size="small"
                      type="info"
                      effect="plain"
                    >
                      {{ tag }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
          <el-empty v-else-if="!recommendLoading" description="暂无推荐，多点赞一些作品吧！">
            <el-button type="primary" @click="router.push('/literature')">浏览作品库</el-button>
          </el-empty>
        </div>
      </div>

      <!-- 热门作品区域 -->
      <div class="content-section">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-icon">🔥</span>
            热门作品
          </h2>
          <p class="section-subtitle">精选优质文学作品，发现更多精彩内容</p>
        </div>

        <div v-loading="loading" element-loading-text="加载中...">
          <el-row :gutter="24" v-if="hotWorks.length > 0" class="works-grid">
            <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in hotWorks" :key="item.id">
              <div class="literature-card" @click="viewDetail(item.id)">
                <div class="card-image-wrapper">
                  <img
                    :src="item.coverImage || 'https://via.placeholder.com/300x400'"
                    :alt="item.title"
                    class="card-image"
                  >
                  <div class="card-overlay">
                    <el-button type="primary" circle size="large" class="view-btn">
                      <el-icon><View /></el-icon>
                    </el-button>
                  </div>
                  <div class="card-type-badge" :class="item.type.toLowerCase()">
                    {{ item.type === 'ORIGINAL' ? '原创' : '经典' }}
                  </div>
                </div>
                <div class="card-body">
                  <h3 class="card-title">{{ item.title }}</h3>
                  <p class="card-author">
                    <el-icon><User /></el-icon>
                    {{ item.author }}
                  </p>
                  <p class="card-description">{{ item.description }}</p>
                  <div class="card-stats">
                    <div class="stat-item">
                      <el-icon><View /></el-icon>
                      <span>{{ formatNumber(item.viewCount) }}</span>
                    </div>
                    <div class="stat-item">
                      <el-icon><Star /></el-icon>
                      <span>{{ formatNumber(item.likeCount) }}</span>
                    </div>
                    <div class="stat-item">
                      <el-icon><ChatLineRound /></el-icon>
                      <span>{{ formatNumber(item.commentCount) }}</span>
                    </div>
                  </div>
                  <div class="card-tags" v-if="item.tags">
                    <el-tag
                      v-for="tag in item.tags.split(',').slice(0, 3)"
                      :key="tag"
                      size="small"
                      type="info"
                      effect="plain"
                    >
                      {{ tag }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
          <el-empty v-else-if="!loading" description="暂无作品，快来创作第一篇作品吧！">
            <el-button type="primary" @click="router.push('/create')">立即创作</el-button>
          </el-empty>
        </div>
      </div>

      <!-- 特性展示区域 -->
      <div class="features-section">
        <div class="feature-card">
          <div class="feature-icon">✍️</div>
          <h3>自由创作</h3>
          <p>支持多种文学体裁，让您的创意自由流淌</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">📖</div>
          <h3>经典阅读</h3>
          <p>海量经典名著，感受文学的魅力</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">💬</div>
          <h3>互动交流</h3>
          <p>评论点赞，与文学爱好者畅所欲言</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">🤖</div>
          <h3>智能推荐</h3>
          <p>基于协同过滤算法，为你推荐喜欢的作品</p>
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
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Star, User, ChatLineRound, ArrowDown, Setting } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getLiteratureList } from '@/api/literature'
import { getPersonalizedRecommendations, getHotRecommendations } from '@/api/recommendation'
import MessageNotification from '@/components/MessageNotification.vue'

const router = useRouter()
const userStore = useUserStore()

const hotWorks = ref([])
const recommendWorks = ref([])
const loading = ref(false)
const recommendLoading = ref(false)

const fetchHotWorks = async () => {
  loading.value = true
  try {
    const res = await getHotRecommendations({ limit: 8 })
    hotWorks.value = res.data || []
  } catch (error) {
    console.error('获取热门作品失败:', error)
    // 降级到普通列表
    try {
      const fallbackRes = await getLiteratureList({
        page: 1,
        size: 8
      })
      hotWorks.value = fallbackRes.data.records || []
    } catch (fallbackError) {
      console.error('获取作品列表失败:', fallbackError)
    }
  } finally {
    loading.value = false
  }
}

const fetchRecommendWorks = async () => {
  if (!userStore.isLoggedIn) {
    return
  }

  recommendLoading.value = true
  try {
    const res = await getPersonalizedRecommendations({ limit: 4 })
    recommendWorks.value = res.data || []
  } catch (error) {
    console.error('获取推荐作品失败:', error)
  } finally {
    recommendLoading.value = false
  }
}

const viewDetail = (id) => {
  router.push(`/literature/${id}`)
}

// 格式化数字显示
const formatNumber = (num) => {
  if (!num) return 0
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  } else if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return num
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
  fetchHotWorks()
  fetchRecommendWorks()
})
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f8f9fa;
}

/* 导航栏优化 */
.header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 1000;
  transition: all 0.3s;
}

.header:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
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
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  cursor: pointer;
  transition: transform 0.3s;
}

.logo:hover {
  transform: scale(1.05);
}

.nav {
  display: flex;
  gap: 40px;
}

.nav a {
  color: #666;
  text-decoration: none;
  font-weight: 500;
  transition: all 0.3s;
  position: relative;
  padding: 8px 0;
}

.nav a::after {
  content: '';
  position: absolute;
  bottom: 0;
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
  gap: 15px;
  align-items: center;
}

.login-btn,
.register-btn {
  padding: 8px 20px;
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
  background: #667eea;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.register-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.user-name {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
  color: #666;
  transition: all 0.3s;
}

.user-name:hover {
  color: #667eea;
}

/* 主内容 */
.main-content {
  flex: 1;
}

/* Banner 区域优化 */
.banner {
  position: relative;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  color: white;
  padding: 120px 20px 80px;
  text-align: center;
  overflow: hidden;
}

.banner-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(circle at 20% 50%, rgba(255, 255, 255, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(255, 255, 255, 0.1) 0%, transparent 50%);
  animation: bgShift 10s ease-in-out infinite;
}

@keyframes bgShift {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 0.6; }
}

.banner-content {
  position: relative;
  z-index: 1;
  max-width: 800px;
  margin: 0 auto;
}

.banner-title {
  font-size: 56px;
  margin-bottom: 20px;
  font-weight: 800;
  animation: fadeInUp 0.8s ease-out;
}

.title-text {
  display: inline-block;
  animation: slideInLeft 0.8s ease-out;
}

.title-highlight {
  display: inline-block;
  animation: slideInRight 0.8s ease-out;
  color: #ffd700;
  text-shadow: 0 0 20px rgba(255, 215, 0, 0.5);
}

.banner-subtitle {
  font-size: 22px;
  opacity: 0.95;
  margin-bottom: 40px;
  animation: fadeInUp 1s ease-out;
}

.banner-actions {
  display: flex;
  gap: 20px;
  justify-content: center;
  animation: fadeInUp 1.2s ease-out;
}

.banner-btn {
  padding: 14px 36px;
  border-radius: 30px;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.3s;
  border: none;
}

.banner-btn.primary {
  background: white;
  color: #667eea;
}

.banner-btn.primary:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(255, 255, 255, 0.4);
}

.banner-btn.secondary {
  background: transparent;
  color: white;
  border: 2px solid white;
}

.banner-btn.secondary:hover {
  background: white;
  color: #667eea;
  transform: translateY(-3px);
}

.banner-wave {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  line-height: 0;
  animation: wave 3s ease-in-out infinite;
}

@keyframes wave {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(-10px); }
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

/* 内容区域 */
.content-section {
  max-width: 1400px;
  margin: 60px auto;
  padding: 0 30px;
}

.section-header {
  text-align: center;
  margin-bottom: 50px;
}

.section-title {
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #333;
}

.title-icon {
  font-size: 40px;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.section-subtitle {
  font-size: 18px;
  color: #999;
  margin-top: 10px;
}

/* 作品网格 */
.works-grid {
  margin-bottom: 40px;
}

.literature-card {
  margin-bottom: 30px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  border-radius: 12px;
  overflow: hidden;
  background: white;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.literature-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.2);
}

.card-image-wrapper {
  position: relative;
  width: 100%;
  height: 280px;
  overflow: hidden;
}

.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s;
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
  background: linear-gradient(to bottom, transparent 0%, rgba(0, 0, 0, 0.7) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.literature-card:hover .card-overlay {
  opacity: 1;
}

.view-btn {
  transform: scale(0);
  transition: transform 0.3s;
}

.literature-card:hover .view-btn {
  transform: scale(1);
}

.card-type-badge {
  position: absolute;
  top: 15px;
  right: 15px;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.card-type-badge.original {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.card-type-badge.classic {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.recommend-badge {
  position: absolute;
  top: 15px;
  left: 15px;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
  background: linear-gradient(135deg, #ffd700 0%, #ffaa00 100%);
  color: #333;
  box-shadow: 0 2px 8px rgba(255, 215, 0, 0.4);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

.card-body {
  padding: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 10px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-author {
  color: #667eea;
  font-size: 14px;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
}

.card-description {
  color: #999;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 15px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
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
  gap: 6px;
  color: #999;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
}

.stat-item:hover {
  color: #667eea;
  transform: scale(1.1);
}

.card-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

/* 特性展示区域 */
.features-section {
  max-width: 1400px;
  margin: 80px auto 60px;
  padding: 0 30px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px;
}

.feature-card {
  background: white;
  padding: 40px 30px;
  border-radius: 16px;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.4s;
}

.feature-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 8px 30px rgba(102, 126, 234, 0.15);
}

.feature-icon {
  font-size: 48px;
  margin-bottom: 20px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.feature-card h3 {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 12px;
  color: #333;
}

.feature-card p {
  color: #999;
  font-size: 15px;
  line-height: 1.8;
}

/* 页脚 */
.footer {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 40px 20px;
  text-align: center;
}

/* 淡入淡出动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.5s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .banner-title {
    font-size: 36px;
  }

  .banner-subtitle {
    font-size: 16px;
  }

  .banner-actions {
    flex-direction: column;
    align-items: center;
  }

  .section-title {
    font-size: 28px;
  }

  .nav {
    gap: 20px;
  }

  .features-section {
    grid-template-columns: 1fr;
  }
}

/* Message Notification in Header */
.header .message-dropdown {
  margin-right: 8px;
}

.header .message-trigger {
  padding: 6px 10px;
  border-radius: 20px;
  transition: all 0.3s;
}

.header .message-trigger:hover {
  background: rgba(102, 126, 234, 0.1);
}

.header .message-badge {
  color: #666;
}

.header .message-badge :deep(.el-badge__content) {
  background-color: #f56c6c;
  border: 2px solid #fff;
}

.header .user-name {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 16px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.header .user-name:hover {
  background: rgba(102, 126, 234, 0.1);
}
</style>
