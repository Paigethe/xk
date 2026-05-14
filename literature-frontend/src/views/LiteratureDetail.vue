<template>
  <div class="detail-container">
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
            返回作品库
          </el-button>
        </div>

        <!-- 作品信息 -->
        <div class="literature-header">
          <div class="cover-image-wrapper">
            <img :src="literature.coverImage || 'https://via.placeholder.com/300x400'" :alt="literature.title" class="cover-image">
            <div class="cover-badge" :class="literature.type.toLowerCase()">
              {{ literature.type === 'CLASSIC' ? '经典名著' : '原创作品' }}
            </div>
          </div>
          <div class="literature-info">
            <h1 class="literature-title">{{ literature.title }}</h1>
            <div class="meta">
              <span class="author">
                <el-icon><user /></el-icon> {{ literature.author }}
              </span>
              <el-tag type="info" size="large">{{ literature.category }}</el-tag>
            </div>
            <div class="description">
              <h3>作品简介</h3>
              <p>{{ literature.description }}</p>
            </div>
            <div class="tags" v-if="literature.tags">
              <el-tag v-for="(tag, index) in literature.tags.split(',')" :key="index" size="small" type="warning">
                {{ tag }}
              </el-tag>
            </div>
            <div class="stats-bar">
              <div class="stat-item">
                <div class="stat-icon">
                  <el-icon><view /></el-icon>
                </div>
                <div class="stat-content">
                  <span class="stat-value">{{ formatNumber(literature.viewCount) }}</span>
                  <span class="stat-label">浏览</span>
                </div>
              </div>
              <div class="stat-item">
                <div class="stat-icon">
                  <el-icon><star /></el-icon>
                </div>
                <div class="stat-content">
                  <span class="stat-value">{{ formatNumber(literature.likeCount) }}</span>
                  <span class="stat-label">点赞</span>
                </div>
              </div>
              <div class="stat-item">
                <div class="stat-icon">
                  <el-icon><chat-line-round /></el-icon>
                </div>
                <div class="stat-content">
                  <span class="stat-value">{{ formatNumber(literature.commentCount) }}</span>
                  <span class="stat-label">评论</span>
                </div>
              </div>
            </div>
            <div class="actions">
              <el-button :icon="View" @click="goToRead" class="action-btn view-btn" size="large">
                阅读
              </el-button>
              <el-button
                v-if="userStore.isLoggedIn"
                :type="isLiked ? 'primary' : 'default'"
                :icon="isLiked ? StarFilled : Star"
                @click="toggleLiteratureLike"
                class="action-btn like-btn"
                size="large">
                {{ isLiked ? '已点赞' : '点赞' }}
              </el-button>
              <el-button :icon="Share" @click="handleShare" class="action-btn" size="large">
                分享
              </el-button>
            </div>
          </div>
        </div>

        <!-- 作品内容 -->
        <div class="literature-content">
          <h2 class="section-title">
            <span class="title-icon">📖</span>
            作品正文
          </h2>
          <div class="content markdown-body" v-html="parsedContent"></div>
        </div>

        <!-- 评论区 -->
        <div class="comment-section">
          <h2 class="section-title">
            <span class="title-icon">💬</span>
            评论 ({{ comments.length }})
          </h2>

          <!-- 发表评论 -->
          <div class="comment-form-wrapper" v-if="userStore.isLoggedIn">
            <div class="comment-form">
              <el-input
                v-model="commentForm.content"
                type="textarea"
                :rows="4"
                placeholder="分享你的阅读感受..."
                maxlength="500"
                show-word-limit
                class="comment-input"
              />
              <div class="form-actions">
                <el-button type="primary" @click="submitComment" :loading="submitting" size="large">
                  发表评论
                </el-button>
              </div>
            </div>
          </div>
          <div class="login-tip" v-else>
            <div class="tip-content">
              <el-icon class="tip-icon"><lock /></el-icon>
              <p>登录后才能发表评论</p>
              <router-link to="/login" class="login-link">立即登录</router-link>
            </div>
          </div>

          <!-- 评论列表 -->
          <div class="comment-list">
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
              <div class="comment-avatar">
                <el-avatar :size="48" :src="comment.userAvatar">
                  {{ comment.userName?.charAt(0) }}
                </el-avatar>
              </div>
              <div class="comment-content">
                <div class="comment-header">
                  <span class="user-name">{{ comment.userName }}</span>
                  <span class="time">{{ formatTime(comment.createTime) }}</span>
                </div>
                <div class="comment-text">{{ comment.content }}</div>
                <div class="comment-actions">
                  <el-button
                    link
                    :icon="comment.isLiked ? StarFilled : Star"
                    @click="likeComment(comment)"
                    class="action-link">
                    {{ comment.likeCount || 0 }}
                  </el-button>
                  <el-button
                    v-if="userStore.user?.userId === comment.userId"
                    link
                    type="danger"
                    @click="deleteComment(comment.id)"
                    class="action-link">
                    删除
                  </el-button>
                </div>
              </div>
            </div>

            <el-empty v-if="comments.length === 0" description="暂无评论，快来发表第一条评论吧" />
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
  getLiteratureDetail,
  likeLiterature,
  unlikeLiterature,
  getCommentList,
  addComment,
  deleteComment as deleteCommentApi
} from '@/api/literature'
import MessageNotification from '@/components/MessageNotification.vue'
import { toggleLike, checkLike } from '@/api/like'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const literature = ref(null)
const isLiked = ref(false)
const comments = ref([])
const submitting = ref(false)

// 解析 Markdown 内容
const parsedContent = computed(() => {
  if (!literature.value?.content) return ''
  return marked(literature.value.content)
})

const commentForm = reactive({
  literatureId: route.params.id,
  content: ''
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

const fetchComments = async () => {
  try {
    const res = await getCommentList({
      literatureId: route.params.id,
      page: 1,
      size: 50
    })
    const commentList = res.data.records || []

    // 如果用户已登录，检查每条评论的点赞状态
    if (userStore.isLoggedIn) {
      await Promise.all(
        commentList.map(async (comment) => {
          try {
            const likeRes = await checkLike(comment.id, 'COMMENT')
            comment.isLiked = likeRes.data
          } catch (error) {
            comment.isLiked = false
          }
        })
      )
    }

    comments.value = commentList
  } catch (error) {
    console.error('获取评论失败:', error)
  }
}

const toggleLiteratureLike = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    if (isLiked.value) {
      await unlikeLiterature(literature.value.id)
      literature.value.likeCount--
      ElMessage.success('取消点赞成功')
    } else {
      await likeLiterature(literature.value.id)
      literature.value.likeCount++
      ElMessage.success('点赞成功')
    }
    isLiked.value = !isLiked.value
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const submitComment = async () => {
  if (!commentForm.content.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  submitting.value = true
  try {
    await addComment({
      literatureId: literature.value.id,
      content: commentForm.content
    })
    ElMessage.success('评论成功')
    commentForm.content = ''
    fetchComments()
    literature.value.commentCount++
  } catch (error) {
    ElMessage.error('评论失败')
  } finally {
    submitting.value = false
  }
}

const deleteComment = async (id) => {
  try {
    await deleteCommentApi(id, userStore.user.userId)
    ElMessage.success('删除成功')
    fetchComments()
    literature.value.commentCount--
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const likeComment = async (comment) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    const res = await toggleLike(comment.id, 'COMMENT')
    comment.isLiked = res.data
    comment.likeCount = comment.isLiked ? (comment.likeCount || 0) + 1 : Math.max((comment.likeCount || 0) - 1, 0)
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleShare = () => {
  const url = window.location.href
  navigator.clipboard.writeText(url).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

const goToRead = () => {
  router.push(`/literature/${literature.value.id}/read`)
}

const formatTime = (time) => {
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) {
    return '刚刚'
  } else if (diff < 3600000) {
    return `${Math.floor(diff / 60000)}分钟前`
  } else if (diff < 86400000) {
    return `${Math.floor(diff / 3600000)}小时前`
  } else if (diff < 2592000000) {
    return `${Math.floor(diff / 86400000)}天前`
  } else {
    return date.toLocaleDateString()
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
      ElMessage.success('退出成功')
      router.push('/home')
      break
  }
}

onMounted(() => {
  fetchLiteratureDetail()
  fetchComments()
})
</script>

<style scoped>
.detail-container {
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
  background: #f8f9fa;
}

.content-section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 30px;
}

.back-btn {
  margin-bottom: 30px;
}

.back-button {
  border-radius: 20px;
  padding: 12px 30px;
  font-weight: 500;
}

/* Literature Header */
.literature-header {
  display: flex;
  gap: 50px;
  margin-bottom: 50px;
  background: white;
  padding: 40px;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.cover-image-wrapper {
  flex-shrink: 0;
  width: 320px;
  position: relative;
}

.cover-image {
  width: 100%;
  border-radius: 16px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
  transition: transform 0.3s;
}

.cover-image:hover {
  transform: scale(1.02);
}

.cover-badge {
  position: absolute;
  top: 20px;
  right: 20px;
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: bold;
  color: white;
  backdrop-filter: blur(10px);
}

.cover-badge.classic {
  background: linear-gradient(135deg, rgba(240, 147, 251, 0.9), rgba(245, 87, 108, 0.9));
}

.cover-badge.original {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.9), rgba(118, 75, 162, 0.9));
}

.literature-info {
  flex: 1;
}

.literature-title {
  font-size: 36px;
  font-weight: bold;
  margin-bottom: 25px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1.3;
}

.meta {
  display: flex;
  gap: 20px;
  align-items: center;
  margin-bottom: 25px;
  flex-wrap: wrap;
}

.author {
  font-size: 18px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.description {
  margin-bottom: 25px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  border-left: 4px solid #667eea;
}

.description h3 {
  font-size: 18px;
  margin-bottom: 12px;
  color: #333;
}

.description p {
  color: #666;
  line-height: 1.8;
  font-size: 15px;
}

.tags {
  margin-bottom: 25px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.stats-bar {
  display: flex;
  gap: 40px;
  margin-bottom: 30px;
  padding: 25px 0;
  border-top: 1px solid #eee;
  border-bottom: 1px solid #eee;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
}

.stat-content {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.actions {
  display: flex;
  gap: 15px;
}

.action-btn {
  border-radius: 20px;
  padding: 12px 30px;
  font-weight: 500;
}

.like-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
}

.like-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

/* Literature Content */
.literature-content {
  margin-bottom: 50px;
  padding: 40px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 30px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  font-size: 32px;
}

.content {
  line-height: 2;
  color: #333;
  font-size: 16px;
}

/* Markdown 样式 */
.markdown-body :deep(h1) {
  font-size: 28px;
  font-weight: bold;
  margin-top: 30px;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #eee;
  color: #2c3e50;
}

.markdown-body :deep(h2) {
  font-size: 24px;
  font-weight: bold;
  margin-top: 25px;
  margin-bottom: 15px;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
  color: #34495e;
}

.markdown-body :deep(h3) {
  font-size: 20px;
  font-weight: bold;
  margin-top: 20px;
  margin-bottom: 12px;
  color: #3a5a6a;
}

.markdown-body :deep(p) {
  margin-bottom: 16px;
  line-height: 1.9;
  text-indent: 2em;
}

.markdown-body :deep(p:first-of-type) {
  text-indent: 0;
}

.markdown-body :deep(code) {
  background: #f4f4f4;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'Courier New', monospace;
  font-size: 0.9em;
  color: #e74c3c;
}

.markdown-body :deep(pre) {
  background: #282c34;
  color: #abb2bf;
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
  margin: 16px 0;
}

.markdown-body :deep(pre code) {
  background: transparent;
  padding: 0;
  color: inherit;
}

.markdown-body :deep(ul),
.markdown-body :deep(ol) {
  margin: 16px 0;
  padding-left: 2em;
}

.markdown-body :deep(li) {
  margin: 8px 0;
  line-height: 1.8;
}

.markdown-body :deep(blockquote) {
  margin: 16px 0;
  padding: 12px 20px;
  border-left: 4px solid #667eea;
  background: #f8f9fa;
  color: #555;
}

.markdown-body :deep(hr) {
  border: none;
  border-top: 2px solid #eee;
  margin: 24px 0;
}

.markdown-body :deep(a) {
  color: #667eea;
  text-decoration: none;
  border-bottom: 1px dotted #667eea;
}

.markdown-body :deep(a:hover) {
  color: #764ba2;
  border-bottom-style: solid;
}

.markdown-body :deep(img) {
  max-width: 100%;
  border-radius: 8px;
  margin: 16px 0;
}

.markdown-body :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 16px 0;
}

.markdown-body :deep(th),
.markdown-body :deep(td) {
  border: 1px solid #ddd;
  padding: 10px 14px;
  text-align: left;
}

.markdown-body :deep(th) {
  background: #f8f9fa;
  font-weight: bold;
}

.markdown-body :deep(tr:hover) {
  background: #f8f9fa;
}

/* Comment Section */
.comment-section {
  padding: 40px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.comment-form-wrapper {
  margin-bottom: 40px;
}

.comment-form {
  padding: 25px;
  background: #f8f9fa;
  border-radius: 16px;
}

.comment-input {
  margin-bottom: 15px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
}

.login-tip {
  margin-bottom: 40px;
  padding: 50px;
  text-align: center;
  background: #f8f9fa;
  border-radius: 16px;
}

.tip-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.tip-icon {
  font-size: 48px;
  color: #999;
}

.tip-content p {
  margin: 0;
  color: #666;
  font-size: 16px;
}

.login-link {
  color: #667eea;
  text-decoration: none;
  font-weight: bold;
  font-size: 16px;
  padding: 10px 30px;
  border: 2px solid #667eea;
  border-radius: 20px;
  transition: all 0.3s;
}

.login-link:hover {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: transparent;
}

.comment-list {
  min-height: 200px;
}

.comment-item {
  display: flex;
  gap: 20px;
  padding: 25px 0;
  border-bottom: 1px solid #eee;
  transition: all 0.3s;
}

.comment-item:hover {
  background: #f8f9fa;
  margin: 0 -25px;
  padding-left: 25px;
  padding-right: 25px;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-avatar {
  flex-shrink: 0;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  align-items: center;
}

.user-name {
  font-weight: bold;
  color: #333;
  font-size: 16px;
}

.time {
  color: #999;
  font-size: 14px;
}

.comment-text {
  color: #666;
  line-height: 1.8;
  margin-bottom: 12px;
  font-size: 15px;
}

.comment-actions {
  display: flex;
  gap: 20px;
}

.action-link {
  font-weight: 500;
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
  .literature-header {
    flex-direction: column;
    gap: 30px;
  }

  .cover-image-wrapper {
    width: 100%;
    max-width: 400px;
    margin: 0 auto;
  }

  .literature-title {
    font-size: 28px;
  }

  .stats-bar {
    flex-wrap: wrap;
    gap: 20px;
  }
}
</style>
