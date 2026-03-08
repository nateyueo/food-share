<script setup>
import { useRouter, useRoute } from 'vue-router'
import { Bowl, DataLine, Files, User, Menu, Picture } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const handleLogout = () => {
  userStore.logout()
  router.push('/')
}
</script>

<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="logo" @click="router.push('/')">
        <el-icon size="24"><Bowl /></el-icon>
        <span>FoodShare 管理</span>
      </div>

      <nav class="menu">
        <router-link to="/admin/dashboard" class="menu-item" :class="{ active: route.path === '/admin/dashboard' }">
          <el-icon><DataLine /></el-icon>
          数据看板
        </router-link>
        <router-link to="/admin/food" class="menu-item" :class="{ active: route.path === '/admin/food' }">
          <el-icon><Files /></el-icon>
          食谱管理
        </router-link>
        <router-link to="/admin/category" class="menu-item" :class="{ active: route.path === '/admin/category' }">
          <el-icon><Menu /></el-icon>
          分类管理
        </router-link>
        <router-link to="/admin/background" class="menu-item" :class="{ active: route.path === '/admin/background' }">
          <el-icon><Picture /></el-icon>
          背景管理
        </router-link>
        <router-link to="/admin/user" class="menu-item" :class="{ active: route.path === '/admin/user' }">
          <el-icon><User /></el-icon>
          用户管理
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <div class="admin-info">
          <el-avatar :size="32" :src="userStore.user?.avatar" />
          <span>{{ userStore.user?.nickname }}</span>
        </div>
        <el-button link @click="handleLogout">退出</el-button>
      </div>
    </aside>

    <main class="main-body">
      <header class="top-bar">
        <h2>{{ route.meta.title || '系统管理' }}</h2>
      </header>
      <div class="page-content">
        <router-view />
      </div>
    </main>
  </div>
</template>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
  background-color: #f3f4f6;
}

.sidebar {
  width: 240px;
  background: #1f2937;
  color: white;
  display: flex;
  flex-direction: column;
}

.logo {
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
  font-weight: 700;
  font-size: 18px;
  cursor: pointer;
}

.menu {
  flex: 1;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  color: #9ca3af;
  text-decoration: none;
  border-radius: 8px;
  transition: all 0.2s;
  font-size: 14px;
}

.menu-item:hover {
  background: #374151;
  color: white;
}

.menu-item.active {
  background: var(--primary-color);
  color: white;
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid #374151;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.main-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.top-bar {
  height: 64px;
  background: white;
  border-bottom: 1px solid #e5e7eb;
  padding: 0 32px;
  display: flex;
  align-items: center;
}

.top-bar h2 {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.page-content {
  flex: 1;
  padding: 32px;
  overflow-y: auto;
}
</style>
