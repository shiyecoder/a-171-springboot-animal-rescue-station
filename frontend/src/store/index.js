/**
 * Pinia状态管理
 * 管理用户登录状态、菜单信息等全局共享数据
 */
import { defineStore } from 'pinia'
import { getUserInfo, getMenuTreeByRole } from '../api'

/**
 * 用户状态管理Store
 * 存储用户信息、菜单数据，提供登录/登出/刷新等操作
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    menuList: []
  }),
  actions: {
    /** 设置用户信息并持久化到localStorage */
    setUserInfo(info) {
      this.userInfo = info
      localStorage.setItem('userInfo', JSON.stringify(info))
    },
    /** 清除用户信息并跳转登录页 */
    logout() {
      this.userInfo = null
      this.menuList = []
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    },
    /** 从后端刷新用户信息 */
    async refreshUserInfo() {
      const res = await getUserInfo()
      if (res.code === 200) {
        this.setUserInfo(res.data)
      }
    },
    /** 加载当前角色的菜单树 */
    async loadMenus() {
      const res = await getMenuTreeByRole()
      if (res.code === 200) {
        this.menuList = res.data || []
      }
    },
    /** 更新头像（修改后同步更新状态） */
    updateAvatar(avatar) {
      if (this.userInfo) {
        this.userInfo.avatar = avatar
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      }
    }
  }
})
