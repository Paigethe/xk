<template>
  <div class="create-container">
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
          <h1>{{ isEdit ? '编辑作品' : '创建作品' }}</h1>
          <p>填写以下信息发布您的文学作品</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
          class="create-form"
        >
          <el-form-item label="作品标题" prop="title">
            <el-input
              v-model="form.title"
              placeholder="请输入作品标题"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="作者" prop="author">
            <el-input
              v-model="form.author"
              placeholder="请输入作者名称"
              maxlength="50"
            />
          </el-form-item>

          <el-form-item label="作品类型" prop="type">
            <el-radio-group v-model="form.type">
              <el-radio value="ORIGINAL">原创作品</el-radio>
              <el-radio value="CLASSIC">经典名著</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="作品分类" prop="category">
            <el-select v-model="form.category" placeholder="请选择作品分类">
              <el-option label="小说" value="小说"></el-option>
              <el-option label="散文" value="散文"></el-option>
              <el-option label="诗歌" value="诗歌"></el-option>
              <el-option label="戏剧" value="戏剧"></el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="作品简介" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              placeholder="请输入作品简介（200字以内）"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="作品标签" prop="tags">
            <el-input
              v-model="form.tags"
              placeholder="请输入作品标签，多个标签用逗号分隔"
              maxlength="100"
            />
            <div class="tip">例如：古风,仙侠,爱情</div>
          </el-form-item>

          <el-form-item label="封面图片">
            <el-input
              v-model="form.coverImage"
              placeholder="请输入封面图片URL"
            />
            <div class="cover-preview" v-if="form.coverImage">
              <img :src="form.coverImage" alt="封面预览">
            </div>
          </el-form-item>

          <el-form-item label="是否连载" prop="isSerial">
            <el-switch v-model="form.isSerial" />
            <span class="tip">开启后可以分章节发布</span>
          </el-form-item>

          <el-form-item label="章节序号" v-if="form.isSerial">
            <el-input-number
              v-model="form.serialIndex"
              :min="1"
              :max="1000"
              placeholder="章节序号"
            />
          </el-form-item>

          <el-form-item label="父作品ID" v-if="form.isSerial">
            <el-input
              v-model="form.parentId"
              placeholder="关联的父作品ID（第一章节可不填）"
              type="number"
            />
          </el-form-item>

          <el-form-item label="作品内容" prop="content">
            <div class="editor-toolbar">
              <el-button-group>
                <el-button size="small" @click="insertFormat('**')">
                  **加粗**
                </el-button>
                <el-button size="small" @click="insertFormat('*')">
                  *斜体*
                </el-button>
                <el-button size="small" @click="insertFormat('~~')">
                  ~~删除线~~
                </el-button>
              </el-button-group>
              <el-button-group>
                <el-button size="small" @click="insertFormat('# ')">标题1</el-button>
                <el-button size="small" @click="insertFormat('## ')">标题2</el-button>
                <el-button size="small" @click="insertFormat('### ')">标题3</el-button>
              </el-button-group>
              <el-button-group>
                <el-button size="small" @click="insertFormat('\n- ')">
                  <el-icon><list /></el-icon> 列表
                </el-button>
                <el-button size="small" @click="insertFormat('\n```\n', '\n```\n')">
                  <el-icon><document /></el-icon> 代码块
                </el-button>
                <el-button size="small" @click="insertFormat('[', '](url)')">
                  <el-icon><link /></el-icon> 链接
                </el-button>
              </el-button-group>
              <el-button size="small" @click="showPreview = !showPreview">
                <el-icon><view /></el-icon> {{ showPreview ? '编辑' : '预览' }}
              </el-button>
            </div>
            <div v-if="!showPreview" class="editor-container">
              <el-input
                v-model="form.content"
                type="textarea"
                :rows="20"
                placeholder="请输入作品内容，支持Markdown格式"
                ref="contentEditor"
              />
            </div>
            <div v-else class="preview-container">
              <div class="markdown-preview" v-html="renderedContent"></div>
            </div>
          </el-form-item>

          <el-form-item label="发布状态">
            <el-switch
              v-model="form.isPublished"
              :active-text="form.isPublished ? '已发布' : '草稿'"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="submitForm" :loading="submitting">
              {{ form.isPublished ? '发布作品' : '保存草稿' }}
            </el-button>
            <el-button @click="resetForm">重置</el-button>
            <el-button @click="router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </main>

    <!-- 页脚 -->
    <footer class="footer">
      <p>&copy; 2026 文学创作系统. All rights reserved.</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowDown,
  Delete as DeleteIcon,
  List,
  Document,
  Link,
  View
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { saveLiterature, getLiteratureDetail } from '@/api/literature'
import { marked } from 'marked'
import MessageNotification from '@/components/MessageNotification.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const contentEditor = ref(null)
const submitting = ref(false)
const isEdit = ref(false)
const showPreview = ref(false)

const form = reactive({
  id: null,
  title: '',
  author: userStore.user?.nickname || userStore.user?.username || '',
  type: 'ORIGINAL',
  category: '',
  description: '',
  tags: '',
  coverImage: '',
  content: '',
  creatorId: userStore.user?.userId,
  isSerial: false,
  serialIndex: 1,
  parentId: null,
  isPublished: true
})

const rules = {
  title: [
    { required: true, message: '请输入作品标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在2-100个字符之间', trigger: 'blur' }
  ],
  author: [
    { required: true, message: '请输入作者名称', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择作品类型', trigger: 'change' }
  ],
  category: [
    { required: true, message: '请选择作品分类', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入作品简介', trigger: 'blur' },
    { max: 200, message: '简介不能超过200个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入作品内容', trigger: 'blur' }
  ]
}

const renderedContent = computed(() => {
  if (!form.content) return '<p class="placeholder">暂无内容</p>'
  return marked(form.content)
})

const insertFormat = (before, after = '') => {
  const textarea = contentEditor.value?.$el?.querySelector('textarea')
  if (!textarea) return

  const start = textarea.selectionStart
  const end = textarea.selectionEnd
  const text = form.content
  const selectedText = text.substring(start, end)

  const newText = text.substring(0, start) + before + selectedText + after + text.substring(end)
  form.content = newText

  // 重新聚焦并设置光标位置
  setTimeout(() => {
    textarea.focus()
    textarea.setSelectionRange(
      start + before.length,
      end + before.length
    )
  }, 0)
}

const submitForm = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      const data = { ...form }
      data.isSerial = data.isSerial ? 1 : 0
      data.isPublished = data.isPublished ? 1 : 0

      await saveLiterature(data)
      ElMessage.success(isEdit.value ? '更新成功' : '发布成功')
      router.push('/my')
    } catch (error) {
      ElMessage.error('操作失败')
    } finally {
      submitting.value = false
    }
  })
}

const resetForm = () => {
  formRef.value?.resetFields()
}

const loadLiterature = async (id) => {
  try {
    const res = await getLiteratureDetail(id)
    const data = res.data

    Object.assign(form, {
      id: data.id,
      title: data.title,
      author: data.author,
      type: data.type,
      category: data.category,
      description: data.description,
      tags: data.tags,
      coverImage: data.coverImage,
      content: data.content,
      isSerial: data.isSerial === 1,
      serialIndex: data.serialIndex || 1,
      parentId: data.parentId,
      isPublished: data.isPublished === 1
    })
  } catch (error) {
    ElMessage.error('加载作品失败')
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
  if (route.params.id) {
    isEdit.value = true
    loadLiterature(route.params.id)
  }
})
</script>

<style scoped>
.create-container {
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
  max-width: 1000px;
  margin: 0 auto;
  padding: 40px 20px;
}

.page-header {
  margin-bottom: 40px;
  text-align: center;
}

.page-header h1 {
  font-size: 32px;
  margin-bottom: 10px;
  color: #333;
}

.page-header p {
  color: #999;
  font-size: 16px;
}

.create-form {
  background: white;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.tip {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.cover-preview {
  margin-top: 10px;
  width: 200px;
  height: 280px;
  border-radius: 4px;
  overflow: hidden;
  border: 1px solid #eee;
}

.cover-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.editor-toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
  flex-wrap: wrap;
  padding: 10px;
  background: #f9f9f9;
  border-radius: 4px;
}

.editor-container,
.preview-container {
  width: 100%;
  min-height: 400px;
}

.markdown-preview {
  min-height: 400px;
  padding: 20px;
  background: #f9f9f9;
  border-radius: 4px;
  line-height: 1.8;
  color: #333;
}

.markdown-preview :deep(h1),
.markdown-preview :deep(h2),
.markdown-preview :deep(h3) {
  margin-top: 20px;
  margin-bottom: 10px;
  font-weight: bold;
}

.markdown-preview :deep(p) {
  margin-bottom: 16px;
  text-indent: 2em;
}

.markdown-preview :deep(code) {
  background: #eee;
  padding: 2px 6px;
  border-radius: 3px;
}

.markdown-preview :deep(pre) {
  background: #2d2d2d;
  color: #ccc;
  padding: 16px;
  border-radius: 4px;
  overflow-x: auto;
}

.markdown-preview :deep(blockquote) {
  border-left: 4px solid #667eea;
  padding-left: 16px;
  color: #666;
  margin: 16px 0;
}

.placeholder {
  color: #999;
  text-align: center;
  padding: 40px;
}

.footer {
  background: #f5f5f5;
  padding: 30px 20px;
  text-align: center;
  color: #999;
  margin-top: auto;
}
</style>
