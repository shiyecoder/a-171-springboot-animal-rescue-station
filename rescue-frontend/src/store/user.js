/**
 * Pinia 用户状态管理
 * 管理登录状态、用户信息等全局状态
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  // 用户信息
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  // Token
  const token = ref(localStorage.getItem('token') || '')

  /**
   * 设置登录信息
   */
  function setLogin(user, tokenStr) {
    userInfo.value = user
    token.value = tokenStr
    localStorage.setItem('userInfo', JSON.stringify(user))
    localStorage.setItem('token', tokenStr)
  }

  /**
   * 清除登录信息
   */
  function logout() {
    userInfo.value = null
    token.value = ''
    localStorage.removeItem('userInfo')
    localStorage.removeItem('token')
  }

  /**
   * 局部更新用户信息字段（如修改昵称、头像后同步到全局）
   */
  function updateUserField(fields) {
    if (userInfo.value) {
      Object.assign(userInfo.value, fields)
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    }
  }

  /**
   * 判断是否已登录
   */
  function isLoggedIn() {
    return !!token.value
  }

  return { userInfo, token, setLogin, logout, updateUserField, isLoggedIn }
})
