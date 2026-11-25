<template>
  <div class="login-page">
    <div class="login-card">
      <div class="card-header">
        <h1>流浪动物救助驿站</h1>
        <p>用爱为它们撑起一片天</p>
      </div>
      <div class="card-body">
        <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password clearable />
          </el-form-item>
          <el-form-item>
            <el-button class="submit-btn" type="primary" :loading="loading" @click="handleLogin">登录</el-button>
          </el-form-item>
        </el-form>
        <p class="switch-tip">没有账号？<router-link to="/register">去注册</router-link></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '../../api'
import { useUserStore } from '../../store'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login(form)
      if (res.code === 200) {
        localStorage.setItem('token', res.data.token)
        userStore.setUserInfo(res.data)
        ElMessage.success('登录成功')
        if (res.data.roleName === '管理员' || res.data.roleName === '志愿者') {
          router.push('/admin/dashboard')
        } else {
          router.push('/home')
        }
      } else {
        ElMessage.error(res.message || '登录失败')
      }
    } catch (e) {
      ElMessage.error('登录失败，请检查网络')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url('../../assets/login-bg.jpg') no-repeat center center / cover fixed;
  position: relative;
}

.login-page::before {
  content: '';
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
}

.login-card {
  position: relative;
  z-index: 1;
  width: 380px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  overflow: hidden;
  box-shadow:
    0 4px 16px rgba(0,0,0,0.15),
    0 12px 40px rgba(0,0,0,0.1);
  backdrop-filter: blur(10px);
}

.card-header {
  padding: 28px 28px 20px;
  text-align: center;
}

.card-header h1 {
  font-size: 22px;
  font-weight: 600;
  margin: 0 0 6px 0;
  letter-spacing: 1px;
  color: #3a5a30;
}

.card-header p {
  font-size: 13px;
  margin: 0;
  color: #888;
}

.card-body {
  padding: 28px 28px 20px;
}

.card-body :deep(.el-form-item) {
  margin-bottom: 18px;
}

.card-body :deep(.el-input__wrapper) {
  border-radius: 8px;
  padding: 6px 12px;
  box-shadow: 0 0 0 1px #ddd inset;
  transition: box-shadow 0.2s;
}

.card-body :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #b0a898 inset;
}

.card-body :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1.5px #7a8c6e inset;
}

.card-body :deep(.el-input__prefix .el-icon) {
  color: #999;
}

.submit-btn {
  width: 100%;
  height: 42px;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 500;
  letter-spacing: 2px;
  background: #5c7a52;
  transition: background 0.25s;
}

.submit-btn:hover,
.submit-btn:focus {
  background: #4d6845;
}

.switch-tip {
  text-align: center;
  font-size: 13px;
  color: #999;
  margin: 4px 0 0;
}

.switch-tip a {
  color: #5c7a52;
  text-decoration: none;
  font-weight: 500;
}

.switch-tip a:hover {
  text-decoration: underline;
}
</style>
