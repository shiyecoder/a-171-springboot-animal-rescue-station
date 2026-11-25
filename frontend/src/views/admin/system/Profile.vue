<template>
  <!-- 个人中心页面 -->
  <div class="page-container">
    <el-card shadow="never">
      <el-tabs v-model="activeTab">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="info">
          <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="80px" style="max-width: 500px">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="infoForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="infoForm.gender">
                <el-radio :value="0">未知</el-radio>
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveInfo">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 修改密码 -->
        <el-tab-pane label="修改密码" name="password">
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 500px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSavePassword">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 头像设置 -->
        <el-tab-pane label="头像设置" name="avatar">
          <div class="avatar-section">
            <div class="avatar-preview">
              <el-avatar :size="150" :src="currentAvatar" />
            </div>
            <div class="avatar-upload">
              <p class="upload-tip">点击下方上传新头像</p>
              <ImageUpload v-model="newAvatar" />
              <el-button type="primary" :disabled="!newAvatar" style="margin-top: 16px" @click="handleSaveAvatar">
                保存头像
              </el-button>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
/**
 * 个人中心页面
 * 管理基本信息、修改密码、头像设置
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, updateProfile, updatePassword } from '../../../api/index.js'
import { useUserStore } from '../../../store'
import ImageUpload from '../../../components/ImageUpload.vue'

const userStore = useUserStore()

/* 当前选中的Tab */
const activeTab = ref('info')

/* =============== 基本信息 =============== */
const infoFormRef = ref(null)
const infoForm = reactive({
  nickname: '',
  gender: 0,
  phone: '',
  email: ''
})

const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

/** 加载当前用户信息 */
const loadUserInfo = async () => {
  const res = await getUserInfo()
  if (res.code === 200) {
    const user = res.data
    infoForm.nickname = user.nickname || ''
    infoForm.gender = user.gender ?? 0
    infoForm.phone = user.phone || ''
    infoForm.email = user.email || ''
  }
}

/** 保存基本信息 */
const handleSaveInfo = async () => {
  if (!infoFormRef.value) return
  await infoFormRef.value.validate()
  const res = await updateProfile({ ...infoForm })
  if (res.code === 200) {
    ElMessage.success('保存成功')
    /* 同步更新全局用户信息 */
    await userStore.refreshUserInfo()
  } else {
    ElMessage.error(res.message || '保存失败')
  }
}

/* =============== 修改密码 =============== */
const pwdFormRef = ref(null)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/** 确认密码校验 */
const validateConfirm = (_rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

/** 保存密码 */
const handleSavePassword = async () => {
  if (!pwdFormRef.value) return
  await pwdFormRef.value.validate()
  const res = await updatePassword({
    oldPassword: pwdForm.oldPassword,
    newPassword: pwdForm.newPassword
  })
  if (res.code === 200) {
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
  } else {
    ElMessage.error(res.message || '密码修改失败')
  }
}

/* =============== 头像设置 =============== */
const newAvatar = ref('')

/** 当前头像（优先显示store中的用户头像） */
const currentAvatar = computed(() => {
  return userStore.userInfo?.avatar || ''
})

/** 保存头像 */
const handleSaveAvatar = async () => {
  if (!newAvatar.value) return
  const res = await updateProfile({ avatar: newAvatar.value })
  if (res.code === 200) {
    ElMessage.success('头像更新成功')
    userStore.updateAvatar(newAvatar.value)
    newAvatar.value = ''
  } else {
    ElMessage.error(res.message || '头像更新失败')
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.page-container {
  padding: 16px;
}
.avatar-section {
  display: flex;
  align-items: flex-start;
  gap: 40px;
  padding: 20px 0;
}
.avatar-preview {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}
.upload-tip {
  color: #666;
  font-size: 14px;
  margin-bottom: 12px;
}
</style>
