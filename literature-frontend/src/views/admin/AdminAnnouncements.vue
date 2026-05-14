<template>
  <div class="page">
    <el-row :gutter="20">
      <el-col :xs="24" :md="14">
        <el-card shadow="never" class="form-card">
          <template #header>
            <div class="card-title">
              <el-icon><Bell /></el-icon>
              <span>发布系统公告</span>
            </div>
          </template>

          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="100px"
            @submit.prevent="handlePublish"
          >
            <el-form-item label="发送对象">
              <el-radio-group v-model="form.scope">
                <el-radio label="ALL">群发所有用户</el-radio>
                <el-radio label="PART">指定用户</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item v-if="form.scope === 'PART'" label="用户 ID" prop="receiverIds">
              <el-input
                v-model="form.receiverIdsText"
                placeholder="多个用户 ID 用英文逗号分隔，例如：10,11,12"
              />
            </el-form-item>

            <el-form-item label="公告标题" prop="title">
              <el-input
                v-model="form.title"
                placeholder="给用户一个醒目的标题"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="公告内容" prop="content">
              <el-input
                v-model="form.content"
                type="textarea"
                :rows="8"
                placeholder="请输入公告内容，支持换行"
                maxlength="2000"
                show-word-limit
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handlePublish">
                <el-icon><Promotion /></el-icon>&nbsp;发布公告
              </el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="10">
        <el-card shadow="never" class="tip-card">
          <template #header>
            <div class="card-title">
              <el-icon><InfoFilled /></el-icon>
              <span>预览 &amp; 说明</span>
            </div>
          </template>

          <div class="preview">
            <div class="preview-title">{{ form.title || '公告标题' }}</div>
            <div class="preview-meta">
              <el-tag size="small" type="danger">系统通知</el-tag>
              <span>刚刚</span>
            </div>
            <div class="preview-body">{{ form.content || '这里将展示公告的正文内容……' }}</div>
          </div>

          <el-divider />

          <ul class="tips">
            <li>群发会向所有状态为「正常」的用户发送</li>
            <li>公告发送后用户会收到站内消息，并通过 WebSocket 即时推送</li>
            <li>内容不要超过 2000 字，避免信息过载</li>
            <li>请勿发送敏感信息或外部链接</li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell, InfoFilled, Promotion } from '@element-plus/icons-vue'
import { adminPublishAnnouncement } from '@/api/admin'

const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  scope: 'ALL',
  receiverIdsText: '',
  title: '',
  content: ''
})

const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

const parseIds = (text) => {
  if (!text) return []
  return text.split(/[,，\s]+/).map(s => s.trim()).filter(Boolean).map(Number).filter(n => !isNaN(n))
}

const handlePublish = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  let receiverIds = null
  if (form.scope === 'PART') {
    receiverIds = parseIds(form.receiverIdsText)
    if (receiverIds.length === 0) {
      ElMessage.warning('请输入有效的用户 ID')
      return
    }
  }

  try {
    await ElMessageBox.confirm(
      form.scope === 'ALL'
        ? '确定向【全体用户】发送此公告吗？'
        : `确定向【${receiverIds.length}】位用户发送此公告吗？`,
      '发布确认', { type: 'warning' }
    )
  } catch {
    return
  }

  submitting.value = true
  try {
    const res = await adminPublishAnnouncement({
      title: form.title,
      content: form.content,
      receiverIds
    })
    ElMessage.success(`公告已发送给 ${res.data.sentCount} 位用户`)
    handleReset()
  } catch (e) {
    ElMessage.error(e.message || '发布失败')
  } finally {
    submitting.value = false
  }
}

const handleReset = () => {
  form.scope = 'ALL'
  form.receiverIdsText = ''
  form.title = ''
  form.content = ''
}
</script>

<style scoped>
.page { padding-bottom: 20px; }
.form-card, .tip-card { border: none; border-radius: 12px; margin-bottom: 20px; }

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #111827;
}

.preview {
  border: 1px dashed #d1d5db;
  border-radius: 10px;
  padding: 16px;
  background: linear-gradient(135deg, #eef2ff, #f5f3ff);
}
.preview-title {
  font-size: 16px;
  font-weight: 600;
  color: #111827;
  margin-bottom: 6px;
}
.preview-meta {
  display: flex;
  gap: 10px;
  align-items: center;
  font-size: 12px;
  color: #6b7280;
  margin-bottom: 12px;
}
.preview-body {
  white-space: pre-wrap;
  color: #374151;
  line-height: 1.7;
  min-height: 80px;
}

.tips {
  padding-left: 20px;
  color: #6b7280;
  font-size: 13px;
  line-height: 1.9;
  margin: 0;
}
</style>
