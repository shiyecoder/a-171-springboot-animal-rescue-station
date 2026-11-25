<template>
  <div class="register-page">
    <div class="register-card">
      <div class="card-header">
        <h1>加入救助驿站</h1>
        <p>每一次注册，都是一份温暖的开始</p>
      </div>
      <div class="card-body">
        <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleRegister">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password clearable />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" :prefix-icon="Lock" show-password clearable />
          </el-form-item>
          <div class="form-row">
            <el-form-item prop="nickname" class="row-item">
              <el-input v-model="form.nickname" placeholder="昵称" clearable />
            </el-form-item>
            <el-form-item prop="phone" class="row-item">
              <el-input v-model="form.phone" placeholder="手机号" clearable />
            </el-form-item>
          </div>
          <el-form-item>
            <el-button class="submit-btn" type="primary" :loading="loading" @click="handleRegister">注册</el-button>
          </el-form-item>
        </el-form>
        <p class="switch-tip">已有账号？<router-link to="/login">去登录</router-link></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { register } from '../../api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '', password: '', confirmPassword: '', nickname: '', phone: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

const handleRegister = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await register(form)
      if (res.code === 200) {
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      } else {
        ElMessage.error(res.message || '注册失败')
      }
    } catch (e) {
      ElMessage.error('注册失败，请检查网络')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url('../../assets/login-bg.jpg') no-repeat center center / cover fixed;
  position: relative;
}

.register-page::before {
  content: '';
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
}

.register-card {
  position: relative;
  z-index: 1;
  width: 420px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  overflow: hidden;
  box-shadow:
    0 4px 16px rgba(0,0,0,0.15),
    0 12px 40px rgba(0,0,0,0.1);
  backdrop-filter: blur(10px);
}

.card-header {
  padding: 24px 28px 18px;
  text-align: center;
}

.card-header h1 {
  font-size: 21px;
  font-weight: 600;
  margin: 0 0 5px 0;
  letter-spacing: 1px;
  color: #3a5a30;
}

.card-header p {
  font-size: 12px;
  margin: 0;
  color: #888;
}

.card-body {
  padding: 24px 28px 18px;
}

.card-body :deep(.el-form-item) {
  margin-bottom: 16px;
}

.form-row {
  display: flex;
  gap: 12px;
}

.row-item {
  flex: 1;
  min-width: 0;
}

.card-body :deep(.el-input__wrapper) {
  border-radius: 8px;
  padding: 5px 12px;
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
  margin: 2px 0 0;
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
