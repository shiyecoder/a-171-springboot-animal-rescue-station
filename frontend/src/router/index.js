/**
 * 路由配置
 * 定义前台门户和后台管理两套路由体系
 */
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/login/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/login/Register.vue') },
  {
    path: '/',
    component: () => import('../layouts/PortalLayout.vue'),
    redirect: '/home',
    children: [
      { path: 'home', name: 'Home', component: () => import('../views/portal/Home.vue') },
      { path: 'animals', name: 'Animals', component: () => import('../views/portal/Animals.vue') },
      { path: 'animals/:id', name: 'AnimalDetail', component: () => import('../views/portal/AnimalDetail.vue') },
      { path: 'help', name: 'HelpList', component: () => import('../views/portal/HelpList.vue') },
      { path: 'donate', name: 'Donate', component: () => import('../views/portal/Donate.vue') },
      { path: 'volunteer', name: 'Volunteer', component: () => import('../views/portal/Volunteer.vue') },
      { path: 'profile', name: 'UserProfile', component: () => import('../views/portal/Profile.vue') }
    ]
  },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'system/user', name: 'UserManage', component: () => import('../views/admin/system/User.vue') },
      { path: 'system/role', name: 'RoleManage', component: () => import('../views/admin/system/Role.vue') },
      { path: 'system/menu', name: 'MenuManage', component: () => import('../views/admin/system/Menu.vue') },
      { path: 'system/profile', name: 'AdminProfile', component: () => import('../views/admin/system/Profile.vue') },
      { path: 'animal/category', name: 'AnimalCategory', component: () => import('../views/admin/animal/Category.vue') },
      { path: 'animal/info', name: 'AnimalInfo', component: () => import('../views/admin/animal/Info.vue') },
      { path: 'rescue/record', name: 'RescueRecord', component: () => import('../views/admin/rescue/Record.vue') },
      { path: 'adoption/apply', name: 'AdoptionApply', component: () => import('../views/admin/adoption/Apply.vue') },
      { path: 'adoption/record', name: 'AdoptionRecord', component: () => import('../views/admin/adoption/Record.vue') },
      { path: 'donation/record', name: 'DonationRecord', component: () => import('../views/admin/donation/Record.vue') },
      { path: 'volunteer/apply', name: 'VolunteerApply', component: () => import('../views/admin/volunteer/Apply.vue') },
      { path: 'community/help', name: 'HelpPostManage', component: () => import('../views/admin/community/Help.vue') },
      { path: 'community/feedback', name: 'FeedbackManage', component: () => import('../views/admin/community/Feedback.vue') },
      { path: 'notice/list', name: 'NoticeManage', component: () => import('../views/admin/notice/List.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：后台页面需要登录
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path.startsWith('/admin') && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
