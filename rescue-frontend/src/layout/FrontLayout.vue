<template>
  <!-- 前台用户布局 -->
  <div class="front-layout">
    <!-- 顶部导航栏 -->
    <header class="front-header">
      <div class="header-container">
        <!-- 左侧Logo -->
        <div class="header-logo" @click="router.push('/home')">
          <el-icon class="logo-icon" :size="28"><House /></el-icon>
          <span class="logo-title">流浪动物救助驿站</span>
        </div>

        <!-- 中间导航链接 -->
        <nav class="header-nav">
          <router-link to="/home" class="nav-link" active-class="nav-active">首页</router-link>
          <router-link to="/animals" class="nav-link" active-class="nav-active">动物浏览</router-link>
          <router-link to="/help-list" class="nav-link" active-class="nav-active">求助信息</router-link>
          <router-link to="/donate" class="nav-link" active-class="nav-active">爱心捐赠</router-link>
          <router-link to="/volunteer" class="nav-link" active-class="nav-active">志愿者报名</router-link>
        </nav>

        <!-- 右侧用户区域 -->
        <div class="header-user">
          <!-- 已登录 -->
          <template v-if="userStore.isLoggedIn()">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-entry">
                <el-avatar :size="32" :src="avatarUrl" class="user-avatar">
                  <el-icon :size="16"><UserFilled /></el-icon>
                </el-avatar>
                <span class="user-nickname">{{ userStore.userInfo?.nickname || '用户' }}</span>
                <el-icon class="dropdown-caret"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item v-if="isStaffOrAdmin" command="admin">
                    <el-icon><Setting /></el-icon>后台管理
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <!-- 未登录 -->
          <template v-else>
            <el-button type="primary" plain size="default" @click="router.push('/login')">登录</el-button>
            <el-button type="primary" size="default" @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="front-main">
      <router-view />
    </main>

    <!-- 底部版权 -->
    <footer class="front-footer">
      <div class="footer-container">
        <div class="footer-top">
          <div class="footer-brand">
            <el-icon class="footer-logo-icon"><House /></el-icon>
            <span class="footer-brand-name">流浪动物救助驿站</span>
          </div>
        </div>
        <div class="footer-divider"></div>
        <div class="footer-bottom">
          <p>© 2026 流浪动物救助驿站管理系统 — 让每一个生命都有归属</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
/**
 * 前台用户布局组件
 * 包含顶部导航、内容区域和底部版权
 */
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox, ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

/** 用户头像地址 */
const avatarUrl = computed(() => {
  let avatar = userStore.userInfo?.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/uploads/')) avatar = avatar.substring('/uploads/'.length)
  return '/api/file/' + avatar
})

/** 判断是否管理员或工作人员（可进入后台） */
const isStaffOrAdmin = computed(() => {
  const roles = userStore.userInfo?.roles || []
  return roles.some(r => r.roleKey === 'admin' || r.roleKey === 'staff')
})

/** 下拉菜单操作 */
function handleCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'admin':
      router.push('/admin/dashboard')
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
    router.push('/home')
    ElMessage.success('已退出登录')
  }).catch(() => {})
}
</script>

<style scoped>
/* ===== 整体布局 ===== */
.front-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #F5F7FA;
}

/* ===== 顶部导航栏 ===== */
.front-header {
  width: 100%;
  height: 64px;
  background-color: #FFFFFF;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-container {
  max-width: 1280px;
  height: 100%;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* Logo */
.header-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
}

.logo-icon {
  color: #2196F3;
}

.logo-title {
  font-size: 18px;
  font-weight: 700;
  color: #1B3A5C;
  letter-spacing: 1px;
}

/* 导航链接 */
.header-nav {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-link {
  padding: 8px 18px;
  font-size: 15px;
  color: #555;
  border-radius: 6px;
  transition: all 0.2s ease;
  text-decoration: none;
  font-weight: 500;
}

.nav-link:hover {
  color: #2196F3;
  background-color: rgba(33, 150, 243, 0.06);
}

.nav-link.nav-active {
  color: #2196F3;
  background-color: rgba(33, 150, 243, 0.1);
  font-weight: 600;
}

/* 用户区域 */
.header-user {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.user-entry {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 10px;
  border-radius: 8px;
  transition: background-color 0.2s;
}

.user-entry:hover {
  background-color: #F5F7FA;
}

.user-avatar {
  background-color: #2196F3;
}

.user-nickname {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.dropdown-caret {
  font-size: 12px;
  color: #999;
}

/* ===== 主内容区 ===== */
.front-main {
  flex: 1;
  width: 100%;
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px 24px 40px;
}

/* ===== 底部版权 ===== */
.front-footer {
  background-color: #1B3A5C;
  color: rgba(255, 255, 255, 0.7);
  padding: 32px 24px 24px;
  margin-top: auto;
}

.footer-container {
  max-width: 1280px;
  margin: 0 auto;
}

.footer-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.footer-brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.footer-logo-icon {
  font-size: 22px;
  color: #2196F3;
}

.footer-brand-name {
  font-size: 16px;
  font-weight: 600;
  color: #FFFFFF;
}

.footer-links {
  display: flex;
  gap: 24px;
}

.footer-links a {
  color: rgba(255, 255, 255, 0.65);
  font-size: 14px;
  transition: color 0.2s;
  text-decoration: none;
}

.footer-links a:hover {
  color: #FFFFFF;
}

.footer-divider {
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
  margin: 20px 0;
}

.footer-bottom {
  text-align: center;
}

.footer-bottom p {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.45);
}

/* 页面切换动画 */
.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.25s ease;
}

.page-fade-enter-from,
.page-fade-leave-to {
  opacity: 0;
}
</style>
