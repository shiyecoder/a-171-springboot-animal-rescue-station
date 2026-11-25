<template>
  <!-- 后台管理布局 -->
  <div class="admin-layout">
    <!-- 左侧边栏 -->
    <aside class="sidebar" :class="{ 'is-collapsed': isCollapsed }">
      <!-- Logo区域 -->
      <div class="sidebar-logo">
        <el-icon class="logo-icon"><House /></el-icon>
        <span v-show="!isCollapsed" class="logo-text">流浪动物救助驿站</span>
      </div>
      <!-- 菜单 -->
      <el-scrollbar class="sidebar-menu-wrap">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapsed"
          :collapse-transition="false"
          background-color="#1B3A5C"
          text-color="rgba(255,255,255,0.75)"
          active-text-color="#FFFFFF"
          class="sidebar-menu"
          @select="handleMenuSelect"
        >
          <template v-for="menu in filteredMenus" :key="menu.id">
            <!-- 有子菜单的目录 -->
            <el-sub-menu v-if="hasVisibleChildren(menu)" :index="menu.path || String(menu.id)">
              <template #title>
                <el-icon v-if="resolveIcon(menu.icon)"><component :is="resolveIcon(menu.icon)" /></el-icon>
                <span>{{ menu.menuName }}</span>
              </template>
              <template v-for="child in filterMenuItems(menu.children)" :key="child.id">
                <!-- 二级子菜单 -->
                <el-sub-menu v-if="hasVisibleChildren(child)" :index="child.path || String(child.id)">
                  <template #title>
                    <el-icon v-if="resolveIcon(child.icon)"><component :is="resolveIcon(child.icon)" /></el-icon>
                    <span>{{ child.menuName }}</span>
                  </template>
                  <el-menu-item
                    v-for="sub in filterMenuItems(child.children)"
                    :key="sub.id"
                    :index="sub.path"
                  >
                    <el-icon v-if="resolveIcon(sub.icon)"><component :is="resolveIcon(sub.icon)" /></el-icon>
                    <span>{{ sub.menuName }}</span>
                  </el-menu-item>
                </el-sub-menu>
                <!-- 二级菜单项 -->
                <el-menu-item v-else :index="child.path">
                  <el-icon v-if="resolveIcon(child.icon)"><component :is="resolveIcon(child.icon)" /></el-icon>
                  <span>{{ child.menuName }}</span>
                </el-menu-item>
              </template>
            </el-sub-menu>
            <!-- 没有子菜单的菜单项 -->
            <el-menu-item v-else :index="menu.path">
              <el-icon v-if="resolveIcon(menu.icon)"><component :is="resolveIcon(menu.icon)" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </aside>

    <!-- 右侧内容区 -->
    <div class="main-wrapper">
      <!-- 顶部导航栏 -->
      <header class="top-header">
        <div class="header-left">
          <!-- 折叠按钮 -->
          <el-icon class="collapse-btn" @click="toggleSidebar">
            <Fold v-if="!isCollapsed" />
            <Expand v-else />
          </el-icon>
          <!-- 面包屑 -->
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <!-- 用户下拉菜单 -->
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="avatarUrl" class="user-avatar">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">{{ userStore.userInfo?.nickname || '管理员' }}</span>
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 主内容区 -->
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
/**
 * 后台管理布局组件
 * 包含侧边栏导航、顶部栏和内容区域
 */
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox, ElMessage } from 'element-plus'
import * as ElementPlusIcons from '@element-plus/icons-vue'

const iconMap = {}
for (const [key, component] of Object.entries(ElementPlusIcons)) {
  iconMap[key] = component
}

function resolveIcon(iconName) {
  if (!iconName) return null
  return iconMap[iconName] || null
}

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 侧边栏折叠状态
const isCollapsed = ref(false)

/** 切换侧边栏折叠 */
function toggleSidebar() {
  isCollapsed.value = !isCollapsed.value
}

/** 用户头像地址 */
const avatarUrl = computed(() => {
  let avatar = userStore.userInfo?.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/uploads/')) avatar = avatar.substring('/uploads/'.length)
  return '/api/file/' + avatar
})

/** 当前激活的菜单 */
const activeMenu = computed(() => route.path)

/**
 * 过滤菜单：只保留目录(0)和菜单(1)，排除按钮(2)
 */
const filteredMenus = computed(() => {
  const menus = userStore.userInfo?.menus || []
  return filterMenuItems(menus)
})

/** 递归过滤掉按钮类型的菜单 */
function filterMenuItems(menus) {
  if (!menus) return []
  return menus
    .filter(m => m.menuType === 0 || m.menuType === 1)
    .map(m => ({
      ...m,
      children: m.children ? filterMenuItems(m.children) : []
    }))
}

/** 判断是否有可见子菜单 */
function hasVisibleChildren(menu) {
  const children = filterMenuItems(menu.children)
  return children && children.length > 0
}

/** 面包屑导航 */
const breadcrumbs = computed(() => {
  const matched = route.matched.filter(
    item => item.meta && item.meta.title && item.path !== '/admin'
  )
  return matched.map(item => ({
    path: item.path,
    title: item.meta.title
  }))
})

/** 菜单选中时手动导航 */
function handleMenuSelect(index) {
  if (index && index !== route.path) {
    router.push(index)
  }
}

/** 下拉菜单操作 */
function handleCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/admin/profile')
      break
    case 'password':
      router.push('/admin/profile')
      break
    case 'logout':
      handleLogout()
      break
  }
}

/** 退出登录 */
function handleLogout() {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
    ElMessage.success('已退出登录')
  }).catch(() => {})
}
</script>

<style scoped>
/* ===== 整体布局 ===== */
.admin-layout {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

/* ===== 侧边栏 ===== */
.sidebar {
  width: 220px;
  height: 100vh;
  background-color: #1B3A5C;
  display: flex;
  flex-direction: column;
  transition: width 0.28s ease;
  overflow: hidden;
  flex-shrink: 0;
  position: relative;
  z-index: 10;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.12);
}

.sidebar.is-collapsed {
  width: 64px;
}

/* Logo区域 */
.sidebar-logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  flex-shrink: 0;
  gap: 10px;
  overflow: hidden;
  white-space: nowrap;
}

.logo-icon {
  font-size: 24px;
  color: #2196F3;
  flex-shrink: 0;
}

.logo-text {
  font-size: 15px;
  font-weight: 600;
  color: #FFFFFF;
  letter-spacing: 1px;
}

/* 菜单区域 */
.sidebar-menu-wrap {
  flex: 1;
  overflow: hidden;
}

.sidebar-menu {
  border-right: none !important;
}

/* 菜单激活项高亮 */
.sidebar-menu :deep(.el-menu-item.is-active) {
  background-color: #2196F3 !important;
  color: #FFFFFF !important;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background-color: rgba(33, 150, 243, 0.25) !important;
}

.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(33, 150, 243, 0.15) !important;
}

/* 折叠状态弹出层深色背景 */
.sidebar-menu :deep(.el-menu--popup) {
  background-color: #1B3A5C !important;
}

/* ===== 右侧内容区 ===== */
.main-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background-color: #F5F7FA;
}

/* ===== 顶部栏 ===== */
.top-header {
  height: 56px;
  background-color: #FFFFFF;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  flex-shrink: 0;
  z-index: 5;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
  transition: color 0.2s;
}

.collapse-btn:hover {
  color: #2196F3;
}

.breadcrumb {
  line-height: 56px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background-color 0.2s;
}

.user-info:hover {
  background-color: #F5F7FA;
}

.user-avatar {
  background-color: #2196F3;
}

.user-name {
  font-size: 14px;
  color: #333;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-arrow {
  font-size: 12px;
  color: #909399;
}

/* ===== 主内容区 ===== */
.main-content {
  flex: 1;
  overflow: auto;
  padding: 20px;
}

/* 路由切换动画 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
