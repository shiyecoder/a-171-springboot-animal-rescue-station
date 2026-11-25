/**
 * 路由配置
 * 包含后台管理和前台用户两套路由
 */
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // ============ 登录注册 ============
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册' }
  },

  // ============ 后台管理 ============
  {
    path: '/admin',
    component: () => import('@/layout/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页' }
      },
      // 系统管理
      {
        path: 'system/user',
        name: 'UserManage',
        component: () => import('@/views/system/user.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'system/role',
        name: 'RoleManage',
        component: () => import('@/views/system/role.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'system/menu',
        name: 'MenuManage',
        component: () => import('@/views/system/menu.vue'),
        meta: { title: '菜单管理' }
      },
      // 动物管理
      {
        path: 'animal/category',
        name: 'AnimalCategory',
        component: () => import('@/views/animal/category.vue'),
        meta: { title: '动物分类' }
      },
      {
        path: 'animal/info',
        name: 'AnimalInfo',
        component: () => import('@/views/animal/info.vue'),
        meta: { title: '动物信息' }
      },
      // 救助管理
      {
        path: 'rescue/record',
        name: 'RescueRecord',
        component: () => import('@/views/rescue/record.vue'),
        meta: { title: '救助记录' }
      },
      // 领养管理
      {
        path: 'adoption/apply',
        name: 'AdoptionApply',
        component: () => import('@/views/adoption/apply.vue'),
        meta: { title: '领养申请' }
      },
      {
        path: 'adoption/record',
        name: 'AdoptionRecord',
        component: () => import('@/views/adoption/record.vue'),
        meta: { title: '领养记录' }
      },
      // 社区互动
      {
        path: 'community/help',
        name: 'HelpPost',
        component: () => import('@/views/community/help.vue'),
        meta: { title: '求助帖管理' }
      },
      {
        path: 'community/feedback',
        name: 'Feedback',
        component: () => import('@/views/community/feedback.vue'),
        meta: { title: '用户反馈' }
      },
      // 捐赠管理
      {
        path: 'donation/record',
        name: 'DonationRecord',
        component: () => import('@/views/donation/record.vue'),
        meta: { title: '捐赠记录' }
      },
      // 志愿者管理
      {
        path: 'volunteer/apply',
        name: 'VolunteerApply',
        component: () => import('@/views/volunteer/apply.vue'),
        meta: { title: '志愿者申请' }
      },
      // 公告管理
      {
        path: 'notice/list',
        name: 'NoticeList',
        component: () => import('@/views/notice/list.vue'),
        meta: { title: '公告通知' }
      },
      // 个人信息
      {
        path: 'profile',
        name: 'AdminProfile',
        component: () => import('@/views/system/profile.vue'),
        meta: { title: '个人信息' }
      }
    ]
  },

  // ============ 前台页面 ============
  {
    path: '/',
    component: () => import('@/layout/FrontLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/front/home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'animals',
        name: 'Animals',
        component: () => import('@/views/front/animals.vue'),
        meta: { title: '动物浏览' }
      },
      {
        path: 'animal/:id',
        name: 'AnimalDetail',
        component: () => import('@/views/front/animalDetail.vue'),
        meta: { title: '动物详情' }
      },
      {
        path: 'help-list',
        name: 'HelpList',
        component: () => import('@/views/front/helpList.vue'),
        meta: { title: '求助信息' }
      },
      {
        path: 'donate',
        name: 'Donate',
        component: () => import('@/views/front/donate.vue'),
        meta: { title: '爱心捐赠' }
      },
      {
        path: 'volunteer',
        name: 'VolunteerFront',
        component: () => import('@/views/front/volunteer.vue'),
        meta: { title: '志愿者报名' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/front/profile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },

  // 404 重定向
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 全局路由守卫
 * 检查登录状态，未登录用户跳转到登录页
 */
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + '流浪动物救助驿站'

  const token = localStorage.getItem('token')
  // 需要登录的页面
  const needAuth = to.path.startsWith('/admin') || to.path === '/profile'

  if (needAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
