<template>
  <div class="portal-layout">
    <header class="portal-header">
      <div class="header-content">
        <div class="brand" @click="router.push('/home')">
          <span class="brand-icon">🐾</span>
          <span class="brand-text">流浪动物救助驿站</span>
        </div>
        <nav class="nav-menu nav-menu-desktop">
          <router-link to="/home" class="nav-item" :class="{ active: route.path === '/home' }">首页</router-link>
          <router-link to="/animals" class="nav-item" :class="{ active: route.path.startsWith('/animals') }">动物浏览</router-link>
          <router-link to="/help" class="nav-item" :class="{ active: route.path === '/help' }">求助信息</router-link>
          <router-link to="/donate" class="nav-item" :class="{ active: route.path === '/donate' }">爱心捐赠</router-link>
          <router-link to="/volunteer" class="nav-item" :class="{ active: route.path === '/volunteer' }">志愿者申请</router-link>
        </nav>
        <div class="header-actions header-actions-desktop">
          <template v-if="userStore.userInfo">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" :src="userStore.userInfo.avatar || ''">
                  <el-icon><UserFilled /></el-icon>
                </el-avatar>
                <span>{{ userStore.userInfo.nickname || userStore.userInfo.username }}</span>
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="admin" v-if="userStore.userInfo.roleName === '管理员' || userStore.userInfo.roleKey === 'admin'">后台管理</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="router.push('/login')" class="btn-login">登录</el-button>
            <el-button @click="router.push('/register')" class="btn-register">注册</el-button>
          </template>
        </div>
        <!-- 移动端汉堡按钮 -->
        <el-icon class="hamburger" @click="drawerVisible = true"><Menu /></el-icon>
      </div>
    </header>

    <!-- 移动端抽屉导航 -->
    <el-drawer v-model="drawerVisible" direction="rtl" size="75%" :with-header="false" class="mobile-nav-drawer">
      <div class="drawer-user">
        <template v-if="userStore.userInfo">
          <el-avatar :size="48" :src="userStore.userInfo.avatar || ''">
            <el-icon><UserFilled /></el-icon>
          </el-avatar>
          <div class="drawer-user-name">{{ userStore.userInfo.nickname || userStore.userInfo.username }}</div>
        </template>
        <template v-else>
          <div class="drawer-auth">
            <el-button type="primary" class="btn-login" @click="goAndClose('/login')">登录</el-button>
            <el-button class="btn-register" @click="goAndClose('/register')">注册</el-button>
          </div>
        </template>
      </div>
      <ul class="drawer-menu">
        <li :class="{ active: route.path === '/home' }" @click="goAndClose('/home')">首页</li>
        <li :class="{ active: route.path.startsWith('/animals') }" @click="goAndClose('/animals')">动物浏览</li>
        <li :class="{ active: route.path === '/help' }" @click="goAndClose('/help')">求助信息</li>
        <li :class="{ active: route.path === '/donate' }" @click="goAndClose('/donate')">爱心捐赠</li>
        <li :class="{ active: route.path === '/volunteer' }" @click="goAndClose('/volunteer')">志愿者申请</li>
        <template v-if="userStore.userInfo">
          <li class="divider"></li>
          <li @click="goAndClose('/profile')">个人中心</li>
          <li v-if="userStore.userInfo.roleName === '管理员' || userStore.userInfo.roleKey === 'admin'" @click="goAndClose('/admin/dashboard')">后台管理</li>
          <li class="logout" @click="handleLogoutMobile">退出登录</li>
        </template>
      </ul>
    </el-drawer>

    <main class="portal-main">
      <router-view />
    </main>
    <footer class="portal-footer">
      <p>© 2026 流浪动物救助驿站 — 让每一个生命都被温柔以待</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../store'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const drawerVisible = ref(false)

const goAndClose = (path) => {
  drawerVisible.value = false
  router.push(path)
}
const handleLogoutMobile = () => {
  drawerVisible.value = false
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  if (localStorage.getItem('token') && !userStore.userInfo) {
    userStore.refreshUserInfo()
  }
})

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'admin':
      router.push('/admin/dashboard')
      break
    case 'logout':
      userStore.logout()
      router.push('/login')
      break
  }
}
</script>

<style scoped>
.portal-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #faf8f5;
}
.portal-header {
  background: #fff;
  border-bottom: 1px solid #eee;
  position: sticky;
  top: 0;
  z-index: 100;
}
.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}
.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}
.brand-icon {
  font-size: 22px;
}
.brand-text {
  font-size: 17px;
  font-weight: 600;
  color: #3d3d3d;
}
.nav-menu {
  display: flex;
  gap: 28px;
}
.nav-item {
  text-decoration: none;
  color: #666;
  font-size: 14px;
  font-weight: 500;
  padding: 4px 0;
  border-bottom: 2px solid transparent;
  transition: color 0.2s, border-color 0.2s;
}
.nav-item:hover,
.nav-item.active {
  color: #d08c60;
  border-bottom-color: #d08c60;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
.btn-login {
  background: #d08c60;
  border-color: #d08c60;
  border-radius: 6px;
}
.btn-login:hover {
  background: #c07a50;
  border-color: #c07a50;
}
.btn-register {
  border-radius: 6px;
  color: #d08c60;
  border-color: #d08c60;
}
.btn-register:hover {
  color: #c07a50;
  border-color: #c07a50;
  background: #fdf5ef;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #555;
  font-size: 14px;
}
.portal-main {
  flex: 1;
}
.portal-footer {
  text-align: center;
  padding: 20px;
  font-size: 13px;
  background: #3d3d3d;
  color: #aaa;
}

/* 汉堡按钮：默认隐藏 */
.hamburger {
  display: none;
  font-size: 24px;
  color: #555;
  cursor: pointer;
}

/* 抽屉菜单 */
.drawer-user {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 16px 16px;
  border-bottom: 1px solid #f0ece8;
  gap: 10px;
}
.drawer-user-name {
  font-size: 15px;
  color: #3d3d3d;
  font-weight: 500;
}
.drawer-auth {
  display: flex;
  gap: 10px;
  width: 100%;
  justify-content: center;
}
.drawer-menu {
  list-style: none;
  padding: 8px 0;
  margin: 0;
}
.drawer-menu li {
  padding: 14px 22px;
  font-size: 15px;
  color: #444;
  cursor: pointer;
  border-bottom: 1px solid #f7f3ef;
}
.drawer-menu li.active {
  color: #d08c60;
  background: #fdf5ef;
  font-weight: 500;
}
.drawer-menu li.logout {
  color: #c0392b;
}
.drawer-menu li.divider {
  padding: 0;
  height: 8px;
  background: #faf8f5;
  border: none;
}

@media screen and (max-width: 768px) {
  .header-content {
    padding: 0 14px;
    height: 54px;
  }
  .brand-text {
    font-size: 15px;
  }
  .nav-menu-desktop,
  .header-actions-desktop {
    display: none !important;
  }
  .hamburger {
    display: inline-flex;
  }
  .portal-footer {
    padding: 16px 12px;
    font-size: 12px;
  }
}
</style>
