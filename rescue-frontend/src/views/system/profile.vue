<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <!-- 左侧头像卡片 -->
      <el-col :span="8">
        <el-card shadow="hover" class="avatar-card">
          <div class="avatar-section">
            <el-upload
              class="avatar-uploader"
              action="/api/file/upload"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
            >
              <el-avatar :size="120" :src="displayAvatar" class="avatar-img">
                <el-icon :size="40"><UserFilled /></el-icon>
              </el-avatar>
              <div class="avatar-overlay">
                <el-icon :size="24"><Camera /></el-icon>
                <span>更换头像</span>
              </div>
            </el-upload>
            <h3 class="avatar-name">{{ userInfo.nickname || '用户' }}</h3>
            <el-tag type="primary" size="small">{{ userInfo.roleKey === 'admin' ? '管理员' : userInfo.roleKey === 'staff' ? '工作人员' : '普通用户' }}</el-tag>
          </div>
          <el-divider />
          <div class="info-list">
            <div class="info-item">
              <el-icon><User /></el-icon>
              <span class="info-label">用户名</span>
              <span class="info-value">{{ userInfo.username }}</span>
            </div>
            <div class="info-item">
              <el-icon><Phone /></el-icon>
              <span class="info-label">手机号</span>
              <span class="info-value">{{ userInfo.phone || '未绑定' }}</span>
            </div>
            <div class="info-item">
              <el-icon><Calendar /></el-icon>
              <span class="info-label">注册时间</span>
              <span class="info-value">{{ userInfo.createTime || '-' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧表单卡片 -->
      <el-col :span="16">
        <el-card shadow="hover">
          <el-tabs v-model="activeTab">
            <!-- 基本资料 -->
            <el-tab-pane label="基本资料" name="info">
              <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="80px" style="max-width: 500px; margin-top: 20px;">
                <el-form-item label="用户名">
                  <el-input :value="userInfo.username" disabled />
                </el-form-item>
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="infoForm.nickname" placeholder="请输入昵称" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" placeholder="请输入手机号" maxlength="11" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="saving" @click="handleSaveInfo">保存修改</el-button>
                  <el-button @click="resetInfoForm">重置</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 修改密码 -->
            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 500px; margin-top: 20px;">
                <el-form-item label="当前密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入当前密码" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码(至少6位)" show-password />
                </el-form-item>
                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="changingPwd" @click="handleChangePassword">确认修改</el-button>
                  <el-button @click="resetPwdForm">重置</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { getUserInfo, updateUser, updatePassword } from '@/api'
import { ElMessage } from 'element-plus'
import { UserFilled, Camera, User, Phone, Calendar } from '@element-plus/icons-vue'

const userStore = useUserStore()

const activeTab = ref('info')
const saving = ref(false)
const changingPwd = ref(false)
const infoFormRef = ref(null)
const pwdFormRef = ref(null)

const userInfo = ref({})

const infoForm = reactive({
  nickname: '',
  phone: '',
  email: ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const uploadHeaders = computed(() => ({
  token: userStore.token
}))

const displayAvatar = computed(() => {
  let avatar = userInfo.value.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/uploads/')) avatar = avatar.substring('/uploads/'.length)
  return '/api/file/' + avatar
})

const validatePhone = (rule, value, callback) => {
  if (value && !/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的11位手机号'))
  } else {
    callback()
  }
}

const validateConfirmPwd = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入新密码'))
  } else if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ validator: validatePhone, trigger: 'blur' }]
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [{ required: true, validator: validateConfirmPwd, trigger: 'blur' }]
}

async function loadUserInfo() {
  try {
    const res = await getUserInfo()
    if (res.code === 200 && res.data) {
      userInfo.value = res.data
      infoForm.nickname = res.data.nickname || ''
      infoForm.phone = res.data.phone || ''
      infoForm.email = res.data.email || ''
    }
  } catch (e) {
    console.error('加载用户信息失败', e)
  }
}

function resetInfoForm() {
  infoForm.nickname = userInfo.value.nickname || ''
  infoForm.phone = userInfo.value.phone || ''
  infoForm.email = userInfo.value.email || ''
}

function resetPwdForm() {
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
  pwdFormRef.value?.resetFields()
}

async function handleSaveInfo() {
  if (!infoFormRef.value) return
  try {
    await infoFormRef.value.validate()
  } catch { return }
  saving.value = true
  try {
    const res = await updateUser({
      id: userInfo.value.id,
      nickname: infoForm.nickname,
      phone: infoForm.phone,
      email: infoForm.email
    })
    if (res.code === 200) {
      ElMessage.success('个人信息修改成功')
      userInfo.value.nickname = infoForm.nickname
      userInfo.value.phone = infoForm.phone
      userInfo.value.email = infoForm.email
      userStore.updateUserField({ nickname: infoForm.nickname, phone: infoForm.phone, email: infoForm.email })
    } else {
      ElMessage.error(res.message || '修改失败')
    }
  } catch (e) {
    ElMessage.error('修改失败')
  } finally {
    saving.value = false
  }
}

async function handleChangePassword() {
  if (!pwdFormRef.value) return
  try {
    await pwdFormRef.value.validate()
  } catch { return }
  changingPwd.value = true
  try {
    const res = await updatePassword({
      id: userInfo.value.id,
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    if (res.code === 200) {
      ElMessage.success('密码修改成功')
      resetPwdForm()
    } else {
      ElMessage.error(res.message || '密码修改失败')
    }
  } catch (e) {
    ElMessage.error('密码修改失败')
  } finally {
    changingPwd.value = false
  }
}

function beforeAvatarUpload(file) {
  const isImage = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

async function handleAvatarSuccess(response) {
  if (response.code === 200) {
    const avatarPath = response.data
    try {
      const res = await updateUser({
        id: userInfo.value.id,
        avatar: avatarPath
      })
      if (res.code === 200) {
        userInfo.value.avatar = avatarPath
        userStore.updateUserField({ avatar: avatarPath })
        ElMessage.success('头像更新成功')
      }
    } catch (e) {
      ElMessage.error('头像保存失败')
    }
  } else {
    ElMessage.error('头像上传失败')
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-page {
  max-width: 1100px;
  margin: 0 auto;
}

.avatar-card {
  text-align: center;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0 10px;
}

.avatar-uploader {
  position: relative;
  cursor: pointer;
  display: inline-block;
  border-radius: 50%;
}

.avatar-img {
  border: 3px solid #e4e7ed;
  transition: border-color 0.3s;
  background-color: #2196F3;
}

.avatar-uploader:hover .avatar-img {
  border-color: #2196F3;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-uploader:hover .avatar-overlay {
  opacity: 1;
}

.avatar-name {
  margin-top: 16px;
  margin-bottom: 8px;
  font-size: 20px;
  color: #303133;
}

.info-list {
  text-align: left;
  padding: 0 10px;
}

.info-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
  font-size: 14px;
  color: #606266;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .el-icon {
  color: #909399;
  margin-right: 8px;
  font-size: 16px;
}

.info-label {
  width: 70px;
  color: #909399;
  flex-shrink: 0;
}

.info-value {
  flex: 1;
  color: #303133;
  text-align: right;
}
</style>
