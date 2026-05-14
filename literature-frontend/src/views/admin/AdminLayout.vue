<template>
  <el-container class="admin-layout">
    <el-aside :width="collapse ? '64px' : '220px'" class="admin-aside">
      <div class="logo-bar" @click="router.push('/admin')">
        <span class="logo-icon">📚</span>
        <span v-show="!collapse" class="logo-text">管理后台</span>
      </div>
      <el-menu
        :default-active="route.path"
        :collapse="collapse"
        :collapse-transition="false"
        background-color="#1f2937"
        text-color="#cbd5e1"
        active-text-color="#ffffff"
        router
        class="admin-menu"
      >
        <el-menu-item index="/admin">
          <el-icon><Odometer /></el-icon>
          <template #title>数据仪表盘</template>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/literatures">
          <el-icon><Document /></el-icon>
          <template #title>作品管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/comments">
          <el-icon><ChatLineRound /></el-icon>
          <template #title>评论管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/announcements">
          <el-icon><Bell /></el-icon>
          <template #title>系统公告</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="admin-header">
        <div class="header-left">
          <el-button text @click="collapse = !collapse" class="collapse-btn">
            <el-icon :size="20">
              <Fold v-if="!collapse" />
              <Expand v-else />
            </el-icon>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">管理后台</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentMenuName }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-button text @click="router.push('/home')">
            <el-icon><HomeFilled /></el-icon>
            <span style="margin-left: 4px">返回前台</span>
          </el-button>
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.user?.avatar">
                {{ (userStore.user?.nickname || 'A').charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ userStore.user?.nickname || userStore.user?.username }}</span>
              <el-tag size="small" type="danger" style="margin-left: 8px">管理员</el-tag>
              <el-icon style="margin-left: 4px"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Odometer, User, Document, ChatLineRound, Bell,
  Fold, Expand, HomeFilled, ArrowDown
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const collapse = ref(false)

const menuMap = {
  '/admin': '数据仪表盘',
  '/admin/users': '用户管理',
  '/admin/literatures': '作品管理',
  '/admin/comments': '评论管理',
  '/admin/announcements': '系统公告'
}

const currentMenuName = computed(() => menuMap[route.path] || '')

const handleCommand = (cmd) => {
  if (cmd === 'profile') router.push('/profile')
  else if (cmd === 'logout') {
    userStore.logout()
    ElMessage.success('已退出')
    router.push('/login')
  }
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
}
.admin-aside {
  background: #1f2937;
  transition: width 0.25s;
  overflow: hidden;
}
.logo-bar {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  border-bottom: 1px solid #374151;
  cursor: pointer;
}
.logo-icon {
  font-size: 24px;
}
.admin-menu {
  border-right: none;
  height: calc(100vh - 60px);
}
.admin-menu:not(.el-menu--collapse) {
  width: 220px;
}
.admin-header {
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 60px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.collapse-btn {
  padding: 6px;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px;
  border-radius: 20px;
  cursor: pointer;
  transition: background 0.2s;
}
.user-info:hover {
  background: #f3f4f6;
}
.user-name {
  font-size: 14px;
  color: #374151;
}
.admin-main {
  background: #f5f7fa;
  padding: 20px;
}
</style>
