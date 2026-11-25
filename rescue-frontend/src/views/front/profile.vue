<template>
  <!-- 个人中心页 - 选项卡式个人信息管理 -->
  <div class="profile-page">
    <div class="page-container">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title">个人中心</h1>
        <p class="page-desc">管理您的个人信息和查看历史记录</p>
      </div>

      <el-tabs v-model="activeTab" class="profile-tabs" @tab-click="handleTabClick">
        <!-- ========== Tab 1: 个人信息 ========== -->
        <el-tab-pane label="个人信息" name="info">
          <el-row :gutter="30">
            <!-- 基本信息 -->
            <el-col :xs="24" :md="14">
              <el-card class="tab-card" shadow="never">
                <template #header>
                  <div class="card-header">
                    <el-icon><User /></el-icon>
                    <span>基本信息</span>
                  </div>
                </template>
                <el-form
                  ref="profileFormRef"
                  :model="profileForm"
                  :rules="profileRules"
                  label-width="80px"
                >
                  <el-form-item label="头像">
                    <ImageUpload v-model="profileForm.avatar" />
                  </el-form-item>
                  <el-form-item label="昵称" prop="nickname">
                    <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
                  </el-form-item>
                  <el-form-item label="手机号" prop="phone">
                    <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
                  </el-form-item>
                  <el-form-item label="邮箱" prop="email">
                    <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" :loading="profileSaving" @click="handleSaveProfile">
                      保存修改
                    </el-button>
                  </el-form-item>
                </el-form>
              </el-card>
            </el-col>

            <!-- 修改密码 -->
            <el-col :xs="24" :md="10">
              <el-card class="tab-card" shadow="never">
                <template #header>
                  <div class="card-header">
                    <el-icon><Lock /></el-icon>
                    <span>修改密码</span>
                  </div>
                </template>
                <el-form
                  ref="pwdFormRef"
                  :model="pwdForm"
                  :rules="pwdRules"
                  label-width="90px"
                >
                  <el-form-item label="原密码" prop="oldPassword">
                    <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
                  </el-form-item>
                  <el-form-item label="新密码" prop="newPassword">
                    <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
                  </el-form-item>
                  <el-form-item label="确认密码" prop="confirmPassword">
                    <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" :loading="pwdSaving" @click="handleChangePwd">
                      修改密码
                    </el-button>
                  </el-form-item>
                </el-form>
              </el-card>
            </el-col>
          </el-row>
        </el-tab-pane>

        <!-- ========== Tab 2: 我的领养 ========== -->
        <el-tab-pane label="我的领养" name="adoption" lazy>
          <el-card class="tab-card" shadow="never">
            <el-table :data="adoptionList" v-loading="adoptionLoading" stripe empty-text="暂无领养申请记录">
              <el-table-column label="动物名称" prop="animalName" min-width="100" />
              <el-table-column label="真实姓名" prop="realName" min-width="90" />
              <el-table-column label="联系电话" prop="phone" min-width="120" />
              <el-table-column label="家庭地址" prop="address" min-width="150" show-overflow-tooltip />
              <el-table-column label="领养理由" prop="reason" min-width="150" show-overflow-tooltip />
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="adoptionStatusType(row.auditStatus)" size="small">
                    {{ adoptionStatusLabel(row.auditStatus) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="审核备注" prop="auditRemark" min-width="130" show-overflow-tooltip />
              <el-table-column label="申请时间" width="170">
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrap" v-if="adoptionTotal > 0">
              <el-pagination
                v-model:current-page="adoptionParams.pageNum"
                v-model:page-size="adoptionParams.pageSize"
                :total="adoptionTotal"
                layout="total, prev, pager, next"
                background
                small
                @current-change="loadAdoptions"
              />
            </div>
          </el-card>
        </el-tab-pane>

        <!-- ========== Tab 3: 我的求助 ========== -->
        <el-tab-pane label="我的求助" name="help" lazy>
          <el-card class="tab-card" shadow="never">
            <el-table :data="helpListData" v-loading="helpLoading" stripe empty-text="暂无求助记录">
              <el-table-column label="标题" prop="title" min-width="150" show-overflow-tooltip />
              <el-table-column label="位置" prop="location" min-width="130" show-overflow-tooltip />
              <el-table-column label="联系方式" prop="contact" min-width="120" />
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="helpStatusType(row.status)" size="small">
                    {{ helpStatusLabel(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="发布时间" width="170">
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrap" v-if="helpTotal > 0">
              <el-pagination
                v-model:current-page="helpParams.pageNum"
                v-model:page-size="helpParams.pageSize"
                :total="helpTotal"
                layout="total, prev, pager, next"
                background
                small
                @current-change="loadHelps"
              />
            </div>
          </el-card>
        </el-tab-pane>

        <!-- ========== Tab 4: 我的捐赠 ========== -->
        <el-tab-pane label="我的捐赠" name="donation" lazy>
          <el-card class="tab-card" shadow="never">
            <el-table :data="donationList" v-loading="donationLoading" stripe empty-text="暂无捐赠记录">
              <el-table-column label="捐赠人" prop="donorName" min-width="90" />
              <el-table-column label="捐赠类型" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.donationType === 0 ? 'success' : 'primary'" size="small">
                    {{ row.donationType === 0 ? '资金' : '物资' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="捐赠详情" min-width="150" show-overflow-tooltip>
                <template #default="{ row }">
                  <span v-if="row.donationType === 0" class="amount-text">¥{{ row.amount }}</span>
                  <span v-else>{{ row.goodsDesc || '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="备注" prop="remark" min-width="120" show-overflow-tooltip />
              <el-table-column label="状态" width="90">
                <template #default="{ row }">
                  <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                    {{ row.status === 1 ? '已确认' : '待确认' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="时间" width="170">
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrap" v-if="donationTotal > 0">
              <el-pagination
                v-model:current-page="donationParams.pageNum"
                v-model:page-size="donationParams.pageSize"
                :total="donationTotal"
                layout="total, prev, pager, next"
                background
                small
                @current-change="loadDonations"
              />
            </div>
          </el-card>
        </el-tab-pane>

        <!-- ========== Tab 5: 志愿者申请 ========== -->
        <el-tab-pane label="志愿者申请" name="volunteer" lazy>
          <el-card class="tab-card" shadow="never">
            <el-table :data="volunteerList" v-loading="volunteerLoading" stripe empty-text="暂无志愿者申请记录">
              <el-table-column label="姓名" prop="realName" min-width="90" />
              <el-table-column label="电话" prop="phone" min-width="120" />
              <el-table-column label="技能特长" prop="skill" min-width="130" show-overflow-tooltip />
              <el-table-column label="可服务时间" prop="availableTime" min-width="120" show-overflow-tooltip />
              <el-table-column label="申请动机" prop="motivation" min-width="150" show-overflow-tooltip />
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="volunteerStatusType(row.auditStatus)" size="small">
                    {{ volunteerStatusLabel(row.auditStatus) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="审核备注" prop="auditRemark" min-width="120" show-overflow-tooltip />
              <el-table-column label="申请时间" width="170">
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrap" v-if="volunteerTotal > 0">
              <el-pagination
                v-model:current-page="volunteerParams.pageNum"
                v-model:page-size="volunteerParams.pageSize"
                :total="volunteerTotal"
                layout="total, prev, pager, next"
                background
                small
                @current-change="loadVolunteers"
              />
            </div>
          </el-card>
        </el-tab-pane>

        <!-- ========== Tab 6: 我的反馈 ========== -->
        <el-tab-pane label="我的反馈" name="feedback" lazy>
          <el-card class="tab-card" shadow="never">
            <div class="tab-actions">
              <el-button type="primary" @click="openFeedbackDialog">
                <el-icon><Edit /></el-icon> 提交反馈
              </el-button>
            </div>
            <el-table :data="feedbackList" v-loading="feedbackLoading" stripe empty-text="暂无反馈记录">
              <el-table-column label="反馈标题" prop="title" min-width="140" show-overflow-tooltip />
              <el-table-column label="反馈内容" prop="content" min-width="180" show-overflow-tooltip />
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.status === 1 ? 'success' : 'warning'" size="small">
                    {{ row.status === 1 ? '已回复' : '待回复' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="回复内容" prop="reply" min-width="150" show-overflow-tooltip>
                <template #default="{ row }">
                  {{ row.reply || '暂无回复' }}
                </template>
              </el-table-column>
              <el-table-column label="提交时间" width="170">
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrap" v-if="feedbackTotal > 0">
              <el-pagination
                v-model:current-page="feedbackParams.pageNum"
                v-model:page-size="feedbackParams.pageSize"
                :total="feedbackTotal"
                layout="total, prev, pager, next"
                background
                small
                @current-change="loadFeedbacks"
              />
            </div>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 反馈提交对话框 -->
    <el-dialog
      v-model="feedbackDialogVisible"
      title="提交反馈"
      width="500px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="feedbackFormRef"
        :model="feedbackForm"
        :rules="feedbackRules"
        label-position="top"
      >
        <el-form-item label="反馈标题" prop="title">
          <el-input v-model="feedbackForm.title" placeholder="请输入反馈标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="反馈内容" prop="content">
          <el-input
            v-model="feedbackForm.content"
            type="textarea"
            :rows="5"
            placeholder="请详细描述您的反馈..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="feedbackDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="feedbackSubmitting" @click="handleSubmitFeedback">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 个人中心页组件
 * 选项卡式管理：个人信息、我的领养、我的求助、我的捐赠、志愿者申请、我的反馈
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getUserInfo, updateUser, updatePassword,
  getMyAdoptionApply, getMyHelps, getMyDonations,
  getMyVolunteers, getMyFeedbacks, addFeedback
} from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat'
import { useUserStore } from '@/store/user'
import ImageUpload from '@/components/ImageUpload.vue'

const userStore = useUserStore()

// 当前选项卡
const activeTab = ref('info')

// ==================== 个人信息 ====================
const profileFormRef = ref(null)
const profileSaving = ref(false)
const profileForm = reactive({
  id: '',
  nickname: '',
  phone: '',
  email: '',
  avatar: ''
})

const profileRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱', trigger: 'blur' }
  ]
}

// ==================== 修改密码 ====================
const pwdFormRef = ref(null)
const pwdSaving = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/** 确认密码校验 */
const validateConfirm = (rule, value, callback) => {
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
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

// ==================== 我的领养 ====================
const adoptionList = ref([])
const adoptionLoading = ref(false)
const adoptionTotal = ref(0)
const adoptionParams = reactive({ pageNum: 1, pageSize: 10 })

// ==================== 我的求助 ====================
const helpListData = ref([])
const helpLoading = ref(false)
const helpTotal = ref(0)
const helpParams = reactive({ pageNum: 1, pageSize: 10 })

// ==================== 我的捐赠 ====================
const donationList = ref([])
const donationLoading = ref(false)
const donationTotal = ref(0)
const donationParams = reactive({ pageNum: 1, pageSize: 10 })

// ==================== 志愿者申请 ====================
const volunteerList = ref([])
const volunteerLoading = ref(false)
const volunteerTotal = ref(0)
const volunteerParams = reactive({ pageNum: 1, pageSize: 10 })

// ==================== 我的反馈 ====================
const feedbackList = ref([])
const feedbackLoading = ref(false)
const feedbackTotal = ref(0)
const feedbackParams = reactive({ pageNum: 1, pageSize: 10 })
const feedbackDialogVisible = ref(false)
const feedbackSubmitting = ref(false)
const feedbackFormRef = ref(null)
const feedbackForm = reactive({
  title: '',
  content: ''
})
const feedbackRules = {
  title: [{ required: true, message: '请输入反馈标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入反馈内容', trigger: 'blur' }]
}

// ==================== 状态标签辅助函数 ====================
/** 领养审核状态标签类型 */
function adoptionStatusType(auditStatus) {
  const map = { '0': 'warning', '1': 'success', '2': 'danger' }
  return map[String(auditStatus)] || 'info'
}

/** 领养审核状态文字 */
function adoptionStatusLabel(auditStatus) {
  const map = { '0': '待审核', '1': '已通过', '2': '已拒绝' }
  return map[String(auditStatus)] || '未知'
}

/** 求助状态标签类型 */
function helpStatusType(status) {
  if (status === null || status === undefined) return 'info'
  const map = { '0': 'info', '1': 'warning', '2': 'success', '3': 'danger' }
  return map[String(status)] || 'info'
}

/** 求助状态文字 */
function helpStatusLabel(status) {
  if (status === null || status === undefined) return '待处理'
  const map = { '0': '待处理', '1': '处理中', '2': '已解决', '3': '已关闭' }
  return map[String(status)] || '未知'
}

/** 志愿者审核状态标签类型 */
function volunteerStatusType(auditStatus) {
  const map = { '0': 'warning', '1': 'success', '2': 'danger' }
  return map[String(auditStatus)] || 'info'
}

/** 志愿者审核状态文字 */
function volunteerStatusLabel(auditStatus) {
  const map = { '0': '待审核', '1': '已通过', '2': '已拒绝' }
  return map[String(auditStatus)] || '未知'
}

// ==================== 数据加载函数 ====================
/** 加载用户信息 */
async function loadUserInfo() {
  try {
    const res = await getUserInfo()
    const user = res.data
    if (user) {
      profileForm.id = user.id
      profileForm.nickname = user.nickname || ''
      profileForm.phone = user.phone || ''
      profileForm.email = user.email || ''
      profileForm.avatar = user.avatar || ''
    }
  } catch (err) {
    console.error('加载用户信息失败:', err)
  }
}

/** 保存个人信息 */
async function handleSaveProfile() {
  const valid = await profileFormRef.value.validate().catch(() => false)
  if (!valid) return

  profileSaving.value = true
  try {
    await updateUser(profileForm)
    ElMessage.success('个人信息更新成功')
    // 更新store中的信息
    const res = await getUserInfo()
    if (res.data) {
      userStore.userInfo = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
    }
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '更新失败')
  } finally {
    profileSaving.value = false
  }
}

/** 修改密码 */
async function handleChangePwd() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return

  pwdSaving.value = true
  try {
    await updatePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功')
    pwdFormRef.value.resetFields()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '密码修改失败')
  } finally {
    pwdSaving.value = false
  }
}

/** 加载我的领养申请 */
async function loadAdoptions() {
  adoptionLoading.value = true
  try {
    const res = await getMyAdoptionApply(adoptionParams)
    adoptionList.value = res.data?.records || res.data?.list || []
    adoptionTotal.value = res.data?.total || 0
  } catch (err) {
    console.error('加载领养记录失败:', err)
  } finally {
    adoptionLoading.value = false
  }
}

/** 加载我的求助 */
async function loadHelps() {
  helpLoading.value = true
  try {
    const res = await getMyHelps(helpParams)
    helpListData.value = res.data?.records || res.data?.list || []
    helpTotal.value = res.data?.total || 0
  } catch (err) {
    console.error('加载求助记录失败:', err)
  } finally {
    helpLoading.value = false
  }
}

/** 加载我的捐赠 */
async function loadDonations() {
  donationLoading.value = true
  try {
    const res = await getMyDonations(donationParams)
    donationList.value = res.data?.records || res.data?.list || []
    donationTotal.value = res.data?.total || 0
  } catch (err) {
    console.error('加载捐赠记录失败:', err)
  } finally {
    donationLoading.value = false
  }
}

/** 加载志愿者申请 */
async function loadVolunteers() {
  volunteerLoading.value = true
  try {
    const res = await getMyVolunteers(volunteerParams)
    volunteerList.value = res.data?.records || res.data?.list || []
    volunteerTotal.value = res.data?.total || 0
  } catch (err) {
    console.error('加载志愿者记录失败:', err)
  } finally {
    volunteerLoading.value = false
  }
}

/** 加载我的反馈 */
async function loadFeedbacks() {
  feedbackLoading.value = true
  try {
    const res = await getMyFeedbacks(feedbackParams)
    feedbackList.value = res.data?.records || res.data?.list || []
    feedbackTotal.value = res.data?.total || 0
  } catch (err) {
    console.error('加载反馈记录失败:', err)
  } finally {
    feedbackLoading.value = false
  }
}

/** 打开反馈提交对话框 */
function openFeedbackDialog() {
  feedbackForm.title = ''
  feedbackForm.content = ''
  feedbackDialogVisible.value = true
}

/** 提交反馈 */
async function handleSubmitFeedback() {
  const valid = await feedbackFormRef.value.validate().catch(() => false)
  if (!valid) return

  feedbackSubmitting.value = true
  try {
    await addFeedback(feedbackForm)
    ElMessage.success('反馈提交成功')
    feedbackDialogVisible.value = false
    loadFeedbacks()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '提交失败')
  } finally {
    feedbackSubmitting.value = false
  }
}

/**
 * Tab切换事件 - 懒加载数据
 */
function handleTabClick(tab) {
  const name = tab.paneName
  switch (name) {
    case 'adoption':
      if (adoptionList.value.length === 0) loadAdoptions()
      break
    case 'help':
      if (helpListData.value.length === 0) loadHelps()
      break
    case 'donation':
      if (donationList.value.length === 0) loadDonations()
      break
    case 'volunteer':
      if (volunteerList.value.length === 0) loadVolunteers()
      break
    case 'feedback':
      if (feedbackList.value.length === 0) loadFeedbacks()
      break
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
/* ===== 页面容器 ===== */
.profile-page {
  background-color: #F5F7FA;
  min-height: 100vh;
  padding-bottom: 40px;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* ===== 页面标题 ===== */
.page-header {
  text-align: center;
  padding: 40px 0 20px;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  color: #1B3A5C;
  margin-bottom: 8px;
}

.page-desc {
  font-size: 16px;
  color: #888;
}

/* ===== 选项卡 ===== */
.profile-tabs {
  background-color: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(27, 58, 92, 0.06);
}

.profile-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  padding: 0 24px;
}

.profile-tabs :deep(.el-tabs__item.is-active) {
  color: #1B3A5C;
  font-weight: 600;
}

.profile-tabs :deep(.el-tabs__active-bar) {
  background-color: #2196F3;
}

/* ===== 卡片通用 ===== */
.tab-card {
  border-radius: 12px;
  border: 1px solid #ebeef5;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1B3A5C;
}

/* ===== Tab操作栏 ===== */
.tab-actions {
  margin-bottom: 16px;
}

/* ===== 金额文字 ===== */
.amount-text {
  color: #e74c3c;
  font-weight: 600;
}

/* ===== 分页 ===== */
.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 16px 0 0;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .page-title {
    font-size: 24px;
  }

  .profile-tabs {
    padding: 16px 12px;
  }

  .profile-tabs :deep(.el-tabs__item) {
    padding: 0 12px;
    font-size: 13px;
  }
}
</style>
