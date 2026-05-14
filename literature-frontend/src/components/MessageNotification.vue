<template>
  <el-dropdown @command="handleCommand" @visible="handleDropdownVisible" trigger="click" class="message-dropdown">
    <span class="message-trigger">
      <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99" class="message-badge">
        <el-icon :size="24"><Bell /></el-icon>
      </el-badge>
    </span>
    <template #dropdown>
      <el-dropdown-menu class="message-dropdown-menu">
        <div class="message-header">
          <span class="title">消息中心</span>
          <el-link v-if="unreadCount > 0" @click="markAllRead" class="mark-all-read">全部已读</el-link>
        </div>
        <el-scrollbar height="300px" v-loading="loading">
          <div v-if="messages.length === 0" class="empty-message">
            <el-empty description="暂无消息" :image-size="80" />
          </div>
          <div v-else class="message-list">
            <div
              v-for="message in messages"
              :key="message.id"
              class="message-item"
              :class="{ 'unread': message.isRead === 0 }"
              @click="handleMessageClick(message)"
            >
              <div class="message-icon">
                <el-icon v-if="message.type === 'SYSTEM'"><ChatDotRound /></el-icon>
                <el-icon v-else><ChatLineSquare /></el-icon>
              </div>
              <div class="message-content">
                <div class="message-title">
                  {{ message.title || '系统通知' }}
                </div>
                <div class="message-text">
                  {{ message.content }}
                </div>
                <div class="message-time">{{ formatTime(message.createTime) }}</div>
              </div>
              <div class="message-actions">
                <el-button
                  v-if="message.isRead === 0"
                  link
                  size="small"
                  @click.stop="markAsRead(message.id)"
                >
                  标已读
                </el-button>
                <el-button
                  link
                  type="danger"
                  size="small"
                  @click.stop="deleteMessage(message.id)"
                >
                  删除
                </el-button>
              </div>
            </div>
          </div>
        </el-scrollbar>
        <div class="message-footer" v-if="hasMore">
          <el-button text @click="loadMore" :loading="loadingMore">
            加载更多
          </el-button>
        </div>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Bell, ChatDotRound, ChatLineSquare } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  getMessageList,
  getUnreadCount,
  markAsRead as markAsReadApi,
  markAllAsRead,
  deleteMessage as deleteMessageApi
} from '@/api/message'

const userStore = useUserStore()

const messages = ref([])
const unreadCount = ref(0)
const loading = ref(false)
const loadingMore = ref(false)
const currentPage = ref(1)
const pageSize = 10
const total = ref(0)
const hasMore = ref(false)

// 获取未读消息数量
const fetchUnreadCount = async () => {
  if (!userStore.user?.userId) return

  try {
    const res = await getUnreadCount(userStore.user.userId)
    unreadCount.value = res.data || 0
  } catch (error) {
    console.error('获取未读消息失败:', error)
  }
}

// 获取消息列表
const fetchMessages = async (page = 1, append = false) => {
  if (!userStore.user?.userId) return

  loading.value = true
  try {
    const res = await getMessageList({
      page,
      size: pageSize,
      receiverId: userStore.user.userId
    })

    if (append) {
      messages.value = [...messages.value, ...(res.data.records || [])]
    } else {
      messages.value = res.data.records || []
    }

    total.value = res.data.total || 0
    currentPage.value = page
    hasMore.value = messages.value.length < total.value
  } catch (error) {
    console.error('获取消息列表失败:', error)
    ElMessage.error('获取消息失败')
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

// 标记单条消息为已读
const markAsRead = async (id) => {
  try {
    await markAsReadApi(id)
    const message = messages.value.find(m => m.id === id)
    if (message) {
      message.isRead = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    }
  } catch (error) {
    console.error('标记已读失败:', error)
    ElMessage.error('操作失败')
  }
}

// 标记全部已读
const markAllRead = async () => {
  try {
    await markAllAsRead(userStore.user.userId)
    messages.value.forEach(m => m.isRead = 1)
    unreadCount.value = 0
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    console.error('标记全部已读失败:', error)
    ElMessage.error('操作失败')
  }
}

// 删除消息
const deleteMessage = async (id) => {
  try {
    await deleteMessageApi(id)
    messages.value = messages.value.filter(m => m.id !== id)
    if (unreadCount.value > 0) {
      unreadCount.value--
    }
    ElMessage.success('删除成功')
  } catch (error) {
    console.error('删除消息失败:', error)
    ElMessage.error('删除失败')
  }
}

// 点击消息
const handleMessageClick = (message) => {
  if (message.isRead === 0) {
    markAsRead(message.id)
  }
  // TODO: 跳转到相关页面（比如评论、作品等）
}

// 加载更多
const loadMore = () => {
  if (!loadingMore.value && hasMore.value) {
    loadingMore.value = true
    fetchMessages(currentPage.value + 1, true)
  }
}

// 下拉框显示时刷新数据
const handleDropdownVisible = (visible) => {
  if (visible) {
    fetchMessages(1)
    fetchUnreadCount()
  }
}

// 下拉菜单命令处理
const handleCommand = (command) => {
  switch (command) {
    case 'viewAll':
      // 跳转到消息中心页面
      console.log('查看全部消息')
      break
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''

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

// 初始化
onMounted(() => {
  fetchUnreadCount()
})

// 暴露方法供父组件调用
defineExpose({
  fetchUnreadCount,
  refresh: () => {
    fetchMessages()
    fetchUnreadCount()
  }
})
</script>

<style scoped>
.message-trigger {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 20px;
  transition: all 0.3s;
}

.message-trigger:hover {
  background: #f5f5f5;
}

.message-badge {
  color: #666;
}

.message-badge :deep(.el-badge__content) {
  background-color: #f56c6c;
}

.message-dropdown-menu {
  width: 380px;
  padding: 0;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #eee;
}

.message-header .title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.message-header .mark-all-read {
  font-size: 13px;
  color: #667eea;
}

.message-header .mark-all-read:hover {
  color: #764ba2;
}

.message-list {
  max-height: 300px;
}

.message-item {
  display: flex;
  gap: 12px;
  padding: 12px 16px;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
  transition: all 0.3s;
}

.message-item:hover {
  background: #f8f9fa;
}

.message-item.unread {
  background: #f0f7ff;
}

.message-item:last-child {
  border-bottom: none;
}

.message-icon {
  flex-shrink: 0;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.message-content {
  flex: 1;
  min-width: 0;
}

.message-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.message-text {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
  margin-bottom: 6px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.message-time {
  font-size: 12px;
  color: #999;
}

.message-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.message-actions .el-button {
  font-size: 12px;
}

.empty-message {
  padding: 40px 0;
  text-align: center;
}

.message-footer {
  padding: 8px 16px;
  border-top: 1px solid #eee;
  text-align: center;
}

.message-footer .el-button {
  font-size: 13px;
}
</style>
