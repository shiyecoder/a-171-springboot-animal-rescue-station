<template>
  <!-- 后台管理布局：左侧菜单 + 顶部导航 + 内容区域 -->
  <el-container class="admin-layout" :class="{ 'is-mobile': isMobile }">
    <!-- 移动端遮罩层 -->
    <div v-if="isMobile && mobileMenuVisible" class="mobile-mask" @click="mobileMenuVisible = false"></div>
    <!-- 左侧菜单栏 -->
    <el-aside
      :width="asideWidth"
      class="aside"
      :class="{ 'aside-mobile': isMobile, 'aside-mobile-open': isMobile && mobileMenuVisible }"
    >
      <div class="logo">
        <img src="../assets/logo.svg" alt="logo" class="logo-icon" v-if="!isCollapse" />
        <span v-if="!isCollapse" class="logo-text">救助驿站管理</span>
        <el-icon v-else style="color: #fff; font-size: 24px;"><Cat /></el-icon>
      </div>
      <el-scrollbar>
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :router="false"
          background-color="#1e2a3a"
          text-color="#b0bec5"
          active-text-color="#ffffff"
          @select="handleMenuSelect"
        >
          <template v-for="menu in menuList" :key="menu.id">
            <!-- 无子菜单的菜单项 -->
            <el-menu-item v-if="!menu.children || menu.children.length === 0" :index="menu.path">
              <el-icon><component :is="menu.icon" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </el-menu-item>
            <!-- 有子菜单的子菜单组 -->
            <el-sub-menu v-else :index="menu.path">
              <template #title>
                <el-icon><component :is="menu.icon" /></el-icon>
                <span>{{ menu.menuName }}</span>
              </template>
              <el-menu-item v-for="child in menu.children" :key="child.id" :index="child.path">
                <el-icon><component :is="child.icon" /></el-icon>
                <span>{{ child.menuName }}</span>
              </el-menu-item>
            </el-sub-menu>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleAside">
            <Expand v-if="isCollapse || (isMobile && !mobileMenuVisible)" /><Fold v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>首页</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="avatarUrl">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人设置</el-dropdown-item>
                <el-dropdown-item command="home">返回前台</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <!-- 内容区域 -->
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../store'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const isCollapse = ref(false)

/** 移动端状态 */
const isMobile = ref(false)
const mobileMenuVisible = ref(false)
const checkMobile = () => {
  isMobile.value = window.innerWidth <= 768
  if (!isMobile.value) {
    mobileMenuVisible.value = false
  }
}
onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', checkMobile)
})

const asideWidth = computed(() => {
  if (isMobile.value) return '220px'
  return isCollapse.value ? '64px' : '220px'
})

const toggleAside = () => {
  if (isMobile.value) {
    mobileMenuVisible.value = !mobileMenuVisible.value
  } else {
    isCollapse.value = !isCollapse.value
  }
}

/** 路由变化时自动关闭移动端抽屉 */
watch(() => route.path, () => {
  if (isMobile.value) mobileMenuVisible.value = false
})

/** 当前激活的菜单路径 */
const activeMenu = computed(() => {
  const path = route.path.replace('/admin', '')
  return path || '/dashboard'
})

/** 菜单列表（从store中获取） */
const menuList = computed(() => userStore.menuList)

/** 用户头像URL */
const avatarUrl = computed(() => {
  const avatar = userStore.userInfo?.avatar
  if (!avatar) return ''
  return avatar
})

/** 页面加载时获取菜单数据 */
onMounted(async () => {
  if (!userStore.userInfo) {
    await userStore.refreshUserInfo()
  }
  await userStore.loadMenus()
})

/** 菜单点击跳转 */
const handleMenuSelect = (index) => {
  router.push('/admin' + index)
}

/** 用户下拉菜单操作 */
const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/admin/system/profile')
      break
    case 'home':
      router.push('/home')
      break
    case 'logout':
      userStore.logout()
      router.push('/login')
      break
  }
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
}
.aside {
  background-color: #1e2a3a;
  transition: width 0.3s;
  overflow: hidden;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background-color: #162231;
}
.logo-icon {
  width: 32px;
  height: 32px;
}
.logo-text {
  color: #ffffff;
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
}
.el-menu {
  border-right: none;
}
.header {
  background-color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  padding: 0 20px;
  z-index: 10;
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
}
.collapse-btn:hover {
  color: #2b5ea2;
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
  color: #606266;
}
.username {
  font-size: 14px;
}
.main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
/* 菜单激活高亮 */
.el-menu-item.is-active {
  background-color: #2b5ea2 !important;
}

/* ============ 移动端适配 ============ */
.mobile-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  z-index: 999;
}
@media screen and (max-width: 768px) {
  .admin-layout.is-mobile .aside {
    position: fixed;
    top: 0;
    left: 0;
    bottom: 0;
    z-index: 1000;
    transform: translateX(-100%);
    transition: transform 0.25s ease;
  }
  .admin-layout.is-mobile .aside.aside-mobile-open {
    transform: translateX(0);
  }
  .admin-layout.is-mobile .header {
    padding: 0 12px;
  }
  .admin-layout.is-mobile .username,
  .admin-layout.is-mobile .el-breadcrumb {
    display: none;
  }
  .main {
    padding: 12px !important;
  }
}
</style>
