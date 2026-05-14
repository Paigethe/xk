<template>
  <div class="dashboard">
    <!-- 数据卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="12" :sm="12" :md="6" v-for="item in statCards" :key="item.key">
        <div class="stat-card" :class="'card-' + item.theme">
          <div class="stat-icon">
            <el-icon :size="28"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">{{ item.label }}</div>
            <div class="stat-value">{{ item.value ?? '-' }}</div>
            <div class="stat-extra" v-if="item.extra">
              <span>{{ item.extraLabel }}</span>
              <strong>{{ item.extra }}</strong>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="16">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">增长趋势</span>
              <el-radio-group v-model="trendDimension" size="small" @change="loadTrend">
                <el-radio-button label="user">新增用户</el-radio-button>
                <el-radio-button label="literature">新增作品</el-radio-button>
                <el-radio-button label="comment">新增评论</el-radio-button>
                <el-radio-button label="like">新增点赞</el-radio-button>
              </el-radio-group>
              <el-select v-model="trendDays" size="small" @change="loadTrend" style="width: 110px">
                <el-option :value="7" label="最近7天" />
                <el-option :value="14" label="最近14天" />
                <el-option :value="30" label="最近30天" />
              </el-select>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container" v-loading="trendLoading"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">热门作品 Top 10</span>
            </div>
          </template>
          <div ref="topChartRef" class="chart-container" v-loading="topLoading"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 待处理 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">待处理事项</span>
            </div>
          </template>
          <div class="todo-grid">
            <div class="todo-card" @click="goPending">
              <div class="todo-value">{{ overview.pendingLiteratures ?? 0 }}</div>
              <div class="todo-label">待审核作品</div>
              <el-button type="primary" link>立即处理 →</el-button>
            </div>
            <div class="todo-card warn" @click="goDisabled">
              <div class="todo-value">{{ overview.disabledUsers ?? 0 }}</div>
              <div class="todo-label">禁用中的用户</div>
              <el-button type="warning" link>查看列表 →</el-button>
            </div>
            <div class="todo-card info" @click="router.push('/admin/announcements')">
              <div class="todo-value">📢</div>
              <div class="todo-label">发布系统公告</div>
              <el-button link>去发布 →</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick, computed } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { User, Document, ChatLineRound, Star } from '@element-plus/icons-vue'
import { adminOverview, adminTrend, adminTopLiteratures } from '@/api/admin'

const router = useRouter()

const overview = ref({})
const trendDimension = ref('user')
const trendDays = ref(7)
const trendLoading = ref(false)
const topLoading = ref(false)

const trendChartRef = ref(null)
const topChartRef = ref(null)
let trendChart = null
let topChart = null

const statCards = computed(() => [
  {
    key: 'users', label: '总用户数', value: overview.value.totalUsers,
    icon: User, theme: 'purple',
    extraLabel: '今日新增', extra: overview.value.newUsersToday ?? 0
  },
  {
    key: 'lits', label: '作品总数', value: overview.value.totalLiteratures,
    icon: Document, theme: 'blue',
    extraLabel: '今日新增', extra: overview.value.newLiteraturesToday ?? 0
  },
  {
    key: 'comments', label: '评论总数', value: overview.value.totalComments,
    icon: ChatLineRound, theme: 'green',
    extraLabel: '今日新增', extra: overview.value.newCommentsToday ?? 0
  },
  {
    key: 'likes', label: '点赞总数', value: overview.value.totalLikes,
    icon: Star, theme: 'orange',
    extraLabel: '待审核', extra: overview.value.pendingLiteratures ?? 0
  }
])

const dimensionLabel = {
  user: '新增用户', literature: '新增作品',
  comment: '新增评论', like: '新增点赞'
}

const renderTrendChart = (data) => {
  if (!trendChart) return
  trendChart.setOption({
    grid: { top: 30, right: 20, bottom: 40, left: 50 },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: data.map(d => d.date.slice(5)),
      axisLine: { lineStyle: { color: '#d1d5db' } },
      axisLabel: { color: '#6b7280' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#f3f4f6' } },
      axisLabel: { color: '#6b7280' }
    },
    series: [{
      name: dimensionLabel[trendDimension.value],
      type: 'line',
      smooth: true,
      data: data.map(d => d.count),
      lineStyle: { width: 3, color: '#6366f1' },
      itemStyle: { color: '#6366f1' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(99, 102, 241, 0.3)' },
          { offset: 1, color: 'rgba(99, 102, 241, 0.02)' }
        ])
      }
    }]
  })
}

const renderTopChart = (data) => {
  if (!topChart) return
  const items = data.slice().reverse()
  topChart.setOption({
    grid: { top: 10, right: 20, bottom: 10, left: 100, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#f3f4f6' } }
    },
    yAxis: {
      type: 'category',
      data: items.map(d => d.title.length > 10 ? d.title.slice(0, 10) + '…' : d.title),
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#6b7280' }
    },
    series: [{
      type: 'bar',
      data: items.map(d => d.likeCount || 0),
      barWidth: 16,
      itemStyle: {
        borderRadius: [0, 8, 8, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#a78bfa' },
          { offset: 1, color: '#6366f1' }
        ])
      }
    }]
  })
}

const loadOverview = async () => {
  try {
    const res = await adminOverview()
    overview.value = res.data || {}
  } catch (e) {
    console.error(e)
  }
}

const loadTrend = async () => {
  trendLoading.value = true
  try {
    const res = await adminTrend(trendDimension.value, trendDays.value)
    renderTrendChart(res.data || [])
  } finally {
    trendLoading.value = false
  }
}

const loadTop = async () => {
  topLoading.value = true
  try {
    const res = await adminTopLiteratures(10)
    renderTopChart(res.data || [])
  } finally {
    topLoading.value = false
  }
}

const goPending = () => {
  router.push({ path: '/admin/literatures', query: { auditStatus: 'PENDING' } })
}
const goDisabled = () => {
  router.push({ path: '/admin/users', query: { status: '0' } })
}

const onResize = () => {
  trendChart?.resize()
  topChart?.resize()
}

onMounted(async () => {
  await loadOverview()
  await nextTick()
  trendChart = echarts.init(trendChartRef.value)
  topChart = echarts.init(topChartRef.value)
  await Promise.all([loadTrend(), loadTop()])
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  trendChart?.dispose()
  topChart?.dispose()
})
</script>

<style scoped>
.dashboard { padding-bottom: 20px; }

.stat-row { margin-bottom: 20px; }
.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  transition: transform 0.2s, box-shadow 0.2s;
  min-height: 110px;
  margin-bottom: 20px;
}
.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}
.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}
.card-purple .stat-icon { background: linear-gradient(135deg, #a78bfa, #6366f1); }
.card-blue .stat-icon { background: linear-gradient(135deg, #60a5fa, #3b82f6); }
.card-green .stat-icon { background: linear-gradient(135deg, #6ee7b7, #10b981); }
.card-orange .stat-icon { background: linear-gradient(135deg, #fcd34d, #f59e0b); }

.stat-content { flex: 1; min-width: 0; }
.stat-label { font-size: 13px; color: #6b7280; margin-bottom: 4px; }
.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #111827;
  line-height: 1.2;
  margin-bottom: 4px;
}
.stat-extra { font-size: 12px; color: #9ca3af; display: flex; gap: 6px; }
.stat-extra strong { color: #10b981; font-weight: 600; }

.chart-row { margin-bottom: 20px; }
.chart-card {
  border: none;
  border-radius: 12px;
  margin-bottom: 20px;
}
.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.chart-title { font-size: 16px; font-weight: 600; color: #111827; }
.chart-container { height: 320px; }

.todo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 16px;
}
.todo-card {
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.2s;
  background: linear-gradient(135deg, #eef2ff, #f5f3ff);
}
.todo-card.warn { background: linear-gradient(135deg, #fef3c7, #fff7ed); }
.todo-card.info { background: linear-gradient(135deg, #d1fae5, #ecfdf5); }
.todo-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}
.todo-value {
  font-size: 32px;
  font-weight: 700;
  color: #111827;
  margin-bottom: 6px;
}
.todo-label {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 12px;
}
</style>
