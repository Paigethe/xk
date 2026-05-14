<template>
  <div class="read-container">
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
    <main class="main-content" v-loading="loading">
      <div class="content-section" v-if="literature">
        <!-- 返回按钮 -->
        <div class="back-btn">
          <el-button :icon="ArrowLeft" @click="router.back()" class="back-button">
            返回详情
          </el-button>
        </div>

        <!-- 作品标题 -->
        <div class="literature-header">
          <h1 class="literature-title">{{ literature.title }}</h1>
          <div class="meta">
            <span class="author">
              <el-icon><user /></el-icon> {{ literature.author }}
            </span>
          </div>
        </div>

        <!-- 作品内容 -->
        <div class="literature-content">
          <div class="content markdown-body" v-html="parsedContent"></div>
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
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { marked } from 'marked'
import {
  ArrowDown,
  ArrowLeft,
  View,
  Star,
  StarFilled,
  ChatLineRound,
  Share,
  User,
  Lock
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  getLiteratureDetail
} from '@/api/literature'
import MessageNotification from '@/components/MessageNotification.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const literature = ref(null)

// 解析 Markdown 内容
const parsedContent = computed(() => {
  if (!literature.value?.content) return ''
  return marked(literature.value.content)
})

const fetchLiteratureDetail = async () => {
  loading.value = true
  try {
    const res = await getLiteratureDetail(route.params.id)
    literature.value = res.data
  } catch (error) {
    ElMessage.error('获取作品详情失败')
  } finally {
    loading.value = false
  }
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
      router.push('/login')
      break
  }
}

onMounted(() => {
  fetchLiteratureDetail()
})
</script>

<style scoped>
.read-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #ffffff 100%);
}

.header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 70px;
}

.logo {
  display: flex;
  align-items: center;
  cursor: pointer;
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.logo-text {
  color: #667eea;
}

.logo-highlight {
  color: #764ba2;
}

.nav {
  display: flex;
  gap: 30px;
}

.nav a {
  color: #666;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s;
}

.nav a:hover,
.nav a.router-link-active {
  color: #667eea;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-name {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 20px;
  transition: background 0.3s;
}

.user-name:hover {
  background: rgba(102, 126, 234, 0.1);
}

.name-text {
  font-weight: 500;
}

.login-btn,
.register-btn {
  padding: 8px 16px;
  border-radius: 20px;
  text-decoration: none;
  font-weight: 500;
  transition: all 0.3s;
}

.login-btn {
  color: #667eea;
  border: 1px solid #667eea;
}

.login-btn:hover {
  background: #667eea;
  color: white;
}

.register-btn {
  background: #667eea;
  color: white;
  border: 1px solid #667eea;
}

.register-btn:hover {
  background: #764ba2;
  border-color: #764ba2;
}

.main-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
  min-height: calc(100vh - 140px);
}

.content-section {
  background: white;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.back-btn {
  margin-bottom: 30px;
}

.back-button {
  border-radius: 20px;
  border: 1px solid #e0e0e0;
  color: #666;
  transition: all 0.3s;
}

.back-button:hover {
  border-color: #667eea;
  color: #667eea;
}

.literature-header {
  text-align: center;
  margin-bottom: 40px;
  padding-bottom: 30px;
  border-bottom: 1px solid #f0f0f0;
}

.literature-title {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin-bottom: 20px;
  line-height: 1.4;
}

.meta {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  color: #666;
  font-size: 16px;
}

.author {
  display: flex;
  align-items: center;
  gap: 8px;
}

.literature-content {
  line-height: 1.8;
  color: #333;
}

.content {
  font-size: 18px;
  line-height: 1.8;
}

.footer {
  background: rgba(255, 255, 255, 0.9);
  text-align: center;
  padding: 20px;
  color: #666;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}

/* Markdown 样式 */
:deep(.markdown-body) {
  box-sizing: border-box;
  min-width: 200px;
  max-width: none;
  margin: 0;
  padding: 0;
  color: #333;
  background: transparent;
  font-size: 18px;
  line-height: 1.8;
}

:deep(.markdown-body h1),
:deep(.markdown-body h2),
:deep(.markdown-body h3),
:deep(.markdown-body h4),
:deep(.markdown-body h5),
:deep(.markdown-body h6) {
  margin-top: 24px;
  margin-bottom: 16px;
  font-weight: 600;
  line-height: 1.25;
  color: #333;
}

:deep(.markdown-body h1) {
  font-size: 28px;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 0.3em;
}

:deep(.markdown-body h2) {
  font-size: 24px;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 0.3em;
}

:deep(.markdown-body h3) {
  font-size: 20px;
}

:deep(.markdown-body p) {
  margin-top: 0;
  margin-bottom: 16px;
}

:deep(.markdown-body blockquote) {
  margin: 0 0 16px 0;
  padding: 0 1em;
  color: #6a737d;
  border-left: 0.25em solid #dfe2e5;
}

:deep(.markdown-body code) {
  padding: 0.2em 0.4em;
  margin: 0;
  font-size: 85%;
  background-color: rgba(27, 31, 35, 0.05);
  border-radius: 3px;
}

:deep(.markdown-body pre) {
  word-wrap: normal;
  padding: 16px;
  overflow: auto;
  font-size: 85%;
  line-height: 1.45;
  background-color: #f6f8fa;
  border-radius: 3px;
}

:deep(.markdown-body pre code) {
  display: inline;
  max-width: auto;
  padding: 0;
  margin: 0;
  overflow: visible;
  line-height: inherit;
  word-wrap: normal;
  background-color: transparent;
  border: 0;
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 15px;
    height: 60px;
  }

  .nav {
    gap: 15px;
  }

  .main-content {
    padding: 20px 15px;
  }

  .content-section {
    padding: 20px;
  }

  .literature-title {
    font-size: 24px;
  }

  :deep(.markdown-body) {
    font-size: 16px;
  }
}
</style>