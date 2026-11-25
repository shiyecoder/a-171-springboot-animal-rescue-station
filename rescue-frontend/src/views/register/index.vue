<template>
  <!-- 注册页面 -->
  <div class="register-page">
    <div class="register-container">
      <!-- 左侧插画/欢迎区 -->
      <div class="register-banner">
        <div class="banner-content">
          <h1 class="banner-title">加入我们</h1>
          <p class="banner-subtitle">成为志愿者或领养人，<br/>用爱心点亮它们的生命</p>
        </div>
      </div>

      <!-- 右侧表单区 -->
      <div class="register-form-side">
        <div class="form-header">
          <h2 class="form-title">创建账号</h2>
          <p class="form-desc">填写以下信息，开启爱心之旅</p>
        </div>

        <el-form
          ref="formRef"
          :model="formData"
          :rules="rules"
          size="large"
          class="custom-form"
          @keyup.enter="handleRegister"
        >
          <div class="form-row">
            <el-form-item prop="username" class="flex-1">
              <el-input v-model="formData.username" placeholder="用户名" :prefix-icon="User" clearable />
            </el-form-item>
            <el-form-item prop="nickname" class="flex-1">
              <el-input v-model="formData.nickname" placeholder="昵称" :prefix-icon="UserFilled" clearable />
            </el-form-item>
          </div>

          <el-form-item prop="phone">
            <el-input v-model="formData.phone" placeholder="手机号" :prefix-icon="Phone" clearable maxlength="11" />
          </el-form-item>

          <el-form-item prop="password">
            <el-input v-model="formData.password" type="password" placeholder="设置密码(至少6位)" :prefix-icon="Lock" show-password />
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input v-model="formData.confirmPassword" type="password" placeholder="确认密码" :prefix-icon="Lock" show-password />
          </el-form-item>

          <el-form-item class="avatar-item" label="头像(可选)" label-width="90px">
            <ImageUpload v-model="formData.avatar" />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" class="register-btn" :loading="loading" @click="handleRegister">
              立即注册
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <span class="footer-text">已有账号？</span>
          <router-link to="/login" class="footer-link">返回登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 注册页面
 * 新用户注册，包含表单验证
 */
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api'
import { ElMessage } from 'element-plus'
import { User, UserFilled, Lock, Phone } from '@element-plus/icons-vue'
import ImageUpload from '@/components/ImageUpload.vue'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

// 表单数据
const formData = reactive({
  username: '',
  nickname: '',
  phone: '',
  avatar: '',
  password: '',
  confirmPassword: ''
})

/** 确认密码校验 */
const validateConfirmPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== formData.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

/** 手机号校验 */
const validatePhone = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入手机号'))
  } else if (!/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的11位手机号'))
  } else {
    callback()
  }
}

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符之间', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  phone: [
    { required: true, validator: validatePhone, trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

/** 注册处理 */
async function handleRegister() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      const res = await register({
        username: formData.username,
        nickname: formData.nickname,
        phone: formData.phone,
        avatar: formData.avatar,
        password: formData.password
      })

      if (res.code === 200) {
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      } else {
        ElMessage.error(res.message || '注册失败')
      }
    } catch (err) {
      ElMessage.error('注册失败，请检查网络连接')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-page {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 100vh;
  background-image: url('@/assets/images/rescue-bg.png');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  position: relative;
  padding: 20px;
}

.register-page::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(4px);
}

.register-container {
  position: relative;
  z-index: 1;
  display: flex;
  width: 1000px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 24px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.3);
  overflow: hidden;
  animation: fadeUp 0.6s ease-out;
}

@keyframes fadeUp {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

.register-banner {
  flex: 1;
  background: linear-gradient(135deg, rgba(255, 167, 119, 0.85) 0%, rgba(255, 203, 133, 0.85) 100%), url('@/assets/images/rescue-bg.png');
  background-size: cover;
  background-position: right center;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #fff;
  text-align: center;
}

.banner-content {
  background: rgba(0, 0, 0, 0.25);
  padding: 40px 30px;
  border-radius: 16px;
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.banner-title {
  font-size: 34px;
  font-weight: bold;
  margin-bottom: 15px;
  letter-spacing: 2px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

.banner-subtitle {
  font-size: 16px;
  line-height: 1.6;
  letter-spacing: 1px;
  text-shadow: 0 1px 2px rgba(0,0,0,0.3);
}

.register-form-side {
  width: 450px;
  padding: 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: #ffffff;
}

.form-header {
  margin-bottom: 25px;
  text-align: center;
}

.form-title {
  font-size: 28px;
  color: #333;
  margin-bottom: 10px;
  font-weight: bold;
}

.form-desc {
  color: #888;
  font-size: 14px;
}

.form-row {
  display: flex;
  gap: 15px;
}
.flex-1 {
  flex: 1;
}

.custom-form :deep(.el-input__wrapper) {
  border-radius: 20px;
  box-shadow: 0 0 0 1px #e4e7ed inset;
  padding: 6px 15px;
  background-color: #f9f9f9;
}

.custom-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #ffa777 inset !important;
  background-color: #fff;
}

.avatar-item {
  margin-bottom: 15px;
}

.avatar-item :deep(.el-form-item__label) {
  color: #666;
  font-weight: bold;
  line-height: 32px;
}

.register-btn {
  width: 100%;
  border-radius: 20px;
  background: linear-gradient(90deg, #ff9a76, #ffcb85);
  border: none;
  font-weight: bold;
  font-size: 16px;
  height: 46px;
  letter-spacing: 4px;
  margin-top: 10px;
  transition: transform 0.2s, box-shadow 0.2s;
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(255, 154, 118, 0.4);
}

.form-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
}

.footer-text {
  color: #888;
}

.footer-link {
  color: #ff9a76;
  text-decoration: none;
  font-weight: bold;
  margin-left: 5px;
  transition: color 0.2s;
}

.footer-link:hover {
  color: #ff7a45;
  text-decoration: underline;
}

@media (max-width: 768px) {
  .register-container {
    width: 100%;
    flex-direction: column;
  }
  .register-banner {
    display: none;
  }
  .register-form-side {
    width: 100%;
    padding: 30px 20px;
  }
  .form-row {
    flex-direction: column;
    gap: 0;
  }
}
</style>
