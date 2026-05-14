<template>
  <div class="profile-container">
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
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card class="user-card">
              <div class="user-avatar">
                <el-avatar :size="120" :src="userStore.user?.avatar">
                  {{ userStore.user?.nickname?.charAt(0) || userStore.user?.username?.charAt(0) }}
                </el-avatar>
              </div>
              <div class="user-info">
                <h2>{{ userStore.user?.nickname || userStore.user?.username }}</h2>
                <p class="username">@{{ userStore.user?.username }}</p>
                <p class="email" v-if="userStore.user?.email">{{ userStore.user.email }}</p>
                <el-tag :type="userStore.user?.role === 'ADMIN' ? 'danger' : 'primary'">
                  {{ userStore.user?.role === 'ADMIN' ? '管理员' : '普通用户' }}
                </el-tag>
              </div>
            </el-card>

            <el-card class="stats-card">
              <div class="stat-item">
                <div class="stat-value">{{ stats.worksCount }}</div>
                <div class="stat-label">作品数</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ stats.viewsCount }}</div>
                <div class="stat-label">总浏览</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ stats.likesCount }}</div>
                <div class="stat-label">总点赞</div>
              </div>
            </el-card>
          </el-col>

          <el-col :span="16">
            <el-card class="settings-card">
              <template #header>
                <div class="card-header">
                  <span>个人信息</span>
                  <el-button type="primary" :icon="Edit" @click="editDialogVisible = true">
                    编辑
                  </el-button>
                </div>
              </template>

              <el-descriptions :column="2" border>
                <el-descriptions-item label="用户ID">
                  {{ userStore.user?.userId }}
                </el-descriptions-item>
                <el-descriptions-item label="用户名">
                  {{ userStore.user?.username }}
                </el-descriptions-item>
                <el-descriptions-item label="昵称">
                  {{ userStore.user?.nickname || '未设置' }}
                </el-descriptions-item>
                <el-descriptions-item label="邮箱">
                  {{ userStore.user?.email || '未设置' }}
                </el-descriptions-item>
                <el-descriptions-item label="角色">
                  <el-tag :type="userStore.user?.role === 'ADMIN' ? 'danger' : 'primary'" size="small">
                    {{ userStore.user?.role === 'ADMIN' ? '管理员' : '普通用户' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="状态">
                  <el-tag :type="userStore.user?.status === 1 ? 'success' : 'danger'" size="small">
                    {{ userStore.user?.status === 1 ? '正常' : '禁用' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="注册时间" :span="2">
                  {{ formatTime(userStore.user?.createTime) }}
                </el-descriptions-item>
              </el-descriptions>
            </el-card>

            <el-card class="password-card">
              <template #header>
                <span>修改密码</span>
              </template>

              <el-form
                ref="passwordFormRef"
                :model="passwordForm"
                :rules="passwordRules"
                label-width="100px"
              >
                <el-form-item label="当前密码" prop="oldPassword">
                  <el-input
                    v-model="passwordForm.oldPassword"
                    type="password"
                    placeholder="请输入当前密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="passwordForm.newPassword"
                    type="password"
                    placeholder="请输入新密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    placeholder="请再次输入新密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="changePassword" :loading="passwordLoading">
                    修改密码
                  </el-button>
                  <el-button @click="resetPasswordForm">重置</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </main>

    <!-- 编辑对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑个人信息" width="500px">
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="80px"
      >
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="头像">
          <div class="avatar-selector">
            <div class="current-avatar-edit">
              <el-avatar :size="80" :src="editForm.avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
            </div>
            <el-button
              type="info"
              plain
              size="small"
              @click="showAvatarSelector = !showAvatarSelector"
              style="margin-top: 10px;"
            >
              {{ showAvatarSelector ? '收起' : '更换头像' }}
            </el-button>
            <div v-if="showAvatarSelector" class="avatar-grid-dialog">
              <div
                v-for="avatar in avatarList"
                :key="avatar"
                class="avatar-item"
                :class="{ selected: editForm.avatar === avatar }"
                @click="editForm.avatar = avatar"
              >
                <el-avatar :src="avatar" />
              </div>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveProfile" :loading="editLoading">
          保存
        </el-button>
      </template>
    </el-dialog>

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
import { ArrowDown, Edit, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getAvatarList } from '@/api/avatar'
import MessageNotification from '@/components/MessageNotification.vue'

const router = useRouter()
const userStore = useUserStore()

const stats = reactive({
  worksCount: 0,
  viewsCount: 0,
  likesCount: 0
})

const editDialogVisible = ref(false)
const editLoading = ref(false)
const passwordLoading = ref(false)
const avatarList = ref([])
const showAvatarSelector = ref(false)

const editFormRef = ref(null)
const passwordFormRef = ref(null)

const editForm = reactive({
  nickname: '',
  email: '',
  avatar: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const editRules = {
  nickname: [
    { min: 2, max: 20, message: '昵称长度在2-20个字符之间', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入新密码'))
  } else if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const saveProfile = async () => {
  if (!editFormRef.value) return

  await editFormRef.value.validate(async (valid) => {
    if (!valid) return

    editLoading.value = true
    try {
      await userStore.updateProfile(editForm)
      ElMessage.success('保存成功')
      editDialogVisible.value = false
    } catch (error) {
      ElMessage.error('保存失败')
    } finally {
      editLoading.value = false
    }
  })
}

const changePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return

    passwordLoading.value = true
    try {
      // TODO: 调用修改密码API
      ElMessage.success('密码修改成功')
      resetPasswordForm()
    } catch (error) {
      ElMessage.error('修改失败')
    } finally {
      passwordLoading.value = false
    }
  })
}

const resetPasswordForm = () => {
  passwordFormRef.value?.resetFields()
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

onMounted(async () => {
  // 加载头像列表
  try {
    const res = await getAvatarList()
    avatarList.value = res.data
  } catch (error) {
    console.error('加载头像失败:', error)
  }

  // 初始化编辑表单
  if (userStore.user) {
    editForm.nickname = userStore.user.nickname || ''
    editForm.email = userStore.user.email || ''
    editForm.avatar = userStore.user.avatar || ''
  }

  // TODO: 获取用户统计数据
})
</script>

<style scoped>
.profile-container {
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

.user-card {
  text-align: center;
  margin-bottom: 20px;
}

.user-avatar {
  margin-bottom: 20px;
}

.user-info h2 {
  font-size: 24px;
  margin-bottom: 5px;
  color: #333;
}

.username {
  color: #999;
  margin-bottom: 10px;
}

.email {
  color: #666;
  margin-bottom: 15px;
}

.stats-card {
  display: flex;
  justify-content: space-around;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 5px;
}

.stat-label {
  color: #999;
  font-size: 14px;
}

.settings-card,
.password-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.footer {
  background: #f5f5f5;
  padding: 30px 20px;
  text-align: center;
  color: #999;
  margin-top: auto;
}

.avatar-selector {
  text-align: center;
}

.current-avatar-edit {
  margin-bottom: 10px;
}

.avatar-grid-dialog {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
  margin-top: 15px;
  max-height: 200px;
  overflow-y: auto;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
}

.avatar-item {
  cursor: pointer;
  padding: 5px;
  border-radius: 8px;
  transition: all 0.3s;
}

.avatar-item:hover {
  background: #e4e7ed;
}

.avatar-item.selected {
  background: #667eea;
  transform: scale(1.1);
}
</style>
