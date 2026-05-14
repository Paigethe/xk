<template>
  <div class="register-container">
    <div class="register-card">
      <div class="card-header">
        <h1>文学创作系统</h1>
        <p>注册新账号</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="0"
        class="register-form"
      >
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            size="large"
            show-password
          />
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请确认密码"
            prefix-icon="Lock"
            size="large"
            show-password
          />
        </el-form-item>

        <el-form-item prop="nickname">
          <el-input
            v-model="form.nickname"
            placeholder="请输入昵称（可选）"
            prefix-icon="UserFilled"
            size="large"
          />
        </el-form-item>

        <el-form-item prop="email">
          <el-input
            v-model="form.email"
            placeholder="请输入邮箱（可选）"
            prefix-icon="Message"
            size="large"
          />
        </el-form-item>

        <!-- 头像选择 -->
        <el-form-item>
          <div class="avatar-section">
            <div class="avatar-label">选择头像</div>
            <div class="current-avatar">
              <el-avatar :size="80" :src="form.avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
            </div>
            <div class="avatar-grid" v-if="showAvatarList">
              <div
                v-for="avatar in avatarList"
                :key="avatar"
                class="avatar-item"
                :class="{ selected: form.avatar === avatar }"
                @click="selectAvatar(avatar)"
              >
                <el-avatar :src="avatar" />
              </div>
            </div>
            <el-button
              type="info"
              plain
              size="small"
              @click="showAvatarList = !showAvatarList"
              class="toggle-avatar-btn"
            >
              {{ showAvatarList ? '收起' : '展开头像列表' }}
            </el-button>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="register-btn"
            :loading="loading"
            @click="handleRegister"
          >
            注册
          </el-button>
        </el-form-item>

        <div class="form-footer">
          <span>已有账号？</span>
          <router-link to="/login">立即登录</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getAvatarList, getDefaultAvatar } from '@/api/avatar'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const avatarList = ref([])
const showAvatarList = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  email: '',
  avatar: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3-20个字符之间', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      await userStore.register({
        username: form.username,
        password: form.password,
        nickname: form.nickname,
        email: form.email,
        avatar: form.avatar
      })

      ElMessage.success('注册成功，即将跳转到首页...')
      setTimeout(() => {
        router.push('/home')
      }, 1000)
    } catch (error) {
      console.error('注册失败:', error)
      ElMessage.error(error.message || '注册失败，请重试')
    } finally {
      loading.value = false
    }
  })
}

// 选择头像
const selectAvatar = (avatar) => {
  form.avatar = avatar
}

// 加载头像列表
onMounted(async () => {
  try {
    const res = await getAvatarList()
    avatarList.value = res.data

    // 设置默认头像
    const defaultRes = await getDefaultAvatar()
    form.avatar = defaultRes.data
  } catch (error) {
    console.error('加载头像失败:', error)
  }
})
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.register-card {
  width: 100%;
  max-width: 450px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  padding: 40px;
}

.card-header {
  text-align: center;
  margin-bottom: 40px;
}

.card-header h1 {
  font-size: 28px;
  margin-bottom: 10px;
  color: #333;
}

.card-header p {
  color: #999;
  font-size: 14px;
}

.register-form {
  width: 100%;
}

.register-btn {
  width: 100%;
}

.form-footer {
  text-align: center;
  margin-top: 20px;
  color: #666;
  font-size: 14px;
}

.form-footer a {
  color: #667eea;
  text-decoration: none;
  font-weight: bold;
  margin-left: 5px;
}

.form-footer a:hover {
  text-decoration: underline;
}

.avatar-section {
  width: 100%;
  text-align: center;
}

.avatar-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 15px;
}

.current-avatar {
  margin-bottom: 15px;
}

.avatar-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
  margin-bottom: 15px;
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

.toggle-avatar-btn {
  margin-top: 10px;
}
</style>
