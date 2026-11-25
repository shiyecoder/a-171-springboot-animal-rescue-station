<template>
  <!-- 登录页面 -->
  <div class="login-page">
    <div class="login-container">
      <!-- 左侧插画/欢迎区 -->
      <div class="login-banner">
        <div class="banner-content">
          <h1 class="banner-title">流浪动物救助驿站</h1>
          <p class="banner-subtitle">给每一个流浪的生命一个温暖的家</p>
        </div>
      </div>

      <!-- 右侧表单区 -->
      <div class="login-form-side">
        <div class="form-header">
          <h2 class="form-title">欢迎回来</h2>
          <p class="form-desc">登录您的账户，继续传递爱心</p>
        </div>

        <el-form
          ref="formRef"
          :model="formData"
          :rules="rules"
          size="large"
          @keyup.enter="handleLogin"
          class="custom-form"
        >
          <el-form-item prop="username">
            <el-input
              v-model="formData.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="formData.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入密码"
              :prefix-icon="Lock"
            >
              <template #suffix>
                <el-icon class="password-toggle" @click="showPassword = !showPassword">
                  <View v-if="showPassword" />
                  <Hide v-else />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>

          <div class="form-options">
            <el-checkbox v-model="rememberMe">记住密码</el-checkbox>
          </div>

          <el-form-item>
            <el-button
              type="primary"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <span class="footer-text">还没有加入我们？</span>
          <router-link to="/register" class="footer-link">立即注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 登录页面
 * 用户名密码登录，支持记住密码
 */
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '@/api'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { User, Lock, View, Hide } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const showPassword = ref(false)
const rememberMe = ref(false)

// 表单数据
const formData = reactive({
  username: '',
  password: ''
})

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

/** 初始化：读取记住的密码 */
onMounted(() => {
  const saved = localStorage.getItem('rememberedUser')
  if (saved) {
    try {
      const data = JSON.parse(saved)
      formData.username = data.username || ''
      formData.password = data.password || ''
      rememberMe.value = true
    } catch (e) { /* ignore */ }
  }
})

/** 登录处理 */
async function handleLogin() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      const res = await login({
        username: formData.username,
        password: formData.password
      })

      if (res.code === 200) {
        // 后端直接返回SysUser对象，token作为其中一个字段
        const loginUser = res.data
        const token = loginUser.token
        // 保存登录信息
        userStore.setLogin(loginUser, token)

        // 记住密码
        if (rememberMe.value) {
          localStorage.setItem('rememberedUser', JSON.stringify({
            username: formData.username,
            password: formData.password
          }))
        } else {
          localStorage.removeItem('rememberedUser')
        }

        ElMessage.success('登录成功')

        // 根据角色跳转（管理员或工作人员跳转后台，普通用户跳转前台）
        const roleKey = loginUser.roleKey || ''
        if (roleKey === 'admin' || roleKey === 'staff') {
          router.push('/admin/dashboard')
        } else {
          router.push('/home')
        }
      } else {
        ElMessage.error(res.message || '登录失败')
      }
    } catch (err) {
      ElMessage.error('登录失败，请检查网络连接')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100vh;
  background-image: url('@/assets/images/rescue-bg.png');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  position: relative;
}

/* 添加遮罩层让背景柔和 */
.login-page::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(4px);
}

.login-container {
  position: relative;
  z-index: 1;
  display: flex;
  width: 900px;
  height: 500px;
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

.login-banner {
  flex: 1;
  background: linear-gradient(135deg, rgba(255, 167, 119, 0.85) 0%, rgba(255, 203, 133, 0.85) 100%), url('@/assets/images/rescue-bg.png');
  background-size: cover;
  background-position: left center;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #fff;
  text-align: center;
}

.banner-content {
  background: rgba(0, 0, 0, 0.25);
  padding: 30px 40px;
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
  line-height: 1.5;
  letter-spacing: 1px;
  text-shadow: 0 1px 2px rgba(0,0,0,0.3);
}

.login-form-side {
  width: 420px;
  padding: 50px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: #ffffff;
}

.form-header {
  margin-bottom: 35px;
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

.password-toggle {
  cursor: pointer;
  color: #909399;
  transition: color 0.2s;
}

.password-toggle:hover {
  color: #ffa777;
}

.form-options {
  display: flex;
  justify-content: space-between;
  margin-bottom: 25px;
  padding: 0 5px;
}

.form-options :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #ffa777;
  border-color: #ffa777;
}
.form-options :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #ffa777;
}

.login-btn {
  width: 100%;
  border-radius: 20px;
  background: linear-gradient(90deg, #ff9a76, #ffcb85);
  border: none;
  font-weight: bold;
  font-size: 16px;
  height: 46px;
  letter-spacing: 4px;
  transition: transform 0.2s, box-shadow 0.2s;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(255, 154, 118, 0.4);
}

.form-footer {
  text-align: center;
  margin-top: 25px;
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

/* 响应式 */
@media (max-width: 768px) {
  .login-container {
    width: 90%;
    height: auto;
    flex-direction: column;
  }
  .login-banner {
    display: none;
  }
  .login-form-side {
    width: 100%;
    padding: 40px 20px;
  }
}
</style>
