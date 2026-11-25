<template>
  <!-- 个人中心页面：多标签页管理个人信息、密码、头像、领养、捐赠、求助、反馈 -->
  <div class="profile-page">
    <div class="page-inner">
      <h1 class="page-title">个人中心</h1>

      <el-card shadow="never" class="profile-card">
        <el-tabs v-model="activeTab">
          <!-- 个人信息 -->
          <el-tab-pane label="个人信息" name="info">
            <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="80px" class="form-section">
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
              </el-form-item>
              <el-form-item label="性别" prop="gender">
                <el-radio-group v-model="profileForm.gender">
                  <el-radio :value="0">未知</el-radio>
                  <el-radio :value="1">男</el-radio>
                  <el-radio :value="2">女</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSaveProfile" :loading="profileSaving">保存修改</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <!-- 修改密码 -->
          <el-tab-pane label="修改密码" name="password">
            <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px" class="form-section">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleChangePassword" :loading="passwordSaving">修改密码</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <!-- 头像设置 -->
          <el-tab-pane label="头像设置" name="avatar">
            <div class="avatar-section">
              <div class="current-avatar">
                <el-avatar :size="120" :src="userStore.userInfo?.avatar || ''">
                  <el-icon :size="48"><UserFilled /></el-icon>
                </el-avatar>
                <p class="avatar-hint">点击下方上传新头像</p>
              </div>
              <ImageUpload v-model="avatarUrl" />
              <el-button type="primary" @click="handleSaveAvatar" :disabled="!avatarUrl" style="margin-top: 16px">
                保存头像
              </el-button>
            </div>
          </el-tab-pane>

          <!-- 我的领养申请 -->
          <el-tab-pane label="我的领养申请" name="adoption">
            <el-table :data="adoptionList" stripe v-loading="adoptionLoading">
              <el-table-column prop="animalName" label="动物名称" width="120" />
              <el-table-column prop="realName" label="申请人" width="100" />
              <el-table-column prop="phone" label="联系电话" width="130" />
              <el-table-column prop="reason" label="领养理由" min-width="180" show-overflow-tooltip />
              <el-table-column label="申请时间" width="170">
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="auditTagType[row.status]" size="small">
                    {{ auditMap[row.status] }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrap" v-if="adoptionTotal > 0">
              <el-pagination
                v-model:current-page="adoptionParams.pageNum"
                v-model:page-size="adoptionParams.pageSize"
                :total="adoptionTotal"
                layout="total, prev, pager, next"
                @current-change="loadAdoptions"
                background
                small
              />
            </div>
          </el-tab-pane>

          <!-- 我的捐赠记录 -->
          <el-tab-pane label="我的捐赠记录" name="donation">
            <el-table :data="donationList" stripe v-loading="donationLoading">
              <el-table-column prop="donorName" label="捐赠者" width="120" />
              <el-table-column label="金额" width="120">
                <template #default="{ row }">
                  <span style="color: #1a8a7a; font-weight: 600">¥{{ row.amount }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="留言" min-width="200" show-overflow-tooltip />
              <el-table-column label="捐赠时间" width="170">
                <template #default="{ row }">
                  {{ formatTime(row.donationTime || row.createTime) }}
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrap" v-if="donationTotal > 0">
              <el-pagination
                v-model:current-page="donationParams.pageNum"
                v-model:page-size="donationParams.pageSize"
                :total="donationTotal"
                layout="total, prev, pager, next"
                @current-change="loadDonations"
                background
                small
              />
            </div>
          </el-tab-pane>

          <!-- 我的求助帖 -->
          <el-tab-pane label="我的求助帖" name="help">
            <el-table :data="helpPostList" stripe v-loading="helpLoading">
              <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
              <el-table-column prop="location" label="地点" width="140" show-overflow-tooltip />
              <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
              <el-table-column label="发布时间" width="170">
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="helpStatusTagType[row.status]" size="small">
                    {{ helpStatusMap[row.status] }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrap" v-if="helpTotal > 0">
              <el-pagination
                v-model:current-page="helpParams.pageNum"
                v-model:page-size="helpParams.pageSize"
                :total="helpTotal"
                layout="total, prev, pager, next"
                @current-change="loadHelpPosts"
                background
                small
              />
            </div>
          </el-tab-pane>

          <!-- 我的反馈 -->
          <el-tab-pane label="我的反馈" name="feedback">
            <div class="tab-toolbar">
              <el-button type="primary" @click="openFeedbackDialog">
                <el-icon><EditPen /></el-icon>提交反馈
              </el-button>
            </div>
            <el-table :data="feedbackList" stripe v-loading="feedbackLoading">
              <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
              <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
              <el-table-column label="提交时间" width="170">
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="reply" label="回复" min-width="180" show-overflow-tooltip>
                <template #default="{ row }">
                  <span v-if="row.reply">{{ row.reply }}</span>
                  <span v-else style="color: #c0c4cc">暂无回复</span>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.reply ? 'success' : 'info'" size="small">
                    {{ row.reply ? '已回复' : '待回复' }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrap" v-if="feedbackTotal > 0">
              <el-pagination
                v-model:current-page="feedbackParams.pageNum"
                v-model:page-size="feedbackParams.pageSize"
                :total="feedbackTotal"
                layout="total, prev, pager, next"
                @current-change="loadFeedbacks"
                background
                small
              />
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>

    <!-- 反馈对话框 -->
    <el-dialog v-model="feedbackDialogVisible" title="提交反馈" width="520px" destroy-on-close>
      <el-form ref="feedbackFormRef" :model="feedbackForm" :rules="feedbackRules" label-width="60px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="feedbackForm.title" placeholder="请输入反馈标题" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="feedbackForm.content" type="textarea" :rows="5" placeholder="请详细描述您的意见或建议" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="feedbackDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitFeedback" :loading="feedbackSaving">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 个人中心页面
 * 包含个人信息、密码修改、头像设置、领养申请、捐赠记录、求助帖、反馈管理
 */
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  getUserInfo,
  updateProfile,
  updatePassword,
  getAdoptionApplyPage,
  getDonationPage,
  getHelpPostPage,
  getFeedbackPage,
  saveFeedback
} from '../../api/index.js'
import { formatTime } from '../../utils/time'
import { useUserStore } from '../../store'
import ImageUpload from '../../components/ImageUpload.vue'

const router = useRouter()
const userStore = useUserStore()

/* 当前选中标签 */
const activeTab = ref('info')

/* ==================== 审核/状态映射 ==================== */
const auditMap = { 0: '待审核', 1: '审核通过', 2: '审核拒绝' }
const auditTagType = { 0: 'warning', 1: 'success', 2: 'danger' }
const helpStatusMap = { 0: '已关闭', 1: '进行中' }
const helpStatusTagType = { 0: 'info', 1: 'success' }

/* ==================== 个人信息 ==================== */
const profileFormRef = ref(null)
const profileSaving = ref(false)
const profileForm = reactive({
  nickname: '',
  gender: 0,
  phone: '',
  email: ''
})
const profileRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

/* ==================== 修改密码 ==================== */
const passwordFormRef = ref(null)
const passwordSaving = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
/** 确认密码校验 */
const validateConfirm = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}
const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

/* ==================== 头像设置 ==================== */
const avatarUrl = ref('')

/* ==================== 我的领养申请 ==================== */
const adoptionParams = reactive({ pageNum: 1, pageSize: 10 })
const adoptionTotal = ref(0)
const adoptionList = ref([])
const adoptionLoading = ref(false)

/* ==================== 我的捐赠记录 ==================== */
const donationParams = reactive({ pageNum: 1, pageSize: 10 })
const donationTotal = ref(0)
const donationList = ref([])
const donationLoading = ref(false)

/* ==================== 我的求助帖 ==================== */
const helpParams = reactive({ pageNum: 1, pageSize: 10 })
const helpTotal = ref(0)
const helpPostList = ref([])
const helpLoading = ref(false)

/* ==================== 我的反馈 ==================== */
const feedbackParams = reactive({ pageNum: 1, pageSize: 10 })
const feedbackTotal = ref(0)
const feedbackList = ref([])
const feedbackLoading = ref(false)
const feedbackDialogVisible = ref(false)
const feedbackFormRef = ref(null)
const feedbackSaving = ref(false)
const feedbackForm = reactive({
  title: '',
  content: ''
})
const feedbackRules = {
  title: [{ required: true, message: '请输入反馈标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入反馈内容', trigger: 'blur' }]
}

/* ==================== 数据加载方法 ==================== */

/** 加载个人信息 */
const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200 && res.data) {
      profileForm.nickname = res.data.nickname || ''
      profileForm.gender = res.data.gender ?? 0
      profileForm.phone = res.data.phone || ''
      profileForm.email = res.data.email || ''
      avatarUrl.value = res.data.avatar || ''
    }
  } catch (e) {
    console.error('加载用户信息失败', e)
  }
}

/** 保存个人信息 */
const handleSaveProfile = async () => {
  if (!profileFormRef.value) return
  await profileFormRef.value.validate()
  profileSaving.value = true
  try {
    const res = await updateProfile({ ...profileForm })
    if (res.code === 200) {
      ElMessage.success('个人信息更新成功')
      userStore.refreshUserInfo()
    } else {
      ElMessage.error(res.message || '更新失败')
    }
  } catch (e) {
    ElMessage.error('更新失败')
  } finally {
    profileSaving.value = false
  }
}

/** 修改密码 */
const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate()
  passwordSaving.value = true
  try {
    const res = await updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    if (res.code === 200) {
      ElMessage.success('密码修改成功，请重新登录')
      userStore.logout()
      router.push('/login')
    } else {
      ElMessage.error(res.message || '修改失败')
    }
  } catch (e) {
    ElMessage.error('修改失败')
  } finally {
    passwordSaving.value = false
  }
}

/** 保存头像 */
const handleSaveAvatar = async () => {
  try {
    const res = await updateProfile({ avatar: avatarUrl.value })
    if (res.code === 200) {
      ElMessage.success('头像更新成功')
      userStore.updateAvatar(avatarUrl.value)
    } else {
      ElMessage.error(res.message || '更新失败')
    }
  } catch (e) {
    ElMessage.error('更新失败')
  }
}

/** 加载我的领养申请 */
const loadAdoptions = async () => {
  if (!userStore.userInfo) return
  adoptionLoading.value = true
  try {
    const res = await getAdoptionApplyPage({
      ...adoptionParams,
      userId: userStore.userInfo.id
    })
    if (res.code === 200) {
      adoptionList.value = res.data?.records || []
      adoptionTotal.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载领养申请失败', e)
  } finally {
    adoptionLoading.value = false
  }
}

/** 加载我的捐赠记录 */
const loadDonations = async () => {
  if (!userStore.userInfo) return
  donationLoading.value = true
  try {
    const res = await getDonationPage({
      ...donationParams,
      userId: userStore.userInfo.id
    })
    if (res.code === 200) {
      donationList.value = res.data?.records || []
      donationTotal.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载捐赠记录失败', e)
  } finally {
    donationLoading.value = false
  }
}

/** 加载我的求助帖 */
const loadHelpPosts = async () => {
  if (!userStore.userInfo) return
  helpLoading.value = true
  try {
    const res = await getHelpPostPage({
      ...helpParams,
      userId: userStore.userInfo.id
    })
    if (res.code === 200) {
      helpPostList.value = res.data?.records || []
      helpTotal.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载求助帖失败', e)
  } finally {
    helpLoading.value = false
  }
}

/** 加载我的反馈 */
const loadFeedbacks = async () => {
  if (!userStore.userInfo) return
  feedbackLoading.value = true
  try {
    const res = await getFeedbackPage({
      ...feedbackParams,
      userId: userStore.userInfo.id
    })
    if (res.code === 200) {
      feedbackList.value = res.data?.records || []
      feedbackTotal.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载反馈失败', e)
  } finally {
    feedbackLoading.value = false
  }
}

/** 打开反馈对话框 */
const openFeedbackDialog = () => {
  feedbackForm.title = ''
  feedbackForm.content = ''
  feedbackDialogVisible.value = true
}

/** 提交反馈 */
const handleSubmitFeedback = async () => {
  if (!feedbackFormRef.value) return
  await feedbackFormRef.value.validate()
  feedbackSaving.value = true
  try {
    const res = await saveFeedback({
      ...feedbackForm,
      userId: userStore.userInfo.id
    })
    if (res.code === 200) {
      ElMessage.success('反馈提交成功')
      feedbackDialogVisible.value = false
      loadFeedbacks()
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  } catch (e) {
    ElMessage.error('提交失败')
  } finally {
    feedbackSaving.value = false
  }
}

/** 切换标签页时按需加载数据 */
watch(activeTab, (tab) => {
  switch (tab) {
    case 'adoption': loadAdoptions(); break
    case 'donation': loadDonations(); break
    case 'help': loadHelpPosts(); break
    case 'feedback': loadFeedbacks(); break
  }
})

onMounted(() => {
  if (!userStore.userInfo) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  loadUserInfo()
})
</script>

<style scoped>
.profile-page {
  min-height: calc(100vh - 64px);
  background: #faf8f5;
  padding: 36px 20px;
}
.page-inner {
  max-width: 1000px;
  margin: 0 auto;
}
.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #3d3d3d;
  text-align: center;
  margin-bottom: 20px;
}

.profile-card {
  border-radius: 10px;
  border: 1px solid #f0ece8;
}
.profile-card :deep(.el-card__body) {
  padding: 24px;
}
.profile-card :deep(.el-tabs__item) {
  font-size: 14px;
}
.profile-card :deep(.el-tabs__item.is-active) {
  color: #d08c60;
}
.profile-card :deep(.el-tabs__active-bar) {
  background-color: #d08c60;
}

.form-section {
  max-width: 500px;
  padding: 20px 0;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}
.current-avatar {
  text-align: center;
  margin-bottom: 20px;
}
.avatar-hint {
  margin-top: 10px;
  font-size: 13px;
  color: #999;
}

.tab-toolbar {
  margin-bottom: 16px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
